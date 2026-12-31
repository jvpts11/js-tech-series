/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import java.util.List;
import net.minecraft.server.level.ServerLevel;

/** Every core of a machine at work for minutes on end, to see whether its settings hold and what gives first. */
final class StressWork implements IBenchWork {

    private final StressTest test;
    private static final int HUNDREDTHS = 100;

    StressWork(final StressTest test) {
        this.test = test;
    }

    @Override
    public double load() {
        return 1.0;
    }

    @Override
    public boolean tick(final AbstractComputerBlockEntity machine, final ServerLevel level) {
        return this.test.tick(machine.maxCpuMhz(), machine.thermal().celsius(), (int) Math.round(
                machine.drawnWatts()), BenchDesk.roomOf(machine), machine.heatClock(), level.random.nextDouble(),
                level.getDayTime());
    }

    @Override
    public void ends(final boolean fell, final long now) {
        this.test.ends(fell ? StressTest.Kind.FELL : StressTest.Kind.STOPPED, now);
    }

    @Override
    public BenchJob state() {
        return new BenchJob(BenchJob.STRESS, this.test.minutesDone(), this.test.minutes(), this.test.minutesDone()
                * HUNDREDTHS / this.test.minutes(), List.of());
    }
}
