/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model.kit;

import dev.jstech.core.model.BakedGeometry;
import org.jetbrains.annotations.ApiStatus;

/**
 * How the Core's models reached the graphics card in the last frame, besides those drawn many at once
 * ({@link KitInstancing}): from shapes kept there, posed there, handed over many corners at once, or corner by corner,
 * which is slow and is what a frame of a big factory must have next to none of. For tests, benches and whoever looks
 * for what a frame spends its time on.
 */
@ApiStatus.Experimental
public final class KitTally {

    private static final int CORNERS_A_FACE = 4;

    private static long frame = -1;
    private static int kept;
    private static int posed;
    private static int inBulk;
    private static int oneByOne;
    private static int keptLast;
    private static int posedLast;
    private static int inBulkLast;
    private static int oneByOneLast;

    private KitTally() {
    }

    /** How many things were drawn, or their still halves were, from the shapes kept on the graphics card. */
    public static int keptLastFrame() {
        turn();
        return keptLast;
    }

    /** How many faces were handed over many at once. */
    public static int facesInBulkLastFrame() {
        turn();
        return inBulkLast;
    }

    /** How many faces were handed over corner by corner. */
    public static int facesOneByOneLastFrame() {
        turn();
        return oneByOneLast;
    }

    /** How many things were posed and drawn on the graphics card, counted each time the pack drew them. */
    public static int posedLastFrame() {
        turn();
        return posedLast;
    }

    static void kept() {
        turn();
        kept++;
    }

    static void posed() {
        turn();
        posed++;
    }

    /* {@code count} numbers of corners handed over, many at once or one by one. */
    static void handed(final int count, final boolean bulk) {
        turn();
        final int faces = count / BakedGeometry.STRIDE / CORNERS_A_FACE;
        if (bulk) {
            inBulk += faces;
        } else {
            oneByOne += faces;
        }
    }

    private static void turn() {
        final long now = KitClock.frame();
        if (now == frame) {
            return;
        }
        // A frame nothing was drawn in between leaves nothing to tell of.
        final boolean next = now == frame + 1;
        keptLast = next ? kept : 0;
        posedLast = next ? posed : 0;
        inBulkLast = next ? inBulk : 0;
        oneByOneLast = next ? oneByOne : 0;
        kept = 0;
        posed = 0;
        inBulk = 0;
        oneByOne = 0;
        frame = now;
    }
}
