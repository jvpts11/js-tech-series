/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import dev.jstech.computers.program.KnotRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What a KnotHub kept before its repositories were anybody's: one history of files, each repository a top folder of it.
 * Every one becomes a repository of whoever began it, open to all as it was, with every commit made there; the files
 * pushed one by one, in no folder, become the network's own.
 */
public final class KnotBefore {

    private KnotBefore() {
    }

    /** Takes all of {@code old} into {@code hub}; false when it held nothing. */
    public static boolean take(final KnotRepository old, final KnotHub hub) {
        boolean any = false;
        for (final KnotRepository.Hosted one : old.repositories()) {
            final boolean loose = one.name().isEmpty();
            final String owner = loose ? KnotHub.NETWORK : one.owner();
            final KnotShelf shelf = new KnotShelf();
            final List<KnotRepository.Commit> commits = old.commits(one.name()).reversed();
            for (final KnotRepository.Commit commit : commits) {
                final Map<String, String> files = new HashMap<>();
                for (final KnotRepository.Changed file : old.filesOf(commit.number())) {
                    if (KnotRepository.topOf(file.path()).equals(one.name())) {
                        files.put(loose ? file.path() : file.path().substring(one.name().length() + 1),
                                old.at(file.path(), commit.number()));
                    }
                }
                KnotHub.commit(shelf, KnotFolder.MAIN, files, commit.author(), commit.at(), commit.message());
            }
            final KnotHub.Repo made = new KnotHub.Repo(owner, loose ? KnotHub.FILES : free(hub, owner,
                    called(one.name())), shelf, commits.isEmpty() ? one.lastAt() : commits.getFirst().at());
            if (!loose) {
                hub.meet(owner, made.since());
                // Anybody could push to it then, so whoever did still may.
                made.holds(List.of(), commits.stream().map(KnotRepository.Commit::author).distinct()
                        .filter(author -> !author.equalsIgnoreCase(owner)).toList(), List.of(), List.of(), List.of());
            }
            hub.restore(made);
            any = true;
        }
        return any;
    }

    /* Two folders may come to the same name once written as a repository's: the second takes a number. */
    private static String free(final KnotHub hub, final String owner, final String name) {
        String out = name;
        for (int i = 2; hub.repo(owner, out) != null; i++) {
            out = name + "-" + i;
        }
        return out;
    }

    /** A folder's name as a repository's may be. */
    public static String called(final String folder) {
        final String clean = folder.replaceAll("[^A-Za-z0-9._-]+", "-").replaceAll("^[^A-Za-z0-9]+", "");
        return clean.isEmpty() ? "repository" : clean.substring(0, Math.min(40, clean.length()));
    }
}
