/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.effect;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Marks on the world that fade: the scorch an explosion leaves, the soot of a chimney on the wall beside it. Laid on
 * every face of a solid block within reach that faces open air, darkest nearest the middle and nothing at the edge,
 * then fading out over their time. On the player's game only.
 */
final class WorldMarks {

    private static final List<Mark> MARKS = new ArrayList<>();
    private static final int MOST_MARKS = 64;
    private static final int MOST_FACES = 512;
    /* The faces of every mark together, past which the oldest go: each is drawn anew every frame. */
    private static final int MOST_FACES_IN_ALL = 4096;
    /*
     * The farthest a mark reaches, in blocks. The blocks within are looked at one by one as it is laid, and an effect
     * may be played at any size, a great explosion's hundreds of blocks across among them.
     */
    private static final double MOST_REACH = 16.0;
    /* How far from the eye a mark is no longer drawn, in blocks. */
    private static final double FARTHEST = 128.0;
    /* How far off a face a mark lies, so it shows over it; and how finely each face is cut so its edge is soft. */
    private static final float OFF = 0.002F;
    private static final int CUTS = 4;
    private static final int CORNERS = CUTS + 1;
    private static final int CHANNEL = 255;
    private static final int ALPHA_SHIFT = 24;
    private static final double TICKS_A_SECOND = 20.0;

    private WorldMarks() {
    }

    /** Lays a mark of {@code argb} on the faces within {@code wanted} of {@code at}, fading over {@code seconds}. */
    static void add(final ClientLevel level, final Vec3 at, final double wanted, final int argb,
                    final double seconds) {
        final double reach = Math.min(wanted, MOST_REACH);
        final double farthest = (reach + 1.5) * (reach + 1.5);
        final List<Place> places = new ArrayList<>();
        final BlockPos centre = BlockPos.containing(at);
        final int r = (int) Math.ceil(reach);
        for (final BlockPos pos : BlockPos.betweenClosed(centre.offset(-r, -r, -r), centre.offset(r, r, r))) {
            if (pos.distToCenterSqr(at) > farthest || !level.getBlockState(pos).isCollisionShapeFullBlock(level, pos)) {
                continue;
            }
            for (final Direction side : Direction.values()) {
                final BlockPos open = pos.relative(side);
                final double away = Vec3.atCenterOf(pos).relative(side, 0.5).distanceTo(at);
                if (away < reach + 0.5 && !level.getBlockState(open).isCollisionShapeFullBlock(level, open)) {
                    places.add(new Place(pos.immutable(), side, away));
                }
            }
        }
        if (places.isEmpty()) {
            return;
        }
        if (places.size() > MOST_FACES) {
            // The nearest are kept, so a mark of more faces than one may have is a smaller mark and never half of one.
            places.sort(Comparator.comparingDouble(Place::away));
        }
        final List<Face> faces = new ArrayList<>();
        for (final Place place : places.subList(0, Math.min(MOST_FACES, places.size()))) {
            faces.add(new Face(place.pos(), place.side(), at, reach));
        }
        int all = faces.size();
        for (final Mark mark : MARKS) {
            all += mark.faces().size();
        }
        while (!MARKS.isEmpty() && (MARKS.size() >= MOST_MARKS || all > MOST_FACES_IN_ALL)) {
            all -= MARKS.removeFirst().faces().size();
        }
        final double across = 2 * (reach + 1);
        MARKS.add(new Mark(level, at, AABB.ofSize(at, across, across, across), argb, level.getGameTime(),
                Math.max(1, seconds * TICKS_A_SECOND), List.copyOf(faces)));
    }

    /** Takes every mark away, as the world closes. */
    static void clear() {
        MARKS.clear();
    }

