/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.audio.pcm;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

class MixSourceTest {

    @Test
    void read_addsTheSourcesAndGoesOnUntilTheLongestEnds() throws IOException {
        final MixSource mix = new MixSource(List.of(source(1, 2, 3, 4, 5), source(10, 20)));
        final short[] into = new short[8];

        assertEquals(3, mix.read(into, 1, 3));
        assertArrayEquals(new short[] {0, 11, 22, 3, 0, 0, 0, 0}, into);
        assertEquals(2, mix.read(into, 0, 8));
        assertEquals(4, into[0]);
        assertEquals(5, into[1]);
        assertEquals(-1, mix.read(into, 0, 8));
    }

    @Test
    void read_holdsASumTooLoudAtTheLoudestThereIs() throws IOException {
        final MixSource mix = new MixSource(List.of(source(30_000, -30_000), source(30_000, -30_000)));
        final short[] into = new short[2];

        assertEquals(2, mix.read(into, 0, 2));
        assertArrayEquals(new short[] {Short.MAX_VALUE, Short.MIN_VALUE}, into);
    }

    @Test
    void close_closesEverySource() throws IOException {
        final Samples first = source(1);
        final Samples second = source(2);

        new MixSource(List.of(first, second)).close();

        assertTrue(first.closed && second.closed);
    }

    @Test
    void mix_refusesNoSourcesAndSourcesOfTwoFormats() {
        assertThrows(IllegalArgumentException.class, () -> new MixSource(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new MixSource(List.of(source(1),
                new Samples(new PcmFormat(44_100, 2), new short[] {1, 1}))));
    }

    private static Samples source(final int... samples) {
        final short[] made = new short[samples.length];
        for (int i = 0; i < samples.length; i++) {
            made[i] = (short) samples[i];
        }
        return new Samples(PcmFormat.SYNTH, made);
    }

    /* Samples written down beforehand, which remember being closed. */
    private static final class Samples implements IPcmSource {

        private final PcmFormat format;
        private final short[] samples;
        private int at;
        private boolean closed;

        Samples(final PcmFormat format, final short[] samples) {
            this.format = format;
            this.samples = samples;
        }

        @Override
        public PcmFormat format() {
            return format;
        }

        @Override
        public int read(final short[] into, final int offset, final int length) {
            if (at >= samples.length) {
                return -1;
            }
            final int count = Math.min(length, samples.length - at);
            System.arraycopy(samples, at, into, offset, count);
            at += count;
            return count;
        }

        @Override
        public void close() {
            closed = true;
        }
    }
}
