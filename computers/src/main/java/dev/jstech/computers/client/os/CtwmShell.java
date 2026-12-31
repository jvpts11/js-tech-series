/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.TextWall;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * CTWM on NetBSD (computers/docs/design/operating-systems.md), as the approved picture draws it: its workspace manager,
 * four boxes named one to four at the top left, the one up in its orange; its Icon Manager at the top right listing
 * every window, one a click away from the front; and its menu under the right button on the root.
 */
@PaletteHolder
@TextHolder
final class CtwmShell {

    private final DesktopState desktop;
    /* Where each clickable thing was drawn last, with what clicking it does. */
    private final List<Hit> hits = new ArrayList<>();
    private boolean menuOpen;
    private int menuX;
    private int menuY;

    /** The panels' colours, CTWM's greys, its orange and black. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/ctwm",
            new Colours(0xFFC4C4C4, 0xFFE0E0E0, 0xFFF08A20, 0xFF000000, 0xFF1C2C40));

    private static final TextKey ICON_MANAGER = TextKey.of("jsc.desktop.ctwm.icon_manager", "Icon Manager");
    private static final TextKey MAIN_MENU = TextKey.of("jsc.desktop.ctwm.main_menu", "Main Menu");
    private static final TextKey EXIT = TextKey.of("jsc.desktop.ctwm.exit", "Exit");
    /* The workspaces' names, as CTWM's default configuration names its four, as many as the desk keeps. */
    private static final List<String> NAMES = List.of("one", "two", "three", "four");
    private static final List<String> CLIENTS = List.of("jsc:command_prompt", "jsc:system_monitor", "jsc:editor",
            "jsc:calculator");
    private static final int CELL_W = 32;
    private static final int CELL_H = 9;
    /** Where the workspaces' panel ends, from the top of the glass. */
    static final int PANEL_FOOT = 4 + CELL_H + 4;
    /** How wide the Icon Manager is, at the right. */
    static final int MANAGER_W = 78;
    private static final int ROW = 8;
    private static final int MENU_W = 72;

    CtwmShell(final DesktopState desktop) {
        this.desktop = desktop;
    }

    boolean menuOpen() {
        return this.menuOpen;
    }

    void close() {
        this.menuOpen = false;
    }

    /** The root menu opened where the right button went down. */
    void openMenu(final int x, final int y) {
        this.menuOpen = true;
        this.menuX = x;
        this.menuY = y;
    }

