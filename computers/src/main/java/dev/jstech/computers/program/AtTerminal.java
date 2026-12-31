/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import java.util.function.Supplier;

/**
 * Which terminal of a machine is being spoken for. A machine has its own prompt, terminal {@link #PROMPT}, and one more
 * for every terminal window open on its desktop: each with its own glass, its own folder, its own program in front and
 * its own session on another machine, as terminals are anywhere. What a machine keeps of its terminals is asked of
 * the one being spoken for, so everything a line typed in a window does stays in that window.
 *
 * <p>Said once, by whoever takes the line or moves the terminal along, for as long as that takes.
 */
public final class AtTerminal {

    private static final ThreadLocal<Integer> SPOKEN_FOR = new ThreadLocal<>();

    /** The machine's own prompt, the one that is the whole glass of a machine with no desktop. */
    public static final int PROMPT = 0;

    private AtTerminal() {
    }

    /** The number of the terminal being spoken for; the machine's own prompt while nobody has said. */
    public static int now() {
        final Integer said = SPOKEN_FOR.get();
        return said == null ? PROMPT : said;
    }

    /** Runs {@code body} speaking for terminal {@code terminal}. */
    public static <T> T of(final int terminal, final Supplier<T> body) {
        final Integer before = SPOKEN_FOR.get();
        SPOKEN_FOR.set(terminal);
        try {
            return body.get();
        } finally {
            if (before == null) {
                SPOKEN_FOR.remove();
            } else {
                SPOKEN_FOR.set(before);
            }
        }
    }

    /** The same, for something with nothing to answer. */
    public static void run(final int terminal, final Runnable body) {
        of(terminal, () -> {
            body.run();
            return null;
        });
    }
}
