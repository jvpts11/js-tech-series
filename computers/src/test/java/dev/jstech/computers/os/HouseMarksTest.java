/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class HouseMarksTest {

    private static final Path ASSETS = Path.of("src", "main", "resources", "assets", "jsc");

    @Test
    void everyMark_hasItsFourPictures() {
        final List<String> missing = new ArrayList<>();
        for (final String mark : HouseMarks.all().values()) {
            for (final boolean dark : new boolean[] {false, true}) {
                for (final String path : List.of(HouseMarks.fullMark(mark, dark), HouseMarks.symbol(mark, dark))) {
                    if (!Files.isRegularFile(ASSETS.resolve(path))) {
                        missing.add(path);
                    }
                }
            }
        }
        assertTrue(missing.isEmpty(), "missing marks: " + missing);
    }

    @Test
    void everyMarkFile_belongsToAHouse() throws Exception {
        final Set<String> known = new HashSet<>(HouseMarks.all().values());
        final List<String> strays = new ArrayList<>();
        try (var files = Files.list(ASSETS.resolve(HouseMarks.FOLDER))) {
            files.map(file -> file.getFileName().toString())
                    .filter(name -> !known.contains(name.replaceFirst("_(mark|symbol)(_dark)?\\.png$", "")))
                    .forEach(strays::add);
        }
        assertTrue(strays.isEmpty(), "pictures of no house: " + strays);
    }

    @Test
    void of_findsAMakerAndASoftwareHouseByTheirNames() {
        assertEquals(Optional.of("sun"), HardwareMaker.SUN_MESOSYSTEMS.mark());
        assertEquals(Optional.of("closedai"), HouseMarks.of("ClosedAI"));
        assertEquals(Optional.empty(), HardwareMaker.INTEGRA.mark());
    }

    @Test
    void fullMark_andSymbol_nameTheirPicturesForEachSurface() {
        assertEquals("textures/gui/house/imb_mark.png", HouseMarks.fullMark("imb", false));
        assertEquals("textures/gui/house/imb_mark_dark.png", HouseMarks.fullMark("imb", true));
        assertEquals("textures/gui/house/imb_symbol_dark.png", HouseMarks.symbol("imb", true));
    }
}
