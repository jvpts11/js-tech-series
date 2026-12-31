/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.core.gui.layout.GuiLayout;

/**
 * Where everything stands on the one panel of Sun's Java Desktop, along the foot of the glass and measured from the
 * panel's own left edge and top, so the drawing and the clicks read the same numbers and a test proves nothing
 * overlaps: Launch under Sun's mark, the programs kept beside it, a hairline, the open windows, the workspaces in a
 * row, and then the notification area with the clock, which the desktop's tray places.
 */
public final class JavaDesktopLayout {

    /** How tall the panel is. */
    public static final int BAR_H = 24;
    /** Launch: where it starts, Sun's mark in it, and the room round its words. */
    public static final int LAUNCH_X = 2;
    public static final int MARK = 16;
    public static final int PAD = 4;
    /** A program kept beside Launch: its cell, and its picture inside it. */
    public static final int KEPT_W = 20;
    public static final int KEPT_ICON = 16;
    /** The hairline after them, with this much room on each side. */
    public static final int RULE_GAP = 4;
    /** One workspace of the switcher. */
    public static final int CELL_W = 14;

    private static final int AFTER_LAUNCH = 4;

    private JavaDesktopLayout() {
    }

    /** How wide Launch is, its word {@code wordW} pixels wide. */
    public static int launchW(final int wordW) {
        return PAD + MARK + PAD + wordW + PAD + 1;
    }

    /** The left edge of the kept program {@code index}, from nought. */
    public static int keptX(final int wordW, final int index) {
        return LAUNCH_X + launchW(wordW) + AFTER_LAUNCH + index * KEPT_W;
    }

    /** Where the hairline after {@code kept} programs stands. */
    public static int ruleX(final int wordW, final int kept) {
        return keptX(wordW, kept) + RULE_GAP;
    }

    /** Where the open windows start, after the hairline. */
    public static int tasksX(final int wordW, final int kept) {
        return ruleX(wordW, kept) + 1 + RULE_GAP;
    }

    /** The left edge of the switcher's cell {@code index}, the notification area starting at {@code trayX}. */
    public static int cellX(final int trayX, final int index) {
        return trayX - 4 - (WorkspaceSet.COUNT - index) * (CELL_W + 1);
    }

    /** Where the open windows must stop: clear of the switcher. */
    public static int tasksRight(final int trayX) {
        return cellX(trayX, 0) - 5;
    }

    /** The panel as solid boxes, {@code kept} programs beside Launch and the notification area from {@code trayX}. */
    public static GuiLayout panel(final int width, final int wordW, final int kept, final int trayX) {
        final GuiLayout l = new GuiLayout(width, BAR_H);
        l.box("launch", LAUNCH_X, 2, launchW(wordW), BAR_H - 4);
        for (int i = 0; i < kept; i++) {
            l.box("kept" + i, keptX(wordW, i), 2, KEPT_W, BAR_H - 4);
        }
        l.box("rule", ruleX(wordW, kept), 3, 1, BAR_H - 6);
        final int left = tasksX(wordW, kept);
        l.box("tasks", left, 2, Math.max(1, tasksRight(trayX) - left), BAR_H - 4);
        for (int i = 0; i < WorkspaceSet.COUNT; i++) {
            l.box("workspace" + i, cellX(trayX, i), 4, CELL_W, BAR_H - 8);
        }
        l.box("tray", trayX, 2, width - trayX, BAR_H - 4);
        return l;
    }
}
