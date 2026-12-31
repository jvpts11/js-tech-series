/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * The words after a Unix command taken apart as they always were: letters after a dash, run together or apart, before
 * or after the names, a long name after two dashes, and {@code --} for "no more of those", so a file whose name
 * begins with a dash can still be named.
 *
 * @param letters the options given, each by its letter, the capital one of a letter kept apart
 * @param names   what is left: the files and folders, in the order they were typed
 * @param unknown the first option the command does not have, as it was typed, or empty
 */
record PosixOptions(Set<Character> letters, List<String> names, String unknown) {

    PosixOptions {
        letters = Set.copyOf(letters);
        names = List.copyOf(names);
    }

    /**
     * Reads them.
     *
     * @param known the letters the command takes
     * @param words the long names it takes, without their dashes, and the letter each stands for
     */
    static PosixOptions of(final List<String> args, final String known, final Map<String, Character> words) {
        final Set<Character> letters = new TreeSet<>();
        final List<String> names = new ArrayList<>();
        String unknown = "";
        boolean over = false;
        for (final String arg : args) {
            if (over || arg.length() < 2 || arg.charAt(0) != '-') {
                names.add(arg);
            } else if (arg.equals("--")) {
                over = true;
            } else if (arg.startsWith("--")) {
                final Character stands = words.get(arg.substring(2));
                if (stands != null) {
                    letters.add(stands);
                } else if (unknown.isEmpty()) {
                    unknown = arg;
                }
            } else {
                for (final char letter : arg.substring(1).toCharArray()) {
                    if (known.indexOf(letter) >= 0) {
                        letters.add(letter);
                    } else if (unknown.isEmpty()) {
                        unknown = String.valueOf(letter);
                    }
                }
            }
        }
        return new PosixOptions(letters, names, unknown);
    }

    /** Whether any of {@code asked} was given. */
    boolean has(final char... asked) {
        for (final char letter : asked) {
            if (this.letters.contains(letter)) {
                return true;
            }
        }
        return false;
    }
}
