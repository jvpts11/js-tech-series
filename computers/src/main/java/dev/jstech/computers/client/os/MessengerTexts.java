/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the Messenger's windows say (computers/docs/design/programs.md). Kept apart from the windows, so the language
 * generator reads it on a server too, where windows do not exist. People's names, addresses, the names of rooms and of
 * files are data.
 */
@TextHolder
public final class MessengerTexts {

    // At the door.
    static final TextKey ADDRESS = TextKey.of("jsc.messenger.door.address", "Address");
    static final TextKey PASSWORD = TextKey.of("jsc.messenger.door.password", "Password");
    static final TextKey COME_IN_AS = TextKey.of("jsc.messenger.door.come_in_as", "Come in as");
    static final TextKey REMEMBER = TextKey.of("jsc.messenger.door.remember", "Remember me on this computer");
    static final TextKey ALONE = TextKey.of("jsc.messenger.door.alone", "Sign in by itself");
    static final TextKey SIGN_IN = TextKey.of("jsc.messenger.door.sign_in", "Sign in");
    static final TextKey MAKE_ACCOUNT = TextKey.of("jsc.messenger.door.make", "Make an account");
    static final TextKey FORGOT = TextKey.of("jsc.messenger.door.forgot", "I forgot my password");
    static final CountText ACCOUNTS = new CountText(
            TextKey.of("jsc.messenger.door.accounts.one", "%s person here has one"),
            TextKey.of("jsc.messenger.door.accounts.many", "%s people here have one"));
    static final TextKey NO_SERVICE = TextKey.of("jsc.messenger.no_messenger", "No Messenger Service on this network");
    static final TextKey NO_SERVICE_ABOUT = TextKey.of("jsc.messenger.no_messenger.about",
            "It runs on a server of the network, once somebody installs it there.");
    static final TextKey LOOKING = TextKey.of("jsc.messenger.looking", "Looking for the Messenger Service...");

    // Making an account.
    static final TextKey STEP_NAME = TextKey.of("jsc.messenger.make.step.name", "Your name");
    static final TextKey STEP_PICTURE = TextKey.of("jsc.messenger.make.step.picture", "Your picture");
    static final TextKey STEP_PASSWORD = TextKey.of("jsc.messenger.make.step.password", "Your password");
    static final TextKey STEP_FRIENDS = TextKey.of("jsc.messenger.make.step.friends", "Friends");
    static final TextKey NAME_TITLE = TextKey.of("jsc.messenger.make.name", "What should they call you?");
    static final TextKey NAME_ABOUT = TextKey.of("jsc.messenger.make.name.about",
            "The others see this name, and find you by the address under it. The name can change later; the address"
                    + " stays.");
    static final TextKey PICTURE_TITLE = TextKey.of("jsc.messenger.make.picture", "Choose your picture");
    static final TextKey PICTURE_ABOUT = TextKey.of("jsc.messenger.make.picture.about",
            "Everyone you talk to sees it.");
    static final TextKey YOUR_SKIN = TextKey.of("jsc.messenger.make.skin", "Your skin");
    static final TextKey FROM_PICTURES = TextKey.of("jsc.messenger.make.from_pictures", "From your pictures..");
    static final TextKey FROM_PICTURES_ABOUT = TextKey.of("jsc.messenger.make.from_pictures.about",
            "Any picture file on this computer, one a telephone sent here too.");
    static final TextKey SHOWN_AS = TextKey.of("jsc.messenger.make.shown_as", "Shown as");
    static final TextKey AT_DOMAIN = TextKey.of("jsc.messenger.make.at", "@ %s");
    static final TextKey PASSWORD_TITLE = TextKey.of("jsc.messenger.make.password", "Choose a password");
    static final TextKey PASSWORD_ABOUT = TextKey.of("jsc.messenger.make.password.about",
            "Leave it empty and nobody but you opens the account, on any computer of the network.");
    static final TextKey ONCE_MORE = TextKey.of("jsc.messenger.make.once_more", "Once more");
    static final TextKey NOT_THE_SAME = TextKey.of("jsc.messenger.make.not_the_same", "The two are not the same");
    static final TextKey FRIENDS_TITLE = TextKey.of("jsc.messenger.make.friends", "Ask somebody to be friends");
    static final TextKey FRIENDS_ABOUT = TextKey.of("jsc.messenger.make.friends.about",
            "Type an address and press Enter. You can do it later too.");
    static final TextKey BACK = TextKey.of("jsc.messenger.make.back", "< Back");
    static final TextKey NEXT = TextKey.of("jsc.messenger.make.next", "Next >");
    static final TextKey FINISH = TextKey.of("jsc.messenger.make.finish", "Finish");
    static final TextKey CANCEL = TextKey.of("jsc.messenger.cancel", "Cancel");
    static final TextKey PICTURES = TextKey.of("jsc.messenger.pictures", "Pictures");

