/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.store.StoreKind;
import org.jetbrains.annotations.Nullable;

/**
 * Where a portable's store is on its player's game: the tab chosen, what is typed in its search, the app whose page is
 * open and which part of it, and what is asked over it before the app is installed.
 */
public final class StoreState implements IMobileTyping {

    private Tab tab = Tab.OWN_APPS;
    private String search = "";
    private boolean focused;
    @Nullable
    private StoreKind kind;
    /* The app whose page is open, by what it goes by; empty with a list shown. */
    private String open = "";
    private int part;
    private Sheet sheet = Sheet.NONE;
    private boolean card;

    private static final int MOST_SEARCH = 32;

    StoreState() {
    }

    /** Goes to the tab {@code to}, its search empty. */
    public void tab(final Tab to) {
        tab = to;
        focused = to == Tab.SEARCH;
        search = "";
        kind = null;
        leavePage();
    }

    @Override
    public boolean type(final char letter) {
        if (!focused || !open.isEmpty() || search.length() >= MOST_SEARCH) {
            return false;
        }
        search += letter;
        return true;
    }

    @Override
    public boolean erase() {
        if (!focused || !open.isEmpty()) {
            return false;
        }
        search = search.isEmpty() ? "" : search.substring(0, search.length() - 1);
        return true;
    }

    /** What is asked is put away first, then the page left, then a category or a search, back to the first list. */
    @Override
    public boolean back() {
        if (sheet != Sheet.NONE) {
            sheet = Sheet.NONE;
            return true;
        }
        if (!open.isEmpty()) {
            leavePage();
            return true;
        }
        if (kind != null) {
            kind = null;
            return true;
        }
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
        return focused && open.isEmpty();
    }

    /** The search is touched: what is typed goes in it. */
    void focus() {
        focused = true;
    }

    /** The search is put away with what was typed in it. */
    void leaveSearch() {
        focused = false;
        search = "";
    }

    /** The kind of app listed, or null for the list of kinds. */
    @Nullable
    StoreKind kind() {
        return kind;
    }

    void kind(@Nullable final StoreKind of) {
        kind = of;
    }

    /** The app whose page is open, by what it goes by; empty with a list shown. */
    String open() {
        return open;
    }

    /** Opens the page of the app that goes by {@code id}. */
    public void open(final String id) {
        open = id;
        part = 0;
        sheet = Sheet.NONE;
        card = false;
    }

    void leavePage() {
        open = "";
        part = 0;
        sheet = Sheet.NONE;
    }

    /** The part of an app's page shown, on the stores whose pages have parts. */
    int part() {
        return part;
    }

    void part(final int to) {
        part = to;
    }

    /** What is asked over the page. */
    Sheet sheet() {
        return sheet;
    }

    /** Asks {@code to} over the page. */
    public void sheet(final Sheet to) {
        sheet = to;
    }

    /** Whether the memory card is chosen for the app about to be installed. */
    boolean card() {
        return card;
    }

    void card(final boolean on) {
        card = on;
    }

    /** What a store lists. */
    public enum Tab {
        /** The store's first page: the systems' own apps, those that suit the network first. */
        OWN_APPS,
        /** The kinds of app, and the apps of one. */
        KINDS,
        /** The games players made. */
        GAMES,
        /** Everything players made. */
        PLAYERS,
        /** Everything, those on the most devices first. */
        TOP,
        /** What is on the device already. */
        MINE,
        /** The apps on the device a newer version of is out. */
        UPDATES,
        /** Everything whose name has what is typed. */
        SEARCH
    }

    /** What is asked over an app's page. */
    public enum Sheet {
        NONE,
        /** What the app may use of the device, which Droidix asks since 2014. */
        ASKS,
        /** The device has no room for it: what fills the room. */
        NO_ROOM,
        /** Where a Frames Pocket with a memory card puts it. */
        WHERE
    }
}
