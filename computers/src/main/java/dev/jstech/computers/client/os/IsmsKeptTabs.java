/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.KeptFields;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The query tabs of a studio window as the computer remembers them with the window, each told by itself: a file saved
 * and not touched since is only its path, and a query with work not saved goes whole. There is room for so many
 * letters, so a query that does not fit is kept in a recovery file of its own on the disk, as Midsoft's studio keeps
 * one, and its tab names that file. A query is never cut: it is there whole, or its file is.
 *
 * <p>Nothing here knows of Minecraft.
 */
final class IsmsKeptTabs {

    /* The names what is told goes by: how many tabs, each tab by its number, and what is in the tab of a number. */
    private static final String TABS = "tabs";
    private static final String TAB = "tab";
    private static final String TEXT = "text";
    private static final String BETWEEN = "\t";
    private static final int WORDS = 3;
    private static final String CHANGED = "1";
    private static final String AS_SAVED = "0";
    /* What the name of a recovery file takes, kept free for a query that has none yet. */
    private static final int RECOVERY_ROOM = 40;
    /* How each line began while the tabs were a line each, in worlds saved by then. */
    private static final String FILE = "file\t";
    private static final String QUERY = "query\t";
    private static final String EDITED = "edited\t";
    private static final String KEPT = "kept\t";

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

        /* Whether what is in it is told: not one its own file holds, nor one still to be read from its recovery. */
        private boolean tells() {
            return (this.unsaved || this.path.isEmpty()) && !(this.text.isEmpty() && !this.recovery.isEmpty());
        }

        private String head() {
            return String.join(BETWEEN, this.path, this.recovery, this.unsaved ? CHANGED : AS_SAVED);
        }
    }

    /** The tabs as the computer keeps them, in no more than {@code most} letters. */
    static String write(final List<Tab> tabs, final int most) {
        final Set<Integer> left = new HashSet<>(tooLong(tabs, most));
        final KeptFields out = new KeptFields().put(TABS, tabs.size());
        for (int i = 0; i < tabs.size(); i++) {
            out.put(TAB + i, tabs.get(i).head());
        }
        for (int i = 0; i < tabs.size(); i++) {
            if (tabs.get(i).tells() && !left.contains(i)) {
                out.put(TEXT + i, tabs.get(i).text());
            }
        }
        return out.write(most);
    }

    /** Which of the tabs, by their place, hold more than the computer keeps in {@code most} letters. */
    static List<Integer> tooLong(final List<Tab> tabs, final int most) {
        int room = most - KeptFields.lettersOf(TABS, Integer.toString(tabs.size()));
        for (int i = 0; i < tabs.size(); i++) {
            final Tab tab = tabs.get(i);
            room -= KeptFields.lettersOf(TAB + i, tab.head())
                    + (tab.tells() && tab.recovery().isEmpty() ? RECOVERY_ROOM : 0);
        }
        final List<Integer> out = new ArrayList<>();
        for (int i = 0; i < tabs.size(); i++) {
            if (!tabs.get(i).tells()) {
                continue;
            }
            final int takes = KeptFields.lettersOf(TEXT + i, tabs.get(i).text());
            if (takes <= room) {
                room -= takes;
            } else {
                out.add(i);
            }
        }
        return out;
    }

    /** The tabs a window had, as {@link #write} left them: one with work not saved says so again. */
    static List<Tab> read(final String state) {
        if (KeptFields.inOwnWords(state)) {
            return readLines(state);
        }
        final KeptFields told = KeptFields.read(state);
        final List<Tab> out = new ArrayList<>();
        for (int i = 0; i < told.number(TABS, 0); i++) {
            final String[] words = told.get(TAB + i).split(BETWEEN, -1);
            if (words.length != WORDS) {
                break;
            }
            final boolean whole = told.has(TEXT + i);
            if (whole || !words[0].isEmpty() || !words[1].isEmpty()) {
                // One that came whole needs no other file to be read from.
                out.add(new Tab(words[0], told.get(TEXT + i), words[2].equals(CHANGED), whole ? "" : words[1]));
            }
        }
        return out;
    }

    /* The tabs as they were kept while each was a line. */
    private static List<Tab> readLines(final String state) {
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
}
