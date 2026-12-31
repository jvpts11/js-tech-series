/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class WindowLogTest {

    private static final String TEXT = "text";
    private static final String TAB = "tab";

    @Test
    void take_carriesAChangeOverThoseItsDesktopHadNotSeen() {
        final WindowLog log = new WindowLog();
        final Map<String, String> start = Map.of(TEXT, "hello world");
        final List<WindowChange> ana = WindowChange.between(start, Map.of(TEXT, "hello big world"));
        final List<WindowChange> bruno = WindowChange.between(start, Map.of(TEXT, "hello world!"));
        Map<String, String> machine = WindowChange.applied(start, log.take(0, ana));
        machine = WindowChange.applied(machine, log.take(0, bruno));
        assertEquals("hello big world!", machine.get(TEXT));
        assertEquals(2, log.revision());
    }

    @Test
    void take_aNumberIsNeverMendedLetterByLetter() {
        final WindowLog log = new WindowLog();
        final Map<String, String> start = Map.of(TAB, "12");
        final List<WindowChange> ana = WindowChange.between(start, Map.of(TAB, "15"));
        final List<WindowChange> bruno = WindowChange.between(start, Map.of(TAB, "17"));
        Map<String, String> machine = WindowChange.applied(start, log.take(0, ana));
        machine = WindowChange.applied(machine, log.take(0, bruno));
        assertEquals("17", machine.get(TAB), "the last one to say stands, whole");
    }

    @Test
    void take_whatWasMadeOnSomethingLongGoneIsRefused() {
        final WindowLog log = new WindowLog();
        final List<WindowChange> change = WindowChange.between(Map.of(), Map.of(TAB, "1"));
        assertNull(log.take(3, change), "it was made on what this never had");
        for (int i = 0; i < 100; i++) {
            assertNotNull(log.take(i, change));
        }
        assertNull(log.take(0, change));
    }

    @Test
    void between_tellsOfAFieldThatIsThereNoMore() {
        final List<WindowChange> changes = WindowChange.between(Map.of(TAB, "1", TEXT, "a"), Map.of(TAB, "1"));
        assertEquals(1, changes.size());
        assertTrue(changes.getFirst().gone());
        assertEquals(Map.of(TAB, "1"), WindowChange.applied(Map.of(TAB, "1", TEXT, "a"), changes));
    }

    @Test
    void copy_twoDesktopsAndTheMachineEndUpTheSame() {
        final Random dice = new Random(7);
        final WindowLog log = new WindowLog();
        final Desk ana = new Desk();
        final Desk bruno = new Desk();
        Map<String, String> machine = Map.of(TEXT, "");
        for (int turn = 0; turn < 400; turn++) {
            for (final Desk desk : List.of(ana, bruno)) {
                if (turn < 380 && dice.nextInt(3) > 0) {
                    desk.type(dice);
                }
                if (desk.sent == null) {
                    final List<WindowChange> changes = desk.copy.toTell(desk.shown);
                    if (!changes.isEmpty()) {
                        desk.sent = changes;
                        desk.sentOn = desk.copy.revision();
                    }
                }
            }
            // The machine takes one of the two at a time, and tells both.
            final Desk first = dice.nextBoolean() ? ana : bruno;
            for (final Desk desk : List.of(first, first == ana ? bruno : ana)) {
                if (desk.sent == null || turn < 380 && dice.nextInt(3) == 0) {
                    continue;
                }
                final List<WindowChange> taken = log.take(desk.sentOn, desk.sent);
                assertNotNull(taken);
                machine = WindowChange.applied(machine, taken);
                desk.sent = null;
                desk.copy.taken(taken);
                final Desk other = desk == ana ? bruno : ana;
                other.shown = other.copy.followed(taken, other.shown);
                // What the other had on its way was made on what it knew before this.
            }
        }
        assertEquals(machine, ana.shown);
        assertEquals(machine, bruno.shown);
    }

    @Test
    void state_isReadBackAsItWasWritten() {
        final Map<String, String> fields = new KeptFieldsBuilder().put(TEXT, "a\nb\tc").put(TAB, "3").fields();
        assertEquals(fields, KeptFields.of(KeptFields.stateOf(fields)));
        final String own = "a program's own words\nin lines";
        assertEquals(own, KeptFields.stateOf(KeptFields.of(own)), "one written otherwise is kept whole");
        assertEquals("", KeptFields.stateOf(KeptFields.of("")));
    }

    /* One of two desktops with the same window open. */
    private static final class Desk {

        private final WindowCopy copy = new WindowCopy(Map.of(TEXT, ""), 0);
        private Map<String, String> shown = Map.of(TEXT, "");
        private List<WindowChange> sent;
        private int sentOn;

        private void type(final Random dice) {
            final String text = this.shown.getOrDefault(TEXT, "");
            final int at = dice.nextInt(text.length() + 1);
            final boolean takesOut = text.length() > 8 && dice.nextInt(4) == 0;
            final int end = takesOut ? Math.min(text.length(), at + dice.nextInt(4)) : at;
            this.shown = Map.of(TEXT, text.substring(0, at) + (char) ('a' + dice.nextInt(26)) + text.substring(end));
        }
    }

    /* The fields of a window, in order. */
    private static final class KeptFieldsBuilder {

        private final KeptFields kept = new KeptFields();

        private KeptFieldsBuilder put(final String name, final String value) {
            this.kept.put(name, value);
            return this;
        }

        private Map<String, String> fields() {
            return KeptFields.of(this.kept.write());
        }
    }
}
