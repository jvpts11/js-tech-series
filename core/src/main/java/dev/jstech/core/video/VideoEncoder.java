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
 * Makes a video's pictures small, one after another: most are told as the last one's pixels moved, and one in a while
 * whole, which is where watching can start from. How coarsely each is kept follows the bits a second asked for, so a
 * still scene comes sharp and a turn of the head does not swell the file.
 *
 * <p>One thread at a time uses it; the rows of a picture are shared among the hands it is given, so a large picture is
 * done in the time a game gives it.
 */
public final class VideoEncoder {

    /** Bit of a packet's first byte: a picture written whole, with none before it. */
    static final int WHOLE = 1;
    /** What a packet begins with: its kind and its coarseness; then three bytes a slice, how long each is. */
    static final int HEAD = 2;
    static final int SLICE_HEAD = 3;

    private final VideoShape shape;
    private final SliceHands hands;
    private final RateKeeper rate;
    private final SliceWriter[] slices;
    private final BlockMap map;
    private final MotionGuide guide;
    private VideoFrame drawn;
    private VideoFrame last;
    private boolean started;

    /**
     * @param bitsASecond how many bits a second of the video should come to
     * @param executor    who lends more hands than the caller's own, or null for none
     * @param hands       how many work on a picture at once
     */
    public VideoEncoder(final VideoShape shape, final int bitsASecond, @Nullable final Executor executor,
                        final int hands) {
        this.shape = shape;
        this.hands = new SliceHands(executor, hands);
        this.rate = new RateKeeper(bitsASecond);
        this.drawn = new VideoFrame(shape.width(), shape.height());
        this.last = new VideoFrame(shape.width(), shape.height());
        this.map = new BlockMap(drawn);
        this.guide = new MotionGuide(drawn);
        this.slices = new SliceWriter[map.slices()];
        for (int n = 0; n < slices.length; n++) {
            slices[n] = new SliceWriter();
        }
    }

    /**
     * How many bits a second a video of that shape is worth keeping at: enough that a walk through a world looks as it
     * did, by what its pictures' size and number ask for.
     */
    public static int worth(final VideoShape shape) {
        final double pixels = (double) shape.width() * shape.height();
        return (int) (720.0 * Math.pow(pixels, 0.62) * Math.pow(shape.rate() / 30.0, 0.6));
    }

    /**
     * The picture as it is written.
     *
     * @param picture of this video's shape
     * @param seconds how long it is shown, about: its share of the bits
     * @param whole   whether it is written with none before it; the first always is
     */
    public byte[] encode(final VideoFrame picture, final double seconds, final boolean whole) {
        if (picture.width() != shape.width() || picture.height() != shape.height()) {
            throw new IllegalArgumentException("a picture of another shape than its video");
        }
        final boolean afresh = whole || !started;
        final int coarseness = rate.next(seconds, afresh);
        guide.next();
        try {
            hands.each(slices.length, (slice, hand) -> {
                guide.take(picture, slice);
                if (!afresh) {
                    guide.look(slice);
                }
                slices[slice].write(picture, coarseness, slice, afresh ? null : last, drawn, map, guide);
            });
        } catch (final VideoException impossible) {
            throw new IllegalStateException(impossible);
        }
        started = true;
        final VideoFrame made = drawn;
        drawn = last;
        last = made;
        final byte[] packet = packet(afresh, coarseness);
        rate.came(packet.length * 8, seconds, afresh, coarseness);
        return packet;
    }

    /** The last picture as a reader draws it: what became of it. */
    public VideoFrame drawn() {
        return last;
    }

    private byte[] packet(final boolean whole, final int coarseness) {
        int size = HEAD + SLICE_HEAD * slices.length;
        for (final SliceWriter slice : slices) {
            size += slice.size();
        }
        final byte[] packet = new byte[size];
        packet[0] = (byte) (whole ? WHOLE : 0);
        packet[1] = (byte) coarseness;
        int head = HEAD;
        int at = HEAD + SLICE_HEAD * slices.length;
        for (final SliceWriter slice : slices) {
            final int length = slice.size();
            packet[head++] = (byte) (length >> 16);
            packet[head++] = (byte) (length >> 8);
            packet[head++] = (byte) length;
            System.arraycopy(slice.bytes(), 0, packet, at, length);
            at += length;
        }
        return packet;
    }
}
