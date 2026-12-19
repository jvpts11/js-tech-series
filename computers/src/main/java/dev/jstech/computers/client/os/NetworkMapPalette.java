/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/** The colours of the Network Manager's Map: its dark grid, the machines' icons and rings, the traffic's dots. */
@PaletteHolder
final class NetworkMapPalette {

    static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/network_map",
            new Colours(0xFF1B2430, 0xFF26313E, 0xFF101820, 0xFFCDD6E2, 0xFF8592A3, 0xFF5FD06A, 0xFFF0B23A,
                    0xFFEF6A5A, 0xFF7D8A9C, 0xFF39D6C4, 0xFF0B1118, 0xFF3FD8F0, 0xFFFFFFFF));

    private NetworkMapPalette() {
    }

    static Colours get() {
        return PALETTE.get();
    }

    /**
     * The Map's colours.
     *
     * @param ground   the Map's ground
     * @param grid     its grid
     * @param iconFill a machine's icon's ground
     * @param ink      an icon's picture and a label
     * @param dim      a label's second line
     * @param up       a machine up, and the traffic's low dots
     * @param busy     a machine busy, and the busy dots
     * @param down     a machine down, and the full dots
     * @param off      a machine off
     * @param picked   the machine picked
     * @param minimap  the minimap's ground
     * @param holo     the hologram's cast
     * @param pulse    the pulses running along the hologram's cables
     */
    record Colours(int ground, int grid, int iconFill, int ink, int dim, int up, int busy, int down, int off,
                   int picked, int minimap, int holo, int pulse) {
    }
}
