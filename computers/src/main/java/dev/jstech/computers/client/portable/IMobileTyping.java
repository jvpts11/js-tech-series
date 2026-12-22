/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

/**
 * An app's page that is typed into and goes back inside itself (computers/docs/design/wireless.md): the letters, the
 * rubbing out and the Enter its device's screen hands the app open, and the step back it takes before the system goes
 * home.
 */
interface IMobileTyping {

    /** Types {@code letter}; false when nothing takes it. */
    boolean type(char letter);

    /** Takes the last letter of what is being typed; false when nothing is. */
    boolean erase();

    /** Enter: does what typing here ends in; false when it does nothing. */
    default boolean enter() {
        return false;
    }

    /** Goes back a step inside the app; false when it is at its first page. */
    boolean back();
}
