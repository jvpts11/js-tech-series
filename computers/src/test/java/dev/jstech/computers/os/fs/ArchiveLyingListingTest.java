/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.zip.Deflater;
import org.junit.jupiter.api.Test;

/** An archive whose packed text is far longer than its listing says. */
class ArchiveLyingListingTest {

    private static final int BOMB = 20_000_000;

    /* A text of the letter a, that long, packed as an archive packs one. */
    private static String packed(final int letters) {
        final Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        deflater.setInput("a".repeat(letters).getBytes(StandardCharsets.UTF_8));
        deflater.finish();
        final byte[] out = new byte[letters / 8 + 1_024];
        final int size = deflater.deflate(out);
        deflater.end();
        final byte[] exact = new byte[size];
        System.arraycopy(out, 0, exact, 0, size);
        return Base64.getEncoder().encodeToString(exact);
    }

    private static String archive(final int said, final int letters) {
        return Archive.MAGIC + "\na.txt\ttxt\t" + said + "\n\n" + packed(letters);
    }

    @Test
    void unpack_ofATextLongerThanItsListingGivesNothing() {
        assertEquals(List.of(), Archive.unpack(archive(5, BOMB)));
        assertEquals(List.of(), Archive.unpack(archive(5, 6)));
    }

    @Test
    void unpack_ofATextAsLongAsItsListingGivesItBack() {
        final List<StoredFile> out = Archive.unpack(archive(5, 5));
        assertEquals(1, out.size());
        assertTrue(out.getFirst().content().equals("aaaaa"), out.getFirst().content());
    }
}
