/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.bus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

class BusAbilitiesTest {

    @Test
    void of_givesEachEraItsSpeed() {
        assertEquals(1, BusAbilities.of(HardwareEra.VINTAGE).itemsPerTick());
        assertEquals(8, BusAbilities.of(HardwareEra.LEGACY).itemsPerTick());
        assertEquals(16, BusAbilities.of(HardwareEra.TRANSITION).itemsPerTick());
        assertEquals(32, BusAbilities.of(HardwareEra.STANDARD).itemsPerTick());
        assertEquals(64, BusAbilities.of(HardwareEra.ADVANCED).itemsPerTick());
        assertEquals(128, BusAbilities.of(HardwareEra.EXA).itemsPerTick());
        assertEquals(128, BusAbilities.of(HardwareEra.SINGULARITY).itemsPerTick());
    }

    @Test
    void of_givesTheVintageBusNoFilter() {
        assertTrue(BusAbilities.of(HardwareEra.VINTAGE).features().isEmpty());
    }

    @Test
    void of_givesEveryEraAfterTheVintageAFilter() {
        for (final Era era : HardwareEra.SERIES) {
            assertEquals(era != HardwareEra.VINTAGE, BusAbilities.of(era).can(BusFeature.FILTER), era.id());
        }
    }

    @Test
    void of_givesTheTransitionItsQuantitiesItemByItem() {
        final BusAbilities transition = BusAbilities.of(HardwareEra.TRANSITION);

        assertTrue(transition.can(BusFeature.ITEM_QUANTITIES));
        assertFalse(transition.can(BusFeature.QUANTITIES));
    }

    @Test
    void of_givesTheStandardAndTheAdvancedQuantitiesForTheWholeBus() {
        for (final Era era : new Era[] {HardwareEra.LEGACY, HardwareEra.STANDARD,
                HardwareEra.ADVANCED}) {
            assertTrue(BusAbilities.of(era).can(BusFeature.QUANTITIES), era.id());
            assertFalse(BusAbilities.of(era).can(BusFeature.ITEM_QUANTITIES), era.id());
        }
    }

    @Test
    void of_givesTheAdvancedAllTheStandardCould() {
        assertTrue(BusAbilities.of(HardwareEra.ADVANCED).features()
                .containsAll(BusAbilities.of(HardwareEra.STANDARD).features()));
    }

    @Test
    void of_givesTagsAndFuzzyOnlyToTheAdvancedBus() {
        assertTrue(BusAbilities.of(HardwareEra.ADVANCED).can(BusFeature.TAGS));
        assertTrue(BusAbilities.of(HardwareEra.ADVANCED).can(BusFeature.FUZZY));
        assertFalse(BusAbilities.of(HardwareEra.STANDARD).can(BusFeature.TAGS));
    }

    @Test
    void of_givesConditionsFromTheStandardBusOn() {
        assertFalse(BusAbilities.of(HardwareEra.TRANSITION).can(BusFeature.CONDITIONS));
        assertTrue(BusAbilities.of(HardwareEra.STANDARD).can(BusFeature.CONDITIONS));
        assertTrue(BusAbilities.of(HardwareEra.STANDARD).can(BusFeature.PRIORITY));
    }

    @Test
    void external_givesTheVintageNothingToSetAndTheLaterErasAccess() {
        assertTrue(BusAbilities.external(HardwareEra.VINTAGE).features().isEmpty());
        assertTrue(BusAbilities.external(HardwareEra.LEGACY).can(BusFeature.ACCESS));
        assertTrue(BusAbilities.external(HardwareEra.LEGACY).can(BusFeature.FILTER));
        assertFalse(BusAbilities.external(HardwareEra.TRANSITION).can(BusFeature.PRIORITY));
    }

    @Test
    void external_givesThePriorityFromTheStandardAndTagsOnTheAdvanced() {
        assertTrue(BusAbilities.external(HardwareEra.STANDARD).can(BusFeature.PRIORITY));
        assertFalse(BusAbilities.external(HardwareEra.STANDARD).can(BusFeature.TAGS));
        assertTrue(BusAbilities.external(HardwareEra.ADVANCED).can(BusFeature.TAGS));
        assertTrue(BusAbilities.external(HardwareEra.ADVANCED).can(BusFeature.FUZZY));
    }

    @Test
    void external_neverKeepsQuantitiesOrConditions() {
        for (final Era era : HardwareEra.SERIES) {
            assertFalse(BusAbilities.external(era).can(BusFeature.QUANTITIES), era.id());
            assertFalse(BusAbilities.external(era).can(BusFeature.CONDITIONS), era.id());
        }
    }

    @Test
    void speedOn_neverPassesTheCable() {
        final BusAbilities advanced = BusAbilities.of(HardwareEra.ADVANCED);

        assertEquals(16, advanced.speedOn(16));
        assertEquals(64, advanced.speedOn(512));
        assertEquals(0, advanced.speedOn(0));
    }
}
