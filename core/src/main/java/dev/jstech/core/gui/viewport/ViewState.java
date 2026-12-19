/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.gui.viewport;

import java.util.Locale;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

/**
 * How a 3D view stands, kept as a short line of text: its camera and its layers. A window keeps it in its state so the
 * same view shows on a monitor in the world, and a program's file keeps it so a drawing opens as it was left.
 *
 * @param camera the camera
 * @param layers the layers shown
 */
@ApiStatus.Experimental
public record ViewState(Orbit3D.State camera, LayerView layers) {

    /* The fields of a camera and of its layers, in the order they are written. */
    private static final int CAMERA_FIELDS = 7;
    private static final int LAYER_FIELDS = 5;

    /** The line of text it is kept as: the camera's numbers, a semicolon, the layers'. */
    public String write() {
        final Orbit3D.State c = this.camera;
        return String.format(Locale.ROOT, "%.3f,%.3f,%.3f,%.2f,%.2f,%.3f,%.1f;%d,%d,%d,%d,%d", c.x(), c.y(), c.z(),
                c.yaw(), c.pitch(), c.distance(), c.fov(), this.layers.layer(), this.layers.hideAbove() ? 1 : 0,
                this.layers.ghostBelow() ? 1 : 0, this.layers.bandLow(), this.layers.bandHigh());
    }

    /** The view a line written by {@link #write()} keeps; nothing when the line is not one. */
    public static Optional<ViewState> read(final String line) {
        final String[] halves = line.trim().split(";", -1);
        if (halves.length != 2) {
            return Optional.empty();
        }
        final String[] camera = halves[0].split(",", -1);
        final String[] layers = halves[1].split(",", -1);
        if (camera.length != CAMERA_FIELDS || layers.length != LAYER_FIELDS) {
            return Optional.empty();
        }
        try {
            final double[] c = new double[CAMERA_FIELDS];
            for (int i = 0; i < CAMERA_FIELDS; i++) {
                c[i] = Double.parseDouble(camera[i]);
                if (!Double.isFinite(c[i])) {
                    return Optional.empty();
                }
            }
            final int[] l = new int[LAYER_FIELDS];
            for (int i = 0; i < LAYER_FIELDS; i++) {
                l[i] = Integer.parseInt(layers[i]);
            }
            return Optional.of(new ViewState(new Orbit3D.State(c[0], c[1], c[2], c[3], c[4], c[5], c[6]),
                    new LayerView(l[0], l[1] != 0, l[2] != 0, l[3], l[4])));
        } catch (final NumberFormatException e) {
            return Optional.empty();
        }
    }
}
