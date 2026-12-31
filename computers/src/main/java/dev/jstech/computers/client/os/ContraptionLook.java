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

/** The Contraption Manager's own colours over its system's: a signal's fire, a shaft's violet and each marker's. */
@PaletteHolder
final class ContraptionLook {

    static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/contraption_manager",
            new Colours(0xFF2F9E4F, 0xFF8A94A0, 0xFFD08A2A, 0xFF5A0A08, 0xFFFF4A2A, 0xFF8A5AD0, 0xFFB3261E, 0xFFFBE9E7,
                    0xFFD8A09A, 0xFF1A2230, 0xFF34465E, 0x70000000, 0xFFFFFFFF, 0xFF0067C0, 0xFFC0502A, 0xFF8A5AD0,
                    0xFFA0721A));
    /** The signs of what sort of thing each is. */
    static final String[] SHIP = {".XXXXX.", "XXXXXXX", ".XXXXX.", "..X.X..", ".XXXXX."};
    static final String[] TRAIN = {"XXXXXXX", "X.X.X.X", "XXXXXXX", ".X...X."};
    static final String[] CRANE = {"XXXXXXX", "...X...", "...X...", "..XXX.."};
    static final String[] DRILL = {"XXXXX", "XXXXX", ".XXX.", "..X.."};
    static final String[] CART = {"X.....X", "XXXXXXX", ".XXXXX.", ".X...X."};
    static final String[] BOX = {"XXXXX", "X...X", "X...X", "XXXXX"};

    /**
     * @param going    lit beside one that moves, {@code still} one that stands and {@code waiting} one that waits
     * @param cold     a signal of nothing, and {@code hot} the strongest
     * @param stop     the words of Stop all, on {@code stopGround} edged in {@code stopEdge}
     * @param skyTop   the ground behind the contraption, down to {@code skyFoot}
     * @param computer the markers, by what they are on
     */
    record Colours(int going, int still, int waiting, int cold, int hot, int shaft, int stop, int stopGround,
                   int stopEdge, int skyTop, int skyFoot, int shade, int onDark, int computer, int signal, int rotation,
                   int hold) {
    }

    private ContraptionLook() {
    }

    static String[] sign(final String shape) {
        return switch (shape) {
            case "ship" -> SHIP;
            case "train" -> TRAIN;
            case "lift" -> CRANE;
            case "turning" -> DRILL;
            case "cart" -> CART;
            default -> BOX;
        };
    }
}
