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

/** The words of the portables' notes app and music player (computers/docs/design/wireless.md). */
@TextHolder
final class NotesMusicTexts {

    static final TextKey NEW_NOTE = TextKey.of("jsc.portable.notes.new_note", "New note");
    static final TextKey NEW = TextKey.of("jsc.portable.notes.new", "New");
    static final TextKey ONE_NOTE = TextKey.of("jsc.portable.notes.one_note", "1 note");
    static final TextKey NOTES = TextKey.of("jsc.portable.notes.count", "%s notes");
    static final TextKey NO_NOTES = TextKey.of("jsc.portable.notes.none", "No notes yet");
    static final TextKey DAY = TextKey.of("jsc.portable.notes.day", "Day %s");
    static final TextKey DONE = TextKey.of("jsc.portable.notes.done", "Done");
    static final TextKey CUT = TextKey.of("jsc.portable.notes.cut", "Cut");
    static final TextKey COPY = TextKey.of("jsc.portable.notes.copy", "Copy");
    static final TextKey PASTE = TextKey.of("jsc.portable.notes.paste", "Paste");
    static final TextKey SHARE = TextKey.of("jsc.portable.notes.share", "Share");
    static final TextKey SELECT_ALL = TextKey.of("jsc.portable.notes.select_all", "Select all");
    static final TextKey DELETE = TextKey.of("jsc.portable.notes.delete", "Delete");
    static final TextKey SHARE_TO = TextKey.of("jsc.portable.notes.share_to", "Share to a computer");
    static final TextKey TAP_A_LINE = TextKey.of("jsc.portable.notes.tap_a_line",
            "Tap a line to copy it; type to write");
    static final TextKey SONGS = TextKey.of("jsc.portable.music.count", "%s songs");
    static final TextKey ONE_SONG = TextKey.of("jsc.portable.music.one_song", "1 song");
    static final TextKey ON_THIS_PHONE = TextKey.of("jsc.portable.music.on_this_device", "On this device");
    static final TextKey NO_SONGS = TextKey.of("jsc.portable.music.none",
            "No songs yet: copy them from a computer below");
    static final TextKey FROM_A_COMPUTER = TextKey.of("jsc.portable.music.from_a_computer",
            "Copy songs from a computer");
    static final TextKey PLAY = TextKey.of("jsc.portable.music.play", "Play");
    static final TextKey PAUSE = TextKey.of("jsc.portable.music.pause", "Pause");
    static final TextKey NEXT = TextKey.of("jsc.portable.music.next", "Next");
    static final TextKey PREVIOUS = TextKey.of("jsc.portable.music.previous", "Previous");
    static final TextKey NOTHING_PLAYING = TextKey.of("jsc.portable.music.nothing_playing", "Nothing playing");

    private NotesMusicTexts() {
    }
}
