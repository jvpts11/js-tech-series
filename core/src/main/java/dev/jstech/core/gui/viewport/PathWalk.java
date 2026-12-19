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
 * Walks a path of points, three numbers each: where a thing is that has gone so far along it, starting again from its
 * first point each time it reaches the last, as a pulse running along a cable round and round.
 */
@ApiStatus.Experimental
public final class PathWalk {

    private PathWalk() {
    }

    /** The path's length, in its own units. */
    public static double length(final double[] path) {
        double length = 0.0;
        for (int i = 3; i + 2 < path.length; i += 3) {
            length += leg(path, i);
        }
        return length;
    }

    /** Where a thing is {@code along} units along the path, round and round, as three numbers. */
    public static double[] at(final double[] path, final double along) {
        if (path.length < 3) {
            return new double[3];
        }
        final double length = length(path);
        if (length <= 0.0) {
            return new double[] {path[0], path[1], path[2]};
        }
        double left = along % length;
        if (left < 0.0) {
            left += length;
        }
        for (int i = 3; i + 2 < path.length; i += 3) {
            final double leg = leg(path, i);
            if (left <= leg && leg > 0.0) {
                final double f = left / leg;
                return new double[] {path[i - 3] + (path[i] - path[i - 3]) * f,
                        path[i - 2] + (path[i + 1] - path[i - 2]) * f, path[i - 1] + (path[i + 2] - path[i - 1]) * f};
            }
            left -= leg;
        }
        final int last = path.length - 3;
        return new double[] {path[last], path[last + 1], path[last + 2]};
    }

    /* The length of the leg ending at the point that starts at {@code i}. */
    private static double leg(final double[] path, final int i) {
        final double dx = path[i] - path[i - 3];
        final double dy = path[i + 1] - path[i - 2];
        final double dz = path[i + 2] - path[i - 1];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
