/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.gui.viewport;

import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

/**
 * Finds the cell under the pointer in a 3D view: the line of sight walked cell by cell through the box the scene
 * fills, nearest first, until a cell holds something; or, past them all, the floor the scene stands on. Walking the
 * cells the line crosses costs what the line's length in cells is, however many cells the scene holds.
 */
@ApiStatus.Experimental
public final class CellPicker {

    /* The most cells a line is walked through, a guard for a box no view would hold. */
    private static final int MOST_STEPS = 16_384;
    /* How far into a cell a line is taken to start, so a start on a cell's face is inside it. */
    private static final double NUDGE = 1.0E-7;
    /*
     * How little a line may rise or fall and still run level: a view straight on works its lines out in floats, which
     * leave this much of a tilt where there is none, and the floor it would meet lies millions of blocks away.
     */
    private static final double RUNS_LEVEL = 1.0E-6;
    /* How many cells round a scene the floor may be met: past them the line only skims it, towards the horizon. */
    private static final int FLOOR_ROUND = 128;

    private CellPicker() {
    }

    /** The nearest cell in {@code box} the line meets that {@code cells} says holds something. */
    public static Optional<CellHit> pick(final Ray ray, final ICells cells, final CellBox box) {
        final double[] origin = {ray.x(), ray.y(), ray.z()};
        final double[] way = {ray.dx(), ray.dy(), ray.dz()};
        final int[] low = {box.minX(), box.minY(), box.minZ()};
        final int[] high = {box.maxX() + 1, box.maxY() + 1, box.maxZ() + 1};
        double enter = 0.0;
        double exit = Double.POSITIVE_INFINITY;
        CellFace face = null;
        for (int axis = 0; axis < 3; axis++) {
            if (Math.abs(way[axis]) < 1.0E-12) {
                if (origin[axis] < low[axis] || origin[axis] >= high[axis]) {
                    return Optional.empty();
                }
                continue;
            }
            final double toLow = (low[axis] - origin[axis]) / way[axis];
            final double toHigh = (high[axis] - origin[axis]) / way[axis];
            final double near = Math.min(toLow, toHigh);
            if (near > enter) {
                enter = near;
                face = entered(axis, way[axis]);
            }
            exit = Math.min(exit, Math.max(toLow, toHigh));
        }
        if (enter > exit) {
            return Optional.empty();
        }
        final int[] cell = new int[3];
        final int[] step = new int[3];
        final double[] next = new double[3];
        final double[] across = new double[3];
        for (int axis = 0; axis < 3; axis++) {
            final double at = origin[axis] + way[axis] * enter + way[axis] * NUDGE;
            cell[axis] = Math.max(low[axis], Math.min(high[axis] - 1, (int) Math.floor(at)));
            step[axis] = way[axis] > 0 ? 1 : -1;
            if (Math.abs(way[axis]) < 1.0E-12) {
                next[axis] = Double.POSITIVE_INFINITY;
                across[axis] = Double.POSITIVE_INFINITY;
            } else {
                final double edge = way[axis] > 0 ? cell[axis] + 1 : cell[axis];
                next[axis] = (edge - origin[axis]) / way[axis];
                across[axis] = Math.abs(1.0 / way[axis]);
            }
        }
        if (face == null) {
            // The line starts inside the box: the cell it starts in is met on the face that looks back along it.
            face = entered(dominant(way), way[dominant(way)]);
        }
        double t = enter;
        for (int steps = 0; steps < MOST_STEPS; steps++) {
            if (cells.holds(cell[0], cell[1], cell[2])) {
                return Optional.of(new CellHit(cell[0], cell[1], cell[2], face, t, false));
            }
            final int axis = next[0] < next[1] ? (next[0] < next[2] ? 0 : 2) : (next[1] < next[2] ? 1 : 2);
            t = next[axis];
            if (t > exit) {
                return Optional.empty();
            }
            cell[axis] += step[axis];
            next[axis] += across[axis];
            face = entered(axis, way[axis]);
            if (cell[axis] < low[axis] || cell[axis] >= high[axis]) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    /**
     * Where the line meets the floor whose top is at height {@code level}: the cell under the floor, met on its top, so
     * a block drawn there stands on the floor at {@code level}. Nothing when the line runs level or away from it.
     */
    public static Optional<CellHit> floor(final Ray ray, final int level) {
        if (Math.abs(ray.dy()) < RUNS_LEVEL) {
            return Optional.empty();
        }
        final double t = (level - ray.y()) / ray.dy();
        if (t <= 0.0) {
            return Optional.empty();
        }
        return Optional.of(new CellHit((int) Math.floor(ray.xAt(t)), level - 1, (int) Math.floor(ray.zAt(t)),
                ray.dy() < 0 ? CellFace.UP : CellFace.DOWN, t, true));
    }

    /**
     * The nearest cell the line meets in {@code box}, or the floor at {@code level} when it meets none and the floor is
     * met near the box: nothing far off towards the horizon, where nobody points at a cell.
     */
    public static Optional<CellHit> pickOrFloor(final Ray ray, final ICells cells, final CellBox box,
                                                final int level) {
        final Optional<CellHit> cell = pick(ray, cells, box);
        return cell.isPresent() ? cell : floor(ray, level).filter(hit -> hit.x() >= box.minX() - FLOOR_ROUND
                && hit.x() <= box.maxX() + FLOOR_ROUND && hit.z() >= box.minZ() - FLOOR_ROUND
                && hit.z() <= box.maxZ() + FLOOR_ROUND);
    }

    /* The face a line going {@code way} along {@code axis} comes into a cell through. */
    private static CellFace entered(final int axis, final double way) {
        return switch (axis) {
            case 0 -> way > 0 ? CellFace.WEST : CellFace.EAST;
            case 1 -> way > 0 ? CellFace.DOWN : CellFace.UP;
            default -> way > 0 ? CellFace.NORTH : CellFace.SOUTH;
        };
    }

    private static int dominant(final double[] way) {
        final double x = Math.abs(way[0]);
        final double y = Math.abs(way[1]);
        final double z = Math.abs(way[2]);
        return x >= y && x >= z ? 0 : y >= z ? 1 : 2;
    }

    /** Whether a cell of a 3D view holds something a pointer can land on. */
    @FunctionalInterface
    public interface ICells {

        boolean holds(int x, int y, int z);
    }

    /**
     * The cells a scene may fill, both corners included.
     *
     * @param minX the lowest cell across
     * @param minY the lowest cell up
     * @param minZ the lowest cell in depth
     * @param maxX the highest cell across
     * @param maxY the highest cell up
     * @param maxZ the highest cell in depth
     */
    public record CellBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {

        /** Whether the cell lies in the box. */
        public boolean contains(final int x, final int y, final int z) {
            return x >= this.minX && x <= this.maxX && y >= this.minY && y <= this.maxY && z >= this.minZ
                    && z <= this.maxZ;
        }
    }
}
