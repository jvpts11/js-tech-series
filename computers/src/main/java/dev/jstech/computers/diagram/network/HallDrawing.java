/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.network;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.hardware.ThermalModel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A drawing of a server room: its racks row by row, the ones that stand and the ones only drawn, the heat each makes
 * against what it takes away, and what is still to be made for it (computers/docs/design/programs.md). Pure.
 */
public final class HallDrawing {

    public static final String RACK = "rack";
    public static final String NOTE = "note";
    public static final String NAME = "name";
    /** The item it is. */
    public static final String ITEM = "item";
    /** Where it stands, packed; empty for one only drawn. */
    public static final String PLACE = "place";
    /** The heat its cabinet takes away with nothing that cools in it. */
    public static final String BASE = "base";
    /** How many minutes its UPS would keep it on. */
    public static final String UPS = "ups";
    public static final String ROWS = "rows";
    /** Whether nobody built it yet. */
    public static final String DRAWN = "drawn";

    /** How many rows a rack has. */
    public static final int CAPACITY = 8;
    /** How large a rack is drawn: its cabinet with its name over it. */
    public static final int WIDTH = 104;
    public static final int NAME_H = 12;
    public static final int HEIGHT = NAME_H + 126;
    /** What is under it: its heat, its rows and how it runs. */
    public static final int UNDER_H = 48;
    /** Between two of them. */
    public static final int APART = 26;
    /* A room as warm as a plains biome's, which is what the sums of a drawing go by. */
    private static final double ROOM = 20.0;
    private static final int LEFT = 12;
    private static final int TOP = 4;
    private static final int PARTS = 7;

    private HallDrawing() {
    }

    /**
     * What is in some rows of a rack.
     *
     * @param row    its first row, from 0 at the top
     * @param height how many it takes
     * @param watts  what it draws, which it all turns into heat
     * @param sheds  the heat it takes away, for what cools the rack
     * @param drawn  whether nobody mounted it yet
     * @param item   the item it is
     * @param name   what its network calls it, or empty
     */
    public record Row(int row, int height, int watts, int sheds, boolean drawn, String item, String name) {

        private String written() {
            return this.row + " " + this.height + " " + this.watts + " " + this.sheds + " " + (this.drawn ? 1 : 0) + " "
                    + this.item + " " + this.name;
        }

        /** The same drawing so many watts. */
        public Row drawing(final int now) {
            return new Row(this.row, this.height, Math.max(0, now), this.sheds, this.drawn, this.item, this.name);
        }
    }

    public static List<Row> rows(final Shape rack) {
        final List<Row> out = new ArrayList<>();
        for (final String line : rack.list(ROWS)) {
            final String[] parts = line.split(" ", PARTS);
            try {
                out.add(new Row(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3]), parts[4].equals("1"), parts[5], parts.length < PARTS ? ""
                        : parts[6]));
            } catch (final NumberFormatException | ArrayIndexOutOfBoundsException none) {
                // A line that says no row, of a file somebody wrote in, is left out.
            }
        }
        return out;
    }

    public static void rows(final Shape rack, final List<Row> rows) {
        rack.list(ROWS, rows.stream().sorted(Comparator.comparingInt(Row::row)).map(Row::written).toList());
    }

    /** Mounts something in the first rows of a rack it fits; whether there was room. */
    public static boolean mount(final Shape rack, final Row what) {
        final List<Row> all = new ArrayList<>(rows(rack));
        for (int at = 0; at + what.height() <= CAPACITY; at++) {
            final int top = at;
            if (all.stream().noneMatch(one -> one.row() < top + what.height() && top < one.row() + one.height())) {
                all.add(new Row(at, what.height(), what.watts(), what.sheds(), what.drawn(), what.item(),
                        what.name()));
                rows(rack, all);
                return true;
            }
        }
        return false;
    }

    /** What is in that row, or null. */
    public static Row at(final Shape rack, final int row) {
        return rows(rack).stream().filter(one -> row >= one.row() && row < one.row() + one.height()).findFirst()
                .orElse(null);
    }

    public static void unmount(final Shape rack, final Row what) {
        rows(rack, rows(rack).stream().filter(one -> one.row() != what.row()).toList());
    }

    public static boolean drawn(final Shape rack) {
        return rack.says(DRAWN).equals("1");
    }

    /** The heat it makes, in watts. */
    public static int heat(final Shape rack) {
        return rows(rack).stream().mapToInt(Row::watts).sum();
    }

    /** The heat it takes away. */
    public static int sheds(final Shape rack) {
        return (int) rack.number(BASE, 0) + rows(rack).stream().mapToInt(Row::sheds).sum();
    }

    public static int taken(final Shape rack) {
        return rows(rack).stream().mapToInt(Row::height).sum();
    }

    /** The share of their speed the machines of a rack keep once it is warm, in percent. */
    public static int runsAt(final Shape rack) {
        return runsAt(heat(rack), sheds(rack));
    }

    /** The same, of so many watts made and so many taken away. */
    public static int runsAt(final int heat, final int sheds) {
        return ThermalModel.read(ROOM, ThermalModel.raw(ROOM, heat, sheds)).clockPercent();
    }

    /** Whether it gets too hot to run at full. */
    public static boolean tooHot(final Shape rack) {
        return heat(rack) > sheds(rack);
    }

    /** How many units that take away {@code each} watts and draw {@code own} would have it run at full. */
    public static int cooling(final Shape rack, final int each, final int own) {
        final int over = heat(rack) - sheds(rack);
        return over <= 0 || each <= own ? 0 : (over + each - own - 1) / (each - own);
    }

    /** What is drawn and not there: each item and how many of it, the racks first. */
    public static Map<String, Integer> toMake(final Drawing drawing) {
        final Map<String, Integer> out = new LinkedHashMap<>();
        final List<Shape> racks = drawing.of(RACK);
        racks.stream().filter(HallDrawing::drawn).forEach(one -> out.merge(one.says(ITEM), 1, Integer::sum));
        for (final Shape rack : racks) {
            rows(rack).stream().filter(one -> one.drawn() || drawn(rack))
                    .forEach(one -> out.merge(one.item(), 1, Integer::sum));
        }
        out.remove("");
        return out;
    }

    /** What the whole room draws, in watts. */
    public static int watts(final Drawing drawing) {
        return drawing.of(RACK).stream().mapToInt(HallDrawing::heat).sum();
    }

    /** The minutes the first UPS to run out would last; 0 in a room with none. */
    public static int minutes(final Drawing drawing) {
        return (int) drawing.of(RACK).stream().mapToDouble(one -> one.number(UPS, 0)).filter(one -> one > 0).min()
                .orElse(0);
    }

    /** Puts the racks side by side, in as many lines as {@code across} asks for. */
    public static void arrange(final Drawing drawing, final int across) {
        int x = LEFT;
        int y = TOP;
        for (final Shape rack : drawing.of(RACK)) {
            if (x > LEFT && x + WIDTH > across) {
                x = LEFT;
                y += HEIGHT + UNDER_H + LEFT;
            }
            rack.size(WIDTH, HEIGHT);
            rack.move(x, y);
            x += WIDTH + APART;
        }
    }
}
