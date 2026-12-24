/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.video;

import dev.jstech.core.log.CoreLogs;
import dev.jstech.core.video.VideoEncoder;
import dev.jstech.core.video.VideoFrame;
import dev.jstech.core.video.VideoIndex;
import dev.jstech.core.video.VideoPace;
import dev.jstech.core.video.VideoShape;
import dev.jstech.core.video.VideoSound;
import dev.jstech.core.video.VideoWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Takes a video of whatever is drawn on a texture: the game's own picture for a camera, a machine's screen. It is
 * offered every picture the game draws and takes those that fall due at its pace; each comes back from the graphics
 * card a frame or two later and is made small and written to a file by threads of its own, so the game never waits.
 *
 * <p>Used on the game's thread. It ends with {@link #finish}, which says when the file is whole, or {@link #drop}.
 */
public final class VideoRecorder {

    private final VideoShape shape;
    private final VideoPace pace;
    private final int slower;
    private final Path file;
    private final FrameTaker taker;
    private final BlockingQueue<VideoFrame> empty = new ArrayBlockingQueue<>(WAITING);
    private final BlockingQueue<Step> steps = new LinkedBlockingQueue<>();
    private final CompletableFuture<VideoIndex> ended = new CompletableFuture<>();
    private volatile long written;
    private volatile boolean failed;
    private long began;
    private boolean closed;

    private static final Logger LOGGER = CoreLogs.MEDIA.logger();
    /* How many pictures may wait to be written; past that they are left out, and the pace steps down. */
    private static final int WAITING = 6;
    /* How often a whole picture is written, which is as near as watching can start: every two seconds of the video. */
    private static final int WHOLE_EVERY = 2_000;
    private static final long MILLISECOND = 1_000_000L;

    /**
     * Starts a video in {@code file}, over whatever that held.
     *
     * @param shape  its pictures' size, whose width is a multiple of eight, and the most a second it shows
     * @param pace   how many a second it takes
     * @param bits   how many bits a second of it should come to
     * @param slower how many times slower than it was taken it is shown, 1 for as it was
     */
    public VideoRecorder(final VideoShape shape, final VideoPace pace, final int bits, final int slower,
                         final Path file) {
        this.shape = shape;
        this.pace = pace;
        this.slower = Math.max(1, slower);
        this.file = file;
        this.taker = new FrameTaker(shape);
        for (int n = 0; n < WAITING; n++) {
            empty.add(new VideoFrame(shape.width(), shape.height()));
        }
        VideoHands.run("jscore-video-taker", () -> write(bits));
    }

    public VideoShape shape() {
        return shape;
    }

    /** How many pictures a second it takes now. */
    public int rate() {
        return pace.rate();
    }

    /** How many bytes its file has so far. */
    public long written() {
        return written;
    }

    /** How long it has been taken for at {@code now}, in milliseconds. */
    public int millis(final long now) {
        return began == 0L ? 0 : (int) ((now - began) / MILLISECOND);
    }

    /** Whether it could not be written, as on a disk with no room: nothing more comes of it. */
    public boolean failed() {
        return failed;
    }

    /**
     * The game drew a picture, at {@code now} by {@link System#nanoTime()}, the last of {@code drawn} this last
     * second: it is taken from {@code source} when it is due.
     */
    public void drawn(final VideoSource source, final long now, final int drawn) {
        if (closed) {
            return;
        }
        pace.drawn(drawn);
        if (pace.due(now)) {
            began = began == 0L ? now : began;
            pace.taken(now, !empty.isEmpty() && taker.ask(source, now));
        }
        taker.come(empty::poll, this::came, false);
    }

    /**
     * Ends it: what is on its way is waited for, which takes a frame or two, and the rest of the writing goes on
     * without the game.
     *
     * @param sounds what was heard while it was taken, at the times they were heard
     * @return the video once its file is whole; it fails when that could not be written or no picture ever came
     */
    public CompletableFuture<VideoIndex> finish(final List<VideoSound> sounds, final long now) {
        if (!closed) {
            closed = true;
            taker.come(empty::poll, this::came, true);
            taker.close();
            steps.add(new Step(null, 0, new End(List.copyOf(sounds), millis(now) * slower)));
        }
        return ended;
    }

    /** Ends it and throws it away, its file too. */
    public void drop() {
        if (!closed) {
            closed = true;
            taker.close();
            steps.add(new Step(null, 0, End.DROP));
        }
    }

    /* A picture came back from the card, or came with nowhere to put it. */
    private void came(@Nullable final VideoFrame frame, final long at) {
        if (frame != null) {
            steps.add(new Step(frame, (int) ((at - began) / MILLISECOND) * slower, null));
        }
    }

    /* Writes what comes until it ends: the whole life of the thread it has. */
    private void write(final int bits) {
        End end = null;
        try (VideoWriter writer = new VideoWriter(Files.newOutputStream(file), shape)) {
            final VideoEncoder encoder = new VideoEncoder(shape, bits, VideoHands.EXECUTOR, VideoHands.COUNT);
            int whole = 0;
            int last = -1;
            while (end == null) {
                final Step step = steps.take();
                end = step.end();
                if (step.frame() == null) {
                    continue;
                }
                final boolean afresh = last < 0 || step.at() - whole >= WHOLE_EVERY;
                whole = afresh ? step.at() : whole;
                final double shown = last < 0 ? 1.0 / shape.rate() : Math.min(1.0, (step.at() - last) / 1_000.0);
                writer.picture(step.at(), encoder.encode(step.frame(), Math.max(0.001, shown), afresh));
                last = step.at();
                written = writer.written();
                empty.add(step.frame());
            }
            if (end == End.DROP || last < 0) {
                ended.completeExceptionally(new IOException("a video with nothing in it"));
            } else {
                for (final VideoSound sound : end.sounds()) {
                    writer.sound(sound.slower(slower));
                }
                ended.complete(writer.finish(Math.max(last + 1, end.millis())));
            }
        } catch (final IOException | RuntimeException | Error broken) {
            // An error too, the memory running out among them: whoever took the video is waiting to be told.
            LOGGER.warn("Could not write a video", broken);
            failed = true;
            ended.completeExceptionally(broken);
        } catch (final InterruptedException stopped) {
            Thread.currentThread().interrupt();
            ended.completeExceptionally(stopped);
        }
        // Closed by now, so the file can go: nothing is left of a video nobody keeps.
        if (end == null || end == End.DROP || ended.isCompletedExceptionally()) {
            try {
                Files.deleteIfExists(file);
            } catch (final IOException kept) {
                LOGGER.debug("A video thrown away stays on the disk: {}", kept.getMessage());
            }
        }
    }

    /* What comes to the writing: a picture and when it is shown, or how it ends. */
    private record Step(@Nullable VideoFrame frame, int at, @Nullable End end) {
    }

    /* How it ends: what was heard, and how long it is shown for. */
    private record End(List<VideoSound> sounds, int millis) {

        private static final End DROP = new End(List.of(), -1);
    }
}
