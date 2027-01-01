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
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * The rows of Virtual Studio's Solution Explorer, as a tree: a solution, its projects, what each depends on, and its
 * files in the folders they are in, folders before files and each by its name. While something is searched for every
 * branch is open, and only the rows it is found in are left, with those they hang from. Pure.
 */
final class StudioTree {

    private final List<Row> rows = new ArrayList<>();
    private final String query;

    /** A tree of what has {@code query} in its name, or of everything when it is empty. */
    StudioTree(final String query) {
        this.query = query.trim().toLowerCase(Locale.ROOT);
    }

    /** Adds a row with nothing under it. */
    void leaf(final int depth, final String label, final Kind kind, final String project, final String path) {
        this.rows.add(new Row(depth, label, kind, project, path, Fold.NONE, false));
    }

    /**
     * Adds a row others hang from.
     *
     * @param open   whether the player left it open
     * @param strong whether it stands out, as the project Start runs does
     * @return whether what hangs from it is to be added: it is open, or something is searched for
     */
    boolean branch(final int depth, final String label, final Kind kind, final String project, final String path,
                   final boolean open, final boolean strong) {
        final boolean shows = open || !this.query.isEmpty();
        this.rows.add(new Row(depth, label, kind, project, path, shows ? Fold.OPEN : Fold.SHUT, strong));
        return shows;
    }

    /**
     * Adds {@code files}, each a path from the project's folder and what it is, in the folders they are in.
     *
     * @param at   where on the disk a path from the project's folder is
     * @param open whether the player left a folder open, by its path on the disk
     */
    void files(final int depth, final String project, final Map<String, Kind> files, final UnaryOperator<String> at,
               final Predicate<String> open) {
        final Folder top = new Folder();
        files.forEach((file, kind) -> {
            Folder in = top;
            int from = 0;
            for (int slash = file.indexOf('/'); slash >= 0; slash = file.indexOf('/', from)) {
                in = in.folders.computeIfAbsent(file.substring(from, slash), name -> new Folder());
                from = slash + 1;
            }
            in.files.put(file.substring(from), new Leaf(file, kind));
        });
        folder(depth, project, top, "", at, open);
    }

    /** The rows, top to bottom. */
    List<Row> rows() {
        if (this.query.isEmpty()) {
            return List.copyOf(this.rows);
        }
        final boolean[] kept = new boolean[this.rows.size()];
        for (int i = 0; i < kept.length; i++) {
            if (!this.rows.get(i).label().toLowerCase(Locale.ROOT).contains(this.query)) {
                continue;
            }
            kept[i] = true;
            // The rows it hangs from: the nearest above it of each lesser depth.
            int depth = this.rows.get(i).depth();
            for (int above = i - 1; above >= 0 && depth > 0; above--) {
                if (this.rows.get(above).depth() < depth) {
                    depth = this.rows.get(above).depth();
                    kept[above] = true;
                }
            }
        }
        final List<Row> found = new ArrayList<>();
        for (int i = 0; i < kept.length; i++) {
            if (kept[i]) {
                found.add(this.rows.get(i));
            }
        }
        return found;
    }

    private void folder(final int depth, final String project, final Folder folder, final String path,
                        final UnaryOperator<String> at, final Predicate<String> open) {
        folder.folders.forEach((name, inner) -> {
            final String where = at.apply(path + name);
            if (branch(depth, name, Kind.FOLDER, project, where, open.test(where), false)) {
                folder(depth + 1, project, inner, path + name + "/", at, open);
            }
        });
        folder.files.forEach((name, file) -> leaf(depth, name, file.kind(), project, at.apply(file.path())));
    }

    /** What a row is of. */
    enum Kind {
        SOLUTION, PROJECT, DEPENDENCIES, DEPENDENCY, PROPERTIES,
        /** A folder of a project, opened and shut in the studio. */
        FOLDER,
        SOURCE, OUTPUT,
        /** A file or a folder as the disk has it. */
        ON_DISK
    }

    /** Whether others hang from a row, and whether they show. */
    enum Fold { NONE, SHUT, OPEN }

    /**
     * One row.
     *
     * @param depth   how many rows it hangs from
     * @param label   its name
     * @param kind    what it is of
     * @param project the project it is in, or none
     * @param path    where on the disk it is, or empty for what is not a file
     * @param fold    whether others hang from it
     * @param strong  whether it stands out, as the project Start runs does
     */
    record Row(int depth, String label, Kind kind, String project, String path, Fold fold, boolean strong) {
    }

    /* A folder's folders and files, each by its name, whatever the case. */
    private static final class Folder {

        private final Map<String, Folder> folders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER
                .thenComparing(String::compareTo));
        private final Map<String, Leaf> files = new TreeMap<>(String.CASE_INSENSITIVE_ORDER
                .thenComparing(String::compareTo));
    }

    /* A file: its path from the project's folder, and what it is. */
    private record Leaf(String path, Kind kind) {
    }
}
