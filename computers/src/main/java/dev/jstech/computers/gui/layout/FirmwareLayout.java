/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.core.gui.layout.GuiLayout;

/**
 * Where the panels of the firmware setups stand on the glass, one firmware an age. The faces paint in these very
 * places, so what the layouts here are checked for, that no panel lies on another or leaves the glass, is true of what
 * the player sees. What a panel holds is placed by the face inside it.
 */
public final class FirmwareLayout {

    public static final int WIDTH = MonitorGlass.WIDTH;
    public static final int HEIGHT = MonitorGlass.HEIGHT;

    /** The Vintage's: the double lines round the page, and round the keys under it. */
    public static final Area VINTAGE_PAGE = new Area(10, 42, WIDTH - 20, 168);
    public static final Area VINTAGE_KEYS = new Area(10, 214, WIDTH - 20, 34);

    /** The Legacy's: the menu and what it says of a line, a page and the help beside it, and the keys. */
    public static final Area LEGACY_MENU = new Area(4, 28, WIDTH - 8, 150);
    public static final Area LEGACY_ABOUT = new Area(4, 182, WIDTH - 8, 46);
    public static final Area LEGACY_PAGE = new Area(4, 28, 258, 200);
    public static final Area LEGACY_HELP = new Area(262, 28, WIDTH - 266, 200);
    public static final Area LEGACY_KEYS = new Area(4, 232, WIDTH - 8, 24);

    /** The Transition's: a page and the help beside it, under the tabs. */
    public static final Area TRANSITION_PAGE = new Area(4, 30, 252, 212);
    public static final Area TRANSITION_HELP = new Area(256, 30, WIDTH - 260, 212);

    /** The Standard's EZ Mode, and its tuning page. */
    public static final Area STANDARD_WARMTH = new Area(8, 50, 116, 62);
    public static final Area STANDARD_FANS = new Area(128, 50, 116, 62);
    public static final Area STANDARD_CLOCK = new Area(248, 50, 128, 62);
    public static final Area STANDARD_DEVICES = new Area(10, 131, 286, 66);
    public static final Area STANDARD_OVERCLOCK = new Area(304, 131, 72, 66);
    public static final Area STANDARD_NOTE = new Area(6, 154, 252, 46);
    public static final Area STANDARD_MONITOR = new Area(264, 42, 112, 158);

    /** The Advanced's EZ Mode, and its OC Explorer. */
    public static final Area ADVANCED_CLOCK = new Area(8, 31, 90, 78);
    public static final Area ADVANCED_MEMORY = new Area(102, 31, 90, 78);
    public static final Area ADVANCED_FACTS = new Area(196, 31, 180, 78);
    public static final Area ADVANCED_DEVICES = new Area(10, 126, 228, 66);
    public static final Area ADVANCED_BOOST = new Area(246, 126, 62, 66);
    public static final Area ADVANCED_EXPLORER = new Area(314, 126, 62, 66);
    public static final Area ADVANCED_TUNING = new Area(8, 31, 232, 120);
    public static final Area ADVANCED_LIVE = new Area(246, 31, 130, 120);
    public static final Area ADVANCED_ASKS = new Area(8, 156, 232, 44);
    public static final Area ADVANCED_VERDICT = new Area(246, 156, 130, 44);
    public static final Area ADVANCED_PAGE = new Area(8, 31, WIDTH - 16, 200);

    /** The Exa's start page, its machine and its tuning. */
    public static final Area EXA_DISKS = new Area(12, 44, 360, 78);
    public static final Area EXA_DRIVES = new Area(12, 128, 360, 32);
    public static final Area EXA_MACHINE = new Area(12, 168, 360, 58);
    public static final Area EXA_LEFT = new Area(12, 28, 177, 198);
    public static final Area EXA_RIGHT = new Area(195, 28, 177, 198);
    public static final Area EXA_CURVE = new Area(12, 28, 236, 130);
    public static final Area EXA_FIGURES = new Area(254, 28, 118, 130);
    public static final Area EXA_SLIDERS = new Area(12, 164, 360, 34);
    public static final Area EXA_PAGE = new Area(12, 28, 360, 198);

    /** Where the network's list goes on the graphic firmwares, under each one's head. */
    public static final Area NETWORK = new Area(12, 30, 360, 200);

    private FirmwareLayout() {
    }

