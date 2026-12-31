/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;

/**
 * Nerdbench's run: every test on one core, every test on all of them, then the graphics. What each made is by the
 * clock the machine really had while it ran, so heat takes its share of the score.
 */
final class RunWork implements IBenchWork {

    private final BenchRig rig;
    private final int cores;
    private final Consumer<Done> done;
    private final List<Double> clocks = new ArrayList<>();
    private final List<Integer> made = new ArrayList<>();
    private int ticks;
    private double sum;
    private int hottest;

    private static final int TESTS = BenchTest.values().length;
    private static final int TICKS_A_TEST = 20;
    private static final int DRAWING_TICKS = 100;
    private static final int WHOLE = 2 * TESTS * TICKS_A_TEST + DRAWING_TICKS;
    private static final int HUNDREDTHS = 100;
    /* The least a processor at work on one core makes, its caches and its board with it. */
    private static final double ONE_CORE = 0.2;
    private static final double SLOWED_UNDER = 0.995;

    /**
     * What a run came to.
     *
     * @param slowed in how many tests its heat slowed it, and {@code hottest} how hot it got
     */
    record Done(BenchScores scores, int slowed, int hottest) {
    }

    RunWork(final BenchRig rig, final int cores, final Consumer<Done> done) {
        this.rig = rig;
        this.cores = Math.max(1, cores);
        this.done = done;
    }

    @Override
    public double load() {
        return this.clocks.size() < TESTS ? Math.max(ONE_CORE, 1.0 / this.cores) : 1.0;
    }

    @Override
    public boolean tick(final AbstractComputerBlockEntity machine, final ServerLevel level) {
        this.ticks++;
        this.sum += machine.heatClock();
        this.hottest = Math.max(this.hottest, machine.thermal().celsius());
        final int long1 = this.clocks.size() == 2 * TESTS ? DRAWING_TICKS : TICKS_A_TEST;
        if (this.ticks - this.before() >= long1) {
            final double share = this.sum / long1;
            this.sum = 0.0;
            this.clocks.add(share);
            if (this.clocks.size() <= TESTS) {
                this.made.add(BenchScores.of(this.rig, this.clocks, 1.0, 1.0).tests().get(this.clocks.size() - 1));
            }
        }
        if (this.clocks.size() <= 2 * TESTS) {
            return false;
        }
        final double all = this.clocks.subList(TESTS, 2 * TESTS).stream().mapToDouble(Double::doubleValue).average()
                .orElse(1.0);
        this.done.accept(new Done(BenchScores.of(this.rig, this.clocks.subList(0, TESTS), all, this.clocks.getLast()),
                (int) this.clocks.stream().filter(one -> one < SLOWED_UNDER).count(), this.hottest));
        return true;
    }

    /* The ticks the tests before the one at hand took. */
    private int before() {
        return Math.min(this.clocks.size(), 2 * TESTS) * TICKS_A_TEST;
    }

    @Override
    public BenchJob state() {
        return new BenchJob(BenchJob.RUN, this.clocks.size(), BenchRun.TESTS, this.ticks * HUNDREDTHS / WHOLE,
                this.made);
    }
}
