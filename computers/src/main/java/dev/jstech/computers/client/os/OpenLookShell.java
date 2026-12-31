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
import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * OpenWindows' desk on Solarix 2 (computers/docs/design/operating-systems.md), as the approved picture draws it: no
 * panel, the Workspace menu under the right button on the backdrop with its Programs and Utilities, and each window
 * put away lying as its icon, a grey box with its picture and its name, along the foot at the left.
 */
@PaletteHolder
@TextHolder
final class OpenLookShell {

    private final DesktopState desktop;
    /* Where each clickable thing was drawn last, with what clicking it does. */
    private final List<Hit> hits = new ArrayList<>();
    private boolean menuOpen;
    private int menuX;
    private int menuY;
    /* The submenu the Workspace menu has open, by its row: -1 for none. */
    private int submenu = -1;

    /** The menu's and the icons' colours, OPEN LOOK's greys and black. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/open_look",
            new Colours(0xFFCCCCCC, 0xFF000000, 0xFF404850, 0xFF3A5A9A, 0xFFFFFFFF));

    private static final TextKey WORKSPACE = TextKey.of("jsc.desktop.open_look.workspace", "Workspace");
    private static final TextKey PROGRAMS = TextKey.of("jsc.desktop.open_look.programs", "Programs");
    private static final TextKey UTILITIES = TextKey.of("jsc.desktop.open_look.utilities", "Utilities");
    private static final TextKey PROPERTIES = TextKey.of("jsc.desktop.open_look.properties", "Properties...");
    private static final TextKey HELP = TextKey.of("jsc.desktop.open_look.help", "Help...");
    private static final TextKey INTRO = TextKey.of("jsc.desktop.open_look.intro", "Desktop Intro...");
    private static final TextKey EXIT = TextKey.of("jsc.desktop.open_look.exit", "Exit...");

    /* The programs under Programs, the DeskSet's, in the order Sun's menus listed them. */
    private static final List<String> DESKSET = List.of("jsc:files", "jsc:command_prompt", "jsc:editor",
            "jsc:calculator");
    /* What the menu's own rows open, and with the DeskSet everything of it that is not under Utilities. */
    private static final String SETTINGS = "jsc:settings";
    private static final String HELP_VIEWER = "jsc:help_viewer";
    private static final Set<String> IN_THE_MENU = Set.of("jsc:files", "jsc:command_prompt", "jsc:editor",
            "jsc:calculator", SETTINGS, HELP_VIEWER);
    private static final String[] PIN = {".##...", "#..###", ".##..."};
    private static final int MENU_W = 96;
    private static final int ROW = 9;
    private static final int ICON_W = 36;
    private static final int ICON_H = 33;
    private static final int ROWS_PROGRAMS = 0;
    private static final int ROWS_UTILITIES = 1;

    OpenLookShell(final DesktopState desktop) {
        this.desktop = desktop;
    }

    boolean menuOpen() {
        return this.menuOpen;
    }

    void close() {
        this.menuOpen = false;
        this.submenu = -1;
    }

    /** The Workspace menu opened where the right button went down. */
    void openWorkspace(final int x, final int y) {
        this.menuOpen = true;
        this.menuX = x;
        this.menuY = y;
        this.submenu = -1;
    }

