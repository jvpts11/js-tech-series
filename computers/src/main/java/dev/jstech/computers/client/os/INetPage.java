/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

/** One page of the Network Manager, drawn afresh each frame from what the window was last told. */
interface INetPage {

    /** Draws it in that room, noting with the pen whatever a click answers to. */
    void render(PagePen pen, int x, int y, int w, int h);

    /** The wheel turned over it, one notch up for 1 and down for -1; whether it moved anything. */
    default boolean scrolled(final int notches) {
        return false;
    }

    /** What it is written in, for a page with a field to search by; null for none. */
    default SearchBox search() {
        return null;
    }

    /**
     * Declares what somebody put in the page, each thing named after {@code page}: what it lists, what is open in it
     * and how far down it is read. What is sought is the window's to declare.
     */
    void shares(SharedFields fields, String page);
}
