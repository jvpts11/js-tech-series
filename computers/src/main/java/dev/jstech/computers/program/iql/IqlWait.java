/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import java.util.List;
import java.util.Locale;

/**
 * {@code WAIT n} in a procedure's, a trigger's or a job's body (computers/docs/design/databases.md): the rest of the
 * body runs once that much of the game's time has gone by, and nothing holds the tick meanwhile. A bare number is
 * seconds ({@code WAIT 30}); {@code t}, {@code s}, {@code m} and {@code h} name ticks, seconds, minutes and hours.
 *
 * <p>Pure: no part of the game.
 */
public final class IqlWait {

    /** What a statement that is no WAIT waits: nothing. */
    public static final long NOT_A_WAIT = -1L;

    private IqlWait() {
    }

    /** Whether {@code statement} is a WAIT. */
    public static boolean isWait(final String statement) {
        final String text = statement.strip();
        return text.length() >= 4 && text.substring(0, 4).equalsIgnoreCase("WAIT")
                && (text.length() == 4 || Character.isWhitespace(text.charAt(4)));
    }

    /** The ticks {@code statement} waits, or {@link #NOT_A_WAIT} for a statement that is no WAIT. */
    public static long ticksOf(final String statement) {
        if (!isWait(statement)) {
            return NOT_A_WAIT;
        }
        final String time = statement.strip().substring(4).strip();
        if (time.isEmpty()) {
            throw IqlError.of(IqlError.WAIT_NEEDS_TIME);
        }
        return IqlDuration.toTicks(time.toLowerCase(Locale.ROOT));
    }

    /**
     * A body left waiting: when it goes on, whose it is, and the statements still to run.
     *
     * @param due        the game time it goes on at
     * @param name       the procedure, trigger or job it belongs to
     * @param statements the statements still to run, their parameters already given
     * @param actor      who it runs for: "job:" and a job's name, a player's id, or none
     */
    public record Paused(long due, String name, List<String> statements, String actor) {

        public Paused {
            statements = List.copyOf(statements);
        }
    }
}
