/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the Messenger Service's own window says, apart from it so the language generator reads it on a server too. */
@TextHolder
public final class MessengerServiceTexts {

    static final TextKey TITLE = TextKey.of("jsc.messenger_service.title", "%s on %s");
    static final TextKey ACCOUNTS = TextKey.of("jsc.messenger_service.tab.accounts", "Accounts");
    static final TextKey ROOMS = TextKey.of("jsc.messenger_service.tab.rooms", "Rooms");
    static final TextKey KEEPS = TextKey.of("jsc.messenger_service.tab.keeps", "What it keeps");
    static final TextKey RULES = TextKey.of("jsc.messenger_service.tab.rules", "Rules");
    static final TextKey FIGURE_ACCOUNTS = TextKey.of("jsc.messenger_service.figure.accounts", "accounts");
    static final TextKey FIGURE_HERE = TextKey.of("jsc.messenger_service.figure.here", "here now");
    static final TextKey FIGURE_ROOMS = TextKey.of("jsc.messenger_service.figure.rooms", "rooms");
    static final TextKey FIGURE_DISK = TextKey.of("jsc.messenger_service.figure.disk", "on disk");
    static final TextKey FIND = TextKey.of("jsc.messenger_service.find", "Find an account");
    static final TextKey PERSON = TextKey.of("jsc.messenger_service.head.person", "Person");
    static final TextKey STATE = TextKey.of("jsc.messenger_service.head.state", "State");
    static final TextKey FRIENDS = TextKey.of("jsc.messenger_service.head.friends", "Friends");
    static final TextKey LAST_HERE = TextKey.of("jsc.messenger_service.head.last_here", "Last here");
    static final TextKey ROOM = TextKey.of("jsc.messenger_service.head.room", "Room");
    static final TextKey OPEN_TO = TextKey.of("jsc.messenger_service.head.open_to", "Who finds it");
    static final TextKey PEOPLE = TextKey.of("jsc.messenger_service.head.people", "People");
    static final TextKey OWNER = TextKey.of("jsc.messenger_service.head.owner", "Owner");
    static final TextKey CONVERSATION = TextKey.of("jsc.messenger_service.head.conversation", "Conversation");
    static final TextKey LINES = TextKey.of("jsc.messenger_service.head.lines", "Lines");
    static final TextKey SIZE = TextKey.of("jsc.messenger_service.head.size", "Size");
    static final TextKey LAST_SAID = TextKey.of("jsc.messenger_service.head.last_said", "Last said");
    static final TextKey ASKED = TextKey.of("jsc.messenger_service.asked", "Password asked");
    static final TextKey NEW_PASSWORD = TextKey.of("jsc.messenger_service.new_password", "New password");
    static final TextKey SEND_OUT = TextKey.of("jsc.messenger_service.send_out", "Send out");
    static final TextKey DELETE = TextKey.of("jsc.messenger_service.delete", "Delete");
    static final TextKey SURE = TextKey.of("jsc.messenger_service.sure", "Delete it?");
    static final TextKey DELETE_ALL = TextKey.of("jsc.messenger_service.delete_all", "Delete all");
    static final TextKey SET = TextKey.of("jsc.messenger_service.set", "Set it");
    static final TextKey PASSWORD_FOR = TextKey.of("jsc.messenger_service.password_for", "The new password of %s");
    static final TextKey NEW_ADDRESS = TextKey.of("jsc.messenger_service.new_address", "Address");
    static final TextKey NEW_NAME = TextKey.of("jsc.messenger_service.new_name", "Name");
    static final TextKey MAKE = TextKey.of("jsc.messenger_service.make", "Make it");
    static final TextKey OWN_TALK = TextKey.of("jsc.messenger_service.own_talk",
            "What two people say to each other is theirs: only its size is shown here.");
    static final TextKey NOTHING_KEPT = TextKey.of("jsc.messenger_service.nothing", "Nothing has been said yet.");
    static final TextKey NOBODY = TextKey.of("jsc.messenger_service.nobody", "Nobody has an account yet.");
    static final TextKey RULE_ACCOUNTS = TextKey.of("jsc.messenger_service.rule.accounts", "Ask for an account");
    static final TextKey RULE_ACCOUNTS_ABOUT = TextKey.of("jsc.messenger_service.rule.accounts.about",
            "Everybody signs in. With this off nobody does: whoever opens the Messenger is in it by their own name, and"
                    + " every conversation is where it was.");
    static final TextKey RULE_FAR = TextKey.of("jsc.messenger_service.rule.far", "Friends of other networks");
    static final TextKey RULE_FAR_ABOUT = TextKey.of("jsc.messenger_service.rule.far.about",
            "People of the networks this one is federated with may be friends here, and come into the rooms that are"
                    + " wide open. With this off they are not reached, and find nobody here.");
    static final TextKey NOT_HERE = TextKey.of("jsc.messenger_service.not_here",
            "This window works at the server that runs the Messenger Service.");
    static final TextKey LOOKING = TextKey.of("jsc.messenger_service.looking", "Asking the service...");

    private MessengerServiceTexts() {
    }
}
