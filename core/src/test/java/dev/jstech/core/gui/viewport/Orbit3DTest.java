/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.gui.viewport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

class Orbit3DTest {

    private static final double CLOSE = 1.0E-3;

    @Test
    void eye_standsSouthOfItsPointFromTheFront() {
        final Orbit3D camera = new Orbit3D(0, 0, 0, 0, 0, 10, 50);
        final Vector3f eye = camera.eye();
        assertEquals(0.0, eye.x, CLOSE);
        assertEquals(0.0, eye.y, CLOSE);
        assertEquals(10.0, eye.z, CLOSE);
    }

    @Test
    void orbit_keepsTheTurnWithinOneRoundAndTheTiltShortOfStraightUp() {
        final Orbit3D camera = new Orbit3D(0, 0, 0, 10, 0, 10, 50);
        camera.orbit(100, 10_000);
        assertTrue(camera.yaw() >= 0 && camera.yaw() < 360);
        assertEquals(Orbit3D.STEEPEST, camera.pitch(), CLOSE);
    }

    @Test
    void zoom_staysBetweenTheNearestAndTheFurthest() {
        final Orbit3D camera = new Orbit3D(0, 0, 0, 0, 0, 10, 50);
        camera.zoom(1000);
        assertEquals(Orbit3D.NEAREST, camera.distance(), CLOSE);
        camera.zoom(-1000);
        assertEquals(Orbit3D.FURTHEST, camera.distance(), CLOSE);
    }

    @Test
    void fit_showsEveryCornerOfTheBoxInTheView() {
        final Orbit3D camera = new Orbit3D(0, 0, 0, 215, 30, 100, 50);
        camera.fit(0, 0, 0, 9, 6, 7, 1.5);
        for (final double[] corner : new double[][] {{0, 0, 0}, {9, 0, 0}, {0, 6, 7}, {9, 6, 7}}) {
            final Vector3f at = camera.project(corner[0], corner[1], corner[2], 300, 200);
            assertTrue(at.x >= 0 && at.x <= 300 && at.y >= 0 && at.y <= 200, "corner off the view: " + at);
        }
    }

    @Test
    void ray_throughTheMiddleOfTheViewPassesThroughItsPoint() {
        final Orbit3D camera = new Orbit3D(4, 2, 3, 215, 30, 21, 50);
        final Ray ray = camera.ray(150, 100, 300, 200);
        final double t = Math.sqrt(Math.pow(4 - ray.x(), 2) + Math.pow(2 - ray.y(), 2) + Math.pow(3 - ray.z(), 2));
        assertEquals(4.0, ray.xAt(t), 1.0E-2);
        assertEquals(2.0, ray.yAt(t), 1.0E-2);
        assertEquals(3.0, ray.zAt(t), 1.0E-2);
    }

    @Test
    void ray_seenStraightOnRunsTheSameWayFromEveryPixel() {
        final Orbit3D camera = new Orbit3D(0, 0, 0, 30, 20, 15, 0);
        final Ray a = camera.ray(10, 10, 300, 200);
        final Ray b = camera.ray(290, 190, 300, 200);
        assertEquals(a.dx(), b.dx(), CLOSE);
        assertEquals(a.dy(), b.dy(), CLOSE);
        assertEquals(a.dz(), b.dz(), CLOSE);
    }

    @Test
    void project_putsItsPointInTheMiddleOfTheView() {
        final Orbit3D camera = new Orbit3D(1, 2, 3, 120, 25, 12, 50);
        final Vector3f at = camera.project(1, 2, 3, 400, 300);
        assertEquals(200.0, at.x, 0.5);
        assertEquals(150.0, at.y, 0.5);
    }

    @Test
    void nearestSide_saysTheSideItStandsAt() {
        final Orbit3D camera = new Orbit3D(0, 0, 0, 0, 10, 10, 50);
        assertEquals(Orbit3D.Preset.FRONT, camera.nearestSide());
        camera.preset(Orbit3D.Preset.RIGHT);
        assertEquals(Orbit3D.Preset.RIGHT, camera.nearestSide());
        camera.preset(Orbit3D.Preset.TOP);
        assertEquals(Orbit3D.Preset.TOP, camera.nearestSide());
    }

    @Test
    void reset_goesBackToWhereItBegan() {
        final Orbit3D camera = new Orbit3D(1, 1, 1, 40, 20, 12, 50);
        camera.orbit(30, 30);
        camera.pan(10, 10, 200);
        camera.zoom(3);
        camera.reset();
        assertEquals(new Orbit3D.State(1, 1, 1, 40, 20, 12, 50), camera.state());
    }
}
