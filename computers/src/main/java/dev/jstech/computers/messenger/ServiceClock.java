/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import java.util.Collections;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * What the world's clock showed when a Messenger Service wrote things down. Everything the service keeps is dated in
 * game time, which only goes forward; the clock a player reads can be set, stands still where the day does not go
 * round, and jumps over a night slept through. So the service notes how far apart the two were as it writes, once
 * each time that changes, and what was said at five past seven goes on having been said then.
 *
 * <p>Pure: no part of the game.
 */
public final class ServiceClock {

    /* From which game time on, and by how much, the world's clock ran ahead of the game's; behind it when negative. */
    private final NavigableMap<Long, Long> ahead = new TreeMap<>();

    /** How many changes of the clock are remembered: past them what is older reads as the oldest one known. */
    public static final int MOST = 4_096;

    /** Notes what the clock shows, {@code clock}, at the game time {@code at}, as something is written down. */
    public void note(final long at, final long clock) {
        final long now = clock - at;
        final Map.Entry<Long, Long> last = this.ahead.lastEntry();
        if (last == null || last.getValue() != now) {
            this.restore(at, now);
        }
    }

    /**
     * What the clock showed at the game time {@code at}. What was written before anything was noted is told by the
     * first note there is, and before there is any by the clock of now, {@code clock} at the game time {@code now}.
     */
    public long clockAt(final long at, final long now, final long clock) {
        final Map.Entry<Long, Long> then = this.ahead.floorEntry(at);
        final long by = then != null ? then.getValue()
                : this.ahead.isEmpty() ? clock - now : this.ahead.firstEntry().getValue();
        return Math.max(0L, at + by);
    }

    /** What is noted, to be saved: from which game time on, and how far ahead the clock ran. */
    public Map<Long, Long> noted() {
        return Collections.unmodifiableMap(this.ahead);
    }

    /** Takes a note back as it was saved. */
    public void restore(final long at, final long by) {
        this.ahead.put(at, by);
        while (this.ahead.size() > MOST) {
            this.ahead.pollFirstEntry();
        }
    }
}
