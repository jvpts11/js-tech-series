/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.block.UpsBlock;
import dev.jstech.computers.mainframe.AbstractMainframeModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.power.UpsTexts;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.energy.EnergyFaults;
import dev.jstech.core.energy.IEnergyPort;
import dev.jstech.core.energy.WrongClass;
import dev.jstech.core.look.IDescribed;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * A Mainframe's Power Module at work (computers/docs/design/computers.md): a UPS beside the cabinet, its battery packs
 * behind a louvred bezel, which feeds the Mainframe its row docks it on as an MF PowerGuard feeds the computer against
 * it, carrying it through a power cut and shutting its system down cleanly before the battery runs out. The line comes
 * in at its back. Docked nowhere, it feeds nothing and only charges.
 */
public final class PowerModuleBlockEntity extends AbstractMainframeModuleBlockEntity implements IDescribed {

    private final UpsService ups;
    /* The Mainframe it feeds this tick, kept so its tick makes no list of its own. */
    private final List<AbstractComputerBlockEntity> loads = new ArrayList<>(1);
    /* How much of what it can carry its Mainframe draws, in thousandths, for its front to show. */
    private final IntField loadShown = fields().integer("LoadShown", 0).toClient();

    /* How often its front is told a load that changed: a load that wavers is not worth a packet a tick. */
    private static final int LOAD_TICKS = 20;
    private static final int WHOLE = 1_000;

    public PowerModuleBlockEntity(final BlockPos pos, final BlockState state) {
        super(MainframeModules.POWER_BE.get(), pos, state);
        this.ups = new UpsService(ratingOf(state), this::markDirtyOnly, this::struck);
        fields().part("Energy", this.ups.inlet().store()).save();
        fields().part("Battery", this.ups.batteryPart(this::reading)).save().toClient();
    }

    /** What the Power Module standing as {@code state} holds and carries: lithium cells in the Advanced and the Exa. */
    public static UpsRating ratingOf(final BlockState state) {
        final MainframeStyle style = state.getBlock() instanceof MainframeModuleBlock block ? block.style()
                : MainframeStyle.STANDARD;
        return style == MainframeStyle.ADVANCED || style == MainframeStyle.EXA ? UpsRating.POWER_MODULE_LITHIUM
                : UpsRating.POWER_MODULE;
    }

    /** Its server tick. */
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final PowerModuleBlockEntity module) {
        if (level instanceof ServerLevel server) {
            module.tick(server);
        }
    }

    /** The energy port at {@code part}, one of its blocks, on {@code side}: the back of its two back blocks. */
    @Nullable
    public IEnergyPort energyPort(final BlockPos part, @Nullable final Direction side) {
        return takesLineAt(part, side) ? this.ups.inlet().store() : null;
    }

    /** What the game's FE capability sees there: the inlet, while the series speaks FE; nothing otherwise. */
    @Nullable
    public IEnergyStorage feEnergy(final BlockPos part, @Nullable final Direction side) {
        return takesLineAt(part, side) ? this.ups.inlet().fe() : null;
    }

    /** What it holds and carries. */
    public UpsRating rating() {
        return this.ups.rating();
    }

    /** How it stands, on either side: on the client as its players were last told. */
    public UpsReading reading() {
        return this.ups.reading(this.level != null && this.level.isClientSide());
    }

    /** How much of what it can carry its Mainframe draws, in thousandths, on either side; all of it at the most. */
    public int loadPermille() {
        return this.loadShown.get();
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
        }
        lines.add(UpsTexts.battery(reading));
        if (details) {
            lines.add(UpsBlock.holds(this.ups.rating()));
        }
    }

    /* A tick: the Mainframe its row docks it on, and the UPS's work for it. */
    private void tick(final ServerLevel level) {
        this.loads.clear();
        final AbstractModularCabinetBlockEntity mainframe = mainframe();
        if (mainframe != null) {
            this.loads.add(mainframe);
        }
        if (level.getGameTime() % LOAD_TICKS == 0L) {
            final double watts = mainframe != null && mainframe.isRunning() ? mainframe.lineWatts() : 0.0;
            final int carried = (int) Math.min(WHOLE, Math.round(watts * WHOLE / this.ups.rating().carryWatts()));
            if (carried != this.loadShown.get()) {
                this.loadShown.set(carried);
                fields().syncToClients();
            }
        }
        if (this.ups.tick(level, this.worldPosition, GameText.of(getBlockState().getBlock().getName()), this.loads)) {
            fields().syncToClients();
        }
    }

    /* Whether the line comes in at {@code part} on {@code side}: the back face of either of its back blocks. */
    private boolean takesLineAt(final BlockPos part, @Nullable final Direction side) {
        final Direction back = facing().getOpposite();
        return (side == null || side == back)
                && (part.equals(MainframeModuleStructure.at(this.worldPosition, facing(), 0, 1))
                || part.equals(MainframeModuleStructure.at(this.worldPosition, facing(), 1, 1)));
    }

    /* A line two classes too high met the inlet: the smoke, or the arc flash that takes the module. */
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
