/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * A circle of waits: each of its members waits for something the next one holds, and the last for something the first
 * does, so none of them would ever go on.
 *
 * <p>The search costs in proportion to how many wait and how many hold, however many of them want the same thing:
 * each waiter is followed once, and so is each holder of a thing, by whichever waiter comes to it first. Following
 * every holder again for every waiter costs the square of it, which thousands of Operations waiting on one item turn
 * into a server that stands still. The path is a list rather than calls within calls, since a chain of waits may be as
 * long as there are Operations.
 *
 * @param <W> who waits and holds
 * @param <K> what is waited for and held
 */
final class WaitCircle<W, K> {

    private final Map<W, Set<K>> waits;
    private final Map<K, Set<W>> owners;
    /** What each holds of the things waited for: {@link #owners} the other way round. */
    private final Map<W, List<K>> owned = new HashMap<>();
    /** The holders of each thing not followed yet, shared by everyone waiting for it. */
    private final Map<K, Iterator<W>> left = new HashMap<>();
    /** How many of the holders of each thing are on the path. */
    private final Map<K, Integer> onPath = new HashMap<>();
    private final Set<W> seen = new HashSet<>();
    private final List<Step<W, K>> path = new ArrayList<>();

    private WaitCircle(final Map<W, Set<K>> waits, final Map<K, Set<W>> owners) {
        this.waits = waits;
        this.owners = owners;
        owners.forEach((key, holders) -> {
            left.put(key, holders.iterator());
            holders.forEach(holder -> owned.computeIfAbsent(holder, any -> new ArrayList<>()).add(key));
        });
    }

    /**
     * The first circle found among {@code waits}, what each waits for, and {@code owners}, who holds each of those
     * things, its members in the order one waits on the next; empty when there is none. One that waits for more of
     * what it holds some of itself is not waiting on itself.
     */
    static <W, K> List<W> first(final Map<W, Set<K>> waits, final Map<K, Set<W>> owners) {
        final WaitCircle<W, K> search = new WaitCircle<>(waits, owners);
        for (final W start : waits.keySet()) {
            final List<W> found = search.from(start);
            if (!found.isEmpty()) {
                return found;
            }
        }
        return List.of();
    }

    private List<W> from(final W start) {
        if (!seen.add(start)) {
            return List.of();
        }
        enter(start);
        while (!path.isEmpty()) {
            final Step<W, K> at = path.getLast();
            if (at.key == null) {
                if (!at.keys.hasNext()) {
                    leave();
                    continue;
                }
                at.key = at.keys.next();
                final int back = holderOnPath(at.key, at.who);
                if (back >= 0) {
                    return path.subList(back, path.size()).stream().map(step -> step.who).toList();
                }
            }
            final W next = unseenHolder(at.key);
            if (next == null) {
                at.key = null;
            } else {
                enter(next);
            }
        }
        return List.of();
    }

    private void enter(final W who) {
        path.add(new Step<>(who, waits.getOrDefault(who, Set.of()).iterator()));
        owned.getOrDefault(who, List.of()).forEach(key -> onPath.merge(key, 1, Integer::sum));
    }

    private void leave() {
        final W who = path.removeLast().who;
        owned.getOrDefault(who, List.of()).forEach(key -> onPath.merge(key, -1, Integer::sum));
    }

    /* Where on the path a holder of {@code key} other than {@code who} is, the nearest one, or -1 for none. */
    private int holderOnPath(final K key, final W who) {
        final Set<W> holders = owners.getOrDefault(key, Set.of());
        if (onPath.getOrDefault(key, 0) - (holders.contains(who) ? 1 : 0) <= 0) {
            return -1;
        }
        for (int i = path.size() - 1; i >= 0; i--) {
            final W one = path.get(i).who;
            if (!one.equals(who) && holders.contains(one)) {
                return i;
            }
        }
        return -1;
    }

    @Nullable
    private W unseenHolder(final K key) {
        final Iterator<W> rest = left.get(key);
        while (rest != null && rest.hasNext()) {
            final W holder = rest.next();
            if (seen.add(holder)) {
                return holder;
            }
        }
        return null;
    }

    /** One on the path: who, what it waits for still to follow, and the one of those being followed now. */
    private static final class Step<W, K> {

        private final W who;
        private final Iterator<K> keys;
        @Nullable
        private K key;

        private Step(final W who, final Iterator<K> keys) {
            this.who = who;
            this.keys = keys;
        }
    }
}
