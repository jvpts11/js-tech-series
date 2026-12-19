/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;

/**
 * The plain shapes a 3D view draws besides blocks: a box's faces in one colour, shaded by the way each looks; its edges
 * as lines; a face cut into the hologram's rows of light. Faces go into a buffer of coloured quads, edges into one of
 * lines.
 */
final class ViewportShapes {

    /* The hologram's rows of light: how many to a block, and which of every three is left open. */
    private static final int ROWS = 16;
    private static final int OPEN_EVERY = 3;

    private ViewportShapes() {
    }

    /** The faces of a box, each shaded by the way it looks unless {@code flat}; {@code skip} says which to leave. */
    static void faces(final VertexConsumer quads, final PoseStack.Pose pose, final double x0, final double y0,
                      final double z0, final double x1, final double y1, final double z1, final int colour,
                      final boolean flat, final IFaceSkip skip) {
        for (final Direction side : Direction.values()) {
            if (skip.skips(side)) {
                continue;
            }
            final int ink = flat ? colour : shaded(colour, ViewportLevel.shadeOf(side));
            face(quads, pose, side, (float) x0, (float) y0, (float) z0, (float) x1, (float) y1, (float) z1, ink);
        }
    }

    /** The twelve edges of a box. */
    static void edges(final VertexConsumer lines, final PoseStack.Pose pose, final double x0, final double y0,
                      final double z0, final double x1, final double y1, final double z1, final int colour) {
        final float a = (float) x0;
        final float b = (float) y0;
        final float c = (float) z0;
        final float d = (float) x1;
        final float e = (float) y1;
        final float f = (float) z1;
        line(lines, pose, a, b, c, d, b, c, colour);
        line(lines, pose, a, b, f, d, b, f, colour);
        line(lines, pose, a, e, c, d, e, c, colour);
        line(lines, pose, a, e, f, d, e, f, colour);
        line(lines, pose, a, b, c, a, e, c, colour);
        line(lines, pose, d, b, c, d, e, c, colour);
        line(lines, pose, a, b, f, a, e, f, colour);
        line(lines, pose, d, b, f, d, e, f, colour);
        line(lines, pose, a, b, c, a, b, f, colour);
        line(lines, pose, d, b, c, d, b, f, colour);
        line(lines, pose, a, e, c, a, e, f, colour);
        line(lines, pose, d, e, c, d, e, f, colour);
    }

    /** A straight line from one point to another. */
    static void line(final VertexConsumer lines, final PoseStack.Pose pose, final float x0, final float y0,
                     final float z0, final float x1, final float y1, final float z1, final int colour) {
        float nx = x1 - x0;
        float ny = y1 - y0;
        float nz = z1 - z0;
        final float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (length > 0.0F) {
            nx /= length;
            ny /= length;
            nz /= length;
        }
        lines.addVertex(pose, x0, y0, z0).setColor(colour).setNormal(pose, nx, ny, nz);
        lines.addVertex(pose, x1, y1, z1).setColor(colour).setNormal(pose, nx, ny, nz);
    }

    /**
     * The sides of a box in the hologram's cast: each upright side cut into rows of light, every third row left open,
     * the top and the foot whole and fainter.
     */
    static void hologram(final VertexConsumer quads, final PoseStack.Pose pose, final double x0, final double y0,
                         final double z0, final double x1, final double y1, final double z1, final int colour,
                         final IFaceSkip skip) {
        final float a = (float) x0;
        final float b = (float) y0;
        final float c = (float) z0;
        final float d = (float) x1;
        final float e = (float) y1;
        final float f = (float) z1;
        final int faint = withAlpha(colour, FastColor.ARGB32.alpha(colour) / 2);
        if (!skip.skips(Direction.UP)) {
            face(quads, pose, Direction.UP, a, b, c, d, e, f, faint);
        }
        if (!skip.skips(Direction.DOWN)) {
            face(quads, pose, Direction.DOWN, a, b, c, d, e, f, faint);
        }
        final int rows = Math.max(1, (int) Math.round((e - b) * ROWS));
        final float row = (e - b) / rows;
        for (int i = 0; i < rows; i++) {
            if (i % OPEN_EVERY == OPEN_EVERY - 1) {
                continue;
            }
            final float low = b + row * i;
            final float high = low + row;
            for (final Direction side : Direction.Plane.HORIZONTAL) {
                if (!skip.skips(side)) {
                    face(quads, pose, side, a, low, c, d, high, f, colour);
                }
            }
        }
    }

    /** A colour darkened by {@code shade}, its alpha kept. */
    static int shaded(final int colour, final float shade) {
        return FastColor.ARGB32.color(FastColor.ARGB32.alpha(colour),
                Math.round(FastColor.ARGB32.red(colour) * shade), Math.round(FastColor.ARGB32.green(colour) * shade),
                Math.round(FastColor.ARGB32.blue(colour) * shade));
    }

    /** A colour with another alpha. */
    static int withAlpha(final int colour, final int alpha) {
        return FastColor.ARGB32.color(Math.max(0, Math.min(255, alpha)), FastColor.ARGB32.red(colour),
                FastColor.ARGB32.green(colour), FastColor.ARGB32.blue(colour));
    }

    /* One face of a box, wound to face outward. */
    private static void face(final VertexConsumer quads, final PoseStack.Pose pose, final Direction side,
                             final float a, final float b, final float c, final float d, final float e, final float f,
                             final int ink) {
        switch (side) {
            case DOWN -> quad(quads, pose, ink, a, b, c, d, b, c, d, b, f, a, b, f);
            case UP -> quad(quads, pose, ink, a, e, c, a, e, f, d, e, f, d, e, c);
            case NORTH -> quad(quads, pose, ink, a, b, c, a, e, c, d, e, c, d, b, c);
            case SOUTH -> quad(quads, pose, ink, a, b, f, d, b, f, d, e, f, a, e, f);
            case WEST -> quad(quads, pose, ink, a, b, c, a, b, f, a, e, f, a, e, c);
            case EAST -> quad(quads, pose, ink, d, b, c, d, e, c, d, e, f, d, b, f);
        }
    }

    private static void quad(final VertexConsumer quads, final PoseStack.Pose pose, final int ink,
                             final float... corners) {
        for (int i = 0; i < corners.length; i += 3) {
            quads.addVertex(pose, corners[i], corners[i + 1], corners[i + 2]).setColor(ink);
        }
    }

    /** Which faces of a box are left out: those against a neighbour that hides them. */
    @FunctionalInterface
    interface IFaceSkip {

        IFaceSkip NONE = side -> false;

        boolean skips(Direction side);
    }
}
