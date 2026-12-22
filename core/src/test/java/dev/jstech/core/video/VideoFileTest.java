/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A video written, read, cut and broken: what comes back is what went in, close enough to the eye, or a refusal. */
class VideoFileTest {

    private static final VideoShape SHAPE = new VideoShape(96, 64, 20);
    private static final int BITS = 2_000_000;
    private static final int PICTURES = 50;
    private static final int APART = 50;
    /* A picture this close to what it was drawn from, in decibels, looks the same. */
    private static final double CLOSE = 28.0;

    @TempDir
    Path folder;

    @Test
    void encode_drawnAgain_isCloseToWhatItWasDrawnFrom() throws VideoException {
        final VideoEncoder encoder = new VideoEncoder(SHAPE, BITS, null, 1);
        final VideoDecoder decoder = new VideoDecoder(SHAPE, null, 1);
        for (int n = 0; n < PICTURES; n++) {
            final VideoFrame picture = picture(n);
            final byte[] packet = encoder.encode(picture, 1.0 / SHAPE.rate(), n == 0);
            final VideoFrame drawn = decoder.decode(packet);

            assertEquals(n == 0, VideoDecoder.whole(packet), "only the first was asked for whole");
            assertTrue(likeness(picture, drawn) > CLOSE, "picture " + n + " is " + likeness(picture, drawn) + " dB");
            assertArrayEquals(encoder.drawn().luma(), drawn.luma(),
                    "both ends draw the same picture, or the next would drift");
        }
    }

    @Test
    void encode_withManyHands_writesWhatOneDraws() throws VideoException {
        final VideoEncoder encoder = new VideoEncoder(SHAPE, BITS, Runnable::run, 4);
        final VideoDecoder one = new VideoDecoder(SHAPE, null, 1);
        final VideoDecoder many = new VideoDecoder(SHAPE, Runnable::run, 4);
        for (int n = 0; n < 8; n++) {
            final byte[] packet = encoder.encode(picture(n), 1.0 / SHAPE.rate(), n == 0);

            assertArrayEquals(one.decode(packet).luma(), many.decode(packet).luma());
        }
    }

    @Test
    void file_readsBackItsPicturesAndItsSounds() throws IOException {
        final Path file = written();
        try (VideoFile read = VideoFile.open(file)) {
            final VideoIndex index = read.index();

            assertEquals(SHAPE, index.shape());
            assertEquals(PICTURES, index.pictures().size());
            assertEquals(PICTURES * APART, index.millis());
            assertEquals(List.of("minecraft:block.chest.open", "jsc:server/fans"),
                    index.sounds().stream().map(VideoSound::sound).toList());
            assertTrue(likeness(picture(0), read.first()) > CLOSE, "its first picture is drawn alone");
        }
        assertEquals(PICTURES, VideoFile.read(Files.readAllBytes(file)).pictures().size(), "read whole as well");
    }

    @Test
    void shownAt_isTheLastPictureBegun() throws IOException {
        final VideoIndex index = VideoFile.read(Files.readAllBytes(written()));

        assertEquals(0, index.shownAt(0));
        assertEquals(0, index.shownAt(APART - 1));
        assertEquals(1, index.shownAt(APART));
        assertEquals(PICTURES - 1, index.shownAt(1_000_000));
    }

    @Test
    void cut_showsOnlyWhatIsBetweenItsEnds() throws IOException {
        final Path file = written();
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final VideoIndex cut;
        try (VideoFile read = VideoFile.open(file)) {
            cut = read.cut(600, 1_100, out);
        }
        final VideoIndex again = VideoFile.read(out.toByteArray());

        assertEquals(cut, again, "what it says it wrote is what is there");
        assertEquals(500, again.millis());
        final Path cutFile = Files.write(folder.resolve("cut.jsv"), out.toByteArray());
        try (VideoFile shown = VideoFile.open(cutFile)) {
            final VideoFrame first = drawnAt(shown, 0);
            final VideoFrame last = drawnAt(shown, 499);

            assertTrue(likeness(picture(12), first) > CLOSE, "it begins at 600 ms, the thirteenth picture");
            assertTrue(likeness(picture(21), last) > CLOSE, "and ends before 1,100 ms");
        }
        assertEquals(List.of("jsc:server/fans"), again.sounds().stream().map(VideoSound::sound).toList(),
                "a sound that was over before the cut is not in it, and one that went on is");
    }

