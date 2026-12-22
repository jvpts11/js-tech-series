/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import com.mojang.blaze3d.pipeline.RenderTarget;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.portable.PortableCamera;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.core.client.audio.media.MediaCache;
import dev.jstech.core.client.audio.media.MediaUploader;
import dev.jstech.core.client.video.HeardSounds;
import dev.jstech.core.client.video.VideoRecorder;
import dev.jstech.core.client.video.VideoSource;
import dev.jstech.core.log.CoreLogs;
import dev.jstech.core.text.Text;
import dev.jstech.core.video.VideoEncoder;
import dev.jstech.core.video.VideoIndex;
import dev.jstech.core.video.VideoPace;
import dev.jstech.core.video.VideoShape;
import dev.jstech.core.video.VideoSound;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * The videos a portable takes on the player's game (computers/docs/design/wireless.md): of what its camera sees, or of
 * its own screen. One goes at the pictures a second the game itself draws, by steps, and no faster than its era's; it
 * is as sharp as its era's and never sharper than the window it is taken from. What is heard near is kept with it.
 * When it ends it is brought to the server while the player goes on, and joins the device's gallery.
 */
public final class CameraVideos {

    /* The pictures a second a video goes at, from the most down: the most of them the game draws. */
    private static final int[] STEPS = {60, 30, 24, 15, 10};
    /* What slow motion is taken at, four times or twice as fast as it is shown, which is at thirty. */
    private static final int[] SLOW_STEPS = {120, 60};
    private static final int SLOW_SHOWN = 30;
    /* A video as wide as a television's, and a screen's as its glass is. */
    private static final int ACROSS = 16;
    private static final int DOWN = 9;
    /* The longest one is, in milliseconds: ten minutes. */
    private static final int LONGEST = 600_000;
    /* What its end takes in its file past its pictures, at most, so it never runs past the room there is. */
    private static final long END_ROOM = 512L * 1_024L;
    private static final String FOLDER = "jstech/videos";

    private static final Logger LOGGER = CoreLogs.MEDIA.logger();
    /* How much of its video each device has brought to the server, out of a hundred. */
    private static final Map<UUID, Integer> BRINGING = new HashMap<>();

    @Nullable
    private static Filming filming;
    private static boolean swept;

    private CameraVideos() {
    }

    /** What {@code device} is filming now, or null when it is not. */
    @Nullable
    static Filming of(final UUID device) {
        return filming != null && filming.device.equals(device) ? filming : null;
    }

    /** How much of the last video of {@code device} has reached the server, out of a hundred; -1 when none is going. */
    static int bringing(final UUID device) {
        return BRINGING.getOrDefault(device, -1);
    }

    /** The most of a video's rows a window of that height gives, as a camera says it: {@code 4K}, {@code 1080p}. */
    static String rowsName(final int rows) {
        for (final int named : new int[] {2_160, 1_440, 1_080, 720, 480, 360, 240}) {
            // A window with its title bar is a little under what its owner calls it.
            if (rows >= named * 9 / 10) {
                return named == 2_160 ? "4K" : named + "p";
            }
        }
        return rows + "p";
    }

    /** How the camera of {@code model} would film now, as it says over its viewfinder: {@code 4K} and {@code 60}. */
    static Pair wouldBe(final PortableModel model, final CameraState.Mode mode) {
        final Minecraft game = Minecraft.getInstance();
        final RenderTarget main = game.getMainRenderTarget();
        final VideoShape shape = VideoShape.within(main.width, main.height, ACROSS, DOWN, model.videoRows(), 1);
        final int rate = mode == CameraState.Mode.SLOW ? VideoPace.step(game.getFps(), SLOW_STEPS)
                : VideoPace.step(game.getFps(), steps(model.videoRate()));
        return new Pair(rowsName(shape.height()), rate);
    }

    /** A video's rows and its pictures a second, as a camera says them. */
    record Pair(String rows, int rate) {
    }

