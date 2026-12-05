/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.edit.project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** A Σ system's project file: what it says of the system, read back as written, and what it may not say. */
class OsProjectTest {

    @Test
    void read_givesBackWhatWriteWrote() {
        final OsProject project = new OsProject("BulkStoreOS", "2.1", "jvpts11", "Standard", "X86_64", 128,
                OsProject.OWN);
        assertEquals(project, OsProject.read(project.write()));
    }

    /** What the file leaves out is the default, and a comment, a section or a key it does not know is passed over. */
    @Test
    void read_takesTheDefaultsForWhatTheFileLeavesOut() {
        final OsProject project = OsProject.read("# my system\n[system]\nname = Lantern\ncolour=green\n");
        assertEquals(new OsProject("Lantern", "1.0", "", "Standard", "X86_64", 64, OsProject.FS_FAT), project);
        assertEquals(List.of(), project.problems());
    }

    @Test
    void problems_nameEveryValueTheFileMayNotGive() {
        final List<String> keys = OsProject.read("era=Bronze\nisa=Z80\nmemory=lots\nfs=ntfs\n").problems().stream()
                .map(OsProject.Problem::key).toList();
        assertEquals(List.of("name", "era", "isa", "memory", "fs"), keys);
    }

    @Test
    void problems_saysWhatAValueMayBe() {
        final OsProject.Problem fs = OsProject.read("name=a\nfs=ntfs\n").problems().getFirst();
        assertEquals("ntfs", fs.value());
        assertTrue(String.valueOf(fs.choices()).contains(OsProject.FS_FAT), String.valueOf(fs.choices()));
    }
}
