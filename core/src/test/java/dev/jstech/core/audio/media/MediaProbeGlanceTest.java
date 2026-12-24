/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.audio.media;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A glance at a recording's file says of it what reading the whole of it does. */
class MediaProbeGlanceTest {

    private static final int SERIAL = 0x1234;
    private static final int RATE = 44_100;
    private static final int FULL_PAGE = 255 * 255;

    @Test
    void glance_oggOfManyPagesReadsItsTagsAndItsLength(@TempDir final Path folder) throws IOException {
        final byte[] file = ogg("TITLE=Copper Rain", 8);
        final MediaInfo info = glanced(folder, file, "ogg");
        assertEquals(MediaProbe.probe("ogg", file), info);
        assertEquals("Copper Rain", info.tags().title());
        assertEquals(8000, info.millis());
    }

    @Test
    void glance_oggWhoseCoverRunsOnForPagesIsReadPastIt(@TempDir final Path folder) throws IOException {
        final byte[] file = ogg("METADATA_BLOCK_PICTURE=" + "x".repeat(200_000), 5);
        assertEquals(MediaProbe.probe("ogg", file), glanced(folder, file, "ogg"));
    }

    @Test
    void glance_wavWithItsTagsAfterItsSamplesReadsBoth(@TempDir final Path folder) throws IOException {
        final byte[] file = wav(RATE * 3);
        final MediaInfo info = glanced(folder, file, "wav");
        assertEquals(MediaProbe.probe("wav", file), info);
        assertEquals(3000, info.millis());
        assertEquals("Lava Light", info.tags().title());
    }

    @Test
    void glance_aFileThatIsNoRecordingIsRefused(@TempDir final Path folder) {
        assertThrows(IOException.class, () -> glanced(folder, new byte[300_000], "ogg"));
        assertThrows(IOException.class, () -> glanced(folder, new byte[300_000], "wav"));
    }

    private static MediaInfo glanced(final Path folder, final byte[] content, final String format)
            throws IOException {
        final Path file = folder.resolve("recording." + format);
        Files.write(file, content);
        return MediaProbe.glance(format, file);
    }

    /* An Ogg Vorbis file with that comment, whose {@code pages} pages of samples each last a second. */
    private static byte[] ogg(final String comment, final int pages) {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        packet(out, 0, identification());
        packet(out, 0, comments(comment));
        for (int i = 1; i <= pages; i++) {
            final byte[] lacing = new byte[200];
            Arrays.fill(lacing, (byte) 254);
            page(out, (long) i * RATE, lacing, new byte[200 * 254]);
        }
        return out.toByteArray();
    }

    /* A packet over as many pages as it takes, only the last of which says where the stream has got to. */
    private static void packet(final ByteArrayOutputStream out, final long granule, final byte[] packet) {
        int at = 0;
        while (packet.length - at >= FULL_PAGE) {
            final byte[] lacing = new byte[255];
            Arrays.fill(lacing, (byte) 255);
            page(out, -1L, lacing, Arrays.copyOfRange(packet, at, at + FULL_PAGE));
            at += FULL_PAGE;
        }
        final int left = packet.length - at;
        final byte[] lacing = new byte[left / 255 + 1];
        Arrays.fill(lacing, (byte) 255);
        lacing[lacing.length - 1] = (byte) (left % 255);
        page(out, granule, lacing, Arrays.copyOfRange(packet, at, packet.length));
    }

    private static void page(final ByteArrayOutputStream out, final long granule, final byte[] lacing,
                             final byte[] body) {
        out.writeBytes("OggS".getBytes(StandardCharsets.US_ASCII));
        out.write(0);
        out.write(0);
        le32(out, (int) granule);
        le32(out, (int) (granule >> 32));
        le32(out, SERIAL);
        le32(out, 0);
        le32(out, 0);
        out.write(lacing.length);
        out.writeBytes(lacing);
        out.writeBytes(body);
    }

    private static byte[] identification() {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(1);
        out.writeBytes("vorbis".getBytes(StandardCharsets.US_ASCII));
        le32(out, 0);
        out.write(2);
        le32(out, RATE);
        le32(out, 0);
        le32(out, 192_000);
        le32(out, 0);
        out.write(0xB8);
        out.write(1);
        return out.toByteArray();
    }

    private static byte[] comments(final String comment) {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(3);
        out.writeBytes("vorbis".getBytes(StandardCharsets.US_ASCII));
        le32(out, 0);
        le32(out, 1);
        final byte[] bytes = comment.getBytes(StandardCharsets.UTF_8);
        le32(out, bytes.length);
        out.writeBytes(bytes);
        out.write(1);
        return out.toByteArray();
    }

    /* A mono 16-bit WAV of that many frames of silence, its title in a list after them. */
    private static byte[] wav(final int frames) {
        final byte[] title = "Lava Light\0\0".getBytes(StandardCharsets.US_ASCII);
        final int data = frames * 2;
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes("RIFF".getBytes(StandardCharsets.US_ASCII));
        le32(out, 4 + 24 + 8 + data + 8 + 12 + title.length);
        out.writeBytes("WAVEfmt ".getBytes(StandardCharsets.US_ASCII));
        le32(out, 16);
        le16(out, 1);
        le16(out, 1);
        le32(out, RATE);
        le32(out, RATE * 2);
        le16(out, 2);
        le16(out, 16);
        out.writeBytes("data".getBytes(StandardCharsets.US_ASCII));
        le32(out, data);
        out.writeBytes(new byte[data]);
        out.writeBytes("LIST".getBytes(StandardCharsets.US_ASCII));
        le32(out, 12 + title.length);
        out.writeBytes("INFOINAM".getBytes(StandardCharsets.US_ASCII));
        le32(out, title.length);
        out.writeBytes(title);
        return out.toByteArray();
    }

    private static void le16(final ByteArrayOutputStream out, final int value) {
        out.write(value & 0xFF);
        out.write(value >> 8 & 0xFF);
    }

    private static void le32(final ByteArrayOutputStream out, final int value) {
        le16(out, value & 0xFFFF);
        le16(out, value >>> 16);
    }
}
