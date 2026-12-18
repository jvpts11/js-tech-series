/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import java.util.Objects;

/**
 * One of a computer's dial-up connections, as Dial-Up Networking keeps it: what it is called, the number it dials, and
 * the user name and password it signs in with, the password kept only when the player asked it to be.
 *
 * @param name     what the connection is called, the icon's name
 * @param number   the telephone number it dials
 * @param user     the user name it signs in with
 * @param password the password it signs in with, empty when it is not kept
 */
public record DialUpConnection(String name, String number, String user, String password) {

    /** The longest name, number, user name or password kept. */
    public static final int MOST_TEXT = 32;
    /** What a new connection is called until it is first connected, after the network it reaches. */
    public static final String NEW_NAME = "My Connection";

    public DialUpConnection {
        name = clip(Objects.requireNonNullElse(name, NEW_NAME).strip());
        name = name.isEmpty() ? NEW_NAME : name;
        number = clip(Objects.requireNonNullElse(number, "").strip());
        user = clip(Objects.requireNonNullElse(user, "").strip());
        password = clip(Objects.requireNonNullElse(password, ""));
    }

    /** The same connection under another name. */
    public DialUpConnection named(final String newName) {
        return new DialUpConnection(newName, number, user, password);
    }

    /** Whether it still has the name a new connection starts with, and so takes the far network's once it connects. */
    public boolean unnamed() {
        return name.startsWith(NEW_NAME);
    }

    private static String clip(final String text) {
        return text.length() > MOST_TEXT ? text.substring(0, MOST_TEXT) : text;
    }
}
