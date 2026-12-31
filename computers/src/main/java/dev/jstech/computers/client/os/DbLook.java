/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.edit.InkPalette;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/** The colours of the two database programs that look alike on no system: each keeps its own on every one. */
@PaletteHolder
final class DbLook {

    /** The Nextgre Planner Studio's: blue on paper, as the elephant's own tools are. */
    static final Palette<Colours> NEXTGRE = Palettes.declare(JsComputers.MODID, "app/nextgre_planner",
            new Colours(0xFFFFFFFF, 0xFFF8FAFB, 0xFFE9EEF2, 0xFF22303C, 0xFF5B6B79, 0xFFA0ACB6, 0xFFD2DBE3, 0xFF2A6F9E,
                    0xFFFFFFFF, 0xFFD4E6F2, 0xFF0E4668, 0xFF2F9E6F, 0xFFC0392B, 0xFFD08A2A, 0xFF2A8AD0, 0xFF8AB0C8,
                    0xFFFFF6E6, 0xFFE8C88A, 0xFF7A4A0A, 0xFF2A7AA8, 0xFF7A55C8, 0xFFC88A1A, 0xFF2A9A5A, 0xFF7A8696,
                    0xFF2A8AD0, 0xFF7A55C8, 0xFFD0453A, 0xFF4A78C8));
    /** The YourIQL Workbench's: grey panes with teal and orange. */
    static final Palette<Colours> YOURIQL = Palettes.declare(JsComputers.MODID, "app/youriql_workbench",
            new Colours(0xFFFFFFFF, 0xFFE8EDF0, 0xFFEEF2F5, 0xFF1E2A30, 0xFF5C6A72, 0xFFA0A8AE, 0xFFC8D0D6, 0xFF0A7A9A,
                    0xFFFFFFFF, 0xFFB8D4E2, 0xFF1E2A30, 0xFF3A9E4A, 0xFFC0392B, 0xFFE8862A, 0xFF2A7AA8, 0xFF5C6A72,
                    0xFFFFF6E6, 0xFFE8C88A, 0xFF7A4A0A, 0xFF0A8AA0, 0xFFE8862A, 0xFFE8862A, 0xFF4A78B8, 0xFF5C6A72,
                    0xFF4A78B8, 0xFF4A78B8, 0xFF0A7A9A, 0xFF0A7A9A));

    /** The letters of a script in each of the two. */
    static final Palette<InkPalette> NEXTGRE_INK = Palettes.declare(JsComputers.MODID, "ink/nextgre", new InkPalette(
            0xFFFFFFFF, 0xFFF4F7F9, 0xFF8A98A4, 0xFF22303C, 0xFFF6F9FB, 0xFF22303C, 0xFF1A5FB4, 0xFF22303C, 0xFF2F7A40,
            0xFFA0562A, 0xFF4E7E4E, 0xFF44525E, 0xFFA0562A, 0xFF2A6F9E));
    static final Palette<InkPalette> YOURIQL_INK = Palettes.declare(JsComputers.MODID, "ink/youriql", new InkPalette(
            0xFFFFFFFF, 0xFFF4F6F8, 0xFF8A969E, 0xFF1E2A30, 0xFFF4F9FB, 0xFF1E2A30, 0xFF0A6EA4, 0xFF1E2A30, 0xFFB0441E,
            0xFFA85A0E, 0xFF4E7E4E, 0xFF46545C, 0xFFB0441E, 0xFF0A7A9A));

    private DbLook() {
    }

    /**
     * What a database program is drawn in.
     *
     * @param page     its own ground
     * @param side     the tree's
     * @param strip    the strips of tabs and heads
     * @param faint    line numbers and what is off
     * @param accent   its own colour, and {@code onAccent} what is written on it
     * @param pick     the ground of what is chosen, and {@code onPick} the words on it
     * @param pull     what comes from a store
     * @param link     the lines between a plan's boxes, or a model's tables
     * @param note     the ground, the edge and the words of a remark
     * @param database the signs of the tree, each kind its own
     */
    record Colours(int page, int side, int strip, int ink, int dim, int faint, int line, int accent, int onAccent,
                   int pick, int onPick, int good, int bad, int warn, int pull, int link, int note, int noteLine,
                   int noteInk, int database, int engine, int folder, int table, int column, int view, int procedure,
                   int job, int role) {
    }
}
