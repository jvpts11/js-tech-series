/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.hyper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** That a line half written, or written to break the game, stops its script instead of the player's game. */
class HyperScriptBrokenLinesTest {

    @Test
    void run_stopsOnACountThatNamesNoItem() {
        assertStopsAt("put the count of in the network into n");
        assertStopsAt("answer the count of in the network");
    }

    @Test
    void run_stopsOnAnIfWithNoTest() {
        assertStopsAt("if then");
    }

    @Test
    void run_stopsOnATestThatCountsNoItem() {
        assertStopsAt("if the count of in the network > 3 then");
    }

    @Test
    void run_stopsOnAPutOfNothing() {
        assertStopsAt("put into x");
    }

    @Test
    void run_stopsOnALineTooLongToBeAPersons() {
        final Host host = new Host();
        final HyperScript.Outcome outcome = HyperScript.run("on mouseUp\n  put 1" + " + 1".repeat(20_000)
                + " into n\nend mouseUp", "mouseUp", host);
        assertFalse(outcome.ran());
        assertTrue(outcome.stoppedAt().length() <= 1_000, "and shows only the start of it");
    }

    @Test
    void run_stopsOnWordsJoinedPastWhatAFileHolds() {
        final StringBuilder script = new StringBuilder("on mouseUp\n  put \"0123456789\" into x\n");
        for (int i = 0; i < 60; i++) {
            script.append("  put x & x into x\n");
        }
        final HyperScript.Outcome outcome =
                HyperScript.run(script.append("end mouseUp").toString(), "mouseUp", new Host());
        assertFalse(outcome.ran());
        assertEquals("put x & x into x", outcome.stoppedAt());
    }

    @Test
    void run_readsALineWithLettersWhoseSmallFormIsLonger() {
        final Host host = new Host();
        assertTrue(HyperScript.run("on mouseUp\n  put \"" + "\u0130".repeat(12)
                + "\" into x\n  answer x\nend mouseUp", "mouseUp", host).ran());
        assertEquals(List.of("\u0130".repeat(12)), host.answers);
    }

    @Test
    void run_stillCountsAnItemByName() {
        final Host host = new Host();
        assertTrue(HyperScript.run("on mouseUp\n  answer the count of \"Dirt\" in the network\nend mouseUp", "mouseUp",
                host).ran());
        assertEquals(List.of("5"), host.answers);
    }

    private static void assertStopsAt(final String line) {
        final Host host = new Host();
        final HyperScript.Outcome outcome =
                HyperScript.run("on mouseUp\n  " + line + "\nend mouseUp", "mouseUp", host);
        assertFalse(outcome.ran(), line);
        assertEquals(line, outcome.stoppedAt());
        assertTrue(host.answers.isEmpty(), line);
    }

    /* A stack with nothing on its card, on a network that holds five of everything. */
    private static final class Host implements HyperScript.IHost {

        private final List<String> answers = new ArrayList<>();

        @Override
        public String field(final String name) {
            return "";
        }

        @Override
        public long countInNetwork(final String what) {
            return 5L;
        }

        @Override
        public void craft(final long count, final String what) {
        }

        @Override
        public void answer(final String words) {
            answers.add(words);
        }

        @Override
        public void go(final int where) {
        }
    }
}
