/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import com.mojang.serialization.Codec;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.block.ChargingDockBlock;
import dev.jstech.computers.glasses.ArGlassesItem;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableBattery;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableDocking;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableShown;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.PortableSystem;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.portable.app.AppRuns;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.ItemSecrets;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.energy.EnergyStore;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.moving.MovingStructures;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * A Mobile Device Charging Dock (computers/docs/design/wireless.md): it holds one portable, switched off while it
 * stands in it, and fills its battery at its era's charger's watts from the energy behind it, taking from its line only
 * what it gives the battery. Its lamp is lit while it charges; the screen of the device shows the battery filling.
 */
public class ChargingDockBlockEntity extends SyncedBlockEntity {

    private final EnergyStore store = new EnergyStore("Energy", JsEnergy.ENERGY, JsEnergy.LOW, 0L, TAKES_A_TICK, 0L,
            this::setChanged);
    /* The portable in it, shown to the players near without the Wi-Fi passwords it knows. */
    private final FieldItemHandler device = fields().items("Device", 1).save().toClient(ItemSecrets::shown)
            .dropsWhenBroken();
    /* Its lamp, which the client draws: whether it is charging this moment. */
    private final ValueField<Boolean> charging = fields().value("Charging", Codec.BOOL, false).toClient();
    private final TickDraw draw = new TickDraw();
    /* The share the client last saw, so it is told only when the battery's picture would change. */
    private int shownPercent = -1;

    /* The most its store takes from the line in a tick: far more than any charger gives. */
    private static final long TAKES_A_TICK = 1_000L;

    public ChargingDockBlockEntity(final BlockPos pos, final BlockState state) {
        super(PortableItems.CHARGING_DOCK_BE.get(), pos, state);
        // Its supply is a computer's: on a line of a higher class it does not start, and nothing of it burns.
        store.failsSafe();
        fields().part("Energy", store).save();
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final ChargingDockBlockEntity dock) {
        if (level instanceof ServerLevel) {
            dock.tick();
        }
    }

    /** The era of the portables it holds. */
    public Era era() {
        return getBlockState().getBlock() instanceof ChargingDockBlock block ? block.era() : HardwareEra.LEGACY;
    }

    /** The portable it holds, or an empty stack. */
    public ItemStack held() {
        return device.getStackInSlot(0);
    }

    /** Whether it is filling a battery this moment, as its lamp shows. */
    public boolean isCharging() {
        return Boolean.TRUE.equals(charging.get());
    }

    /**
     * Stands {@code stack}, a portable of its era, in it, as it was: on, it stays on, to be used where it stands, its
     * screen closed.
     */
    public void put(final ItemStack stack) {
        if (level instanceof ServerLevel server) {
            if (stack.getItem() instanceof PortableItem) {
                stack.set(ComputingComponents.PORTABLE_SHOWN.get(),
                        Portables.shown(stack).putDown(server.getGameTime()));
            }
            // Set down in it, it clicks into its contacts and the dock beeps.
            Audio.at(server, worldPosition, ComputingSounds.DOCK_PLACE);
        }
        device.setStackInSlot(0, stack);
        shownPercent = -1;
        fields().syncToClients();
    }

    /** Takes out the portable it holds, which comes on again once it is carried. */
    public ItemStack take() {
        final ItemStack taken = device.extractItem(0, 1, false);
        // Taken out while someone used it where it stood, its screen is closed: it locks after its time.
        if (level != null && !taken.isEmpty()) {
            Portables.putDown(taken, level.getGameTime());
        }
        charging.set(false);
        fields().syncToClients();
        return taken;
    }

    /** What the device it holds shows changed, as its user used it in place: those who see it are told. */
    public void deviceChanged() {
        setChanged();
        fields().syncToClients();
    }

    /** Its energy port, behind it and nowhere else. */
    @Nullable
    public IEnergyPort energyPort(@Nullable final Direction side) {
        return side == ChargingDockBlock.cableFace(getBlockState()) ? store : null;
    }

    /** What the game's FE capability sees there: the same store, while the series speaks FE. */
    @Nullable
    public IEnergyStorage feEnergy(@Nullable final Direction side) {
        return side == ChargingDockBlock.cableFace(getBlockState()) && JsEnergy.speaksFe() ? store.asFe() : null;
    }

