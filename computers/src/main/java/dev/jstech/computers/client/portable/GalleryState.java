/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.core.audio.AudioChannels;
import dev.jstech.core.client.audio.media.MediaCache;
import dev.jstech.core.client.video.VideoPlayer;
import dev.jstech.core.client.video.VideoStrip;
import dev.jstech.core.video.VideoIndex;
import java.nio.file.Path;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * Where a portable's gallery is on its player's game (computers/docs/design/wireless.md): the picture open out of its
 * album, with its video's player and the strip under it; whether it fills the glass, is being sent, or cut, and from
 * where to where. What it holds open goes when its picture closes.
 */
final class GalleryState implements IMobileTyping {

    private final UUID device;
    private int open = NONE;
    private boolean full;
    private boolean sending;
    private boolean cutting;
    private boolean deleting;
    private float cutFrom;
    private float cutTo = 1.0F;
    @Nullable
    private VideoPlayer player;
    @Nullable
    private VideoStrip strip;

    private static final int NONE = -1;
    /** The strip under a video: how many pictures, and how wide and tall each is. */
    static final int STRIP_PICTURES = 9;
    static final int STRIP_WIDTH = 44;
    static final int STRIP_HEIGHT = 40;
    /* The shortest part a video is cut to, of the whole of it. */
    private static final float SHORTEST = 0.02F;
    private static final float WHOLE_VOLUME = 100.0F;

    GalleryState(final UUID device) {
        this.device = device;
    }

    /** The number of the picture open, or -1 with the album shown. */
    int open() {
        return open;
    }

    /** Whether the picture open fills the glass, which is watched with the device on its side. */
    boolean full() {
        return open != NONE && full;
    }

    /** Whether the computers it can be sent to are listed over it. */
    boolean sending() {
        return sending;
    }

    /** Whether its video is being cut. */
    boolean cutting() {
        return cutting;
    }

    /** Whether it is asked if it is to be deleted. */
    boolean deleting() {
        return deleting;
    }

    float cutFrom() {
        return cutFrom;
    }

    float cutTo() {
        return cutTo;
    }

    /** The player of the video open, or null while its file is on its way, or for a picture. */
    @Nullable
    VideoPlayer player() {
        return player;
    }

    @Nullable
    VideoStrip strip() {
        return strip;
    }

    /** Opens {@code picture} out of the album; a video starts playing once its file is there. */
    void show(final PortableGalleryPayload.Picture picture) {
        close();
        open = picture.number();
        if (!picture.take().video()) {
            return;
        }
        final int asked = open;
        MediaCache.fetch(picture.media(), file -> {
            if (open == asked && player == null) {
                play(file);
            }
        });
    }

    /** Goes back to the album. */
    void close() {
        open = NONE;
        full = false;
        still();
        if (player != null) {
            player.close();
            player = null;
        }
        if (strip != null) {
            strip.close();
            strip = null;
        }
    }

    void full(final boolean now) {
        full = now;
        still();
    }

    void sending(final boolean now) {
        still();
        sending = now;
    }

    void deleting(final boolean now) {
        still();
        deleting = now;
    }

    /** Starts cutting its video, all of it kept until its ends are moved. */
    void cutting(final boolean now) {
        still();
        cutting = now;
        cutFrom = 0.0F;
        cutTo = 1.0F;
    }

    /** Moves the nearer end of the part cut to {@code along} of the video, whose picture there is shown. */
    void cut(final float along) {
        if (Math.abs(along - cutFrom) < Math.abs(along - cutTo)) {
            cutFrom = Math.min(along, cutTo - SHORTEST);
        } else {
            cutTo = Math.max(along, cutFrom + SHORTEST);
        }
        seek(along);
    }

    /** Goes to {@code along} of the video. */
    void seek(final float along) {
        if (player != null) {
            player.seek(Math.round(along * player.millis()));
        }
    }

    void playOrPause() {
        if (player == null) {
            return;
        }
        if (player.playing()) {
            player.pause();
        } else {
            player.play();
        }
    }

    /** Whether the video open is here and read, so how long it is, and so what part of it is cut, is known. */
    boolean measured() {
        return player != null && player.index() != null;
    }

    /** From when to when the part cut goes, in milliseconds, as the server is asked for it. */
    String span() {
        final VideoIndex index = player == null ? null : player.index();
        final int millis = index == null ? 0 : index.millis();
        return Math.round(cutFrom * millis) + " " + Math.round(cutTo * millis);
    }

    /** Pauses what plays, as the device is put down or its app is left. */
    void rest() {
        if (player != null) {
            player.pause();
        }
    }

    @Override
    public boolean type(final char letter) {
        // Space plays and pauses, as on any player.
        if (letter == ' ' && player != null) {
            playOrPause();
            return true;
        }
        return false;
    }

    @Override
    public boolean erase() {
        return false;
    }

    @Override
    public boolean back() {
        if (sending || cutting || deleting) {
            still();
        } else if (full) {
            full = false;
        } else if (open != NONE) {
            close();
        } else {
            return false;
        }
        return true;
    }

    /* Nothing over the picture: not being sent, cut or deleted. */
    private void still() {
        sending = false;
        cutting = false;
        deleting = false;
    }

    private void play(final Path file) {
        player = new VideoPlayer(file, AudioChannels.DEVICES, () -> PortableViews.setup(device)
                .value(MobileSetting.VOLUME) / WHOLE_VOLUME);
        player.play();
        strip = new VideoStrip(file, STRIP_PICTURES, STRIP_WIDTH, STRIP_HEIGHT);
    }
}
