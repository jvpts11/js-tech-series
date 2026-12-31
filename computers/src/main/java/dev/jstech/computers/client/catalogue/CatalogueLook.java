/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.catalogue;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * How one number of the software catalogue looks: the magazine of its years, from the newsprint of the Vintage to the
 * dark pages of the Exa. What it is written in and what it says under its name are its own; where everything stands is
 * the same in every one.
 *
 * @param era     the era it is the number of
 * @param says    the line under the house's name
 * @param palette its colours
 * @param styles  the systems whose icons its programs are pictured with, the first that has one drawn
 * @param shouts  whether its name is in capitals
 * @param star    whether it sticks a star on what it wants sold
 */
@PaletteHolder
record CatalogueLook(Era era, TextKey says, Palette<Colours> palette, List<String> styles, boolean shouts,
                     boolean star) {

    /** The colours of the boxes, one picked for each thing by its id, so it is in the same box wherever it is shown. */
    static final Palette<Boxes> BOXES = Palettes.declare(JsComputers.MODID, "catalogue/boxes",
            new Boxes(0xFF24408C, 0xFFB03020, 0xFF0F6A70, 0xFFE0A81C, 0xFF4A3A8C, 0xFF2F7A3A, 0xFFD8D8E4, 0xFF5AA4E0,
                    0xFFFFFFFF, 0xFF1C2030, 0x2E000000));
    /** The tabs, the colour of the era each is the number of. */
    static final Palette<Tabs> TABS = Palettes.declare(JsComputers.MODID, "catalogue/tabs",
            new Tabs(0xFF8A6B3C, 0xFF2F5FA8, 0xFF7A4FA0, 0xFF2F8A6A, 0xFFB04A3A, 0xFF0F8F9E, 0xFF5A5E68, 0xFFFFFFFF));

    private static final List<CatalogueLook> ALL = List.of(
            new CatalogueLook(HardwareEra.VINTAGE, CatalogueScreenTexts.SAYS_VINTAGE,
                    Palettes.declare(JsComputers.MODID, "catalogue/vintage", new Colours(0xFFE6DCC0, 0xFFCFC19C,
                            0xFF2A241A, 0xFF6E6350, 0xFFB3A57F, 0xFF8C2A1C, 0xFFFFFFFF, 0xFF2A241A, 0xFFE6DCC0,
                            0xFFD8CBA6)),
                    List.of("frames_95", "quince_system", "cde"), true, false),
            new CatalogueLook(HardwareEra.LEGACY, CatalogueScreenTexts.SAYS_LEGACY,
                    Palettes.declare(JsComputers.MODID, "catalogue/legacy", new Colours(0xFFFBF8EE, 0xFFE2DBC4,
                            0xFF1C2030, 0xFF646A80, 0xFFC9CEE0, 0xFFD0301E, 0xFFFFFFFF, 0xFF1F4FA8, 0xFFFFFFFF,
                            0xFFE7ECF8)),
                    List.of("frames_95", "quince_os_9", "cde", "frames_xp"), false, true),
            new CatalogueLook(HardwareEra.TRANSITION, CatalogueScreenTexts.SAYS_TRANSITION,
                    Palettes.declare(JsComputers.MODID, "catalogue/transition", new Colours(0xFFF7F6FB, 0xFFDCD8E8,
                            0xFF231C30, 0xFF6C6480, 0xFFD2CBE2, 0xFF7A4FA0, 0xFFFFFFFF, 0xFF5B3A80, 0xFFFFFFFF,
                            0xFFEEE9F6)),
                    List.of("frames_7", "quince_os_x", "frames_xp", "gnome"), false, true),
            new CatalogueLook(HardwareEra.STANDARD, CatalogueScreenTexts.SAYS_STANDARD,
                    Palettes.declare(JsComputers.MODID, "catalogue/standard", new Colours(0xFFFCFDFC, 0xFFDDE6E1,
                            0xFF16241E, 0xFF5E7268, 0xFFD3E0D9, 0xFF2F8A6A, 0xFFFFFFFF, 0xFF2F8A6A, 0xFFFFFFFF,
                            0xFFEAF4EF)),
                    List.of("frames_10", "quince_os_x", "gnome", "cinnamon"), false, false),
            new CatalogueLook(HardwareEra.ADVANCED, CatalogueScreenTexts.SAYS_ADVANCED,
                    Palettes.declare(JsComputers.MODID, "catalogue/advanced", new Colours(0xFFFFFFFF, 0xFFE4E6EA,
                            0xFF15181E, 0xFF747B88, 0xFFE4E6EA, 0xFFB04A3A, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF15181E,
                            0xFFF3F5F8)),
                    List.of("frames_11", "quinceos", "gnome", "kde_plasma"), false, false),
            new CatalogueLook(HardwareEra.EXA, CatalogueScreenTexts.SAYS_EXA,
                    Palettes.declare(JsComputers.MODID, "catalogue/exa", new Colours(0xFF10161C, 0xFF263440,
                            0xFFE4F4F8, 0xFF8AA6B0, 0xFF263844, 0xFF0F8F9E, 0xFFFFFFFF, 0xFF0A1016, 0xFF5EEAF4,
                            0xFF18242C)),
                    List.of("frames_12", "frames_11", "gnome"), false, false));

    /** The look of the number of {@code era}: its own, or the last one's for an era past them. */
    static CatalogueLook of(final Era era) {
        return ALL.stream().filter(look -> look.era == era).findFirst().orElse(ALL.getLast());
    }

    /** Its colours now. */
    Colours colours() {
        return palette.get();
    }

    /** The colour of the tab of the number at {@code level} among the eras. */
    static int tab(final int level) {
        final Tabs tabs = TABS.get();
        return switch (level) {
            case 0 -> tabs.vintage();
            case 1 -> tabs.legacy();
            case 2 -> tabs.transition();
            case 3 -> tabs.standard();
            case 4 -> tabs.advanced();
            case 5 -> tabs.exa();
            default -> tabs.later();
        };
    }

    /** The colour of the box of whatever {@code key} is the id of. */
    static int box(final String key) {
        final Boxes boxes = BOXES.get();
        return switch (Math.floorMod(key.hashCode(), 8)) {
            case 0 -> boxes.navy();
            case 1 -> boxes.red();
            case 2 -> boxes.teal();
            case 3 -> boxes.amber();
            case 4 -> boxes.violet();
            case 5 -> boxes.green();
            case 6 -> boxes.silver();
            default -> boxes.sky();
        };
    }

    /**
     * What a number is printed in.
     *
     * @param paper  its pages
     * @param edge   the edges of the leaves under them
     * @param ink    what is written
     * @param faint  what is written small
     * @param rule   its lines
     * @param accent its buttons, what is picked
     * @param onAccent what is written on them
     * @param band   the band its name is on
     * @param onBand its name
     * @param shade  the ground of what is picked and of the form's head
     */
    record Colours(int paper, int edge, int ink, int faint, int rule, int accent, int onAccent, int band, int onBand,
                   int shade) {
    }

    /**
     * The boxes' colours.
     *
     * @param onDark  the words on a dark box
     * @param onLight the words on a light one
     * @param shadow  what one casts on the page
     */
    record Boxes(int navy, int red, int teal, int amber, int violet, int green, int silver, int sky, int onDark,
                 int onLight, int shadow) {
    }

    /**
     * The tabs' colours.
     *
     * @param later what is past the Exa
     * @param words what is written on them
     */
    record Tabs(int vintage, int legacy, int transition, int standard, int advanced, int exa, int later, int words) {
    }
}
