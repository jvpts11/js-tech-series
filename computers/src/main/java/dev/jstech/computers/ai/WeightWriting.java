/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import dev.jstech.computers.hardware.StorageTier;

/**
 * What a new model weighs and how long its weights take to write (computers/docs/design/ai.md): the file weighs its
 * parameters times two bytes from the moment it is made, trained or not, and making it writes every weight to the
 * server's drive, about 3 s a GB on NVMe, 9 on an SSD and 30 on a hard disk (estimates). A 3 B model is 6 GB: 18 s on
 * NVMe, three minutes on a hard disk.
 *
 * <p>Pure: no part of the game.
 */
public final class WeightWriting {

    /** The bytes each parameter weighs. */
    public static final long BYTES_PER_PARAMETER = 2L;
    /** A gigabyte. */
    private static final long GB = 1L << 30;
    private static final long TICKS_PER_SECOND = 20L;

    private WeightWriting() {
    }

    /** What a model of {@code parameters} weighs on its drive, in bytes. */
    public static long bytes(final long parameters) {
        if (parameters <= 0L) {
            return 0L;
        }
        return parameters > Long.MAX_VALUE / BYTES_PER_PARAMETER ? Long.MAX_VALUE : parameters * BYTES_PER_PARAMETER;
    }

    /** How many ticks writing {@code bytes} of weights takes on a drive of {@code tier}, at least one. */
    public static long ticks(final long bytes, final StorageTier tier) {
        if (bytes <= 0L) {
            return 0L;
        }
        final long perGb = secondsPerGb(tier) * TICKS_PER_SECOND;
        final long whole = bytes / GB;
        final long part = bytes % GB;
        if (whole > Long.MAX_VALUE / perGb) {
            return Long.MAX_VALUE;
        }
        return Math.max(1L, whole * perGb + (part * perGb + GB - 1L) / GB);
    }

    /** How many seconds a gigabyte of weights takes to write on a drive of {@code tier}. */
    public static long secondsPerGb(final StorageTier tier) {
        return switch (tier) {
            case NVME -> 3L;
            case SSD -> 9L;
            case HDD -> 30L;
        };
    }
}
