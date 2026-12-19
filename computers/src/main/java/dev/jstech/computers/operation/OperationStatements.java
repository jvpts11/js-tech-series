/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;

/**
 * The statement being run on the server's thread now (computers/docs/design/operations.md), so that each Operation it
 * gives rise to keeps it in the Operations log exactly as it was typed, with where it came from. An Operation born of
 * a click or an automation keeps none, and its record says the statement the engine built instead.
 */
public final class OperationStatements {

    /* The statement being run now, innermost last; null when none is. */
    private static final ThreadLocal<String> RUNNING = new ThreadLocal<>();

    private OperationStatements() {
    }

    /** Runs {@code work} with {@code statement} as the one each Operation it takes on came from. */
    public static <T> T running(final String statement, final Supplier<T> work) {
        final String outer = RUNNING.get();
        RUNNING.set(statement);
        try {
            return work.get();
        } finally {
            if (outer == null) {
                RUNNING.remove();
            } else {
                RUNNING.set(outer);
            }
        }
    }

    /** The statement being run now, or null when no statement is. */
    @Nullable
    public static String current() {
        return RUNNING.get();
    }
}
