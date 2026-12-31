/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LargePreinstallerSceneTest {

    private static final float CLOSE = 1e-3F;

    @Test
    void at_bringsTheMachineOutBeforeItPlugsIn() {
        for (float a = 0; a <= 1; a += 0.005F) {
            final LargePreinstallerScene scene = LargePreinstallerScene.at(a, 0.3F, 0.5F);
            assertTrue(scene.out() <= CLOSE || scene.shutter() > 0.5F, "the shutter is up for the machine at " + a);
            assertTrue(!scene.docked() || scene.out() > 1 - CLOSE, "it is out while docked at " + a);
            assertTrue(!scene.docked() || scene.lowerHead() > 1 - CLOSE, "the head is down while docked at " + a);
        }
    }

    @Test
    void at_writesTheThreeOneAfterTheOther() {
        for (float a = 0; a <= 1; a += 0.005F) {
            final LargePreinstallerScene scene = LargePreinstallerScene.at(a, 0.3F, 0.5F);
            assertTrue(scene.system() <= CLOSE || scene.firmware() > 1 - CLOSE, "the firmware first, at " + a);
            assertTrue(scene.programs() <= CLOSE || scene.system() > 1 - CLOSE, "the system before them, at " + a);
            assertTrue(scene.system() <= CLOSE || scene.discIn() || a > 0.79F, "read off a disc that is in, at " + a);
        }
    }

    @Test
    void at_isDoneWithEveryBarFull() {
        final LargePreinstallerScene scene = LargePreinstallerScene.at(0.8F, 0.3F, 0.5F);
        assertTrue(scene.done());
        assertEquals(1, scene.firmware(), CLOSE);
        assertEquals(1, scene.system(), CLOSE);
        assertEquals(1, scene.programs(), CLOSE);
    }

    @Test
    void at_withFirmwareAloneLeavesTheDiscOnItsShelf() {
        for (float a = 0; a <= 1; a += 0.01F) {
            final LargePreinstallerScene scene = LargePreinstallerScene.at(a, 1, 0);
            assertFalse(scene.discOut(), "the disc stays at " + a);
            assertEquals(0, scene.system(), CLOSE);
            assertEquals(0, scene.programs(), CLOSE);
        }
        assertEquals(1, LargePreinstallerScene.at(0.8F, 1, 0).firmware(), CLOSE);
    }

    @Test
    void at_withNoFirmwareShowsNoneWritten() {
        final LargePreinstallerScene scene = LargePreinstallerScene.at(0.6F, 0, 1);
        assertEquals(0, scene.firmware(), CLOSE);
        assertEquals(0, scene.programs(), CLOSE);
        assertTrue(scene.system() > 0.4F && scene.system() < 0.7F, "half way through the system: " + scene.system());
    }

    @Test
    void at_endsWhereItBegan() {
        final LargePreinstallerScene start = LargePreinstallerScene.at(0, 0.3F, 0.5F);
        final LargePreinstallerScene end = LargePreinstallerScene.at(1, 0.3F, 0.5F);
        assertEquals(start.shutter(), end.shutter(), CLOSE);
        assertEquals(start.out(), end.out(), CLOSE);
        assertEquals(start.lowerHead(), end.lowerHead(), CLOSE);
        assertEquals(start.fetched(), end.fetched(), CLOSE);
        assertEquals(start.lowered(), end.lowered(), CLOSE);
    }
}
