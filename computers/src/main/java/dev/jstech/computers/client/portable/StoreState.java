/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

/** Where a portable's store is on its player's game: the tab chosen, and what is typed in its search. */
public final class StoreState implements IMobileTyping {

    private Tab tab = Tab.OWN_APPS;
    private String search = "";
    private boolean focused;

    private static final int MOST_SEARCH = 32;

    StoreState() {
    }

    /** Goes to the tab {@code to}, its search empty. */
    public void tab(final Tab to) {
        tab = to;
        focused = to == Tab.SEARCH;
        search = "";
    }

    @Override
    public boolean type(final char letter) {
        if (!focused || search.length() >= MOST_SEARCH) {
            return false;
        }
        search += letter;
        return true;
    }

    @Override
    public boolean erase() {
        if (!focused) {
            return false;
        }
        search = search.isEmpty() ? "" : search.substring(0, search.length() - 1);
        return true;
    }

    /** From a search back to the store's first page. */
    @Override
    public boolean back() {
        if (!focused && tab == Tab.OWN_APPS) {
            return false;
        }
        tab(Tab.OWN_APPS);
        return true;
    }

    Tab tab() {
        return tab;
    }

    /** What is typed in the search, or empty for nothing. */
    String search() {
        return search;
    }

    boolean focused() {
        return focused;
    }

    /** The search is touched: what is typed goes in it. */
    void focus() {
        focused = true;
    }

    /** What a store lists. */
    public enum Tab {
        /** The apps of the system's own maker and the network's. */
        OWN_APPS,
        /** The games players made. */
        GAMES,
        /** Everything players made. */
        PLAYERS,
        /** What players made, those on the most devices first. */
        TOP,
        /** The apps on the device a newer version of is out. */
        UPDATES,
        /** Everything whose name has what is typed. */
        SEARCH
    }
}
