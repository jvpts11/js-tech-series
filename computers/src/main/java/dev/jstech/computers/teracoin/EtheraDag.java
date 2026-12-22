/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

/**
 * Ethera's DAG, the large table its proof of work reads at random (computers/docs/design/teracoin.md): every hash
 * reads it, so a card mines only with the whole of it in its video memory. It grows by 8 MB every DAG epoch, a run of
 * blocks, so the small cards retire one size after another: a 2 GB card at epoch 30, a 3 GB card at epoch 158, a 4 GB
 * card at epoch 286, as the real one retired them. Pure.
 */
public final class EtheraDag {

    /** The blocks of one DAG epoch. */
    public static final int EPOCH_BLOCKS = 60;
    /** The DAG's size at epoch 0, in megabytes. */
    public static final int START_MB = 1_810;
    /** What it grows by every epoch, in megabytes. */
    public static final int GROWTH_MB = 8;

    private EtheraDag() {
    }

    /** The DAG epoch block {@code height} is in. */
    public static int epochOf(final int height) {
        return Math.max(0, height) / EPOCH_BLOCKS;
    }

    /** The DAG's size in DAG epoch {@code epoch}, in megabytes. */
    public static long sizeMb(final int epoch) {
        return START_MB + (long) GROWTH_MB * Math.max(0, epoch);
    }

    /** Whether a card of {@code vramMb} holds the DAG of the epoch block {@code height} is in. */
    public static boolean fits(final int vramMb, final int height) {
        return sizeMb(epochOf(height)) <= vramMb;
    }

    /** The first DAG epoch a card of {@code vramMb} no longer holds: 286 for a 4 GB card. */
    public static int outgrowsAt(final int vramMb) {
        if (vramMb < START_MB) {
            return 0;
        }
        return (vramMb - START_MB) / GROWTH_MB + 1;
    }
}
