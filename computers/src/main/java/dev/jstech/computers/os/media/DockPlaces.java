/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.media;

import dev.jstech.computers.block.FacingShapes;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Where everything stands on a Dock Station: its three steps, the place of each disk on them and the port the stick
 * goes in, each with a box of its own, of the disk standing there or of the slot it leaves. What a player looks at is
 * found by them, so a disk is taken out by a click at that disk.
 */
public final class DockPlaces {

    /** How many places there are: the three trays, as {@link DockStationBlockEntity} numbers them, then the port. */
    public static final int COUNT = DockStationBlockEntity.BAYS + 1;
    /* The case with nothing in it, as it stands facing north: the steps from the back, and the plate of its port. */
    private static final double[][] CASE = {{1, 0, 9.8, 15, 7.4, 15}, {1, 0, 5.6, 15, 5.7, 9.8},
        {1, 0, 1, 15, 4.2, 5.6}, {5, 1.2, 14.8, 11, 9.8, 16}};
    /* Each place with its disk, or the stick, in it. */
    private static final double[][] FULL = {{2.76, 7.4, 11.53, 10.64, 14.75, 13.28}, {7.45, 5.7, 7, 13.75, 11.6, 8.4},
        {2.8, 4.2, 1.6, 13.8, 5.2, 5}, {2.95, 1.45, -3, 4.55, 2.4, 0.8}};
    /* And with nothing in it: the mouth of the slot, the well under its lid, the port. */
    private static final double[][] EMPTY = {{2.6, 7.4, 11.3, 10.8, 7.6, 13.5}, {7.3, 5.7, 6.8, 13.9, 5.9, 8.6},
        {2.8, 4.2, 1.6, 13.8, 5.2, 5}, {2.9, 1.5, 0.75, 4.6, 2.35, 1}};
    private static final double HAIR = 0.02;
    private static final Map<Direction, Placed> PLACED = new EnumMap<>(Direction.class);

    static {
        for (final Direction facing : Direction.Plane.HORIZONTAL) {
            PLACED.put(facing, Placed.of(facing));
        }
    }

    private DockPlaces() {
    }

    /** The box of place {@code place} on a dock facing {@code facing}, in the block's own coordinates. */
    public static AABB box(final int place, final boolean held, final Direction facing) {
        final Placed placed = PLACED.get(facing);
        return (held ? placed.full() : placed.empty()).get(place);
    }

    /** The dock's shape with the places of {@code held}, a bit each, taken; the stick, which stands out, left out. */
    public static VoxelShape shape(final int held, final Direction facing) {
        return PLACED.get(facing).shapes().get(held & (1 << DockStationBlockEntity.BAYS) - 1);
    }

    /**
     * The place a look that lands at {@code location} on the dock at {@code pos} is at, or -1 for the case itself.
     *
     * @param held a bit for each place that holds something
     */
    public static int at(final BlockPos pos, final Direction facing, final int held, final Vec3 location) {
        final Vec3 local = location.subtract(pos.getX(), pos.getY(), pos.getZ());
        for (int place = 0; place < COUNT; place++) {
            if (box(place, (held >> place & 1) != 0, facing).inflate(HAIR).contains(local)) {
                return place;
            }
        }
        return -1;
    }

    /* Everything of a dock that faces one way: its places' boxes, and its shape for each way its trays are filled. */
    private record Placed(List<AABB> full, List<AABB> empty, List<VoxelShape> shapes) {

        static Placed of(final Direction facing) {
            final List<AABB> full = new ArrayList<>();
            final List<AABB> empty = new ArrayList<>();
            for (int place = 0; place < COUNT; place++) {
                full.add(FacingShapes.box(FULL[place], facing).bounds());
                empty.add(FacingShapes.box(EMPTY[place], facing).bounds());
            }
            VoxelShape body = Shapes.empty();
            for (final double[] box : CASE) {
                body = Shapes.or(body, FacingShapes.box(box, facing));
            }
            final List<VoxelShape> shapes = new ArrayList<>();
            for (int held = 0; held < 1 << DockStationBlockEntity.BAYS; held++) {
                VoxelShape shape = body;
                for (int bay = 0; bay < DockStationBlockEntity.BAYS; bay++) {
                    if ((held >> bay & 1) != 0 || bay == DockStationBlockEntity.BAY_NVME) {
                        shape = Shapes.or(shape, FacingShapes.box(FULL[bay], facing));
                    }
                }
                shapes.add(shape.optimize());
            }
            return new Placed(List.copyOf(full), List.copyOf(empty), List.copyOf(shapes));
        }
    }
}
