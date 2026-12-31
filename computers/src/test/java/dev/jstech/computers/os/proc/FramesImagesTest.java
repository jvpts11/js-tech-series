/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FramesImagesTest {

    @Test
    void of_aSystemProgramRunsFromTheFileItsRealCounterpartHad() {
        assertEquals("taskmgr.exe", FramesImages.of("jsc:task_manager"));
        assertEquals("explorer.exe", FramesImages.of("jsc:files"));
    }

    @Test
    void of_anyOtherProgramRunsFromItsOwnName() {
        assertEquals("contraptionmanager.exe", FramesImages.of("jsc:contraption_manager"));
    }

    @Test
    void of_aPartOfAProgramRunsFromTheProgramsFile() {
        assertEquals("explorer.exe", FramesImages.of("jsc:files/properties"));
    }

    @Test
    void of_whatIsAFileAlreadyStaysAsItIs() {
        assertEquals("svchost.exe", FramesImages.of("svchost.exe"));
        assertEquals("C:\\scripts\\watch.sg", FramesImages.of("C:\\scripts\\watch.sg"));
    }
}
