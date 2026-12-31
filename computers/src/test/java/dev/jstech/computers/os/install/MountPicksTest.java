/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.install;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import dev.jstech.computers.os.install.MountPicks.Offer;
import dev.jstech.computers.os.install.MountPicks.Place;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

final class MountPicksTest {

    private static final Place FIRST = new Place(0, 512L);
    private static final Place SECOND = new Place(0, 90_000L);
    private static final Place FAR = new Place(1, 0L);

    private MountPicks picks;

    @BeforeEach
    void laidOut() {
        this.picks = new MountPicks();
        this.picks.put(MountPicks.ROOT, FIRST);
        this.picks.put("home", SECOND);
    }

    @Test
    void folders_leavesTheSystemItselfOut() {
        assertEquals(Map.of("home", 90_000L), this.picks.folders());
        assertEquals("home", this.picks.on(SECOND));
        assertEquals(FIRST, this.picks.of(MountPicks.ROOT));
        assertEquals("/", MountPicks.shown(MountPicks.ROOT));
        assertEquals("/home", MountPicks.shown("home"));
    }

    @Test
    void put_takesWhatWasOnThePartitionOff() {
        this.picks.put("var", SECOND);
        assertNull(this.picks.of("home"));
        assertEquals("var", this.picks.on(SECOND));
        this.picks.put("var", new Place(0, 200_000L));
        assertNull(this.picks.on(SECOND));
    }

    @Test
    void offer_tellsWhatIsTakenAndWhatIsOnAnotherDisk() {
        assertEquals(Offer.TAKEN, this.picks.offer("home", new Place(0, 200_000L)));
        assertEquals(Offer.OPEN, this.picks.offer("home", SECOND));
        assertEquals(Offer.OPEN, this.picks.offer("srv", new Place(0, 200_000L)));
        assertEquals(Offer.ELSEWHERE, this.picks.offer("srv", FAR));
        assertEquals(Offer.OPEN, new MountPicks().offer("srv", FAR));
    }

    @Test
    void offer_letsTheOnlyOneThereIsMoveToAnotherDisk() {
        this.picks.leave(SECOND);
        assertEquals(Offer.TAKEN, this.picks.offer(MountPicks.ROOT, FAR));
        this.picks.leaveDisk(0);
        assertEquals(Offer.OPEN, this.picks.offer(MountPicks.ROOT, FAR));
        assertEquals(Map.of(), this.picks.folders());
    }
}
