/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import java.util.Arrays;
import java.util.List;

/**
 * fetch's turning logo: the system's art read as a solid relief, each character a block of it with a front, a back
 * and sides where it meets the empty, turned in space, drawn from where the viewer stands nearest first, and shaded
 * by the light falling on each face with a ramp of characters, as the terminal fetch tools of the 2020s spin theirs.
 * A terminal's cell is twice as tall as it is wide, which the turn allows for, so the logo keeps its shape.
 *
 * <p>Pure: no part of the game.
 */
public final class FetchSpin {

    /** The characters a face is shaded with, darkest first. */
    public static final String RAMP = ".,-~:;=!*#$@";
    /* How tall a cell is against its width. */
    private static final double ASPECT = 2.0;
    /* Half the relief's thickness, in columns. */
    private static final double DEPTH = 2.0;
    /* How finely a face is sampled, in cells: small enough that a turned face shows no holes. */
    private static final double STEP = 0.25;
    /* How far the viewer stands, in columns: a little perspective, never a fish-eye. */
    private static final double VIEW = 60.0;
    /* Where the light comes from: above, to the left and in front, as the viewer looks. */
    private static final double[] LIGHT = unit(-0.4, -0.6, -1.0);
    /* A face must turn at least this much towards the viewer to be drawn: one seen edge on is not. */
    private static final double AWAY = 0.02;

    private FetchSpin() {
    }

    /**
     * The art {@code art} turned by {@code yaw} radians about its upright axis and {@code tilt} about the level one.
     *
     * @param art rows of coloured runs, as a logo is printed
     * @return the turned relief, wide enough for the art at any turn, a blank cell where nothing is
     */
    public static Frame turn(final List<List<CliSpan>> art, final double yaw, final double tilt) {
        final Grid grid = Grid.of(art);
        final int width = grid.width + (int) Math.ceil(DEPTH * 2.0) + 2;
        final int height = grid.height + 2;
        final Frame frame = new Frame(width, height, new Glyph[height][width]);
        final double[][] nearest = new double[height][width];
        for (final double[] row : nearest) {
            Arrays.fill(row, Double.MAX_VALUE);
        }
        final Turn turn = new Turn(yaw, tilt, width, height);
        final double cx = (grid.width - 1) / 2.0;
        final double cy = (grid.height - 1) / 2.0;
        for (int j = 0; j < grid.height; j++) {
            for (int i = 0; i < grid.width; i++) {
                final CliStyle style = grid.styles[j][i];
                if (style == null) {
                    continue;
                }
                for (double dy = -0.5 + STEP / 2.0; dy < 0.5; dy += STEP) {
                    for (double dx = -0.5 + STEP / 2.0; dx < 0.5; dx += STEP) {
                        final double x = i + dx - cx;
                        final double y = (j + dy - cy) * ASPECT;
                        turn.plot(frame, nearest, x, y, -DEPTH, 0.0, 0.0, -1.0, style, false);
                        turn.plot(frame, nearest, x, y, DEPTH, 0.0, 0.0, 1.0, style, false);
                    }
                }
                sides(grid, frame, nearest, turn, i, j, cx, cy, style);
            }
        }
        return frame;
    }

    /* The sides of the block at ({@code i}, {@code j}) that meet the empty, each sampled through the relief's depth. */
    private static void sides(final Grid grid, final Frame frame, final double[][] nearest, final Turn turn,
                              final int i, final int j, final double cx, final double cy, final CliStyle style) {
        for (double z = -DEPTH + STEP / 2.0; z < DEPTH; z += STEP) {
            for (double along = -0.5 + STEP / 2.0; along < 0.5; along += STEP) {
                final double x = i + along - cx;
                final double y = (j + along - cy) * ASPECT;
                if (!grid.solid(i - 1, j)) {
                    turn.plot(frame, nearest, i - 0.5 - cx, y, z, -1.0, 0.0, 0.0, style, true);
                }
                if (!grid.solid(i + 1, j)) {
                    turn.plot(frame, nearest, i + 0.5 - cx, y, z, 1.0, 0.0, 0.0, style, true);
                }
                if (!grid.solid(i, j - 1)) {
                    turn.plot(frame, nearest, x, (j - 0.5 - cy) * ASPECT, z, 0.0, -1.0, 0.0, style, true);
                }
                if (!grid.solid(i, j + 1)) {
                    turn.plot(frame, nearest, x, (j + 0.5 - cy) * ASPECT, z, 0.0, 1.0, 0.0, style, true);
                }
            }
        }
    }

