/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.computers.gui.ChromoAge;
import dev.jstech.core.gui.layout.GuiLayout;

/**
 * Pure layout of ChromoOS's shell: its shelf, its launcher, which each age lays out its own way, and the quick settings
 * that rise from the status. Places are in the desktop's own pixels, and a panel's insides from its top left corner.
 */
public final class ChromoShellLayout {

    /** The apps on the shelf: their side, how far apart they stand, and where the first does beside the launcher. */
    public static final int APP = 16;
    public static final int SHELF_STEP = 22;
    public static final int SHELF_FIRST = 26;
    /** The battery on the status, its nub included. */
    public static final int BATTERY_W = 10;

    /** The Exa's hour and day over the wallpaper, and how much larger than the font the hour is. */
    public static final int HOUR_Y = 34;
    public static final float HOUR_SCALE = 4.0F;
    public static final int DAY_Y = 70;

    /** The launcher's search, the house's name over it on the Standard, and how far apart the pages' dashes stand. */
    public static final int FIELD_H = 18;
    public static final int HOUSE_Y = 13;
    public static final int DOT_STEP = 10;

    /** The quick settings: the panel, its two switches, its two sliders, its lines and its button. */
    public static final int PANEL_W = 140;
    public static final int QUICK_X = 6;
    public static final int QUICK_Y = 6;
    public static final int QUICK_W = 62;
    public static final int QUICK_H = 26;
    public static final int SLIDER_X = 8;
    public static final int SLIDER_H = 10;
    public static final int VOLUME_Y = 40;
    public static final int BRIGHTNESS_Y = 58;
    public static final int MEMORY_Y = 76;
    public static final int BUTTON_W = 48;
    public static final int BUTTON_H = 14;

    private static final Grid STANDARD = new Grid(6, 190, 212, 36, 60, 4, 3, 44, 46, true);
    private static final Grid ADVANCED = new Grid(6, 184, 210, 8, 34, 4, 4, 44, 40, false);
    private static final Grid EXA = new Grid(12, 262, 144, 8, 36, 6, 2, 43, 46, false);

    private ChromoShellLayout() {
    }

    /** The launcher as {@code age} lays it out. */
    public static Grid grid(final ChromoAge age) {
        return switch (age) {
            case STANDARD -> STANDARD;
            case ADVANCED -> ADVANCED;
            case EXA -> EXA;
        };
    }

    /** Where the launcher's top is over a shelf whose top is at {@code shelf}, never off the screen. */
    public static int launcherY(final Grid grid, final int shelf) {
        return Math.max(2, shelf - 4 - grid.h());
    }

    /** How tall the quick settings are, a line taller on a machine with a battery. */
    public static int panelH(final boolean battery) {
        return MEMORY_Y + (battery ? 20 : 10) + BUTTON_H + 8;
    }

    /** The insides of a launcher with a full page of apps and its dashes. */
    public static GuiLayout launcher(final ChromoAge age) {
        final Grid grid = grid(age);
        final GuiLayout l = new GuiLayout(grid.w(), grid.h());
        if (grid.house()) {
            l.box("house", 20, HOUSE_Y, grid.w() - 40, 14);
        }
        l.box("search", 8, grid.fieldY(), grid.w() - 16, FIELD_H);
        for (int i = 0; i < grid.perPage(); i++) {
            l.box("app " + i, grid.left() + i % grid.columns() * grid.cellW(),
                    grid.top() + i / grid.columns() * grid.cellH(), grid.cellW(), grid.cellH() - 2);
        }
        l.box("pages", 20, grid.h() - 9, grid.w() - 40, 3);
        return l;
    }

    /** The insides of the quick settings. */
    public static GuiLayout panel(final boolean battery) {
        final int h = panelH(battery);
        final GuiLayout l = new GuiLayout(PANEL_W, h);
        l.box("network", QUICK_X, QUICK_Y, QUICK_W, QUICK_H);
        l.box("quiet", QUICK_X + QUICK_W + 4, QUICK_Y, QUICK_W, QUICK_H);
        l.box("volume", SLIDER_X, VOLUME_Y, PANEL_W - 2 * SLIDER_X, SLIDER_H);
        l.box("brightness", SLIDER_X, BRIGHTNESS_Y, PANEL_W - 2 * SLIDER_X, SLIDER_H);
        l.box("memory", SLIDER_X, MEMORY_Y, PANEL_W - 2 * SLIDER_X, 8);
        if (battery) {
            l.box("battery", SLIDER_X, MEMORY_Y + 10, PANEL_W - 2 * SLIDER_X, 8);
        }
        l.box("buttons", SLIDER_X, h - BUTTON_H - 6, PANEL_W - 2 * SLIDER_X, BUTTON_H);
        return l;
    }

    /**
     * One age's launcher.
     *
     * @param x       where it stands across the screen
     * @param w       how wide it is
     * @param h       how tall it is
     * @param fieldY  where its search is
     * @param top     where its apps begin
     * @param columns how many apps stand side by side
     * @param rows    how many rows of them a page has
     * @param cellW   the width an app takes
     * @param cellH   the height it takes, its name with it
     * @param house   whether the house's name stands over the search
     */
    public record Grid(int x, int w, int h, int fieldY, int top, int columns, int rows, int cellW, int cellH,
                       boolean house) {

        /** Where the first column begins, the grid standing in the middle of the launcher. */
        public int left() {
            return (this.w - this.columns * this.cellW) / 2;
        }

        /** How many apps a page shows. */
        public int perPage() {
            return this.columns * this.rows;
        }

        /** How many pages {@code apps} of them take, one at least. */
        public int pages(final int apps) {
            return Math.max(1, (apps + this.perPage() - 1) / this.perPage());
        }
    }
}
