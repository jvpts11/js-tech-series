/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.MachinePowerPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * How the Linux desktops open their programs: KDE's Kickoff, Cinnamon's Mint menu, GNOME's overview.
 *
 * <p>Three desktops, three answers to the same question, and none of them looks like the others. KDE puts a
 * places column beside an app list with a session footer under it. Cinnamon rails its favourites down the
 * left, then categories, then the list. GNOME does not have a menu at all: it covers the whole desktop with
 * an overview, with a search field, the workspaces and a grid of everything. Getting each of them right is
 * the point of shipping several desktops rather than one with three colour schemes.
 *
 * <p>Each is drawn and clicked in the same place, so the rectangle a player sees is the rectangle they hit.
 * That pairing is the reason these live together rather than with the panels they hang off: a menu that is
 * drawn in one file and hit-tested in another drifts, and what drifts is where the click lands.
 *
 * <p>Their colours are the palettes {@code jsc:launcher/kde}, {@code jsc:launcher/gnome} and
 * {@code jsc:launcher/cinnamon}.
 */
@PaletteHolder
final class LinuxLaunchers {

    private final DesktopState desktop;
    /** The category Cinnamon's menu lists, by its place in the column; nought is All, and the menu opens on it. */
    private int cinnamonChosen;
    /** The place Kickoff lists, by its place in the column; nought is Favorites, and the menu opens on it. */
    private int kdeChosen;

    /** KDE Plasma: a Kickoff-style launcher (places column left, app list right, header, session footer). */
    static final int KDE_MENU_W = 214;
    static final int KDE_SIDE_W = 74;
    static final int KDE_HEADER_H = 26;
    static final int KDE_ROW_H = 16;
    static final int KDE_FOOTER_H = 16;
    static final int KDE_PLACE_H = 14;

    /** Cinnamon: the Mint menu (favourites rail, categories, app list with a search box). */
    static final int CIN_MENU_W = 236;
    static final int CIN_RAIL_W = 30;
    static final int CIN_CATS_W = 84;
    static final int CIN_HEADER_H = 22;
    static final int CIN_ROW_H = 16;

    /** GNOME: the Activities overview (search, workspace strip, app grid). */
    static final int GN_COLS = 6;
    static final int GN_TILE_W = 40;
    static final int GN_TILE_H = 34;
    private static final int GN_RESULT_H = 16;
    /** What the workspace strip takes over the grid, its gap with it. */
    private static final int GN_STRIP_H = 42;

    /** Kickoff's places column and Cinnamon's categories, top to bottom; the first of each is the one shown. */
    private static final List<TextKey> KDE_PLACES =
            List.of(DesktopTexts.FAVORITES, DesktopTexts.ALL_APPS, DesktopTexts.SYSTEM, DesktopTexts.UTILITIES);
    /** Where each program is filed in Cinnamon's categories, by the path of its id; one named nowhere is an accessory. */
    private static final Map<String, TextKey> CIN_FILED = cinnamonFiling();
    /** The quit button at the foot of Cinnamon's favourites rail: its height, and the power sign drawn on it. */
    private static final int CIN_QUIT_H = 20;
    private static final String[] CIN_QUIT_SIGN = {
        "....#....",
        "..#.#.#..",
        ".#..#..#.",
        "#...#...#",
        "#.......#",
        "#.......#",
        ".#.....#.",
        "..#...#..",
        "...###..."
    };
    private static final List<TextKey> CIN_CATEGORIES = List.of(DesktopTexts.ALL, DesktopTexts.ACCESSORIES,
            DesktopTexts.OFFICE, DesktopTexts.SYSTEM, DesktopTexts.PREFERENCES);

