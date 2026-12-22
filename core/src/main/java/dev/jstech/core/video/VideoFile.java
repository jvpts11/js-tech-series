/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;

/**
 * A video's file, open to be read: what is where in it is read once, and each picture's bytes when they are asked for.
 * A file that is no video, or that claims more than it holds, is refused.
 */
public final class VideoFile implements Closeable {

    /* The longest what is where may be: far past what a video of the most pictures and sounds says of them. */
    private static final int MOST_INDEX = 1 << 24;

    private final FileChannel channel;
    private final VideoIndex index;

    private VideoFile(final FileChannel channel, final VideoIndex index) {
        this.channel = channel;
        this.index = index;
    }

    /** @throws IOException when it does not read, or is no video */
    public static VideoFile open(final Path file) throws IOException {
        final FileChannel channel = FileChannel.open(file, StandardOpenOption.READ);
        try {
            final long size = channel.size();
            if (size < VideoIndex.HEAD + VideoIndex.FOOT) {
                throw new VideoException("a file shorter than any video's");
            }
            final VideoShape shape = VideoIndex.shapeOf(bytes(channel, 0, VideoIndex.HEAD));
            final int length = VideoIndex.footLength(bytes(channel, size - VideoIndex.FOOT, VideoIndex.FOOT));
            final long at = indexAt(size, length);
            return new VideoFile(channel, VideoIndex.read(shape, bytes(channel, at, length), at - VideoIndex.HEAD));
        } catch (final IOException broken) {
            channel.close();
            throw broken;
        }
    }

    /** What is where in the video whose whole file {@code content} is. */
    public static VideoIndex read(final byte[] content) throws IOException {
        if (content.length < VideoIndex.HEAD + VideoIndex.FOOT) {
            throw new VideoException("a file shorter than any video's");
        }
        final int length = VideoIndex.footLength(content);
        final int at = (int) indexAt(content.length, length);
        return VideoIndex.read(VideoIndex.shapeOf(content), Arrays.copyOfRange(content, at, at + length),
                at - VideoIndex.HEAD);
    }

    public VideoIndex index() {
        return index;
    }

    /** The picture numbered {@code number}, as it was written. */
    public byte[] packet(final int number) throws IOException {
        final VideoIndex.Picture picture = index.pictures().get(number);
        return bytes(channel, picture.offset(), picture.length());
    }

    /** The first picture it shows, drawn on the caller's own thread, for a small copy of it. */
    public VideoFrame first() throws IOException {
        final VideoDecoder decoder = new VideoDecoder(index.shape(), null, 1);
        final int shown = index.shownAt(0);
        VideoFrame frame = null;
        for (int n = index.wholeBefore(shown); n <= shown; n++) {
            frame = decoder.decode(packet(n));
        }
        return frame;
    }

    /**
     * Writes to {@code out} a video of this one's pictures from {@code from} to {@code to}, in milliseconds of what is
     * shown, as they are: nothing is drawn again, so it is quick and loses nothing. What it holds starts at the whole
     * picture before {@code from}, and it is shown from there on.
     */
    public VideoIndex cut(final long from, final long to, final OutputStream out) throws IOException {
        final long start = Math.max(0, Math.min(from, index.millis()));
        final long end = Math.max(start + 1, Math.min(to, index.millis()));
        final int last = index.shownAt(end - 1);
        final int first = index.wholeBefore(index.shownAt(start));
        final int began = index.pictures().get(first).at();
        final VideoWriter writer = new VideoWriter(out, index.shape());
        for (int n = first; n <= last; n++) {
            writer.picture(index.pictures().get(n).at() - began, packet(n));
        }
        final long shownFrom = index.from() + start;
        final long shownTo = index.from() + end;
        for (final VideoSound sound : index.sounds()) {
            // What began before the cut and went on past it is heard from the cut's start.
            final long starts = Math.max(sound.at(), sound.loops() ? shownFrom : sound.at());
            final long ends = Math.min(sound.at() + (long) sound.lasts(), shownTo);
            if (starts >= shownFrom && starts < ends) {
                writer.sound(sound.heard((int) (starts - began), (int) (ends - starts)));
            }
        }
        final VideoIndex cut = writer.finish((int) (shownFrom - began), (int) (end - start));
        out.flush();
        return cut;
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }

    private static long indexAt(final long size, final int length) throws VideoException {
        final long at = size - VideoIndex.FOOT - length;
        if (length <= 0 || length > MOST_INDEX || at <= VideoIndex.HEAD) {
            throw new VideoException("a video that does not say what is where in it");
        }
        return at;
    }

    private static byte[] bytes(final FileChannel channel, final long at, final int length) throws IOException {
        final ByteBuffer buffer = ByteBuffer.allocate(length);
        while (buffer.hasRemaining()) {
            if (channel.read(buffer, at + buffer.position()) < 0) {
                throw new EOFException("a video cut short");
            }
        }
        return buffer.array();
    }
}
