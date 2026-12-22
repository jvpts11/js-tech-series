/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import java.util.concurrent.Executor;
import org.jetbrains.annotations.Nullable;

/**
 * Draws a video's pictures back from what {@link VideoEncoder} wrote, in their order: one written whole first, then
 * each from the one before. What it is given may be broken or made by hand to break it: it is refused with a
 * {@link VideoException}, never followed outside the picture. One thread at a time uses it.
 */
public final class VideoDecoder {

    private final SliceHands hands;
    private final SliceReader[] readers;
    private final BlockMap map;
    private VideoFrame drawn;
    private VideoFrame last;
    private boolean started;

    /**
     * @param executor who lends more hands than the caller's own, or null for none
     * @param hands    how many work on a picture at once
     */
    public VideoDecoder(final VideoShape shape, @Nullable final Executor executor, final int hands) {
        this.hands = new SliceHands(executor, hands);
        this.drawn = new VideoFrame(shape.width(), shape.height());
        this.last = new VideoFrame(shape.width(), shape.height());
        this.map = new BlockMap(drawn);
        this.readers = new SliceReader[this.hands.count()];
        for (int n = 0; n < readers.length; n++) {
            readers[n] = new SliceReader();
        }
    }

    /** Whether {@code packet} is a picture written whole, which can be drawn with none before it. */
    public static boolean whole(final byte[] packet) {
        return packet.length > 0 && (packet[0] & VideoEncoder.WHOLE) != 0;
    }

    /**
     * Draws the picture {@code packet} holds. What it gives is its own, and is drawn over by the next but one.
     *
     * @throws VideoException when it is no picture of this video, or needs one before it that was not drawn
     */
    public VideoFrame decode(final byte[] packet) throws VideoException {
        final int slices = map.slices();
        final int head = VideoEncoder.HEAD + VideoEncoder.SLICE_HEAD * slices;
        if (packet.length < head) {
            throw new VideoException("a picture shorter than its own head");
        }
        final boolean whole = whole(packet);
        final int coarseness = packet[1];
        if (coarseness < 0 || coarseness > Transform.COARSEST) {
            throw new VideoException("a picture kept at no coarseness there is");
        }
        if (!whole && !started) {
            throw new VideoException("a picture told by one that was never drawn");
        }
        final int[] from = new int[slices + 1];
        from[0] = head;
        for (int n = 0; n < slices; n++) {
            final int at = VideoEncoder.HEAD + VideoEncoder.SLICE_HEAD * n;
            from[n + 1] = from[n] + ((packet[at] & 0xFF) << 16 | (packet[at + 1] & 0xFF) << 8 | packet[at + 2] & 0xFF);
        }
        if (from[slices] != packet.length) {
            throw new VideoException("a picture whose slices are not as long as it says");
        }
        hands.each(slices, (slice, hand) -> readers[hand].read(packet, from[slice], from[slice + 1] - from[slice],
                coarseness, slice, whole ? null : last, drawn, map));
        started = true;
        final VideoFrame made = drawn;
        drawn = last;
        last = made;
        return made;
    }
}
