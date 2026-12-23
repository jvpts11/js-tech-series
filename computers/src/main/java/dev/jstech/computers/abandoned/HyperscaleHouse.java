/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.abandoned;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * The houses a Hyperscale Datacenter may belong to (computers/docs/design/survival.md): the campus is one house's,
 * chosen when it generates, its name across the front in letters of concrete on a band of its ground colour.
 *
 * <p>The letters are laid in blocks, five tall: a cell of the band is a letter's, the ground's, or none of the band's,
 * a shorter name taking a shorter band in the middle of the front.
 */
public enum HyperscaleHouse implements IStableName {

    DOODLE("doodle", "DOODLE", "white_concrete", "blue_concrete", HardwareEra.STANDARD),
    AMAZONE("amazone", "AMAZONE", "black_concrete", "orange_concrete", HardwareEra.STANDARD),
    MIDSOFT("midsoft", "MIDSOFT", "blue_concrete", "white_concrete", HardwareEra.STANDARD),
    METTA("metta", "METTA", "light_blue_concrete", "white_concrete", HardwareEra.STANDARD),
    CLOSEDAI("closedai", "CLOSEDAI", "black_concrete", "white_concrete", HardwareEra.EXA);

    private final String serializedName;
    private final String shown;
    private final String ground;
    private final String letters;
    private final Era from;

    /** How many blocks wide and tall the front's band is at its longest. */
    public static final int BAND_WIDTH = 35;
    public static final int BAND_HEIGHT = 6;
    /* A letter's rows, a one for each block of it: three wide, the M and the N wider to tell them apart. */
    private static final Map<Character, List<String>> FONT = Map.ofEntries(
            Map.entry('A', List.of("111", "101", "111", "101", "101")),
            Map.entry('C', List.of("111", "100", "100", "100", "111")),
            Map.entry('D', List.of("110", "101", "101", "101", "110")),
            Map.entry('E', List.of("111", "100", "110", "100", "111")),
            Map.entry('F', List.of("111", "100", "110", "100", "100")),
            Map.entry('I', List.of("111", "010", "010", "010", "111")),
            Map.entry('L', List.of("100", "100", "100", "100", "111")),
            Map.entry('M', List.of("10001", "11011", "10101", "10001", "10001")),
            Map.entry('N', List.of("1001", "1101", "1011", "1001", "1001")),
            Map.entry('O', List.of("111", "101", "101", "101", "111")),
            Map.entry('S', List.of("111", "100", "111", "001", "111")),
            Map.entry('T', List.of("111", "010", "010", "010", "010")),
            Map.entry('Z', List.of("111", "001", "010", "100", "111")));

    HyperscaleHouse(final String serializedName, final String shown, final String ground, final String letters,
                    final Era from) {
        this.serializedName = serializedName;
        this.shown = shown;
        this.ground = ground;
        this.letters = letters;
        this.from = from;
    }

    @Override
    public String serializedName() {
        return this.serializedName;
    }

    /** Its name, as its front and its lobby show it. */
    public String shown() {
        return this.shown;
    }

    /** The vanilla block of the band its name stands on. */
    public String ground() {
        return this.ground;
    }

    /** The vanilla block its letters are laid in. */
    public String letters() {
        return this.letters;
    }

    /** The houses a campus of {@code era} may belong to, in their order. */
    public static List<HyperscaleHouse> of(final Era era) {
        return Arrays.stream(values()).filter(house -> era.isAtLeast(house.from)).toList();
    }

    /**
     * What stands at the front's {@code column} and {@code row}, from the band's top left as one reads it: a letter's
     * block, the ground's, or no block of the band.
     */
    public Cell at(final int column, final int row) {
        final List<String> rows = rows();
        final int width = rows.getFirst().length() + 2;
        final int inBand = column - (BAND_WIDTH - width) / 2;
        if (inBand < 0 || inBand >= width || row < 0 || row >= BAND_HEIGHT) {
            return Cell.NONE;
        }
        final int letter = inBand - 1;
        return row < rows.size() && letter >= 0 && letter < width - 2 && rows.get(row).charAt(letter) == '1'
                ? Cell.LETTER : Cell.GROUND;
    }

    /* The whole name's rows, a blank column between two letters. */
    private List<String> rows() {
        final List<StringBuilder> rows = new ArrayList<>();
        for (final char letter : this.shown.toCharArray()) {
            final List<String> glyph = FONT.get(letter);
            for (int i = 0; i < glyph.size(); i++) {
                if (rows.size() <= i) {
                    rows.add(new StringBuilder());
                } else {
                    rows.get(i).append('0');
                }
                rows.get(i).append(glyph.get(i));
            }
        }
        return rows.stream().map(StringBuilder::toString).toList();
    }

    /** What a cell of the front is. */
    public enum Cell {
        /** No block of the band: the front's own wall is seen behind it. */
        NONE,
        GROUND,
        LETTER
    }
}
