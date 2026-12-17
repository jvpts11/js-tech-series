/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.HashMap;
import java.util.Map;

/**
 * What a window opened from the prompt opens on, handed over by the line that opened it ({@code hpvmconsole -P web01}
 * opens the console on web01): kept by the program's id path until the window takes it, once.
 */
public final class ProgramArguments {

    private static final Map<String, String> WAITING = new HashMap<>();

    private ProgramArguments() {
    }

    /** That the next window of {@code program} opens on {@code argument}. */
    public static void give(final String program, final String argument) {
        WAITING.put(program, argument);
    }

    /** What the window of {@code program} opening now opens on, or {@code fallback} when nothing was handed over. */
    public static String take(final String program, final String fallback) {
        final String argument = WAITING.remove(program);
        return argument == null ? fallback : argument;
    }
}
