/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.portable.AlertKind;
import dev.jstech.computers.power.UpsPanel;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.power.UpsSelfTest;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.energy.WrongClass;
import dev.jstech.core.text.Text;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The work of a UPS for the computers it feeds (computers/docs/design/power.md), said once for every UPS of the series
 * that stands outside a rack: an MF PowerGuard against a computer, and a Mainframe's Power Module. Each tick: what its
 * loads draw, where the power comes from (the line, the battery, or the line straight through in bypass), their feed,
 * the battery's charge, and what the loads are told: that they run on the battery as the line goes, and, with the
 * battery low, to shut down cleanly.
 */
final class UpsService {

    private final UpsRating rating;
    private final UpsInlet inlet;
    private final UpsBattery battery = new UpsBattery();
    private final Runnable markDirty;
    /* What its loads drew in its last tick, in watts, for what it says to a player looking at it. */
    private double load;
    private final UpsSelfTest test = new UpsSelfTest();
    /* The line as the battery sees it while it is tested: gone, so the battery carries the load. */
    private final IUpsLine cutForTest;
    /* What the line brought and the battery took in since the last second, in joules, and each in watts over it. */
    private long arriving;
    private long charging;
    private int inWatts;
    private int chargingWatts;
    /* Whether its loads were told they run on the battery, since it last took over. */
    private boolean told;

    private static final int TICKS_A_SECOND = 20;

    UpsService(final UpsRating rating, final Runnable markDirty, final Consumer<WrongClass> struck) {
        this.rating = rating;
        this.markDirty = markDirty;
        this.inlet = new UpsInlet(rating, markDirty, struck);
        this.cutForTest = new CutLine(this.inlet);
    }

    /** What it holds and carries. */
    UpsRating rating() {
        return rating;
    }

    /** Its inlet, where the line comes in. */
    UpsInlet inlet() {
        return inlet;
    }

    /** What its battery holds, in joules. */
    long charge() {
        return battery.charge();
    }

    /** Sets what its battery holds, for a test to start from. */
    void setCharge(final long joules) {
        battery.setCharge(joules);
        markDirty.run();
    }

    /** How it stands: on the client as its players were last told, worked out on the server. */
    UpsReading reading(final boolean client) {
        return client ? battery.shown() : battery.reading(rating, load);
    }

    /** Tests its battery, which carries the load for a few seconds, when the line is there to take it back. */
    void test() {
        if (battery.mode() == UpsReading.Mode.ON_LINE && ComputersServerConfig.drawEnergy()) {
            test.start();
        }
    }

    /** What its window shows besides how it stands, {@code loads} the computers it carries. */
    UpsPanel panel(final List<AbstractComputerBlockEntity> loads) {
        final List<UpsPanel.Load> carried = new ArrayList<>(loads.size());
        for (final AbstractComputerBlockEntity computer : loads) {
            if (carried.size() < UpsPanel.MOST_LOADS) {
                carried.add(new UpsPanel.Load(NetworkEvents.machineName(computer.customName(), computer.machine(),
                        computer.nodeUuid()), computer.isRunning() ? (int) Math.round(computer.lineWatts()) : 0,
                        computer.isRunning()));
            }
        }
        return new UpsPanel(inWatts, (int) Math.round(load), chargingWatts, test.state(), carried);
    }

