/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import dev.jstech.core.JsCore;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/** The colours a 3D view takes when its program gives none, and those of its helpers (the view cube, the axes). */
@PaletteHolder
final class ViewportPalette {

    static final Palette<Colours> PALETTE = Palettes.declare(JsCore.MODID, "gui/viewport",
            new Colours(0xFF2B323B, 0xFF181C22, 0xFF1E242C, 0xFF3A4654, 0xFF7CE08A, 0xFF39D6C4, 0xFFEF6A5A,
                    0xFFCDD6E2, 0xFFD8DEE6, 0xFF2A313A, 0xFFE05A4A, 0xFF5FD06A, 0xFF4A8EE8));

    private ViewportPalette() {
    }

    /** The colours as the loaded palette has them now. */
    static Colours get() {
        return PALETTE.get();
    }

    /**
     * A view's colours.
     *
     * @param groundTop  the ground behind the scene, at its top
     * @param groundFoot the ground at its foot
     * @param floor      the floor's fill
     * @param grid       the floor's grid
     * @param edge       lines of a wireframe
     * @param picked     the picking
     * @param wrong      the wrong marks
     * @param text       words
     * @param cubeFace   the view cube's face
     * @param cubeInk    the words on the view cube
     * @param axisX      the axis across
     * @param axisY      the axis up
     * @param axisZ      the axis in depth
     */
    record Colours(int groundTop, int groundFoot, int floor, int grid, int edge, int picked, int wrong, int text,
                   int cubeFace, int cubeInk, int axisX, int axisY, int axisZ) {
    }
}