    /** Draws the marks of {@code level} that {@code frustum} takes in, the camera at {@code eye}. */
    static void render(final ClientLevel level, final Vec3 eye, final Frustum frustum,
                       final MultiBufferSource.BufferSource buffers) {
        if (MARKS.isEmpty()) {
            return;
        }
        final VertexConsumer consumer = buffers.getBuffer(EffectRenderTypes.MARKS);
        final Iterator<Mark> marks = MARKS.iterator();
        while (marks.hasNext()) {
            final Mark mark = marks.next();
            final double left = 1 - (level.getGameTime() - mark.born()) / mark.ticks();
            if (mark.level() != level || left <= 0) {
                marks.remove();
                continue;
            }
            if (mark.at().distanceToSqr(eye) > FARTHEST * FARTHEST || !frustum.isVisible(mark.box())) {
                continue;
            }
            for (final Face face : mark.faces()) {
                draw(consumer, eye, mark.argb(), face, left);
            }
        }
        buffers.endBatch(EffectRenderTypes.MARKS);
    }

    /* One face of a mark, cut finely, each corner as dark as it is near the mark's middle; a cut with none is left. */
    private static void draw(final VertexConsumer consumer, final Vec3 eye, final int argb, final Face face,
                             final double left) {
        final double strength = (argb >>> ALPHA_SHIFT) * left;
        for (int i = 0; i < CUTS; i++) {
            for (int j = 0; j < CUTS; j++) {
                final int first = face.alpha(i, j, strength);
                final int second = face.alpha(i, j + 1, strength);
                final int third = face.alpha(i + 1, j + 1, strength);
                final int fourth = face.alpha(i + 1, j, strength);
                if ((first | second | third | fourth) == 0) {
                    continue;
                }
                corner(consumer, eye, argb, face, i, j, first);
                corner(consumer, eye, argb, face, i, j + 1, second);
                corner(consumer, eye, argb, face, i + 1, j + 1, third);
                corner(consumer, eye, argb, face, i + 1, j, fourth);
            }
        }
    }

    private static void corner(final VertexConsumer consumer, final Vec3 eye, final int argb, final Face face,
                               final int i, final int j, final int alpha) {
        final double du = (double) i / CUTS - 0.5;
        final double dv = (double) j / CUTS - 0.5;
        final Vec3 middle = face.middle;
        consumer.addVertex((float) (middle.x + face.across.getStepX() * du + face.up.getStepX() * dv - eye.x),
                (float) (middle.y + face.across.getStepY() * du + face.up.getStepY() * dv - eye.y),
                (float) (middle.z + face.across.getStepZ() * du + face.up.getStepZ() * dv - eye.z))
                .setColor(argb >> 16 & CHANNEL, argb >> 8 & CHANNEL, argb & CHANNEL, alpha);
    }

    /* A mark: where, the room it takes, its colour, when it was laid, how many ticks it fades over, and its faces. */
    private record Mark(ClientLevel level, Vec3 at, AABB box, int argb, long born, double ticks, List<Face> faces) {

        Mark {
            faces = List.copyOf(faces);
        }
    }

    /* A face a mark may lie on: its block, its side, and how far its middle is from the mark's. */
    private record Place(BlockPos pos, Direction side, double away) {
    }

    /*
     * One face of a mark: its middle, the two ways along it, and how near the mark's middle each corner of its cuts
     * is, worked out as the mark is laid because it is drawn every frame and never moves.
     */
    private static final class Face {

        private final Vec3 middle;
        private final Direction across;
        private final Direction up;
        private final float[] near = new float[CORNERS * CORNERS];

        Face(final BlockPos pos, final Direction side, final Vec3 at, final double reach) {
            this.middle = Vec3.atCenterOf(pos).relative(side, 0.5 + OFF);
            this.across = side.getAxis() == Direction.Axis.Y ? Direction.EAST : side.getClockWise();
            this.up = side.getAxis() == Direction.Axis.Y ? Direction.SOUTH : Direction.UP;
            for (int i = 0; i < CORNERS; i++) {
                for (int j = 0; j < CORNERS; j++) {
                    final Vec3 corner = this.middle.relative(this.across, (double) i / CUTS - 0.5)
                            .relative(this.up, (double) j / CUTS - 0.5);
                    this.near[i * CORNERS + j] = (float) Math.max(0, 1 - corner.distanceTo(at) / reach);
                }
            }
        }

        /* How opaque the corner {@code i} across and {@code j} up is, its mark being {@code strength} of 255. */
        int alpha(final int i, final int j, final double strength) {
            return (int) Math.round(this.near[i * CORNERS + j] * strength);
        }
    }
}