    // The list.
    static final TextKey FILE = TextKey.of("jsc.messenger.menu.file", "File");
    static final TextKey CONTACTS = TextKey.of("jsc.messenger.menu.contacts", "Contacts");
    static final TextKey ACTIONS = TextKey.of("jsc.messenger.menu.actions", "Actions");
    static final TextKey TOOLS = TextKey.of("jsc.messenger.menu.tools", "Tools");
    static final TextKey HELP = TextKey.of("jsc.messenger.menu.help", "Help");
    static final TextKey PEOPLE = TextKey.of("jsc.messenger.menu.people", "People");
    static final TextKey ROOMS = TextKey.of("jsc.messenger.menu.rooms", "Rooms");
    static final TextKey PERSON = TextKey.of("jsc.messenger.menu.person", "Person");
    static final TextKey SIGN_OUT = TextKey.of("jsc.messenger.menu.sign_out", "Sign out");
    static final TextKey CLOSE = TextKey.of("jsc.messenger.menu.close", "Close");
    static final TextKey YOUR_ACCOUNT = TextKey.of("jsc.messenger.menu.account", "Your account..");
    static final TextKey MESSENGER_HELP = TextKey.of("jsc.messenger.menu.about", "About the Messenger");
    static final CountText NEW_ASKS = new CountText(
            TextKey.of("jsc.messenger.asks.one", "%s new friend asks"),
            TextKey.of("jsc.messenger.asks.many", "%s new friends ask"));
    static final TextKey FIND_SOMEONE = TextKey.of("jsc.messenger.find.someone", "Find someone");
    static final TextKey FRIENDS_HERE = TextKey.of("jsc.messenger.group.friends", "Friends here, %s of %s");
    static final TextKey FRIENDS_FAR = TextKey.of("jsc.messenger.group.far", "%s, %s of %s");
    static final TextKey ROOMS_COUNT = TextKey.of("jsc.messenger.group.rooms", "Rooms, %s");
    static final TextKey NOT_HERE = TextKey.of("jsc.messenger.group.not_here", "Not here, %s");
    static final TextKey ASKING = TextKey.of("jsc.messenger.group.asking", "Asking to be friends, %s");
    static final TextKey OTHERS = TextKey.of("jsc.messenger.group.others", "Other people, %s");
    static final TextKey FOUND = TextKey.of("jsc.messenger.group.found", "Found, %s");
    static final TextKey NOBODY_FOUND = TextKey.of("jsc.messenger.found.none", "Nobody and nothing goes by that");
    static final TextKey HERE_COUNT = TextKey.of("jsc.messenger.here", "%s here");
    static final TextKey HERE_OF = TextKey.of("jsc.messenger.here_of", "%s of %s people here");
    static final TextKey LAST_SEEN = TextKey.of("jsc.messenger.last_seen", "last seen %s");
    static final TextKey WAITING = TextKey.of("jsc.messenger.waiting", "asked, no answer yet");
    static final TextKey KEPT_OUT = TextKey.of("jsc.messenger.kept_out", "blocked");
    static final TextKey SAY_SOMETHING_OF_YOU = TextKey.of("jsc.messenger.words", "Say how you are");
    static final TextKey ADD_FRIEND = TextKey.of("jsc.messenger.add_friend", "Add a friend");
    static final TextKey MAKE_ROOM = TextKey.of("jsc.messenger.make_room", "Make a room");
    static final TextKey TALK = TextKey.of("jsc.messenger.talk", "Talk");
    static final TextKey ADD = TextKey.of("jsc.messenger.add", "Add..");
    static final TextKey ROOM = TextKey.of("jsc.messenger.room", "Room..");
    static final TextKey FRIENDS_WINDOW = TextKey.of("jsc.messenger.friends", "Friends");
    static final TextKey NOBODY_YET = TextKey.of("jsc.messenger.empty.list",
            "Nobody here yet. Add a friend by their address, or make a room.");
    static final TextKey PICK_A_TALK = TextKey.of("jsc.messenger.empty.talk", "Choose somebody, or a room");
    static final TextKey REMOVE_FRIEND = TextKey.of("jsc.messenger.person.remove", "Remove from friends");
    static final TextKey ASK_FRIEND = TextKey.of("jsc.messenger.person.ask", "Ask to be friends");
    public static final TextKey BLOCK = TextKey.of("jsc.messenger.person.block", "Block");
    static final TextKey UNBLOCK = TextKey.of("jsc.messenger.person.unblock", "Unblock");
    static final TextKey SEE_ASK = TextKey.of("jsc.messenger.person.see_ask", "See what they ask");

