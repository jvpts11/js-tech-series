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

/** Nerdbench's own colours, the same on every system: white pages by a dark side, and an orange of its own. */
@PaletteHolder
final class NerdLook {

    static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/nerdbench",
            new Colours(0xFFFFFFFF, 0xFF1C2230, 0xFF687084, 0xFFDDE2EA, 0xFFF6F7FA, 0xFFE8622A, 0xFFFFFFFF, 0xFF1C2230,
                    0xFF2C3448, 0xFFFFFFFF, 0xFFAEB6C8, 0xFF8A94AA, 0xFFB8C0CE, 0xFFFDEEE6, 0xFF2F9E4F, 0xFFEEF8F0,
                    0xFFD08A1A, 0xFFB06A10, 0xFFFDF5E6, 0xFFB3261E, 0xFFFBE9E7, 0xFF2A7AD0, 0xFFD8402C, 0xFFE6EAF0));

    /**
     * @param page     the ground of its pages, {@code soft} that of a card on them
     * @param onAccent the words on the accent
     * @param side     the dark side, {@code picked} the page chosen in it
     * @param sideInk  the chosen page's name, {@code sideWord} the others', {@code sideDim} the machine's parts
     * @param own      the bars of the machine at its own settings
     * @param mine     the ground of the player's own place on the list
     * @param good     what held, on {@code goodGround}; {@code weak} what slipped, its words in {@code weakInk} on
     *                 {@code weakGround}; {@code bad} what fell, on {@code badGround}
     * @param clock    the clock's graph, and {@code heat} the temperature's; the power's is {@code weak}
     */
    record Colours(int page, int ink, int dim, int line, int soft, int accent, int onAccent, int side, int picked,
                   int sideInk, int sideWord, int sideDim, int own, int mine, int good, int goodGround, int weak,
                   int weakInk, int weakGround, int bad, int badGround, int clock, int heat, int grid) {
    }

    private NerdLook() {
    }
}
