/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.light;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LightFieldTest {

    private static final int RED = 0xFF0000;
    private static final int BLUE = 0x0000FF;

    @Test
    void at_fallsInACircleAndEndsBeforeTheGamesOwn() {
        assertEquals(1, LightFall.at(0, 15), 1e-9);
        assertTrue(LightFall.at(3, 15) > LightFall.at(6, 15) && LightFall.at(6, 15) > LightFall.at(12, 15));
        assertEquals(0, LightFall.at(LightFall.reach(15), 15));
        assertTrue(LightFall.at(13, 15) > 0, "it reaches thirteen blocks and a little");
        assertTrue(LightFall.at(4, 7) < LightFall.at(4, 15), "a dimmer lamp is darker as far off");
        assertTrue(LightFall.eased(1) < LightFall.eased(3) && LightFall.eased(40) <= 1, "many lamps never burn white");
    }

    @Test
    void share_isTheSameAsFarOffInEveryDirection() {
        final LightFlood flood = LightFlood.spread(0, 0, 0, 15, RED, open());
        assertEquals(flood.share(5, 0, 0), flood.share(3, 4, 0), 0.01);
        assertEquals(flood.share(9, 0, 0), flood.share(6, 6, 3), 0.01);
        assertEquals(LightFall.at(5, 15), flood.share(5, 0, 0), 0.01);
        assertTrue(flood.share(7, 7, 7) > 0 && flood.level(7, 7, 7) == 0,
                "twelve blocks off across a corner it still lights, where the game's own has given up");
    }

    @Test
    void share_isLessRoundAWall() {
        final LightFlood walled = LightFlood.spread(0, 0, 0, 15, RED, new LightFlood.IPassage() {
            @Override
            public int dims(final int x, final int y, final int z) {
                return x == 2 && Math.abs(y) < 5 && Math.abs(z) < 5 ? LightFlood.OPAQUE : 0;
            }

            @Override
            public int tint(final int x, final int y, final int z) {
                return LightMath.WHITE;
            }
        });
        final LightFlood open = LightFlood.spread(0, 0, 0, 15, RED, open());
        assertEquals(0, walled.share(2, 0, 0), "nothing inside the wall");
        assertTrue(walled.share(3, 0, 0) > 0 && walled.share(3, 0, 0) < open.share(3, 0, 0) / 4,
                "behind it only what came round");
        assertEquals(open.share(-3, 0, 0), walled.share(-3, 0, 0), 1e-9);
    }

    @Test
    void add_sumsLightAndRemoveTakesItBackToTheLastPart() {
        final LightField field = new LightField();
        final LightFlood red = LightFlood.spread(4, 4, 4, 15, RED, open());
        final LightFlood blue = LightFlood.spread(8, 4, 4, 14, BLUE, open());
        field.add(red, 1, true, at -> { });
        final long alone = field.sum(6, 4, 4);
        assertEquals(13, field.known(6, 4, 4));
        field.add(blue, 0.5, true, at -> { });
        final long both = field.sum(6, 4, 4);
        assertTrue(LightField.blue(both) > LightField.blue(alone) && LightField.red(both) >= LightField.red(alone));
        field.remove(blue, 0.5, true, at -> { });
        assertEquals(alone, field.sum(6, 4, 4));
        assertEquals(13, field.known(6, 4, 4));
        field.remove(red, 1, true, at -> { });
        assertTrue(field.dark(), "nothing is kept where no light falls");
        assertNull(field.volume(LightField.volumeAt(0, 0, 0)));
    }

    @Test
    void add_leavesTheGamesLevelAloneForAFaintLight() {
        final LightField field = new LightField();
        field.add(LightFlood.spread(4, 4, 4, 6, BLUE, open()), 0.2, false, at -> { });
        assertTrue(LightField.blue(field.sum(5, 4, 4)) > 0);
        assertEquals(0, field.known(5, 4, 4));
    }

    @Test
    void add_tellsTheVolumesThatLookIntoWhatItLights() {
        final LightField field = new LightField();
        final Set<Long> touched = new HashSet<>();
        // A small lamp by the corner of its volume lights the next one along x, and is looked into across y and z.
        field.add(LightFlood.spread(15, 1, 8, 3, RED, open()), 1, true, touched::add);
        assertTrue(touched.contains(LightField.volumeAt(0, 0, 0)) && touched.contains(LightField.volumeAt(1, 0, 0)));
        assertTrue(touched.contains(LightField.volumeAt(0, -1, 0)));
        assertFalse(touched.contains(LightField.volumeAt(0, 0, 1)));
        assertNotNull(field.volume(LightField.volumeAt(1, 0, 0)));
    }

    private static LightFlood.IPassage open() {
        return new LightFlood.IPassage() {
            @Override
            public int dims(final int x, final int y, final int z) {
                return 0;
            }

            @Override
            public int tint(final int x, final int y, final int z) {
                return LightMath.WHITE;
            }
        };
    }
}
