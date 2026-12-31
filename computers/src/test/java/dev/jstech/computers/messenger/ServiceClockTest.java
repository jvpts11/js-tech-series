/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServiceClockTest {

    private ServiceClock clock;

    @BeforeEach
    void start() {
        this.clock = new ServiceClock();
    }

    @Test
    void clockAt_staysWhatItWasWhenTheClockIsSet() {
        this.clock.note(1_000L, 7_000L);
        // Somebody set the clock to midnight before the next line was written.
        this.clock.note(1_200L, 18_000L);

        assertEquals(7_000L, this.clock.clockAt(1_000L, 5_000L, 30_000L));
        assertEquals(7_100L, this.clock.clockAt(1_100L, 5_000L, 30_000L));
        assertEquals(18_000L, this.clock.clockAt(1_200L, 5_000L, 30_000L));
    }

    @Test
    void clockAt_beforeAnythingWasNotedGoesByTheClockOfNow() {
        assertEquals(900L, this.clock.clockAt(400L, 500L, 1_000L));

        this.clock.note(1_000L, 7_000L);
        assertEquals(6_900L, this.clock.clockAt(900L, 5_000L, 30_000L), "and before the first note, by that one");
    }

    @Test
    void note_writesOnlyWhenTheTwoComeApart() {
        this.clock.note(1_000L, 7_000L);
        this.clock.note(1_500L, 7_500L);
        assertEquals(1, this.clock.noted().size());

        this.clock.note(2_000L, 20_000L);
        assertEquals(2, this.clock.noted().size());

        final ServiceClock again = new ServiceClock();
        this.clock.noted().forEach(again::restore);
        assertEquals(this.clock.noted(), again.noted());
        assertEquals(20_100L, again.clockAt(2_100L, 9_000L, 0L));
    }

    @Test
    void note_forgetsTheOldestChangesFirst() {
        for (int i = 0; i <= ServiceClock.MOST; i++) {
            this.clock.note(i * 10L, i * 1_000L);
        }

        assertEquals(ServiceClock.MOST, this.clock.noted().size());
        assertEquals(ServiceClock.MOST * 1_000L, this.clock.clockAt(ServiceClock.MOST * 10L, 0L, 0L));
    }
}
