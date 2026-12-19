/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.gui.viewport;

import org.jetbrains.annotations.ApiStatus;

/** A face of a cell of a 3D view, by the way it looks: the same six as a block's, kept free of the game's types. */
@ApiStatus.Experimental
public enum CellFace {
    DOWN(0, -1, 0),
    UP(0, 1, 0),
    NORTH(0, 0, -1),
    SOUTH(0, 0, 1),
    WEST(-1, 0, 0),
    EAST(1, 0, 0);

    private final int stepX;
    private final int stepY;
    private final int stepZ;

    CellFace(final int stepX, final int stepY, final int stepZ) {
        this.stepX = stepX;
        this.stepY = stepY;
        this.stepZ = stepZ;
    }

    /** The step to the cell beyond this face. */
    public int stepX() {
        return this.stepX;
    }

    public int stepY() {
        return this.stepY;
    }

    public int stepZ() {
        return this.stepZ;
    }
}
