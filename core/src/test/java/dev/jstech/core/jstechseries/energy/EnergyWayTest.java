/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.energy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.jstech.core.jstechseries.energy.EnergyWay.Role;
import org.junit.jupiter.api.Test;

final class EnergyWayTest {

    @Test
    void meeting_byItselfTheStandingOneGivesToTheCarriedOne() {
        assertEquals(Role.GIVES, EnergyWay.BY_ITSELF.meeting(false, EnergyWay.BY_ITSELF, true, false));
        assertEquals(Role.TAKES, EnergyWay.BY_ITSELF.meeting(true, EnergyWay.BY_ITSELF, false, true));
    }

    @Test
    void meeting_bothStandingTheFirstGives() {
        assertEquals(Role.GIVES, EnergyWay.BY_ITSELF.meeting(false, EnergyWay.BY_ITSELF, false, true));
        assertEquals(Role.TAKES, EnergyWay.BY_ITSELF.meeting(false, EnergyWay.BY_ITSELF, false, false));
    }

    @Test
    void meeting_aSettingIsAnsweredByTheOther() {
        assertEquals(Role.TAKES, EnergyWay.BY_ITSELF.meeting(false, EnergyWay.GIVES, true, true));
        assertEquals(Role.GIVES, EnergyWay.BY_ITSELF.meeting(true, EnergyWay.TAKES, false, false));
        assertEquals(Role.GIVES, EnergyWay.GIVES.meeting(true, EnergyWay.BY_ITSELF, false, false));
        assertEquals(Role.TAKES, EnergyWay.TAKES.meeting(false, EnergyWay.GIVES, true, true));
    }

    @Test
    void meeting_bothSetTheSameWayRest() {
        assertEquals(Role.RESTS, EnergyWay.GIVES.meeting(false, EnergyWay.GIVES, true, true));
        assertEquals(Role.RESTS, EnergyWay.TAKES.meeting(false, EnergyWay.TAKES, true, true));
    }

    @Test
    void meeting_theTwoAlwaysAgree() {
        for (final EnergyWay mine : EnergyWay.values()) {
            for (final EnergyWay theirs : EnergyWay.values()) {
                for (int aboard = 0; aboard < 4; aboard++) {
                    final boolean one = (aboard & 1) != 0;
                    final boolean two = (aboard & 2) != 0;
                    final Role here = mine.meeting(one, theirs, two, true);
                    final Role there = theirs.meeting(two, mine, one, false);
                    final Role answer = here == Role.GIVES ? Role.TAKES : here == Role.TAKES ? Role.GIVES : Role.RESTS;
                    assertEquals(answer, there, mine + " with " + theirs);
                }
            }
        }
    }

    @Test
    void next_comesRound() {
        assertEquals(EnergyWay.BY_ITSELF, EnergyWay.BY_ITSELF.next().next().next());
    }
}
