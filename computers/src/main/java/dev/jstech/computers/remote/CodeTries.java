/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The wrong TeamPeeker codes each player tried lately (computers/docs/design/programs.md). A code is six digits, few
 * enough for a program to try them all, so after a few wrong ones each more makes its player wait twice as long before
 * the next is looked at, as the real one does. It is the player who waits, not the partner, or anybody could keep a
 * partner from being reached by getting its code wrong; and only time forgives them, or the right code of a computer of
 * their own would let a player go on guessing another's.
 *
 * <p>Pure: the time is handed in, in ticks. Used on the server's thread only.
 */
final class CodeTries {

    private final Map<UUID, Tries> byPlayer = new HashMap<>();

    /** How many wrong codes are taken for mistakes, with no wait after them. */
    static final int MISTAKES = 3;
    /** The wait after the first wrong code past those, in ticks: five seconds. */
    static final long FIRST_WAIT = 100L;
    /** The longest wait, in ticks: ten minutes. */
    static final long LONGEST_WAIT = 12_000L;
    /** How long after their wait is over a player's wrong codes are forgotten, in ticks: an hour. */
    static final long FORGOTTEN_AFTER = 72_000L;
    /* The most times the first wait is doubled: past it every wait is the longest. */
    private static final int MOST_DOUBLED = 16;

    /** How long {@code player} still waits at {@code now} before a code of theirs is looked at; 0 for not at all. */
    long waits(final UUID player, final long now) {
        final Tries tries = byPlayer.get(player);
        return tries == null ? 0L : Math.max(0L, tries.until() - now);
    }

    /** {@code player} tried a wrong code at {@code now}. */
    void wrong(final UUID player, final long now) {
        byPlayer.values().removeIf(tries -> now - tries.until() > FORGOTTEN_AFTER);
        final Tries before = byPlayer.get(player);
        final int wrong = before == null ? 1 : before.wrong() + 1;
        final int doubled = Math.min(MOST_DOUBLED, wrong - MISTAKES - 1);
        final long wait = doubled < 0 ? 0L : Math.min(LONGEST_WAIT, FIRST_WAIT << doubled);
        byPlayer.put(player, new Tries(wrong, now + wait));
    }

    /** Forgets everybody's, as the server stops. */
    void clear() {
        byPlayer.clear();
    }

    /* How many wrong codes a player tried, and when the next may be tried. */
    private record Tries(int wrong, long until) {
    }
}