    /**
     * A tick of a UPS at {@code pos}, called {@code name}, feeding {@code loads}: true when what its players see of it
     * changed, so they are told.
     */
    boolean tick(final ServerLevel level, final BlockPos pos, final Text name,
                 final List<AbstractComputerBlockEntity> loads) {
        double watts = 0.0;
        for (final AbstractComputerBlockEntity computer : loads) {
            watts += computer.isRunning() ? computer.lineWatts() : 0;
        }
        arriving += inlet.arrived();
        if (test.running() && !inlet.fed()) {
            test.cutShort(); // the line went for good: the battery carries the load in earnest, and its loads are told
        }
        final boolean testing = test.running();
        final long chargeBefore = battery.charge();
        final UpsReading.Mode was = battery.mode();
        final UpsReading.Mode mode = battery.carry(rating, testing ? cutForTest : inlet, watts);
        feed(loads, mode == UpsReading.Mode.ON_BATTERY, level.getGameTime());
        final long beforeCharging = battery.charge();
        battery.charge(rating, inlet, watts);
        charging += battery.charge() - beforeCharging;
        inlet.settle();
        load = watts;
        test.tick(!battery.low(rating) && battery.charge() > 0L);
        measure(level.getGameTime());
        final UpsReading reading = battery.reading(rating, watts);
        final boolean tookOver = mode == UpsReading.Mode.ON_BATTERY && was != UpsReading.Mode.ON_BATTERY;
        if (tookOver || was == UpsReading.Mode.ON_BATTERY && mode != UpsReading.Mode.ON_BATTERY) {
            // Its relay, as the battery takes the load over from the line and gives it back.
            Audio.at(level, pos, ComputingSounds.UPS_SWITCH);
        }
        /*
         * A test is the UPS's own business: its loads are not told the power is gone, nor shut down when the battery
         * fails it. A line that goes in the middle of one is told as soon as the test is cut short.
         */
        final boolean wentOnBattery = mode == UpsReading.Mode.ON_BATTERY && !testing && !told;
        told = mode == UpsReading.Mode.ON_BATTERY && !testing;
        final boolean low = !testing && battery.low(rating);
        for (final AbstractComputerBlockEntity computer : loads) {
            computer.upsTold(reading, name, level.getGameTime());
            // One already closing down, to switch off or to start over, is let finish: told again it would never end.
            if (!computer.isRunning() || computer.goingDown()) {
                continue;
            }
            if (wentOnBattery) {
                UpsNotices.onBattery(computer.hostAddress(), computer, computer.consoleViewers(level),
                        ClientReplication.keyboardOf(computer.console()), reading);
                computer.logAlert(level, EventLevel.WARN, AlertKind.UPS, NetworkEvents.ON_UPS.text());
                JscEvents.awardOperator(computer, JscEvents.UPS_CARRIED);
            }
            if (low) {
                // As real UPS software does: the system shuts itself down cleanly before the battery runs out.
                computer.logEvent(level, EventLevel.WARN, UpsNotices.LOG_SHUTDOWN.text());
                computer.shutDown();
            }
        }
        if (battery.charge() != chargeBefore) {
            markDirty.run();
        }
        return battery.shownChanged(reading);
    }

    /*
     * Feeds its loads: each that runs its own tick first, and only then what is left over to any with room for more, as
     * one paying for its cards' work or one just placed. Offered everything first, such a one took it all, and the
     * computer beside it went dark. On the battery there is nothing left over: it puts in what the running ones draw
     * and no more. Their turns go round, so the joule the rounding leaves short is never the same one's.
     */
    private void feed(final List<AbstractComputerBlockEntity> loads, final boolean onBattery, final long gameTime) {
        final int first = loads.isEmpty() ? 0 : (int) (gameTime % loads.size());
        for (int i = 0; i < loads.size(); i++) {
            final AbstractComputerBlockEntity computer = loads.get((first + i) % loads.size());
            if (computer.isRunning()) {
                inlet.feed(computer.energyPort(), UpsRating.tickOf(computer.lineWatts()));
            }
        }
        if (onBattery) {
            return;
        }
        for (final AbstractComputerBlockEntity computer : loads) {
            inlet.feed(computer.energyPort(), Long.MAX_VALUE);
        }
    }

    /* Once a second: what came in and what the battery took, in joules over the second, are its watts. */
    private void measure(final long gameTime) {
        if (gameTime % TICKS_A_SECOND == 0L) {
            inWatts = (int) Math.min(Integer.MAX_VALUE, arriving);
            chargingWatts = (int) Math.min(Integer.MAX_VALUE, charging);
            arriving = 0L;
            charging = 0L;
        }
    }

    /** The battery's charge in the save, and how it stands for the players who see it, {@code shown} on the server. */
    IFieldPart batteryPart(final Supplier<UpsReading> shown) {
        return new IFieldPart() {
            @Override
            public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
                battery.save(tag);
            }

            @Override
            public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
                battery.load(tag);
            }

            @Override
            public void writeClient(final CompoundTag tag, final HolderLookup.Provider registries) {
                UpsBattery.writeShown(tag, shown.get());
            }

            @Override
            public void readClient(final CompoundTag tag, final HolderLookup.Provider registries) {
                battery.readShown(tag);
            }
        };
    }
}
