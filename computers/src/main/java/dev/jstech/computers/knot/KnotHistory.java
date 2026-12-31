/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeSet;
import org.jetbrains.annotations.Nullable;

/** What a store's commits tell: what the files were at each, what came before what, and where two branches parted. */
public final class KnotHistory {

    /** The most commits any walk goes through. */
    public static final int MOST = 4_096;

    private final IKnotStore store;
    private final Map<String, Optional<KnotCommit>> read = new HashMap<>();

    public KnotHistory(final IKnotStore store) {
        this.store = store;
    }

    /** A file one commit made, changed or took away, and how many lines of it came and went. */
    public record Changed(String path, Kind kind, int added, int removed) {
    }

    /** What became of a file. */
    public enum Kind {
        ADDED,
        MODIFIED,
        DELETED
    }

    @Nullable
    public KnotCommit commit(@Nullable final String id) {
        return id == null ? null : this.read.computeIfAbsent(id, one -> KnotCommit.read(one, this.store.object(one)))
                .orElse(null);
    }

    /** The files as they were at a commit, each path with the id of what it held; none before the first. */
    public Map<String, String> files(@Nullable final String commit) {
        final KnotCommit at = this.commit(commit);
        return at == null ? Map.of() : tree(this.store.object(at.tree()));
    }

    /** What the file at {@code path} read at a commit, or null when it was not there. */
    @Nullable
    public String text(@Nullable final String commit, final String path) {
        final String id = this.files(commit).get(path);
        return id == null ? null : this.store.object(id);
    }

    /** The commits a branch at {@code from} has, newest first; none for null, a repository nobody committed to yet. */
    public List<KnotCommit> log(@Nullable final String from, final int most) {
        return from == null ? List.of() : this.log(List.of(from), most);
    }

    /**
     * The commits any of {@code from} has, the newest first and none before one that came after it, whatever the
     * clocks of the machines they were made on said.
     */
    public List<KnotCommit> log(final Collection<String> from, final int most) {
        final Set<String> all = this.reach(from);
        final Map<String, Integer> after = new HashMap<>();
        for (final String id : all) {
            for (final String parent : this.commit(id).parents()) {
                after.merge(parent, 1, Integer::sum);
            }
        }
        final List<String> order = List.copyOf(all);
        final Map<String, Integer> found = new HashMap<>();
        for (int i = 0; i < order.size(); i++) {
            found.put(order.get(i), i);
        }
        final PriorityQueue<KnotCommit> ready = new PriorityQueue<>(Comparator.comparingLong(KnotCommit::at).reversed()
                .thenComparing(one -> found.get(one.id())));
        all.stream().filter(id -> !after.containsKey(id)).map(this::commit).forEach(ready::add);
        final List<KnotCommit> out = new ArrayList<>();
        while (!ready.isEmpty() && out.size() < most) {
            final KnotCommit next = ready.poll();
            out.add(next);
            for (final String parent : next.parents()) {
                if (after.merge(parent, -1, Integer::sum) == 0 && all.contains(parent)) {
                    ready.add(this.commit(parent));
                }
            }
        }
        return out;
    }

    /** Whether {@code older} is {@code newer} or came somewhere before it. */
    public boolean before(final String older, final String newer) {
        return this.reach(List.of(newer)).contains(older);
    }

    /** How many commits {@code one} has that {@code other} does not. */
    public int ahead(@Nullable final String one, @Nullable final String other) {
        if (one == null) {
            return 0;
        }
        final Set<String> has = this.reach(List.of(one));
        if (other != null) {
            has.removeAll(this.reach(List.of(other)));
        }
        return has.size();
    }

    /** The last commit two branches have in common, or null when they share none. */
    @Nullable
    public String parted(final String one, final String other) {
        final Set<String> common = this.reach(List.of(one));
        common.retainAll(this.reach(List.of(other)));
        final Set<String> older = new HashSet<>();
        for (final String id : common) {
            older.addAll(this.commit(id).parents());
        }
        // One nothing in common came after; of several, which a criss-cross of merges leaves, the newest.
        return common.stream().filter(id -> !older.contains(id)).map(this::commit)
                .max(Comparator.comparingLong(KnotCommit::at)).map(KnotCommit::id).orElse(null);
    }

    /** What a commit did to the files, against the commit it came after on its own branch. */
    public List<Changed> changed(final KnotCommit commit) {
        return this.between(commit.parents().isEmpty() ? null : commit.parents().getFirst(), commit.id());
    }

    /** What is different at {@code after} from {@code before}, by path. */
    public List<Changed> between(@Nullable final String before, final String after) {
        final Map<String, String> was = this.files(before);
        final Map<String, String> is = this.files(after);
        final Set<String> paths = new TreeSet<>(was.keySet());
        paths.addAll(is.keySet());
        final List<Changed> out = new ArrayList<>();
        for (final String path : paths) {
            final String old = was.get(path);
            final String now = is.get(path);
            if (old == null || !old.equals(now)) {
                out.add(this.change(path, old, now));
            }
        }
        return out;
    }

    /** Every commit any of {@code from} is or came after, and that this store has. */
    Set<String> reach(final Collection<String> from) {
        final Set<String> out = new LinkedHashSet<>();
        final Deque<String> next = new ArrayDeque<>(from);
        while (!next.isEmpty() && out.size() < MOST) {
            final String id = next.poll();
            final KnotCommit one = this.commit(id);
            if (one != null && out.add(id)) {
                next.addAll(one.parents());
            }
        }
        return out;
    }

    /** The files a tree lists. */
    static Map<String, String> tree(@Nullable final String written) {
        final Map<String, String> out = new LinkedHashMap<>();
        if (written != null) {
            for (final String line : written.split("\n")) {
                final int mark = line.lastIndexOf('\t');
                if (mark > 0) {
                    out.put(line.substring(0, mark), line.substring(mark + 1));
                }
            }
        }
        return out;
    }

    private Changed change(final String path, @Nullable final String old, @Nullable final String now) {
        final List<KnotDiff.Line> lines = KnotDiff.of(old == null ? null : this.store.object(old),
                now == null ? null : this.store.object(now));
        return new Changed(path, old == null ? Kind.ADDED : now == null ? Kind.DELETED : Kind.MODIFIED,
                KnotDiff.count(lines, KnotDiff.Kind.ADDED), KnotDiff.count(lines, KnotDiff.Kind.REMOVED));
    }
}
