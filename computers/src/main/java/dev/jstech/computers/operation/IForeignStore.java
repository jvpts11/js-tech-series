/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.storage.StorageKey;

import java.util.Map;

/**
 * Another mod's storage network a block of J's Computers lends one of ours, counted as its storage the way an External
 * Storage Bus lends a chest (computers/docs/design/storage.md): AE2's through an ME Computational Interface, Refined
 * Storage's through a Refined Computational Interface. It shows only what the other network holds of its own, never
 * what it sees of ours, so nothing is counted twice.
 */
public interface IForeignStore {

    /** What it holds, by key. */
    Map<StorageKey, Long> view();

    /** How much of {@code key} it holds. */
    long count(StorageKey key);

    /** Takes up to {@code amount} of {@code key} out of it: how much it gave. */
    long take(StorageKey key, long amount);

    /** Puts up to {@code amount} of {@code key} into it: how much it took. */
    long give(StorageKey key, long amount);

    /** How many more items, or buckets, it has room for. */
    long room();

    /** A number that changes whenever what it holds does: the network's index reads it again only then. */
    long signature();
}
