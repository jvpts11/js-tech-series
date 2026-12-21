/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

/**
 * What a training costs (computers/docs/design/ai.md): its work, counted in tokens, is the samples times the item's
 * tokens per item times three, because training goes forward and back; its time is that work over the tokens per tick
 * the graphics and compute cards train with.
 *
 * <p>Pure: no part of the game.
 */
public final class TrainWork {

    /** How many tokens of work each token of a sample costs to train: forward and back. */
    public static final long TRAINING_FACTOR = 3L;

    private TrainWork() {
    }

    /** The work of training on {@code samples} samples of an item of {@code tokensPerItem} tokens, in tokens. */
    public static long work(final long samples, final long tokensPerItem) {
        if (samples <= 0L || tokensPerItem <= 0L) {
            return 0L;
        }
        final long tokens = samples * tokensPerItem;
        // Past 2^63 the product turns negative before its high half shows anything.
        if (Math.multiplyHigh(samples, tokensPerItem) != 0L || tokens < 0L) {
            return Long.MAX_VALUE;
        }
        return tokens > Long.MAX_VALUE / TRAINING_FACTOR ? Long.MAX_VALUE : tokens * TRAINING_FACTOR;
    }

    /** How many ticks {@code work} takes at {@code tokensPerTick}, rounded up; never, at none. */
    public static long ticks(final long work, final long tokensPerTick) {
        if (work <= 0L) {
            return 0L;
        }
        if (tokensPerTick <= 0L) {
            return Long.MAX_VALUE;
        }
        return work / tokensPerTick + (work % tokensPerTick == 0L ? 0L : 1L);
    }
}
