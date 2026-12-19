/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.gui.viewport;

import org.jetbrains.annotations.ApiStatus;

/**
 * A line of sight into a 3D view: where it starts, in blocks, and the way it goes, of length one.
 *
 * @param x  where it starts
 * @param y  its start's height
 * @param z  its start's depth
 * @param dx the way it goes across
 * @param dy the way it goes up
 * @param dz the way it goes in depth
 */
@ApiStatus.Experimental
public record Ray(double x, double y, double z, double dx, double dy, double dz) {

    /** The point {@code t} blocks along it, across. */
    public double xAt(final double t) {
        return this.x + this.dx * t;
    }

    /** The point's height {@code t} blocks along it. */
    public double yAt(final double t) {
        return this.y + this.dy * t;
    }

    /** The point's depth {@code t} blocks along it. */
    public double zAt(final double t) {
        return this.z + this.dz * t;
    }
}
