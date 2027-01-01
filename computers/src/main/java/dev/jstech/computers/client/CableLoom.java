/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Bends the cables of an open case out of plain boxes: bundles of round wires lying side by side, combed where they run
 * far, flat ribbons folded square at each turn as a builder folds them, and the connectors at their ends. It knows
 * nothing of computers: a way is the points a cable goes through, in pixels from the block's corner, the case facing
 * north, its open side toward the high x.
 */
final class CableLoom {

    private final List<Strand> laid = new ArrayList<>();
    private final int comb;

    /* How far a wire's corners are rounded, and in how many steps. */
    private static final float ROUND = 0.6F;
    private static final int CORNER_STEPS = 4;
    /* How far apart a bundle's wires lie, in their own thicknesses, how often a comb holds them and how big it is. */
    private static final float APART = 1.06F;
    private static final float COMB_EVERY = 2.6F;
    private static final float COMB = 0.08F;
    /* A run shorter than this is no run. */
    private static final float LEAST = 0.02F;
    private static final Vector3fc OUT = new Vector3f(1, 0, 0);
    private static final Vector3fc UP = new Vector3f(0, 1, 0);
    private static final Vector3fc REARWARD = new Vector3f(0, 0, 1);

    /** A loom whose combs are the colour {@code comb}. */
    CableLoom(final int comb) {
        this.comb = comb;
    }

    /** Everything bent so far. */
    List<Strand> laid() {
        return this.laid;
    }

    /**
     * Wires of the colours {@code argb} side by side along {@code way}, each {@code half} thick to each side, straight
     * from each of its points to the next, with a comb across every run long enough to need one when {@code combed}.
     */
    void cable(final float half, final int[] argb, final boolean combed, final Vector3f... way) {
        for (int k = 0; k < argb.length; k++) {
            this.wire(half, (k - (argb.length - 1) / 2.0F) * 2 * half * APART, argb[k], way);
        }
        if (!combed) {
            return;
        }
        Vector3f side = new Vector3f(REARWARD);
        for (int i = 0; i + 1 < way.length; i++) {
            final Vector3f along = new Vector3f(way[i + 1]).sub(way[i]);
            final float length = along.length();
            if (length < LEAST) {
                continue;
            }
            along.normalize();
            side = beside(along, side);
            for (int n = 1; n * COMB_EVERY < length; n++) {
                this.block(new Vector3f(along).mul(n * COMB_EVERY).add(way[i]), along, side, COMB,
                        half * argb.length * APART + COMB, half + COMB, this.comb);
            }
        }
    }

    /**
     * A flat ribbon along {@code way}, {@code half} wide to each side, folded square where it turns: its wires in turns
     * of the first two colours of {@code argb}, and along one edge the third, the mark of its first wire.
     */
    void ribbon(final float half, final float thick, final int wires, final int[] argb, final Vector3f... way) {
        final float each = 2 * half / wires;
        for (int k = 0; k < wires; k++) {
            this.strip(-half + k * each, -half + (k + 1) * each, thick, k == wires - 1 ? argb[2] : argb[k % 2], way);
        }
    }

    /** The connector a run ends in at {@code at}: a block across all of its {@code wires}, facing {@code way}. */
    void plug(final Vector3fc at, final Vector3fc way, final float half, final int wires, final float length,
              final int argb) {
        this.block(new Vector3f(way).mul(length / 2).add(at), way, beside(way, UP), length / 2,
                half * wires + 0.12F, half + 0.14F, argb);
    }

    /** A plain block from {@code low} to {@code high}, as a plug in a gripper is. */
    void box(final Vector3fc low, final Vector3fc high, final int argb) {
        final Vector3f half = new Vector3f(high).sub(low).mul(0.5F);
        this.block(new Vector3f(low).add(half), OUT, REARWARD, half.x(), half.z(), half.y(), argb);
    }

