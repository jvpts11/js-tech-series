/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Writes a video's file as it is taken: each picture as it comes, and, at the end, what is where. A file whose end was
 * never written is no video.
 */
public final class VideoWriter implements Closeable {

    private final VideoShape shape;
    private final DataOutputStream out;
    private final List<VideoIndex.Picture> pictures = new ArrayList<>();
    private final List<VideoSound> sounds = new ArrayList<>();
    private long written = VideoIndex.HEAD;

    public VideoWriter(final OutputStream file, final VideoShape shape) throws IOException {
        this.shape = shape;
        this.out = new DataOutputStream(new BufferedOutputStream(file, 1 << 16));
        VideoIndex.head(out, shape);
    }

    /**
     * Writes the picture {@code packet}, shown at {@code at} milliseconds from the first; the first is a whole one.
     *
     * @return whether there was room for it: a video holds only so many
     */
    public boolean picture(final int at, final byte[] packet) throws IOException {
        if (pictures.size() >= VideoIndex.MOST_PICTURES) {
            return false;
        }
        final boolean whole = VideoDecoder.whole(packet);
        if (pictures.isEmpty() && !whole) {
            throw new IllegalStateException("a video begins with a whole picture");
        }
        final int when = pictures.isEmpty() ? Math.max(0, at) : Math.max(pictures.getLast().at(), at);
        out.write(packet);
        pictures.add(new VideoIndex.Picture(when, written, packet.length, whole));
        written += packet.length;
        return true;
    }

    /** Keeps a sound heard while it was taken; past what a video holds it is left out. */
    public void sound(final VideoSound sound) {
        if (sounds.size() < VideoIndex.MOST_SOUNDS && !sound.sound().isEmpty()) {
            sounds.add(sound);
        }
    }

    /** How many bytes were written so far. */
    public long written() {
        return written;
    }

    /** How many pictures. */
    public int pictures() {
        return pictures.size();
    }

    /** Ends it: it is shown whole, for {@code millis}. */
    public VideoIndex finish(final int millis) throws IOException {
        return finish(0, millis);
    }

    /** Ends it, shown from {@code from} for {@code millis}. */
    public VideoIndex finish(final int from, final int millis) throws IOException {
        if (pictures.isEmpty()) {
            throw new IllegalStateException("a video of no pictures");
        }
        sounds.sort((a, b) -> Integer.compare(a.at(), b.at()));
        final VideoIndex index = new VideoIndex(shape, pictures, sounds, from, millis);
        // Counted afresh from here, as how long it is is read from the file's end.
        final DataOutputStream end = new DataOutputStream(out);
        index.write(end);
        end.flush();
        return index;
    }

    @Override
    public void close() throws IOException {
        out.close();
    }
}
