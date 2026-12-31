/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PackageNamesTest {

    private static final List<PackageNames.Known> MIRROR = List.of(
            new PackageNames.Known("studio", "Pattern Studio"),
            new PackageNames.Known("virtualstudio", "Virtual Studio"),
            new PackageNames.Known("code", "Virtual Studio Code"),
            new PackageNames.Known("iqlengine", "Midsoft IQL Server"),
            new PackageNames.Known("easy-disc", "Easy Disc Creator"));

    @Test
    void among_takesTheWordsOfOneNameTogether() {
        final PackageNames.Named named = PackageNames.among(List.of("virtual", "studio"), MIRROR);
        assertEquals(List.of("virtualstudio"), named.packages());
        assertTrue(named.unknown().isEmpty());
    }

    @Test
    void among_takesTheLongestNameThereIs() {
        assertEquals(List.of("code"), PackageNames.among(List.of("Virtual", "Studio", "Code"), MIRROR).packages());
    }

    @Test
    void among_takesSeveralPackagesInTheirOrderAndEachOnce() {
        final PackageNames.Named named = PackageNames.among(
                List.of("studio", "virtual", "studio", "iqlengine", "studio"), MIRROR);
        assertEquals(List.of("studio", "virtualstudio", "iqlengine"), named.packages());
    }

    @Test
    void among_saysTheWordsThatNameNothing() {
        final PackageNames.Named named = PackageNames.among(List.of("virtuel", "studio"), MIRROR);
        assertEquals(List.of("studio"), named.packages());
        assertEquals(List.of("virtuel"), named.unknown());
    }

    @Test
    void among_doesNotMindCapitalsAndDashes() {
        assertEquals(List.of("easy-disc"), PackageNames.among(List.of("EasyDisc"), MIRROR).packages());
        assertEquals(List.of("virtualstudio"), PackageNames.among(List.of("virtual-studio"), MIRROR).packages());
    }

    @Test
    void among_ofNoWordsIsNoPackage() {
        assertTrue(PackageNames.among(List.of(), MIRROR).packages().isEmpty());
    }

    @Test
    void like_guessesFromAPartOfAName() {
        assertEquals(List.of("code", "virtualstudio"), PackageNames.like("virtual", MIRROR, 3));
        assertTrue(PackageNames.like("vi", MIRROR, 3).isEmpty());
        assertTrue(PackageNames.like("nothing", MIRROR, 3).isEmpty());
    }
}