    /* One wire along {@code way}, its corners rounded, {@code beside} off the middle of its bundle. */
    private void wire(final float half, final float beside, final int argb, final Vector3f... way) {
        final List<Vector3f> points = rounded(way);
        final int steps = points.size() - 1;
        final Vector3f[][] rings = new Vector3f[steps + 1][];
        Vector3f last = new Vector3f(REARWARD);
        for (int i = 0; i <= steps; i++) {
            final Vector3f along = new Vector3f(points.get(Math.min(steps, i + 1)))
                    .sub(points.get(Math.max(0, i - 1))).normalize();
            final Vector3f side = beside(along, last);
            last = side;
            final Vector3f up = new Vector3f(side).cross(along).normalize();
            final Vector3f at = new Vector3f(side).mul(beside).add(points.get(i));
            rings[i] = ring(at, new Vector3f(side).mul(half), new Vector3f(up).mul(half));
        }
        this.laid.add(tube(rings, argb));
    }

    /*
     * One stripe of a ribbon, from {@code low} to {@code high} off its middle. Each run turns with the one before it,
     * so the ribbon never twists, and where two meet it is cut on the line half way between them, as a fold is.
     */
    private void strip(final float low, final float high, final float thick, final int argb, final Vector3f... way) {
        final Vector3f[][] rings = new Vector3f[way.length][];
        Vector3f along = new Vector3f(way[1]).sub(way[0]).normalize();
        Vector3f side = beside(along, new Vector3f(REARWARD));
        rings[0] = this.stripRing(way[0], side, new Vector3f(side).cross(along), low, high, thick);
        for (int i = 1; i < way.length; i++) {
            final Vector3f up = new Vector3f(side).cross(along);
            if (i + 1 == way.length) {
                rings[i] = this.stripRing(way[i], side, up, low, high, thick);
                break;
            }
            final Vector3f next = new Vector3f(way[i + 1]).sub(way[i]).normalize();
            final Vector3f fold = new Vector3f(along).add(next).normalize();
            rings[i] = this.stripRing(way[i], cut(side, along, fold), cut(up, along, fold), low, high, thick);
            side = new Quaternionf().rotationTo(along, next).transform(side);
            along = next;
        }
        this.laid.add(tube(rings, argb));
    }

    private Vector3f[] stripRing(final Vector3fc at, final Vector3fc side, final Vector3fc up, final float low,
                                 final float high, final float thick) {
        final Vector3f middle = new Vector3f(side).mul((low + high) / 2).add(at);
        return ring(middle, new Vector3f(side).mul((high - low) / 2), new Vector3f(up).mul(thick));
    }

    /* {@code across} carried along {@code along} to the plane a fold is cut on, whose normal is {@code fold}. */
    private static Vector3f cut(final Vector3fc across, final Vector3fc along, final Vector3fc fold) {
        final float slope = across.dot(fold) / Math.max(LEAST, along.dot(fold));
        return new Vector3f(along).mul(-slope).add(across);
    }

    private static Vector3f[] ring(final Vector3fc at, final Vector3fc wide, final Vector3fc thick) {
        return new Vector3f[] {new Vector3f(at).sub(wide).sub(thick), new Vector3f(at).add(wide).sub(thick),
            new Vector3f(at).add(wide).add(thick), new Vector3f(at).sub(wide).add(thick)};
    }

    /* The four sides between each ring and the next. */
    private static Strand tube(final Vector3f[][] rings, final int argb) {
        final float[] corners = new float[(rings.length - 1) * 4 * 4 * Strand.NUMBERS];
        int n = 0;
        for (int i = 0; i + 1 < rings.length; i++) {
            for (int face = 0; face < 4; face++) {
                n = quad(corners, n, rings[i][face], rings[i][(face + 1) % 4], rings[i + 1][(face + 1) % 4],
                        rings[i + 1][face]);
            }
        }
        return new Strand(corners, argb);
    }

