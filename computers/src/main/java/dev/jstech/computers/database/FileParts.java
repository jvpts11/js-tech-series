/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.os.fs.StoredFile;
import java.util.ArrayList;
import java.util.List;

/**
 * A text an engine writes that may be longer than one file holds (a backup set, an unplugged catalogue), kept in as
 * many files as it needs, side by side: the first by its own name, the ones after it the same name with .2, .3 and on.
 * Every file but the last is full, which is how a reader knows that another follows.
 *
 * <p>Pure: no part of the game.
 */
final class FileParts {

    /** The most files one text is kept in: past it the text is not written at all. */
    static final int MOST = 64;

    private FileParts() {
    }

    /** {@code text} as the files that keep it, in order: one, unless it is longer than a file holds. */
    static List<String> of(final String text) {
        final List<String> parts = new ArrayList<>();
        int from = 0;
        do {
            final int to = endOf(text, from);
            parts.add(text.substring(from, to));
            from = to;
        } while (from < text.length());
        return parts;
    }

    /** The path of the file number {@code part}, counted from 0, of the text kept at {@code path}. */
    static String pathOf(final String path, final int part) {
        return part == 0 ? path : path + "." + (part + 1);
    }

    /** Whether {@code part} is as long as a file goes, so that another one follows it. */
    static boolean full(final String part) {
        return part.length() >= StoredFile.MOST_CHARS - 1;
    }

    /* Where the file beginning at {@code from} ends: what a file holds, never in the middle of a character. */
    private static int endOf(final String text, final int from) {
        final int to = Math.min(text.length(), from + StoredFile.MOST_CHARS);
        return to < text.length() && Character.isHighSurrogate(text.charAt(to - 1)) ? to - 1 : to;
    }
}
