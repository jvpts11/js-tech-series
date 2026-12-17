/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.helm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class HelmPlanTest {

    private static final List<String> NODES = List.of("hm-1", "hm-2", "hm-3");
    private static final HelmPlan.Deployment SHOP = new HelmPlan.Deployment("shop", "webshop:2.1", 3, 0L);

    @Test
    void place_spreadsCopiesOverTheNodesInTurn() {
        final List<HelmPlan.Pod> pods = HelmPlan.place(List.of(SHOP), NODES, Set.copyOf(NODES));
        assertEquals(List.of("hm-1", "hm-2", "hm-3"), pods.stream().map(HelmPlan.Pod::node).toList());
        assertTrue(pods.stream().allMatch(HelmPlan.Pod::ready));
    }

    @Test
    void place_movesASilentNodesPodsToTheNextThatAnswers() {
        final List<HelmPlan.Pod> pods = HelmPlan.place(List.of(SHOP), NODES, Set.of("hm-1", "hm-2"));
        final HelmPlan.Pod moved = pods.get(2);
        assertEquals("hm-1", moved.node());
        assertEquals("hm-3", moved.movedFrom());
        assertTrue(moved.ready());
    }

    @Test
    void place_letsPodsWaitWithNoNodeAnswering() {
        final List<HelmPlan.Pod> pods = HelmPlan.place(List.of(SHOP), NODES, Set.of());
        assertTrue(pods.stream().noneMatch(HelmPlan.Pod::ready));
        assertTrue(pods.stream().allMatch(p -> p.node().isEmpty()));
    }

    @Test
    void place_givesTheSameNamesEveryTime() {
        assertEquals(HelmPlan.place(List.of(SHOP), NODES, Set.copyOf(NODES)),
                HelmPlan.place(List.of(SHOP), NODES, Set.copyOf(NODES)));
        assertFalse(HelmPlan.podName("shop", 0).equals(HelmPlan.podName("shop", 1)));
    }

    @Test
    void deployment_readsBackAndCapsItsCopies() {
        assertEquals(Optional.of(SHOP), HelmPlan.Deployment.parse(SHOP.serialised()));
        assertEquals(HelmPlan.MOST_REPLICAS, SHOP.scaled(500).replicas());
    }

    @Test
    void clock_writesAgesAndTimesOfDay() {
        assertEquals("41d", HelmClock.age(0L, 41L * 24_000L));
        assertEquals("5h", HelmClock.age(0L, 5_000L));
        assertEquals("30m", HelmClock.age(0L, 500L));
        assertEquals("06:00", HelmClock.clock(0L));
        assertEquals("18:30", HelmClock.clock(12_500L));
    }
}