    private static final Palette<Kickoff> KDE = Palettes.declare(JsComputers.MODID, "launcher/kde",
            new Kickoff(0x40000000, 0xFF1B1E24, 0xFF31363B, 0xFFEFF0F1, 0xFF8A9199, 0xFF232629,
                    0xFFFFFFFF, 0xFFBDC3C7, 0x443DAEE9));
    private static final Palette<Overview> GNOME = Palettes.declare(JsComputers.MODID, "launcher/gnome",
            new Overview(0xD00F0F14, 0x33FFFFFF, 0xFFB8BBC8, 0xFFFFFFFF, 0x33FFFFFF, 0xFFFFFFFF, 0xFFF6F5F4,
                    0x22FFFFFF, 0x33FFFFFF, 0x66000000));
    private static final Palette<MintMenu> CINNAMON = Palettes.declare(JsComputers.MODID, "launcher/cinnamon",
            new MintMenu(0x40000000, 0xFF1F1F1F, 0xFF2F2F2F, 0xFF262626, 0x3369B03B, 0xFF3A3A3A,
                    0xFFFFFFFF, 0xFFBDBDBD, 0xFF222222, 0xFF444444, 0xFF9A9A9A, 0xFFE8E8E8));

    LinuxLaunchers(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** KDE Plasma's Kickoff: a dark two-pane launcher with a places column, an app list and a session footer. */
    void renderKde(final GuiGraphics g, final int tbY) {
        final Kickoff c = KDE.get();
        final int x = desktop.start().left();
        final int w = KDE_MENU_W;
        final int h = desktop.start().height();
        final int y = tbY - h;
        g.fill(x + 2, y + 3, x + w + 2, y + h + 3, c.shadow());
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, c.border());
        g.fill(x, y, x + w, y + h, c.fill());
        // Header: the user and the search, which typing goes to at once.
        g.fill(x + 6, y + 6, x + 20, y + 20, desktop.themeColours().startButton());
        Draw.text(g, desktop.textFont(), desktop.accountLabel(), x + 26, y + 6, c.ink());
        final String typed = desktop.start().searchText();
        Draw.text(g, desktop.textFont(), typed.isEmpty() ? words(DesktopTexts.TYPE_TO_SEARCH_MORE) : typed, x + 26,
                y + 15, typed.isEmpty() ? c.hint() : c.ink());
        // Side column: places.
        final int bodyTop = y + KDE_HEADER_H;
        final int bodyBot = y + h - KDE_FOOTER_H;
        g.fill(x, bodyTop, x + KDE_SIDE_W, bodyBot, c.side());
        for (int i = 0; i < KDE_PLACES.size(); i++) {
            final int py = bodyTop + 4 + i * KDE_PLACE_H;
            // What is typed is looked for in every place, so none is lit meanwhile.
            final boolean up = i == kdeChosen && typed.isEmpty();
            if (up) {
                g.fill(x, py - 2, x + KDE_SIDE_W, py + 10, desktop.themeColours().startButton());
            } else if (desktop.hoverIn(x, py - 2, KDE_SIDE_W, KDE_PLACE_H)) {
                g.fill(x, py - 2, x + KDE_SIDE_W, py + 10, c.rowHover());
            }
            Draw.text(g, desktop.textFont(), words(KDE_PLACES.get(i)), x + 8, py, up ? c.chosen() : c.muted());
        }
        // App list: as many as the launcher has room for, from where the wheel turned it.
        int my = bodyTop + 4;
        final int listX = x + KDE_SIDE_W + 4;
        final int listW = w - KDE_SIDE_W - 8;
        final List<Launcher> all = kdeShown();
        if (all.isEmpty()) {
            Draw.text(g, desktop.textFont(), words(DesktopTexts.NO_RESULTS), listX + 4, my + 4, c.hint());
        }
        final int shown = kdeRowsShown(all.size());
        final int first = desktop.start().firstRow(all.size(), shown);
        for (int i = first; i < first + shown; i++) {
            final Launcher l = all.get(i);
            final boolean hov = desktop.hoverIn(listX, my, listW, KDE_ROW_H);
            if (hov) {
                g.fill(listX, my, listX + listW, my + KDE_ROW_H, c.rowHover());
            }
            ProgramIcons.draw(g, listX + 2, my, 16, KDE_ROW_H, l.programId(), desktop.icons());
            Draw.text(g, desktop.textFont(), desktop.shorten(l.label(), 18), listX + 22, my + 4, c.ink());
            my += KDE_ROW_H;
        }
        desktop.start().drawThumb(g, listX + listW + 1, bodyTop + 4, shown * KDE_ROW_H, all.size(), shown,
                c.muted());
        // Footer: session actions.
        g.fill(x, bodyBot, x + w, y + h, c.side());
        final String again = words(DesktopTexts.RESTART);
        final boolean againHov = desktop.hoverIn(x + 4, bodyBot, desktop.textFont().width(again) + 8, KDE_FOOTER_H);
        Draw.text(g, desktop.textFont(), again, x + 8, bodyBot + 4, againHov ? c.chosen() : c.muted());
        final String off = words(DesktopTexts.START_SHUT_DOWN);
        final int offX = x + w - desktop.textFont().width(off) - 8;
        final boolean offHov = desktop.hoverBelowRight(bodyBot, offX - 4, x + w);
        Draw.text(g, desktop.textFont(), off, offX, bodyBot + 4, offHov ? c.chosen() : c.muted());
    }

