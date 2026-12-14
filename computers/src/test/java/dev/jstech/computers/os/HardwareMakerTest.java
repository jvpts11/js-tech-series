/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class HardwareMakerTest {

    @Test
    void all_namesEveryMakerOnce() {
        final Set<String> names = HardwareMaker.ALL.stream().map(HardwareMaker::name).collect(Collectors.toSet());
        assertEquals(HardwareMaker.ALL.size(), names.size());
    }

    @Test
    void all_holdsTheMakersNewWithTheExa() {
        final List<String> names = HardwareMaker.ALL.stream().map(HardwareMaker::name).toList();
        assertTrue(names.containsAll(List.of("Sun Mesosystems", "Prophet", "Pakard", "IMB", "Kompakt", "Tokiba",
                "Legendo", "Dwell", "Formwork", "Quadcomm", "Doodle", "Amazone", "Metta", "Hayzes", "Cerebrum Systems",
                "Tallas")), names.toString());
    }

    @Test
    void named_findsAMakerByTheNameItPrints() {
        assertEquals(Optional.of(HardwareMaker.TRIDEX), HardwareMaker.named("Tridex"));
        assertEquals(Optional.empty(), HardwareMaker.named("Nobody"));
    }

    @Test
    void new_withNoLegalName_printsItsName() {
        assertEquals("Pakard", HardwareMaker.PAKARD.legalName());
        assertEquals("Prophet Corporation", HardwareMaker.PROPHET.legalName());
    }

    @Test
    void new_withNoName_isRefused() {
        assertThrows(IllegalArgumentException.class, () -> new HardwareMaker(" ", ""));
    }
}
