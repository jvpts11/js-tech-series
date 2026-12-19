/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import org.jetbrains.annotations.ApiStatus;

/** How a cell of a 3D view shows its block. */
@ApiStatus.Experimental
public enum CellLook {
    /* The block as it is. */
    NORMAL,
    /* Pale and see-through: a layer under the one worked on, a block yet to be built. */
    GHOST,
    /* A block a guide wants that is not there: a ghost, a little brighter. */
    MISSING,
    /* A block that stands where another is wanted: washed red. */
    WRONG,
    /* A place that must stay empty, with something in it: outlined red. */
    MUST_BE_EMPTY,
    /* A place not known yet, as a survey still imaging it: hatched. */
    UNKNOWN
}
