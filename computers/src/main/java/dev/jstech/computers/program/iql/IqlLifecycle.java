/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.core.jstechseries.operation.OperationPriority;
import java.util.Objects;

/**
 * A request about one Operation's life (computers/docs/design/operations.md, "An Operation's life"), named by its id as
 * QUERY operations shows it, or {@code @last} for the last one whoever asks started (in a body, the last the body did):
 * <pre>
 * PAUSE OPERATION 1234
 * RESUME OPERATION 1234
 * RETRY OPERATION 1234
 * SET PRIORITY HIGH FOR OPERATION 1234
 * </pre>
 * Pure: no part of the game.
 *
 * @param action   what is asked
 * @param id       the Operation's id, as shown, or {@link #LAST}
 * @param priority the level asked for, for {@link Action#PRIORITY}; the default otherwise
 */
public record IqlLifecycle(Action action, String id, OperationPriority priority) implements IIqlRequest {

    /** The id that names the last Operation whoever asks started, or the body asking. */
    public static final String LAST = "@last";

    public IqlLifecycle {
        Objects.requireNonNull(action, "action must not be null");
        id = id == null ? "" : id.strip();
        priority = priority == null ? OperationPriority.DEFAULT : priority;
    }

    /** Whether {@code words} opens a request about an Operation's life. */
    static boolean isLifecycle(final IqlCursor words) {
        final boolean opens = words.isWord(0, "PAUSE") || words.isWord(0, "RESUME") || words.isWord(0, "RETRY");
        return opens && words.isWord(1, "OPERATION") || words.isWord(0, "SET") && words.isWord(1, "PRIORITY");
    }

    static IqlLifecycle parse(final IqlCursor words) {
        if (words.take("SET")) {
            words.expect("PRIORITY");
            final String level = words.name(IqlError.A_LEVEL);
            final OperationPriority priority = OperationPriority.fromKeyword(level)
                    .orElseThrow(() -> IqlError.of(IqlError.UNKNOWN_PRIORITY, level));
            words.expect("FOR");
            words.expect("OPERATION");
            final String id = words.name(IqlError.AN_OPERATION_ID);
            words.end();
            return new IqlLifecycle(Action.PRIORITY, id, priority);
        }
        final Action action = words.take("PAUSE") ? Action.PAUSE : words.take("RESUME") ? Action.RESUME
                : action(words);
        words.expect("OPERATION");
        final String id = words.name(IqlError.AN_OPERATION_ID);
        words.end();
        return new IqlLifecycle(action, id, OperationPriority.DEFAULT);
    }

    /** Whether it names the last Operation whoever asks started rather than one by its id. */
    public boolean last() {
        return LAST.equalsIgnoreCase(id);
    }

    private static Action action(final IqlCursor words) {
        words.expect("RETRY");
        return Action.RETRY;
    }

    /** What is asked of the Operation. */
    public enum Action {
        /** It gives up its queue and keeps what it holds, until resumed. */
        PAUSE,
        /** A paused one goes on. */
        RESUME,
        /** A failed, locked or discarded one runs again, as a new one. */
        RETRY,
        /** It is given another priority. */
        PRIORITY
    }
}
