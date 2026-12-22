/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class FetchViewTest {

    @Test
    void parse_readsTheViewTheMachineHandsOver() {
        final int blue = CliStyle.BLUE.id();
        final int cyan = CliStyle.CYAN.id();
        final FetchView.Parsed view = FetchView.parse(String.join("\n", "T\t" + blue, "B\t" + cyan, "U\tplayer@lab",
                "L\t" + blue + "\u001F##\u001E" + cyan + "\u001F##",
                "F\tjsc.cli.fetch.label.os\tNixOS 25.05 x86_64", "X\tlater"));
        assertEquals(CliStyle.BLUE, view.title());
        assertEquals(CliStyle.CYAN, view.label());
        assertEquals("player@lab", view.user());
        assertEquals(1, view.logo().size());
        assertEquals(2, view.logo().getFirst().size());
        assertEquals(CliStyle.CYAN, view.logo().getFirst().get(1).style());
        assertEquals(List.of(new FetchView.Field("jsc.cli.fetch.label.os", "NixOS 25.05 x86_64")), view.fields());
    }

    @Test
    void parse_aReplyThatIsNoViewIsAnEmptyOne() {
        final FetchView.Parsed view = FetchView.parse("");
        assertTrue(view.logo().isEmpty());
        assertTrue(view.fields().isEmpty());
    }

    @Test
    void parse_anUnknownColourFallsBackToTheAccent() {
        assertEquals(CliStyle.ACCENT, FetchView.parse("T\tNO_SUCH_COLOUR").title());
    }

    @Test
    void names_onlyFetchsOwnScreens() {
        assertTrue(FetchView.names(FetchView.SCREEN));
        assertFalse(FetchView.names("msd:opening"));
        assertFalse(FetchView.names(null));
    }
}
