/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.fs.PictureScaling;
import dev.jstech.core.audio.media.IMediaUploadHandler;
import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.audio.media.MediaInfo;
import dev.jstech.core.audio.media.MediaProbe;
import dev.jstech.core.audio.media.MediaReceipt;
import dev.jstech.core.audio.media.MediaStore;
import dev.jstech.core.audio.media.MediaUploads;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.video.VideoFile;
import dev.jstech.core.video.VideoIndex;
import dev.jstech.core.video.VideoShape;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What a portable's camera brings to the server (computers/docs/design/wireless.md): a picture, as a PNG at the
 * resolution of the device's era, or a video, no larger and no faster than its era's. It is brought the way a song is,
 * kept in the server's store, and joins the device's gallery with a small copy to show, in the device's own storage.
 */
@TextHolder
public final class PortableCamera implements IMediaUploadHandler {

    private final boolean video;

    /** What a camera brings its pictures for, and its videos. */
    public static final String PICTURES = JsComputers.MODID + ":camera";
    public static final String VIDEOS = JsComputers.MODID + ":video";

    static final TextKey NOT_IN_HAND = TextKey.of("jsc.portable.gallery.not_in_hand",
            "The picture is for a device in your hand");
    static final TextKey NO_CAMERA = TextKey.of("jsc.portable.gallery.no_camera", "This device has no camera");
    static final TextKey NO_VIDEO = TextKey.of("jsc.portable.gallery.no_video", "This device takes no videos");
    static final TextKey NOT_A_PICTURE = TextKey.of("jsc.portable.gallery.not_a_picture",
            "Not a picture this camera takes");
    static final TextKey FULL = TextKey.of("jsc.portable.gallery.full",
            "The gallery is full: delete some pictures first");
    static final TextKey NO_ROOM = TextKey.of("jsc.portable.gallery.no_room",
            "The device has no room for another picture");
    static final TextKey TAKEN = TextKey.of("jsc.portable.gallery.taken", "Picture taken");
    static final TextKey FILMED = TextKey.of("jsc.portable.gallery.filmed", "Video kept");
    static final TextKey BROUGHT = TextKey.of("jsc.portable.gallery.brought", "It came from the computer");

    /* The largest picture read to make a small copy of: past the Advanced camera's. */
    private static final long MOST_PIXELS = 4_096L * 4_096L;
    private static final String PNG = "png";
    /* How long before it comes a picture may say it was taken: a day of the world, in ticks. */
    private static final long A_DAY = 24_000L;

    private PortableCamera(final boolean video) {
        this.video = video;
    }

    /** Takes what the cameras bring, once, from the mod's constructor. */
    static void listen() {
        MediaUploads.handle(PICTURES, new PortableCamera(false));
        MediaUploads.handle(VIDEOS, new PortableCamera(true));
    }

    /** What the camera's picture comes with: the device it was taken with, and when, in the world's day time. */
    public static String context(final UUID device, final long taken) {
        return device + " " + taken;
    }

    /** Who takes pictures, or videos when {@code video}, as a camera would bring them. */
    public static PortableCamera taking(final boolean video) {
        return new PortableCamera(video);
    }

    @Override
    @Nullable
    public Text refuse(final ServerPlayer player, final String context, final String name, final MediaId media) {
        final UUID device = deviceOf(context);
        final ItemStack held = device == null ? ItemStack.EMPTY : Portables.held(player, device);
        if (!(held.getItem() instanceof PortableItem item)) {
            return NOT_IN_HAND.text();
        }
        if (item.model().cameraWidth() <= 0) {
            return NO_CAMERA.text();
        }
        if (video && item.model().videoRows() <= 0) {
            return NO_VIDEO.text();
        }
        if (!(video ? VideoIndex.FORMAT : PNG).equals(media.format())) {
            return NOT_A_PICTURE.text();
        }
        final PortableState state = PortableDevices.get(player.getServer()).find(device);
        if (state == null) {
            return NOT_IN_HAND.text();
        }
        if (state.pictures().size() >= PortableState.MOST_PICTURES) {
            return FULL.text();
        }
        return PortableStorage.pictureWeight(item.model(), media.bytes()) > state.free() ? NO_ROOM.text() : null;
    }

    /*
     * Not asked again whether the device is still in the hand: the picture was taken with it there, and a large one
     * takes a while to come. Whether it is one the camera takes is asked here, where the file is whole; the small copy
     * is made off the game's thread, and the picture joins the gallery once it is.
     */
    @Override
    public MediaReceipt received(final ServerPlayer player, final String context, final String name,
                                 final MediaId media, final MediaInfo info) {
        final UUID device = deviceOf(context);
        final MediaStore store = MediaStore.current().orElse(null);
        final PortableState state = device == null ? null : PortableDevices.get(player.getServer()).find(device);
        if (state == null || store == null) {
            return MediaReceipt.refused(NOT_IN_HAND.text());
        }
        final ServerLevel level = player.serverLevel();
        final PortablePicture.Take take = take(store.path(media), state.model(), takenAt(context,
                level.getDayTime()));
        if (take == null) {
            return MediaReceipt.refused(NOT_A_PICTURE.text());
        }
        keep(player, level, device, media, take);
        return MediaReceipt.accepted((video ? FILMED : TAKEN).text());
    }