    private static double[] unit(final double x, final double y, final double z) {
        final double length = Math.sqrt(x * x + y * y + z * z);
        return new double[] {x / length, y / length, z / length};
    }

    /**
     * One cell of a turned logo.
     *
     * @param shade the character the light gives it, one of {@link #RAMP}
     * @param style the colour of the art it came from
     * @param side  whether it is a side of the relief rather than its face
     */
    public record Glyph(char shade, CliStyle style, boolean side) {
    }

    /**
     * A turned logo, a grid of cells, null where nothing is.
     *
     * @param width  its columns
     * @param height its rows
     * @param cells  its cells, row by row
     */
    public record Frame(int width, int height, Glyph[][] cells) {

        /** The cell at column {@code x} of row {@code y}, or null where nothing is. */
        public Glyph at(final int x, final int y) {
            return x < 0 || y < 0 || x >= width || y >= height ? null : cells[y][x];
        }
    }

    /* The art as solid cells, each with its colour; null where the art is blank. */
    private record Grid(int width, int height, CliStyle[][] styles) {

        static Grid of(final List<List<CliSpan>> art) {
            int width = 0;
            for (final List<CliSpan> row : art) {
                int columns = 0;
                for (final CliSpan run : row) {
                    columns += run.english().length();
                }
                width = Math.max(width, columns);
            }
            final CliStyle[][] styles = new CliStyle[art.size()][width];
            for (int j = 0; j < art.size(); j++) {
                int i = 0;
                for (final CliSpan run : art.get(j)) {
                    for (final char c : run.english().toCharArray()) {
                        if (c != ' ') {
                            styles[j][i] = run.style();
                        }
                        i++;
                    }
                }
            }
            return new Grid(width, art.size(), styles);
        }

        boolean solid(final int i, final int j) {
            return i >= 0 && j >= 0 && i < width && j < height && styles[j][i] != null;
        }
    }

    /* The turn of one frame: the angles' sines and cosines, and where its centre falls. */
    private record Turn(double cosYaw, double sinYaw, double cosTilt, double sinTilt, double midX, double midY) {

        Turn(final double yaw, final double tilt, final int width, final int height) {
            this(Math.cos(yaw), Math.sin(yaw), Math.cos(tilt), Math.sin(tilt), (width - 1) / 2.0, (height - 1) / 2.0);
        }

        /* Turns the point with its face's normal, and keeps it where it is the nearest thing in its cell. */
        void plot(final Frame frame, final double[][] nearest, final double x, final double y, final double z,
                  final double nx, final double ny, final double nz, final CliStyle style, final boolean side) {
            final double x1 = x * cosYaw - z * sinYaw;
            final double z1 = x * sinYaw + z * cosYaw;
            final double y2 = y * cosTilt - z1 * sinTilt;
            final double z2 = y * sinTilt + z1 * cosTilt;
            final double nx1 = nx * cosYaw - nz * sinYaw;
            final double nz1 = nx * sinYaw + nz * cosYaw;
            final double ny2 = ny * cosTilt - nz1 * sinTilt;
            final double nz2 = ny * sinTilt + nz1 * cosTilt;
            if (nz2 > -AWAY) {
                return; // turned away from the viewer, who looks along +z, or seen edge on
            }
            final double near = VIEW / (VIEW + z2);
            final int column = (int) Math.round(midX + x1 * near);
            final int row = (int) Math.round(midY + y2 / ASPECT * near);
            if (column < 0 || row < 0 || column >= frame.width() || row >= frame.height()
                    || z2 >= nearest[row][column]) {
                return;
            }
            nearest[row][column] = z2;
            final double light = nx1 * LIGHT[0] + ny2 * LIGHT[1] + nz2 * LIGHT[2];
            final int last = RAMP.length() - 1;
            final int shade = light <= 0.0 ? 0 : Math.min(last, 1 + (int) (light * (last - 1) + 0.5));
            frame.cells()[row][column] = new Glyph(RAMP.charAt(shade), style, side);
        }
    }
}