    /* A block in the way of a run: a comb or a connector. */
    private void block(final Vector3fc middle, final Vector3fc along, final Vector3fc side, final float length,
                       final float wide, final float thick, final int argb) {
        final Vector3f up = new Vector3f(side).cross(along).normalize();
        final Vector3f[] c = new Vector3f[8];
        for (int k = 0; k < c.length; k++) {
            c[k] = new Vector3f(along).mul((k & 1) == 0 ? -length : length)
                    .add(new Vector3f(side).mul((k & 2) == 0 ? -wide : wide))
                    .add(new Vector3f(up).mul((k & 4) == 0 ? -thick : thick)).add(middle);
        }
        final float[] corners = new float[6 * 4 * Strand.NUMBERS];
        int n = quad(corners, 0, c[0], c[2], c[3], c[1]);
        n = quad(corners, n, c[4], c[5], c[7], c[6]);
        n = quad(corners, n, c[0], c[1], c[5], c[4]);
        n = quad(corners, n, c[2], c[6], c[7], c[3]);
        n = quad(corners, n, c[0], c[4], c[6], c[2]);
        quad(corners, n, c[1], c[3], c[7], c[5]);
        this.laid.add(new Strand(corners, argb));
    }

    private static int quad(final float[] corners, final int from, final Vector3f a, final Vector3f b,
                            final Vector3f c, final Vector3f d) {
        final Vector3f normal = new Vector3f(b).sub(a).cross(new Vector3f(d).sub(a)).normalize();
        int n = from;
        for (final Vector3f corner : new Vector3f[] {a, b, c, d}) {
            corners[n++] = corner.x();
            corners[n++] = corner.y();
            corners[n++] = corner.z();
            corners[n++] = normal.x();
            corners[n++] = normal.y();
            corners[n++] = normal.z();
        }
        return n;
    }

    /* The points of a way with each of its corners cut round, as far as the runs beside it leave room for. */
    private static List<Vector3f> rounded(final Vector3f... way) {
        final List<Vector3f> out = new ArrayList<>();
        out.add(way[0]);
        for (int i = 1; i + 1 < way.length; i++) {
            final Vector3f in = new Vector3f(way[i - 1]).sub(way[i]);
            final Vector3f on = new Vector3f(way[i + 1]).sub(way[i]);
            final float radius = Math.min(ROUND, 0.5F * Math.min(in.length(), on.length()));
            if (radius < LEAST) {
                continue;
            }
            final Vector3f a = in.normalize().mul(radius).add(way[i]);
            final Vector3f b = on.normalize().mul(radius).add(way[i]);
            for (int step = 0; step <= CORNER_STEPS; step++) {
                final float t = step / (float) CORNER_STEPS;
                final float s = 1 - t;
                out.add(new Vector3f(a).mul(s * s).add(new Vector3f(way[i]).mul(2 * s * t))
                        .add(new Vector3f(b).mul(t * t)));
            }
        }
        out.add(way[way.length - 1]);
        return out;
    }

    /*
     * Which way the wires of a bundle lie beside each other: across what the open side shows, so each is seen, the same
     * way round as before ({@code last}) where the bundle comes straight out.
     */
    private static Vector3f beside(final Vector3fc along, final Vector3fc last) {
        final Vector3f side = new Vector3f(along).cross(OUT);
        if (side.lengthSquared() < 0.05F) {
            side.set(last).sub(new Vector3f(along).mul(last.dot(along)));
        }
        side.normalize();
        return side.dot(last) < 0 ? side.negate() : side;
    }

    /** One wire, a ribbon's stripe, a comb or a connector: boxes of four sides, each corner's place and way kept. */
    record Strand(float[] corners, int argb) {

        private static final int NUMBERS = 6;

        /** Draws it where {@code at} stands. */
        void emit(final VertexConsumer out, final PoseStack.Pose at, final int light, final int overlay) {
            for (int i = 0; i < this.corners.length; i += NUMBERS) {
                final int corner = i / NUMBERS % 4;
                out.addVertex(at, this.corners[i], this.corners[i + 1], this.corners[i + 2]).setColor(this.argb)
                        .setUv(corner == 1 || corner == 2 ? 1 : 0, corner >= 2 ? 1 : 0).setOverlay(overlay)
                        .setLight(light).setNormal(at, this.corners[i + 3], this.corners[i + 4], this.corners[i + 5]);
            }
        }
    }
}
