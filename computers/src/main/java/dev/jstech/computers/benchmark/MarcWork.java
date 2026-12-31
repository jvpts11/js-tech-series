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
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerLevel;

/** 3DMarc's benchmark: its four games one after the other, then how fast the card fills and how much it draws. */
final class MarcWork implements IBenchWork {

    private final BenchRig rig;
    private final BiConsumer<MarcScores, Integer> done;
    private final List<Double> clocks = new ArrayList<>();
    private int ticks;
    private double sum;
    private int hottest;

    private static final int TESTS = MarcScores.GAMES + 2;
    private static final int TICKS_A_TEST = 80;
    private static final int HUNDREDTHS = 100;

    MarcWork(final BenchRig rig, final BiConsumer<MarcScores, Integer> done) {
        this.rig = rig;
        this.done = done;
    }

    @Override
    public double load() {
        return 1.0;
    }

    @Override
    public boolean tick(final AbstractComputerBlockEntity machine, final ServerLevel level) {
        this.ticks++;
        this.sum += machine.heatClock();
        this.hottest = Math.max(this.hottest, machine.thermal().celsius());
        if (this.ticks % TICKS_A_TEST == 0) {
            this.clocks.add(this.sum / TICKS_A_TEST);
            this.sum = 0.0;
        }
        if (this.clocks.size() < TESTS) {
            return false;
        }
        this.done.accept(MarcScores.of(this.rig, this.clocks), this.hottest);
        return true;
    }

    @Override
    public BenchJob state() {
        final MarcScores now = MarcScores.of(this.rig, this.clocks);
        final List<Integer> made = new ArrayList<>(now.games());
        made.add(now.fill());
        made.add(now.triangles());
        // The one being played shows its frames as well: it is told apart by the step.
        return new BenchJob(BenchJob.MARC, this.clocks.size(), TESTS, this.ticks * HUNDREDTHS
                / (TESTS * TICKS_A_TEST), made.subList(0, Math.min(TESTS, this.clocks.size() + 1)));
    }
}