    /**
     * Adds what the store keeps as {@code media} to the gallery of the device {@code device}, once its small copy is
     * made off the game's thread, and shows {@code player} the gallery with it.
     */
    static void keep(final ServerPlayer player, final ServerLevel level, final UUID device, final MediaId media,
                     final PortablePicture.Take take) {
        final MediaStore store = MediaStore.current().orElse(null);
        if (store == null) {
            return;
        }
        final Path file = store.path(media);
        keep(player, level, device, media, take.video() ? FILMED : TAKEN,
                CompletableFuture.supplyAsync(() -> new Developed(take, thumbnail(file, take.video())),
                        Util.backgroundExecutor()));
    }

    /**
     * Adds a picture, or a video when {@code video}, that a computer hands to the device {@code device} to its
     * gallery, whatever camera took it: how large it is is read from the file itself, off the game's thread.
     */
    static void bring(final ServerPlayer player, final ServerLevel level, final UUID device, final MediaId media,
                      final boolean video) {
        final MediaStore store = MediaStore.current().orElse(null);
        if (store == null) {
            return;
        }
        final Path file = store.path(media);
        final long now = level.getDayTime();
        keep(player, level, device, media, BROUGHT, CompletableFuture.supplyAsync(() -> {
            final PortablePicture.Take take = measured(file, video, now);
            return take == null ? null : new Developed(take, thumbnail(file, video));
        }, Util.backgroundExecutor()));
    }

    /* Adds what {@code developed} comes to, and shows the gallery with {@code said} under it. */
    private static void keep(final ServerPlayer player, final ServerLevel level, final UUID device,
                             final MediaId media, final TextKey said, final CompletableFuture<Developed> developed) {
        developed.thenAcceptAsync(one -> {
            final PortableDevices devices = PortableDevices.get(level.getServer());
            final PortablePicture kept = one == null ? null
                    : devices.addPicture(device, media, one.take(), one.thumbnail());
            if (kept != null) {
                // One no gallery keeps is left for the store to let go of in its time.
                MediaStore.current().ifPresent(store -> store.used(media));
            }
            final PortableState now = devices.find(device);
            if (now != null && !player.hasDisconnected()) {
                PortableGallery.view(player, level, device, now, (kept == null ? NO_ROOM : said).text());
            }
        }, level.getServer());
    }

    /* What the file at {@code file} is a picture of, or null when the camera of {@code model} takes no such one. */
    @Nullable
    private PortablePicture.Take take(final Path file, final PortableModel model, final long taken) {
        final PortablePicture.Take is = measured(file, video, taken);
        if (is == null) {
            return null;
        }
        final boolean its = video
                ? Math.min(is.width(), is.height()) <= model.videoRows() && is.rate() <= model.videoRate()
                : is.width() == model.cameraWidth() && is.height() == model.cameraHeight();
        return its ? is : null;
    }

    /* What the file at {@code file} is a picture of, or a video when {@code video}, by the file itself; or null. */
    @Nullable
    private static PortablePicture.Take measured(final Path file, final boolean video, final long taken) {
        try {
            if (video) {
                try (VideoFile read = VideoFile.open(file)) {
                    final VideoShape shape = read.index().shape();
                    return new PortablePicture.Take(shape.width(), shape.height(),
                            Math.max(1, read.index().millis()), shape.rate(), taken);
                }
            }
            try (InputStream in = Files.newInputStream(file)) {
                return MediaProbe.pngSize(in.readNBytes(MediaProbe.PNG_HEAD))
                        .map(size -> PortablePicture.Take.picture(size.width(), size.height(), taken)).orElse(null);
            }
        } catch (final IOException unreadable) {
            return null;
        }
    }

    /* The small copy of a picture, or of a video's first, a PNG, cut to four by three about its middle; or nothing. */
    private static byte[] thumbnail(final Path file, final boolean video) {
        try {
            final BufferedImage read = video ? first(file)
                    : PictureScaling.decode(Files.readAllBytes(file), MOST_PIXELS);
            if (read == null) {
                return new byte[0];
            }
            final int w = Math.min(read.getWidth(), read.getHeight() * 4 / 3);
            final int h = w * 3 / 4;
            final byte[] png = PictureScaling.png(PictureScaling.scale(read, (read.getWidth() - w) / 2,
                    (read.getHeight() - h) / 2, w, h, PortablePicture.THUMBNAIL_WIDTH,
                    PortablePicture.THUMBNAIL_HEIGHT));
            return png.length <= PortablePicture.MOST_THUMBNAIL ? png : new byte[0];
        } catch (final IOException | RuntimeException unreadable) {
            return new byte[0];
        }
    }

    /* The first picture a video shows. */
    private static BufferedImage first(final Path file) throws IOException {
        try (VideoFile video = VideoFile.open(file)) {
            return PictureScaling.of(video.first());
        }
    }

    /* The device a camera's context names, or null for one that names none. */
    @Nullable
    private static UUID deviceOf(final String context) {
        final int space = context.indexOf(' ');
        try {
            return UUID.fromString(space < 0 ? context : context.substring(0, space));
        } catch (final IllegalArgumentException malformed) {
            return null;
        }
    }

    /* When its context says it was taken: some time today, and never after now; now for one that does not say. */
    private static long takenAt(final String context, final long now) {
        final int space = context.indexOf(' ');
        try {
            return space < 0 ? now : Math.max(now - A_DAY, Math.min(now,
                    Long.parseLong(context.substring(space + 1))));
        } catch (final NumberFormatException malformed) {
            return now;
        }
    }

    /* A picture ready for a gallery: what it is, and its small copy. */
    private record Developed(PortablePicture.Take take, byte[] thumbnail) {
    }
}
