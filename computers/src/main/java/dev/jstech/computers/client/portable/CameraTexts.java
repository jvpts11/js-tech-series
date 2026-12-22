/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What a portable's camera and its videos say on the screen. */
@TextHolder
final class CameraTexts {

    static final TextKey VIDEO = TextKey.of("jsc.mobile.camera.video", "VIDEO");
    static final TextKey SLOW = TextKey.of("jsc.mobile.camera.slow", "SLO-MO");
    /* The rows of its videos and their pictures a second: 4K · 60. */
    static final TextKey HOW = TextKey.of("jsc.mobile.camera.how", "%s · %s");
    static final TextKey PROCESSING = TextKey.of("jsc.mobile.camera.processing", "Processing: %s%%");
    static final TextKey NOT_SO_SLOW = TextKey.of("jsc.mobile.camera.not_so_slow",
            "Slow motion needs 60 frames a second");
    static final TextKey STILL_KEEPING = TextKey.of("jsc.mobile.camera.still_keeping",
            "The last video is still being kept");
    static final TextKey NO_ROOM = TextKey.of("jsc.mobile.camera.no_room", "No room for a video");
    static final TextKey NOT_FILMED = TextKey.of("jsc.mobile.camera.not_filmed", "The video was not kept");
    /* Under the device while it is aimed, the mouse turning the player's view: what its buttons do. */
    static final TextKey AIM_PHOTO = TextKey.of("jsc.mobile.camera.aim_photo", "Left click: take it");
    static final TextKey AIM_FILM = TextKey.of("jsc.mobile.camera.aim_film", "Left click: start filming");
    static final TextKey AIM_STOP = TextKey.of("jsc.mobile.camera.aim_stop", "Left click: stop filming");
    static final TextKey AIM_BACK = TextKey.of("jsc.mobile.camera.aim_back", "Right click: back to the screen");
    static final TextKey SCREEN_RECORDER = TextKey.of("jsc.mobile.controls.screen_recorder", "Screen record");

    private CameraTexts() {
    }
}
