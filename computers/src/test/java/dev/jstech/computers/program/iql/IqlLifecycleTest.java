/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.operation.OperationPriority;
import org.junit.jupiter.api.Test;

class IqlLifecycleTest {

    @Test
    void parse_readsEachActionAndTheId() {
        assertEquals(IqlLifecycle.Action.PAUSE, lifecycle("PAUSE OPERATION 3f2a").action());
        assertEquals(IqlLifecycle.Action.RESUME, lifecycle("RESUME OPERATION 3f2a").action());
        assertEquals(IqlLifecycle.Action.RETRY, lifecycle("retry operation 3f2a").action());
        assertEquals("3f2a", lifecycle("PAUSE OPERATION 3f2a").id());
    }

    @Test
    void parse_setPriorityReadsTheLevel() {
        final IqlLifecycle asked = lifecycle("SET PRIORITY HIGH FOR OPERATION 3f2a");
        assertEquals(IqlLifecycle.Action.PRIORITY, asked.action());
        assertEquals(OperationPriority.HIGH, asked.priority());
    }

    @Test
    void last_namesTheLastOperationStarted() {
        assertTrue(lifecycle("RETRY OPERATION @last").last());
        assertFalse(lifecycle("RETRY OPERATION 3f2a").last());
    }

    @Test
    void parse_refusesAMissingId() {
        assertFalse(IqlParser.tryParse("PAUSE OPERATION").ok());
    }

    private static IqlLifecycle lifecycle(final String statement) {
        final IqlParseResult parsed = IqlParser.tryParse(statement);
        assertTrue(parsed.ok(), () -> String.valueOf(parsed.error()));
        return (IqlLifecycle) parsed.request();
    }
}
