/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/** The colours of a Holographic Monitor's volumes: the cast, an alert, the pulses, the names, a faint case. */
@PaletteHolder
final class HoloColours {

    static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "monitor/hologram_volume",
            new Colours(0x993FD6F0, 0xAAF0B23A, 0xFFFFFFFF, 0xFFBFF4FF, 0x463FD6F0));

    private HoloColours() {
    }

    static int cast() {
        return PALETTE.get().cast();
    }

    static int alert() {
        return PALETTE.get().alert();
    }

    static int pulse() {
        return PALETTE.get().pulse();
    }

    static int ink() {
        return PALETTE.get().ink();
    }

    static int faint() {
        return PALETTE.get().faint();
    }

    /**
     * The volume's colours.
     *
     * @param cast  the machines, the parts and the cables
     * @param alert a machine busy or down
     * @param pulse the pulses running along the cables
     * @param ink   the names
     * @param faint a machine's case when its parts are drawn out
     */
    record Colours(int cast, int alert, int pulse, int ink, int faint) {
    }
}
