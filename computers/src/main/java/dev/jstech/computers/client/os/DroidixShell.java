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
import java.util.Locale;
import java.util.Map;
import java.util.function.ToIntFunction;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/**
 * Droidix on the PC (computers/docs/design/operating-systems.md), as the approved picture draws it: the shelf along the
 * foot, the launcher's ring at its left, the pinned and the open apps in its middle each on its tile, and the status
 * and the clock at its right; the launcher rising from the ring, Doodle's search across its top over the grid of the
 * apps the PC has.
 */
@PaletteHolder
@TextHolder
final class DroidixShell {

    private final DesktopState desktop;
    /* Where each clickable thing was drawn last, with what clicking it does. */
    private final List<Hit> hits = new ArrayList<>();
    private boolean launcherOpen;
    private String search = "";

    /** The shelf's and the launcher's colours, as the approved picture draws them. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/droidix",
            new Colours(0xFF1D2226, 0xFFE8EAED, 0xFF2A2F33, 0xFF3A4045, 0xFFC4C7C5, 0xFFE3E3E3, 0xFF3C4043,
                    0xFF5F6368, 0xFF4285F4, 0xFFDB4437, 0xFFF4C20D, 0xFF0F9D58, 0xFFE8B84A, 0xFF00897B, 0xFF1A73E8,
                    0xFFF9AB00, 0xFFFFFFFF));
    private static final TextKey SEARCH = TextKey.of("jsc.desktop.droidix.search", "Search your PC, apps and the web");
    /* The apps pinned to the shelf, in its order, when the PC has them. */
    private static final List<String> PINNED = List.of("jsc:files", "jsc:settings", "jsc:network", "jsc:messenger");
    /* Each app's tile: its colour and the white mark on it, as Doodle draws its apps. */
    private static final Map<String, Tile> TILES = Map.of(
            "jsc:files", new Tile(Colours::amber, "####....", "########", "#......#", "#......#", "########"),
            "jsc:settings", new Tile(Colours::grey, ".#.#.", "#####", ".#.#.", "#####", ".#.#."),
            "jsc:network", new Tile(Colours::teal, "#...#", ".#.#.", "..#..", ".#.#.", "#...#"),
            "jsc:messenger", new Tile(Colours::deepBlue, "#####", "#...#", "#...#", "##..#", "#...."),
            "jsc:crypto_wallet", new Tile(Colours::gold, ".###.", "#.#.#", ".###.", "#.#.#", ".###."),
            "jsc:calculator", new Tile(Colours::blue, "#####", "#.#.#", "#####", "#.#.#", "#####"));
    private static final Tile OTHER = new Tile(Colours::grey, "#####", "#...#", "#...#", "#...#", "#####");
    private static final String[] RING = {".###.", "#...#", "#.#.#", "#...#", ".###."};
    private static final String[] SIGNAL = {".....#", "....##", "...###", "..####", ".#####", "######"};
    private static final int SHELF_TILE = 12;
    private static final int SHELF_STEP = 16;
    private static final int LAUNCHER_W = 170;
    private static final int LAUNCHER_H = 180;
    private static final int GRID_COLUMNS = 3;
    private static final int CELL_W = 52;
    private static final int CELL_H = 34;
    private static final int GRID_TILE = 16;

