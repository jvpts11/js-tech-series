/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import org.jetbrains.annotations.Nullable;

/**
 * What a Messenger window, a telephone's Messenger or the Messenger Service's own window asks of the service. Each says
 * what its words are, in order, after the conversation or the room it is about.
 */
public enum MessengerAct {

    /** The window is there and wants the service's state; the words are the conversations open in it. */
    LOOK("look"),
    /** The window was closed. */
    CLOSE("close"),
    /** Address, the password's mark, whether to be remembered here, whether to sign in by itself here, the mood. */
    SIGN_IN("sign_in"),
    SIGN_OUT("sign_out"),
    /** Address, name, picture, the password's mark, the mood, then the addresses to ask to be friends. */
    MAKE("make"),
    /** Address: whoever keeps the service is told a new password is wanted. */
    FORGOT("forgot"),
    /** The mood's id. */
    MOOD("mood"),
    /** The words beside one's name. */
    WORDS("words"),
    /** Name and picture. */
    SHOW("show"),
    /** The new password's mark, empty for none. */
    LOCK("lock"),
    /** What is said, and the colour it is written in. */
    SAY("say"),
    NUDGE("nudge"),
    /** Something is being written there; a word of any kind says it stopped. */
    WRITING("writing"),
    /** The path of a file on the computer the window is on, and whether it is sent as a picture. */
    SEND("send"),
    /** The line's number: what came with it is taken onto this computer, turned down or given up. */
    TAKE("take"),
    TURN_DOWN("turn_down"),
    GIVE_UP("give_up"),
    /** An address as typed, and the words sent with it. */
    ASK("ask"),
    /** Each about the person whose address is its word. */
    ACCEPT("accept"),
    NOT_NOW("not_now"),
    BLOCK("block"),
    UNBLOCK("unblock"),
    DROP("drop"),
    /** Name, what it is for, who can find it, then whom to bring in. */
    MAKE_ROOM("make_room"),
    ENTER("enter"),
    INVITE("invite"),
    LEAVE("leave"),
    /** Name, what it is for, who can find it, then each person's address and role, or {@code out}. */
    SETTINGS("settings"),
    DELETE_ROOM("delete_room"),
    /** What to look for among the people and the rooms. */
    FIND("find"),
    /** What a picture is known by: a drawing's mark, or a line's number in the conversation named. */
    PICTURE("picture"),
    /* What only a window at the service's own server is answered. */
    DESK("desk"),
    /** Address, name, the password's mark. */
    DESK_MAKE("desk_make"),
    /** Address, the new password's mark. */
    DESK_LOCK("desk_lock"),
    DESK_SEND_OUT("desk_send_out"),
    DESK_DELETE_ACCOUNT("desk_delete_account"),
    DESK_DELETE_ROOM("desk_delete_room"),
    DESK_DELETE_KEPT("desk_delete_kept"),
    DESK_DELETE_ALL("desk_delete_all"),
    /** {@code open} or {@code federated}, and {@code yes} or {@code no}. */
    DESK_RULE("desk_rule");

    private final String id;

    MessengerAct(final String id) {
        this.id = id;
    }

    /** What it is sent as. */
    public String id() {
        return id;
    }

    /** Whether it is the service's own window asking, which only its server's screen may. */
    public boolean desk() {
        return id.startsWith("desk");
    }

    /** The act sent as {@code id}, or null for none. */
    @Nullable
    public static MessengerAct byId(final String id) {
        for (final MessengerAct act : values()) {
            if (act.id.equals(id)) {
                return act;
            }
        }
        return null;
    }
}
