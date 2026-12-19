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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AdkFileTest {

    private static final String STONE = "minecraft:stone_bricks";
    private static final String GLASS = "minecraft:glass";

    @Test
    void read_givesBackTheDrawingWritten() {
        final AdkDrawing drawing = new AdkDrawing("Gatehouse");
        drawing.put(0, 0, 0, STONE);
        drawing.put(1, 0, 0, STONE);
        drawing.put(3, 0, 0, GLASS);
        drawing.put(2, 4, 6, STONE);
        drawing.layer(4);
        drawing.ghostBelow(true);
        drawing.view("1.000,2.000,3.000,215.00,30.00,21.000,50.0;4,1,1,0,9");
        final AdkDrawing read = AdkFile.read(AdkFile.write(drawing)).orElseThrow();
        assertEquals("Gatehouse", read.name());
        assertEquals(4, read.count());
        assertEquals(STONE, read.blockAt(1, 0, 0));
        assertNull(read.blockAt(2, 0, 0));
        assertEquals(GLASS, read.blockAt(3, 0, 0));
        assertEquals(STONE, read.blockAt(2, 4, 6));
        assertEquals(4, read.layer());
        assertTrue(read.ghostBelow());
        assertEquals(drawing.view(), read.view());
        assertFalse(read.undo());
    }

    @Test
    void write_keepsAWallOfBlocksShort() {
        final AdkDrawing drawing = new AdkDrawing("wall");
        for (int x = 0; x < 60; x++) {
            drawing.put(x, 0, 0, STONE);
        }
        assertTrue(AdkFile.write(drawing).contains("row 0 0 0 0*60"));
    }

    @Test
    void read_refusesWhatIsNoDrawing() {
        assertTrue(AdkFile.read("hello").isEmpty());
        assertTrue(AdkFile.read(AdkFile.HEADER + "\nrow 0 0 0 0*3").isEmpty());
        assertTrue(AdkFile.read(AdkFile.HEADER + "\nblock " + STONE + "\nrow 0 0 62 0*5").isEmpty());
        assertTrue(AdkFile.read(AdkFile.HEADER + "\nblock " + STONE + "\nrow 0 0 0 zero").isEmpty());
    }
}
