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
import java.util.Map;

/** The little coloured tiles quinceOS lists its settings by and Droidix's lit ones, and the mark on each. */
@PaletteHolder
final class QuinceTiles {

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/quince_tiles",
            new Colours(0xFF0A84FF, 0xFF30B04A, 0xFFFF375F, 0xFF8E8E93, 0xFF1D1D1F, 0xFF5E5CE6, 0xFF5AC8FA));
    private static final Palette<Lights> LIGHTS = Palettes.declare(JsComputers.MODID, "app/droidix_settings",
            new Lights(0xFF4FD8C0, 0xFF5AA8F0, 0xFFE89A5A, 0xFFE05A8A, 0xFF9A7AF0));
    private static final String[] OTHER = {".XX.", "XXXX", "XXXX", ".XX."};
    private static final Map<String, String[]> MARKS = Map.of(
            "network", new String[] {".XXXXX.", ".X...X.", ".XXXXX.", "...X...", "XXXXXXX"},
            "address", new String[] {".XXX.", "X...X", "X...X", ".XXX.", "..X.."},
            "share", new String[] {".X...X.", "XXX.XXX", ".X...X."},
            "sound", new String[] {"..X.X.", "XXX..X", "XXX..X", "..X.X."},
            "system", new String[] {".X.X.X.", "..XXX..", "XX...XX", "..XXX..", ".X.X.X."},
            "look", new String[] {".XXX.", "XX..X", "XX..X", ".XXX."},
            "display", new String[] {"XXXXXXX", "X.....X", "XXXXXXX", "..XXX.."},
            "programs", new String[] {"..X..", "..X..", ".XXX.", "..X.."},
            "disks", new String[] {"XXXXXXX", "X...X.X", "XXXXXXX"},
            "users", new String[] {".XX.", ".XX.", "....", "XXXX"});

    private QuinceTiles() {
    }

    /** The colour of the tile of an entry of the list. */
    static int of(final String entry) {
        final Colours c = PALETTE.get();
        return switch (entry) {
            case "sharing" -> c.green();
            case "sound" -> c.red();
            case "system", "disks" -> c.grey();
            case "look" -> c.black();
            case "display" -> c.violet();
            case "users" -> c.sky();
            default -> c.blue();
        };
    }

    /** The light Droidix marks an entry of its list in. */
    static int light(final String entry) {
        final Lights c = LIGHTS.get();
        return switch (entry) {
            case "devices" -> c.blue();
            case "programs" -> c.orange();
            case "sound" -> c.rose();
            case "display" -> c.violet();
            default -> c.teal();
        };
    }

    static String[] mark(final String icon) {
        return MARKS.getOrDefault(icon, OTHER);
    }

    /** Droidix's lights. */
    private record Lights(int teal, int blue, int orange, int rose, int violet) {
    }

    /** The tiles' colours. */
    private record Colours(int blue, int green, int red, int grey, int black, int violet, int sky) {
    }
}
