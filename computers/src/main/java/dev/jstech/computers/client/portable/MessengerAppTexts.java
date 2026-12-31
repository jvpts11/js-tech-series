/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What a telephone's Messenger says, apart from its page so the language generator reads it on a server too. */
@TextHolder
public final class MessengerAppTexts {

    static final TextKey TALKS = TextKey.of("jsc.mobile.messenger.talks", "Talks");
    static final TextKey PEOPLE = TextKey.of("jsc.mobile.messenger.people", "People");
    static final TextKey ROOMS = TextKey.of("jsc.mobile.messenger.rooms", "Rooms");
    static final TextKey YOU = TextKey.of("jsc.mobile.messenger.you", "You");
    static final TextKey ASKS = TextKey.of("jsc.mobile.messenger.asks", "Asks");
    static final TextKey FIND = TextKey.of("jsc.mobile.messenger.find", "Find a person or room");
    static final TextKey SAY = TextKey.of("jsc.mobile.messenger.say", "Say something");
    static final TextKey YOU_ASKED = TextKey.of("jsc.mobile.messenger.you_asked", "YOU ASKED");
    static final TextKey WAITING = TextKey.of("jsc.mobile.messenger.waiting", "Waiting for an answer");
    static final TextKey NO_MESSENGER = TextKey.of("jsc.mobile.messenger.none",
            "No server on this network runs the Messenger");
    static final TextKey NO_TALKS = TextKey.of("jsc.mobile.messenger.no_talks",
            "Nobody to talk to yet. Find somebody above.");
    static final TextKey SIGN_IN = TextKey.of("jsc.mobile.messenger.sign_in", "Sign in");
    static final TextKey MAKE = TextKey.of("jsc.mobile.messenger.make", "Make an account");
    static final TextKey ADDRESS = TextKey.of("jsc.mobile.messenger.address", "Address");
    static final TextKey NAME = TextKey.of("jsc.mobile.messenger.name", "Name");
    static final TextKey PASSWORD = TextKey.of("jsc.mobile.messenger.password", "Password");
    static final TextKey NO_PASSWORD = TextKey.of("jsc.mobile.messenger.no_password", "Password, or none");
    static final TextKey ALONE = TextKey.of("jsc.mobile.messenger.alone", "Sign in by itself");
    static final TextKey SIGN_OUT = TextKey.of("jsc.mobile.messenger.sign_out", "Sign out");
    static final TextKey WORDS = TextKey.of("jsc.mobile.messenger.words", "Say how you are");
    static final CountText ROOM_LINE = new CountText(
            TextKey.of("jsc.mobile.messenger.room_line.one", "%s person, %s here"),
            TextKey.of("jsc.mobile.messenger.room_line.many", "%s people, %s here"));
    static final TextKey ON_A_COMPUTER = TextKey.of("jsc.mobile.messenger.on_a_computer", "Take it on a computer");

    private MessengerAppTexts() {
    }
}
