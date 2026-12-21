/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

/**
 * How often a training writes its checkpoint (computers/docs/design/ai.md): the player chooses it in the TRAIN, from
 * one minute to two hours, ten minutes unless chosen ({@code CHECKPOINT EVERY 10m} in IQL).
 *
 * <p>Pure: no part of the game.
 */
public final class CheckpointInterval {

    /** One minute, the shortest interval. */
    public static final long SHORTEST_TICKS = 20L * 60L;
    /** Two hours, the longest. */
    public static final long LONGEST_TICKS = 20L * 60L * 60L * 2L;
    /** Ten minutes, the interval of a TRAIN that chose none. */
    public static final long DEFAULT_TICKS = 20L * 60L * 10L;

    private CheckpointInterval() {
    }

    /** {@code ticks} held inside the interval's range; the default for none. */
    public static long clamp(final long ticks) {
        if (ticks <= 0L) {
            return DEFAULT_TICKS;
        }
        return Math.max(SHORTEST_TICKS, Math.min(LONGEST_TICKS, ticks));
    }

    /** Whether {@code ticks} is inside the range as it is. */
    public static boolean inRange(final long ticks) {
        return ticks >= SHORTEST_TICKS && ticks <= LONGEST_TICKS;
    }
}
