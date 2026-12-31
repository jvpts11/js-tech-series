/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/** What goes from one repository to another when a branch is pushed, fetched or cloned: only what the other lacks. */
public final class KnotWire {

    private KnotWire() {
    }

    /** How sending a branch went. */
    public enum Sent {
        NEW_BRANCH,
        MOVED,
        UP_TO_DATE,
        /** The other side has commits this one does not: they are fetched and merged first. */
        BEHIND,
        NO_ROOM
    }

    /**
     * Copies the commit {@code id} and everything it came after, with their files, into {@code to}; false when there
     * was no room, in which case no name there points at half of it.
     */
    public static boolean copy(final IKnotStore from, final IKnotStore to, final String id) {
        final KnotHistory history = new KnotHistory(from);
        final List<KnotCommit> commits = new ArrayList<>();
        final Set<String> things = new LinkedHashSet<>();
        for (final String one : history.reach(List.of(id))) {
            if (to.object(one) == null) {
                final KnotCommit commit = history.commit(one);
                commits.add(commit);
                things.addAll(history.files(one).values());
                things.add(commit.tree());
            }
        }
        for (final String thing : things) {
            final String content = from.object(thing);
            if (content != null && to.object(thing) == null && !to.keep(thing, content)) {
                return false;
            }
        }
        // The oldest first, so a commit there always has the ones it came after.
        for (final KnotCommit commit : commits.reversed()) {
            if (!to.keep(commit.id(), commit.written())) {
                return false;
            }
        }
        return true;
    }

    /** Sends the branch {@code branch} as it is at {@code id}. */
    public static Sent push(final IKnotStore from, final IKnotStore to, final String branch, final String id) {
        final String ref = IKnotStore.HEADS + branch;
        final String there = to.refs().get(ref);
        if (id.equals(there)) {
            return Sent.UP_TO_DATE;
        }
        if (there != null && !new KnotHistory(from).before(there, id)) {
            return Sent.BEHIND;
        }
        if (!copy(from, to, id) || !to.point(ref, id)) {
            return Sent.NO_ROOM;
        }
        return there == null ? Sent.NEW_BRANCH : Sent.MOVED;
    }

    /** Brings what {@code from} has of every branch and tag, its branches kept as the remote {@code name}'s. */
    public static boolean fetch(final IKnotStore from, final IKnotStore to, final String name) {
        for (final Map.Entry<String, String> ref : from.refs().entrySet()) {
            if (!copy(from, to, ref.getValue())) {
                return false;
            }
            final String kept = kept(ref.getKey(), name);
            if (kept != null && !ref.getValue().equals(to.refs().get(kept)) && !to.point(kept, ref.getValue())) {
                return false;
            }
        }
        return true;
    }

    @Nullable
    private static String kept(final String ref, final String remote) {
        return ref.startsWith(IKnotStore.HEADS)
                ? IKnotStore.REMOTES + remote + "/" + ref.substring(IKnotStore.HEADS.length())
                : ref.startsWith(IKnotStore.TAGS) ? ref : null;
    }
}
