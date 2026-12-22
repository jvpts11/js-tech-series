/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

/**
 * The numbers the server's settings give Teracoin (computers/docs/design/teracoin.md): a block's target time, the
 * reward of a block before any halving, whether it halves and every how many blocks, every how many world days the
 * difficulty's floor grows by its start, and the share of blocks that bring a rare item. The numbers are estimates.
 * Pure.
 *
 * @param targetTicks   the time a block should take, in ticks
 * @param reward        what a block pays before any halving, in hundred-millionths of a TRC
 * @param halving       whether the reward halves
 * @param halvingBlocks every how many blocks it halves
 * @param floorDays     every how many world days the difficulty's floor grows by the difficulty's start
 * @param rareChance    the share of blocks that bring a rare item, from 0 to 1
 * @param adjusting     whether the difficulty follows the miners; off, it stays at {@link #fixedDifficulty}
 * @param fixed         the difficulty the chain keeps with its adjustment off, 0 for its start
 * @param mostStep      the most one adjustment moves the difficulty, up or down
 * @param adjustEvery   every how many blocks the difficulty is adjusted
 * @param start         the difficulty the chain starts at, which its floor grows by
 */
public record TeracoinRules(long targetTicks, long reward, boolean halving, int halvingBlocks, int floorDays,
                            double rareChance, boolean adjusting, long fixed, double mostStep, int adjustEvery,
                            long start) {

    /** The difficulty the chain starts at: one Transition rig of four cards finds a block about every ten minutes. */
    public static final long START_DIFFICULTY = 8_000_000L;
    /** Every how many blocks the difficulty is adjusted, unless the settings say otherwise. */
    public static final int ADJUST_EVERY = 10;
    /** The most the difficulty moves at one adjustment, up or down, as the real one does, unless the settings say. */
    public static final double MOST_STEP = 4.0;
    /**
     * How many times its expected time a window of blocks may run before the difficulty is lowered without waiting for
     * its blocks: a server that lost its big miners does not wait hours for its next block.
     */
    public static final double STALE_WINDOWS = 4.0;
    /** How long a send waits for a block before it is confirmed without one: ten minutes. */
    public static final long CONFIRM_TICKS = 12_000L;
    /** The ticks in a minute. */
    public static final long TICKS_PER_MINUTE = 1_200L;
    /** The ticks in a second, the shortest a block's target may be. */
    public static final long SECOND_TICKS = 20L;
    /**
     * The settings' defaults. A block every two minutes: however many mine, the whole world earns about 1,500 TRC an
     * hour once the difficulty has caught up with them.
     */
    public static final TeracoinRules DEFAULT = new TeracoinRules(2L * TICKS_PER_MINUTE, Trc.of(50), true, 2_100,
            100, 0.05);

    public TeracoinRules {
        // A second at the least, as the miners are weighed once a second; Ethera's blocks come every fifteen.
        targetTicks = Math.max(SECOND_TICKS, targetTicks);
        reward = Math.max(0L, reward);
        halvingBlocks = Math.max(1, halvingBlocks);
        floorDays = Math.max(1, floorDays);
        rareChance = Math.max(0.0, Math.min(1.0, rareChance));
        fixed = Math.max(0L, fixed);
        mostStep = Math.max(1.0, mostStep);
        adjustEvery = Math.max(1, adjustEvery);
        start = Math.max(1L, start);
    }

    /** Teracoin's rules, starting at its own difficulty. */
    public TeracoinRules(final long targetTicks, final long reward, final boolean halving, final int halvingBlocks,
                         final int floorDays, final double rareChance, final boolean adjusting, final long fixed,
                         final double mostStep, final int adjustEvery) {
        this(targetTicks, reward, halving, halvingBlocks, floorDays, rareChance, adjusting, fixed, mostStep,
                adjustEvery, START_DIFFICULTY);
    }

    /** The rules with the difficulty following the miners as it always has: every ten blocks, four times at most. */
    public TeracoinRules(final long targetTicks, final long reward, final boolean halving, final int halvingBlocks,
                         final int floorDays, final double rareChance) {
        this(targetTicks, reward, halving, halvingBlocks, floorDays, rareChance, true, 0L, MOST_STEP, ADJUST_EVERY);
    }

    /** The difficulty the chain keeps while its adjustment is off: the one the settings name, or its start. */
    public long fixedDifficulty() {
        return fixed > 0L ? fixed : start;
    }

    /** The lowest the difficulty may be after {@code worldDays} days of the world: its start x (1 + days / floor). */
    public long floor(final long worldDays) {
        final long days = Math.max(0L, worldDays);
        return start + start * days / floorDays;
    }
}
