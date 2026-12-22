/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.PortableModel;
import java.util.List;
import net.minecraft.Util;

/**
 * What a portable's camera is set to on its player's game: whether it takes pictures, videos or slow motion, of those
 * its device's does. Kept while the player is in the world, so the camera opens as it was left.
 */
final class CameraState {

    private Mode mode = Mode.PHOTO;
    private long shutAt = Long.MIN_VALUE;

    private static final List<Mode> ONLY_PHOTOS = List.of(Mode.PHOTO);
    private static final List<Mode> PHOTOS_AND_VIDEOS = List.of(Mode.VIDEO, Mode.PHOTO);
    private static final List<Mode> ALL = List.of(Mode.SLOW, Mode.VIDEO, Mode.PHOTO);
    /* How long its viewfinder goes dark as it takes a picture, in milliseconds, as an eye blinks. */
    private static final float BLINK = 140.0F;

    /** What the camera of {@code model} takes, in the order it lists it. */
    static List<Mode> modes(final PortableModel model) {
        return model.videoRows() <= 0 ? ONLY_PHOTOS : model.filmsMore() ? ALL : PHOTOS_AND_VIDEOS;
    }

    Mode mode() {
        return mode;
    }

    void mode(final Mode to) {
        mode = to;
    }

    /** A picture is taken now: the viewfinder blinks. */
    void blink() {
        shutAt = Util.getMillis();
    }

    /** How dark the viewfinder is from its last blink, from 0, not at all, to 1. */
    float blinked() {
        final long since = Util.getMillis() - shutAt;
        return shutAt == Long.MIN_VALUE || since >= BLINK ? 0.0F : 1.0F - since / BLINK;
    }

    /** What a camera takes. */
    enum Mode {
        SLOW, VIDEO, PHOTO
    }
}
