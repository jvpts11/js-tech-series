/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import org.junit.jupiter.api.Test;

class ClusterSlotWordsTest {

    private static final int MODELS = 16;

    @Test
    void of_saysOnlineOfEveryNodeThatGivesCrafts() {
        for (int model = 0; model < MODELS; model++) {
            final int code = HbwInterfaceBlockEntity.SLOT_OK_BASE + model;
            assertEquals(ClusterManagerTexts.ONLINE, ClusterSlotWords.of(code), "of code " + code);
            assertTrue(ClusterSlotWords.countsForCrafts(code), "code " + code + " gives crafts");
        }
    }

    @Test
    void of_saysWhyOfEveryNodeThatGivesNone() {
        assertEquals(ClusterManagerTexts.SLOT_NO_NODE, ClusterSlotWords.of(HbwInterfaceBlockEntity.SLOT_NO_NODE));
        assertEquals(ClusterManagerTexts.NO_PHI_CARD, ClusterSlotWords.of(HbwInterfaceBlockEntity.SLOT_EMPTY));
        assertEquals(ClusterManagerTexts.RATING_LOW, ClusterSlotWords.of(HbwInterfaceBlockEntity.SLOT_UNDER_RATED));
        assertEquals(ClusterManagerTexts.BAY_OFF, ClusterSlotWords.of(HbwInterfaceBlockEntity.SLOT_OFFLINE));
        assertEquals(ClusterManagerTexts.IN_A_JOB, ClusterSlotWords.of(HbwInterfaceBlockEntity.SLOT_IN_JOB));
        for (int code = 0; code < HbwInterfaceBlockEntity.SLOT_OK_BASE; code++) {
            assertFalse(ClusterSlotWords.countsForCrafts(code), "code " + code + " gives none");
        }
        assertFalse(ClusterSlotWords.countsForCrafts(HbwInterfaceBlockEntity.SLOT_IN_JOB));
    }
}