    /* A tick: a battery not full is given what the charger gives, while the line gives it the energy. */
    private void tick() {
        final ItemStack held = held();
        final boolean filling;
        if (held.getItem() instanceof PortableItem portable) {
            final int capacity = PortableBattery.capacity(portable.model());
            final int stored = Portables.battery(held, portable.model());
            filling = stored < capacity && draw.draw(store, PortableBattery.chargerWatts(era()));
            // One that stood in it off, flat or put there by an earlier version, comes on as one carried does.
            if (level != null && stored > 0 && !Portables.isOn(held)) {
                Portables.switchOn(held, portable.model(), level.getGameTime());
                deviceChanged();
            }
            if (filling) {
                Portables.setBattery(held, portable.model(), stored + PortableBattery.chargedATick(era()));
                setChanged();
                if (Portables.battery(held, portable.model()) >= capacity) {
                    full(held);
                }
            }
            final int percent = PortableBattery.percent(Portables.battery(held, portable.model()), capacity);
            // Left held up with nobody near to use it, its screen is closed; then it locks after its auto-lock time.
            if (level != null && Portables.shown(held).closedAt() == PortableShown.HELD_UP && nobodyNear(level)) {
                held.set(ComputingComponents.PORTABLE_SHOWN.get(), Portables.shown(held).putDown(level.getGameTime()));
                deviceChanged();
            }
            if (level != null && !(filling && staysAwake(held))
                    && Portables.autoLock(held, portable.model(), level.getGameTime())) {
                deviceChanged();
            }
            if (level instanceof ServerLevel server) {
                working(server, held, portable);
            }
            if (percent != shownPercent) {
                shownPercent = percent;
                fields().syncToClients();
            }
            seen(held);
        } else {
            filling = held.getItem() instanceof ArGlassesItem && glasses(held);
        }
        if (filling != isCharging()) {
            charging.set(filling);
            fields().syncToClients();
        }
    }

    /* Whether no player is within reach of it where it is in the world: aboard a train, its blocks are kept far off. */
    private boolean nobodyNear(final Level at) {
        final Vec3 there = MovingStructures.inWorld(at, Vec3.atCenterOf(worldPosition));
        return at.getNearestPlayer(there.x, there.y, there.z, PortableDocking.REACH, false) == null;
    }

    /* A tick of a pair of augmented reality glasses on it, given what a telephone is; whether it was. */
    private boolean glasses(final ItemStack held) {
        final int stored = ArGlassesItem.battery(held);
        final boolean filling = stored < ArGlassesItem.CAPACITY
                && draw.draw(store, PortableBattery.chargerWatts(era()));
        if (filling) {
            ArGlassesItem.setBattery(held, stored + PortableBattery.chargedATick(era()));
            setChanged();
        }
        final int percent = ArGlassesItem.percent(held);
        if (percent != shownPercent) {
            shownPercent = percent;
            fields().syncToClients();
        }
        return filling;
    }

    /* On in its dock, its apps run for whoever uses it there, and once a second its Clock rings what is due. */
    private void working(final ServerLevel server, final ItemStack held, final PortableItem portable) {
        final UUID id = Portables.id(held);
        if (id == null || !Portables.isOn(held)) {
            return;
        }
        AppRuns.present(PortableDocking.userOf(server, worldPosition), server, worldPosition, held, portable);
        if (server.getGameTime() % Portables.LOOK_EVERY == 0) {
            final PortableDevices devices = PortableDevices.get(server.getServer());
            PortableSystem.ring(server, devices, id, devices.of(id, portable.model()));
        }
    }

    /* Whether its Developer options keep it from locking while it charges. */
    private boolean staysAwake(final ItemStack held) {
        final PortableState state = stateOf(held);
        return state != null && state.settings().on(MobileSetting.DEVELOPER)
                && state.settings().on(MobileSetting.STAY_AWAKE);
    }

    /* Its battery is full: what spends it is counted anew from here. */
    private void full(final ItemStack held) {
        final UUID id = Portables.id(held);
        if (id != null && level instanceof ServerLevel server) {
            PortableDevices.get(server.getServer()).full(id);
        }
    }

    @Nullable
    private PortableState stateOf(final ItemStack held) {
        final UUID id = Portables.id(held);
        return id != null && level instanceof ServerLevel server ? PortableDevices.get(server.getServer()).find(id)
                : null;
    }

    /* A device standing in its dock is not lost: it is marked so once a second. */
    private void seen(final ItemStack held) {
        final UUID id = Portables.id(held);
        if (id != null && level instanceof ServerLevel server && server.getGameTime() % Portables.LOOK_EVERY == 0) {
            PortableDevices.get(server.getServer()).seen(id, server.getGameTime(), null);
        }
    }
}
