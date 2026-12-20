/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * What a Seismic Map carries (computers/docs/design/servers-and-racks.md): its title, the square it shows (its
 * north-west corner and its side), the band of heights it was cut through, the kinds of ore on it and, cell by cell
 * across the square, the ore each shows, a letter for a kind and a dot for none, the deepest in the band showing.
 *
 * <p>Pure: no part of the game. It travels through a printer's queue as {@link #encode()} writes it.
 */
public record SeismicMapData(String title, int x0, int z0, int side, int yLow, int yHigh, List<String> kinds,
                             String cells) {

    /** A cell no ore shows in. */
    public static final char NONE = '.';
    /** The most kinds a map tells apart, a letter each. */
    public static final int MOST_KINDS = 26;
    private static final String LINE = "\n";

    public SeismicMapData {
        kinds = List.copyOf(kinds.size() > MOST_KINDS ? kinds.subList(0, MOST_KINDS) : kinds);
        final int area = Math.max(0, side) * Math.max(0, side);
        if (cells.length() != area) {
            final StringBuilder fixed = new StringBuilder(cells.length() > area ? cells.substring(0, area) : cells);
            while (fixed.length() < area) {
                fixed.append(NONE);
            }
            cells = fixed.toString();
        }
    }

    /** The map of {@code survey}'s ores between {@code low} and {@code high}, the deepest of each column showing. */
    public static SeismicMapData of(final SeismicSurvey survey, final int low, final int high) {
        final int side = survey.side();
        final char[] cells = new char[side * side];
        Arrays.fill(cells, NONE);
        final int[] deepest = new int[side * side];
        Arrays.fill(deepest, Integer.MAX_VALUE);
        final List<String> kinds = survey.kinds().size() > MOST_KINDS ? survey.kinds().subList(0, MOST_KINDS)
                : survey.kinds();
        for (final long cell : survey.cells()) {
            final int y = OreCells.y(cell);
            final int kind = OreCells.kind(cell);
            final int dx = OreCells.dx(cell);
            final int dz = OreCells.dz(cell);
            if (y < low || y > high || kind >= kinds.size() || dx >= side || dz >= side || y < survey.reached()) {
                continue;
            }
            final int at = dz * side + dx;
            if (y < deepest[at]) {
                deepest[at] = y;
                cells[at] = (char) ('a' + kind);
            }
        }
        return new SeismicMapData(survey.station() + ", y " + low + " to " + high, survey.x0(), survey.z0(), side,
                low, high, kinds, new String(cells));
    }

    /** The kind shown at {@code dx}, {@code dz} into the square, or -1 for none. */
    public int kindAt(final int dx, final int dz) {
        if (dx < 0 || dz < 0 || dx >= side || dz >= side) {
            return -1;
        }
        final char c = cells.charAt(dz * side + dx);
        return c == NONE ? -1 : c - 'a';
    }

    /** It written as one text, its parts a line each, for a printer's queue. */
    public String encode() {
        return String.join(LINE, title.replace(LINE, " "), Integer.toString(x0), Integer.toString(z0),
                Integer.toString(side), Integer.toString(yLow), Integer.toString(yHigh), String.join(",", kinds),
                cells);
    }

    /** The map {@code text} holds, as {@link #encode()} wrote it; nothing when it is not one. */
    public static Optional<SeismicMapData> decode(final String text) {
        final String[] parts = text.split(LINE, -1);
        if (parts.length != 8) {
            return Optional.empty();
        }
        try {
            final List<String> kinds = parts[6].isEmpty() ? List.of() : new ArrayList<>(List.of(parts[6].split(",")));
            return Optional.of(new SeismicMapData(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3]), Integer.parseInt(parts[4]), Integer.parseInt(parts[5]), kinds,
                    parts[7]));
        } catch (final NumberFormatException e) {
            return Optional.empty();
        }
    }
}
