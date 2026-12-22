/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

/** Where a portable's Files is on its player's game: the package picked, and the computer looked at, by its node. */
final class FilesState implements IMobileTyping {

    private String computer = "";
    private String picked = "";

    /** The computer looked at, or empty for the device itself. */
    String computer() {
        return computer;
    }

    void look(final String node) {
        computer = node;
        picked = "";
    }

    /** The package picked, by its name on the device or its path on the computer, or empty for none. */
    String picked() {
        return picked;
    }

    void pick(final String name) {
        picked = name;
    }

    @Override
    public boolean type(final char letter) {
        return false;
    }

    @Override
    public boolean erase() {
        return false;
    }

    /** From a package picked to its list, from a computer to the device. */
    @Override
    public boolean back() {
        if (!picked.isEmpty()) {
            picked = "";
            return true;
        }
        if (!computer.isEmpty()) {
            computer = "";
            return true;
        }
        return false;
    }
}
