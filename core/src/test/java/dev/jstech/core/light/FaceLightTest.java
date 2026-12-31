/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.light;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FaceLightTest {

    private static final int RED = 0xFF2010;
    private static final int BLUE = 0x2040FF;
    private static final LightCurve NIGHT = new LightCurve(0.5, 0, false, 0.25);
    private static final LightCurve DAY = new LightCurve(0.5, 0, false, 1);

    @Test
    void corner_isLeftAsTheGameDrawsItWhereNoLampLightsIt() {
        final Places places = new Places();
        places.block = 9;
        assertEquals(FaceLight.NONE, top(NIGHT, places, 0, 0));
    }

    @Test
    void corner_takesTheHueOfTheLampThatLightsIt() {
        final Places places = new Places();
        places.lamp = LightFall.given(RED, 1, 0.5);
        final long corner = top(NIGHT, places, 0, 0);
        final int colour = LightCurve.colour(corner);
        assertTrue(red(colour) > 2 * green(colour) && red(colour) > 2 * blue(colour), Integer.toHexString(colour));
        assertTrue(LightCurve.block(corner) > 0, "bright enough for its red, though the game has no light there");
    }

    @Test
    void corner_ofABlueLampIsGivenLightEnoughForItsBlue() {
        final Places places = new Places();
        places.lamp = LightFall.given(BLUE, 1, 0.3);
        final long blue = top(NIGHT, places, 0, 0);
        places.lamp = LightFall.given(RED, 1, 0.3);
        final long red = top(NIGHT, places, 0, 0);
        // The game's own light is poor in blue where it is dim, so blue asks for more of it.
        assertTrue(LightCurve.block(blue) > LightCurve.block(red));
        assertTrue(blue(LightCurve.colour(blue)) > 0xF0, Integer.toHexString(LightCurve.colour(blue)));
    }

    @Test
    void corner_isDrownedByTheOpenSkyByDay() {
        final Places places = new Places();
        places.lamp = LightFall.given(RED, 1, 0.4);
        places.sky = 15;
        final int day = LightCurve.colour(top(DAY, places, 0, 0));
        final int night = LightCurve.colour(top(NIGHT, places, 0, 0));
        assertTrue(green(day) > green(night) + 40, Integer.toHexString(day) + " by day, " + Integer.toHexString(night)
                + " by night");
        assertTrue(green(day) > 0xE0, "hardly a tint is left at noon: " + Integer.toHexString(day));
    }

    @Test
    void corner_keepsTheLightOfLampsItKnowsNothingOf() {
        final Places places = new Places();
        places.lamp = LightFall.given(RED, 1, 0.02);
        places.block = 12;
        final int beside = LightCurve.colour(top(NIGHT, places, 0, 0));
        assertTrue(green(beside) > 0xE0, "another mod's lamp lights it as before: " + Integer.toHexString(beside));
        places.known = 12;
        final int own = LightCurve.colour(top(NIGHT, places, 0, 0));
        assertTrue(red(own) < 0xC0, "and one the Core knows is dimmed to what it gives: " + Integer.toHexString(own));
    }

    @Test
    void corner_isDarkerWhereWallsMeet() {
        final Places places = new Places();
        places.lamp = LightFall.given(RED, 1, 0.5);
        final int open = LightCurve.colour(top(NIGHT, places, 0, 0));
        places.closedX = 1;
        final int closed = LightCurve.colour(top(NIGHT, places, 1, 1));
        assertTrue(red(closed) < red(open), Integer.toHexString(closed) + " in the corner, " + Integer.toHexString(open)
                + " in the open");
    }

    @Test
    void corner_takesTheColourOfTheGlassTheSunComesThrough() {
        final Places places = new Places();
        places.sky = 14;
        places.glass = 0x80FF80;
        final int colour = LightCurve.colour(top(DAY, places, 0, 0));
        assertTrue(green(colour) > red(colour) + 40, Integer.toHexString(colour));
    }

    @Test
    void of_lightsEachSideOfAThingByWhatIsBeforeIt() {
        final double[][] lamps = new double[LightCube.SIDES][LightCurve.CHANNELS];
        final float[] read = new float[LightCurve.CHANNELS];
        NIGHT.lamps(LightFall.given(RED, 1, 0.5), read, 0);
        for (int channel = 0; channel < LightCurve.CHANNELS; channel++) {
            lamps[LightCube.side(1, 0, 0)][channel] = read[channel];
        }
        NIGHT.lamps(LightFall.given(BLUE, 1, 0.5), read, 0);
        for (int channel = 0; channel < LightCurve.CHANNELS; channel++) {
            lamps[LightCube.side(-1, 0, 0)][channel] = read[channel];
        }
        final LightCube cube = LightCube.of(NIGHT, lamps, new double[LightCube.SIDES], new double[LightCube.SIDES],
                0);
        final int east = cube.tinted(0xFFFFFFFF, 1, 0, 0);
        final int west = cube.tinted(0xFFFFFFFF, -1, 0, 0);
        final int up = cube.tinted(0xFFFFFFFF, 0, 1, 0);
        assertTrue(red(east) > 2 * blue(east), Integer.toHexString(east));
        assertTrue(blue(west) > 2 * red(west), Integer.toHexString(west));
        assertTrue(red(up) < 0x40 && blue(up) < 0x40, "no lamp is over it: " + Integer.toHexString(up));
        assertEquals(0, cube.block() % LightCurve.PARTS, "drawn at a whole level");
        assertEquals(0xFF, east >>> 24, "as solid as it was");
    }

    /* The corner of a block's top at {@code x, z}. */
    private static long top(final LightCurve curve, final Places places, final double x, final double z) {
        return new FaceLight(curve, places).corner(x, 1, z, 0, 1, 0, true);
    }

    private static int red(final int colour) {
        return colour >> 16 & 0xFF;
    }

    private static int green(final int colour) {
        return colour >> 8 & 0xFF;
    }

    private static int blue(final int colour) {
        return colour & 0xFF;
    }

    /* The same light in every place about a block, a wall on one side where a test puts one. */
    private static final class Places implements FaceLight.IPlaces {

        private long lamp;
        private float known;
        private int block;
        private int sky;
        private int glass = LightMath.WHITE;
        private int closedX = 2;

        @Override
        public boolean closed(final int dx, final int dy, final int dz) {
            return dx == this.closedX;
        }

        @Override
        public long lamps(final int dx, final int dy, final int dz) {
            return this.lamp;
        }

        @Override
        public float known(final int dx, final int dy, final int dz) {
            return this.known;
        }

        @Override
        public int block(final int dx, final int dy, final int dz) {
            return this.block;
        }

        @Override
        public int sky(final int dx, final int dy, final int dz) {
            return this.sky;
        }

        @Override
        public int glass(final int dx, final int dy, final int dz) {
            return this.glass;
        }
    }
}