    @Test
    void read_brokenFile_isRefusedRatherThanTrusted() throws IOException {
        final byte[] whole = Files.readAllBytes(written());
        final Random random = new Random(41L);

        assertThrows(VideoException.class, () -> VideoFile.read(new byte[] {1, 2, 3}));
        assertThrows(VideoException.class, () -> VideoFile.read(Arrays.copyOf(whole, whole.length - 5)));
        for (int n = 0; n < 200; n++) {
            final byte[] broken = whole.clone();
            for (int k = 0; k < 6; k++) {
                broken[random.nextInt(broken.length)] = (byte) random.nextInt();
            }
            final Path file = Files.write(folder.resolve("broken.jsv"), broken);
            // Whatever is in it, it is drawn wrong or refused: nothing else comes out of it.
            try (VideoFile read = VideoFile.open(file)) {
                final VideoDecoder decoder = new VideoDecoder(read.index().shape(), null, 1);
                for (int at = 0; at < read.index().pictures().size(); at++) {
                    decoder.decode(read.packet(at));
                }
            } catch (final IOException refused) {
                assertFalse(refused.getMessage().isBlank());
            }
        }
    }

    private Path written() throws IOException {
        final Path file = folder.resolve("video.jsv");
        final VideoEncoder encoder = new VideoEncoder(SHAPE, BITS, null, 1);
        try (VideoWriter writer = new VideoWriter(Files.newOutputStream(file), SHAPE)) {
            for (int n = 0; n < PICTURES; n++) {
                writer.picture(n * APART, encoder.encode(picture(n), 1.0 / SHAPE.rate(), n % 20 == 0));
            }
            writer.sound(new VideoSound(700, "jsc:server/fans", 1.0F, 1.0F, 0.0F, 1_500, true));
            writer.sound(new VideoSound(100, "minecraft:block.chest.open", 1.0F, 1.0F, 0.0F, 300, false));
            writer.finish(PICTURES * APART);
        }
        return file;
    }

    private static VideoFrame drawnAt(final VideoFile file, final long time) throws IOException {
        final VideoIndex index = file.index();
        final int shown = index.shownAt(time);
        final VideoDecoder decoder = new VideoDecoder(index.shape(), null, 1);
        VideoFrame drawn = null;
        for (int n = index.wholeBefore(shown); n <= shown; n++) {
            drawn = decoder.decode(file.packet(n));
        }
        return drawn;
    }

    /* A picture of a bright square moving over a soft slope, coloured on one side. */
    private static VideoFrame picture(final int number) {
        final VideoFrame frame = new VideoFrame(SHAPE.width(), SHAPE.height());
        for (int y = 0; y < SHAPE.height(); y++) {
            for (int x = 0; x < SHAPE.width(); x++) {
                final boolean square = x >= 8 + number && x < 28 + number && y >= 20 && y < 40;
                frame.luma()[y * frame.stride() + x] = (byte) (square ? 210 : 40 + x + y / 2);
            }
        }
        for (int y = 0; y < SHAPE.height() / 2; y++) {
            for (int x = 0; x < SHAPE.width() / 2; x++) {
                frame.blue()[y * frame.stride() / 2 + x] = (byte) (x < SHAPE.width() / 4 ? 150 : 110);
                frame.red()[y * frame.stride() / 2 + x] = (byte) 128;
            }
        }
        frame.pad();
        return frame;
    }

    private static double likeness(final VideoFrame wanted, final VideoFrame drawn) {
        final List<Double> errors = new ArrayList<>();
        double sum = 0.0;
        for (int y = 0; y < wanted.height(); y++) {
            for (int x = 0; x < wanted.width(); x++) {
                final int off = (wanted.luma()[y * wanted.stride() + x] & 0xFF)
                        - (drawn.luma()[y * drawn.stride() + x] & 0xFF);
                sum += off * off;
            }
        }
        errors.add(sum / (wanted.width() * wanted.height()));
        return errors.getFirst() == 0.0 ? Double.MAX_VALUE : 10.0 * Math.log10(255.0 * 255.0 / errors.getFirst());
    }
}