    // When something was.
    static final TextKey YESTERDAY = TextKey.of("jsc.messenger.when.yesterday", "yesterday");
    static final TextKey TODAY_AT = TextKey.of("jsc.messenger.when.today_at", "today, %s");
    static final TextKey DAY = TextKey.of("jsc.messenger.when.day", "Day %s");
    static final TextKey ON_DAY = TextKey.of("jsc.messenger.when.on_day", "day %s");
    static final TextKey NEVER = TextKey.of("jsc.messenger.when.never", "never");
    static final TextKey NOW_AT = TextKey.of("jsc.messenger.when.now", "now, %s");

    // A conversation.
    static final TextKey CONVERSATION = TextKey.of("jsc.messenger.talk.title", "%s - Conversation");
    static final TextKey TALK_WITH = TextKey.of("jsc.messenger.talk.title.with", "Talk with %s");
    static final TextKey INVITE = TextKey.of("jsc.messenger.talk.invite", "Invite");
    static final TextKey SEND_FILE = TextKey.of("jsc.messenger.talk.send_file", "Send a file");
    static final TextKey SEND_FILE_DOTS = TextKey.of("jsc.messenger.talk.send_file_dots", "Send a file..");
    static final TextKey PICTURE = TextKey.of("jsc.messenger.talk.picture", "Picture");
    static final TextKey PICTURE_DOTS = TextKey.of("jsc.messenger.talk.picture_dots", "Picture..");
    static final TextKey NUDGE = TextKey.of("jsc.messenger.nudge", "Nudge");
    static final TextKey SEND = TextKey.of("jsc.messenger.send", "Send");
    static final TextKey TO = TextKey.of("jsc.messenger.talk.to", "To: %s");
    static final TextKey SAYS = TextKey.of("jsc.messenger.talk.says", "%s says:");
    public static final TextKey WRITING = TextKey.of("jsc.messenger.talk.writing", "%s is writing..");
    static final TextKey LAST_MESSAGE = TextKey.of("jsc.messenger.talk.last", "Last message at %s");
    static final TextKey SAY_SOMETHING = TextKey.of("jsc.messenger.talk.say", "Say something");
    static final TextKey NOTHING_SAID = TextKey.of("jsc.messenger.nothing_said", "Nothing said yet");
    static final TextKey NUDGED = TextKey.of("jsc.messenger.sent_a_nudge", "%s sent a nudge");
    static final TextKey CAME = TextKey.of("jsc.messenger.talk.came", "%s came into the room");
    static final TextKey WENT = TextKey.of("jsc.messenger.talk.went", "%s left the room");
    static final TextKey SENT_PICTURE = TextKey.of("jsc.messenger.talk.sent_picture", "sent a picture");
    static final TextKey SENT_FILE = TextKey.of("jsc.messenger.talk.sent_file", "sent %s");
    static final TextKey YOU_SAID = TextKey.of("jsc.messenger.talk.you", "You: %s");
    static final TextKey THEY_SAID = TextKey.of("jsc.messenger.talk.they", "%s: %s");
    static final TextKey SENDS = TextKey.of("jsc.messenger.talk.sends", "%s sends %s, %s");
    static final TextKey TAKE = TextKey.of("jsc.messenger.talk.take", "Take it");
    static final TextKey NO = TextKey.of("jsc.messenger.talk.no", "No");
    static final TextKey WAITS = TextKey.of("jsc.messenger.talk.waits", "Waiting for %s to take it");
    static final TextKey TAKEN = TextKey.of("jsc.messenger.talk.taken", "Taken");
    static final TextKey REFUSED = TextKey.of("jsc.messenger.talk.refused", "Turned down");
    static final TextKey CANCELLED = TextKey.of("jsc.messenger.talk.cancelled", "Given up");
    static final TextKey LOST = TextKey.of("jsc.messenger.talk.lost", "Lost on the way");
    static final TextKey IS_HERE = TextKey.of("jsc.messenger.talk.is_here", "%s is here");
    static final TextKey IS_HERE_WORDS = TextKey.of("jsc.messenger.talk.is_here_words", "%s is here, %s");
    static final TextKey IS_NOT_HERE = TextKey.of("jsc.messenger.talk.is_not_here",
            "%s is not here: what you write waits");
    static final TextKey IN_A_ROOM = TextKey.of("jsc.messenger.in_a_room", "%s in %s");
    public static final TextKey WANTS_FRIEND = TextKey.of("jsc.messenger.wants_friend", "wants to be your friend");
    static final TextKey SMILE = TextKey.of("jsc.messenger.talk.smile", "A smile");

