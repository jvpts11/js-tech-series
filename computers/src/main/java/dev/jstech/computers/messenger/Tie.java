/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

/** What one person is to another on the Messenger, seen from the first. */
public enum Tie {

    /** Nothing: somebody who can be found, and talked to. */
    NONE("none"),
    /** The first asked to be friends and waits for an answer. */
    ASKED("asked"),
    /** The other asks to be friends. */
    ASKS("asks"),
    FRIENDS("friends"),
    /** The first keeps the other out, who is not told. */
    BLOCKED("blocked");

    private final String id;

    Tie(final String id) {
        this.id = id;
    }

    /** What it is sent as. */
    public String id() {
        return id;
    }

    /** The tie sent as {@code id}; none for anything else. */
    public static Tie byId(final String id) {
        for (final Tie tie : values()) {
            if (tie.id.equals(id)) {
                return tie;
            }
        }
        return NONE;
    }
}
