/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AdkCommandsTest {

    @Test
    void parse_readsAFillWithItsCornersAndHollow() {
        final IAdkCommand.Fill fill = assertInstanceOf(IAdkCommand.Fill.class,
                AdkCommands.parse("fill 4,5,4 4,5,8 hollow", 0));
        assertArrayEquals(new int[] {4, 5, 4}, fill.a());
        assertArrayEquals(new int[] {4, 5, 8}, fill.b());
        assertTrue(fill.hollow());
    }

    @Test
    void parse_putsATwoNumberPointOnTheLayerWorkedOn() {
        final IAdkCommand.Block block = assertInstanceOf(IAdkCommand.Block.class, AdkCommands.parse("B 3,7", 5));
        assertEquals(new IAdkCommand.Block(3, 5, 7), block);
    }

    @Test
    void parse_asksForThePointsACommandLacks() {
        assertEquals(new IAdkCommand.Asks("FILL", 2), AdkCommands.parse("FILL", 0));
        assertEquals(new IAdkCommand.Asks("MOVE", 2), AdkCommands.parse("move", 0));
        assertEquals(new IAdkCommand.Asks("ROTATE", 0), AdkCommands.parse("ROTATE 45", 0));
    }

    @Test
    void parse_readsTheWordCommands() {
        assertInstanceOf(IAdkCommand.Undo.class, AdkCommands.parse("u", 0));
        assertEquals(new IAdkCommand.Mirror(false), AdkCommands.parse("MIRROR Z", 0));
        assertEquals(new IAdkCommand.Rotate(2), AdkCommands.parse("ROTATE 180", 0));
        assertEquals(new IAdkCommand.Layer(4), AdkCommands.parse("LAYER 4", 0));
        assertEquals(new IAdkCommand.Use("spruce planks"), AdkCommands.parse("USE spruce planks", 0));
        assertEquals(new IAdkCommand.Shift(1, 0, -2, true), AdkCommands.parse("COPY 1,0,-2", 0));
        assertInstanceOf(IAdkCommand.Unknown.class, AdkCommands.parse("DANCE", 0));
    }

    @Test
    void parse_readsWhatASelectPicks() {
        assertTrue(assertInstanceOf(IAdkCommand.Pick.class, AdkCommands.parse("SELECT ALL", 0)).holds(5, 5, 5));
        assertTrue(assertInstanceOf(IAdkCommand.Pick.class, AdkCommands.parse("select 1,1 3,3", 2)).holds(2, 2, 2));
        assertEquals(new IAdkCommand.Asks("SELECT", 2), AdkCommands.parse("SELECT", 0));
    }

    @Test
    void point_refusesWhatIsNoPoint() {
        assertNull(AdkCommands.point("1,2,3,4", 0));
        assertNull(AdkCommands.point("a,b", 0));
        assertArrayEquals(new int[] {1, 9, 2}, AdkCommands.point("1,2", 9));
    }
}
