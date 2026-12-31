/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class RichTextTest {

    private static final TextStyle BOLD = TextStyle.PLAIN.withBold(true);

    @Test
    void styled_changesOnlyWhatIsBetween() {
        final RichText page = RichText.of("Quarry, Day 128", TextStyle.PLAIN).styled(0, 6, one -> one.withBold(true));
        assertEquals(List.of(new RichText.Run(6, BOLD), new RichText.Run(9, TextStyle.PLAIN)), page.runs());
        assertTrue(page.styleAt(5).bold());
        assertFalse(page.styleAt(6).bold());
    }

    @Test
    void styled_joinsStretchesThatComeOutAlike() {
        final RichText page = RichText.of("rails", TextStyle.PLAIN).styled(0, 2, one -> one.withBold(true))
                .styled(2, 5, one -> one.withBold(true));
        assertEquals(List.of(new RichText.Run(5, BOLD)), page.runs());
    }

    @Test
    void following_writesWhatCameInAsItIsTyped() {
        final RichText page = RichText.of("ab", TextStyle.PLAIN).following("ab", "aXb", BOLD);
        assertEquals(List.of(new RichText.Run(1, TextStyle.PLAIN), new RichText.Run(1, BOLD),
                new RichText.Run(1, TextStyle.PLAIN)), page.runs());
    }

    @Test
    void following_leavesTheRestAsItWasWhenLettersGo() {
        final RichText page = RichText.of("bold plain", TextStyle.PLAIN).styled(0, 4, one -> one.withBold(true))
                .following("bold plain", "bo plain", TextStyle.PLAIN);
        assertEquals(new RichText.Run(2, BOLD), page.runs().getFirst());
        assertEquals(8, page.runs().stream().mapToInt(RichText.Run::length).sum());
    }

    @Test
    void following_givesANewLineTheSideOfTheOneItLeft() {
        final RichText page = RichText.of("a\nb", TextStyle.PLAIN).aligned(0, 0, TextAlign.CENTER)
                .following("a\nb", "a\n\nb", TextStyle.PLAIN);
        assertEquals(3, page.aligns().size());
        assertEquals(TextAlign.CENTER, page.alignOf(0));
        assertEquals(TextAlign.LEFT, page.alignOf(2));
    }

    @Test
    void following_keepsALineForEachOfTheText() {
        final RichText page = RichText.of("a\nb\nc", TextStyle.PLAIN).following("a\nb\nc", "", TextStyle.PLAIN);
        assertEquals(1, page.aligns().size());
        assertTrue(page.runs().isEmpty());
    }

    @Test
    void plain_saysWhetherAnythingWouldBeLostInATextFile() {
        final RichText page = RichText.of("words", TextStyle.PLAIN);
        assertTrue(page.plain());
        assertFalse(page.styled(0, 1, one -> one.withColour(0x1A4A9A)).plain());
        assertFalse(page.aligned(0, 0, TextAlign.RIGHT).plain());
    }

    @Test
    void withSize_takesTheNearestThereIs() {
        assertEquals(18, TextStyle.PLAIN.withSize(17).size());
        assertEquals(36, TextStyle.PLAIN.withSize(200).size());
        assertEquals(9, TextStyle.PLAIN.withSize(1).size());
    }
}
