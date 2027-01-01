/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.model.ItemRelief.Picture;
import java.util.BitSet;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

class ItemReliefTest {

    private static final int SIDE = 16;
    private static final float EPSILON = 1.0e-4F;
    private static final int FACE = BakedGeometry.STRIDE * 4;

    @Test
    void of_raisesOneDotIntoAFaceBeforeOneBehindAndFourRound() {
        final BitSet one = new BitSet();
        one.set(5 * SIDE + 5);
        assertEquals(6, ItemRelief.of(picture(false, one), ItemPiece.WHOLE).length / FACE);
    }

    @Test
    void of_standsAPictureOneDotThickAndSixteenPixelsWide() {
        final Vector3f size = size(ItemRelief.of(picture(false, all()), ItemPiece.WHOLE));
        assertEquals(16, size.x, EPSILON);
        assertEquals(16, size.y, EPSILON);
        assertEquals(1, size.z, EPSILON);
    }

    @Test
    void of_standsABlockAsASmallerCube() {
        final float[] cube = ItemRelief.of(picture(true, new BitSet()), ItemPiece.WHOLE);
        assertEquals(6, cube.length / FACE);
        final Vector3f size = size(cube);
        assertEquals(16 * ItemRelief.BLOCK, size.x, EPSILON);
        assertEquals(16 * ItemRelief.BLOCK, size.y, EPSILON);
        assertEquals(16 * ItemRelief.BLOCK, size.z, EPSILON);
    }

    @Test
    void of_cutsAPieceAboutItsOwnMiddleWithARimOfItsOwn() {
        final float[] quarter = ItemRelief.of(picture(false, all()), ItemPiece.BIT_1);
        final Vector3f size = size(quarter);
        assertEquals(8, size.x, EPSILON);
        assertEquals(8, size.y, EPSILON);
        assertEquals(6, quarter.length / FACE, "the sides it was cut along are closed");
    }

    @Test
    void of_facesEveryFaceOut() {
        for (final boolean cube : new boolean[] {false, true}) {
            for (final ItemPiece piece : ItemPiece.values()) {
                final float[] corners = ItemRelief.of(picture(cube, checks()), piece);
                for (int at = 0; at < corners.length; at += FACE) {
                    final Vector3f first = place(corners, at);
                    final Vector3f one = place(corners, at + BakedGeometry.STRIDE).sub(first);
                    final Vector3f two = place(corners, at + 2 * BakedGeometry.STRIDE).sub(first);
                    final Vector3f out = new Vector3f(corners[at + 5], corners[at + 6], corners[at + 7]);
                    assertTrue(one.cross(two).dot(out) > 0, piece + " turned inside out at " + at / FACE);
                }
            }
        }
    }

    @Test
    void of_readsOnlyItsOwnPictureOfTheSheet() {
        final float[] corners = ItemRelief.of(picture(false, checks()), ItemPiece.WHOLE);
        for (int at = 0; at < corners.length; at += BakedGeometry.STRIDE) {
            assertTrue(corners[at + 3] > 0.25F && corners[at + 3] < 0.5F, "across at " + corners[at + 3]);
            assertTrue(corners[at + 4] > 0.5F && corners[at + 4] < 0.75F, "down at " + corners[at + 4]);
        }
    }

    /* A picture of a quarter of a sheet, its second across and third down. */
    private static Picture picture(final boolean cube, final BitSet solid) {
        return new Picture(SIDE, cube, solid, 0.25F, 0.5F, 0.25F / SIDE);
    }

    private static BitSet all() {
        final BitSet all = new BitSet();
        all.set(0, SIDE * SIDE);
        return all;
    }

    private static BitSet checks() {
        final BitSet checks = new BitSet();
        for (int i = 0; i < SIDE * SIDE; i++) {
            checks.set(i, (i / SIDE + i % SIDE) % 2 == 0);
        }
        return checks;
    }

    private static Vector3f place(final float[] corners, final int at) {
        return new Vector3f(corners[at], corners[at + 1], corners[at + 2]);
    }

    private static Vector3f size(final float[] corners) {
        final Vector3f low = new Vector3f(Float.MAX_VALUE);
        final Vector3f high = new Vector3f(-Float.MAX_VALUE);
        for (int at = 0; at < corners.length; at += BakedGeometry.STRIDE) {
            low.min(place(corners, at));
            high.max(place(corners, at));
        }
        return high.sub(low);
    }
}
