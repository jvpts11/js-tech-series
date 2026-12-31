/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetworkPulseTest {

    private NetworkPulse pulse;

    @BeforeEach
    void setUp() {
        pulse = new NetworkPulse();
    }

    @Test
    void sample_tellsWhatCrossedInItemsATick() {
        pulse.passed(NetworkPulse.Flow.ITEMS, 200);
        pulse.passed(NetworkPulse.Flow.ITEMS, 200);
        pulse.passed(NetworkPulse.Flow.FILES, 1);
        second(0, true, 10);
        second(20, true, 10);
        assertArrayEquals(new int[] {20, 0}, pulse.flow(NetworkPulse.Flow.ITEMS));
        assertArrayEquals(new int[] {1, 0}, pulse.flow(NetworkPulse.Flow.FILES), "a little is never told as nothing");
    }

    @Test
    void sample_averagesTheOrchestrationOverItsTicks() {
        for (int i = 0; i < NetworkPulse.EVERY; i++) {
            pulse.worked(i % 2);
        }
        second(0, true, 10);
        assertArrayEquals(new int[] {50}, pulse.orchestration());
    }

    @Test
    void sample_keepsTheLastHourOldestFirst() {
        for (int i = 0; i < NetworkPulse.SAMPLES + 3; i++) {
            pulse.sample(i * 20L, 0L, i, List.of());
        }
        final int[] watts = pulse.watts();
        assertEquals(NetworkPulse.SAMPLES, watts.length);
        assertEquals(3, watts[0]);
        assertEquals(NetworkPulse.SAMPLES + 2, watts[watts.length - 1]);
    }

    @Test
    void machine_isBusySinceItsProcessorFilledUntilItEases() {
        second(0, true, 50);
        second(20, true, 95);
        second(40, true, 99);
        assertEquals(20L, web().busySince());
        second(60, true, 40);
        assertEquals(NetworkPulse.Machine.NEVER, web().busySince());
    }

    @Test
    void machine_isDownSinceItWentAndNotBeforeItWasSeenUp() {
        second(0, false, 0);
        assertEquals(NetworkPulse.Machine.NEVER, web().downSince(), "nobody saw it go down");
        second(20, true, 5);
        second(40, false, 0);
        second(60, false, 0);
        assertEquals(1_040L, web().downSince());
        second(80, true, 5);
        assertEquals(NetworkPulse.Machine.NEVER, web().downSince());
    }

    @Test
    void machine_isForgottenOnceItLeavesTheNetwork() {
        second(0, true, 5);
        pulse.sample(20L, 0L, 0, List.of());
        assertTrue(pulse.machine("web").isEmpty());
    }

    @Test
    void through_countsForTheMachineItWentThrough() {
        pulse.through("web", 640);
        second(0, true, 5);
        assertEquals(32, web().trafficNow());
        second(20, true, 5);
        assertEquals(0, web().trafficNow());
    }

    @Test
    void into_isThePartOfTheTrafficThatWentIn() {
        pulse.through("web", 640);
        pulse.into("web", 200);
        second(0, true, 5);
        assertEquals(32, web().trafficNow());
        assertEquals(10, web().intoNow());
        second(20, true, 5);
        assertEquals(0, web().intoNow());
    }

    private void second(final long now, final boolean up, final int cpu) {
        pulse.sample(now, now + 1_000L, 0, List.of(new NetworkPulse.Reading("web", up, cpu, 30)));
    }

    private NetworkPulse.Machine web() {
        return pulse.machine("web").orElseThrow();
    }
}