    /**
     * Starts filming with the device of {@code session}: what its camera sees, slowly when {@code slow}; says why it
     * does not when it cannot.
     */
    static Text film(final MobileSession session, final PortableModel model, final boolean slow) {
        final Minecraft game = Minecraft.getInstance();
        final int drawn = game.getFps();
        if (slow && drawn < SLOW_STEPS[SLOW_STEPS.length - 1]) {
            return CameraTexts.NOT_SO_SLOW.text();
        }
        final RenderTarget main = game.getMainRenderTarget();
        final int[] steps = slow ? SLOW_STEPS : steps(model.videoRate());
        final int rate = VideoPace.step(drawn, steps);
        final VideoShape shape = VideoShape.within(main.width, main.height, ACROSS, DOWN, model.videoRows(),
                slow ? SLOW_SHOWN : rate);
        return start(session, shape, new VideoPace(from(rate, steps)), slow ? rate / SLOW_SHOWN : 1, false);
    }

    /** Starts taking the screen of the device of {@code session}, {@code width} by {@code height} on the window. */
    static Text screen(final MobileSession session, final PortableModel model, final int width, final int height) {
        final int[] steps = steps(model.videoRate());
        final int rate = VideoPace.step(Minecraft.getInstance().getFps(), steps);
        return start(session, VideoShape.within(width, height, width, height, height, rate),
                new VideoPace(from(rate, steps)), 1, true);
    }

    /** The world was drawn on {@code main}: a camera's video takes it. */
    static void world(final RenderTarget main) {
        final Filming now = filming;
        if (now == null || now.screen) {
            return;
        }
        final VideoShape shape = now.recorder.shape();
        now.drawn(VideoSource.middle(main.getColorTextureId(), main.width, main.height, shape.width(),
                shape.height()));
    }

    /**
     * The screen of {@code device} was drawn on the window, {@code width} by {@code height} pixels of it from
     * {@code left} and {@code top}: a video of it takes it.
     */
    static void drawn(final UUID device, final int left, final int top, final int width, final int height) {
        final Filming now = filming;
        if (now == null || !now.screen || !now.device.equals(device)) {
            return;
        }
        final RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        now.drawn(new VideoSource(main.getColorTextureId(), (float) left / main.width,
                1.0F - (float) top / main.height, (float) (left + width) / main.width,
                1.0F - (float) (top + height) / main.height, width));
    }

    /** Ends what is being filmed, keeping it: it is written to its end, then brought to the server. */
    static void stop() {
        final Filming now = filming;
        if (now == null) {
            return;
        }
        filming = null;
        final long at = System.nanoTime();
        final List<VideoSound> heard = now.hears.end(at);
        PhoneSounds.filming(now.device);
        now.recorder.finish(heard, at).whenCompleteAsync((index, failure) -> {
            if (index != null) {
                MediaCache.keep(now.file, VideoIndex.FORMAT);
            }
        }, Util.ioPool()).whenCompleteAsync((index, failure) -> {
            if (index == null) {
                now.state.cameraNote(CameraTexts.NOT_FILMED.text());
            } else {
                bring(now);
            }
        }, Minecraft.getInstance());
    }

    /** Throws away what is being filmed, as the player leaves the world. */
    static void clear() {
        if (filming != null) {
            filming.recorder.drop();
            filming.hears.end(System.nanoTime());
            filming = null;
        }
        BRINGING.clear();
    }

