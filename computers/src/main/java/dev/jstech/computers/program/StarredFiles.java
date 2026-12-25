/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.os.fs.FsPaths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The files and folders a person starred on a computer, in the order they were starred, as GNOME Files' Starred lists
 * them. Which of the two each is is kept with it, since a name says nothing of it ("v1.2" can be a folder, "Makefile"
 * a file). Pure: no game types.
 */
public final class StarredFiles {

    /* Each path and whether it is a folder. */
    private final Map<String, Boolean> kept = new LinkedHashMap<>();

    /** As many as a computer keeps. */
    public static final int MOST = 256;
    /** The longest one of {@link #encoded()} is. */
    public static final int MOST_LETTERS = FsPaths.MAX_PATH_LENGTH + 2;
    private static final String FOLDER = "d|";
    private static final String FILE = "f|";

    /** One of them as it is kept and sent: its kind's mark, then its path. */
    public static String encode(final String path, final boolean folder) {
        return (folder ? FOLDER : FILE) + path;
    }

    /** Whether {@code encoded} is a folder's. */
    public static boolean folder(final String encoded) {
        return encoded.startsWith(FOLDER);
    }

    /** The path {@code encoded} is of, or empty when it is none. */
    public static String path(final String encoded) {
        return encoded.startsWith(FOLDER) || encoded.startsWith(FILE) ? encoded.substring(FOLDER.length()) : "";
    }

    /** Stars what {@code encoded} says, at the end; one already starred stays where it is. False when it cannot be. */
    public boolean star(final String encoded) {
        final String path = path(encoded);
        if (path.isBlank() || path.length() > FsPaths.MAX_PATH_LENGTH
                || this.kept.size() >= MOST && !this.kept.containsKey(path)) {
            return false;
        }
        this.kept.put(path, folder(encoded));
        return true;
    }

    /** Takes the star off the file or the folder at {@code path}. */
    public void unstar(final String path) {
        this.kept.remove(path);
    }

    /** All of them, each as {@link #encode} writes it. */
    public List<String> encoded() {
        final List<String> out = new ArrayList<>(this.kept.size());
        this.kept.forEach((path, folder) -> out.add(encode(path, folder)));
        return List.copyOf(out);
    }

    /** Keeps these alone, as a save or the server has them. */
    public void setEncoded(final List<String> encoded) {
        this.kept.clear();
        encoded.forEach(this::star);
    }
}
