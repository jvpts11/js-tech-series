/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.Map;
import java.util.Optional;

/**
 * The marks of the houses, hardware and software alike, by the name each prints. A mark comes in four pictures under
 * {@code assets/jsc/textures/gui/house/}: the full mark (its symbol beside its name) and the 16 x 16 symbol that
 * hardware and boot screens wear, each for a light surface and for a dark one, whose ink that would vanish on it is
 * turned light. A house that makes both hardware and software, as Doodle does, has one mark for both.
 *
 * <p>Pure text, no rendering: a screen turns a path into the texture it draws.
 */
public final class HouseMarks {

    /** The folder of the marks, under the mod's assets. */
    public static final String FOLDER = "textures/gui/house/";

    /*
     * Each house with a mark, by the name it prints, to the name of its mark's files. The houses that make only
     * software are named as their SoftwareHouse prints them, whose codec this pure table keeps out of reach.
     */
    private static final Map<String, String> BY_NAME = Map.ofEntries(
            Map.entry(HardwareMaker.IMB.name(), "imb"),
            Map.entry(HardwareMaker.SUN_MESOSYSTEMS.name(), "sun"),
            Map.entry(HardwareMaker.KOMPAKT.name(), "kompakt"),
            Map.entry(HardwareMaker.TOKIBA.name(), "tokiba"),
            Map.entry(HardwareMaker.LEGENDO.name(), "legendo"),
            Map.entry(HardwareMaker.DWELL.name(), "dwell"),
            Map.entry(HardwareMaker.PAKARD.name(), "pakard"),
            Map.entry(HardwareMaker.FORMWORK.name(), "formwork"),
            Map.entry(HardwareMaker.QUADCOMM.name(), "quadcomm"),
            Map.entry(HardwareMaker.METTA.name(), "metta"),
            Map.entry(HardwareMaker.DOODLE.name(), "doodle"),
            Map.entry(HardwareMaker.AMAZONE.name(), "amazone"),
            Map.entry("Stuttgard Lab", "stuttgard"),
            Map.entry("Chronos Group", "chronos"),
            Map.entry("Flagstaff Foundation", "flagstaff"),
            Map.entry("Neurotic", "neurotic"),
            Map.entry("ClosedAI", "closedai"));

    private HouseMarks() {
    }

    /** The name of the mark files of the house that prints {@code houseName}, when it has a mark. */
    public static Optional<String> of(final String houseName) {
        return Optional.ofNullable(BY_NAME.get(houseName));
    }

    /** Every mark, by the name of its house. */
    public static Map<String, String> all() {
        return BY_NAME;
    }

    /** The full mark of {@code mark}, its symbol beside its name, for a light surface or a dark one. */
    public static String fullMark(final String mark, final boolean dark) {
        return FOLDER + mark + (dark ? "_mark_dark.png" : "_mark.png");
    }

    /** The 16 x 16 symbol of {@code mark}, for a light surface or a dark one. */
    public static String symbol(final String mark, final boolean dark) {
        return FOLDER + mark + (dark ? "_symbol_dark.png" : "_symbol.png");
    }
}
