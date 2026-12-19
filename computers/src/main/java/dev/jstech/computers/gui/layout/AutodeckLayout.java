/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.computers.autodeck.AutodeckFace;
import dev.jstech.core.gui.layout.GuiLayout;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Where AutodeckCAD's parts stand in its window, for each face: the ribbon's tabs and groups, or 2002's menus and
 * toolbars, or the Exa's rail; the blocks of the player's inventory; the 3D view; the properties and the bill of
 * materials, or Assist; the command line; the status bar. The window and its tests read the same numbers.
 */
public final class AutodeckLayout {

    /** The window at the size the desktop opens it, and at its smallest. */
    public static final int DEFAULT_W = 540;
    public static final int DEFAULT_H = 330;
    public static final int MIN_W = 440;
    public static final int MIN_H = 260;

    public static final int TABS_H = 11;
    public static final int RIBBON_H = 38;
    public static final int GROUP_CAPTION_H = 9;
    public static final int MENU_H = 11;
    public static final int TOOLBAR_H = 14;
    public static final int STATUS_H = 11;
    public static final int LEFT_W = 100;
    public static final int RIGHT_W = 143;
    /* Three lines of what was said over the input's row; 2002's two. */
    public static final int COMMAND_H = 41;
    public static final int FLOAT_COMMAND_W = 200;
    public static final int FLOAT_COMMAND_H = 22;
    public static final int RAIL_W = 14;
    public static final int PALETTE_W = 121;
    public static final int CLASSIC_COMMAND_H = 32;
    public static final int MODEL_TABS_H = 9;
    public static final int EXA_RAIL_W = 24;
    public static final int ASSIST_W = 133;
    public static final int STRIP_H = 12;
    public static final int ROW_H = 13;
    public static final int LINE_H = 8;
    public static final int PAD = 3;
    /** The ribbon's groups, left to right: Draw, Modify, Layers, Palette, Projector. */
    public static final int[] GROUP_W = {84, 96, 86, 84, 84};
    /** The Exa's tools down its rail, and the size of each. */
    public static final int RAIL_TOOLS = 8;
    public static final int RAIL_TOOL = 18;
    /** Assist's drafts, one above another, and the room each takes. */
    public static final int DRAFTS = 3;
    public static final int DRAFT_H = 58;

    private AutodeckLayout() {
    }

    /** The parts of {@code face}'s window at {@code w} by {@code h}, by name. */
    public static Map<String, Area> areas(final AutodeckFace face, final int w, final int h) {
        final Map<String, Area> areas = new LinkedHashMap<>();
        switch (face) {
            case LEGACY -> {
                final int top = MENU_H + TOOLBAR_H;
                final int commandY = h - STATUS_H - CLASSIC_COMMAND_H;
                areas.put("menu", new Area(0, 0, w, MENU_H));
                areas.put("toolbar", new Area(0, MENU_H, w, TOOLBAR_H));
                areas.put("rail", new Area(0, top, RAIL_W, commandY - top));
                areas.put("view", new Area(RAIL_W + 1, top, w - RAIL_W - PALETTE_W - 2, commandY - top
                        - MODEL_TABS_H));
                areas.put("model_tabs", new Area(RAIL_W + 1, commandY - MODEL_TABS_H, w - RAIL_W - PALETTE_W - 2,
                        MODEL_TABS_H));
                areas.put("right", new Area(w - PALETTE_W, top, PALETTE_W, h - top - STATUS_H));
                areas.put("command", new Area(0, commandY, w - PALETTE_W - 1, CLASSIC_COMMAND_H));
                areas.put("status", new Area(0, h - STATUS_H, w, STATUS_H));
            }
            case EXA -> {
                final int viewW = w - EXA_RAIL_W - ASSIST_W - 2;
                areas.put("rail", new Area(0, 0, EXA_RAIL_W, h));
                areas.put("view", new Area(EXA_RAIL_W + 1, 0, viewW, h - 2 * STRIP_H - 2));
                areas.put("strip", new Area(EXA_RAIL_W + 1, h - 2 * STRIP_H - 1, viewW, STRIP_H));
                areas.put("input", new Area(EXA_RAIL_W + 1, h - STRIP_H, viewW, STRIP_H));
                areas.put("right", new Area(w - ASSIST_W, 0, ASSIST_W, h));
            }
            default -> {
                final int top = TABS_H + RIBBON_H;
                final int body = h - top - STATUS_H;
                final int viewW = w - LEFT_W - RIGHT_W - 2;
                final boolean floats = face == AutodeckFace.ADVANCED;
                areas.put("tabs", new Area(0, 0, w, TABS_H));
                areas.put("ribbon", new Area(0, TABS_H, w, RIBBON_H));
                areas.put("left", new Area(0, top, LEFT_W, body));
                areas.put("view", new Area(LEFT_W + 1, top, viewW, floats ? body : body - COMMAND_H - 1));
                if (floats) {
                    final int fw = Math.min(FLOAT_COMMAND_W, viewW - 2 * PAD);
                    areas.put("command", new Area(LEFT_W + 1 + (viewW - fw) / 2, top + body - FLOAT_COMMAND_H - PAD,
                            fw, FLOAT_COMMAND_H));
                } else {
                    areas.put("command", new Area(LEFT_W + 1, top + body - COMMAND_H, viewW, COMMAND_H));
                }
                areas.put("right", new Area(w - RIGHT_W, top, RIGHT_W, body));
                areas.put("status", new Area(0, h - STATUS_H, w, STATUS_H));
            }
        }
        return areas;
    }

    /** The left edge of each ribbon group, from the window's left. */
    public static int groupX(final int group) {
        int x = 0;
        for (int i = 0; i < group; i++) {
            x += GROUP_W[i];
        }
        return x;
    }

    /** {@code face}'s window at {@code w} by {@code h}, its solid parts registered for the overlap checks. */
    public static GuiLayout layout(final AutodeckFace face, final int w, final int h) {
        final GuiLayout l = new GuiLayout(w, h);
        for (final Map.Entry<String, Area> area : areas(face, w, h).entrySet()) {
            // The floating command line stands over the view on purpose, as Frames 11's does.
            if (face == AutodeckFace.ADVANCED && "command".equals(area.getKey())) {
                continue;
            }
            final Area a = area.getValue();
            l.box(area.getKey(), a.x(), a.y(), a.w(), a.h());
        }
        return l;
    }

    /** The window at the size it opens at, in the Frames 10 face. */
    public static GuiLayout layout() {
        return layout(AutodeckFace.STANDARD, DEFAULT_W, DEFAULT_H);
    }

    /**
     * A part of the window.
     *
     * @param x its left, from the window's content
     * @param y its top
     * @param w its width
     * @param h its height
     */
    public record Area(int x, int y, int w, int h) {

        /** Whether the point lies in it. */
        public boolean contains(final double px, final double py) {
            return px >= this.x && px < this.x + this.w && py >= this.y && py < this.y + this.h;
        }
    }
}