    private static Text start(final MobileSession session, final VideoShape shape, final VideoPace pace,
                              final int slower, final boolean screen) {
        final PortableGalleryPayload gallery = PortableApps.gallery(session.device());
        if (filming != null || BRINGING.containsKey(session.device())) {
            return CameraTexts.STILL_KEEPING.text();
        }
        if (gallery == null || gallery.room() <= 2 * END_ROOM) {
            return CameraTexts.NO_ROOM.text();
        }
        final Path file;
        try {
            file = newFile();
        } catch (final IOException unwritable) {
            LOGGER.warn("Could not make a file for a video: {}", unwritable.getMessage());
            return CameraTexts.NOT_FILMED.text();
        }
        // Before the video hears anything, so its own beep is not in it.
        PhoneSounds.filming(session.device());
        final long now = System.nanoTime();
        final Minecraft game = Minecraft.getInstance();
        filming = new Filming(session.device(), session.apps(), new VideoRecorder(shape, pace,
                VideoEncoder.worth(shape), slower, file), HeardSounds.begin(now), file, gallery.room() - END_ROOM,
                game.level == null ? 0L : game.level.getDayTime(), screen, rowsName(shape.height()));
        session.apps().cameraNote(Text.EMPTY);
        return Text.EMPTY;
    }

    /* Brings a video written to its end to the server, its device saying how far it has got. */
    private static void bring(final Filming done) {
        BRINGING.put(done.device, 0);
        MediaUploader.upload(done.file, PortableCamera.VIDEOS, PortableCamera.context(done.device, done.taken),
                new MediaUploader.IListener() {
                    @Override
                    public void progress(final long sent, final long total) {
                        BRINGING.put(done.device, total <= 0 ? 0 : (int) (100L * sent / total));
                    }

                    @Override
                    public void finished(final boolean ok, final Text message) {
                        BRINGING.remove(done.device);
                        done.state.cameraNote(message);
                        done.state.askSoon();
                        Util.ioPool().execute(() -> delete(done.file));
                    }
                });
    }

    private static int[] steps(final int most) {
        return from(most, STEPS);
    }

    /* The steps no faster than {@code most}. */
    private static int[] from(final int most, final int[] steps) {
        return Arrays.stream(steps).filter(step -> step <= most).toArray();
    }

    /* A new file to write a video in, those an earlier run of the game left unfinished swept away the first time. */
    private static Path newFile() throws IOException {
        final Path folder = Minecraft.getInstance().gameDirectory.toPath().resolve(FOLDER);
        Files.createDirectories(folder);
        if (!swept) {
            swept = true;
            try (Stream<Path> left = Files.list(folder)) {
                left.forEach(CameraVideos::delete);
            }
        }
        return Files.createTempFile(folder, "taking", "." + VideoIndex.FORMAT);
    }

    private static void delete(final Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (final IOException kept) {
            LOGGER.debug("A video already kept stays on the disk: {}", kept.getMessage());
        }
    }

    /** A video being taken: with which device, and how far it has got. */
    static final class Filming {

        private final UUID device;
        private final MobileAppState state;
        private final VideoRecorder recorder;
        private final HeardSounds hears;
        private final Path file;
        private final long room;
        private final long taken;
        private final boolean screen;
        private final String rows;

        private Filming(final UUID device, final MobileAppState state, final VideoRecorder recorder,
                        final HeardSounds hears, final Path file, final long room, final long taken,
                        final boolean screen, final String rows) {
            this.device = device;
            this.state = state;
            this.recorder = recorder;
            this.hears = hears;
            this.file = file;
            this.room = room;
            this.taken = taken;
            this.screen = screen;
            this.rows = rows;
        }

        /** Whether it is of the device's own screen. */
        boolean screen() {
            return screen;
        }

        /** How long it has been going, in milliseconds. */
        int millis() {
            return recorder.millis(System.nanoTime());
        }

        /** How it is being taken: its rows, and its pictures a second as they go now. */
        Pair how() {
            return new Pair(rows, recorder.rate());
        }

        /* A picture came; past the room there is, or the longest one may be, it ends by itself. */
        private void drawn(final VideoSource source) {
            recorder.drawn(source, System.nanoTime(), Minecraft.getInstance().getFps());
            if (recorder.failed() || recorder.written() >= room || millis() >= LONGEST) {
                stop();
            }
        }
    }
}
