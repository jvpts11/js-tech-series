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
 * The cell a line of sight met in a 3D view and the face it came in through. A cell of the floor under the drawing is
 * met too, as the cell just below the floor, met on its top, so the cell next to any hit is where a new block goes.
 *
 * @param x     the cell met
 * @param y     its height
 * @param z     its depth
 * @param face  the face the line came in through
 * @param t     how far along the line, in blocks
 * @param floor whether it is the floor, with nothing in the cell
 */
@ApiStatus.Experimental
public record CellHit(int x, int y, int z, CellFace face, double t, boolean floor) {

    /** The cell beyond the face met: where a block drawn on it goes. */
    public int nextX() {
        return this.x + this.face.stepX();
    }

    public int nextY() {
        return this.y + this.face.stepY();
    }

    public int nextZ() {
        return this.z + this.face.stepZ();
    }
}
