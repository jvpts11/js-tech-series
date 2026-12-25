/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * How a Crafting Computer's speed is shared among all it works for at once: evenly, by how many asked it for work in
 * the tick before, so an order that comes or goes changes what the others get from the next tick on. One that asks for
 * none takes none, and its part is the others'.
 */
public final class WorkShare {

    private Set<UUID> before = new HashSet<>();
    private Set<UUID> now = new HashSet<>();
    private long tick = Long.MIN_VALUE;

    /** The part of this {@code tick}'s work {@code who} gets, from none to all of it: 1 when it is alone. */
    public double of(final UUID who, final long tick) {
        if (tick != this.tick) {
            final Set<UUID> older = before;
            before = now;
            now = older;
            now.clear();
            // What asked longer ago than the tick before is gone, and takes no part of this one's work.
            if (tick != this.tick + 1L) {
                before.clear();
            }
            this.tick = tick;
        }
        now.add(who);
        final int asked = before.contains(who) ? before.size() : before.size() + 1;
        return 1.0 / Math.max(asked, now.size());
    }

    /** How many things it worked for at {@code tick}, or the tick before. */
    public int askers(final long tick) {
        return tick == this.tick ? Math.max(before.size(), now.size()) : tick == this.tick + 1L ? now.size() : 0;
    }
}
