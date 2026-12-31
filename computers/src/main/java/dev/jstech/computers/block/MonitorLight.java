/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.gui.Tube;
import dev.jstech.core.light.LightColours;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/**
 * The light a lit monitor gives the desk before it, seen only with the Core's light on: a fifth of a lamp's, in the
 * colour of its phosphor or, for one that shows colours, in a screen's cold white. It is on the player's game alone,
 * so a room full of screens keeps no monster away.
 */
@PaletteHolder
public final class MonitorLight {

    /** How far it lights, as a level of light. */
    public static final int LEVEL = 6;

    private static final double STRENGTH = 0.2;
    private static final double HOLOGRAM_STRENGTH = 0.35;
    private static final int RGB = 0xFFFFFF;
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "block/monitor_light",
            new Colours(0xFFA8CCFF));

    private MonitorLight() {
    }

    /** The light of a lit monitor of {@code kind}. */
    public static LightColours.Shine of(final MonitorKind kind) {
        final Tube tube = kind.tube();
        return new LightColours.Shine((tube.monochrome() ? tube.glow() : COLOURS.get().screen()) & RGB,
                kind.hologram() ? HOLOGRAM_STRENGTH : STRENGTH, 0);
    }

    /**
     * The light of screens.
     *
     * @param screen one that shows colours
     */
    record Colours(int screen) {
    }
}
