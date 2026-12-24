/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.audio.pcm;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;

/**
 * Several sources heard as one, their samples added together: the notes of a chord, each a line of its own. It goes on
 * until the longest of them has ended, and closes them all.
 */
@ApiStatus.Experimental
public final class MixSource implements IPcmSource {

    private final List<IPcmSource> sources;
    /* What is read of one source and the sum so far, kept from one read to the next. */
    private short[] one = new short[0];
    private int[] sum = new int[0];

    /**
     * @throws IllegalArgumentException when there are no sources, or they are not all of one format
     */
    public MixSource(final List<? extends IPcmSource> sources) {
        if (sources.isEmpty()) {
            throw new IllegalArgumentException("a mix has at least one source");
        }
        this.sources = List.copyOf(sources);
        final PcmFormat format = this.sources.getFirst().format();
        for (final IPcmSource source : this.sources) {
            if (!source.format().equals(format)) {
                throw new IllegalArgumentException("sources of one mix are of one format, not " + format + " and "
                        + source.format());
            }
        }
    }

    @Override
    public PcmFormat format() {
        return sources.getFirst().format();
    }

    @Override
    public int read(final short[] into, final int offset, final int length) throws IOException {
        if (one.length < length) {
            one = new short[length];
            sum = new int[length];
        }
        Arrays.fill(sum, 0, length, 0);
        int most = -1;
        for (final IPcmSource source : sources) {
            final int got = source.read(one, 0, length);
            for (int i = 0; i < got; i++) {
                sum[i] += one[i];
            }
            most = Math.max(most, got);
        }
        for (int i = 0; i < most; i++) {
            into[offset + i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, sum[i]));
        }
        return most;
    }

    @Override
    public void close() throws IOException {
        for (final IPcmSource source : sources) {
            source.close();
        }
    }
}
