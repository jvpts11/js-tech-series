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
import java.util.Map;
import org.junit.jupiter.api.Test;

class HyperScriptTest {

    private static final String ORDER = String.join("\n",
            "on mouseUp",
            "  put field \"Item\" into what",
            "  put the count of what in the network into n",
            "  if n < 64 then",
            "    craft 64 - n of what",
            "    answer \"Asked the network for \" & 64 - n",
            "  else",
            "    answer \"There is enough \" & what",
            "  end if",
            "  go to next card",
            "end mouseUp");

    @Test
    void run_craftsWhatIsShortAndAnswers() {
        final Host host = new Host("Cobblestone", Map.of("Cobblestone", 20L));
        final HyperScript.Outcome outcome = HyperScript.run(ORDER, "mouseUp", host);
        assertTrue(outcome.ran());
        assertEquals(List.of("44 Cobblestone"), host.crafts);
        assertEquals(List.of("Asked the network for 44"), host.answers);
        assertEquals(List.of(1), host.moves);
    }

    @Test
    void run_takesTheElseBranchWhenThereIsEnough() {
        final Host host = new Host("Cobblestone", Map.of("Cobblestone", 512L));
        HyperScript.run(ORDER, "mouseUp", host);
        assertTrue(host.crafts.isEmpty());
        assertEquals(List.of("There is enough Cobblestone"), host.answers);
    }

    @Test
    void run_stopsOnALineItDoesNotKnow() {
        final HyperScript.Outcome outcome = HyperScript.run("on mouseUp\n  beep twice\nend mouseUp", "mouseUp",
                new Host("", Map.of()));
        assertFalse(outcome.ran());
        assertEquals("beep twice", outcome.stoppedAt());
    }

    @Test
    void run_runsOnlyTheHandlerAsked() {
        final Host host = new Host("", Map.of());
        HyperScript.run("on openCard\n  answer \"no\"\nend openCard\non mouseUp\n  answer \"yes\"\nend mouseUp",
                "mouseUp", host);
        assertEquals(List.of("yes"), host.answers);
    }

    @Test
    void run_comparesWordsWithoutCase() {
        final Host host = new Host("", Map.of());
        HyperScript.run("on mouseUp\n  if \"Dirt\" = \"dirt\" then\n    answer \"same\"\n  end if\nend mouseUp",
                "mouseUp", host);
        assertEquals(List.of("same"), host.answers);
    }

    @Test
    void run_readsSumsAndDifferencesFromLeftToRight() {
        final Host host = new Host("", Map.of());
        HyperScript.run("on mouseUp\n  put 10 - 3 + 2 into x\n  answer x\nend mouseUp", "mouseUp", host);
        assertEquals(List.of("9"), host.answers);
    }

    @Test
    void run_craftsAnItemWhoseNameSaysOf() {
        final Host host = new Host("", Map.of());
        HyperScript.run("on mouseUp\n  craft 2 of \"Block of Iron\"\nend mouseUp", "mouseUp", host);
        assertEquals(List.of("2 Block of Iron"), host.crafts);
    }

    @Test
    void run_refusesACraftOfLessThanOne() {
        final Host host = new Host("", Map.of());
        final HyperScript.Outcome outcome = HyperScript.run("on mouseUp\n  craft -5 of \"Dirt\"\nend mouseUp",
                "mouseUp", host);
        assertFalse(outcome.ran());
        assertTrue(host.crafts.isEmpty());
    }

    @Test
    void run_comparesOnASignOutsideTheQuotes() {
        final Host host = new Host("", Map.of());
        HyperScript.run("on mouseUp\n  if \"a=b\" = \"a=b\" then\n    answer \"same\"\n  end if\nend mouseUp",
                "mouseUp", host);
        assertEquals(List.of("same"), host.answers);
    }

    /* A stack of one card, its Item field, and the network's counts, writing down what the script does. */
    private static final class Host implements HyperScript.IHost {
        private final String item;
        private final Map<String, Long> counts;
        private final List<String> crafts = new ArrayList<>();
        private final List<String> answers = new ArrayList<>();
        private final List<Integer> moves = new ArrayList<>();

        Host(final String item, final Map<String, Long> counts) {
            this.item = item;
            this.counts = counts;
        }

        @Override public String field(final String name) {
            return name.equals("Item") ? item : "";
        }

        @Override public long countInNetwork(final String what) {
            return counts.getOrDefault(what, 0L);
        }

        @Override public void craft(final long count, final String what) {
            crafts.add(count + " " + what);
        }

        @Override public void answer(final String words) {
            answers.add(words);
        }

        @Override public void go(final int where) {
            moves.add(where);
        }
    }
}