    boolean clickKde(final int mx, final int my, final int tbY) {
        final int x = desktop.start().left();
        final int w = KDE_MENU_W;
        final int h = desktop.start().height();
        final int y = tbY - h;
        if (mx < x || mx > x + w || my < y || my > y + h) {
            return false;
        }
        final int bodyTop = y + KDE_HEADER_H;
        final int bodyBot = y + h - KDE_FOOTER_H;
        if (my >= bodyBot) {
            if (mx >= x + w - desktop.textFont().width(words(DesktopTexts.START_SHUT_DOWN)) - 12) {
                desktop.power().open();
                desktop.start().close();
            } else if (mx < x + 12 + desktop.textFont().width(words(DesktopTexts.RESTART))) {
                desktop.start().close();
                desktop.cyclePower(MachinePowerPayload.ACTION_RESTART);
            }
            return true;
        }
        if (mx < x + KDE_SIDE_W) {
            final int row = Math.floorDiv(my - (bodyTop + 2), KDE_PLACE_H);
            if (row >= 0 && row < KDE_PLACES.size()) {
                desktop.start().searchAgain();
                kdeChosen = row;
            }
            return true;
        }
        if (my >= bodyTop + 4 && mx >= x + KDE_SIDE_W + 4) {
            final List<Launcher> all = kdeShown();
            final int shown = kdeRowsShown(all.size());
            final int row = (my - (bodyTop + 4)) / KDE_ROW_H;
            if (row < shown) {
                desktop.start().choose(all.get(desktop.start().firstRow(all.size(), shown) + row));
                desktop.start().close();
            }
        }
        return true;
    }

    /** How many programs Kickoff's list holds, of the place chosen or of what was typed. */
    int kdeCount() {
        return kdeShown().size();
    }

    /** The middle of the place {@code row} of Kickoff's column, for a test. */
    int[] kdePlacePoint(final int row, final int tbY) {
        return new int[] {desktop.start().left() + KDE_SIDE_W / 2, tbY - desktop.start().height() + KDE_HEADER_H + 4
                + row * KDE_PLACE_H + KDE_PLACE_H / 2 - 2};
    }

    /** The middle of {@code target}'s row in Kickoff's list, for a test; null when the list does not show it. */
    @Nullable
    int[] kdePoint(final Launcher target, final int tbY) {
        final List<Launcher> all = kdeShown();
        final int shown = kdeRowsShown(all.size());
        final int row = all.indexOf(target) - desktop.start().firstRow(all.size(), shown);
        if (!all.contains(target) || row < 0 || row >= shown) {
            return null;
        }
        return new int[] {desktop.start().left() + KDE_SIDE_W + 40, tbY - desktop.start().height() + KDE_HEADER_H + 4
                + row * KDE_ROW_H + KDE_ROW_H / 2};
    }

    /* How many of the {@code count} programs Kickoff's list holds it shows at once, sized as the menu is by all. */
    private int kdeRowsShown(final int count) {
        return Math.min(count, desktop.start().kdeRows());
    }