    DroidixShell(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** Whether the launcher is up, which takes the typing for its search. */
    boolean launcherOpen() {
        return this.launcherOpen;
    }

    /** The launcher put away. */
    void close() {
        this.launcherOpen = false;
        this.search = "";
    }

    /** The shelf along the foot of the screen. */
    void render(final GuiGraphics g, final int sw, final int sh, final int lmx, final int lmy) {
        this.hits.clear();
        final Colours c = PALETTE.get();
        final Font font = this.desktop.textFont();
        final int top = sh - DesktopScreen.TASKBAR_H;
        g.fill(0, top, sw, sh, c.shelf());
        final int mid = top + DesktopScreen.TASKBAR_H / 2;
        if (this.launcherOpen || lmx >= 2 && lmx < 16 && lmy >= top) {
            g.fill(2, top + 1, 16, sh - 1, c.lit());
        }
        pattern(g, RING, 5, mid - 2, c.ink(), 1);
        this.hits.add(new Hit(2, top, 14, DesktopScreen.TASKBAR_H, this::toggle));
        final List<Launcher> shelf = this.shelf();
        int x = sw / 2 - shelf.size() * SHELF_STEP / 2;
        final DesktopWindow front = this.desktop.wm().focused();
        for (final Launcher launcher : shelf) {
            final int ty = mid - SHELF_TILE / 2;
            tile(g, TILES.getOrDefault(String.valueOf(launcher.programId()), OTHER), x, ty, SHELF_TILE, 1);
            final DesktopWindow window = this.windowOf(launcher);
            if (window != null) {
                final int lineW = window == front ? 8 : 3;
                g.fill(x + (SHELF_TILE - lineW) / 2, sh - 2, x + (SHELF_TILE + lineW) / 2, sh - 1, c.ink());
            }
            this.hits.add(new Hit(x, top, SHELF_TILE, DesktopScreen.TASKBAR_H, () -> this.run(launcher)));
            x += SHELF_STEP;
        }
        final String clock = this.desktop.prefs().clockText();
        final int clockX = sw - 6 - TextWall.width(font, clock);
        TextWall.draw(g, font, clock, clockX, mid - 3, c.ink());
        g.fill(clockX - 13, mid - 3, clockX - 5, mid + 3, c.ink());
        g.fill(clockX - 5, mid - 1, clockX - 4, mid + 1, c.ink());
        pattern(g, SIGNAL, clockX - 22, mid - 3, c.ink(), 1);
    }

    /** The launcher over the desk, when it is up. */
    void renderLauncher(final GuiGraphics g, final int sh, final int lmx, final int lmy) {
        if (!this.launcherOpen) {
            return;
        }
        final Colours c = PALETTE.get();
        final Font font = this.desktop.textFont();
        final int x0 = 6;
        final int y1 = sh - DesktopScreen.TASKBAR_H - 4;
        final int y0 = Math.max(4, y1 - LAUNCHER_H);
        g.fill(x0, y0, x0 + LAUNCHER_W, y1, c.launcher());
        g.fill(x0 + 7, y0 + 7, x0 + LAUNCHER_W - 7, y0 + 20, c.field());
        final int[] doodle = {c.blue(), c.red(), c.yellow(), c.green()};
        for (int i = 0; i < doodle.length; i++) {
            g.fill(x0 + 12 + i * 2, y0 + 10, x0 + 14 + i * 2, y0 + 17, doodle[i]);
        }
        final String said = this.search.isEmpty() ? GameText.resolve(SEARCH.text()) : this.search + "_";
        TextWall.draw(g, font, TextWall.clip(font, said, LAUNCHER_W - 40), x0 + 25, y0 + 11, c.fieldText());
        final List<Launcher> apps = this.matching();
        for (int i = 0; i < apps.size(); i++) {
            final Launcher launcher = apps.get(i);
            final int cx = x0 + 8 + (i % GRID_COLUMNS) * CELL_W;
            final int cy = y0 + 28 + (i / GRID_COLUMNS) * CELL_H;
            if (cy + CELL_H > y1) {
                break;
            }
            if (lmx >= cx && lmx < cx + CELL_W && lmy >= cy && lmy < cy + CELL_H) {
                g.fill(cx, cy, cx + CELL_W, cy + CELL_H - 2, c.lit());
            }
            tile(g, TILES.getOrDefault(String.valueOf(launcher.programId()), OTHER), cx + (CELL_W - GRID_TILE) / 2,
                    cy + 3, GRID_TILE, 2);
            TextWall.centered(g, font, TextWall.clip(font, launcher.label(), CELL_W - 2), cx + CELL_W / 2,
                    cy + GRID_TILE + 6, c.label());
            this.hits.add(new Hit(cx, cy, CELL_W, CELL_H, () -> this.run(launcher)));
        }
        this.hits.add(new Hit(x0, y0, LAUNCHER_W, y1 - y0, () -> { }));
    }

    /** A click on the shelf or the launcher; one anywhere else while the launcher is up puts it away. */
    boolean click(final double mx, final double my, final int sh) {
        for (final Hit hit : List.copyOf(this.hits)) {
            if (mx >= hit.x() && mx < hit.x() + hit.w() && my >= hit.y() && my < hit.y() + hit.h()) {
                hit.action().run();
                return true;
            }
        }
        if (this.launcherOpen) {
            this.close();
            return true;
        }
        return my >= sh - DesktopScreen.TASKBAR_H;
    }

    /** A letter typed into the launcher's search, while it is up. */
    boolean typed(final char letter) {
        if (!this.launcherOpen) {
            return false;
        }
        if (letter >= ' ' && letter != 127 && this.search.length() < 40) {
            this.search += letter;
        }
        return true;
    }

    /** A key while the launcher is up: Enter opens the first app found, Backspace takes a letter, Escape closes. */
    boolean key(final int key) {
        if (!this.launcherOpen) {
            return false;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
        } else if (key == GLFW.GLFW_KEY_BACKSPACE && !this.search.isEmpty()) {
            this.search = this.search.substring(0, this.search.length() - 1);
        } else if ((key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) && !this.matching().isEmpty()) {
            this.run(this.matching().getFirst());
        }
        return true;
    }

    private void toggle() {
        if (this.launcherOpen) {
            this.close();
        } else {
            this.launcherOpen = true;
        }
    }

    /* An app opened, or its window brought to the front when it is open already; the launcher goes. */
    private void run(final Launcher launcher) {
        this.close();
        final DesktopWindow window = this.windowOf(launcher);
        if (window != null) {
            this.desktop.wm().focus(window);
            return;
        }
        this.desktop.opener().run(launcher);
    }

    /* The window that app has up, or null when it has none. */
    private DesktopWindow windowOf(final Launcher launcher) {
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (!window.dialog() && window.appKey().equals(launcher.key())) {
                return window;
            }
        }
        return null;
    }

