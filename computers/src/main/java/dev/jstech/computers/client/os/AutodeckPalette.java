/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.autodeck.AutodeckFace;
import dev.jstech.core.client.gui.viewport.ViewportLook;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/** AutodeckCAD's colours in each face, and the look its 3D view takes in each. */
@PaletteHolder
final class AutodeckPalette {

    static final Palette<Colours> LEGACY = Palettes.declare(JsComputers.MODID, "app/autodeck_2002",
            new Colours(0xFFECE9D8, 0xFFF4F2E8, 0xFFACA899, 0xFF000000, 0xFF6F6B5E, 0xFF316AC5, 0xFFC1D2EE,
                    0xFFFFFFFF, 0xFF2E8B3A, 0xFFC03424, 0xFF000000, 0xFF000000, 0x00000000, 0x00000000, 0xFFFFFFFF,
                    0xFFFFFFFF, 0xFFFFFFFF, 0xFFB86E00));
    static final Palette<Colours> TRANSITION = Palettes.declare(JsComputers.MODID, "app/autodeck_2010",
            new Colours(0xFFF0F2F5, 0xFFE2E7EE, 0xFFB5BECB, 0xFF1C2128, 0xFF5A6472, 0xFF2F6FD0, 0xFFC9DAF1,
                    0xFFFFFFFF, 0xFF2E9A44, 0xFFD2402F, 0xFF6F8197, 0xFF2E3A4A, 0xFF2A323C, 0xFF46505E, 0xFF39D6C4,
                    0xFFD8202A, 0xFFFFFFFF, 0xFFB86E00));
    static final Palette<Colours> STANDARD = Palettes.declare(JsComputers.MODID, "app/autodeck_ribbon",
            new Colours(0xFF2A3038, 0xFF323A44, 0xFF46505D, 0xFFD6DCE4, 0xFF8C97A6, 0xFF2D8FD8, 0xFF2E4A62,
                    0xFF20262D, 0xFF5FD06A, 0xFFEF6A5A, 0xFF3B4450, 0xFF1E242B, 0xFF2A313A, 0xFF46515F, 0xFF39D6C4,
                    0xFFB0303A, 0xFFFFFFFF, 0xFFF0B23A));
    static final Palette<Colours> ADVANCED = Palettes.declare(JsComputers.MODID, "app/autodeck_flat",
            new Colours(0xFF1F2632, 0xFF263040, 0xFF384558, 0xFFD3DCE8, 0xFF8796AB, 0xFF3A8EE6, 0xFF2C4560,
                    0xFF1A202A, 0xFF5FD06A, 0xFFEF6A5A, 0xFF27303E, 0xFF27303E, 0xFF2A333F, 0xFF46525F, 0xFF39D6C4,
                    0xFFB0303A, 0xFFFFFFFF, 0xFFF0B23A));
    static final Palette<Colours> EXA = Palettes.declare(JsComputers.MODID, "app/autodeck_exa",
            new Colours(0xFF0E1622, 0xFF131D2B, 0xFF223247, 0xFFD4E2F0, 0xFF7E93AD, 0xFF3FD8F0, 0xFF143247,
                    0xFF0B121C, 0xFF5FE07A, 0xFFF06A5A, 0xFF14243A, 0xFF0B1320, 0xFF263040, 0xFF3C4A5C, 0xFF3FD8F0,
                    0xFF3FD8F0, 0xFF0B121C, 0xFFF0B23A));
    static final Palette<Colours> VINTAGE = Palettes.declare(JsComputers.MODID, "app/autodeck_dos",
            new Colours(0xFF000000, 0xFF000000, 0xFF2A8F2A, 0xFF4CFF4C, 0xFF2A9F2A, 0xFF4CFF4C, 0xFF4CFF4C,
                    0xFF000000, 0xFF4CFF4C, 0xFF4CFF4C, 0xFF000000, 0xFF000000, 0x00000000, 0x22205A20, 0xFF4CFF4C,
                    0xFF4CFF4C, 0xFF000000, 0xFF4CFF4C));

    private AutodeckPalette() {
    }

    /** The colours of {@code face}. */
    static Colours of(final AutodeckFace face) {
        return switch (face) {
            case LEGACY -> LEGACY.get();
            case TRANSITION -> TRANSITION.get();
            case ADVANCED -> ADVANCED.get();
            case EXA -> EXA.get();
            default -> STANDARD.get();
        };
    }

    /** How the 3D view draws in {@code face}: 2002's flat on black, the ribbons' textured with a view cube. */
    static ViewportLook look(final AutodeckFace face) {
        final Colours c = of(face);
        final ViewportLook.Style style = face == AutodeckFace.LEGACY ? ViewportLook.Style.FLAT
                : ViewportLook.Style.TEXTURED;
        final boolean ribbon = face.ribbon();
        return new ViewportLook(style, c.viewTop(), c.viewFoot(), c.floor(), c.grid(), c.edge(), c.picked(), 0.35F,
                c.bad(), c.text(), face != AutodeckFace.EXA, ribbon, face == AutodeckFace.EXA);
    }

    /** How the Vintage's DOS screen draws its drawing: green edges, the hidden ones removed, on black. */
    static ViewportLook vintageLook() {
        final Colours c = VINTAGE.get();
        return new ViewportLook(ViewportLook.Style.WIRE, c.viewTop(), c.viewFoot(), c.floor(), c.grid(), c.text(),
                c.picked(), 0.45F, c.bad(), c.text(), true, false, false);
    }

    /**
     * A face's colours.
     *
     * @param window   the window's ground
     * @param panel    the ribbon's and panels' ground
     * @param edge     lines between parts
     * @param text     words
     * @param dim      quieter words
     * @param accent   the lit tab, a pressed tool, the request button
     * @param select   a picked row's wash
     * @param field    the command line's and a box's ground
     * @param good     what the stock covers
     * @param bad      what the stock is short of
     * @param viewTop  the 3D view's ground at its top
     * @param viewFoot the 3D view's ground at its foot
     * @param floor    the floor under the drawing
     * @param grid     the floor's grid
     * @param picked   the picked blocks
     * @param brand    the program's mark: the button with its letter, the rail's lit tool
     * @param onAccent words on the accent: a primary button's, a palette's title bar
     * @param warn     a note that warns, as the Create formats' without Create
     */
    record Colours(int window, int panel, int edge, int text, int dim, int accent, int select, int field, int good,
                   int bad, int viewTop, int viewFoot, int floor, int grid, int picked, int brand, int onAccent,
                   int warn) {
    }
}
