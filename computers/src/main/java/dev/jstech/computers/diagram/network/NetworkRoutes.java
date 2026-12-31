/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.network;

import dev.jstech.computers.diagram.Drawing.Shape;
import java.util.List;

/**
 * The way a line takes between two boxes of a network's drawing: straight where it can, one turn where it can, and
 * round the boxes in between rather than behind them. Pure.
 */
public final class NetworkRoutes {

    /* How far under a machine drawn alone its line leaves its side, and under the top of a box. */
    private static final int ALONE_SIDE = 12;
    private static final int BOX_SIDE = 19;
    /* Half of a machine's picture, with a little air. */
    private static final int PICTURE = 9;
    /* How far over a box the last turn is. */
    private static final int TURN = 20;
    private static final int STEP = 4;
    private static final int FARTHEST = 600;

    private NetworkRoutes() {
    }

    /** The points of the line from one box to another, x and y in turn, with every other box of the drawing known. */
    public static float[] of(final Shape from, final Shape to, final List<Shape> boxes) {
        final Shape high = from.y() <= to.y() ? from : to;
        final Shape low = high == from ? to : from;
        final float[] way = down(high, low, boxes.stream().filter(one -> one != from && one != to).toList());
        return high == from ? way : turned(way);
    }

    private static float[] down(final Shape from, final Shape to, final List<Shape> others) {
        final float middle = middle(from);
        final float into = middle(to);
        final float foot = from.y() + from.h();
        final float side = side(from);
        if (to.y() < foot) {
            final boolean right = into > middle;
            final float at = Math.max(side, to.y() + 1.0F);
            return new float[] {edge(from, right), at, edge(to, !right), at};
        }
        final float start = Math.abs(into - middle) < 2 ? middle : into;
        if (start >= from.x() + STEP && start <= from.x() + from.w() - STEP && (!alone(from) || start == middle)
                && open(others, start, foot, start, to.y())) {
            return new float[] {start, foot, start, to.y()};
        }
        final boolean right = into > middle;
        final float edge = edge(from, right);
        final boolean past = right ? into > edge : into < edge;
        if (past && open(others, edge, side, into, side) && open(others, into, side, into, to.y())) {
            return new float[] {edge, side, into, side, into, to.y()};
        }
        final float turn = Math.max(foot + STEP, to.y() - TURN);
        if (open(others, middle, foot, middle, turn) && open(others, middle, turn, into, turn)) {
            return new float[] {middle, foot, middle, turn, into, turn, into, to.y()};
        }
        for (int off = STEP; off < FARTHEST; off += STEP) {
            for (final int way : new int[] {right ? 1 : -1, right ? -1 : 1}) {
                final float column = middle + way * off;
                final float out = edge(from, way > 0);
                if (column > STEP && (way > 0 ? column > out : column < out)
                        && open(others, out, side, column, side) && open(others, column, side, column, turn)
                        && open(others, column, turn, into, turn)) {
                    return new float[] {out, side, column, side, column, turn, into, turn, into, to.y()};
                }
            }
        }
        return new float[] {middle, foot, middle, turn, into, turn, into, to.y()};
    }

    /** The middle of the longest level part of a line, and how long that part is; of its longest part with none. */
    public static float[] label(final float[] way) {
        float[] best = {way[0], way[1], 0.0F};
        for (int i = 0; i + 3 < way.length; i += 2) {
            final float along = Math.abs(way[i + 2] - way[i]);
            if (along > best[2]) {
                best = new float[] {(way[i] + way[i + 2]) / 2, way[i + 1], along};
            }
        }
        if (best[2] == 0.0F) {
            best = new float[] {way[0], (way[1] + way[3]) / 2, 0.0F};
        }
        return best;
    }

    /** The middle of the longest upright part of a line that has one, or as {@link #label} of one that has none. */
    public static float[] uprightLabel(final float[] way) {
        float[] best = null;
        for (int i = 0; i + 3 < way.length; i += 2) {
            final float along = Math.abs(way[i + 3] - way[i + 1]);
            if (along > 12 && (best == null || along > best[2])) {
                best = new float[] {way[i], (way[i + 1] + way[i + 3]) / 2, along};
            }
        }
        return best == null ? label(way) : best;
    }

    /** The same line beside itself, so that another between the same two boxes is seen too. */
    public static float[] beside(final float[] way, final float off) {
        final float[] out = way.clone();
        for (int i = 0; i < out.length; i++) {
            out[i] += off;
        }
        return out;
    }

    /** How far a point is from a line. */
    public static double away(final float[] way, final double x, final double y) {
        double best = Double.MAX_VALUE;
        for (int i = 0; i + 3 < way.length; i += 2) {
            final double left = Math.min(way[i], way[i + 2]);
            final double right = Math.max(way[i], way[i + 2]);
            final double top = Math.min(way[i + 1], way[i + 3]);
            final double low = Math.max(way[i + 1], way[i + 3]);
            best = Math.min(best, Math.hypot(x - Math.max(left, Math.min(right, x)),
                    y - Math.max(top, Math.min(low, y))));
        }
        return best;
    }

    /* Whether a level or an upright piece of line goes through no box. */
    private static boolean open(final List<Shape> others, final float x, final float y, final float toX,
                                final float toY) {
        final float left = Math.min(x, toX) - 2;
        final float right = Math.max(x, toX) + 2;
        final float top = Math.min(y, toY) - 2;
        final float low = Math.max(y, toY) + 2;
        return others.stream().noneMatch(one -> one.x() < right && one.x() + one.w() > left && one.y() < low
                && one.y() + one.h() > top);
    }

    private static boolean alone(final Shape box) {
        return !box.says(NetworkDrawing.ALONE).isEmpty();
    }

    private static float middle(final Shape box) {
        return box.x() + box.w() / 2.0F;
    }

    private static float side(final Shape box) {
        return box.y() + (alone(box) ? ALONE_SIDE : BOX_SIDE);
    }

    private static float edge(final Shape box, final boolean right) {
        if (alone(box)) {
            return middle(box) + (right ? PICTURE : -PICTURE);
        }
        return right ? box.x() + box.w() : box.x();
    }

    private static float[] turned(final float[] way) {
        final float[] out = new float[way.length];
        for (int i = 0; i < way.length; i += 2) {
            out[i] = way[way.length - 2 - i];
            out[i + 1] = way[way.length - 1 - i];
        }
        return out;
    }
}
