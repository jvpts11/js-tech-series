/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * One commit: who saved what the files were, when and saying what, and the commits it came after, one for an ordinary
 * commit, two for one that brought two branches together, none for the first.
 *
 * @param id      its id, worked out from all the rest
 * @param parents the ids of the commits it came after, the branch it was made on first
 * @param tree    the id of the list of its files
 * @param author  who made it
 * @param at      the world's time it was made at, in ticks
 * @param message what they said of it
 */
public record KnotCommit(String id, List<String> parents, String tree, String author, long at, String message) {

    private static final String PARENT = "parent ";
    private static final String TREE = "tree ";
    private static final String AUTHOR = "author ";
    private static final String AT = "at ";
    private static final int SHORT = 7;

    public KnotCommit {
        parents = List.copyOf(parents);
    }

    /** Makes one, its id worked out from what it says. */
    public static KnotCommit of(final List<String> parents, final String tree, final String author, final long at,
                                final String message) {
        final String said = message.isBlank() ? "no message" : message.strip();
        final String by = author.isBlank() ? "somebody" : author.replace('\n', ' ');
        final KnotCommit made = new KnotCommit("", parents, tree, by, at, said);
        return new KnotCommit(KnotIds.of("commit", made.written()), parents, tree, by, at, said);
    }

    /** The one kept under {@code id} as {@code written}, or nothing for what is no commit. */
    public static Optional<KnotCommit> read(final String id, @Nullable final String written) {
        if (written == null || !written.startsWith(TREE)) {
            return Optional.empty();
        }
        final int body = written.indexOf("\n\n");
        if (body < 0) {
            return Optional.empty();
        }
        final List<String> parents = new ArrayList<>(2);
        String tree = "";
        String author = "";
        long at = 0L;
        for (final String line : written.substring(0, body).split("\n")) {
            if (line.startsWith(TREE)) {
                tree = line.substring(TREE.length());
            } else if (line.startsWith(PARENT)) {
                parents.add(line.substring(PARENT.length()));
            } else if (line.startsWith(AUTHOR)) {
                author = line.substring(AUTHOR.length());
            } else if (line.startsWith(AT)) {
                try {
                    at = Long.parseLong(line.substring(AT.length()));
                } catch (final NumberFormatException edited) {
                    return Optional.empty();
                }
            }
        }
        return tree.isEmpty() || author.isEmpty() ? Optional.empty()
                : Optional.of(new KnotCommit(id, parents, tree, author, at, written.substring(body + 2)));
    }

    /** The commit as it is kept. */
    public String written() {
        final StringBuilder out = new StringBuilder(TREE).append(this.tree).append('\n');
        for (final String parent : this.parents) {
            out.append(PARENT).append(parent).append('\n');
        }
        return out.append(AUTHOR).append(this.author).append('\n').append(AT).append(this.at).append("\n\n")
                .append(this.message).toString();
    }

    /** The first letters of its id, which is what people call it by. */
    public String shortId() {
        return shortOf(this.id);
    }

    public static String shortOf(final String id) {
        return id.substring(0, Math.min(SHORT, id.length()));
    }

    /** The first line of what was said, for a list. */
    public String title() {
        final int end = this.message.indexOf('\n');
        return end < 0 ? this.message : this.message.substring(0, end);
    }

    public boolean merges() {
        return this.parents.size() > 1;
    }

    /** A tree as it is kept: each file's path and the id of what it held, a line each. */
    static String tree(final Map<String, String> files) {
        final StringBuilder out = new StringBuilder();
        files.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(file ->
                out.append(file.getKey()).append('\t').append(file.getValue()).append('\n'));
        return out.toString();
    }

    /** Whether any of {@code ids} is this commit, by its whole id or the letters it begins with. */
    static Optional<String> named(final Collection<String> ids, final String typed) {
        if (typed.length() < 4) {
            return Optional.empty();
        }
        final List<String> found = ids.stream().filter(id -> id.startsWith(typed)).toList();
        return found.size() == 1 ? Optional.of(found.getFirst()) : Optional.empty();
    }
}
