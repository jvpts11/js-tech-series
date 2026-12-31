/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

/** Where a line of sight meets a Holographic Monitor's picture, which stands upright over the middle of its plinth. */
public final class HoloPlane {

    /** What {@link #hit} answers for a line that misses the picture. */
    public static final double MISSED = -1.0;
    private static final double TALL_PER_WIDE = (double) MonitorGlass.HEIGHT / MonitorGlass.WIDTH;
    private static final double ALONG_IT = 1.0E-6;

    private HoloPlane() {
    }

    /**
     * How far along a line of sight the picture is met, or {@link #MISSED}.
     *
     * @param eye    where the line begins, from the middle of the plinth's foot: across, up and along
     * @param look   the way it goes, one block long
     * @param acrossZ whether the picture runs along the third coordinate, as one facing east or west does
     * @param width  how many blocks wide the picture is
     * @param foot   how high over the plinth's foot the picture begins
     */
    public static double hit(final double[] eye, final double[] look, final boolean acrossZ, final int width,
                             final double foot) {
        final int through = acrossZ ? 0 : 2;
        final int across = acrossZ ? 2 : 0;
        if (Math.abs(look[through]) < ALONG_IT) {
            return MISSED;
        }
        final double away = -eye[through] / look[through];
        final double aside = eye[across] + away * look[across];
        final double up = eye[1] + away * look[1];
        return away >= 0 && Math.abs(aside) <= width / 2.0 && up >= foot && up <= foot + width * TALL_PER_WIDE
                ? away : MISSED;
    }
}
