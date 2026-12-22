/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * What is where in a video's file: its shape, when each of its pictures is shown and where it is written, the sounds
 * heard with them, and from when to when it is shown, which is less than all it holds in one that was cut.
 *
 * <p>The file is its mark and its shape, then the pictures one after another, then this, then how long this is and the
 * mark again: it is written in one pass, and read from its end.
 *
 * @param shape    its pictures' size and rate
 * @param pictures its pictures, in the order they are shown and written in
 * @param sounds   the sounds heard with them, in the order they begin
 * @param from     when it is shown from, in milliseconds from its first picture
 * @param millis   how long it is shown for
 */
public record VideoIndex(VideoShape shape, List<Picture> pictures, List<VideoSound> sounds, int from, int millis) {

    /** The extension its files are kept by. */
    public static final String FORMAT = "jsv";
    /** The most pictures one holds: an hour of the most a second. */
    static final int MOST_PICTURES = 1 << 20;
    /** The most sounds one holds. */
    public static final int MOST_SOUNDS = 1 << 14;
    /** The mark a file begins and ends with. */
    static final int MARK = 'J' << 24 | 'S' << 16 | 'T' << 8 | 'V';
    /** How long what comes before the pictures is, and what comes after this. */
    static final int HEAD = 10;
    static final int FOOT = 8;

    private static final int VERSION = 1;

    public VideoIndex {
        pictures = List.copyOf(pictures);
        sounds = List.copyOf(sounds);
    }

    /**
     * One picture of it.
     *
     * @param at     when it is shown, in milliseconds from the first
     * @param offset where in the file it is written
     * @param length how many bytes it takes
     * @param whole  whether it can be drawn with none before it
     */
    public record Picture(int at, long offset, int length, boolean whole) {
    }

    /** The picture shown at {@code time}, in milliseconds from {@link #from}: the last that has begun. */
    public int shownAt(final long time) {
        final long when = time + from;
        int low = 0;
        int high = pictures.size() - 1;
        while (low < high) {
            final int middle = (low + high + 1) >>> 1;
            if (pictures.get(middle).at() <= when) {
                low = middle;
            } else {
                high = middle - 1;
            }
        }
        return low;
    }

    /** The last picture written whole up to the one numbered {@code number}: where drawing it has to start. */
    public int wholeBefore(final int number) {
        int at = Math.min(number, pictures.size() - 1);
        while (at > 0 && !pictures.get(at).whole()) {
            at--;
        }
        return at;
    }

    /** How long this is once written, with its foot. */
    static int footLength(final byte[] foot) throws VideoException {
        final int at = foot.length - FOOT;
        if (at < 0 || word(foot, at + 4) != MARK) {
            throw new VideoException("a file that does not end as a video's");
        }
        return word(foot, at);
    }

    static void head(final DataOutputStream out, final VideoShape shape) throws IOException {
        out.writeInt(MARK);
        out.writeByte(VERSION);
        out.writeShort(shape.width());
        out.writeShort(shape.height());
        out.writeByte(shape.rate());
    }

    /** The shape of the video whose file begins with {@code head}. */
    public static VideoShape shapeOf(final byte[] head) throws VideoException {
        if (head.length < HEAD || word(head, 0) != MARK || head[4] != VERSION) {
            throw new VideoException("a file that does not begin as a video's");
        }
        try {
            return new VideoShape((head[5] & 0xFF) << 8 | head[6] & 0xFF, (head[7] & 0xFF) << 8 | head[8] & 0xFF,
                    head[9] & 0xFF);
        } catch (final IllegalArgumentException none) {
            throw new VideoException(none.getMessage());
        }
    }

    void write(final DataOutputStream out) throws IOException {
        final int start = out.size();
        out.writeInt(from);
        out.writeInt(millis);
        out.writeInt(pictures.size());
        for (final Picture picture : pictures) {
            out.writeInt(picture.at());
            out.writeInt(picture.whole() ? -picture.length() : picture.length());
        }
        out.writeInt(sounds.size());
        for (final VideoSound sound : sounds) {
            sound.write(out);
        }
        out.writeInt(out.size() - start);
        out.writeInt(MARK);
    }

    /**
     * Reads what {@link #write} wrote.
     *
     * @param shape   the video's
     * @param bytes   from its first byte
     * @param written how many bytes of pictures the file has, which every one of them has to be in
     */
    static VideoIndex read(final VideoShape shape, final byte[] bytes, final long written) throws IOException {
        final DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes));
        final int from = in.readInt();
        final int millis = in.readInt();
        final int count = in.readInt();
        if (from < 0 || millis < 0 || count < 1 || count > MOST_PICTURES || count > bytes.length / 8) {
            throw new VideoException("a video of " + count + " pictures");
        }
        final List<Picture> pictures = new ArrayList<>(count);
        long offset = HEAD;
        int before = 0;
        for (int n = 0; n < count; n++) {
            final int at = in.readInt();
            final int length = in.readInt();
            final boolean whole = length < 0;
            final int size = Math.abs(length);
            if (at < before || size <= 0 || offset + size > HEAD + written || n == 0 && !whole) {
                throw new VideoException("a video whose pictures are not where it says");
            }
            pictures.add(new Picture(at, offset, size, whole));
            before = at;
            offset += size;
        }
        final int heard = in.readInt();
        if (heard < 0 || heard > MOST_SOUNDS) {
            throw new VideoException("a video with " + heard + " sounds");
        }
        final List<VideoSound> sounds = new ArrayList<>(heard);
        for (int n = 0; n < heard; n++) {
            sounds.add(VideoSound.read(in));
        }
        return new VideoIndex(shape, pictures, sounds, from, millis);
    }

    private static int word(final byte[] bytes, final int at) {
        return (bytes[at] & 0xFF) << 24 | (bytes[at + 1] & 0xFF) << 16 | (bytes[at + 2] & 0xFF) << 8
                | bytes[at + 3] & 0xFF;
    }
}
