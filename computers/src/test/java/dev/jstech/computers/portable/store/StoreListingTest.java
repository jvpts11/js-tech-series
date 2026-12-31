/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.portable.MobileApp;
import org.junit.jupiter.api.Test;

class StoreListingTest {

    @Test
    void of_everyAppInAStore_isListed() {
        for (final MobileApp app : MobileApp.values()) {
            if (app.inStore() && app != MobileApp.PLAYER) {
                assertNotNull(StoreListing.of(app), app + " is in the stores, which know nothing of it");
            }
        }
    }

    @Test
    void newest_isTheLastOneOutByThatDay() {
        final StoreListing maps = maps();

        assertEquals("2.1", maps.newest(0L).version());
        assertEquals("2.1", maps.newest(19L).version());
        assertEquals("2.2", maps.newest(20L).version());
    }

    @Test
    void outdated_onlyOnceANewerOneIsOut() {
        final StoreListing maps = maps();

        assertFalse(maps.outdated("2.1", 19L));
        assertTrue(maps.outdated("2.1", 20L));
        assertFalse(maps.outdated("2.2", 20L));
    }

    @Test
    void installed_ofADeviceThatNeverSaidWhich_isTheFirst() {
        final StoreListing maps = maps();

        assertEquals("2.1", maps.installed("").version());
        assertTrue(maps.outdated("", 20L), "it is offered the newer one, as any other device");
    }

    private static StoreListing maps() {
        final StoreListing maps = StoreListing.of(MobileApp.MAPS);
        assertNotNull(maps);
        return maps;
    }
}
