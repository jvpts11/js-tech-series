/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

/**
 * One of the jobs Nerdbench times on a processor. Each asks more of the memory or of the disk than the next, so a
 * faster clock helps some of them more than others.
 */
public enum BenchTest {
    COMPRESS(108, 5, 0),
    SORT(98, 20, 0),
    PLAN(104, 12, 0),
    COMPILE(97, 15, 2),
    MAP(94, 20, 0),
    ENCRYPT(112, 0, 0),
    PHYSICS(95, 10, 0),
    MEMORY(100, 96, 0),
    DISK(100, 0, 98);

    private final int times;
    private final int memory;
    private final int disk;
    private static final double WHOLE = 100.0;

    /**
     * @param times  what a processor is worth here, in hundredths of what it is on the whole
     * @param memory how much of the time goes in waiting for the memory, in hundredths
     * @param disk   how much goes in waiting for the disk
     */
    BenchTest(final int times, final int memory, final int disk) {
        this.times = times;
        this.memory = memory;
        this.disk = disk;
    }

    /** What a machine makes of it, its processor worth {@code cpu}, its memory {@code ram} and its disk {@code store}. */
    int points(final double cpu, final double ram, final double store) {
        final double waits = this.memory / WHOLE / Math.max(1.0, ram) + this.disk / WHOLE / Math.max(1.0, store);
        final double works = (WHOLE - this.memory - this.disk) / WHOLE / Math.max(0.01, cpu);
        return (int) Math.max(1L, Math.round(this.times / WHOLE / (works + waits)));
    }
}
