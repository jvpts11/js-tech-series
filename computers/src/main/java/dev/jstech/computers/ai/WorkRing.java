/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.util.Arrays;

/**
 * How hard a machine worked at its models over the last two minutes, a second to each step: what the graphs of its
 * cards draw. A machine that does nothing marks nothing and costs nothing; the seconds it missed read as none.
 */
public final class WorkRing {

    private final long[] tokens = new long[SECONDS];
    private final int[] shares = new int[SECONDS];
    private long second;

    /** How many seconds it goes back. */
    public static final int SECONDS = 120;
    /** All a machine can do, in the thousandths its share is told in. */
    public static final int WHOLE = 1_000;

    private static final int TICKS = 20;
    /* The seconds the figure of now is the average of: a conversation's tokens come in gusts. */
    private static final int NOW = 3;

    /** Marks that in the tick {@code tick} it made {@code count} tokens with {@code permille} of all it can do. */
    public void mark(final long tick, final long count, final int permille) {
        roll(tick / TICKS);
        final int at = Math.floorMod(second, SECONDS);
        tokens[at] += Math.max(0L, count);
        shares[at] += Math.clamp(permille, 0, WHOLE);
    }

    /** How hard it worked each second, in whole percent, the oldest first, as of the tick {@code tick}. */
    public int[] percents(final long tick) {
        roll(tick / TICKS);
        final int[] out = new int[SECONDS];
        for (int i = 0; i < SECONDS; i++) {
            out[i] = percent(Math.floorMod(second - SECONDS + 1 + i, SECONDS));
        }
        // The second under way is not whole yet: it reads as the one before it until it is.
        out[SECONDS - 1] = Math.max(out[SECONDS - 1], out[SECONDS - 2]);
        return out;
    }

    /** How hard it works now, in whole percent. */
    public int percentNow(final long tick) {
        roll(tick / TICKS);
        int most = 0;
        for (int back = 0; back <= NOW; back++) {
            most = Math.max(most, percent(Math.floorMod(second - back, SECONDS)));
        }
        return most;
    }

    /** The tokens it makes a second now. */
    public long tokensNow(final long tick) {
        roll(tick / TICKS);
        long sum = 0L;
        int counted = 0;
        for (int back = 1; back <= NOW; back++) {
            final long made = tokens[Math.floorMod(second - back, SECONDS)];
            sum += made;
            counted += made > 0L ? 1 : 0;
        }
        return counted == 0 ? tokens[Math.floorMod(second, SECONDS)] : sum / counted;
    }

    private int percent(final int at) {
        return (int) Math.min(100L, Math.round(shares[at] * 100.0 / (WHOLE * TICKS)));
    }

    private void roll(final long now) {
        if (now - second >= SECONDS || now < second) {
            Arrays.fill(tokens, 0L);
            Arrays.fill(shares, 0);
            second = now;
            return;
        }
        while (second < now) {
            second++;
            tokens[Math.floorMod(second, SECONDS)] = 0L;
            shares[Math.floorMod(second, SECONDS)] = 0;
        }
    }
}
