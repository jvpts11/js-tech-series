/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HoloPlaneTest {

    private static final double FOOT = 0.625;
    private static final double[] NORTH = {0, 0, -1};
    private static final double[] EAST = {1, 0, 0};

    @Test
    void hit_meetsThePictureStraightAhead() {
        assertEquals(3.0, HoloPlane.hit(new double[]{0, 1, 3}, NORTH, false, 1, FOOT), 1.0E-9);
        assertEquals(2.0, HoloPlane.hit(new double[]{-2, 1, 0}, EAST, true, 1, FOOT), 1.0E-9);
    }

    @Test
    void hit_missesPastTheSidesUnlessThePictureIsWide() {
        final double[] aside = {1.2, 1, 3};
        assertEquals(HoloPlane.MISSED, HoloPlane.hit(aside, NORTH, false, 1, FOOT));
        assertEquals(3.0, HoloPlane.hit(aside, NORTH, false, 3, FOOT), 1.0E-9);
    }

    @Test
    void hit_missesUnderTheFootAndOverTheTop() {
        assertEquals(HoloPlane.MISSED, HoloPlane.hit(new double[]{0, 0.5, 3}, NORTH, false, 1, FOOT));
        assertEquals(HoloPlane.MISSED, HoloPlane.hit(new double[]{0, 1.5, 3}, NORTH, false, 1, FOOT));
    }

    @Test
    void hit_missesBehindAndAlongThePicture() {
        assertEquals(HoloPlane.MISSED, HoloPlane.hit(new double[]{0, 1, -3}, NORTH, false, 1, FOOT));
        assertEquals(HoloPlane.MISSED, HoloPlane.hit(new double[]{-3, 1, 0.1}, EAST, false, 1, FOOT));
    }
}
