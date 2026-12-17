/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.framer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FramerProgramsTest {

    @Test
    void read_startsWithTheDefaultOnXp() {
        assertEquals(Map.of(FramerPrograms.DEFAULT, FramerPrograms.Version.FRAMES_XP),
                FramerPrograms.read(List.of()));
    }

    @Test
    void write_readsBackTheSamePrograms() {
        final Map<String, FramerPrograms.Version> programs = new LinkedHashMap<>(FramerPrograms.read(List.of()));
        programs.put("jsc:minesweeper", FramerPrograms.Version.FRAMES_95);
        assertEquals(programs, FramerPrograms.read(FramerPrograms.write(programs)));
    }

    @Test
    void versionOf_fallsBackToTheDefault() {
        final Map<String, FramerPrograms.Version> programs = new LinkedHashMap<>();
        programs.put(FramerPrograms.DEFAULT, FramerPrograms.Version.FRAMES_7);
        programs.put("jsc:paint", FramerPrograms.Version.FRAMES_95);
        assertEquals(FramerPrograms.Version.FRAMES_95, FramerPrograms.versionOf(programs, "jsc:paint"));
        assertEquals(FramerPrograms.Version.FRAMES_7, FramerPrograms.versionOf(programs, "jsc:solitaire"));
    }

    @Test
    void next_turnsThroughEveryVersion() {
        FramerPrograms.Version version = FramerPrograms.Version.FRAMES_95;
        for (int i = 0; i < FramerPrograms.Version.values().length; i++) {
            version = version.next();
        }
        assertEquals(FramerPrograms.Version.FRAMES_95, version);
    }

    @Test
    void read_leavesOutAVersionItDoesNotKnow() {
        assertEquals(1, FramerPrograms.read(List.of("jsc:paint\u001Fframes_3000")).size());
    }
}
