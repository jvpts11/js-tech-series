/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.audio.media;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MediaStoreDiscardTest {

    private static final int RATE = 8000;
    private static final UUID PLAYER = new UUID(3L, 3L);

    @Test
    void discard_takesTheRecordingOutAndGivesItsRoomBack(@TempDir final Path root) throws IOException {
        final MediaStore store = new MediaStore(root, new NoLedger());
        final MediaId kept = store.put(wav(RATE), "wav");
        final MediaId dropped = store.put(wav(RATE * 2), "wav");
        store.broughtBy(kept, PLAYER);
        store.broughtBy(dropped, PLAYER);
        store.discard(dropped);
        assertFalse(store.has(dropped));
        assertFalse(Files.exists(store.path(dropped)), "its file goes with it");
        assertTrue(store.has(kept), "and nothing else does");
        assertEquals(kept.bytes(), store.broughtBytes(PLAYER));
        assertEquals(1, store.size().count());
    }

    @Test
    void discard_oneTakenOutCanBeBroughtAgain(@TempDir final Path root) throws IOException {
        final MediaStore store = new MediaStore(root, new NoLedger());
        final byte[] wav = wav(RATE);
        final MediaId id = store.put(wav, "wav");
        store.discard(id);
        assertEquals(id, store.put(wav, "wav"));
        assertEquals(1000, store.info(id).millis());
    }

    /* A mono 16-bit WAV of that many frames of silence. */
    private static byte[] wav(final int frames) {
        final int data = frames * 2;
        final ByteBuffer out = ByteBuffer.allocate(44 + data).order(ByteOrder.LITTLE_ENDIAN);
        out.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36 + data);
        out.put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16).putShort((short) 1).putShort((short) 1);
        out.putInt(RATE).putInt(RATE * 2).putShort((short) 2).putShort((short) 16);
        out.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(data);
        return out.array();
    }

    /* A keeper that never had a ledger and keeps none. */
    private static final class NoLedger implements IMediaLedgerKeeper {

        @Override
        public List<MediaLedger.Entry> load() {
            return null;
        }

        @Override
        public void keep(final List<MediaLedger.Entry> entries) {
            // Nothing outlives these tests.
        }
    }
}
