/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IsmsKeptTabsTest {

    private static final int MOST = 480;

    @Test
    void write_bringsBackAShortQueryWholeAndUnsaved() {
        final IsmsKeptTabs.Tab tab = tab("", "QUERY items\nWHERE qty < 64;", true, "");
        assertEquals(List.of(tab), IsmsKeptTabs.read(IsmsKeptTabs.write(List.of(tab), MOST)));
    }

    @Test
    void write_namesTheFileOfAQuerySavedAndNotTouched() {
        final List<IsmsKeptTabs.Tab> back = IsmsKeptTabs.read(IsmsKeptTabs.write(
                List.of(tab("scripts/stock.iql", "QUERY items;", false, "")), MOST));
        assertEquals(List.of(tab("scripts/stock.iql", "", false, "")), back);
    }

    @Test
    void write_keepsTheFileOfAQueryEditedSinceItWasSaved() {
        final IsmsKeptTabs.Tab tab = tab("stock.iql", "QUERY items\nLIMIT 5;", true, "");
        assertEquals(List.of(tab), IsmsKeptTabs.read(IsmsKeptTabs.write(List.of(tab), MOST)));
    }

    @Test
    void write_namesTheRecoveryFileOfAQueryTooLongAndNeverCutsIt() {
        final String kept = IsmsKeptTabs.write(List.of(tab("", "X".repeat(2500), true, "isms_recovery_1.iql")), MOST);
        assertTrue(kept.length() <= MOST);
        assertFalse(kept.contains("XX"));
        assertEquals(List.of(tab("", "", true, "isms_recovery_1.iql")), IsmsKeptTabs.read(kept));
    }

    @Test
    void write_leavesRoomForTheTabsAfterALongOne() {
        final List<IsmsKeptTabs.Tab> tabs = List.of(tab("", "A".repeat(300), true, "isms_recovery_1.iql"),
                tab("", "B".repeat(300), true, "isms_recovery_2.iql"), tab("", "COUNT torch;", true, ""));
        final String kept = IsmsKeptTabs.write(tabs, MOST);
        assertTrue(kept.length() <= MOST);
        final List<IsmsKeptTabs.Tab> back = IsmsKeptTabs.read(kept);
        assertEquals(3, back.size());
        assertEquals("A".repeat(300), back.get(0).text());
        assertEquals("isms_recovery_2.iql", back.get(1).recovery());
        assertEquals("COUNT torch;", back.get(2).text());
    }

    @Test
    void write_leavesRoomForTheLongPathOfTheTabAfter() {
        final String path = "scripts/" + "d".repeat(100) + "/stock.iql";
        final String kept = IsmsKeptTabs.write(List.of(tab("", "A".repeat(400), true, "isms_recovery_1.iql"),
                tab(path, "B".repeat(400), true, "isms_recovery_2.iql")), MOST);
        assertTrue(kept.length() <= MOST);
        assertEquals(path, IsmsKeptTabs.read(kept).get(1).path());
    }

    /** A studio brought back on the panel has read none of its files when its desktop is left again. */
    @Test
    void write_stillNamesARecoveryFileNotReadBackYet() {
        final IsmsKeptTabs.Tab tab = tab("stock.iql", "", true, "isms_recovery_1.iql");
        assertEquals(List.of(tab), IsmsKeptTabs.read(IsmsKeptTabs.write(List.of(tab), MOST)));
    }

    @Test
    void tooLong_picksOnlyTheQueriesThatDoNotFit() {
        final List<IsmsKeptTabs.Tab> tabs = List.of(tab("", "COUNT torch;", true, ""),
                tab("", "X".repeat(2500), true, ""), tab("long.iql", "Y".repeat(2500), false, ""));
        assertEquals(List.of(1), IsmsKeptTabs.tooLong(tabs, MOST));
    }

    @Test
    void read_takesWhatAnOlderStudioKept() {
        assertEquals(List.of(tab("a.iql", "", false, ""), tab("", "COUNT\ntorch;", true, ""), tab("", "", false, "")),
                IsmsKeptTabs.read("file\ta.iql\nquery\tCOUNT\\ntorch;\nquery\t\n"));
    }

    private static IsmsKeptTabs.Tab tab(final String path, final String text, final boolean unsaved,
                                        final String recovery) {
        return new IsmsKeptTabs.Tab(path, text, unsaved, recovery);
    }
}
