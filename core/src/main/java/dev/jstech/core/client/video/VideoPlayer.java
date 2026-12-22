/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.video;

import dev.jstech.core.audio.AudioChannel;
import dev.jstech.core.log.CoreLogs;
import dev.jstech.core.video.VideoDecoder;
import dev.jstech.core.video.VideoFile;
import dev.jstech.core.video.VideoFrame;
import dev.jstech.core.video.VideoIndex;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;
import java.util.function.DoubleSupplier;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Plays a video's file on a screen: its pictures drawn a little ahead by threads of its own and shown when their time
 * comes, its sounds heard with them, paused, gone back and forward in like any player's. Whoever draws it asks for its
 * texture each frame; a player nobody asks for a while pauses, and then lets its file go.
 *
 * <p>Used on the game's thread. It must be closed, or left unasked for.
 */
public final class VideoPlayer implements AutoCloseable {

    private final Path path;
    private final VideoSoundTrack sounds;
    private final VideoTexture texture = new VideoTexture();
    /* What was drawn ahead and waits for its time; and what was shown and may be drawn over. */
    private final BlockingDeque<Drawn> ahead = new LinkedBlockingDeque<>(AHEAD);
    private final BlockingDeque<VideoFrame> spare = new LinkedBlockingDeque<>();
    @Nullable
    private volatile VideoIndex index;
    private volatile boolean broken;
    private volatile boolean closed;
    /* Where drawing has to go from: its time in the video, and its number, which is new each time it is asked. */
    private volatile Jump jump = new Jump(0, 0L);
    /* The time it stood at when it last started, paused or jumped, and when that was; the drawing thread reads them. */
    private volatile boolean playing;
    private volatile long stoodAt;
    private volatile long since;
    /* Whether what the video is was seen to have come, which playing counts its time from. */
    private boolean read;
    private long asked;

    private static final Logger LOGGER = CoreLogs.MEDIA.logger();
    private static final List<VideoPlayer> OPEN = new ArrayList<>();
    /* How many pictures are drawn ahead. */
    private static final int AHEAD = 5;
    private static final long MILLISECOND = 1_000_000L;
    /* Not asked for this long, in milliseconds, it pauses; and this long, it is closed. */
    private static final long UNSEEN = 1_000L;
    private static final long FORGOTTEN = 20_000L;
    /* This far behind its time, in milliseconds, it leaves out what is between and goes on from the next whole one. */
    private static final long TOO_LATE = 700L;

    /**
     * Opens the video in {@code file}, paused at its first picture, which comes in a moment.
     *
     * @param channel what the player sets its sounds' volume by
     * @param volume  how loud the machine it plays on is, from 0 to 1, asked as it plays
     */
    public VideoPlayer(final Path file, final AudioChannel channel, final DoubleSupplier volume) {
        this.path = file;
        this.sounds = new VideoSoundTrack(channel, volume);
        this.asked = now();
        OPEN.add(this);
        VideoHands.run("jscore-video-player", this::draw);
    }

    /** Once a tick: the players nobody draws any more pause, then close; the others' sounds keep up with them. */
    @ApiStatus.Internal
    public static void tick() {
        final long now = now();
        for (final VideoPlayer player : List.copyOf(OPEN)) {
            if (now - player.asked > FORGOTTEN) {
                player.close();
            } else if (now - player.asked > UNSEEN) {
                player.pause();
            } else {
                player.keepUp();
            }
        }
    }

    /** Lets every player go, as the player's game leaves its world. */
    @ApiStatus.Internal
    public static void closeAll() {
        List.copyOf(OPEN).forEach(VideoPlayer::close);
    }

    /** What the video is, or null while its file is being read. */
    @Nullable
    public VideoIndex index() {
        return index;
    }

    /** Whether its file is no video, or a broken one: it shows nothing. */
    public boolean broken() {
        return broken;
    }

    public boolean closed() {
        return closed;
    }

    /** How long it is, in milliseconds; 0 while its file is being read. */
    public int millis() {
        final VideoIndex known = index;
        return known == null ? 0 : known.millis();
    }

    /** Where it is, in milliseconds from its start. */
    public int position() {
        final long at = playing ? stoodAt + now() - since : stoodAt;
        return (int) Math.max(0, Math.min(millis(), at));
    }

    public boolean playing() {
        return playing && position() < millis();
    }

    /** Whether it has come to its end. */
    public boolean over() {
        return millis() > 0 && position() >= millis();
    }

