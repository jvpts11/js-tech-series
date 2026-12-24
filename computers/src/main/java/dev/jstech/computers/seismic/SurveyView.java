/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A survey as the Seismic Viewer reads it from its computer's answer: its square, its depth, how far it is imaged, the
 * times of its recording and imaging, the ore kinds it found, their bodies and the ore blocks of the layers imaged.
 * Pure: the program and its tests read it alike.
 *
 * @param recordedAt   the day time it was recorded at, in ticks
 * @param imaged       how much of it is imaged, in thousandths
 * @param reached      the lowest layer imaged so far
 * @param station      where its station stands, when known: x, y, z
 * @param imagingSecs  how long the imaging has taken so far, or -1
 * @param leftSecs     about how long the imaging has left, or -1
 */
public record SurveyView(int id, String stationName, int x0, int z0, int side, int top, long recordedAt, int imaged,
                         int job, String machine, int nodes, int reached, Optional<int[]> station, int strikes,
                         long imagingSecs, long leftSecs, String file, long sizeMb, List<String> kinds,
                         List<Body> bodies, List<Cell> cells) {

    /** The bottom of the world, where every survey ends. */
    public static final int BOTTOM = OreCells.BOTTOM;
    private static final String CELL = "\\|";
    /* The kinds an ore block's one number has room for; this, the last of them, says the kind is in the next number. */
    private static final int KIND_FOLLOWS = 31;

    public SurveyView {
        Objects.requireNonNull(stationName, "stationName");
        Objects.requireNonNull(station, "station");
        kinds = List.copyOf(kinds);
        bodies = List.copyOf(bodies);
        cells = List.copyOf(cells);
    }

    /** The survey the rows and numbers of an answer describe, or empty for one that names none. */
    public static Optional<SurveyView> read(final List<String> rows, final List<Integer> numbers) {
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        final String[] h = rows.getFirst().split(CELL, -1);
        if (h.length < 20) {
            return Optional.empty();
        }
        final List<String> kinds = new ArrayList<>();
        final List<Body> bodies = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            final String[] r = rows.get(i).split(CELL, -1);
            if ("K".equals(r[0]) && r.length > 1) {
                kinds.add(r[1]);
            } else if ("B".equals(r[0]) && r.length > 10) {
                bodies.add(new Body(number(r[1]), number(r[2]), number(r[3]), number(r[4]), number(r[5]),
                        number(r[6]), number(r[7]), number(r[8]), number(r[9]), number(r[10])));
            }
        }
        final List<Cell> cells = new ArrayList<>(numbers.size());
        final int x0 = number(h[2]);
        final int z0 = number(h[3]);
        for (int i = 0; i < numbers.size(); i++) {
            final int packed = numbers.get(i);
            int kind = packed >>> 27;
            if (kind == KIND_FOLLOWS) {
                i++;
                if (i >= numbers.size()) {
                    // An answer cut short of the kind that follows: a block of no kind is none to show.
                    break;
                }
                kind = Math.max(0, numbers.get(i));
            }
            cells.add(new Cell(x0 + (packed & 0x1FF), (packed >>> 18 & 0x1FF) + BOTTOM, z0 + (packed >>> 9 & 0x1FF),
                    kind));
        }
        final Optional<int[]> station = h[12].isEmpty() ? Optional.empty()
                : Optional.of(new int[] {number(h[12]), number(h[13]), number(h[14])});
        return Optional.of(new SurveyView(number(h[0]), h[1], x0, z0, number(h[4]), number(h[5]), longNumber(h[6]),
                number(h[7]), number(h[8]), h[9], number(h[10]), number(h[11]), station, number(h[15]),
                longNumber(h[16]), longNumber(h[17]), h[18], longNumber(h[19]), kinds, bodies, cells));
    }

    /**
     * Adds an ore block of a survey to an answer's {@code numbers}, as {@link #read} reads it: one number, its place in
     * the square, its height and its kind, and its kind in a second for one of the many a modpack's ground holds past
     * what the first has room for.
     */
    public static void pack(final long cell, final List<Integer> numbers) {
        final int kind = OreCells.kind(cell);
        numbers.add(OreCells.dx(cell) | OreCells.dz(cell) << 9 | (OreCells.y(cell) - BOTTOM & 0x1FF) << 18
                | Math.min(kind, KIND_FOLLOWS) << 27);
        if (kind >= KIND_FOLLOWS) {
            numbers.add(kind);
        }
    }

    /** Whether the whole of it is imaged. */
    public boolean whole() {
        return imaged >= 1000;
    }

    /** How many layers it goes down through, from its top to the bottom of the world. */
    public int layers() {
        return Math.max(1, top - BOTTOM + 1);
    }

    /** The block id of ore kind {@code kind}, or "" for one it does not name. */
    public String kindId(final int kind) {
        return kind >= 0 && kind < kinds.size() ? kinds.get(kind) : "";
    }

    /** How many of its imaged ore blocks are of kind {@code kind}. */
    public int blocksOf(final int kind) {
        int count = 0;
        for (final Cell cell : cells) {
            count += cell.kind() == kind ? 1 : 0;
        }
        return count;
    }

    private static int number(final String word) {
        try {
            return Integer.parseInt(word.trim());
        } catch (final NumberFormatException e) {
            return 0;
        }
    }

    private static long longNumber(final String word) {
        try {
            return Long.parseLong(word.trim());
        } catch (final NumberFormatException e) {
            return 0L;
        }
    }

    /** An ore body: its kind, its centre, the heights it spans, its spans across, its blocks and how sure. */
    public record Body(int kind, int x, int y, int z, int lowY, int highY, int spanX, int spanZ, int blocks,
                       int sure) {
    }

    /** An ore block, where it is in the world, and its kind. */
    public record Cell(int x, int y, int z, int kind) {
    }
}
