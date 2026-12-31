/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import dev.jstech.computers.program.iql.IqlReader;
import dev.jstech.computers.program.iql.query.IqlDialect;
import java.util.List;
import org.junit.jupiter.api.Test;

class RequestSumsTest {

    @Test
    void shares_fillFromTheFirstPlacesOn() {
        assertEquals(List.of(40L, 24L, 0L), RequestSums.shares(List.of(40L, 100L, 9L), i -> true, 64L));
    }

    @Test
    void shares_leaveOutWhatIsNotPicked() {
        assertEquals(List.of(0L, 64L), RequestSums.shares(List.of(40L, 100L), i -> i == 1, 64L));
        assertEquals(List.of(40L, 0L), RequestSums.shares(List.of(40L, 100L), i -> i == 0, 64L));
    }

    @Test
    void seconds_countWhatTheWayHasFree() {
        assertEquals(1L, RequestSums.seconds(64L, 64L, 0L, 0));
        assertEquals(4L, RequestSums.seconds(640L, 64L, 56L, 0));
        assertEquals(2L, RequestSums.seconds(64L, 128L, 0L, 20));
        assertEquals(4L, RequestSums.seconds(64L, 8L, 200L, 0));
    }

    @Test
    void statements_areReadByTheLanguage() {
        for (final String statement : List.of(RequestSums.take(64L, "iron_ingot", "", ""),
                RequestSums.take(64L, "iron_ingot", "srv-1", "HIGH"),
                RequestSums.receive(64L, "birch_planks", "Old Iron", ""),
                RequestSums.receive(64L, "birch_planks", "", ""),
                RequestSums.send(64L, "birch_planks", "Old Iron", ""),
                RequestSums.lock(64L, "iron_ingot"))) {
            // The prompt parts a line at its semicolons before it reads each statement.
            assertNull(IqlReader.unreadable(statement.replace(";", ""), IqlDialect.of("")), statement);
        }
    }
}
