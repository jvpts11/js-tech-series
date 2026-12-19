/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * An AutodeckCAD drawing as its {@code .adk} file holds it: a few lines of plain text a player can read, its name, the
 * layer worked on, how its view was left, the blocks it uses, and then each row of blocks along x at a height and a
 * depth, as runs: {@code 0*9} is nine of the first block, {@code -*2} two empty cells. A wall of a hundred stone
 * bricks is a few characters, so a large drawing fits in a computer's file.
 *
 * <pre>
 * AutodeckCAD drawing 1
 * name Gatehouse
 * layer 4 1 0
 * view 4.500,3.000,3.500,35.00,30.00,21.000,50.0;4,1,0,-2147483648,2147483647
 * block minecraft:stone_bricks
 * row 0 0 0 0*9
 * </pre>
 */
public final class AdkFile {

    /** The extension of a drawing's file. */
    public static final String EXTENSION = "adk";
    /** The first line of every drawing's file. */
    public static final String HEADER = "AutodeckCAD drawing 1";
    /* A run of empty cells in a row. */
    private static final String GAP = "-";

    private AdkFile() {
    }

    /** The text of {@code drawing}'s file. */
    public static String write(final AdkDrawing drawing) {
        final StringBuilder out = new StringBuilder(HEADER).append('\n');
        out.append("name ").append(drawing.name()).append('\n');
        out.append("layer ").append(drawing.layer()).append(' ').append(drawing.hideAbove() ? 1 : 0).append(' ')
                .append(drawing.ghostBelow() ? 1 : 0).append('\n');
        if (!drawing.view().isEmpty()) {
            out.append("view ").append(drawing.view()).append('\n');
        }
        for (final String block : drawing.blocks()) {
            out.append("block ").append(block).append('\n');
        }
        // The rows, by height, then depth, each from its first block along x.
        final TreeMap<Integer, TreeMap<Integer, Integer>> rows = new TreeMap<>();
        for (final Map.Entry<Integer, Integer> cell : drawing.cells().entrySet()) {
            final int key = cell.getKey();
            final int row = (AdkDrawing.yOf(key) << 6) | AdkDrawing.zOf(key);
            rows.computeIfAbsent(row, r -> new TreeMap<>()).put(AdkDrawing.xOf(key), cell.getValue());
        }
        for (final Map.Entry<Integer, TreeMap<Integer, Integer>> row : rows.entrySet()) {
            final int y = row.getKey() >>> 6;
            final int z = row.getKey() & 0x3F;
            final TreeMap<Integer, Integer> along = row.getValue();
            final int first = along.firstKey();
            out.append("row ").append(y).append(' ').append(z).append(' ').append(first);
            int x = first;
            while (x <= along.lastKey()) {
                final Integer kind = along.get(x);
                int run = 1;
                while (x + run <= along.lastKey() && sameCell(along.get(x + run), kind)) {
                    run++;
                }
                out.append(' ').append(kind == null ? GAP : Integer.toString(kind)).append('*').append(run);
                x += run;
            }
            out.append('\n');
        }
        return out.toString();
    }

    /** The drawing a file's text holds; nothing when the text is not a drawing. */
    public static Optional<AdkDrawing> read(final String text) {
        final String[] lines = text.split("\\r?\\n");
        if (lines.length == 0 || !lines[0].trim().equals(HEADER)) {
            return Optional.empty();
        }
        final AdkDrawing drawing = new AdkDrawing("");
        final List<String> blocks = new ArrayList<>();
        final List<int[]> placed = new ArrayList<>();
        try {
            for (int i = 1; i < lines.length; i++) {
                final String line = lines[i].trim();
                if (line.isEmpty()) {
                    continue;
                }
                final int space = line.indexOf(' ');
                final String word = space < 0 ? line : line.substring(0, space);
                final String rest = space < 0 ? "" : line.substring(space + 1).trim();
                switch (word) {
                    case "name" -> drawing.rename(rest);
                    case "layer" -> {
                        final String[] parts = rest.split(" ");
                        drawing.layer(Integer.parseInt(parts[0]));
                        drawing.hideAbove(parts.length > 1 && "1".equals(parts[1]));
                        drawing.ghostBelow(parts.length > 2 && "1".equals(parts[2]));
                    }
                    case "view" -> drawing.view(rest);
                    case "block" -> {
                        if (rest.isEmpty() || blocks.size() >= AdkDrawing.MOST_KINDS) {
                            return Optional.empty();
                        }
                        blocks.add(rest);
                    }
                    case "row" -> {
                        if (!readRow(rest, blocks.size(), placed)) {
                            return Optional.empty();
                        }
                    }
                    default -> {
                        // A line of a later version this one does not know is passed over.
                    }
                }
            }
        } catch (final NumberFormatException | ArrayIndexOutOfBoundsException e) {
            return Optional.empty();
        }
        if (placed.size() > AdkDrawing.MOST_BLOCKS) {
            return Optional.empty();
        }
        drawing.begin();
        for (final int[] cell : placed) {
            drawing.put(cell[0], cell[1], cell[2], blocks.get(cell[3]));
        }
        drawing.end();
        // A drawing read from its file has nothing to undo.
        final AdkDrawing fresh = drawing.copy();
        return Optional.of(fresh);
    }

    /* One row's runs, into {@code placed} as x, y, z and kind; false when the row is not one. */
    private static boolean readRow(final String rest, final int kinds, final List<int[]> placed) {
        final String[] parts = rest.split(" ");
        if (parts.length < 4) {
            return false;
        }
        final int y = Integer.parseInt(parts[0]);
        final int z = Integer.parseInt(parts[1]);
        int x = Integer.parseInt(parts[2]);
        for (int i = 3; i < parts.length; i++) {
            final int star = parts[i].indexOf('*');
            if (star <= 0) {
                return false;
            }
            final String kind = parts[i].substring(0, star);
            final int run = Integer.parseInt(parts[i].substring(star + 1));
            if (run <= 0 || run > AdkDrawing.SIDE) {
                return false;
            }
            if (!GAP.equals(kind)) {
                final int index = Integer.parseInt(kind);
                if (index < 0 || index >= kinds) {
                    return false;
                }
                for (int step = 0; step < run; step++) {
                    if (!AdkDrawing.inside(x + step, y, z)) {
                        return false;
                    }
                    placed.add(new int[] {x + step, y, z, index});
                }
            }
            x += run;
        }
        return true;
    }

    private static boolean sameCell(final Integer a, final Integer b) {
        return a == null ? b == null : a.equals(b);
    }
}
