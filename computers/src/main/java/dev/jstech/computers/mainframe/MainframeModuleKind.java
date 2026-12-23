/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

import java.util.EnumSet;
import java.util.Set;

/**
 * The eight modules a Mainframe takes against its sides (computers/docs/design/computers.md), each drawn in every
 * Mainframe style but the Cooling Module, a coolant distribution unit, which only the Advanced's and the Exa's take.
 * Its block saves it by its path.
 */
@TextHolder
public enum MainframeModuleKind implements IStableName {

    /** The era's drive bays with their trays, the USB ports and the peripheral port. */
    IO("io", TextKey.of("jsc.mainframe_module.kind.io", "I/O"), 0),
    /** A monitor over a keyboard drawer, fed through the console cable. */
    CONSOLE("console", TextKey.of("jsc.mainframe_module.kind.console", "Console"), 0),
    /** Six of the Mainframe's own disk bays. */
    STORAGE("storage", TextKey.of("jsc.mainframe_module.kind.storage", "Storage"), 6),
    /** A board of seven PCI Express slots behind a switch, its cards' brackets on its outer side. */
    CARD_EXPANSION("card_expansion", TextKey.of("jsc.mainframe_module.kind.card_expansion", "Card Expansion"), 7),
    /** A UPS, its battery packs behind a louvred bezel. */
    POWER("power", TextKey.of("jsc.mainframe_module.kind.power", "Power"), 0),
    /** A library of tapes with its accessor and its drive. */
    TAPE_LIBRARY("tape_library", TextKey.of("jsc.mainframe_module.kind.tape_library", "Tape Library"), 10),
    /** A coolant distribution unit: the Mainframe's loop through the module port, the facility's water on its roof. */
    COOLING("cooling", TextKey.of("jsc.mainframe_module.kind.cooling", "Cooling"), 0,
            EnumSet.of(MainframeStyle.ADVANCED, MainframeStyle.EXA)),
    /** Four drawers of memory, four banks each. */
    MEMORY_EXPANSION("memory_expansion", TextKey.of("jsc.mainframe_module.kind.memory_expansion", "Memory Expansion"),
            16),
    /** One another mod brings, made in the one style its mod says; none of this mod's own blocks is of it. */
    BROUGHT("brought", TextKey.of("jsc.mainframe_module.kind.brought", "Another mod's"), 0,
            EnumSet.noneOf(MainframeStyle.class));

    private final String path;
    private final TextKey label;
    private final int places;
    private final Set<MainframeStyle> styles;

    MainframeModuleKind(final String path, final TextKey label, final int places) {
        this(path, label, places, EnumSet.allOf(MainframeStyle.class));
    }

    MainframeModuleKind(final String path, final TextKey label, final int places, final Set<MainframeStyle> styles) {
        this.path = path;
        this.label = label;
        this.places = places;
        this.styles = styles;
    }

    @Override
    public String serializedName() {
        return path;
    }

    /** How its blocks are named in ids: {@code card_expansion}. */
    public String path() {
        return path;
    }

    /** How its blocks are named for the player: "Card Expansion". */
    public TextKey label() {
        return label;
    }

    /** How many parts the player puts in it, in the places it holds them: disks, cards, tapes, memory; 0 for none. */
    public int places() {
        return places;
    }

    /** Whether it is drawn, and so made, in {@code style}. */
    public boolean comesIn(final MainframeStyle style) {
        return styles.contains(style);
    }

    /** The id of its block in {@code style}: {@code hyperdome_2_card_expansion_module}. */
    public String id(final MainframeStyle style) {
        return style.path() + "_" + path + "_module";
    }

    /** The English name of its block in {@code style}: "Hyperdome 2 Card Expansion Module". */
    public String name(final MainframeStyle style) {
        return style.label() + " " + label.english() + " Module";
    }
}