    /** The Vintage's page and keys. */
    public static GuiLayout vintage() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.text("board", 60, 8, 40, 1);
        l.text("title", 60, 18, 40, 1);
        l.text("house", 60, 28, 40, 1);
        return VINTAGE_KEYS.on(VINTAGE_PAGE.on(l, "page"), "keys");
    }

    /** The Legacy's menu. */
    public static GuiLayout legacyMenu() {
        return LEGACY_KEYS.on(LEGACY_ABOUT.on(LEGACY_MENU.on(new GuiLayout(WIDTH, HEIGHT), "menu"), "about"), "keys");
    }

    /** One of the Legacy's pages. */
    public static GuiLayout legacyPage() {
        return LEGACY_KEYS.on(LEGACY_HELP.on(LEGACY_PAGE.on(new GuiLayout(WIDTH, HEIGHT), "page"), "help"), "keys");
    }

    /** One of the Transition's pages, under its tabs and over its foot. */
    public static GuiLayout transition() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("tabs", 0, 0, WIDTH, 26);
        l.box("foot", 0, 246, WIDTH, 10);
        return TRANSITION_HELP.on(TRANSITION_PAGE.on(l, "page"), "help");
    }

    /** The Standard's EZ Mode. */
    public static GuiLayout standardEasy() {
        final GuiLayout l = graphic(21);
        STANDARD_WARMTH.on(l, "warmth");
        STANDARD_FANS.on(l, "fans");
        STANDARD_CLOCK.on(l, "clock");
        STANDARD_DEVICES.on(l, "devices");
        STANDARD_OVERCLOCK.on(l, "overclock");
        l.box("buttons", 10, 204, 306, 16);
        return l;
    }

    /** The Standard's tuning page. */
    public static GuiLayout standardTuning() {
        final GuiLayout l = graphic(36);
        l.box("rows", 6, 54, 252, 96);
        STANDARD_NOTE.on(l, "note");
        STANDARD_MONITOR.on(l, "monitor");
        l.box("buttons", 10, 208, 306, 16);
        return l;
    }

    /** The Advanced's EZ Mode. */
    public static GuiLayout advancedEasy() {
        final GuiLayout l = graphic(25);
        ADVANCED_CLOCK.on(l, "clock");
        ADVANCED_MEMORY.on(l, "memory");
        ADVANCED_FACTS.on(l, "facts");
        ADVANCED_DEVICES.on(l, "devices");
        ADVANCED_BOOST.on(l, "boost");
        ADVANCED_EXPLORER.on(l, "explorer");
        l.box("buttons", 10, 200, 362, 18);
        return l;
    }

    /** The Advanced's OC Explorer. */
    public static GuiLayout advancedTuning() {
        final GuiLayout l = graphic(25);
        ADVANCED_TUNING.on(l, "tuning");
        ADVANCED_LIVE.on(l, "live");
        ADVANCED_ASKS.on(l, "asks");
        ADVANCED_VERDICT.on(l, "verdict");
        l.box("buttons", 10, 208, 366, 18);
        return l;
    }

    /** The Exa's start page. */
    public static GuiLayout exaStart() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("tabs", 0, 0, WIDTH, 21);
        l.text("greeting", 12, 30, 40, 1);
        EXA_DISKS.on(l, "disks");
        EXA_DRIVES.on(l, "drives");
        EXA_MACHINE.on(l, "machine");
        l.box("keys", 0, 239, WIDTH, 17);
        return l;
    }

    /** The Exa's tuning. */
    public static GuiLayout exaTuning() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("tabs", 0, 0, WIDTH, 21);
        EXA_CURVE.on(l, "curve");
        EXA_FIGURES.on(l, "figures");
        EXA_SLIDERS.on(l, "sliders");
        l.box("buttons", 12, 206, 360, 18);
        l.box("keys", 0, 239, WIDTH, 17);
        return l;
    }

    /* A graphic firmware's glass: its head, as tall as that, and its keys along the foot. */
    private static GuiLayout graphic(final int head) {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.box("head", 0, 0, WIDTH, head);
        l.box("keys", 0, 238, WIDTH, 18);
        return l;
    }

    /** A place on the glass. */
    public record Area(int x, int y, int w, int h) {

        GuiLayout on(final GuiLayout layout, final String name) {
            return layout.box(name, this.x, this.y, this.w, this.h);
        }
    }
}
