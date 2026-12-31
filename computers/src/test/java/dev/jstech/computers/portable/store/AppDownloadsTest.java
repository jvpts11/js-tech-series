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

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AppDownloadsTest {

    private AppDownloads downloads;

    @BeforeEach
    void setUp() {
        downloads = new AppDownloads();
    }

    @Test
    void bring_partOfAnApp_keepsWhatHasCome() {
        downloads.ask("wallet", 100);

        assertEquals(List.of(), downloads.bring(40));

        final AppDownloads.Coming coming = downloads.find("wallet");
        assertNotNull(coming);
        assertEquals(0.4F, coming.share(), 0.001F);
    }

    @Test
    void bring_moreThanTheFirstNeeds_goesOnWithTheNext() {
        downloads.ask("small", 6);
        downloads.ask("wallet", 100);

        assertEquals(List.of("small"), downloads.bring(56));
        assertEquals(new AppDownloads.Coming("wallet", 100, 50), downloads.find("wallet"));
        assertEquals(List.of("wallet"), downloads.bring(50));
        assertTrue(downloads.isEmpty());
    }

    @Test
    void ask_forAnAppAlreadyComing_changesNothing() {
        assertTrue(downloads.ask("wallet", 100));
        downloads.bring(30);

        assertFalse(downloads.ask("wallet", 100));
        assertEquals(1, downloads.all().size());
        assertEquals(30, downloads.all().getFirst().got());
    }

    @Test
    void ask_forTooMany_isRefused() {
        for (int n = 0; n < AppDownloads.MOST; n++) {
            assertTrue(downloads.ask("app" + n, 10));
        }

        assertFalse(downloads.ask("one more", 10));
    }

    @Test
    void cancel_givesUpOnlyThatApp() {
        downloads.ask("wallet", 100);
        downloads.ask("weather", 100);

        assertTrue(downloads.cancel("wallet"));
        assertFalse(downloads.cancel("wallet"));
        assertEquals("weather", downloads.all().getFirst().id());
    }

    @Test
    void coming_readBackWithMoreThanItsSize_isHeldToIt() {
        final AppDownloads.Coming coming = new AppDownloads.Coming("wallet", 0, 50);

        assertEquals(1, coming.kilobytes());
        assertEquals(1, coming.got());
    }
}
