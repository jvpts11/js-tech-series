/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class WaitCircleTest {

    private static final int THOUSANDS = 20_000;

    @Test
    void first_findsTwoThatHoldWhatTheOtherWaitsFor() {
        final List<String> circle = WaitCircle.first(waits("a", "gold", "b", "iron"), owners("iron", "a", "gold", "b"));

        assertEquals(Set.of("a", "b"), Set.copyOf(circle));
        assertEquals(2, circle.size());
    }

    @Test
    void first_namesTheMembersInTheOrderOneWaitsOnTheNext() {
        final List<String> circle = WaitCircle.first(waits("a", "gold", "b", "coal", "c", "iron"),
                owners("iron", "a", "gold", "b", "coal", "c"));

        assertEquals(List.of("a", "b", "c"), circle);
    }

    @Test
    void first_leavesOutWhoOnlyWaitsOnTheCircle() {
        final List<String> circle = WaitCircle.first(waits("late", "gold", "a", "gold", "b", "iron"),
                owners("iron", "a", "gold", "b"));

        assertEquals(Set.of("a", "b"), Set.copyOf(circle));
    }

    @Test
    void first_oneWaitingForMoreOfWhatItHoldsWaitsOnNobody() {
        assertTrue(WaitCircle.first(waits("a", "iron"), owners("iron", "a")).isEmpty());
    }

    @Test
    void first_twoHoldingAndWaitingForTheSameThingWaitOnEachOther() {
        final Map<String, Set<String>> owners = owners("iron", "a");
        owners.get("iron").add("b");

        assertEquals(Set.of("a", "b"), Set.copyOf(WaitCircle.first(waits("a", "iron", "b", "iron"), owners)));
    }

    @Test
    void first_aChainThatEndsHasNoCircle() {
        assertTrue(WaitCircle.first(waits("a", "gold", "b", "coal"), owners("gold", "b", "coal", "c")).isEmpty());
    }

    @Test
    void first_agreesWithTheSquareSearchOnAnyTangle() {
        for (int seed = 0; seed < 3000; seed++) {
            final Random random = new Random(seed);
            final Map<String, Set<String>> waits = new LinkedHashMap<>();
            final Map<String, Set<String>> owners = new LinkedHashMap<>();
            for (int i = 0; i < 2 + random.nextInt(9); i++) {
                waits.computeIfAbsent("w" + random.nextInt(6), any -> new LinkedHashSet<>())
                        .add("k" + random.nextInt(4));
                owners.computeIfAbsent("k" + random.nextInt(4), any -> new LinkedHashSet<>())
                        .add("w" + random.nextInt(6));
            }
            final List<String> circle = WaitCircle.first(waits, owners);
            final String tangle = "waits " + waits + ", owners " + owners + ", found " + circle;
            assertEquals(anyReachesItself(waits, owners), !circle.isEmpty(), tangle);
            for (int i = 0; i < circle.size(); i++) {
                final String next = circle.get((i + 1) % circle.size());
                assertTrue(circle.size() > 1 && waitsOn(circle.get(i), waits, owners).contains(next), tangle);
            }
        }
    }

    @Test
    void first_thousandsWaitingOnWhatThousandsHoldIsQuick() {
        final Map<Integer, Set<String>> waits = new LinkedHashMap<>();
        final Set<Integer> holders = new LinkedHashSet<>();
        for (int i = 0; i < THOUSANDS; i++) {
            waits.put(i, Set.of("iron"));
            holders.add(-1 - i);
        }

        assertTimeoutPreemptively(Duration.ofSeconds(2),
                () -> assertTrue(WaitCircle.first(waits, Map.of("iron", holders)).isEmpty()));
    }

    @Test
    void first_followsAChainAsLongAsThereAreWaiters() {
        final Map<Integer, Set<Integer>> waits = new LinkedHashMap<>();
        final Map<Integer, Set<Integer>> owners = new LinkedHashMap<>();
        for (int i = 0; i < THOUSANDS; i++) {
            waits.put(i, Set.of(i + 1));
            owners.put(i, Set.of(i));
        }
        assertTrue(WaitCircle.first(waits, owners).isEmpty());

        // The last waiting on what the first holds closes it.
        waits.put(THOUSANDS - 1, Set.of(0));
        assertEquals(THOUSANDS, WaitCircle.first(waits, owners).size());
    }

    /* Who each waits on, straight from what it means. */
    private static Set<String> waitsOn(final String who, final Map<String, Set<String>> waits,
                                       final Map<String, Set<String>> owners) {
        final Set<String> on = new HashSet<>();
        waits.getOrDefault(who, Set.of()).forEach(key -> on.addAll(owners.getOrDefault(key, Set.of())));
        on.remove(who);
        return on;
    }

    /* Whether any comes back to itself following who waits on whom, tried from each. */
    private static boolean anyReachesItself(final Map<String, Set<String>> waits,
                                            final Map<String, Set<String>> owners) {
        for (final String start : waits.keySet()) {
            final Set<String> reached = new HashSet<>();
            final List<String> open = new ArrayList<>(List.of(start));
            while (!open.isEmpty()) {
                for (final String next : waitsOn(open.removeLast(), waits, owners)) {
                    if (reached.add(next)) {
                        open.add(next);
                    }
                }
            }
            if (reached.contains(start)) {
                return true;
            }
        }
        return false;
    }

    /* Who waits for what, in pairs. */
    private static Map<String, Set<String>> waits(final String... pairs) {
        final Map<String, Set<String>> out = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            out.computeIfAbsent(pairs[i], any -> new LinkedHashSet<>()).add(pairs[i + 1]);
        }
        return out;
    }

    /* What is held by whom, in pairs. */
    private static Map<String, Set<String>> owners(final String... pairs) {
        return waits(pairs);
    }
}
