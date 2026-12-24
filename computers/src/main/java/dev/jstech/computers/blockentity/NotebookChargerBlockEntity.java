/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import com.mojang.serialization.Codec;
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.block.NotebookChargerBlock;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.notebook.NotebookCords;
import dev.jstech.computers.notebook.NotebookParts;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.energy.EnergyStore;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * A notebook charger's state (computers/docs/design/power.md): the store its power line fills, and where its cord is
 * plugged in. Each tick it gives the notebook at its cord's end what its era's charger gives, while its line has the
 * energy: to its line while it is awake, to its battery while it sleeps. A cord whose notebook is gone, out of reach or
 * without a port to charge by comes out.
 */
public class NotebookChargerBlockEntity extends SyncedBlockEntity {

    private final EnergyStore store = new EnergyStore("Energy", JsEnergy.ENERGY, JsEnergy.LOW, 0L, TAKES_A_TICK, 0L,
            this::setChanged);
    /* Where its cord is plugged in, packed; none while it lies by the charger. */
    private final ValueField<Long> cord = fields().value("Cord", Codec.LONG, NO_CORD).save().toClient();
    /* Its lamps, which its window shows: whether its line has energy, whether it is charging this moment. */
    private final ValueField<Boolean> lineLive = fields().value("LineLive", Codec.BOOL, false).toClient();
    private final ValueField<Boolean> charging = fields().value("Charging", Codec.BOOL, false).toClient();

    /* The most its store takes from the line in a tick: far more than any charger gives. */
    private static final long TAKES_A_TICK = 1_000L;
    private static final long NO_CORD = Long.MIN_VALUE;

    public NotebookChargerBlockEntity(final BlockPos pos, final BlockState state) {
        super(Notebooks.CHARGER_BE.get(), pos, state);
        // Its supply is a computer's: on a line of a higher class it does not start, and nothing of it burns.
        store.failsSafe();
        fields().part("Energy", store).save();
        // Moved together, as a train carries both, the cord stays in the notebook; one left behind is out of reach.
        fields().whenMoved((was, move) -> {
            if (plugged()) {
                cord.set(move.where(BlockPos.of(cord.get())).asLong());
            }
        });
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final NotebookChargerBlockEntity charger) {
        if (level instanceof ServerLevel) {
            charger.tick();
        }
    }

    /** The era whose charger it is. */
    public Era era() {
        return getBlockState().getBlock() instanceof NotebookChargerBlock block ? block.era() : HardwareEra.LEGACY;
    }

    /** What it gives, in watts: its era's charger's. */
    public int watts() {
        return NotebookParts.chargerWatts(era());
    }

    /** Whether its cord is plugged into a notebook. */
    public boolean plugged() {
        return cord.get() != NO_CORD;
    }

    /** Where its cord is plugged in, or null while it lies by the charger. */
    @Nullable
    public BlockPos cordEnd() {
        return plugged() ? BlockPos.of(cord.get()) : null;
    }

    /** The notebook its cord is plugged into, or null. */
    @Nullable
    public NotebookBlockEntity notebook() {
        final BlockPos at = cordEnd();
        return at != null && level != null && level.getBlockEntity(at) instanceof NotebookBlockEntity notebook
                ? notebook : null;
    }

    /** Plugs its cord into the notebook at {@code at}. */
    public void plug(final BlockPos at) {
        cord.set(at.asLong());
        fields().syncToClients();
    }

    /** Puts its cord back by it. */
    public void unplug() {
        cord.set(NO_CORD);
        charging.set(false);
        fields().syncToClients();
    }

    /** Whether its line has energy for it. */
    public boolean lineLive() {
        return Boolean.TRUE.equals(lineLive.get());
    }

    /** Whether it is charging a notebook this moment. */
    public boolean charging() {
        return Boolean.TRUE.equals(charging.get());
    }

    /** Its energy port, behind it and nowhere else. */
    @Nullable
    public IEnergyPort energyPort(@Nullable final Direction side) {
        return side == NotebookChargerBlock.cableFace(getBlockState()) ? store : null;
    }

    /** What the game's FE capability sees there: the same store, while the series speaks FE. */
    @Nullable
    public IEnergyStorage feEnergy(@Nullable final Direction side) {
        return side == NotebookChargerBlock.cableFace(getBlockState()) && JsEnergy.speaksFe() ? store.asFe() : null;
    }

    /* A tick: its cord comes out of a notebook it can no longer charge; else it gives it a tick of its watts. */
    private void tick() {
        final NotebookBlockEntity notebook = notebook();
        if (plugged() && (notebook == null || !NotebookCords.reaches(worldPosition, notebook.getBlockPos())
                || !notebook.getBlockState().getValue(NotebookBlock.CHARGES))) {
            unplug();
            return;
        }
        store.setCapacity(watts());
        final boolean free = !ComputersServerConfig.drawEnergy();
        final long tick = UpsRating.tickOf(watts());
        final long have = free ? tick : Math.min(tick, store.stored());
        long taken = 0L;
        if (notebook != null && have > 0L) {
            taken = notebook.chargeBy(have);
            if (!free && taken > 0L) {
                store.spend(taken);
            }
        }
        final boolean live = free || store.stored() > 0L;
        if (live != lineLive() || taken > 0L != charging()) {
            lineLive.set(live);
            charging.set(taken > 0L);
            fields().syncToClients();
        }
    }
}
