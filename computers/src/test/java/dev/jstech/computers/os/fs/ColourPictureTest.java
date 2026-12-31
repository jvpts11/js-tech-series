/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.zip.Deflater;
import org.junit.jupiter.api.Test;

class ColourPictureTest {

    /* Two by two: an orange of its own, nothing, a blue of its own, the orange again. */
    private static final String OWN = ColourPicture.MAGIC + "\n2 2\n"
            + packed(new byte[] {(byte) 0xF1, (byte) 0x93, 0x17, 0x12, 0x34, 0x56}) + "\n" + packed(new byte[] {1, 0, 2, 1});

    @Test
    void decode_readsAPaletteOfThePicturesOwn() {
        final ColourPicture picture = ColourPicture.decode(OWN);
        assertEquals(2, picture.width());
        assertEquals(2, picture.height());
        assertArrayEquals(new int[] {0xFFF19317, 0, 0xFF123456, 0xFFF19317}, picture.argb());
    }

    @Test
    void decode_readsWhatPaintWrites() {
        final PixImage drawn = new PixImage(3, 1);
        drawn.set(1, 0, 8);
        assertArrayEquals(new int[] {0, 0xFFFFFFFF, 0}, ColourPicture.decode(drawn.encode()).argb());
    }

    @Test
    void decode_inPaintGivesTheNearestColoursItHas() {
        final PixImage opened = PixImage.decode(OWN);
        assertEquals(PixImage.nearest(0xF19317), opened.get(0, 0));
        assertTrue(PixImage.isTransparent(opened.get(1, 0)));
        assertEquals(PixImage.nearest(0x123456), opened.get(0, 1));
    }

    @Test
    void decode_refusesWhatIsNoPicture() {
        assertNull(ColourPicture.decode(null));
        assertNull(ColourPicture.decode("a page"));
        assertNull(ColourPicture.decode(ColourPicture.MAGIC));
        assertNull(ColourPicture.decode(ColourPicture.MAGIC + "\n2 2\nAAAA\nAAAA"));
        assertNull(ColourPicture.decode(OWN.replace("2 2", "900 900")));
        assertNull(ColourPicture.decode(OWN.replace("2 2", "2 3")), "fewer dots than it says it has");
        assertTrue(ColourPicture.is(OWN) && ColourPicture.is(new PixImage(1, 1).encode()));
        assertFalse(ColourPicture.is("a page") || ColourPicture.is(null));
    }

    private static String packed(final byte[] bytes) {
        final Deflater deflater = new Deflater();
        deflater.setInput(bytes);
        deflater.finish();
        final byte[] buffer = new byte[256];
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(buffer, 0, deflater.deflate(buffer));
        deflater.end();
        return Base64.getEncoder().encodeToString(out.toByteArray());
    }
}
