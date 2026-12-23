/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * How the tokens a machine generates each tick are shared among the work that asks for them (computers/docs/design/
 * ai.md): each in proportion to its weight, never more between them than the machine has.
 *
 * <p>Whoever works asks once a tick, one after another, so on the tick itself nobody knows who is still to ask. The
 * shares are therefore worked out from the tick before: work asks on its first tick and has its share from the next,
 * and one that stopped asking leaves its share to the rest a tick later.
 *
 * <p>Pure: no part of the game.
 *
 * @param <M> what a machine is known by
 */
public final class TokenShares<M> {

    /** A whole machine's tokens, as a share. */
    public static final long WHOLE = 1_000L;

    private Map<M, Map<Object, Long>> asked = new HashMap<>();
    private Map<M, Map<Object, Long>> before = new HashMap<>();
    private long tick = Long.MIN_VALUE;

    /** Asks, on {@code now}, for a share of {@code machine} for {@code work}, at that weight. */
    public void ask(final M machine, final Object work, final long weight, final long now) {
        turnTo(now);
        asked.computeIfAbsent(machine, any -> new IdentityHashMap<>()).put(work, Math.max(1L, weight));
    }

    /** The share of {@code machine} that {@code work} has on {@code now}, out of {@link #WHOLE}. */
    public long shareOf(final M machine, final Object work, final long now) {
        turnTo(now);
        final Map<Object, Long> claims = before.getOrDefault(machine, Map.of());
        final Long own = claims.get(work);
        if (own == null) {
            return 0L;
        }
        long total = 0L;
        for (final long weight : claims.values()) {
            total += weight;
        }
        return own * WHOLE / total;
    }

    /** Forgets everything asked, as a world being left does. */
    public void clear() {
        asked = new HashMap<>();
        before = new HashMap<>();
        tick = Long.MIN_VALUE;
    }

    /* What was asked on the tick just before is what the shares of this one are made of; anything older is stale. */
    private void turnTo(final long now) {
        if (now == tick) {
            return;
        }
        before = now == tick + 1L ? asked : new HashMap<>();
        asked = new HashMap<>();
        tick = now;
    }
}
