/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.core.gui.layout.GuiLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

/**
 * The Mainframe's assembly screen: its cabinet with four sockets, eight banks and six cards in two I/O cages, four disks
 * at the front, the operations strip under the case, a cooling face with a cooler over each socket, and six readouts on
 * its front panel (capacity, queues, RAM buffer, network, draw and temperature on the board's face; temperature, heat,
 * budget, the cabinet's share, surroundings and clock on the cooling face). The menu seats its slots from here and the
 * screen draws from here, so the two can never disagree.
 */
public final class MainframeLayout {

    /** The front panel's readouts, six on either face. */
    public static final int READOUTS = 6;
    /* A seat's picture, square. */
    private static final int SEAT = 16;

    private MainframeLayout() {
    }

    /** Where everything stands on the Mainframe's screen. */
    public static AssemblyGeometry geometry() {
        return AssemblyGeometry.mainframe(READOUTS);
    }

    /**
     * The same for a maker's own Mainframe, whose case and board are drawn with its cabinet's pictures,
     * {@code case_<picture>_<age>}; every seat stands where the Mainframe's does.
     */
    public static AssemblyGeometry geometry(final String picture) {
        return AssemblyGeometry.mainframe(READOUTS, picture);
    }

    /** Where everything stands on a Subframe's screen: as on the Mainframe's, with a bay for a second supply. */
    public static AssemblyGeometry subframe() {
        return AssemblyGeometry.subframe(READOUTS);
    }

    /** The layout the menu seats its board's slots from: every seat, the panels, the inventory and the captions. */
    public static GuiLayout layout() {
        return geometry().layout("gpu");
    }

    /** The layout the menu seats its coolers from: a cooler over each of the four sockets. */
    public static GuiLayout coolingLayout() {
        return geometry().coolingLayout();
    }

    /**
     * Which of a Pakard Hyperdome's two partitions is the Mainframe, by which processor seats {@code filled} says hold
     * one: partition 0, or the other once partition 0 has no processor left and it has.
     */
    public static int mainPartition(final AssemblyGeometry geo, final IntPredicate filled) {
        final List<AssemblyGeometry.Seat> seats = geo.seats(AssemblyGeometry.SeatKind.CPU);
        final int split = split(seats);
        boolean first = false;
        boolean second = false;
        for (final AssemblyGeometry.Seat seat : seats) {
            if (filled.test(seat.index())) {
                first |= seat.x() < split;
                second |= seat.x() >= split;
            }
        }
        return second && !first ? 1 : 0;
    }

    /**
     * Whether a Pakard Hyperdome's other partition can stand by: it has a processor and memory of its own, by the
     * processor seats {@code processors} and the memory seats {@code memory} say are filled.
     */
    public static boolean standsBy(final AssemblyGeometry geo, final IntPredicate processors,
                                   final IntPredicate memory) {
        final int other = 1 - mainPartition(geo, processors);
        return filled(geo.seats(AssemblyGeometry.SeatKind.CPU), other, processors)
                && filled(geo.seats(AssemblyGeometry.SeatKind.RAM), other, memory);
    }

    /**
     * The seats of {@code kind} in a Pakard Hyperdome's partition {@code partition}, 0 the board's left half and 1 its
     * right.
     */
    public static List<Integer> partitionSeats(final AssemblyGeometry geo, final AssemblyGeometry.SeatKind kind,
                                               final int partition) {
        final List<AssemblyGeometry.Seat> seats = geo.seats(kind);
        final int split = split(seats);
        return seats.stream().filter(seat -> (seat.x() < split) == (partition == 0))
                .map(AssemblyGeometry.Seat::index).toList();
    }

    /**
     * The frames a Pakard Hyperdome draws round its partition {@code partition} (0 the Mainframe, 1 its standby) on
     * the board: one round its half of the sockets, one round its half of the banks, each a column or two of the
     * board's grid, the left half for partition 0 and the right for partition 1. A frame stands a pixel off its seats,
     * so the two partitions' frames meet without crossing.
     */
    public static List<AssemblyGeometry.Box> partitionFrames(final AssemblyGeometry geo, final int partition) {
        final List<AssemblyGeometry.Box> out = new ArrayList<>();
        for (final AssemblyGeometry.SeatKind kind : new AssemblyGeometry.SeatKind[] {AssemblyGeometry.SeatKind.CPU,
            AssemblyGeometry.SeatKind.RAM}) {
            final List<AssemblyGeometry.Seat> seats = geo.seats(kind);
            if (seats.isEmpty()) {
                continue;
            }
            final int split = split(seats);
            int x0 = Integer.MAX_VALUE;
            int y0 = Integer.MAX_VALUE;
            int x1 = Integer.MIN_VALUE;
            int y1 = Integer.MIN_VALUE;
            for (final AssemblyGeometry.Seat seat : seats) {
                if ((seat.x() < split) == (partition == 0)) {
                    x0 = Math.min(x0, seat.x());
                    y0 = Math.min(y0, seat.y());
                    x1 = Math.max(x1, seat.x() + SEAT);
                    y1 = Math.max(y1, seat.y() + SEAT);
                }
            }
            if (x0 <= x1) {
                out.add(new AssemblyGeometry.Box(x0 - 1, y0 - 1, x1 - x0 + 2, y1 - y0 + 2));
            }
        }
        return out;
    }

    /* Whether any of {@code seats} in the partition {@code partition} holds something. */
    private static boolean filled(final List<AssemblyGeometry.Seat> seats, final int partition,
                                  final IntPredicate holds) {
        final int split = split(seats);
        return seats.stream().anyMatch(seat -> (seat.x() < split) == (partition == 0) && holds.test(seat.index()));
    }

    /* Where the board's left half of those seats ends, which is where a Hyperdome's second partition begins. */
    private static int split(final List<AssemblyGeometry.Seat> seats) {
        int left = Integer.MAX_VALUE;
        int right = Integer.MIN_VALUE;
        for (final AssemblyGeometry.Seat seat : seats) {
            left = Math.min(left, seat.x());
            right = Math.max(right, seat.x());
        }
        final int columns = seats.isEmpty() ? 0 : (right - left) / AssemblyGeometry.PITCH + 1;
        return left + columns / 2 * AssemblyGeometry.PITCH;
    }
}