    /*
     * The programs Kickoff's list shows: what was typed, looked for in every program; or the place chosen, Favorites
     * the everyday ones, and the others every program, the system's own tools or the rest, by name.
     */
    private List<Launcher> kdeShown() {
        if (!desktop.start().searchText().isBlank()) {
            return desktop.start().filtered();
        }
        final TextKey place = KDE_PLACES.get(kdeChosen);
        if (place == DesktopTexts.FAVORITES) {
            return desktop.start().everyday();
        }
        final List<Launcher> out = new ArrayList<>();
        for (final Launcher l : desktop.launcherList()) {
            final TextKey filed = CIN_FILED.getOrDefault(l.programId().getPath(), DesktopTexts.ACCESSORIES);
            final boolean ofTheSystem = filed == DesktopTexts.SYSTEM || filed == DesktopTexts.PREFERENCES;
            if (place == DesktopTexts.ALL_APPS || ofTheSystem == (place == DesktopTexts.SYSTEM)) {
                out.add(l);
            }
        }
        out.sort(Comparator.comparing(l -> l.label().toLowerCase(Locale.ROOT)));
        return out;
    }

    /**
     * GNOME's Activities overview: a translucent layer over the desktop with a search box, a workspace strip,
     * the app grid (or the search results) and a dash of the first few apps along the bottom.
     */
    void renderGnomeOverview(final GuiGraphics g) {
        final Overview c = GNOME.get();
        final int sw = desktop.view().width();
        final int sh = desktop.view().height();
        final int top = DesktopScreen.TASKBAR_H;
        g.fill(0, top, sw, sh, c.shade());
        // Search box.
        final int fieldW = Math.min(180, sw - 40);
        final int fieldX = (sw - fieldW) / 2;
        final int fieldY = top + 8;
        g.fill(fieldX, fieldY, fieldX + fieldW, fieldY + 14, c.field());
        final String q = desktop.start().searchText();
        if (q.isEmpty()) {
            final String hint = words(DesktopTexts.TYPE_TO_SEARCH);
            Draw.text(g, desktop.textFont(), hint,
                    fieldX + (fieldW - desktop.textFont().width(hint)) / 2, fieldY + 3, c.hint());
        } else {
            Draw.text(g, desktop.textFont(), desktop.shorten(q, (fieldW - 8) / 6),
                    fieldX + 6, fieldY + 3, c.ink());
        }
        final List<Launcher> filtered = desktop.start().filtered();
        int contentTop = fieldY + 22;
        if (q.isEmpty()) {
            contentTop = drawWorkspaceStrip(g, sw, contentTop);
            drawAppGrid(g, sw, contentTop, filtered);
            drawDash(g, sw, sh);
        } else {
            drawSearchResults(g, fieldX, fieldW, contentTop, filtered);
        }
    }

    boolean clickGnomeOverview(final int mx, final int my) {
        final int sw = desktop.view().width();
        final int sh = desktop.view().height();
        final int top = DesktopScreen.TASKBAR_H;
        if (my < top) {
            return false; // the top bar handles its own clicks
        }
        final int fieldW = Math.min(180, sw - 40);
        final int fieldX = (sw - fieldW) / 2;
        final int fieldY = top + 8;
        final List<Launcher> filtered = desktop.start().filtered();
        if (!desktop.start().searchText().isEmpty()) {
            return clickSearchResults(mx, my, fieldX, fieldW, fieldY, filtered);
        }
        final int gridTop = fieldY + 22 + GN_STRIP_H;
        final int gridX = (sw - GN_COLS * GN_TILE_W) / 2;
        if (my >= gridTop && mx >= gridX && mx < gridX + GN_COLS * GN_TILE_W) {
            final int[] rows = gnomeRows();
            final int col = (mx - gridX) / GN_TILE_W;
            final int row = (my - gridTop) / GN_TILE_H;
            final int idx = (row + desktop.start().firstRow(rows[0], rows[1])) * GN_COLS + col;
            if (idx < filtered.size() && row < rows[1]) {
                desktop.start().choose(filtered.get(idx));
                desktop.start().close();
                return true;
            }
        }
        final int dashN = Math.min(5, desktop.launcherList().size());
        final int dashW = dashN * 22 + 8;
        final int dashX = (sw - dashW) / 2;
        final int dashY = sh - 24;
        if (my >= dashY && my < dashY + 20 && mx >= dashX && mx < dashX + dashW) {
            final int idx = (mx - dashX - 4) / 22;
            if (idx >= 0 && idx < dashN) {
                desktop.start().choose(idx);
                desktop.start().close();
            }
            return true;
        }
        if (my >= fieldY && my < fieldY + 14) {
            return true; // the search box keeps the overview open
        }
        desktop.start().close(); // clicking the overview backdrop leaves it, as GNOME does
        return true;
    }

