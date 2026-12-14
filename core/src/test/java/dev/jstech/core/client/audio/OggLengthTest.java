/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.audio;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OggLengthTest {

    private static final int RATE = 44_100;

    @Test
    void millis_readsTheLastPagesGranuleOverTheRate() {
        final byte[] ogg = file(page(0L, identification(RATE)), page(441_000L, new byte[40]),
                page(2_352_000L, new byte[40]));
        assertEquals(53_333L, OggLength.millis(ogg));
    }

    @Test
    void millis_stepsBackOverALastPageOnWhichNoPacketEnds() {
        final byte[] ogg = file(page(0L, identification(RATE)), page(882_000L, new byte[40]), page(-1L, new byte[40]));
        assertEquals(20_000L, OggLength.millis(ogg));
    }

    @Test
    void millis_isUnknownForBytesThatAreNotVorbis() {
        assertEquals(OggLength.UNKNOWN, OggLength.millis(new byte[]{1, 2, 3, 4, 5, 6, 7, 8}));
        assertEquals(OggLength.UNKNOWN, OggLength.millis(file(page(0L, new byte[30]), page(1000L, new byte[30]))));
    }

    @Test
    void millis_isUnknownForARateOfNothing() {
        assertEquals(OggLength.UNKNOWN, OggLength.millis(file(page(0L, identification(0)), page(1000L, new byte[8]))));
    }

    /* The Vorbis identification packet: its marker, version 0, one channel, the rate. */
    private static byte[] identification(final int rate) {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(1);
        out.writeBytes("vorbis".getBytes());
        out.writeBytes(new byte[4]);
        out.write(1);
        out.writeBytes(littleEndian(rate, 4));
        out.writeBytes(new byte[16]);
        return out.toByteArray();
    }

    /* A page: its capture pattern, version, type, granule position, serial, sequence, checksum, one segment. */
    private static byte[] page(final long granule, final byte[] body) {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes("OggS".getBytes());
        out.write(0);
        out.write(0);
        out.writeBytes(littleEndian(granule, 8));
        out.writeBytes(new byte[12]);
        out.write(1);
        out.write(body.length);
        out.writeBytes(body);
        return out.toByteArray();
    }

    private static byte[] file(final byte[]... pages) {
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (final byte[] page : pages) {
            out.writeBytes(page);
        }
        return out.toByteArray();
    }

    private static byte[] littleEndian(final long value, final int bytes) {
        final byte[] out = new byte[bytes];
        for (int i = 0; i < bytes; i++) {
            out[i] = (byte) (value >>> (8 * i));
        }
        return out;
    }
}