    /** Goes on from where it is, or from its start when it is at its end. */
    public void play() {
        if (over()) {
            seek(0);
        }
        if (!playing) {
            playing = true;
            since = now();
            sounds.from(index, position());
        }
    }

    public void pause() {
        stoodAt = position();
        playing = false;
        sounds.stop();
    }

    /** Goes to {@code time}, in milliseconds from its start, going on if it was playing. */
    public void seek(final int time) {
        stoodAt = Math.max(0, Math.min(millis(), time));
        since = now();
        jump = new Jump(jump.number() + 1, stoodAt);
        sounds.stop();
        if (playing) {
            sounds.from(index, (int) stoodAt);
        }
    }

    /** The texture of the picture it is at now, asked for each time it is drawn. */
    public VideoTexture picture() {
        asked = now();
        if (!read && index != null) {
            read = true;
            since = asked;
            if (playing) {
                sounds.from(index, position());
            }
        }
        final Jump wanted = jump;
        final long at = position();
        VideoFrame shown = null;
        while (true) {
            final Drawn next = ahead.peekFirst();
            if (next == null) {
                break;
            }
            // The first after a jump is shown at once, whatever its time: it is the picture the jump went to.
            if (next.jump() == wanted.number() && next.at() > at && !next.first()) {
                break;
            }
            ahead.pollFirst();
            if (shown != null) {
                spare.add(shown);
            }
            shown = next.jump() == wanted.number() ? next.frame() : null;
            if (shown == null) {
                spare.add(next.frame());
            }
        }
        if (shown != null) {
            texture.show(shown);
            spare.add(shown);
        }
        return texture;
    }

    @Override
    public void close() {
        if (!closed) {
            closed = true;
            playing = false;
            sounds.stop();
            texture.close();
            OPEN.remove(this);
        }
    }

    private void keepUp() {
        if (playing && over()) {
            pause();
        } else if (playing) {
            sounds.at(position());
        }
    }

    /* Draws the video's pictures ahead of their time until it is closed: the whole life of the thread it has. */
    private void draw() {
        try (VideoFile file = VideoFile.open(path)) {
            final VideoIndex known = file.index();
            index = known;
            final VideoDecoder decoder = new VideoDecoder(known.shape(), VideoHands.EXECUTOR, VideoHands.COUNT);
            int number = -1;
            int next = 0;
            int first = 0;
            while (!closed) {
                final Jump wanted = jump;
                if (wanted.number() != number) {
                    number = wanted.number();
                    first = known.shownAt(wanted.to());
                    next = known.wholeBefore(first);
                }
                if (next >= known.pictures().size()) {
                    Thread.sleep(10L);
                    continue;
                }
                final VideoFrame drawn = decoder.decode(file.packet(next));
                final long at = known.pictures().get(next).at() - known.from();
                if (next >= first) {
                    hand(new Drawn(copy(drawn, known), at, number, next == first));
                    next = late(known, next, at);
                }
                next++;
            }
        } catch (final IOException | RuntimeException unreadable) {
            LOGGER.warn("Could not play a video: {}", unreadable.getMessage());
            broken = true;
        } catch (final InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
    }

    /* Waits until there is room for {@code drawn}, unless it is asked to go elsewhere meanwhile. */
    private void hand(final Drawn drawn) throws InterruptedException {
        while (!closed && jump.number() == drawn.jump()) {
            if (ahead.offerLast(drawn, 20L, TimeUnit.MILLISECONDS)) {
                return;
            }
        }
        spare.add(drawn.frame());
    }

    /* Where to go on after picture {@code next}: itself, or just before a whole one ahead when it is far behind. */
    private int late(final VideoIndex known, final int next, final long at) {
        if (!playing || position() - at < TOO_LATE) {
            return next;
        }
        final int due = known.wholeBefore(known.shownAt(position()));
        return Math.max(next, due - 1);
    }

    private VideoFrame copy(final VideoFrame drawn, final VideoIndex known) {
        VideoFrame frame = spare.pollFirst();
        if (frame == null) {
            frame = new VideoFrame(known.shape().width(), known.shape().height());
        }
        frame.copy(drawn);
        return frame;
    }

    private static long now() {
        return System.nanoTime() / MILLISECOND;
    }

    /* Where it was asked to go: how many times it was before, and the time. */
    private record Jump(int number, long to) {
    }

    /* A picture drawn ahead: its time, after which jump it was drawn, and whether it is that jump's first. */
    private record Drawn(VideoFrame frame, long at, int jump, boolean first) {
    }
}
