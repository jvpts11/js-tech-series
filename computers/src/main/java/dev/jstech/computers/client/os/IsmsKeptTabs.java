/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.ArrayList;
import java.util.List;

/**
 * The query tabs of a studio window as the computer remembers them with the window, a line each: a file saved and not
 * touched since is only its path, and a query with work not saved goes whole. What a computer remembers of a window is
 * short, so a query that does not fit is kept in a recovery file of its own on the disk, as Midsoft's studio keeps
 * one, and the line names that file. A query is never cut: it is there whole, or its file is.
 *
 * <p>Nothing here knows of Minecraft.
 */
final class IsmsKeptTabs {

    private static final String FILE = "file\t";
    private static final String QUERY = "query\t";
    private static final String EDITED = "edited\t";
    private static final String KEPT = "kept\t";
    /* What the line that names a tab's recovery file takes beside the path of the file it was opened from. */
    private static final int NAMING_LINE = 40;

    private IsmsKeptTabs() {
    }

    /**
     * A query tab.
     *
     * @param path     the file it was opened from or saved to, empty for none
     * @param text     what is in it; empty in a tab whose text is still in a file, read back or not opened yet
     * @param unsaved  whether that is not what its file holds
     * @param recovery the recovery file its text is in, empty for none
     */
    record Tab(String path, String text, boolean unsaved, String recovery) {
    }

    /** The tabs as the computer keeps them, in no more than {@code most} letters. */
    static String write(final List<Tab> tabs, final int most) {
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < tabs.size(); i++) {
            final Tab tab = tabs.get(i);
            final String line = travels(tab, roomFor(tabs, i, out.length(), most)) ? whole(tab)
                    : !tab.recovery().isEmpty() ? KEPT + tab.recovery() + "\t" + tab.path()
                    : tab.path().isEmpty() ? "" : FILE + tab.path();
            if (!line.isEmpty()) {
                out.append(line).append('\n');
            }
        }
        return out.toString();
    }

    /** Which of the tabs, by their place, hold more than the computer keeps in {@code most} letters. */
    static List<Integer> tooLong(final List<Tab> tabs, final int most) {
        final List<Integer> out = new ArrayList<>();
        int used = 0;
        for (int i = 0; i < tabs.size(); i++) {
            if (travels(tabs.get(i), roomFor(tabs, i, used, most))) {
                used += whole(tabs.get(i)).length() + 1;
            } else {
                used += naming(tabs.get(i));
                out.add(i);
            }
        }
        return out;
    }

    /** The tabs a window had, as {@link #write} left them: one with work not saved says so again. */
    static List<Tab> read(final String state) {
        final List<Tab> out = new ArrayList<>();
        for (final String line : state.split("\n")) {
            if (line.startsWith(FILE)) {
                out.add(new Tab(line.substring(FILE.length()), "", false, ""));
            } else if (line.startsWith(QUERY)) {
                final String text = IsmsQueryEscaping.unescape(line.substring(QUERY.length()));
                out.add(new Tab("", text, !text.isEmpty(), ""));
            } else if (line.startsWith(EDITED)) {
                final int tab = line.indexOf('\t', EDITED.length());
                if (tab > 0) {
                    out.add(new Tab(line.substring(EDITED.length(), tab),
                            IsmsQueryEscaping.unescape(line.substring(tab + 1)), true, ""));
                }
            } else if (line.startsWith(KEPT)) {
                final int tab = line.indexOf('\t', KEPT.length());
                if (tab > 0) {
                    out.add(new Tab(line.substring(tab + 1), "", true, line.substring(KEPT.length(), tab)));
                }
            }
        }
        return out;
    }

    /* What is left for the tab at {@code index} once each one after it has room for the line that names its file. */
    private static int roomFor(final List<Tab> tabs, final int index, final int used, final int most) {
        int room = most - used;
        for (int i = index + 1; i < tabs.size(); i++) {
            room -= naming(tabs.get(i));
        }
        return room;
    }

    private static int naming(final Tab tab) {
        return NAMING_LINE + tab.path().length();
    }

    /*
     * Whether the tab's whole line fits; one saved and not touched since is named by its file, however long it is, and
     * one whose text has not been read back from its recovery file yet by that file.
     */
    private static boolean travels(final Tab tab, final int room) {
        if (tab.text().isEmpty() && !tab.recovery().isEmpty()) {
            return false;
        }
        return !tab.unsaved() && !tab.path().isEmpty() || whole(tab).length() < room;
    }

    private static String whole(final Tab tab) {
        if (tab.path().isEmpty()) {
            return QUERY + IsmsQueryEscaping.escape(tab.text());
        }
        return tab.unsaved() ? EDITED + tab.path() + "\t" + IsmsQueryEscaping.escape(tab.text()) : FILE + tab.path();
    }
}
