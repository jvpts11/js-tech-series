/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.cli.CliLine;
import java.util.List;
import org.junit.jupiter.api.Test;

final class NixGenerationTest {

    private static final NixGeneration OLD = generation(42, List.of(new NixGeneration.Held("jsc:gnome", "46"),
            new NixGeneration.Held("jsc:nextgreiql", "15"), new NixGeneration.Held("jsc:lantern", "3.0")),
            List.of("nextgreiql"), List.of("gnome"), List.of(22));
    private static final NixGeneration NEW = generation(43, List.of(new NixGeneration.Held("jsc:gnome", "46"),
            new NixGeneration.Held("jsc:harborer", "28"), new NixGeneration.Held("jsc:nextgreiql", "16"),
            new NixGeneration.Held("jsc:framer", "3.2")), List.of("harborer", "nextgreiql"), List.of("gnome"),
            List.of(22, 80));

    @Test
    void read_givesBackWhatWasWritten() {
        assertEquals(NEW, NixGeneration.read(43, NEW.text()));
    }

    @Test
    void read_takesOneThatKeptOnlyItsPrograms() {
        final NixGeneration old = NixGeneration.read(3, "built=12\npackages=jsc:vim jsc:gnome\n");
        assertEquals(12L, old.day());
        assertEquals(List.of("jsc:vim", "jsc:gnome"), old.ids());
        assertFalse(old.whole());
        assertNull(old.groups());
    }

    @Test
    void between_tellsWhatCameWentAndChanged() {
        assertEquals(List.of("+ services.harborer started", "~ nextgreiql 15 -> 16 restarted", "+ framer 3.2",
                "~ networking.firewall 80 opened", "- lantern 3.0"), told(NixChange.between(OLD, NEW)));
        assertEquals(List.of("~ nextgreiql 16 -> 15 restarted", "+ lantern 3.0", "~ networking.firewall 80 closed",
                "- services.harborer stopped", "- framer 3.2"), told(NixChange.between(NEW, OLD)));
        assertTrue(NixChange.between(NEW, NEW).isEmpty());
    }

    @Test
    void shortly_saysItInAFewWords() {
        assertEquals("the first one", NixChange.shortly(null, OLD).english());
        assertEquals("+harborer, nextgreiql 16 +framer, networking.firewall ...",
                NixChange.shortly(OLD, NEW).english());
        final NixGeneration plasma = generation(44, List.of(new NixGeneration.Held("jsc:kde_plasma", "6.4")),
                List.of(), List.of("plasma6"), List.of(22));
        assertEquals("plasma6 in place of gnome", NixChange.shortly(NEW, plasma).english());
    }

    @Test
    void list_marksTheOneTheMachineIs() {
        final List<String> rows = NixVoices.list(List.of(NEW, OLD), 42, "25.11", "6.18").stream().map(CliLine::text)
                .toList();
        assertTrue(rows.get(0).startsWith("Generation   Built"));
        assertTrue(rows.get(1).startsWith("43           Day 290, 09:02"), rows.get(1));
        assertTrue(rows.get(2).startsWith("42 current   Day 290, 09:02"), rows.get(2));
    }

    @Test
    void getting_hasAsManyLinesWhateverItIsAt() {
        final NixWork work = new NixWork(List.of(thing("linux", 140), thing("systemd", 20), thing("plasma", 900),
                thing("harborer", 160), thing("etc", 0), thing("a", 1), thing("b", 1), thing("c", 1), thing("d", 1)));
        final int lines = NixVoices.getting(work, "nixos-system-studio-25.11", 400, 0.0).size();
        for (int i = 0; i <= 10; i++) {
            assertEquals(lines, NixVoices.getting(work, "nixos-system-studio-25.11", 400, i / 10.0).size());
        }
        assertEquals(1.0, work.done(2, 1.0));
        assertEquals(0.0, work.done(0, 0.0));
        final String first = NixVoices.getting(work, "x", 400, 1.0).getFirst().text();
        assertTrue(first.contains("in the store") && first.endsWith("Mirror Server"), first);
        assertTrue(NixVoices.getting(work, "x", 400, 0.5).stream().allMatch(line -> line.text().length() <= 80));
    }

    private static List<String> told(final List<NixChange> changes) {
        return changes.stream().map(change -> (change.how().mark() + " " + change.what() + " "
                + change.note().english()).strip()).toList();
    }

    private static NixWork.Thing thing(final String name, final double size) {
        return new NixWork.Thing(name, size, NixWork.Source.MIRROR);
    }

    private static NixGeneration generation(final int number, final List<NixGeneration.Held> packages,
                                            final List<String> services, final List<String> desktops,
                                            final List<Integer> tcp) {
        return new NixGeneration(number, 290L, 542, "studio", packages, services, desktops, true, false, Boolean.TRUE,
                tcp, List.of(53), List.of("wheel"), List.of(new NixConfig.Container("museum", "webserver",
                List.of("8080:80"))), true);
    }
}