    /* The apps on the shelf: the pinned ones the PC has, then any other with a window up. */
    private List<Launcher> shelf() {
        final List<Launcher> out = new ArrayList<>();
        for (final String pinned : PINNED) {
            final Launcher launcher = this.desktop.catalogue().find(l -> l.programId() != null
                    && l.programId().toString().equals(pinned));
            if (launcher != null) {
                out.add(launcher);
            }
        }
        for (final Launcher launcher : this.desktop.catalogue().all()) {
            if (!out.contains(launcher) && this.windowOf(launcher) != null) {
                out.add(launcher);
            }
        }
        return out;
    }

    /* The apps the launcher lists: every one the PC has, or those whose name holds what is typed in its search. */
    private List<Launcher> matching() {
        final String wanted = this.search.toLowerCase(Locale.ROOT);
        final List<Launcher> out = new ArrayList<>();
        for (final Launcher launcher : this.desktop.catalogue().all()) {
            if (launcher.programId() != null && launcher.label().toLowerCase(Locale.ROOT).contains(wanted)) {
                out.add(launcher);
            }
        }
        return out;
    }

    private static void tile(final GuiGraphics g, final Tile tile, final int x, final int y, final int size,
                             final int scale) {
        final Colours c = PALETTE.get();
        g.fill(x, y, x + size, y + size, tile.colour().applyAsInt(c));
        final int w = tile.rows()[0].length() * scale;
        final int h = tile.rows().length * scale;
        pattern(g, tile.rows(), x + (size - w) / 2, y + (size - h) / 2, c.mark(), scale);
    }

    private static void pattern(final GuiGraphics g, final String[] rows, final int x, final int y, final int ink,
                                final int scale) {
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                if (rows[row].charAt(col) == '#') {
                    g.fill(x + col * scale, y + row * scale, x + (col + 1) * scale, y + (row + 1) * scale, ink);
                }
            }
        }
    }

    /** An app's tile: its colour and its white mark, a pixel to a cell. */
    private record Tile(ToIntFunction<Colours> colour, String... rows) {
    }

    /** Something drawn that a click lands on, and what it does. */
    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    /** The shelf's and the launcher's colours, as the palette above names them. */
    private record Colours(int shelf, int ink, int launcher, int field, int fieldText, int label, int lit, int grey,
                           int blue, int red, int yellow, int green, int amber, int teal, int deepBlue, int gold,
                           int mark) {
    }
}
