/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.os.fs.FileType;
import dev.jstech.core.audio.media.MediaId;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

/**
 * A picture or a video in a portable's gallery (computers/docs/design/wireless.md): the file its camera made, which
 * the server's store keeps as it keeps a recording, what was taken and when, whether the player likes it, and a small
 * copy of it, a video's first picture, which is all its player's game is sent to show the gallery.
 *
 * @param number    its number in the gallery, which names its file: {@code picture_0007.png}
 * @param media     the PNG or the video the store keeps
 * @param take      what was taken
 * @param liked     whether the player marked it as one they like
 * @param thumbnail the small copy, a PNG of its own
 */
public record PortablePicture(int number, MediaId media, Take take, boolean liked, byte[] thumbnail) {

    /** The most bytes a small copy is kept at; one larger is no small copy. */
    public static final int MOST_THUMBNAIL = 24 * 1024;
    /** How wide a small copy is, four to every three across. */
    public static final int THUMBNAIL_WIDTH = 72;
    /** How tall. */
    public static final int THUMBNAIL_HEIGHT = 54;
    private static final long DAY_TICKS = 24_000L;

    public PortablePicture {
        Objects.requireNonNull(media, "media");
        Objects.requireNonNull(take, "take");
        thumbnail = thumbnail.clone();
    }

    /** The picture read back from what {@link #write} wrote, or null for one that cannot be. */
    @Nullable
    public static PortablePicture read(final CompoundTag tag) {
        try {
            final MediaId media = new MediaId(tag.getString("Hash"), tag.getString("Format"), tag.getLong("Bytes"));
            // One saved by an earlier version says only the day it was taken.
            final long taken = tag.contains("Taken") ? tag.getLong("Taken") : tag.getLong("Day") * DAY_TICKS;
            return new PortablePicture(tag.getInt("Number"), media, new Take(tag.getInt("Width"),
                    tag.getInt("Height"), tag.getInt("Millis"), tag.getInt("Rate"), taken),
                    tag.getBoolean("Liked"), tag.getByteArray("Thumbnail"));
        } catch (final IllegalArgumentException malformed) {
            return null;
        }
    }

    /** The same picture, liked or not. */
    PortablePicture liked(final boolean now) {
        return new PortablePicture(number, media, take, now, thumbnail);
    }

    /** Its file's name, as the gallery and a computer it is sent to call it. */
    public String fileName() {
        return take.fileName(number);
    }

    /** The small copy, a copy of it. */
    @Override
    public byte[] thumbnail() {
        return thumbnail.clone();
    }

    /** The picture as it is saved. */
    public CompoundTag write() {
        final CompoundTag tag = new CompoundTag();
        tag.putInt("Number", number);
        tag.putString("Hash", media.hash());
        tag.putString("Format", media.format());
        tag.putLong("Bytes", media.bytes());
        tag.putInt("Width", take.width());
        tag.putInt("Height", take.height());
        tag.putInt("Millis", take.millis());
        tag.putInt("Rate", take.rate());
        tag.putLong("Taken", take.taken());
        tag.putBoolean("Liked", liked);
        tag.putByteArray("Thumbnail", thumbnail);
        return tag;
    }

    /**
     * What a camera took: a picture, or a video when it runs for any time.
     *
     * @param width  how wide it is, in pixels
     * @param height how tall
     * @param millis how long a video runs, in milliseconds; 0 for a picture
     * @param rate   the most pictures a second a video shows; 0 for a picture
     * @param taken  when it was taken, in ticks of the world's day time
     */
    public record Take(int width, int height, int millis, int rate, long taken) {

        /** A picture of that size, taken then. */
        public static Take picture(final int width, final int height, final long taken) {
            return new Take(width, height, 0, 0, taken);
        }

        public boolean video() {
            return millis > 0;
        }

        /** The world's day it was taken, counting from zero as every clock does. */
        public long day() {
            return PortableClock.day(taken);
        }

        /** The name of the file numbered {@code number}: {@code picture_0007.png}, {@code video_0007.mp4}. */
        public String fileName(final int number) {
            return video() ? String.format(Locale.ROOT, "video_%04d.%s", number, FileType.MP4.extension())
                    : String.format(Locale.ROOT, "picture_%04d.%s", number, FileType.PNG.extension());
        }
    }
}
