/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StartUseTest {

    private static final UUID ONE = new UUID(0L, 1L);
    private static final UUID OTHER = new UUID(0L, 2L);

    @Test
    void started_countsEachPersonsOwn() {
        final StartUse use = new StartUse();
        use.started(ONE, "jsc:paint");
        use.started(ONE, "jsc:paint");
        use.started(OTHER, "jsc:editor");

        assertEquals(Map.of("jsc:paint", 2), use.startedBy(ONE));
        assertEquals(Map.of("jsc:editor", 1), use.startedBy(OTHER));
    }

    @Test
    void started_takesTheNewMarkOffForEverybody() {
        final StartUse use = new StartUse();
        use.installed("jsc:paint");
        use.installed("jsc:snake");
        use.started(OTHER, "jsc:paint");

        assertEquals(List.of("jsc:snake"), use.unopened());
    }

    @Test
    void opened_keepsTheLatestFirstAndEachOnce() {
        final StartUse use = new StartUse();
        use.opened(ONE, "a.txt");
        use.opened(ONE, "b.txt");
        use.opened(ONE, "a.txt");

        assertEquals(List.of("a.txt", "b.txt"), use.recentOf(ONE));
    }

    @Test
    void opened_goesBackAsFarAsTheMenuKeeps() {
        final StartUse use = new StartUse();
        for (int i = 0; i < StartUse.MOST_RECENT + 5; i++) {
            use.opened(ONE, i + ".txt");
        }

        assertEquals(StartUse.MOST_RECENT, use.recentOf(ONE).size());
        assertEquals(StartUse.MOST_RECENT + 4 + ".txt", use.recentOf(ONE).getFirst());
    }

    @Test
    void removed_isNoLongerNewAndKeepsHowOftenItWasStarted() {
        final StartUse use = new StartUse();
        use.installed("jsc:paint");
        use.started(ONE, "jsc:snake");
        use.removed("jsc:paint");
        use.removed("jsc:snake");

        assertTrue(use.unopened().isEmpty());
        assertEquals(Map.of("jsc:snake", 1), use.startedBy(ONE));
    }

    @Test
    void restore_bringsBackWhatWasSaved() {
        final StartUse use = new StartUse();
        use.restore(ONE, Map.of("jsc:paint", 3, "jsc:snake", 0), List.of("a.txt"));

        assertEquals(Map.of("jsc:paint", 3), use.startedBy(ONE));
        assertEquals(List.of("a.txt"), use.recentOf(ONE));
    }
}
