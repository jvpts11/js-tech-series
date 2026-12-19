/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import org.jetbrains.annotations.ApiStatus;

/**
 * How a 3D view draws, as data: the way blocks are drawn, the ground behind them, the floor and its grid, the ghosts,
 * the picking and the marks, and which helpers stand over the picture. A program gives each of its faces one, its
 * colours read from its own palette, so a drafting program's green wireframe, a light ribbon's grey ground and a
 * hologram's cyan are each a look, not a different view.
 *
 * @param style      how blocks are drawn
 * @param groundTop  the ground behind the scene, at its top; clear to leave the window's own ground
 * @param groundFoot the ground at its foot
 * @param floor      the floor's fill, alpha included; clear for none
 * @param grid       the floor's grid lines
 * @param edge       a wireframe's and a hologram's lines, and a flat look's edges
 * @param picked     the picked cells' outline and wash
 * @param ghostAlpha how much of a ghost shows, from 0 to 1
 * @param wrong      the wash over a wrong block, and the outline of a place that must stay empty
 * @param text       labels and the helpers' words
 * @param axes       whether the axes stand in the lower left
 * @param viewCube   whether the cube of named views stands in the upper right
 * @param ticks      whether corner ticks frame the picture
 */
@ApiStatus.Experimental
public record ViewportLook(Style style, int groundTop, int groundFoot, int floor, int grid, int edge, int picked,
                           float ghostAlpha, int wrong, int text, boolean axes, boolean viewCube, boolean ticks) {

    /** The look a view takes when its program gives none: blocks as they are, on a dark ground, with the axes. */
    public static ViewportLook standard() {
        final ViewportPalette.Colours c = ViewportPalette.get();
        return new ViewportLook(Style.TEXTURED, c.groundTop(), c.groundFoot(), c.floor(), c.grid(), c.edge(),
                c.picked(), 0.35F, c.wrong(), c.text(), true, false, false);
    }

    /** The same look drawing its blocks another way. */
    public ViewportLook drawing(final Style other) {
        return new ViewportLook(other, this.groundTop, this.groundFoot, this.floor, this.grid, this.edge, this.picked,
                this.ghostAlpha, this.wrong, this.text, this.axes, this.viewCube, this.ticks);
    }

    /** The same look with the helpers it shows changed. */
    public ViewportLook helpers(final boolean withAxes, final boolean withCube, final boolean withTicks) {
        return new ViewportLook(this.style, this.groundTop, this.groundFoot, this.floor, this.grid, this.edge,
                this.picked, this.ghostAlpha, this.wrong, this.text, withAxes, withCube, withTicks);
    }

    /** How a view draws its blocks. */
    public enum Style {
        /* As the game draws them, textured and shaded. */
        TEXTURED,
        /* Each face one flat colour, the block's own, shaded by the way it looks. */
        FLAT,
        /* Only their edges, the hidden ones removed, as an early drafting program drew. */
        WIRE,
        /* In the hologram's cast, see-through, every third row of light left open. */
        HOLOGRAM
    }
}
