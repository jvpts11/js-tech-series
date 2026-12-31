/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.SettingsOutline;
import java.util.Map;

/**
 * How a system lays a page of settings out: what a row stands on, how one of several is chosen, how a thing is turned
 * on and off, and how large the page's title is.
 *
 * @param rows  what a row stands on
 * @param pick  how one of several is chosen
 * @param flip  how a thing is turned on and off
 * @param title how large the page's title is, or 0 where the page has none of its own
 * @param head  how large a section's title is
 */
record SettingsLook(Rows rows, Pick pick, Flip flip, float title, float head) {

    /** A small letter's size, and one at its full one. */
    private static final float SMALL = 0.85F;
    private static final float WHOLE = 1.0F;
    private static final SettingsLook PLAIN = new SettingsLook(Rows.BARE, Pick.ROUND, Flip.TICK, WHOLE, SMALL);
    private static final SettingsLook SHEET = new SettingsLook(Rows.BARE, Pick.ROUND, Flip.TICK, 0, SMALL);
    private static final Map<SettingsOutline, SettingsLook> LOOKS = Map.ofEntries(
            Map.entry(SettingsOutline.FRAMES_95, SHEET),
            Map.entry(SettingsOutline.FRAMES_XP, SHEET),
            Map.entry(SettingsOutline.FRAMES_7, PLAIN),
            Map.entry(SettingsOutline.FRAMES_10, new SettingsLook(Rows.BARE, Pick.DROP, Flip.LEFT, 2.0F, WHOLE)),
            Map.entry(SettingsOutline.FRAMES_11, new SettingsLook(Rows.APART, Pick.DROP, Flip.RIGHT, 1.67F, SMALL)),
            Map.entry(SettingsOutline.FRAMES_12, new SettingsLook(Rows.APART, Pick.DROP, Flip.RIGHT, 1.67F, SMALL)),
            Map.entry(SettingsOutline.GNOME, new SettingsLook(Rows.JOINED, Pick.DROP, Flip.RIGHT, 0, SMALL)),
            Map.entry(SettingsOutline.KDE, new SettingsLook(Rows.BARE, Pick.DROP, Flip.TICK, 1.5F, SMALL)),
            Map.entry(SettingsOutline.CINNAMON, new SettingsLook(Rows.JOINED, Pick.DROP, Flip.RIGHT, 0, SMALL)),
            Map.entry(SettingsOutline.QUINCE_9, new SettingsLook(Rows.BARE, Pick.DROP, Flip.TICK, 0, WHOLE)),
            Map.entry(SettingsOutline.QUINCE_X, new SettingsLook(Rows.BARE, Pick.DROP, Flip.TICK, 0, SMALL)),
            Map.entry(SettingsOutline.QUINCE_OS, new SettingsLook(Rows.JOINED, Pick.DROP, Flip.RIGHT, WHOLE, SMALL)),
            Map.entry(SettingsOutline.DROIDIX, new SettingsLook(Rows.APART, Pick.DROP, Flip.RIGHT, 1.33F, SMALL)),
            Map.entry(SettingsOutline.CHROMO, new SettingsLook(Rows.JOINED, Pick.DROP, Flip.RIGHT, 1.33F, SMALL)),
            Map.entry(SettingsOutline.PLAIN, PLAIN));

    /** How the system of that outline lays its pages out. */
    static SettingsLook of(final SettingsOutline outline) {
        return LOOKS.getOrDefault(outline, PLAIN);
    }

    /** Whether a row is a strip of its own, its name at the left and what it is set to at the right. */
    boolean strips() {
        return this.rows != Rows.BARE;
    }

    /** What a row stands on. */
    enum Rows {
        /** The window's own ground, a name over what it is set to. */
        BARE,
        /** One card for all of a group, a hairline between them. */
        JOINED,
        /** A card each. */
        APART
    }

    /** How one of several is chosen. */
    enum Pick {
        /** Round buttons, all of them seen. */
        ROUND,
        /** A field that drops the rest. */
        DROP
    }

    /** How a thing is turned on and off. */
    enum Flip {
        TICK,
        /** A switch before its name, that says whether it is on. */
        LEFT,
        /** One at the end of the row. */
        RIGHT
    }
}
