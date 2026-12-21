/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.math.BigInteger;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * How many of a store's items are synthetic, made by models (computers/docs/design/ai.md). Nothing is written on the
 * items themselves: a synthetic diamond is a diamond, so the store keeps the count beside them, item by item. Taking
 * items takes the synthetic part in its share of what was there, exactly: the fraction a take leaves over is carried
 * to the next take of that item, so a thousand takes of one add up to what one take of a thousand would.
 *
 * <p>Pure: no part of the game. The store that owns it saves it with its items.
 */
public final class SyntheticLedger {

    private final Map<String, Entry> entries = new LinkedHashMap<>();

    /** One micro, the unit the carried fraction is kept in. */
    private static final long MICRO = 1_000_000L;

    /** How many of {@code item} the store holds are synthetic. */
    public long synthetic(final String item) {
        final Entry entry = entries.get(item);
        return entry == null ? 0L : entry.synthetic;
    }

    /** Records that {@code synthetic} more of the store's {@code item} were made by models. */
    public void add(final String item, final long synthetic) {
        if (synthetic <= 0L) {
            return;
        }
        final Entry entry = entries.computeIfAbsent(item, key -> new Entry());
        entry.synthetic = entry.synthetic > Long.MAX_VALUE - synthetic ? Long.MAX_VALUE : entry.synthetic + synthetic;
    }

    /**
     * Takes {@code count} of {@code item} out of the {@code held} the store had, and returns how many of them were
     * synthetic: the synthetic share of what was there, with the fraction carried.
     */
    public long take(final String item, final long count, final long held) {
        final Entry entry = entries.get(item);
        if (entry == null || count <= 0L || entry.synthetic <= 0L) {
            return 0L;
        }
        final long taken;
        if (held <= 0L || count >= held) {
            taken = entry.synthetic;
            entry.carriedMicro = 0L;
        } else {
            final BigInteger exact = BigInteger.valueOf(Math.min(entry.synthetic, held))
                    .multiply(BigInteger.valueOf(count)).multiply(BigInteger.valueOf(MICRO))
                    .divide(BigInteger.valueOf(held)).add(BigInteger.valueOf(entry.carriedMicro));
            final BigInteger[] split = exact.divideAndRemainder(BigInteger.valueOf(MICRO));
            taken = Math.min(Math.min(count, entry.synthetic), split[0].min(BigInteger.valueOf(Long.MAX_VALUE))
                    .longValue());
            entry.carriedMicro = split[1].longValue();
        }
        entry.synthetic -= taken;
        if (entry.synthetic <= 0L) {
            entries.remove(item);
        }
        return taken;
    }

    /** Every item with synthetic ones and how many, in the order they came. */
    public Map<String, Long> all() {
        final Map<String, Long> out = new LinkedHashMap<>();
        entries.forEach((item, entry) -> out.put(item, entry.synthetic));
        return Collections.unmodifiableMap(out);
    }

    /** The fraction a take of {@code item} carries to the next, in micros, as the store saves it. */
    public long carriedMicro(final String item) {
        final Entry entry = entries.get(item);
        return entry == null ? 0L : entry.carriedMicro;
    }

    /** Restores {@code item} as the store saved it. */
    public void restore(final String item, final long synthetic, final long carriedMicro) {
        if (synthetic <= 0L) {
            entries.remove(item);
            return;
        }
        final Entry entry = entries.computeIfAbsent(item, key -> new Entry());
        entry.synthetic = synthetic;
        entry.carriedMicro = Math.max(0L, Math.min(MICRO - 1L, carriedMicro));
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    /** One item's count and the fraction its takes carry. */
    private static final class Entry {
        private long synthetic;
        private long carriedMicro;
    }
}
