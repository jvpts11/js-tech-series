/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words of Your phone, and its tabs in their order. */
@TextHolder
final class YourPhoneTexts {

    static final TextKey TITLE = TextKey.of("jsc.your_phone.title", "Your phone");
    static final TextKey ON_WIFI = TextKey.of("jsc.your_phone.on_wifi", "%s%%, on %s");
    static final TextKey OFF_WIFI = TextKey.of("jsc.your_phone.off_wifi", "%s%%, not on a network");
    static final TextKey FIND_IT = TextKey.of("jsc.your_phone.find_it", "Find it");
    static final TextKey RINGING = TextKey.of("jsc.your_phone.ringing", "Ringing");
    static final TextKey NO_PHONE = TextKey.of("jsc.your_phone.no_phone",
            "Carry a phone with Droidix and it shows here, its screen and all.");
    static final TextKey IS_OFF = TextKey.of("jsc.your_phone.is_off", "The phone is off: its battery is empty.");
    static final TextKey LOCKED = TextKey.of("jsc.your_phone.locked", "Unlock the phone to see what is on it.");
    static final TextKey NEW_PICTURES = TextKey.of("jsc.your_phone.new_pictures", "New pictures");
    static final TextKey NO_PICTURES = TextKey.of("jsc.your_phone.no_pictures", "The phone has taken no pictures.");
    static final TextKey KEEP = TextKey.of("jsc.your_phone.keep", "Keep on this PC");
    static final TextKey NO_TALKS = TextKey.of("jsc.your_phone.no_talks", "Nobody has written yet.");
    static final TextKey SIGN_IN = TextKey.of("jsc.your_phone.sign_in", "Sign in to the Messenger");
    static final TextKey NO_FILES = TextKey.of("jsc.your_phone.no_files", "No songs and no apps' packages on it yet.");
    static final TextKey SONG = TextKey.of("jsc.your_phone.song", "Song");
    static final TextKey PACKAGE = TextKey.of("jsc.your_phone.package", "App");
    static final TextKey ON_THE_PHONE = TextKey.of("jsc.your_phone.on_the_phone", "on the phone");
    static final TextKey DROP = TextKey.of("jsc.your_phone.drop", "Drop files here to send them to the phone");

    private YourPhoneTexts() {
    }

    /** What it shows of the phone. */
    @TextHolder
    enum Tab implements IStableName {
        MESSAGES("messages", TextKey.of("jsc.your_phone.tab.messages", "Messages")),
        PICTURES("pictures", TextKey.of("jsc.your_phone.tab.pictures", "Pictures")),
        FILES("files", TextKey.of("jsc.your_phone.tab.files", "Files")),
        APPS("apps", TextKey.of("jsc.your_phone.tab.apps", "Apps"));

        private final String serializedName;
        private final TextKey word;

        Tab(final String serializedName, final TextKey word) {
            this.serializedName = serializedName;
            this.word = word;
        }

        TextKey word() {
            return this.word;
        }

        @Override
        public String serializedName() {
            return this.serializedName;
        }
    }
}
