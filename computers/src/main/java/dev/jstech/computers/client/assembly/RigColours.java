/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.assembly;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/**
 * The colour of each of a Mining Computer's four supplies, which its cables, the cards it feeds and its place wear, on
 * the rig and on its assembly screen alike.
 */
@PaletteHolder
public final class RigColours {

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "block/rig",
            new Colours(0xFFE8A020, 0xFF3A9AF0, 0xFFE04A5A, 0xFF4AC06A, 0xFF3A3E46, 0xFF2A66E8, 0xFF0C0D10, 0xFF33363C,
                    0xFF1E2024, 0xFFE2E4E8, 0xFFBFC4CC));
    /* How much of a cable's colour is left once its supply gives nothing. */
    private static final float DEAD = 0.45F;
    private static final int OPAQUE = 0xFF << 24;

    private RigColours() {
    }

    /** The colour of the supply in {@code place}, from 0; the dark one for a place that is none. */
    public static int feed(final int place) {
        final Colours c = PALETTE.get();
        return switch (place) {
            case 0 -> c.first();
            case 1 -> c.second();
            case 2 -> c.third();
            case 3 -> c.fourth();
            default -> c.dark();
        };
    }

    /** The same with the supply giving nothing. */
    public static int dead(final int place) {
        final int lit = feed(place);
        int out = OPAQUE;
        for (int shift = 0; shift <= 16; shift += 8) {
            out |= Math.round((lit >> shift & 0xFF) * DEAD) << shift;
        }
        return out;
    }

    /** What is lit for no supply: a lamp that is out, an empty place. */
    public static int dark() {
        return PALETTE.get().dark();
    }

    /** The USB cables from the board to the risers. */
    public static int usb() {
        return PALETTE.get().usb();
    }

    /** The plugs the cables end in. */
    public static int plug() {
        return PALETTE.get().plug();
    }

    /** The two shades of the wires that feed the board: dark ones, or white ones on the Exa's rig. */
    public static int[] lead(final boolean white) {
        final Colours c = PALETTE.get();
        return white ? new int[] {c.whiteWire(), c.whiteShade()} : new int[] {c.blackWire(), c.blackShade()};
    }

    private record Colours(int first, int second, int third, int fourth, int dark, int usb, int plug, int blackWire,
                           int blackShade, int whiteWire, int whiteShade) {
    }
}
