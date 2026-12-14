/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.audio;

/**
 * How long an Ogg Vorbis file plays, read from its bytes without decoding a sample: its rate from the identification
 * header at its start, and the count of samples from the granule position of its last page, which a Vorbis stream
 * sets to the number of samples played by the end of that page.
 */
final class OggLength {

    /** What a file is said to last when it cannot be read as an Ogg Vorbis file. */
    static final long UNKNOWN = -1L;

    private static final byte[] PAGE = {'O', 'g', 'g', 'S'};
    private static final byte[] IDENTIFICATION = {1, 'v', 'o', 'r', 'b', 'i', 's'};
    /** The identification header's rate, after its version (4 bytes) and its count of channels (1). */
    private static final int RATE_AFTER = IDENTIFICATION.length + 5;
    private static final int GRANULE_AFTER = 6;
    /** How far into the file the identification header is looked for: it is in the first page. */
    private static final int HEADER_SEARCH = 256;

    private OggLength() {
    }

    /** How many milliseconds the file plays, or {@link #UNKNOWN}. */
    static long millis(final byte[] ogg) {
        final int id = find(ogg, IDENTIFICATION, 0, Math.min(ogg.length, HEADER_SEARCH));
        if (id < 0 || id + RATE_AFTER + 4 > ogg.length) {
            return UNKNOWN;
        }
        final long rate = littleEndian(ogg, id + RATE_AFTER, 4);
        if (rate <= 0) {
            return UNKNOWN;
        }
        for (int at = lastPage(ogg, ogg.length); at >= 0; at = lastPage(ogg, at)) {
            if (at + GRANULE_AFTER + 8 > ogg.length) {
                continue;
            }
            final long samples = littleEndian(ogg, at + GRANULE_AFTER, 8);
            // A page on which no packet ends carries -1; the one before it says where the stream had got to.
            if (samples > 0) {
                return samples * 1000L / rate;
            }
        }
        return UNKNOWN;
    }

    /* Where the last page beginning before {@code before} starts, or -1. */
    private static int lastPage(final byte[] ogg, final int before) {
        for (int at = before - PAGE.length; at >= 0; at--) {
            if (matches(ogg, PAGE, at)) {
                return at;
            }
        }
        return -1;
    }

    private static int find(final byte[] in, final byte[] what, final int from, final int to) {
        for (int at = from; at + what.length <= to; at++) {
            if (matches(in, what, at)) {
                return at;
            }
        }
        return -1;
    }

    private static boolean matches(final byte[] in, final byte[] what, final int at) {
        for (int i = 0; i < what.length; i++) {
            if (in[at + i] != what[i]) {
                return false;
            }
        }
        return true;
    }

    private static long littleEndian(final byte[] in, final int at, final int bytes) {
        long value = 0L;
        for (int i = bytes - 1; i >= 0; i--) {
            value = value << 8 | (in[at + i] & 0xFFL);
        }
        return value;
    }
}
