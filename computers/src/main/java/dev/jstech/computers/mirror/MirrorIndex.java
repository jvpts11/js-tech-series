/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A repository's index, the {@code Packages} file in its folder (computers/docs/design/internet.md): one line for each
 * package it holds, its name, version, size in megabytes and section, as a Debian archive keeps one. What the folder
 * holds is what the file says, so a backup of the disk keeps the mirror and a format takes it away.
 *
 * <p>Pure: no part of the game.
 */
public final class MirrorIndex {

    /** The index's file name in a repository's folder. */
    public static final String FILE = "Packages";
    private static final String SEPARATOR = " ";
    private static final int FIELDS = 4;

    private MirrorIndex() {
    }

    /** Whether a package may be called {@code name}: it is the name of its file in its repository's folder. */
    public static boolean isName(final String name) {
        return !name.isBlank() && name.indexOf('/') < 0 && name.indexOf('\\') < 0 && !".".equals(name)
                && !"..".equals(name);
    }

    /** The packages {@code text} lists, by name, in its order; a line that is not one is skipped. */
    public static Map<String, Entry> read(final String text) {
        final Map<String, Entry> out = new LinkedHashMap<>();
        for (final String line : text.split("\n")) {
            final String[] parts = line.trim().split("\\s+");
            // The index may be another player's mirror's: a name that is a path would write outside its repository.
            if (parts.length < FIELDS || !isName(parts[0])) {
                continue;
            }
            try {
                out.put(parts[0], new Entry(parts[0], parts[1], Integer.parseInt(parts[2]), parts[3]));
            } catch (final NumberFormatException notASize) {
                // A hand-edited line with no size is not a package the mirror can serve.
            }
        }
        return out;
    }

    /** The index that lists {@code entries}, a line each, in their order. */
    public static String write(final Iterable<Entry> entries) {
        final StringBuilder out = new StringBuilder();
        for (final Entry entry : entries) {
            out.append(entry.name()).append(SEPARATOR).append(entry.version()).append(SEPARATOR)
                    .append(entry.sizeMb()).append(SEPARATOR).append(entry.section()).append('\n');
        }
        return out.toString();
    }

    /** {@code index} with {@code added} put in: a package it had already takes the newer line. */
    public static String with(final String index, final List<Entry> added) {
        final Map<String, Entry> all = read(index);
        for (final Entry entry : added) {
            all.put(entry.name(), entry);
        }
        return write(new ArrayList<>(all.values()));
    }

    /**
     * One package of a repository.
     *
     * @param name    how its package manager names it
     * @param version its version
     * @param sizeMb  what it takes
     * @param section the part of the repository it is filed in ({@code editors}, {@code devel}...)
     */
    public record Entry(String name, String version, int sizeMb, String section) {

        public Entry {
            name = name.trim().replace(' ', '-');
            version = version.isBlank() ? "1.0" : version.trim().replace(' ', '-');
            sizeMb = Math.max(1, sizeMb);
            section = section.isBlank() ? "misc" : section.trim().replace(' ', '-');
        }
    }
}
