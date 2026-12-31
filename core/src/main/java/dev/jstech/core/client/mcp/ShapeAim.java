/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.mcp;

import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Where on a block's own shape a look goes when nothing says where: a low block, a plate against a wall or a cable is
 * a small part of its cube, and a look at the cube's middle, or at the middle of one of its faces, passes over it.
 */
final class ShapeAim {

    private static final AABB WHOLE = new AABB(0, 0, 0, 1, 1, 1);
    /* What two edges of a shape may differ by and still be one. */
    private static final double NEARLY = 1.0E-4;

    private ShapeAim() {
    }

    /** The boxes the block at {@code pos} is made of, within its own cube; the whole cube for one with none. */
    static List<AABB> boxes(final BlockPos pos) {
        final Minecraft game = Minecraft.getInstance();
        if (game.level == null || game.player == null) {
            return List.of(WHOLE);
        }
        final List<AABB> boxes = game.level.getBlockState(pos).getShape(game.level, pos,
                CollisionContext.of(game.player)).toAabbs();
        return boxes.isEmpty() ? List.of(WHOLE) : boxes;
    }

    /** The middle of the shape: its cube's where the shape is there, else the middle of its largest box. */
    static Vec3 middle(final List<AABB> boxes) {
        final Vec3 cube = WHOLE.getCenter();
        return boxes.stream().anyMatch(box -> box.contains(cube)) ? cube : boxes.stream()
                .max(Comparator.comparingDouble(box -> box.getXsize() * box.getYsize() * box.getZsize()))
                .orElse(WHOLE).getCenter();
    }

    /** The middle of the largest part of the shape that ends farthest out on {@code face}. */
    static Vec3 on(final List<AABB> boxes, final Direction face) {
        final double plane = boxes.stream().mapToDouble(box -> end(box, face)).max().orElse(1.0);
        final AABB outer = boxes.stream().filter(box -> end(box, face) > plane - NEARLY)
                .max(Comparator.comparingDouble(box -> area(box, face.getAxis()))).orElse(WHOLE);
        final Vec3 middle = outer.getCenter();
        return middle.with(face.getAxis(), edge(outer, face));
    }

    /**
     * How far out on {@code face} the shape ends under {@code point}, whose number on the face's own axis is not
     * looked at: where its farthest box holding the point's other two numbers ends, or the whole of it where none does.
     */
    static double edge(final List<AABB> boxes, final Direction face, final Vec3 point) {
        return boxes.stream().filter(box -> holds(box, face.getAxis(), point))
                .max(Comparator.comparingDouble(box -> end(box, face))).map(box -> edge(box, face))
                .orElseGet(() -> on(boxes, face).get(face.getAxis()));
    }

    private static boolean holds(final AABB box, final Direction.Axis but, final Vec3 point) {
        for (final Direction.Axis axis : Direction.Axis.values()) {
            if (axis != but && (point.get(axis) < box.min(axis) - NEARLY || point.get(axis) > box.max(axis) + NEARLY)) {
                return false;
            }
        }
        return true;
    }

    /* How far a box reaches toward a face, larger the farther. */
    private static double end(final AABB box, final Direction face) {
        return edge(box, face) * face.getAxisDirection().getStep();
    }

    private static double edge(final AABB box, final Direction face) {
        return face.getAxisDirection() == Direction.AxisDirection.POSITIVE ? box.max(face.getAxis())
                : box.min(face.getAxis());
    }

    private static double area(final AABB box, final Direction.Axis across) {
        return switch (across) {
            case X -> box.getYsize() * box.getZsize();
            case Y -> box.getXsize() * box.getZsize();
            case Z -> box.getXsize() * box.getYsize();
        };
    }
}