    // A room.
    static final CountText ROOM_LINE = new CountText(
            TextKey.of("jsc.messenger.room.line.one", "%s, %s person."),
            TextKey.of("jsc.messenger.room.line.many", "%s, %s people."));
    static final TextKey IN_THE_ROOM = TextKey.of("jsc.messenger.room.in_it", "In the room");
    static final TextKey INVITE_SOMEONE = TextKey.of("jsc.messenger.room.invite", "Invite someone");
    static final TextKey SENT_THINGS = TextKey.of("jsc.messenger.room.sent", "Pictures and files");
    static final TextKey SETTINGS = TextKey.of("jsc.messenger.room.settings", "Room settings");
    static final TextKey LEAVE = TextKey.of("jsc.messenger.room.leave", "Leave");
    static final TextKey COME_IN = TextKey.of("jsc.messenger.room.come_in", "Come in");
    static final TextKey EVERYBODY = TextKey.of("jsc.messenger.room.everybody", "Everybody");
    static final TextKey SETTINGS_OF = TextKey.of("jsc.messenger.room.settings_of", "%s: room settings");
    static final TextKey NAME = TextKey.of("jsc.messenger.room.name", "Name");
    static final TextKey ABOUT = TextKey.of("jsc.messenger.room.about", "What it is for");
    static final TextKey WHO_FINDS = TextKey.of("jsc.messenger.room.who_finds", "Who can find it");
    static final TextKey REMOVE = TextKey.of("jsc.messenger.room.remove", "Remove");
    static final TextKey REMOVED = TextKey.of("jsc.messenger.room.removed", "Removed");
    static final TextKey DELETE_ROOM = TextKey.of("jsc.messenger.room.delete", "Delete the room");
    static final TextKey DELETE_SURE = TextKey.of("jsc.messenger.room.delete_sure", "Delete it for all");
    static final TextKey SAVE = TextKey.of("jsc.messenger.save", "Save");
    static final TextKey MAKE = TextKey.of("jsc.messenger.make", "Make it");
    static final TextKey BRING = TextKey.of("jsc.messenger.room.bring", "Bring in");

    // Somebody asks, is asked or is looked for.
    static final TextKey ASKS_TITLE = TextKey.of("jsc.messenger.ask.title", "A friend asks");
    static final TextKey FROM_NETWORK = TextKey.of("jsc.messenger.ask.from", "From %s, which you trust");
    static final TextKey FROM_HERE = TextKey.of("jsc.messenger.ask.from_here", "From this network");
    static final TextKey QUOTED = TextKey.of("jsc.messenger.ask.quoted", "\"%s\"");
    static final TextKey BOTH_KNOW = TextKey.of("jsc.messenger.ask.both_know", "You both know %s.");
    public static final TextKey BE_FRIENDS = TextKey.of("jsc.messenger.ask.be_friends", "Be friends");
    public static final TextKey NOT_NOW = TextKey.of("jsc.messenger.ask.not_now", "Not now");
    static final TextKey QUIET = TextKey.of("jsc.messenger.ask.quiet",
            "Blocking is quiet: %s is not told, and only sees that you are not here.");
    static final TextKey WHOM = TextKey.of("jsc.messenger.pick.whom", "Their name or address");
    static final TextKey WITH_WORDS = TextKey.of("jsc.messenger.pick.words", "A few words to go with it");
    static final TextKey ASK = TextKey.of("jsc.messenger.pick.ask", "Ask");
    static final TextKey FAR_ABOUT = TextKey.of("jsc.messenger.pick.far",
            "Somebody of another network is found by the whole address, as kai@iron-works.com, once the two networks are"
                    + " federated.");

    // Your account.
    static final TextKey ACCOUNT_TITLE = TextKey.of("jsc.messenger.account.title", "Your account");
    static final TextKey NEW_PASSWORD = TextKey.of("jsc.messenger.account.new_password", "New password");
    static final TextKey KEEP_PASSWORD = TextKey.of("jsc.messenger.account.keep_password",
            "Leave both empty to keep the one you have.");

    private MessengerTexts() {
    }
}
