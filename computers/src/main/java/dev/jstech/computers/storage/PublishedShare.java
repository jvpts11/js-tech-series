/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.storage;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.ToLongFunction;

/**
 * Which of a disk's items its owner's slider shows to the network (computers/docs/design/storage.md), by key and how
 * many of each. They are chosen once, when the slider is set, and stay the same ones after: what the network takes of
 * them is gone from the share, and nothing private moves up into the room it left. Only what the owner puts on the
 * disk fills the share again.
 *
 * <p>Pure: no part of the game.
 *
 * @param <K> what the disk's items are told apart by
 */
final class PublishedShare<K> {

    private final Map<K, Long> counts = new LinkedHashMap<>();
    private final ToLongFunction<K> unitWeight;
    /* The share the counts were chosen for, in thousandths of the disk; {@link #UNSET} before any was. */
    private int permille = UNSET;

    static final int UNSET = -1;
    private static final int WHOLE = 1000;

    /** A share of nothing yet, its items weighing what {@code unitWeight} says one of each does. */
    PublishedShare(final ToLongFunction<K> unitWeight) {
        this.unitWeight = unitWeight;
    }

    /** Whether it shows a part of the disk, whose items have to be told from the private ones. */
    boolean partial() {
        return permille > 0 && permille < WHOLE;
    }

    /** The share its counts were chosen for, in thousandths, or {@link #UNSET}. */
    int permille() {
        return permille;
    }

    /** What it counts of each key, as it is saved. */
    Map<K, Long> counts() {
        return Map.copyOf(counts);
    }

    /**
     * What of {@code contents} the network may read on a disk of {@code capacityWeight} whose slider is at {@code
     * share}, in a map of the caller's own: chosen now when the slider moved since it was last asked, in the order the
     * disk holds its items.
     */
    Map<K, Long> of(final Map<K, Long> contents, final long capacityWeight, final int share) {
        if (share != permille) {
            permille = share;
            counts.clear();
            if (partial()) {
                counts.putAll(DiskStorageView.publicView(contents, capacityWeight, share, unitWeight));
            }
        }
        if (!partial()) {
            return DiskStorageView.publicView(contents, capacityWeight, share, unitWeight);
        }
        final Map<K, Long> open = new LinkedHashMap<>();
        for (final Map.Entry<K, Long> count : counts.entrySet()) {
            // What the owner took of it is gone from the share too.
            final long there = Math.min(count.getValue(), contents.getOrDefault(count.getKey(), 0L));
            if (there > 0L) {
                open.put(count.getKey(), there);
            }
        }
        return open;
    }

    /** {@code amount} of {@code key} were put on the disk by its owner, in {@code contents} already. */
    void added(final Map<K, Long> contents, final K key, final long amount, final long capacityWeight,
               final int share) {
        if (share != permille || !partial()) {
            return; // chosen afresh when it is next asked
        }
        final long held = contents.getOrDefault(key, 0L);
        final long before = Math.min(counts.getOrDefault(key, 0L), Math.max(0L, held - amount));
        long room = DiskStorageView.publicBudget(capacityWeight, share);
        for (final Map.Entry<K, Long> open : of(contents, capacityWeight, share).entrySet()) {
            if (!open.getKey().equals(key)) {
                room -= open.getValue() * unitWeight.applyAsLong(open.getKey());
            }
        }
        final long unit = unitWeight.applyAsLong(key);
        final long now = before + Math.min(amount, Math.max(0L, room - before * unit) / unit);
        if (now > 0L) {
            counts.put(key, now);
        } else {
            counts.remove(key);
        }
    }

    /** {@code amount} of {@code key} left the share for good, of a disk that held {@code held} of it before. */
    void taken(final K key, final long amount, final long held) {
        if (!partial()) {
            return;
        }
        final long left = Math.min(counts.getOrDefault(key, 0L), held) - amount;
        if (left > 0L) {
            counts.put(key, left);
        } else {
            counts.remove(key);
        }
    }

    /** Puts back what was saved of it. */
    void restore(final int share, final Map<K, Long> saved) {
        permille = share;
        counts.clear();
        counts.putAll(saved);
    }
}