    /** The icons of the windows put away, along the foot at the left. */
    void render(final GuiGraphics g, final int sw, final int sh, final int lmx, final int lmy) {
        this.hits.clear();
        final Colours c = PALETTE.get();
        final Font font = this.desktop.textFont();
        int x = 4;
        final int y = sh - ICON_H - 4;
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (window.dialog() || !window.minimized()) {
                continue;
            }
            g.fill(x, y, x + ICON_W, y + ICON_H, c.face());
            outline(g, x, y, ICON_W, ICON_H, c.line());
            final ResourceLocation program = this.desktop.programIdFor(window.appKey());
            ProgramIcons.draw(g, x + (ICON_W - 16) / 2, y + 3, 16, 16, program, "cde");
            TextWall.centered(g, font, TextWall.clip(font, this.desktop.titleOf(window), ICON_W - 4),
                    x + ICON_W / 2, y + ICON_H - 9, c.line());
            this.hits.add(new Hit(x, y, ICON_W, ICON_H, () -> {
                window.setMinimized(false);
                this.desktop.wm().focus(window);
            }));
            x += ICON_W + 6;
        }
    }

    /** The Workspace menu and its open submenu, over every window. */
    void renderMenu(final GuiGraphics g, final int sw, final int sh, final int lmx, final int lmy) {
        if (!this.menuOpen) {
            return;
        }
        final Colours c = PALETTE.get();
        final Font font = this.desktop.textFont();
        final List<Launcher> utilities = this.utilities();
        final List<Row> rows = new ArrayList<>();
        rows.add(new Row(GameText.resolve(PROGRAMS.text()), true, () -> this.submenu = ROWS_PROGRAMS));
        // A machine with nothing more than the DeskSet has no Utilities, rather than an empty menu of them.
        if (!utilities.isEmpty()) {
            rows.add(new Row(GameText.resolve(UTILITIES.text()), true, () -> this.submenu = ROWS_UTILITIES));
        }
        rows.add(new Row(GameText.resolve(PROPERTIES.text()), false, () -> this.open(SETTINGS)));
        rows.add(new Row(GameText.resolve(HELP.text()), false, () -> this.open(HELP_VIEWER)));
        rows.add(new Row(GameText.resolve(INTRO.text()), false, () -> this.open(HELP_VIEWER)));
        rows.add(new Row(GameText.resolve(EXIT.text()), false, () -> {
            this.close();
            this.desktop.power().open();
        }));
        final int h = 16 + rows.size() * ROW + 4;
        final int x = Math.min(this.menuX, sw - MENU_W - 4);
        final int y = Math.min(this.menuY, sh - h - 4);
        box(g, c, x, y, MENU_W, h);
        pattern(g, PIN, x + 4, y + 5, c.line());
        TextWall.centered(g, font, GameText.resolve(WORKSPACE.text()), x + MENU_W / 2, y + 4, c.line());
        g.fill(x + 2, y + 13, x + MENU_W - 2, y + 14, c.line());
        for (int i = 0; i < rows.size(); i++) {
            final Row row = rows.get(i);
            final int ry = y + 17 + i * ROW;
            final boolean lit = i == this.submenu
                    || lmx >= x && lmx < x + MENU_W && lmy >= ry - 1 && lmy < ry + ROW - 1;
            if (lit) {
                g.fill(x + 2, ry - 1, x + MENU_W - 2, ry + ROW - 1, c.lit());
            }
            TextWall.draw(g, font, row.label(), x + 6, ry, lit ? c.litInk() : c.line());
            if (row.more()) {
                TextWall.draw(g, font, ">", x + MENU_W - 9, ry, lit ? c.litInk() : c.line());
            }
            this.hits.addFirst(new Hit(x, ry - 1, MENU_W, ROW, row.action()));
        }
        if (this.submenu >= 0) {
            final List<Launcher> launchers = this.submenu == ROWS_PROGRAMS ? this.deskSet() : utilities;
            // As many to a column as the glass is tall for, and as many columns as they take.
            final int most = Math.max(1, (sh - 16) / ROW);
            final int columns = Math.max(1, (launchers.size() + most - 1) / most);
            final int down = Math.min(launchers.size(), most);
            final int shH = down * ROW + 6;
            final int sx = Math.max(4, Math.min(x + MENU_W - 2, sw - columns * MENU_W - 4));
            final int sy = Math.max(4, Math.min(y + 14 + this.submenu * ROW, sh - shH - 4));
            box(g, c, sx, sy, columns * MENU_W, shH);
            for (int i = 0; i < launchers.size(); i++) {
                final Launcher launcher = launchers.get(i);
                final int rx = sx + i / most * MENU_W;
                final int ry = sy + 3 + i % most * ROW;
                final boolean lit = lmx >= rx && lmx < rx + MENU_W && lmy >= ry - 1 && lmy < ry + ROW - 1;
                if (lit) {
                    g.fill(rx + 2, ry - 1, rx + MENU_W - 2, ry + ROW - 1, c.lit());
                }
                TextWall.draw(g, font, TextWall.clip(font, launcher.label(), MENU_W - 10), rx + 6, ry,
                        lit ? c.litInk() : c.line());
                this.hits.addFirst(new Hit(rx, ry - 1, MENU_W, ROW, () -> this.run(launcher)));
            }
        }
    }

    /* The DeskSet, as much of it as the machine has. */
    private List<Launcher> deskSet() {
        final List<Launcher> out = new ArrayList<>();
        for (final String id : DESKSET) {
            final Launcher launcher = this.launcherOf(id);
            if (launcher != null) {
                out.add(launcher);
            }
        }
        return out;
    }

    /* Everything else the machine can start that the menu has no row of its own for: its tools and what was put on. */
    private List<Launcher> utilities() {
        final List<Launcher> out = new ArrayList<>();
        for (final Launcher launcher : this.desktop.catalogue().all()) {
            if (launcher.programId() == null || !IN_THE_MENU.contains(launcher.programId().toString())) {
                out.add(launcher);
            }
        }
        return out;
    }

    @Nullable
    private Launcher launcherOf(final String id) {
        return this.desktop.catalogue().find(l -> l.programId() != null && l.programId().toString().equals(id));
    }

    /** A click on the menu or on an icon; one anywhere else while the menu is up puts it away. */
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

    private void open(final String id) {
        final Launcher launcher = this.launcherOf(id);
        if (launcher != null) {
            this.run(launcher);
        } else {
            this.close();
        }
    }

    private void run(final Launcher launcher) {
        this.close();
        this.desktop.opener().run(launcher);
    }

    private static void box(final GuiGraphics g, final Colours c, final int x, final int y, final int w,
                            final int h) {
        g.fill(x + 3, y + 3, x + w + 3, y + h + 3, c.shadow());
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

    private static void pattern(final GuiGraphics g, final String[] rows, final int x, final int y, final int ink) {
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                if (rows[row].charAt(col) == '#') {
                    g.fill(x + col, y + row, x + col + 1, y + row + 1, ink);
                }
            }
        }
    }

    /** A row of the Workspace menu: its words, whether it opens a submenu, and what choosing it does. */
    private record Row(String label, boolean more, Runnable action) {
    }

    /** Something drawn that a click lands on, and what it does. */
    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    /** OPEN LOOK's colours for the desk, as the palette above names them. */
    private record Colours(int face, int line, int shadow, int lit, int litInk) {
    }
}
