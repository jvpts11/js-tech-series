/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What a terminal program of another mod's opens on, as the command that opens it says: kept from when the machine
 * tells it until the program has the terminal, which is a moment later, and taken once.
 */
public final class TerminalArguments {

    private static final Map<Opening, String> WAITING = new HashMap<>();

    private TerminalArguments() {
    }

    /** That the program of that id, opening next on the machine at {@code computer}, is told {@code argument}. */
    public static void give(final IHostAddress computer, final String program, final String argument) {
        WAITING.put(new Opening(computer, program), argument);
    }

    /** What the program opening now is told; empty for nothing. */
    static String take(@Nullable final IHostAddress computer, final String program) {
        final String argument = WAITING.remove(new Opening(computer, program));
        return argument == null ? "" : argument;
    }

    private record Opening(@Nullable IHostAddress computer, String program) {
    }
}
