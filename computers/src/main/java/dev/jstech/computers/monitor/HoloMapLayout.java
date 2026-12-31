/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.monitor;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a Holographic Monitor stands a network's machines (computers/docs/design/peripherals.md): on three floors, what
 * leads out of the network over all, the Mainframe in the middle among what serves with it, and whoever uses it all
 * below. A floor with more machines than fit side by side goes on in more rows, in a ring round the middle, each row at
 * a height of its own so that none hides another and each has its name under it. The machines are as large as the room
 * lets them be, however far apart they stand in the world.
 */
public final class HoloMapLayout {

    /** The room a machine has across, in the volume's own units, in which a one block machine stands one tall. */
    public static final double SLOT = 1.9;
    /** How deep the volume is: the ring's nearest and farthest machines, and half a machine past each. */
    public static final double DEEP = 5.2;
    /* How tall a row of each floor is, the top floor first. */
    private static final double[] ROW_TALL = {1.15, 1.55, 1.1};
    private static final int MIDDLE = 1;
    /* How far before and behind the middle the rows of the ring stand, and how far their ends bend back to it. */
    private static final double RING = 1.7;
    private static final double BEND = 1.1;
    /* The largest a unit is drawn, in blocks: a network of two machines does not fill the room with them. */
    private static final double MOST_SCALE = 0.6;
    /* How much smaller than its size a large machine is drawn, so a rack does not make specks of the computers. */
    private static final double EVENING = 0.35;

    private HoloMapLayout() {
    }

    /** How large a machine {@code most} blocks at its largest is drawn, in units: larger, but by less than it is. */
    public static double size(final double most) {
        return Math.pow(Math.max(most, 0.1), EVENING);
    }

    /**
     * Stands {@code top}, {@code middle} and {@code foot} machines on the three floors in a room {@code wide},
     * {@code tall} and {@code deep} blocks, the names {@code name} blocks tall, as large as they can be.
     */
    public static Floors stand(final int top, final int middle, final int foot, final double wide, final double tall,
                               final double deep, final double name) {
        final int[] counts = {top, middle, foot};
        Rows best = null;
        double scale = 0.0;
        for (int across = 1; across <= Math.max(1, Math.max(top, Math.max(middle, foot)) + 1); across++) {
            final Rows rows = Rows.of(counts, across);
            final double fits = Math.min(Math.min(wide / (rows.widest() * SLOT), deep / DEEP),
                    Math.min(MOST_SCALE, (tall - rows.count() * name) / rows.tall()));
            if (best == null || fits > scale) {
                best = rows;
                scale = fits;
            }
        }
        return best.stood(Math.max(scale, 1.0E-3), name);
    }

    /**
     * Where the machines stand.
     *
     * @param scale  a unit in blocks
     * @param wide   how wide the volume is, in units
     * @param tall   how tall, in units
     * @param stands each machine's place, the top floor's first and each floor's as they were given
     */
    public record Floors(double scale, double wide, double tall, List<Stand> stands) {

        public Floors {
            stands = List.copyOf(stands);
        }
    }

    /**
     * A machine's place, in the volume's units, the middle of its foot: across, from the floor, and toward whoever
     * stands before the plinth.
     */
    public record Stand(double x, double y, double z) {
    }

    /* A floor's machines in rows: how many in each, the first the nearest to the middle's height. */
    private record Rows(List<List<Integer>> floors) {

        static Rows of(final int[] counts, final int across) {
            final List<List<Integer>> floors = new ArrayList<>();
            for (int floor = 0; floor < counts.length; floor++) {
                final List<Integer> rows = new ArrayList<>();
                int left = counts[floor];
                while (left > 0) {
                    // The Mainframe stands in the very middle of its row, as many places on one side as on the other.
                    final int room = floor == MIDDLE && rows.isEmpty() ? across - (across + 1) % 2 : across;
                    rows.add(Math.min(left, Math.max(1, room)));
                    left -= rows.getLast();
                }
                floors.add(rows);
            }
            return new Rows(floors);
        }

        int count() {
            return this.floors.stream().mapToInt(List::size).sum();
        }

        /* How many places wide the widest row is. */
        int widest() {
            int widest = 1;
            for (int floor = 0; floor < this.floors.size(); floor++) {
                for (int row = 0; row < this.floors.get(floor).size(); row++) {
                    widest = Math.max(widest, places(floor, row, this.floors.get(floor).get(row)));
                }
            }
            return widest;
        }

        double tall() {
            double tall = 0.0;
            for (int floor = 0; floor < this.floors.size(); floor++) {
                tall += this.floors.get(floor).size() * ROW_TALL[floor];
            }
            return Math.max(tall, ROW_TALL[MIDDLE]);
        }

        Floors stood(final double scale, final double name) {
            final double under = name / scale;
            final double all = this.tall() + this.count() * under;
            final List<Stand> stands = new ArrayList<>();
            double from = all;
            for (int floor = 0; floor < this.floors.size(); floor++) {
                final List<Integer> rows = this.floors.get(floor);
                for (int row = 0; row < rows.size(); row++) {
                    from -= ROW_TALL[floor];
                    this.row(stands, floor, row, from);
                    from -= under;
                }
            }
            return new Floors(scale, this.widest() * SLOT, all, stands);
        }

        private void row(final List<Stand> stands, final int floor, final int row, final double foot) {
            final int held = this.floors.get(floor).get(row);
            final double reach = Math.max(1.0, this.widest() / 2.0);
            for (int i = 0; i < held; i++) {
                final double place = floor == MIDDLE && row == 0 ? outward(i) : i - (held - 1) / 2.0;
                final double bent = place / reach;
                stands.add(new Stand(place * SLOT, foot, depth(floor, row) * (1.0 - bent * bent * BEND / RING)));
            }
        }

        private static int places(final int floor, final int row, final int held) {
            return floor == MIDDLE && row == 0 ? 2 * (held / 2) + 1 : held;
        }

        /* The first in the middle, the next to its right and its left in turn. */
        private static int outward(final int index) {
            return index % 2 == 1 ? (index + 1) / 2 : -index / 2;
        }

        /* The rows go round the middle: the first below it before it, the next behind it, and so on. */
        private static double depth(final int floor, final int row) {
            if (floor == MIDDLE) {
                return row == 0 ? 0.0 : row % 2 == 1 ? -RING : RING;
            }
            return row % 2 == 0 ? floor == 0 ? -RING : RING : floor == 0 ? RING : -RING;
        }
    }
}
