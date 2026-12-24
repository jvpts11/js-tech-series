/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AdkPromptTest {

    @Test
    void point_givesTheWholeFillAtItsSecondCorner() {
        final AdkPrompt prompt = new AdkPrompt();
        prompt.start(new IAdkCommand.Asks("FILL", 2));
        assertEquals(AdkTexts.FIRST_CORNER, prompt.asking());
        assertNull(prompt.point(new int[] {0, 0, 0}));
        assertEquals(AdkTexts.OPPOSITE_CORNER, prompt.asking());
        final IAdkCommand.Fill fill = assertInstanceOf(IAdkCommand.Fill.class, prompt.point(new int[] {2, 0, 2}));
        assertFalse(fill.hollow());
        assertFalse(prompt.active());
    }

    @Test
    void typed_takesHollowAtTheFirstCorner() {
        final AdkPrompt prompt = new AdkPrompt();
        prompt.start(new IAdkCommand.Asks("FILL", 2));
        assertNull(prompt.typed("H", 0));
        assertNull(prompt.typed("1,1", 3));
        final IAdkCommand.Fill fill = assertInstanceOf(IAdkCommand.Fill.class, prompt.typed("4,5,6", 3));
        assertTrue(fill.hollow());
        assertEquals(3, fill.a()[1]);
    }

    @Test
    void typed_enterAtAnEraseErasesThePickedBlocks() {
        final AdkPrompt prompt = new AdkPrompt();
        prompt.start(new IAdkCommand.Asks("ERASE", 2));
        assertTrue(assertInstanceOf(IAdkCommand.Erase.class, prompt.typed("", 0)).picked());
    }

    @Test
    void typed_picksEveryBlockNoneOrTheOnesBetweenTwoCorners() {
        final AdkPrompt prompt = new AdkPrompt();
        prompt.start(new IAdkCommand.Asks("SELECT", 2));
        assertTrue(assertInstanceOf(IAdkCommand.Pick.class, prompt.typed("all", 0)).holds(9, 9, 9));
        assertFalse(prompt.active());
        prompt.start(new IAdkCommand.Asks("SELECT", 2));
        assertTrue(assertInstanceOf(IAdkCommand.Pick.class, prompt.typed("None", 0)).none());
        prompt.start(new IAdkCommand.Asks("SELECT", 2));
        assertNull(prompt.typed("4,0,4", 0));
        final IAdkCommand.Pick box = assertInstanceOf(IAdkCommand.Pick.class, prompt.typed("1,2,1", 0));
        assertTrue(box.holds(1, 1, 4) && !box.holds(1, 3, 4) && !box.holds(5, 1, 4), "between the two corners");
    }

    @Test
    void point_givesAMoveItsDisplacement() {
        final AdkPrompt prompt = new AdkPrompt();
        prompt.start(new IAdkCommand.Asks("MOVE", 2));
        prompt.point(new int[] {1, 1, 1});
        assertEquals(new IAdkCommand.Shift(2, 0, -1, false), prompt.point(new int[] {3, 1, 0}));
    }

    @Test
    void typed_wordsThatAreNoPointStopTheWaiting() {
        final AdkPrompt prompt = new AdkPrompt();
        prompt.start(new IAdkCommand.Asks("WALL", 2));
        assertInstanceOf(IAdkCommand.Unknown.class, prompt.typed("banana", 0));
        assertFalse(prompt.active());
    }
}
