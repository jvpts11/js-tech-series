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
import java.util.function.IntConsumer;
import net.minecraft.server.level.ServerLevel;

/** Morton SysInfo's index measured over and over, so many runs, each half a second. */
final class IndexWork implements IBenchWork {

    private final BenchRig rig;
    private final int runs;
    private final IntConsumer each;
    private int ticks;
    private double sum;

    private static final int TICKS_A_RUN = 10;
    private static final int HUNDREDTHS = 100;

    IndexWork(final BenchRig rig, final int runs, final IntConsumer each) {
        this.rig = rig;
        this.runs = runs;
        this.each = each;
    }

    @Override
    public double load() {
        return 1.0;
    }

    @Override
    public boolean tick(final AbstractComputerBlockEntity machine, final ServerLevel level) {
        this.ticks++;
        this.sum += machine.heatClock();
        if (this.ticks % TICKS_A_RUN == 0) {
            // A clock chip that old never counts the same twice: a run comes out a hundredth either way.
            final double jitter = 1.0 + (level.random.nextDouble() - 0.5) / 50.0;
            this.each.accept(MortonIndex.of(this.rig, this.sum / TICKS_A_RUN * jitter));
            this.sum = 0.0;
        }
        return this.ticks >= this.runs * TICKS_A_RUN;
    }

    @Override
    public BenchJob state() {
        return new BenchJob(BenchJob.INDEX, this.ticks / TICKS_A_RUN, this.runs, this.ticks * HUNDREDTHS
                / (this.runs * TICKS_A_RUN), List.of());
    }
}
