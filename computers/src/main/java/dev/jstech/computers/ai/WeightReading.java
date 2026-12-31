/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;

/**
 * How long a model's weights take to read off the drive they are on (computers/docs/design/ai.md): one long read from
 * the first byte to the last, which a drive does at the speed its sheet says, far faster than new weights are made and
 * written. A hard disk and a SATA SSD read at the pace of their kind; an NVMe drive reads at its PCI Express
 * generation's, about 3.5 GB/s in the Standard, 14 GB/s in the Advanced and 28 GB/s in the Exa. So the largest model
 * there is, of some 5.5 TB, takes a little over three minutes from an Exa drive, and one of 16 GB under a second.
 *
 * <p>Pure: no part of the game.
 */
public final class WeightReading {

    private static final long BYTES_PER_MB = 1L << 20;
    private static final double TICKS_PER_SECOND = 20.0;
    /* How many times the first NVMe drives' speed each era's read at: each PCI Express generation doubles it. */
    private static final EraTable<Integer> NVME_GENERATIONS = EraTable.of(1)
            .from(HardwareEra.ADVANCED, 4)
            .from(HardwareEra.EXA, 8);

    private WeightReading() {
    }

    /** What a drive of {@code tier} made in {@code era} reads in one long run, in megabytes a second. */
    public static int mbPerSecond(final StorageTier tier, final Era era) {
        return tier == StorageTier.NVME ? tier.mbPerSecond() * NVME_GENERATIONS.get(era) : tier.mbPerSecond();
    }

    /**
     * How many ticks reading {@code bytes} takes at {@code mbPerSecond}, at least one for anything there is to read; a
     * rate of nothing reads as the slowest there is, since a drive that answers reads somehow.
     */
    public static long ticks(final long bytes, final double mbPerSecond) {
        if (bytes <= 0L) {
            return 0L;
        }
        final double rate = Double.isNaN(mbPerSecond) || mbPerSecond <= 0.0 ? 1.0 : mbPerSecond;
        final double ticks = Math.ceil(bytes / (double) BYTES_PER_MB / rate * TICKS_PER_SECOND);
        return ticks >= Long.MAX_VALUE ? Long.MAX_VALUE : Math.max(1L, (long) ticks);
    }
}
