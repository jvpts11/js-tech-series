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

/** The words of Soundfoundry on the portables (computers/docs/design/sound.md). */
@TextHolder
final class TunerTexts {

    static final TextKey LIBRARY = TextKey.of("jsc.mobile.tuner.library", "Library");
    static final TextKey LIKED = TextKey.of("jsc.mobile.tuner.liked", "Liked");
    static final TextKey ON_DEVICE = TextKey.of("jsc.mobile.tuner.on_device", "On device");
    static final TextKey SERVER = TextKey.of("jsc.mobile.tuner.server", "Server");
    static final TextKey PLAYING_FROM = TextKey.of("jsc.mobile.tuner.playing_from", "Playing from Soundfoundry Server");
    static final TextKey PLAYING_HERE = TextKey.of("jsc.mobile.tuner.playing_here", "Playing from");
    static final TextKey THIS_PHONE = TextKey.of("jsc.mobile.tuner.this_phone", "This phone");
    static final TextKey THIS_TABLET = TextKey.of("jsc.mobile.tuner.this_tablet", "This tablet");
    static final TextKey QUEUE = TextKey.of("jsc.mobile.tuner.queue", "Queue");
    static final TextKey LISTEN_ON = TextKey.of("jsc.mobile.tuner.listen_on", "Listen on");
    static final TextKey NO_OUTPUTS = TextKey.of("jsc.mobile.tuner.no_outputs",
            "A computer of the network that is on, with a sound card and speakers, shows up here");
    static final TextKey SERVERS = TextKey.of("jsc.mobile.tuner.servers", "Soundfoundry Servers");
    static final TextKey NO_SERVER = TextKey.of("jsc.mobile.tuner.no_server",
            "No Soundfoundry Server in reach. Songs kept on the device still play.");
    static final TextKey EMPTY_LIBRARY = TextKey.of("jsc.mobile.tuner.empty_library",
            "The server's library has no songs yet");
    static final TextKey NO_LIKES = TextKey.of("jsc.mobile.tuner.no_likes", "Touch a song's heart to find it here");
    static final TextKey NONE_KEPT = TextKey.of("jsc.mobile.tuner.none_kept",
            "Keep a song with its arrow, or copy some from a computer, and it plays with no network");
    static final TextKey COPY_FROM = TextKey.of("jsc.mobile.tuner.copy_from", "Copy from a computer");
    static final TextKey GONE = TextKey.of("jsc.mobile.tuner.gone", "Not in reach");
    static final TextKey ASKING = TextKey.of("jsc.mobile.tuner.asking", "Looking for your music...");

    private TunerTexts() {
    }
}
