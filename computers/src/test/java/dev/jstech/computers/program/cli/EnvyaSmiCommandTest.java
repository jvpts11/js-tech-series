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

import dev.jstech.computers.ai.CardReport;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnvyaSmiCommandTest {

    @Test
    void lines_drawEachBoxAsWideAsTheTerminalTakes() {
        final List<String> said = said(80, true);
        for (final String line : said) {
            assertTrue(line.isEmpty() || line.length() == 80, line.length() + ": " + line);
        }
        assertTrue(said.getFirst().startsWith("┌─ ENVYA-SMI 610.42 ─"), said.getFirst());
        assertTrue(said.getFirst().endsWith(" Espresso 14.2 ─┐"), said.getFirst());
    }

    @Test
    void lines_sayACardsHeatWattsMemoryAndWork() {
        final String card = said(80, true).get(2);
        assertTrue(card.contains(" 0   Tessera B300 58 C  1130 of 1400 W"), card);
        assertTrue(card.contains("288 of 288 GB"), card);
        assertTrue(card.contains("■■■■■■■■■■──"), card);
        assertTrue(card.endsWith(" 81% │"), card);
    }

    @Test
    void lines_sayWhatIsOnTheCards() {
        final String said = String.join("\n", said(80, true));
        assertTrue(said.contains("0,1     talk    Sales page"), said);
        assertTrue(said.contains("mira, 22K tokens"), said);
        assertTrue(said.contains("341 of 576 GB  as one, 1.3 kW, 3,480 tokens a second"), said);
        assertTrue(said.contains("envya-smi -l 1 keeps it on the screen"), said);
        assertFalse(String.join("\n", said(80, false)).contains("keeps it"), "while it loops it does not say so");
    }

    @Test
    void lines_fitANarrowerTerminal() {
        for (final String line : said(66, true)) {
            assertTrue(line.isEmpty() || line.length() == 66, line.length() + ": " + line);
        }
    }

    @Test
    void cardsOf_countsTheCardsAThingSpreadsOver() {
        final List<Long> rooms = List.of(288L, 288L, 288L);
        assertEquals(List.of(0), CardReport.cardsOf(rooms, 0L, 94L));
        assertEquals(List.of(0, 1), CardReport.cardsOf(rooms, 224L, 312L));
        assertEquals(List.of(1, 2), CardReport.cardsOf(rooms, 312L, 871L));
        assertEquals(List.of(), CardReport.cardsOf(rooms, 900L, 950L));
    }

    @Test
    void wattsAt_goesFromWhatItRestsAtToAllItDraws() {
        assertEquals(210, CardReport.wattsAt(1_400, 0));
        assertEquals(1_400, CardReport.wattsAt(1_400, 100));
        assertEquals(0, CardReport.workOf(0, 3, 9L));
    }

    private static List<String> said(final int width, final boolean once) {
        final CardReport report = new CardReport(List.of(new CardReport.Card("Tessera B300", 58, 1_130, 1_400,
                288L * 1_024L, 288L * 1_024L, 81), new CardReport.Card("Tessera B300", 41, 210, 1_400, 53L * 1_024L,
                288L * 1_024L, 0)), true, 3_480L, List.of(new CardReport.Held(List.of(0), CardReport.Kind.MODEL,
                "Diamond Forge", "", 0L, 94L * 1_024L), new CardReport.Held(List.of(0, 1), CardReport.Kind.TALK,
                "Sales page", "mira", 22_400L, 88L * 1_024L), new CardReport.Held(List.of(1), CardReport.Kind.SCREEN,
                "", "", 0L, 512L)));
        return EnvyaSmiCommand.lines(report, width, once).stream().map(CliLine::text).toList();
    }
}
