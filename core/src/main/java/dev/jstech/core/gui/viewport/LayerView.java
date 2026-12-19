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
 * Which heights of a 3D view's scene are shown, and how: the layer being worked on, the layers over it hidden when
 * asked, the ones under it shown as ghosts when asked, and a band of heights outside which nothing shows (a seismic
 * slice, say). A drawing program's "Hide above" and "Ghost below", and the projector's "the chosen layer whole, the
 * ones below as ghosts", are each one of these.
 *
 * @param layer      the height being worked on
 * @param hideAbove  whether the heights over it are hidden
 * @param ghostBelow whether the heights under it are shown as ghosts
 * @param bandLow    the lowest height shown at all
 * @param bandHigh   the highest height shown at all
 */
@ApiStatus.Experimental
public record LayerView(int layer, boolean hideAbove, boolean ghostBelow, int bandLow, int bandHigh) {

    /** Every height shown whole. */
    public static final LayerView ALL = new LayerView(0, false, false, Integer.MIN_VALUE, Integer.MAX_VALUE);

    /** The layer {@code layer} worked on, every height shown, as hiding and ghosting are then set. */
    public static LayerView at(final int layer, final boolean hideAbove, final boolean ghostBelow) {
        return new LayerView(layer, hideAbove, ghostBelow, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    /** How a cell at height {@code y} shows. */
    public Show show(final int y) {
        if (y < this.bandLow || y > this.bandHigh || (this.hideAbove && y > this.layer)) {
            return Show.HIDDEN;
        }
        return this.ghostBelow && y < this.layer ? Show.GHOST : Show.WHOLE;
    }

    /** The same, working on another layer. */
    public LayerView onLayer(final int other) {
        return new LayerView(other, this.hideAbove, this.ghostBelow, this.bandLow, this.bandHigh);
    }

    /** How a height shows. */
    public enum Show {
        WHOLE,
        GHOST,
        HIDDEN
    }
}
