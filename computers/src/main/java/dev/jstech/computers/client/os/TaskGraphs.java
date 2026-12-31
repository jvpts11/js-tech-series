/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.motion.MotionClock;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The graphs of the Frames' Task Managers: the scope of the early ones, a bright line over a green grid on black that
 * runs to the left as the seconds pass, the bank of lights beside it, and the chart of the later ones, a thin line over
 * a pale fill on white.
 */
final class TaskGraphs {

    /* The grid of a scope, in pixels, and how far it moves in a second. */
    private static final int GRID = 8;
    private static final int LIGHTS = 12;

    private TaskGraphs() {
    }

    /** The ground of a scope and its grid. */
    static void scope(final GuiGraphics g, final int x, final int y, final int w, final int h, final int ground,
                      final int grid, final int rim) {
        g.fill(x, y, x + w, y + h, ground);
        final int moved = (int) (MotionClock.loopTicks() / 5.0) % GRID;
        for (int gx = x + w - 1 - moved; gx > x; gx -= GRID) {
            g.fill(gx, y, gx + 1, y + h, grid);
        }
        for (int gy = y + h - 1; gy > y; gy -= GRID) {
            g.fill(x, gy, x + w, gy + 1, grid);
        }
        Draw.outline(g, x, y, w, h, rim);
    }

    /** A line of a scope: the last minute ending at the right edge, against {@code most}. */
    static void trace(final GuiGraphics g, final int x, final int y, final int w, final int h,
                      final TaskSeries series, final int most, final int colour) {
        line(g, x + 1, y + 1, w - 2, h - 2, series, most, colour, 0);
    }

    /** The same line over whatever is there, with what is under it filled. */
    static void area(final GuiGraphics g, final int x, final int y, final int w, final int h,
                     final TaskSeries series, final int most, final int colour, final int fill) {
        line(g, x, y, w, h, series, most, colour, fill);
    }

    /** A scope's bank of lights, two columns of them, {@code share} of them lit from the foot up. */
    static void lights(final GuiGraphics g, final int x, final int y, final int w, final int h, final double share,
                       final int ground, final int lit, final int dead, final int rim) {
        g.fill(x, y, x + w, y + h, ground);
        Draw.outline(g, x, y, w, h, rim);
        final int middle = x + w / 2;
        final int on = (int) Math.round(Math.max(0.0, Math.min(1.0, share)) * LIGHTS);
        final int room = Math.min(LIGHTS, (h - 15) / 2);
        for (int i = 0; i < room; i++) {
            final int at = y + h - 13 - i * 2;
            final int colour = i * LIGHTS / room < on ? lit : dead;
            g.fill(middle - 11, at, middle - 1, at + 1, colour);
            g.fill(middle + 1, at, middle + 11, at + 1, colour);
        }
    }

    /** A chart of the later systems: its grid, its fill under its line, and its rim. */
    static void chart(final GuiGraphics g, final int x, final int y, final int w, final int h,
                      final TaskSeries series, final int most, final Ink ink, final int columns, final int rows) {
        g.fill(x, y, x + w, y + h, ink.ground());
        for (int i = 1; i < columns; i++) {
            g.fill(x + w * i / columns, y, x + w * i / columns + 1, y + h, ink.grid());
        }
        for (int i = 1; i < rows; i++) {
            g.fill(x, y + h * i / rows, x + w, y + h * i / rows + 1, ink.grid());
        }
        line(g, x + 1, y + 1, w - 2, h - 2, series, most, ink.line(), ink.fill());
        Draw.outline(g, x, y, w, h, ink.rim());
    }

    /** The colours of a chart: its line, the fill under it, its ground, its grid and its rim. */
    record Ink(int line, int fill, int ground, int grid, int rim) {
    }

    /*
     * The samples across the width, the newest at the right edge, drawn a column of pixels at a time from one to the
     * next so the line never breaks, with the fill under it when it has one.
     */
    private static void line(final GuiGraphics g, final int x, final int y, final int w, final int h,
                             final TaskSeries series, final int most, final int colour, final int fill) {
        if (series.size() < 1 || w < 2) {
            return;
        }
        final double step = (TaskSeries.KEPT - 1.0) / (w - 1);
        final int missing = TaskSeries.KEPT - series.size();
        int before = -1;
        for (int px = 0; px < w; px++) {
            final double at = px * step - missing;
            if (at < 0) {
                continue;
            }
            final int i = Math.min(series.size() - 1, (int) at);
            final int next = Math.min(series.size() - 1, i + 1);
            final double value = series.at(i) + (series.at(next) - series.at(i)) * (at - i);
            final int top = y + h - 1 - (int) Math.round(Math.min(1.0, value / Math.max(1, most)) * (h - 1));
            if (fill != 0) {
                g.fill(x + px, top, x + px + 1, y + h, fill);
            }
            final int from = before < 0 ? top : Math.min(before, top);
            final int to = before < 0 ? top : Math.max(before, top);
            g.fill(x + px, from, x + px + 1, to + 1, colour);
            before = top;
        }
    }
}
