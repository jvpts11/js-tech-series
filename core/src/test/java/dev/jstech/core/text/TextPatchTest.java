/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TextPatchTest {

    private static final String BASE = "one two three";

    @Test
    void between_isTheSmallestChangeThatMakesTheOther() {
        final TextPatch patch = TextPatch.between(BASE, "one twenty three");
        assertEquals("one twenty three", patch.applyTo(BASE));
        assertEquals("enty", patch.added());
        assertTrue(TextPatch.between(BASE, BASE).nothing());
    }

    @Test
    void between_repeatedLettersAreNotCountedTwice() {
        assertEquals("aaaa", TextPatch.between("aa", "aaaa").applyTo("aa"));
        assertEquals("aa", TextPatch.between("aaaa", "aa").applyTo("aaaa"));
        assertEquals("", TextPatch.between("aaaa", "").applyTo("aaaa"));
    }

    @Test
    void after_twoWritingInDifferentPlacesKeepBoth() {
        final TextPatch first = TextPatch.between(BASE, "ONE two three");
        final TextPatch second = TextPatch.between(BASE, "one two three four");
        assertEquals("ONE two three four", second.after(first).applyTo(first.applyTo(BASE)));
        assertEquals("ONE two three four", first.after(second).applyTo(second.applyTo(BASE)));
    }

    @Test
    void after_twoWritingAtTheSameSpotKeepBothInOrder() {
        final TextPatch first = new TextPatch(3, 3, "A");
        final TextPatch second = new TextPatch(3, 3, "B");
        assertEquals("oneAB two three", second.after(first).applyTo(first.applyTo(BASE)));
    }

    @Test
    void after_whatTheFirstTookOutIsNotTakenOutAgain() {
        // The first takes out "two ", the second takes out "two three" and writes something there.
        final TextPatch first = new TextPatch(4, 8, "");
        final TextPatch second = new TextPatch(4, 13, "four");
        assertEquals("one four", second.after(first).applyTo(first.applyTo(BASE)));
        // The other way round, the first's word stands and nothing past it is lost.
        assertEquals("one four", first.after(second).applyTo(second.applyTo(BASE)));
    }

    @Test
    void after_overlappingEndsLeaveWhatEachWrote() {
        final TextPatch first = new TextPatch(4, 8, "X");
        final TextPatch second = new TextPatch(6, 10, "Y");
        assertEquals("one XYree", second.after(first).applyTo(first.applyTo(BASE)));
    }

    @Test
    void whole_theLastOneToSayStands() {
        final TextPatch first = TextPatch.whole("12", "150");
        final TextPatch second = TextPatch.whole("12", "7");
        assertEquals("7", second.after(first).applyTo(first.applyTo("12")));
    }

    @Test
    void carry_movesACaretWithItsLetters() {
        final TextPatch patch = new TextPatch(4, 7, "twenty");
        assertEquals(2, patch.carry(2), "before the change it stays");
        assertEquals(12, patch.carry(9), "after it, it moves with the text");
        assertEquals(10, patch.carry(5), "inside, it ends after what was written");
    }

    @Test
    void applyTo_aTextShorterThanItWasMadeForIsNotAnError() {
        assertEquals("abX", new TextPatch(9, 12, "X").applyTo("ab"));
    }
}
