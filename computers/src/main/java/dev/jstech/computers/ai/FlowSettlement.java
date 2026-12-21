/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.math.BigInteger;

/**
 * Settles one item's moves of one tick for the synthetic count (computers/docs/design/ai.md). In a tick the stores of a
 * world gave {@code taken} of the item, {@code syntheticTaken} of them synthetic, and took in some adds. As many of the
 * adds as were taken are the same items moving inside the networks, and carry the synthetic part in their share; what
 * was taken and added nowhere left the networks, and its synthetic part goes to the outside balance; what was added
 * beyond what was taken came in from outside, and counts as synthetic first while the outside balance lasts.
 *
 * <p>Pure: no part of the game. Every sum is exact: what is credited to the adds plus what leaves is what was taken
 * synthetic plus what was drawn from outside.
 */
public final class FlowSettlement {

    private FlowSettlement() {
    }

    /**
     * Settles one item.
     *
     * @param taken          how many the stores gave this tick
     * @param syntheticTaken how many of those were synthetic
     * @param adds           how many each store took in, in the order they came
     * @param outside        how many the outside balance holds of the item, in the same unit
     */
    public static Result settle(final long taken, final long syntheticTaken, final long[] adds, final long outside) {
        final long takenNow = Math.max(0L, taken);
        final long synthetic = Math.max(0L, Math.min(takenNow, syntheticTaken));
        long added = 0L;
        for (final long add : adds) {
            added = saturated(added, Math.max(0L, add));
        }
        final long inside = Math.min(takenNow, added);
        final long movedSynthetic = takenNow == 0L ? 0L : BigInteger.valueOf(synthetic)
                .multiply(BigInteger.valueOf(inside)).divide(BigInteger.valueOf(takenNow)).longValue();
        final long leaving = synthetic - movedSynthetic;
        final long entering = added - inside;
        final long drawn = Math.min(Math.max(0L, outside), entering);
        return new Result(share(adds, added, movedSynthetic + drawn), leaving, entering, drawn);
    }

    /*
     * Splits {@code amount} over the adds in proportion to each, by the largest remainder, so the parts add up to it
     * exactly and none is more than its add.
     */
    private static long[] share(final long[] adds, final long added, final long amount) {
        final long[] parts = new long[adds.length];
        if (amount <= 0L || added <= 0L) {
            return parts;
        }
        final BigInteger whole = BigInteger.valueOf(added);
        final BigInteger[] remainders = new BigInteger[adds.length];
        long given = 0L;
        for (int i = 0; i < adds.length; i++) {
            final long add = Math.max(0L, adds[i]);
            final BigInteger[] split = BigInteger.valueOf(amount).multiply(BigInteger.valueOf(add))
                    .divideAndRemainder(whole);
            parts[i] = split[0].longValue();
            remainders[i] = split[1];
            given += parts[i];
        }
        long left = amount - given;
        while (left > 0L) {
            int best = -1;
            for (int i = 0; i < adds.length; i++) {
                if (parts[i] < Math.max(0L, adds[i]) && (best < 0 || remainders[i].compareTo(remainders[best]) > 0)) {
                    best = i;
                }
            }
            if (best < 0) {
                break;
            }
            parts[best]++;
            remainders[best] = BigInteger.valueOf(-1L);
            left--;
        }
        return parts;
    }

    private static long saturated(final long a, final long b) {
        return a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b;
    }

    /**
     * What one item's tick came to.
     *
     * @param credited  how many of each add are synthetic, in the order the adds came
     * @param leaving   how many synthetic ones left the networks, for the outside balance
     * @param entering  how many came in from outside
     * @param drawn     how many of those were drawn from the outside balance as synthetic
     */
    public record Result(long[] credited, long leaving, long entering, long drawn) {
    }
}
