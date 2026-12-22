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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class FetchSpinTest {

    @Test
    void turn_facingTheViewerShowsTheArtWhereItIs() {
        final FetchSpin.Frame frame = FetchSpin.turn(art("###", "# #", "###"), 0.0, 0.0);
        final int middle = frame.height() / 2;
        final int centre = frame.width() / 2;
        assertNotNull(frame.at(centre - 1, middle), "the left of the ring");
        assertNull(frame.at(centre, middle), "its hole shows nothing");
        assertNotNull(frame.at(centre + 1, middle), "the right of the ring");
    }

    @Test
    void turn_faceOnShowsTheFaceLitAndNoSide() {
        final FetchSpin.Frame frame = FetchSpin.turn(art("#"), 0.0, 0.0);
        final FetchSpin.Glyph glyph = frame.at(frame.width() / 2, frame.height() / 2);
        assertNotNull(glyph);
        assertFalse(glyph.side(), "face on, the face is what shows");
        assertTrue(FetchSpin.RAMP.indexOf(glyph.shade()) > 0, "and the light falls on it");
    }

    @Test
    void turn_aQuarterTurnShowsASide() {
        final FetchSpin.Frame frame = FetchSpin.turn(art("##########"), Math.PI / 2.0, 0.0);
        boolean side = false;
        for (int y = 0; y < frame.height(); y++) {
            for (int x = 0; x < frame.width(); x++) {
                final FetchSpin.Glyph glyph = frame.at(x, y);
                side |= glyph != null && glyph.side();
            }
        }
        assertTrue(side, "turned a quarter, the relief shows its side");
    }

    @Test
    void turn_everyCellIsShadedFromTheRampInTheArtsColour() {
        final FetchSpin.Frame frame = FetchSpin.turn(List.of(List.of(new CliSpan("##", CliStyle.RED),
                new CliSpan("##", CliStyle.BLUE))), 0.7, 0.2);
        for (int y = 0; y < frame.height(); y++) {
            for (int x = 0; x < frame.width(); x++) {
                final FetchSpin.Glyph glyph = frame.at(x, y);
                if (glyph != null) {
                    assertTrue(FetchSpin.RAMP.indexOf(glyph.shade()) >= 0, "a shade of the ramp");
                    assertTrue(glyph.style() == CliStyle.RED || glyph.style() == CliStyle.BLUE, "the art's colour");
                }
            }
        }
    }

    @Test
    void turn_theFrameHasRoomForTheArtAtAnyTurn() {
        final FetchSpin.Frame frame = FetchSpin.turn(art("#####"), 0.0, 0.0);
        assertEquals(5 + 4 + 2, frame.width());
        assertEquals(1 + 2, frame.height());
        assertNull(frame.at(-1, 0), "outside it, nothing");
    }

    private static List<List<CliSpan>> art(final String... rows) {
        return Arrays.stream(rows).map(row -> List.of(new CliSpan(row, CliStyle.GREEN))).toList();
    }
}
