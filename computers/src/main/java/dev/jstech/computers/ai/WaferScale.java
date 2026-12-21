/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

/**
 * The Cerebrum Systems CS-3 (computers/docs/design/ai.md): a wafer-scale engine, a whole wafer of cores with its memory
 * on the wafer, seated in an AI Rack and cooled by the rack's CDU. It lends its wafer to the rack's AI Servers, split
 * evenly between those running; a model that fits in the wafer's memory runs at its full speed, a bigger one has its
 * weights streamed in from memory beyond the wafer and waits on them. The numbers are balancing estimates.
 */
public final class WaferScale {

    /** The memory on one wafer: 44 GB. */
    public static final long WAFER_BYTES = 44L << 30;
    /** What one CS-3 does each tick while a model fits on its wafer: about twice a full Advanced AI Server. */
    public static final long TOKENS_PER_TICK = 16_000_000L;
    /** What a working CS-3 draws from the line and sheds into the rack, in watts. */
    public static final int WATTS = 7_500;
    /**
     * The least of its speed a model too big for the wafer keeps, as a divisor: streamed weights are memory's speed,
     * the same tenth a model in system memory works at.
     */
    public static final long STREAMED_DIVISOR = TokensPerTick.MEMORY_SLOWDOWN;

    private WaferScale() {
    }

    /**
     * What {@code wafers} CS-3s in a rack give one of its {@code servers} running AI Servers each tick: their tokens
     * split evenly, nothing with no CDU to cool them or no server to drive them.
     */
    public static long shareOf(final int wafers, final boolean cooled, final int servers) {
        if (wafers <= 0 || !cooled || servers <= 0) {
            return 0L;
        }
        return TOKENS_PER_TICK * wafers / servers;
    }

    /**
     * The tokens a model of {@code modelBytes} gets of {@code tokens} from wafers holding {@code waferBytes}: all of
     * them while it fits, else the share of it the wafers hold, but never under a tenth.
     */
    public static long forModel(final long tokens, final long waferBytes, final long modelBytes) {
        if (tokens <= 0L || waferBytes <= 0L) {
            return 0L;
        }
        if (modelBytes <= waferBytes) {
            return tokens;
        }
        final long floor = tokens / STREAMED_DIVISOR;
        final double held = (double) waferBytes / (double) modelBytes;
        return Math.max(floor, (long) (tokens * held));
    }
}
