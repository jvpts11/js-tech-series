/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.block.UpsBlock;
import dev.jstech.computers.client.audio.MachineSoundSources;
import dev.jstech.computers.power.UpsPanel;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.power.UpsTexts;
import dev.jstech.core.audio.IAudible;
import dev.jstech.core.audio.LoopRequest;
import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.energy.EnergyFaults;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.energy.WrongClass;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.look.IDescribed;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.Loaded;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * An MF PowerGuard at work (computers/docs/design/power.md). The line fills its inlet, and every computer standing
 * against it, on any face, is fed from there: while the line brings what they draw, it feeds them and charges the
 * battery on top; when the line goes or falls short, the battery carries them and their systems say so, each in its own
 * way; at a tenth of its charge it has them shut down cleanly, so nothing is lost. Above what it carries it is in
 * bypass: they run straight from the line, unprotected.
 *
 * <p>Every tick it tells the computers it feeds how it stands, for the battery their systems show; its own players are
 * sent it as it changes by a percent or a minute, for its lamps.
 */
public final class UpsBlockEntity extends SyncedBlockEntity implements IDescribed, IAudible {

    private final UpsService ups;
    /* The computers it fed this tick, kept so its tick makes no list of its own. */
    private final List<AbstractComputerBlockEntity> loads = new ArrayList<>(Direction.values().length);
    /* Whether it beeps while it runs on its battery, which its window turns off and on. */
    private final BoolField alarm = fields().flag("Alarm", true).save().toClient();

    public UpsBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.UPS_BE.get(), pos, state);
        this.ups = new UpsService(state.getBlock() instanceof UpsBlock block ? block.rating()
                : UpsRating.POWERGUARD_300, this::markDirtyOnly, this::struck);
        fields().part("Energy", this.ups.inlet().store()).save();
        fields().part("Battery", this.ups.batteryPart(this::reading)).save().toClient();
    }

    /** Its server tick. */
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final UpsBlockEntity ups) {
        if (level instanceof ServerLevel server) {
            ups.tick(server);
        }
    }

    /** The energy port on {@code side}: the inlet on its back and sides, where the cable plugs in; none elsewhere. */
    @Nullable
    public IEnergyPort energyPort(@Nullable final Direction side) {
        return takesLineOn(side) ? this.ups.inlet().store() : null;
    }

    /** What the game's FE capability sees on {@code side}: the inlet, while the series speaks FE; nothing otherwise. */
    @Nullable
    public IEnergyStorage feEnergy(@Nullable final Direction side) {
        return takesLineOn(side) ? this.ups.inlet().fe() : null;
    }

    /** What it holds and carries. */
    public UpsRating rating() {
        return this.ups.rating();
    }

    /** The era of its model. */
    public Era era() {
        return getBlockState().getBlock() instanceof UpsBlock block ? block.era() : HardwareEra.STANDARD;
    }

    /** How it stands, on either side: on the client as its players were last told. */
    public UpsReading reading() {
        return this.ups.reading(this.level != null && this.level.isClientSide());
    }

    /** What its window shows besides how it stands. */
    public UpsPanel panel() {
        return this.ups.panel(this.loads);
    }

    /** Whether it beeps while it runs on its battery. */
    public boolean alarm() {
        return this.alarm.get();
    }

    /** Turns its beeping on or off. */
    public void setAlarm(final boolean on) {
        this.alarm.set(on);
    }

    /** Tests its battery: for a few seconds it carries the load with the line there. Nothing while the line is not. */
    public void test() {
        this.ups.test();
    }

    /* On the player's game its alarm is heard while it runs on its battery. */
    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level != null && this.level.isClientSide()) {
            MachineSoundSources.track(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level != null && this.level.isClientSide()) {
            MachineSoundSources.untrack(this);
        }
    }

    @Override
    public double audioX() {
        return this.worldPosition.getX() + 0.5;
    }

    @Override
    public double audioY() {
        return this.worldPosition.getY() + 0.5;
    }

    @Override
    public double audioZ() {
        return this.worldPosition.getZ() + 0.5;
    }

    /** Its alarm, beeping while it runs on its battery, unless it was silenced. */
    @Override
    public List<LoopRequest> loops() {
        return alarm() && reading().onBattery() ? List.of(LoopRequest.of(ComputingSounds.UPS_BEEP)) : List.of();
    }

    /** What its battery holds, in joules. */
    public long charge() {
        return this.ups.charge();
    }

    /** Sets what its battery holds, for a test to start from. */
    public void setCharge(final long joules) {
        this.ups.setCharge(joules);
    }

    @Override
    public void describe(final List<Text> lines, final boolean details) {
        final UpsReading reading = reading();
        if (reading.present()) {
            lines.add(UpsTexts.mode(reading.mode()));
            if (reading.mode() == UpsReading.Mode.BYPASS) {
                lines.add(UpsTexts.BYPASS_WHY.text());
            }
        }
        lines.add(UpsTexts.battery(reading));
        if (details) {
            lines.add(UpsBlock.holds(this.ups.rating()));
        }
    }

    /* A tick: the computers against it, and the UPS's work for them. */
    private void tick(final ServerLevel level) {
        gatherLoads(level);
        if (this.ups.tick(level, this.worldPosition, GameText.of(getBlockState().getBlock().getName()), this.loads)) {
            fields().syncToClients();
        }
    }

    /*
     * The computers standing against it, each once: a computer's own block, or a block of a Mainframe, which feeds the
     * Mainframe. A rack is not among them: it has its own UPS.
     */
    private void gatherLoads(final ServerLevel level) {
        this.loads.clear();
        for (final Direction face : Direction.values()) {
            BlockEntity against = Loaded.blockEntity(level, this.worldPosition.relative(face));
            if (against instanceof BigBlockPartBlockEntity part && part.originPos() != null) {
                against = Loaded.blockEntity(level, part.originPos());
            }
            if (against instanceof AbstractComputerBlockEntity computer && !this.loads.contains(computer)) {
                this.loads.add(computer);
            }
        }
    }

    /* Whether the cable plugs in on {@code side}: its back and either side. */
    private boolean takesLineOn(@Nullable final Direction side) {
        return side != null && UpsBlock.INLET.matches(getBlockState(), side);
    }

    /* A line two classes too high met the inlet: the smoke, or the arc flash that takes the UPS. */
    private void struck(final WrongClass what) {
        if (this.level instanceof ServerLevel server) {
            EnergyFaults.strike(server, this.worldPosition, what);
        }
    }

    /* The inlet's store changes every tick: the block is only marked for saving, and wakes no neighbour. */
    private void markDirtyOnly() {
        if (this.level != null) {
            this.level.blockEntityChanged(this.worldPosition);
        }
    }
}
