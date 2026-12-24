/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A file with nothing in it is a file, and one taken out of a repository is not. */
class KnotEmptyFilesTest {

    private static final String EMPTY = "farm/__init__.sgs";
    private static final String FARM = "farm/Farm.sgs";

    private KnotRepository repo;

    @BeforeEach
    void setUp() {
        this.repo = new KnotRepository("hub");
    }

    private static Map<String, String> files(final String path, final String text) {
        final Map<String, String> out = new LinkedHashMap<>();
        out.put(path, text);
        return out;
    }

    @Test
    void commitAll_keepsAFileWithNothingInIt() {
        assertEquals(1, this.repo.commitAll(files(EMPTY, ""), "ada", "start", 1L));
        assertEquals(List.of(EMPTY), this.repo.files());
        assertEquals("", this.repo.head(EMPTY));
        assertEquals(0, this.repo.commitAll(files(EMPTY, ""), "ada", "again", 2L), "it did not change");
    }

    @Test
    void commitAll_takesAFileOutAndKeepsItsHistory() {
        this.repo.commitAll(files(FARM, "class Farm { }"), "ada", "start", 1L);
        final int taken = this.repo.commitAll(files(FARM, null), "grace", "no farm", 2L);
        assertEquals(2, taken);
        assertEquals(List.of(), this.repo.files());
        assertEquals(List.of(FARM), this.repo.everFiles());
        assertNull(this.repo.head(FARM));
        assertNull(this.repo.at(FARM, taken));
        assertEquals("class Farm { }", this.repo.at(FARM, 1));
        assertEquals(KnotRepository.Changed.DELETED, this.repo.filesOf(taken).getFirst().kind());
        assertEquals(0, this.repo.commitAll(files(FARM, null), "grace", "again", 3L), "it was gone already");
    }

    @Test
    void commitAll_ofAFileNobodyHasSavesNothing() {
        assertEquals(0, this.repo.commitAll(files("farm/Nowhere.sgs", null), "ada", "nothing", 1L));
        assertEquals(List.of(), this.repo.everFiles());
    }

    @Test
    void commit_bringsBackAFileTakenOutEvenEmpty() {
        this.repo.commitAll(files(FARM, "class Farm { }"), "ada", "start", 1L);
        this.repo.commitAll(files(FARM, null), "ada", "no farm", 2L);
        assertNotNull(this.repo.commit(FARM, "ada", "back", "", 3L));
        assertEquals("", this.repo.head(FARM));
        assertEquals(KnotRepository.Changed.ADDED, this.repo.filesOf(3).getFirst().kind());
    }
}