    /** The workspace manager and the Icon Manager, CTWM's two small panels at the top. */
    void render(final GuiGraphics g, final int sw, final int sh, final int lmx, final int lmy) {
        this.hits.clear();
        final Colours c = PALETTE.get();
        final Font font = this.desktop.textFont();
        workspaces(g, font, c, this.desktop.workspace());
        for (int i = 0; i < NAMES.size(); i++) {
            final int workspace = i;
            this.hits.add(new Hit(cellX(i), 6, CELL_W, CELL_H, () -> this.desktop.switchWorkspace(workspace)));
        }
        final List<DesktopWindow> windows = new ArrayList<>();
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (!window.dialog()) {
                windows.add(window);
            }
        }
        final int mx = sw - MANAGER_W - 4;
        final int mh = 11 + Math.max(1, windows.size()) * ROW + 3;
        panel(g, c, mx, 4, MANAGER_W, mh);
        TextWall.draw(g, font, GameText.resolve(ICON_MANAGER.text()), mx + 3, 6, c.line());
        for (int i = 0; i < windows.size(); i++) {
            final DesktopWindow window = windows.get(i);
            final int y = 15 + i * ROW;
            TextWall.draw(g, font, TextWall.clip(font, this.desktop.titleOf(window), MANAGER_W - 10), mx + 6, y,
                    c.line());
            this.hits.add(new Hit(mx, y - 1, MANAGER_W, ROW, () -> {
                window.setMinimized(false);
                this.desktop.wm().focus(window);
            }));
        }
    }

    /**
     * CTWM as it comes up on a desktop {@code sw} wide: its workspace manager on the first workspace, and once
     * {@code icons} its Icon Manager too, with no window in either yet.
     */
    static void starting(final GuiGraphics g, final Font font, final int sw, final boolean icons) {
        final Colours c = PALETTE.get();
        workspaces(g, font, c, 0);
        if (icons) {
            final int mx = sw - MANAGER_W - 4;
            panel(g, c, mx, 4, MANAGER_W, 11 + ROW + 3);
            TextWall.draw(g, font, GameText.resolve(ICON_MANAGER.text()), mx + 3, 6, c.line());
        }
    }

    /** The root menu, over every window. */
    void renderMenu(final GuiGraphics g, final int sw, final int sh, final int lmx, final int lmy) {
        if (!this.menuOpen) {
            return;
        }
        final Colours c = PALETTE.get();
        final Font font = this.desktop.textFont();
        final List<Launcher> launchers = new ArrayList<>();
        for (final String id : CLIENTS) {
            final Launcher launcher = this.desktop.catalogue().find(l -> l.programId() != null
                    && l.programId().toString().equals(id));
            if (launcher != null) {
                launchers.add(launcher);
            }
        }
        final int h = 12 + (launchers.size() + 1) * ROW + 4;
        final int x = Math.min(this.menuX, sw - MENU_W - 4);
        final int y = Math.min(this.menuY, sh - h - 4);
        g.fill(x + 3, y + 3, x + MENU_W + 3, y + h + 3, c.shadow());
        panel(g, c, x, y, MENU_W, h);
        g.fill(x + 1, y + 1, x + MENU_W - 1, y + 11, c.current());
        TextWall.centered(g, font, GameText.resolve(MAIN_MENU.text()), x + MENU_W / 2, y + 2, c.line());
        int ry = y + 14;
        for (final Launcher launcher : launchers) {
            this.row(g, font, c, launcher.label(), x, ry, lmx, lmy, () -> this.run(launcher));
            ry += ROW;
        }
        this.row(g, font, c, GameText.resolve(EXIT.text()), x, ry, lmx, lmy, () -> {
            this.close();
            this.desktop.power().open();
        });
    }

    /** A click on either panel or on the menu; one anywhere else while the menu is up puts it away. */
    boolean click(final double mx, final double my) {
        for (final Hit hit : List.copyOf(this.hits)) {
            if (mx >= hit.x() && mx < hit.x() + hit.w() && my >= hit.y() && my < hit.y() + hit.h()) {
                hit.action().run();
                return true;
            }
        }
        if (this.menuOpen) {
            this.close();
            return true;
        }
        return false;
    }

    private void row(final GuiGraphics g, final Font font, final Colours c, final String label, final int x,
                     final int y, final int lmx, final int lmy, final Runnable action) {
        final boolean lit = lmx >= x && lmx < x + MENU_W && lmy >= y - 1 && lmy < y + ROW - 1;
        if (lit) {
            g.fill(x + 1, y - 1, x + MENU_W - 1, y + ROW - 1, c.line());
        }
        TextWall.draw(g, font, TextWall.clip(font, label, MENU_W - 8), x + 4, y, lit ? c.cell() : c.line());
        this.hits.addFirst(new Hit(x, y - 1, MENU_W, ROW, action));
    }

    private void run(final Launcher launcher) {
        this.close();
        this.desktop.opener().run(launcher);
    }

    /* The workspace manager's four boxes, the one that is up lit. */
    private static void workspaces(final GuiGraphics g, final Font font, final Colours c, final int up) {
        panel(g, c, 4, 4, NAMES.size() * (CELL_W + 2) + 2, CELL_H + 4);
        for (int i = 0; i < NAMES.size(); i++) {
            final int x = cellX(i);
            g.fill(x, 6, x + CELL_W, 6 + CELL_H, i == up ? c.current() : c.cell());
            outline(g, x, 6, CELL_W, CELL_H, c.line());
            TextWall.centered(g, font, NAMES.get(i), x + CELL_W / 2, 7, c.line());
        }
    }

    private static int cellX(final int workspace) {
        return 6 + workspace * (CELL_W + 2);
    }

    private static void panel(final GuiGraphics g, final Colours c, final int x, final int y, final int w,
                              final int h) {
        g.fill(x, y, x + w, y + h, c.face());
        outline(g, x, y, w, h, c.line());
    }

    private static void outline(final GuiGraphics g, final int x, final int y, final int w, final int h,
                                final int ink) {
        g.fill(x, y, x + w, y + 1, ink);
        g.fill(x, y + h - 1, x + w, y + h, ink);
        g.fill(x, y, x + 1, y + h, ink);
        g.fill(x + w - 1, y, x + w, y + h, ink);
    }

    /** Something drawn that a click lands on, and what it does. */
    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    /** CTWM's colours for its panels, as the palette above names them. */
    private record Colours(int face, int cell, int current, int line, int shadow) {
    }
}
