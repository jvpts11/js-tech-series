/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class PaintPictureTest {

    private static final int RED = 0xFFFF0000;
    private static final int BLACK = 0xFF000000;

    @Test
    void of_keepsASmallPictureAsItIs() {
        final PaintPicture picture = PaintPicture.of(2, 1, new int[] {RED, BLACK});

        assertEquals(2, picture.width());
        assertEquals(1, picture.height());
        assertArrayEquals(new int[] {RED, BLACK}, picture.argb());
    }

    @Test
    void of_bringsALargePictureDownInItsProportions() {
        final int[] wide = new int[512 * 256];
        Arrays.fill(wide, RED);

        final PaintPicture picture = PaintPicture.of(512, 256, wide);

        assertEquals(PaintPicture.MOST_SIDE, picture.width());
        assertEquals(PaintPicture.MOST_SIDE / 2, picture.height());
        assertTrue(Arrays.stream(picture.argb()).allMatch(pixel -> pixel == RED));
    }

    @Test
    void of_keepsAThinPictureAPixelTall() {
        final PaintPicture picture = PaintPicture.of(1_024, 2, new int[1_024 * 2]);

        assertEquals(1, picture.height());
    }

    @Test
    void of_leavesClearWhatIsMostlyClear() {
        final PaintPicture picture = PaintPicture.of(2, 1, new int[] {0x20FF0000, 0xE0FF0000});

        assertArrayEquals(new int[] {0, RED}, picture.argb());
    }

    @Test
    void of_refusesPixelsThatAreNotThatPicture() {
        assertThrows(IllegalArgumentException.class, () -> PaintPicture.of(3, 3, new int[8]));
        assertThrows(IllegalArgumentException.class, () -> PaintPicture.of(0, 3, new int[0]));
    }

    @Test
    void read_givesBackWhatWasFiled() {
        final PaintPicture picture = PaintPicture.of(2, 2, new int[] {RED, BLACK, BLACK, RED});

        assertArrayEquals(picture.argb(), PaintPicture.read(picture.file()).orElseThrow().argb());
        assertTrue(PaintPicture.read("not a picture").isEmpty());
    }
}
