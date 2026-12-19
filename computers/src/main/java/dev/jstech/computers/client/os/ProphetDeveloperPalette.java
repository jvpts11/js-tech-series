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

/**
 * The colours of Prophet IQL Developer beside the system's own: its blue status bar and page title, the statement's
 * blue, the green of what is open and primary, the orange of what is read only, and where a plan's steps ran (on the
 * drive green, in memory blue, on the server amber). Its pages are a light card on every desktop, so what is drawn
 * on them reads the same on all of them. Pure, so a test reads every pairing.
 */
@PaletteHolder
public final class ProphetDeveloperPalette {

    /** The studio's colours: app/prophet_developer. */
    public static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/prophet_developer",
            new Colours(0xFF2D6BB5, 0xFFFFFFFF, 0xFFFAFAFA, 0xFF1B1B1B, 0xFF6A6A6A, 0xFF2A55C8, 0xFF1E7F34,
                    0xFFB06A00, 0xFF1E7F34, 0xFF1F5FB8, 0xFFA05F00, 0xFFCFE3F5, 0xFFC8CDD4, 0xFFE9EDF2));

    private ProphetDeveloperPalette() {
    }

    /** The studio's colours as the palette file sets them. */
    public static Colours colours() {
        return PALETTE.get();
    }

    /**
     * The studio's colours.
     *
     * @param status     the status bar's ground, and the page title's edge
     * @param statusText the status bar's text
     * @param card       the pages' ground
     * @param text       the pages' text
     * @param dim        the pages' quieter words
     * @param statement  a statement written in the worksheet, and a page's title
     * @param open       a catalogue open for everything, and the primary
     * @param readOnly   a catalogue open read only
     * @param onDrive    a step that ran on the drive
     * @param inMemory   a step that ran in memory
     * @param onServer   a step that ran on the server
     * @param selected   the ground of a row picked
     * @param edge       the edges of tables and boxes
     * @param header     the ground of a table's column names
     */
    public record Colours(int status, int statusText, int card, int text, int dim, int statement, int open,
                          int readOnly, int onDrive, int inMemory, int onServer, int selected, int edge, int header) {
    }
}
