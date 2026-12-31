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
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.edit.CodeRuns;
import java.util.List;
import org.junit.jupiter.api.Test;

final class NixTypingTest {

    @Test
    void ending_endsAnOptionAsFarAsItIsCertain() {
        assertEquals(new NixTyping.Ending("stName", List.of()), ending("{\n  networking.ho"));
        assertEquals("vices.", ending("{\n  ser").add());
        assertEquals("", ending("{\n  nothing.of.the.kind").add());
        assertEquals(List.of("services.desktopManager.gnome.", "services.desktopManager.plasma6."),
                ending("{\n  services.desktopManager.").choices());
    }

    @Test
    void ending_knowsTheBracesItStandsIn() {
        assertEquals(new NixTyping.Ending("able", List.of()),
                ending("{\n  services.nextgreiql = {\n    en"));
        assertTrue(ending("{\n  services.nextgreiql = { enable = true; };\n  networking.").choices()
                .contains("networking.hostName"));
    }

    @Test
    void ending_endsAProgramInAListOfThem() {
        assertEquals(new NixTyping.Ending("ot", List.of()), ending("{ environment.systemPackages = with pkgs; [ vim kn"));
        assertEquals("", ending("{ networking.firewall.allowedTCPPorts = [ kn").add());
        assertEquals("ue", ending("{ services.openssh.enable = tr").add());
    }

    @Test
    void colours_tellTheKindsOfWordsApart() {
        final List<CodeRuns.Span> spans = NixTyping.colours("# a note\n{ a.b = [ 22 vim ]; c = \"x\"; d = true; }\n");
        assertTrue(spans.contains(new CodeRuns.Span(1, 1, 8, CodeRuns.Ink.COMMENT)));
        assertTrue(spans.contains(new CodeRuns.Span(2, 11, 2, CodeRuns.Ink.NUMBER)));
        assertTrue(spans.contains(new CodeRuns.Span(2, 14, 3, CodeRuns.Ink.NAME)));
        assertTrue(spans.contains(new CodeRuns.Span(2, 25, 3, CodeRuns.Ink.TEXT)));
        assertTrue(spans.contains(new CodeRuns.Span(2, 34, 4, CodeRuns.Ink.KEYWORD)));
    }

    @Test
    void is_onlyAMachinesOwnFiles() {
        assertTrue(NixTyping.is("live:/mnt/etc/nixos/configuration.nix"));
        assertTrue(NixTyping.is("C:\\etc\\nixos\\desk.nix"));
        assertFalse(NixTyping.is("C:/home/player/notes.nix"));
    }

    private static NixTyping.Ending ending(final String before) {
        return NixTyping.ending(new NixOptions(new Shelf()), before);
    }

    private static final class Shelf implements INixShelf {

        @Override
        public List<Entry> desktops() {
            return List.of(new Entry("gnome", "jsc:gnome", "1", 0, false),
                    new Entry("plasma6", "jsc:kde_plasma", "1", 0, false));
        }

        @Override
        public List<Entry> services() {
            return List.of(new Entry("nextgreiql", "jsc:nextgreiql", "1", 0, true));
        }

        @Override
        public Entry program(final String name) {
            return this.programs().contains(name) ? new Entry(name, "jsc:" + name, "1", 0, false) : null;
        }

        @Override
        public List<String> programs() {
            return List.of("vim", "knot");
        }
    }
}
