/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What a disk's slider shows to the network: the same items until it moves, never topped up by private ones. */
class PublishedShareTest {

    private final Map<String, Long> contents = new LinkedHashMap<>();
    private PublishedShare<String> share;

    private static final long ITEM = 1_000L;
    /* A disk of a hundred items, a tenth of it shown. */
    private static final long DISK = 100L * ITEM;
    private static final int TENTH = 100;

    @BeforeEach
    void setUp() {
        share = new PublishedShare<>(key -> ITEM);
        contents.put("diamond", 90L);
    }

    @Test
    void of_showsNothingMoreOnceWhatItShowedWasTaken() {
        assertEquals(Map.of("diamond", 10L), share.of(contents, DISK, TENTH));
        takeByTheNetwork("diamond", 10L);
        assertTrue(share.of(contents, DISK, TENTH).isEmpty());
        assertEquals(80L, contents.get("diamond"));
    }

    @Test
    void of_showsWhatIsLeftOfAPartTaken() {
        share.of(contents, DISK, TENTH);
        takeByTheNetwork("diamond", 4L);
        assertEquals(Map.of("diamond", 6L), share.of(contents, DISK, TENTH));
    }

    @Test
    void of_choosesAgainWhenTheSliderMoves() {
        share.of(contents, DISK, TENTH);
        takeByTheNetwork("diamond", 10L);
        assertEquals(Map.of("diamond", 20L), share.of(contents, DISK, 2 * TENTH));
    }

    @Test
    void added_fillsTheRoomLeftWithWhatTheOwnerPutIn() {
        share.of(contents, DISK, TENTH);
        takeByTheNetwork("diamond", 10L);
        putByTheOwner("dirt", 15L);
        assertEquals(Map.of("dirt", 10L), share.of(contents, DISK, TENTH));
    }

    @Test
    void added_ofAThingHeldShowsNoMoreThanWasPutIn() {
        share.of(contents, DISK, TENTH);
        takeByTheNetwork("diamond", 10L);
        putByTheOwner("diamond", 3L);
        assertEquals(Map.of("diamond", 3L), share.of(contents, DISK, TENTH));
    }

    @Test
    void of_neverShowsMoreThanTheDiskHolds() {
        share.of(contents, DISK, TENTH);
        contents.put("diamond", 5L);
        assertEquals(Map.of("diamond", 5L), share.of(contents, DISK, TENTH));
    }

    @Test
    void of_showsAllOfADiskSharedWhole() {
        assertEquals(Map.of("diamond", 90L), share.of(contents, DISK, 1_000));
        contents.put("dirt", 5L);
        assertEquals(95L, share.of(contents, DISK, 1_000).values().stream().mapToLong(Long::longValue).sum());
        assertFalse(share.partial());
    }

    @Test
    void restore_goesOnFromWhatWasSaved() {
        share.of(contents, DISK, TENTH);
        takeByTheNetwork("diamond", 7L);
        final PublishedShare<String> read = new PublishedShare<>(key -> ITEM);
        read.restore(share.permille(), share.counts());
        assertEquals(Map.of("diamond", 3L), read.of(contents, DISK, TENTH));
    }

    private void takeByTheNetwork(final String key, final long amount) {
        final long held = contents.get(key);
        contents.put(key, held - amount);
        share.taken(key, amount, held);
    }

    private void putByTheOwner(final String key, final long amount) {
        contents.merge(key, amount, Long::sum);
        share.added(contents, key, amount, DISK, TENTH);
    }
}
