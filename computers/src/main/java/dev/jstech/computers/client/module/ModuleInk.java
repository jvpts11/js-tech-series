/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.module;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.Map;

/** The colours the pictures of a Mainframe's modules are drawn in: each era's metal, and what every era's shares. */
@PaletteHolder
final class ModuleInk {

    private static final Palette<Metal> VINTAGE = Palettes.declare(JsComputers.MODID,
            "screen/mainframe_module/vintage", new Metal(0xFF061A08, 0xFF0C2A12, 0xFF123A16));
    private static final Palette<Metal> LEGACY = Palettes.declare(JsComputers.MODID,
            "screen/mainframe_module/legacy", new Metal(0xFF9AA0A8, 0xFF2A7A3E, 0xFF2F62C0));
    private static final Palette<Metal> TRANSITION = Palettes.declare(JsComputers.MODID,
            "screen/mainframe_module/transition", new Metal(0xFF3A3E46, 0xFF1D3A6A, 0xFF2F62C0));
    private static final Palette<Metal> STANDARD = Palettes.declare(JsComputers.MODID,
            "screen/mainframe_module/standard", new Metal(0xFF2E3035, 0xFF1A1C1F, 0xFF1C6A60));
    private static final Palette<Metal> ADVANCED = Palettes.declare(JsComputers.MODID,
            "screen/mainframe_module/advanced", new Metal(0xFFDFE2E6, 0xFF16171A, 0xFF3A78C8));
    private static final Palette<Metal> EXA = Palettes.declare(JsComputers.MODID,
            "screen/mainframe_module/exa", new Metal(0xFF2A3440, 0xFF101A26, 0xFF1C5A78));
    private static final Map<Era, Palette<Metal>> METALS = Map.of(HardwareEra.VINTAGE, VINTAGE, HardwareEra.LEGACY,
            LEGACY, HardwareEra.TRANSITION, TRANSITION, HardwareEra.STANDARD, STANDARD, HardwareEra.ADVANCED,
            ADVANCED, HardwareEra.EXA, EXA);
    private static final Palette<Shared> SHARED = Palettes.declare(JsComputers.MODID, "screen/mainframe_module",
            new Shared(0xFFE8ECF0, 0xFFC3C9CF, 0xFF16202C, 0xFF2B2F36, 0xFF6C747E, 0xFF0E0F12, 0xFF2A6AC8,
                    0xFF2F8AE0, 0xFFE0503A, 0xFF6FB4F4, 0xFF15181E, 0xFF0A0D12, 0xFFC8902A, 0xFFF0C060,
                    0xFFF0EEE6, 0xFF1A1C20, 0xFF0A1A10, 0xFF1C3A26, 0xFF7CF09A, 0xFF050608, 0xFF3A3F47, 0xFF5A616C,
                    0xFF23262B, 0xFF8A94A4, 0x5A000000));
    private static final Palette<Tabs> TABS = Palettes.declare(JsComputers.MODID, "screen/mainframe_module/tape_tabs",
            new Tabs(0xFFC8362C, 0xFFD8862A, 0xFF3A9A48, 0xFF2F62C0, 0xFF8A48B8));

    private ModuleInk() {
    }

    /** The metal of a module of that era. */
    static Metal metal(final Era era) {
        return METALS.getOrDefault(era, STANDARD).get();
    }

    static Shared shared() {
        return SHARED.get();
    }

    /** The colour of the tab on the tape of shelf {@code shelf}, five round and round as a library's labels come. */
    static int tab(final int shelf) {
        final Tabs tabs = TABS.get();
        return switch (Math.floorMod(shelf, 5)) {
            case 0 -> tabs.red();
            case 1 -> tabs.orange();
            case 2 -> tabs.green();
            case 3 -> tabs.blue();
            default -> tabs.purple();
        };
    }

    /**
     * An era's metal.
     *
     * @param sheet the pressed steel of its cages, lit and shaded from it
     * @param board the printed board under a slot
     * @param bar   the bar of colour on a caddy or a drawer
     */
    record Metal(int sheet, int board, int bar) {
    }

    /**
     * What every era's modules share.
     *
     * @param plate      the words on a plate screwed to a part
     * @param bracket    a card's bracket
     * @param card       a card's board seen from over it
     * @param cooler     the fins over its chip
     * @param fin        the light between them
     * @param foot       the end of a card's connector
     * @param data       a card's lanes, in use
     * @param cold       a pipe of Cold Water
     * @param hot        a pipe of Hot Water
     * @param coldWords  what is said of the Cold Water
     * @param well       the case of a battery pack or a tape drive
     * @param rail       the shaft the tapes' picker rides in
     * @param picker     the picker
     * @param pickerEdge its lit edge
     * @param label      a tape's paper label
     * @param labelInk   what is printed on it
     * @param glass      a drive's little display
     * @param glassTrack the track of its bar
     * @param glassInk   its lit figures
     * @param mouth      the slot a tape goes in
     * @param tray       a disc's tray
     * @param trayEdge   its edge
     * @param front      a drive's front
     * @param button     its eject button
     * @param loose      the shade over a module docked on nothing
     */
    record Shared(int plate, int bracket, int card, int cooler, int fin, int foot, int data, int cold, int hot,
                  int coldWords, int well, int rail, int picker, int pickerEdge, int label, int labelInk, int glass,
                  int glassTrack, int glassInk, int mouth, int tray, int trayEdge, int front, int button, int loose) {
    }

    /** The five colours a tape library's labels come in. */
    record Tabs(int red, int orange, int green, int blue, int purple) {
    }
}
