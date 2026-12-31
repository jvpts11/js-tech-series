/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.IntegratedGraphics;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.computers.hardware.RamSpec;
import java.util.Map;

/**
 * What a machine's parts are worth to a benchmark, in the game's own measure of them: a processor's clock in gigahertz
 * times what its design does at each, a card's power, how fast its memory and its disk are.
 *
 * @param one      the fastest of its cores
 * @param every    all of them together
 * @param graphics the strongest card, linked ones as one, or the processor's own graphics; 0 for none
 * @param memory   what its memory is worth, in Nerdbench's points
 * @param disk     what its fastest disk is, in the same
 */
public record BenchRig(double one, double every, double graphics, double memory, double disk) {

    private static final double MHZ = 1_000_000.0;
    private static final double SMT = 1.2;
    /* What each generation of memory is worth, the latest of everyday machines near a core of its own day. */
    private static final Map<String, Integer> MEMORY = Map.of("simm", 40, "edo", 90, "sdram", 200, "ddr", 420, "ddr2",
            780, "ddr3", 1_250, "ddr4", 1_950, "ddr5", 2_860, "ddr6", 4_100, "hbm", 5_200);
    private static final int MEMORY_OF_ANOTHER = 1_000;
    /* A solid disk on the processor's own lanes, and how much slower one of a share of its speed is. */
    private static final double DISK_POINTS = 2_210.0;
    private static final double DISK_SPEED = 3_500.0;
    private static final double DISK_CURVE = 0.66;

    /** What the machine built so is worth, its processors at the clock they are set to. */
    public static BenchRig of(final ComputerBuild build) {
        double one = 0.0;
        double every = 0.0;
        double graphics = 0.0;
        for (final CpuSpec cpu : build.cpus()) {
            final double core = cpu.freqMhz() * (double) cpu.design().arch().efficiencyMilli() / MHZ;
            one = Math.max(one, core);
            every += cpu.cores() * core * (cpu.design().smt() ? SMT : 1.0) + cpu.design().efficiencyCores()
                    * cpu.design().efficiencyMhz() * (double) cpu.design().efficiencyArch().efficiencyMilli() / MHZ;
            if (cpu.hasIntegratedGraphics()) {
                final IntegratedGraphics own = cpu.design().graphics();
                graphics = Math.max(graphics, own.units() * (double) own.mhz() / 1_000.0);
            }
        }
        boolean carded = false;
        for (final ComputerBuild.Graphics card : build.graphics()) {
            final double power = card.card().power() * card.gain();
            graphics = carded ? Math.max(graphics, power) : power;
            carded = true;
        }
        int memory = 0;
        for (final RamSpec stick : build.rams()) {
            memory = Math.max(memory, worth(stick.generation()));
        }
        final double disk = build.allDisks().isEmpty() ? 1.0 : DISK_POINTS * Math.pow(build.fastestDiskTier()
                .mbPerSecond() / DISK_SPEED, DISK_CURVE);
        return new BenchRig(one, every, graphics, Math.max(1, memory), disk);
    }

    /** The same machine with its processors at {@code share} of their clock. */
    public BenchRig at(final double share) {
        return new BenchRig(this.one * share, this.every * share, this.graphics, this.memory, this.disk);
    }

    /** Whether it can draw at all. */
    public boolean draws() {
        return this.graphics > 0.0;
    }

    private static int worth(final RamGeneration generation) {
        return MEMORY.getOrDefault(generation.id(), MEMORY_OF_ANOTHER);
    }
}
