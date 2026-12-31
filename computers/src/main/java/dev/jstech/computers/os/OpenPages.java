/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The pages a text editor has open, as its window tells them to the machine: the file each is of, what is written on
 * it, saved or not, and where its reader is. So whoever sits down at the machine next finds the pages as they were
 * left, and whoever looks at its monitor reads what is being typed.
 *
 * <p>Each page is told by itself, and what is written on it apart from the rest of it ({@link KeptFields}), so two
 * people writing on two of them, or on two places of one, both keep what they wrote. There is room for so many
 * letters: the page in front has the first of it, then those with changes on no disk, then the rest; a page whose text
 * does not fit goes without, and is read from its file again.
 *
 * @param pages the pages, in the order of their tabs
 * @param front which is in front, counted from nought
 */
public record OpenPages(List<Page> pages, int front) {

    private static final String BREAK = "\n";
    private static final String FIELD = "\t";
    /* The names what is told goes by: how many pages, which is in front, and what is written on the page of a number. */
    private static final String PAGES = "pages";
    private static final String FRONT = "front";
    private static final String TEXT = "text";
    private static final int WORDS = 6;
    private static final String CHANGED = "1";
    private static final String KEPT = "0";

    public OpenPages {
        pages = List.copyOf(pages);
        front = Math.max(0, Math.min(front, pages.size() - 1));
    }

    /**
     * One page.
     *
     * @param path    the file it is of, or empty for a page never saved
     * @param name    what its tab is called
     * @param line    the line its cursor is on, counted from nought
     * @param column  how far along that line
     * @param first   the first line shown
     * @param changed whether it holds what its file does not
     * @param text    what is written on it, or null when that is not told and its file is to be read
     */
    public record Page(String path, String name, int line, int column, int first, boolean changed,
                       @Nullable String text) {

        public Page {
            path = plain(path);
            name = plain(name);
            line = Math.max(0, line);
            column = Math.max(0, column);
            first = Math.max(0, first);
        }

        private String head() {
            return String.join(FIELD, this.path, this.name, String.valueOf(this.line), String.valueOf(this.column),
                    String.valueOf(this.first), this.changed ? CHANGED : KEPT);
        }

        /* A name goes on one line, between two marks: neither may be in it. */
        private static String plain(final String word) {
            return word == null ? "" : word.replace(BREAK, " ").replace(FIELD, " ");
        }
    }

    /** The pages in at most {@code most} letters. */
    public String write(final int most) {
        final KeptFields out = new KeptFields().put(PAGES, this.pages.size()).put(FRONT, this.front);
        for (int i = 0; i < this.pages.size(); i++) {
            out.put(Integer.toString(i), this.pages.get(i).head());
        }
        int left = most - out.write(Integer.MAX_VALUE).length();
        if (left < 0) {
            return "";
        }
        for (final int index : byNeed()) {
            final String text = this.pages.get(index).text();
            if (text == null) {
                continue;
            }
            final int more = KeptFields.lettersOf(TEXT + index, text);
            if (more <= left) {
                out.put(TEXT + index, text);
                left -= more;
            }
        }
        return out.write(most);
    }

    /** The pages {@code written} tells of; none for what no editor wrote. */
    public static OpenPages read(final String written) {
        final KeptFields told = KeptFields.read(written);
        final List<Page> pages = new ArrayList<>();
        for (int i = 0; i < told.number(PAGES, 0); i++) {
            final String[] words = told.get(Integer.toString(i)).split(FIELD, -1);
            if (words.length != WORDS) {
                break;
            }
            pages.add(new Page(words[0], words[1], number(words[2]), number(words[3]), number(words[4]),
                    words[5].equals(CHANGED), told.has(TEXT + i) ? told.get(TEXT + i) : null));
        }
        return new OpenPages(pages, told.number(FRONT, 0));
    }

    /* The places of the pages, the one that most needs its text told first. */
    private List<Integer> byNeed() {
        final List<Integer> order = new ArrayList<>(this.pages.size());
        if (!this.pages.isEmpty()) {
            order.add(this.front);
        }
        for (final boolean changed : new boolean[] {true, false}) {
            for (int i = 0; i < this.pages.size(); i++) {
                if (i != this.front && this.pages.get(i).changed() == changed) {
                    order.add(i);
                }
            }
        }
        return order;
    }

    private static int number(final String word) {
        try {
            return Integer.parseInt(word);
        } catch (final NumberFormatException unreadable) {
            return 0;
        }
    }
}
