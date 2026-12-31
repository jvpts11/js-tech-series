/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.gui.ManualButtonLook;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/**
 * The tones a program draws the parts of its page in that the system's own controls do not draw for it: a line, the
 * band a table's heads stand on, a bar's empty part, and the words that say something is well, waits or failed. All of
 * them follow the system the program runs on, light or dark, so its words read on every one of them: a program that
 * keeps a light page of its own writes the system's light words on it when the system goes dark.
 */
@PaletteHolder
final class Tones {

    private final OsSkin skin;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/tones",
            new Colours(0xFF1E8E3E, 0xFFB06000, 0xFFC42B1C, 0xFF6CCB7F, 0xFFF0B45A, 0xFFFF8A80));
    /* How much of the accent a picked row takes. */
    private static final double CHOSEN = 0.22;

    private Tones(final OsSkin skin) {
        this.skin = skin;
    }

    /** The tones on the system {@code skin} is of. */
    static Tones of(final OsSkin skin) {
        return new Tones(skin);
    }

    /** A line between two parts, or round one. */
    int line() {
        return this.skin.edge();
    }

    /** The band a table's heads stand on. */
    int band() {
        return this.skin.listHover();
    }

    /** What a page with nothing on it is filled with, and the ground of a card. */
    int ground() {
        return this.skin.panelBg();
    }

    /**
     * The row picked: the page's own ground with some of the system's accent in it, which its ordinary words read on
     * whatever the accent is. A system's full selection takes words of a colour of its own ({@link OsSkin#listRow}).
     */
    int chosen() {
        return ManualButtonLook.mix(ground(), accent(), CHOSEN);
    }

    /** The empty part of a bar. */
    int track() {
        return this.skin.isDark() ? this.skin.listHover() : this.skin.edge();
    }

    int accent() {
        return this.skin.accent();
    }

    /** Words, or a bar, that say something is well. */
    int good() {
        return this.skin.isDark() ? PALETTE.get().darkGood() : PALETTE.get().good();
    }

    /** That something waits, or is not whole. */
    int warn() {
        return this.skin.isDark() ? PALETTE.get().darkWarn() : PALETTE.get().warn();
    }

    /** That something failed. */
    int bad() {
        return this.skin.isDark() ? PALETTE.get().darkBad() : PALETTE.get().bad();
    }

    /** Well, waiting and failed, on a light page and on a dark one. */
    private record Colours(int good, int warn, int bad, int darkGood, int darkWarn, int darkBad) {
    }
}