    /** Cinnamon's Mint menu: a favourites rail, a categories column and the app list with a search hint. */
    void renderCinnamon(final GuiGraphics g, final int tbY) {
        final MintMenu c = CINNAMON.get();
        final int x = desktop.start().left();
        final int w = CIN_MENU_W;
        final int h = desktop.start().height();
        final int y = tbY - h;
        g.fill(x + 2, y + 3, x + w + 2, y + h + 3, c.shadow());
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, c.border());
        g.fill(x, y, x + w, y + h, c.fill());
        // Favourites rail: the first apps as icons.
        g.fill(x, y, x + CIN_RAIL_W, y + h, c.rail());
        final List<Launcher> all = desktop.launcherList();
        final int favN = Math.min(4, all.size());
        for (int i = 0; i < favN; i++) {
            final int fy = y + 8 + i * 22;
            if (desktop.hoverIn(x, fy - 3, CIN_RAIL_W, 22)) {
                g.fill(x + 2, fy - 3, x + CIN_RAIL_W - 2, fy + 19, c.hover());
            }
            ProgramIcons.draw(g, x + (CIN_RAIL_W - 16) / 2, fy, 16, 16, all.get(i).programId(), desktop.icons());
        }
        // Quit, at the foot of the rail: the power dialog, as Mint's rail ends.
        final int quitY = y + h - CIN_QUIT_H;
        if (desktop.hoverIn(x, quitY, CIN_RAIL_W, CIN_QUIT_H)) {
            g.fill(x + 2, quitY, x + CIN_RAIL_W - 2, quitY + CIN_QUIT_H - 2, c.hover());
        }
        drawSign(g, CIN_QUIT_SIGN, x + (CIN_RAIL_W - 9) / 2, quitY + (CIN_QUIT_H - 11) / 2, c.ink());
        // Categories: the one chosen lights, the one under the pointer shows it can be.
        final int catsX = x + CIN_RAIL_W;
        g.fill(catsX + CIN_CATS_W - 1, y, catsX + CIN_CATS_W, y + h, c.categoriesRule());
        for (int i = 0; i < CIN_CATEGORIES.size(); i++) {
            final int cy = y + CIN_HEADER_H + i * 14;
            if (i == cinnamonChosen) {
                g.fill(catsX, cy - 2, catsX + CIN_CATS_W - 1, cy + 10, desktop.themeColours().startButton());
            } else if (desktop.hoverIn(catsX, cy - 2, CIN_CATS_W - 1, 12)) {
                g.fill(catsX, cy - 2, catsX + CIN_CATS_W - 1, cy + 10, c.hover());
            }
            Draw.text(g, desktop.textFont(), words(CIN_CATEGORIES.get(i)), catsX + 8, cy,
                    i == cinnamonChosen ? c.chosen() : c.category());
        }
        // The search box, with what has been typed in it, and the programs it and the category leave.
        final int listX = catsX + CIN_CATS_W + 4;
        final int listW = x + w - listX - 4;
        g.fill(listX, y + 5, listX + listW, y + 17, c.search());
        desktop.drawOutline(g, listX, y + 5, listW, 12, c.searchEdge());
        final String typed = desktop.start().searchText();
        Draw.text(g, desktop.textFont(), typed.isEmpty() ? words(DesktopTexts.SEARCH)
                : desktop.shorten(typed + "_", 18), listX + 4, y + 7, typed.isEmpty() ? c.searchHint() : c.ink());
        // As many as the menu has room for, from where the wheel turned the list.
        int my = y + CIN_HEADER_H;
        final List<Launcher> list = cinnamonShown();
        final int shown = cinnamonRowsShown(list.size());
        final int first = desktop.start().firstRow(list.size(), shown);
        for (int i = first; i < first + shown; i++) {
            final Launcher l = list.get(i);
            final boolean hov = desktop.hoverIn(listX, my, listW, CIN_ROW_H);
            if (hov) {
                g.fill(listX, my, listX + listW, my + CIN_ROW_H, c.hover());
            }
            ProgramIcons.draw(g, listX + 2, my, 16, CIN_ROW_H, l.programId(), desktop.icons());
            Draw.text(g, desktop.textFont(), desktop.shorten(l.label(), 16), listX + 22, my + 4, c.ink());
            my += CIN_ROW_H;
        }
        desktop.start().drawThumb(g, listX + listW + 1, y + CIN_HEADER_H, shown * CIN_ROW_H, list.size(), shown,
                c.category());
    }

    boolean clickCinnamon(final int mx, final int my, final int tbY) {
        final int x = desktop.start().left();
        final int w = CIN_MENU_W;
        final int h = desktop.start().height();
        final int y = tbY - h;
        if (mx < x || mx > x + w || my < y || my > y + h) {
            return false;
        }
        if (mx < x + CIN_RAIL_W) {
            if (my >= y + h - CIN_QUIT_H) {
                desktop.power().open();
                desktop.start().close();
                return true;
            }
            final int favN = Math.min(4, desktop.launcherList().size());
            for (int i = 0; i < favN; i++) {
                final int fy = y + 8 + i * 22;
                if (my >= fy - 3 && my < fy + 19) {
                    desktop.start().choose(i);
                    desktop.start().close();
                    return true;
                }
            }
            return true;
        }
        final int catsX = x + CIN_RAIL_W;
        if (mx < catsX + CIN_CATS_W) {
            final int row = Math.floorDiv(my - (y + CIN_HEADER_H) + 2, 14);
            if (row >= 0 && row < CIN_CATEGORIES.size()) {
                cinnamonChosen = row;
            }
            return true;
        }
        final int listX = catsX + CIN_CATS_W + 4;
        if (mx >= listX && my >= y + CIN_HEADER_H) {
            final List<Launcher> list = cinnamonShown();
            final int shown = cinnamonRowsShown(list.size());
            final int row = (my - (y + CIN_HEADER_H)) / CIN_ROW_H;
            if (row < shown) {
                desktop.start().choose(list.get(desktop.start().firstRow(list.size(), shown) + row));
                desktop.start().close();
            }
        }
        return true;
    }

    /** The menu was put away: Cinnamon's opens again on All, as Mint's does, and Kickoff on Favorites. */
    void forgetChoices() {
        cinnamonChosen = 0;
        kdeChosen = 0;
    }

    /** How many programs Cinnamon's list holds, of the category chosen and what was typed. */
    int cinnamonCount() {
        return cinnamonShown().size();
    }

    /* How many of the {@code count} programs Cinnamon's list holds it shows at once, sized as the menu is by all. */
    private int cinnamonRowsShown(final int count) {
        return Math.min(count, desktop.start().cinnamonRows(desktop.launcherList().size()));
    }

    /* The programs Cinnamon's list shows: those whose names hold what was typed, in the category chosen. */
    private List<Launcher> cinnamonShown() {
        final List<Launcher> typed = desktop.start().filtered();
        if (cinnamonChosen <= 0 || cinnamonChosen >= CIN_CATEGORIES.size()) {
            return typed;
        }
        final TextKey category = CIN_CATEGORIES.get(cinnamonChosen);
        final List<Launcher> out = new ArrayList<>();
        for (final Launcher l : typed) {
            if (CIN_FILED.getOrDefault(l.programId().getPath(), DesktopTexts.ACCESSORIES) == category) {
                out.add(l);
            }
        }
        return out;
    }

    /* A sign of pixels at (x, y), one cell a pixel, as a nine by nine pattern of '#'. */
    private static void drawSign(final GuiGraphics g, final String[] sign, final int x, final int y, final int ink) {
        for (int row = 0; row < sign.length; row++) {
            for (int col = 0; col < sign[row].length(); col++) {
                if (sign[row].charAt(col) == '#') {
                    g.fill(x + col, y + row, x + col + 1, y + row + 1, ink);
                }
            }
        }
    }

    /*
     * Where Mint files each program: the office work, the system's own tools and its settings; everything else (the
     * calculator, the editors, the games, the pictures and the music) is an accessory.
     */
    private static Map<String, TextKey> cinnamonFiling() {
        final Map<String, TextKey> out = new HashMap<>();
        for (final String id : List.of("exceed", "workshop", "crafting_manager", "pattern_studio", "craft_planner",
                "storage_insights", "automation_manager")) {
            out.put(id, DesktopTexts.OFFICE);
        }
        for (final String id : List.of("files", "this_pc", "disks", "workstation_info", "system_monitor",
                "task_manager", "device_manager", "command_prompt", "network", "network_manager", "help_viewer",
                "cluster_manager", "gateway_manager", "borderlink", "remote_control", "isms", "nextgre_studio",
                "prophet_console")) {
            out.put(id, DesktopTexts.SYSTEM);
        }
        out.put("settings", DesktopTexts.PREFERENCES);
        return Map.copyOf(out);
    }

    /** The workspace strip: the one in use, with a hint of its open windows, and an empty one beside it. */
    private int drawWorkspaceStrip(final GuiGraphics g, final int sw, final int contentTop) {
        final Overview c = GNOME.get();
        final int wsW = Math.min(90, (sw - 40) / 2);
        final int wsX = (sw - (wsW * 2 + 10)) / 2;
        g.fill(wsX, contentTop, wsX + wsW, contentTop + 34, c.workspace());
        desktop.drawOutline(g, wsX, contentTop, wsW, 34, c.workspaceEdge());
        if (!desktop.wm().all().isEmpty()) {
            g.fill(wsX + 8, contentTop + 8, wsX + wsW - 8, contentTop + 26, c.windowHint());
        }
        g.fill(wsX + wsW + 10, contentTop, wsX + wsW * 2 + 10, contentTop + 34, c.emptyWorkspace());
        return contentTop + GN_STRIP_H;
    }

    private void drawAppGrid(final GuiGraphics g, final int sw, final int contentTop, final List<Launcher> filtered) {
        final Overview c = GNOME.get();
        final int gridX = (sw - GN_COLS * GN_TILE_W) / 2;
        // As many rows as there is room for over the dash, from where the wheel turned them.
        final int[] rows = gnomeRows();
        final int first = desktop.start().firstRow(rows[0], rows[1]) * GN_COLS;
        desktop.start().drawThumb(g, gridX + GN_COLS * GN_TILE_W + 4, contentTop, rows[1] * GN_TILE_H, rows[0],
                rows[1], c.hint());
        for (int i = first; i < Math.min(filtered.size(), first + rows[1] * GN_COLS); i++) {
            final int col = i % GN_COLS;
            final int row = (i - first) / GN_COLS;
            final int tx = gridX + col * GN_TILE_W;
            final int ty = contentTop + row * GN_TILE_H;
            final Launcher l = filtered.get(i);
            if (desktop.hoverIn(tx, ty, GN_TILE_W, GN_TILE_H)) {
                g.fill(tx + 2, ty, tx + GN_TILE_W - 2, ty + GN_TILE_H - 2, c.hover());
            }
            ProgramIcons.draw(g, tx + (GN_TILE_W - 16) / 2, ty + 3, 16, 16, l.programId(), desktop.icons());
            String label = l.label();
            while (label.length() > 3 && desktop.textFont().width(label) > GN_TILE_W - 2) {
                label = label.substring(0, label.length() - 1);
            }
            Draw.text(g, desktop.textFont(), label,
                    tx + (GN_TILE_W - desktop.textFont().width(label)) / 2, ty + 22, c.ink());
        }
    }

    /** The dash: the first few apps as a pill along the bottom, which GNOME keeps there whatever is open. */
    private void drawDash(final GuiGraphics g, final int sw, final int sh) {
        final List<Launcher> all = desktop.launcherList();
        final int dashN = Math.min(5, all.size());
        final int dashW = dashN * 22 + 8;
        final int dashX = (sw - dashW) / 2;
        final int dashY = sh - 24;
        g.fill(dashX, dashY, dashX + dashW, dashY + 20, GNOME.get().dash());
        for (int i = 0; i < dashN; i++) {
            ProgramIcons.draw(g, dashX + 4 + i * 22 + 3, dashY + 2, 16, 16,
                    all.get(i).programId(), desktop.icons());
        }
    }

    private void drawSearchResults(final GuiGraphics g, final int fieldX, final int fieldW, final int contentTop,
                                   final List<Launcher> filtered) {
        final Overview c = GNOME.get();
        Draw.text(g, desktop.textFont(),
                words(filtered.isEmpty() ? DesktopTexts.NO_RESULTS : DesktopTexts.APPLICATIONS),
                fieldX, contentTop, c.hint());
        int my = contentTop + 12;
        final int[] rows = gnomeRows();
        desktop.start().drawThumb(g, fieldX + fieldW + 4, my, rows[1] * GN_RESULT_H, rows[0], rows[1], c.hint());
        for (final Launcher l : gnomeResults(filtered)) {
            if (desktop.hoverIn(fieldX, my, fieldW, GN_RESULT_H)) {
                g.fill(fieldX, my, fieldX + fieldW, my + GN_RESULT_H, c.hover());
            }
            ProgramIcons.draw(g, fieldX + 2, my, 16, 16, l.programId(), desktop.icons());
            Draw.text(g, desktop.textFont(), l.label(), fieldX + 22, my + 4, c.ink());
            my += GN_RESULT_H;
        }
    }

    /**
     * The rows of GNOME's overview as {all there are, those there is room for}: its grid's, over the dash, or its
     * search results' while something is typed.
     */
    int[] gnomeRows() {
        final int count = desktop.start().filtered().size();
        final int top = DesktopScreen.TASKBAR_H + 8 + 22;
        final int bottom = desktop.view().height() - 26;
        if (!desktop.start().searchText().isEmpty()) {
            return new int[] {count, Math.min(count, Math.max(1, (bottom - top - 12) / GN_RESULT_H))};
        }
        final int rows = StartMenus.tileRows(count, GN_COLS);
        return new int[] {rows, Math.min(rows, Math.max(1, (bottom - top - GN_STRIP_H) / GN_TILE_H))};
    }

    /* The results the overview shows, of those the search found, from where the wheel turned them. */
    private List<Launcher> gnomeResults(final List<Launcher> filtered) {
        final int[] rows = gnomeRows();
        final int first = desktop.start().firstRow(rows[0], rows[1]);
        return filtered.subList(first, Math.min(filtered.size(), first + rows[1]));
    }

    private boolean clickSearchResults(final int mx, final int my, final int fieldX, final int fieldW,
                                       final int fieldY, final List<Launcher> filtered) {
        int ry = fieldY + 22 + 12;
        for (final Launcher l : gnomeResults(filtered)) {
            if (my >= ry && my < ry + GN_RESULT_H && mx >= fieldX && mx < fieldX + fieldW) {
                desktop.start().choose(l);
                desktop.start().close();
                return true;
            }
            ry += GN_RESULT_H;
        }
        if (my >= fieldY && my < fieldY + 14) {
            return true;
        }
        desktop.start().close();
        return true;
    }

    private static String words(final TextKey key) {
        return GameText.resolve(key);
    }

    /**
     * Kickoff: the shadow under it, its border and body, its ink and the hint's, the column beside the list and the
     * footer, a chosen place and the rest, and a hovered row.
     */
    private record Kickoff(int shadow, int border, int fill, int ink, int hint, int side, int chosen, int muted,
                           int rowHover) {
    }

    /**
     * The overview: the shade over the desktop, the search field with its hint and what is typed in it, the
     * workspace in use with its edge and its windows, the empty workspace beside it, a hovered tile or row, and
     * the dash.
     */
    private record Overview(int shade, int field, int hint, int ink, int workspace, int workspaceEdge,
                            int windowHint, int emptyWorkspace, int hover, int dash) {
    }

    /**
     * The Mint menu: the shadow under it, its border and body, the favourites rail, a hovered row, the rule after
     * the categories, the chosen category and the rest, the search box with its edge and hint, and a row's ink.
     */
    private record MintMenu(int shadow, int border, int fill, int rail, int hover, int categoriesRule, int chosen,
                            int category, int search, int searchEdge, int searchHint, int ink) {
    }
}
