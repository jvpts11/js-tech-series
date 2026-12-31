/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * What the browsers' chromes draw with (computers/docs/design/internet.md): the little pictures of their buttons as
 * the approved pictures drew them, pixel by pixel, the browsers' own marks, and the raised and sunk edges of the
 * classic ones.
 */
@PaletteHolder
final class ChromeKit {

    static final String[] LEFT = {"...#...", "..##...", ".######", "#######", ".######", "..##...", "...#..."};
    static final String[] RIGHT = {"...#...", "...##..", "######.", "#######", "######.", "...##..", "...#..."};
    static final String[] CROSS = {"#.....#", ".#...#.", "..#.#..", "...#...", "..#.#..", ".#...#.", "#.....#"};
    static final String[] RELOAD = {"..####.", ".#...##", "#....##", "#......", "#.....#", ".#...#.", "..###.."};
    static final String[] HOME = {"...#...", "..###..", ".#####.", "#######", ".#...#.", ".#.#.#.", ".#.#.#."};
    static final String[] LOCK = {".###.", "#...#", "#####", "##.##", "#####"};
    static final String[] DOTS = {"#", ".", "#", ".", "#"};
    static final String[] MENU = {"###", "...", "###", "...", "###"};
    static final String[] STAR = {"...#...", "..###..", "#######", ".#####.", ".##.##.", "#.....#"};
    static final String[] SEARCH = {".###...", "#...#..", "#...#..", "#...#..", ".####..", "....##.", ".....##"};
    static final String[] WARN = {"....#....", "...###...", "...#.#...", "..##.##..", "..##.##..", ".###.###.",
        ".#######.", "####.####", "#########"};
    static final String[] GLOBE = {"..####..", ".#.##.#.", "#..##..#", "########", "#..##..#", ".#.##.#.",
        "..####.."};
    static final String[] PLUG = {"..#..#..", "..#..#..", ".######.", ".######.", "..####..", "...##...",
        "...##..."};
    static final String[] SHIELD = {"#######", "#######", "#######", ".#####.", ".#####.", "..###..", "...#..."};
    static final String[] LOCK_OPEN = {".###.", "#...#", "#####", "#.#.#", "##.##", "#.#.#", "#####"};
    static final String[] CLOCK = {"..###..", ".#.#.#.", "#..#..#", "#..##.#", "#.....#", ".#...#.", "..###.."};
    static final String[] PRINT = {".#####.", ".#...#.", "#######", "#.....#", "#######", ".#...#."};
    static final String[] FOLDER = {"####....", "########", "#......#", "#......#", "########"};
    static final String[] PLUS = {"..#..", "..#..", "#####", "..#..", "..#.."};
    /* What is under the cursor, washed in the ink it is drawn in, about an eighth as strong. */
    private static final int RGB = (1 << 24) - 1;
    private static final int WASH_ALPHA = 34 << 24;
    /* The room at either side of a menu's title. */
    private static final int MENU_AIR = 4;
    private static final Palette<MarkColours> MARKS = Palettes.declare(JsComputers.MODID, "program/browser_marks",
            new MarkColours(0xFFFFFFFF, 0xFF2A6AD0, 0xFF00007A, 0xFF1F6FD0, 0xFFF2B632, 0xFF2A4D9B, 0xFFE66000,
                    0xFFDB4437, 0xFFF4C20D, 0xFF0F9D58, 0xFF4285F4, 0xFF1E88E5, 0xFFE0342F, 0xFF0C59A4,
                    0xFF3CCF91));

    private ChromeKit() {
    }

    /** One of the little pictures, {@code k} pixels a dot, in one colour. */
    static void glyph(final GuiGraphics g, final String[] rows, final int x, final int y, final int k,
                      final int colour) {
        for (int j = 0; j < rows.length; j++) {
            final String row = rows[j];
            for (int i = 0; i < row.length(); i++) {
                if (row.charAt(i) == '#') {
                    g.fill(x + i * k, y + j * k, x + (i + 1) * k, y + (j + 1) * k, colour);
                }
            }
        }
    }

    /** A browser's own mark, eight dots square, {@code k} pixels a dot, in its colours. */
    static void mark(final GuiGraphics g, final BrowserKind kind, final int x, final int y, final int k) {
        final List<String> rows = markRows(kind);
        final MarkColours c = MARKS.get();
        for (int j = 0; j < rows.size(); j++) {
            final String row = rows.get(j);
            for (int i = 0; i < row.length(); i++) {
                final int colour = c.of(kind, row.charAt(i));
                if (colour != 0) {
                    g.fill(x + i * k, y + j * k, x + (i + 1) * k, y + (j + 1) * k, colour);
                }
            }
        }
    }

    /** A raised edge, as Frames 95's and Motif's buttons and bars have; sunk when {@code up} is false. */
    static void bevel(final GuiGraphics g, final BrowserLayout.Box box, final int face, final int light,
                      final int dark, final boolean up) {
        final int x0 = box.x();
        final int y0 = box.y();
        final int x1 = box.x() + box.width();
        final int y1 = box.y() + box.height();
        g.fill(x0, y0, x1, y1, face);
        g.fill(x0, y0, x1, y0 + 1, up ? light : dark);
        g.fill(x0, y0, x0 + 1, y1, up ? light : dark);
        g.fill(x0, y1 - 1, x1, y1, up ? dark : light);
        g.fill(x1 - 1, y0, x1, y1, up ? dark : light);
    }

    /** A flat field with its edge. */
    static void field(final GuiGraphics g, final BrowserLayout.Box box, final int face, final int edge) {
        g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), face);
        Draw.outline(g, box.x(), box.y(), box.width(), box.height(), edge);
    }

    /** Text cut to fit {@code width}. */
    static void fitted(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                       final int width, final int colour) {
        Draw.text(g, font, font.plainSubstrByWidth(text, Math.max(0, width)), x, y, colour);
    }

    /**
     * The address in its bar, cut to fit {@code width}: {@code text}, or the line it is typed in while it has the
     * typing, with its caret and what is selected of it.
     */
    static void address(final GuiGraphics g, final Font font, final BrowserView view, final String text, final int x,
                        final int y, final int width, final int colour) {
        if (view.typing()) {
            view.line().draw(g, font, x, y, Math.max(1, width), colour, TypedText.blinks());
        } else {
            fitted(g, font, text, x, y, width, colour);
        }
    }

    /**
     * What stands in a start page's own search box, whose typing is the address's, where the caret is: what is typed
     * there, or, before anything is, the {@code hint} of what the box is for.
     */
    static void searchBox(final GuiGraphics g, final Font font, final BrowserView view, final String hint,
                          final int x, final int y, final int width, final int ink, final int dim) {
        final boolean typed = !view.address().isEmpty();
        fitted(g, font, typed ? view.address() : hint, x, y, width, typed ? ink : dim);
    }

    /**
     * The menu bar's titles from the content's corner ({@code x}, {@code y}), the one under the cursor on a wash of
     * its own ink.
     */
    static void menus(final GuiGraphics g, final Font font, final List<BrowserMenus.Title> titles, final int x,
                      final int y, final BrowserView view, final int colour) {
        for (int i = 0; i < titles.size(); i++) {
            final BrowserLayout.Box box = menuBox(font, titles, i);
            if (box.contains(view.mouseX(), view.mouseY())) {
                wash(g, box.moved(x, y), colour);
            }
            Draw.text(g, font, GameText.resolve(titles.get(i).words()), x + box.x() + MENU_AIR, y + 2, colour);
        }
    }

    /** Where the title {@code at} of a menu bar stands, from the content's corner. */
    static BrowserLayout.Box menuBox(final Font font, final List<BrowserMenus.Title> titles, final int at) {
        int x = 1;
        for (int i = 0; i < at; i++) {
            x += font.width(GameText.resolve(titles.get(i).words())) + 2 * MENU_AIR;
        }
        return new BrowserLayout.Box(x, 0, font.width(GameText.resolve(titles.get(at).words())) + 2 * MENU_AIR, 12);
    }

    /** A button under the cursor, washed in {@code ink} so it is seen to be one. */
    static void hovered(final GuiGraphics g, final BrowserLayout.Parts parts, final int x, final int y,
                        final BrowserView view, final int ink, final BrowserLayout.Button... plain) {
        final BrowserLayout.Button over = parts.buttonAt(view.mouseX(), view.mouseY());
        if (over != null && !List.of(plain).contains(over)) {
            wash(g, parts.buttons().get(over).moved(x, y), ink);
        }
    }

    /**
     * The tabs of a browser and the button that opens another, each with the browser's mark and what it is called; the
     * one in front in the colour of the toolbar it stands on.
     */
    static void tabs(final GuiGraphics g, final Font font, final int x, final int y, final BrowserLayout.Parts parts,
                     final BrowserView view, final BrowserKind kind, final TabLook look) {
        for (int i = 0; i < parts.tabs().size(); i++) {
            final BrowserLayout.Tab tab = parts.tabs().get(i);
            final BrowserLayout.Box box = tab.box().moved(x, y);
            final boolean front = i == view.tab();
            final boolean over = tab.box().contains(view.mouseX(), view.mouseY());
            g.fill(box.x(), box.y(), box.x() + box.width() - 1, box.y() + box.height(),
                    front ? look.front() : over ? look.over() : look.behind());
            if (look.edge() != 0) {
                Draw.outline(g, box.x(), box.y(), box.width() - 1, box.height(), look.edge());
            }
            final int middle = box.y() + (box.height() - 8) / 2;
            final boolean marked = box.width() >= BrowserLayout.TAB_LEAST;
            if (marked) {
                mark(g, kind, box.x() + 4, middle, 1);
            }
            final int from = box.x() + (marked ? 15 : 3);
            fitted(g, font, i < view.tabs().size() ? view.tabs().get(i) : "", from, middle,
                    box.x() + box.width() - tab.cross().width() - 3 - from, look.ink());
            if (tab.cross().width() > 0) {
                final BrowserLayout.Box cross = tab.cross().moved(x, y);
                if (tab.cross().contains(view.mouseX(), view.mouseY())) {
                    wash(g, new BrowserLayout.Box(cross.x() + 1, middle - 1, 11, 10), look.ink());
                }
                glyph(g, CROSS, cross.x() + 3, middle, 1, look.dim());
            }
        }
        if (parts.another() != null) {
            final BrowserLayout.Box another = parts.another().moved(x, y);
            g.fill(another.x(), another.y(), another.x() + another.width(), another.y() + another.height(),
                    parts.another().contains(view.mouseX(), view.mouseY()) ? look.over() : look.behind());
            glyph(g, PLUS, another.x() + (another.width() - 5) / 2, another.y() + (another.height() - 5) / 2, 1,
                    look.ink());
        }
    }

    /**
     * A row of tabs' colours: the one in front, the ones behind it, the one under the cursor, a line round each (0 for
     * none), the ink of what they are called, and that of their crosses.
     */
    record TabLook(int front, int behind, int over, int edge, int ink, int dim) {
    }

    private static void wash(final GuiGraphics g, final BrowserLayout.Box box, final int ink) {
        g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), ink & RGB | WASH_ALPHA);
    }

    /** Lines of text from {@code y}, wrapped at {@code width}; the y under the last. */
    static int wrapped(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                       final int width, final int colour) {
        int at = y;
        for (final FormattedCharSequence line : font.split(Component.literal(text), Math.max(20, width))) {
            Draw.text(g, font, line, x, at, colour);
            at += 10;
        }
        return at;
    }

    /* Each browser's mark as dots, a letter for each of its colours, as its program's icon draws it small. */
    private static List<String> markRows(final BrowserKind kind) {
        return switch (kind) {
            case MOSAIK -> List.of("..BBBB..", ".B.BB.B.", "B..BB..B", "BBBBBBBB", "B..BB..B", ".B.BB.B.",
                    "..BBBB..", "........");
            case NETSCOPE -> List.of("BBBBBBBB", "BwBBBBwB", "BwwBBBwB", "BwBwBBwB", "BwBBwBwB", "BwBBBwwB",
                    "BwBBBBwB", "BBBBBBBB");
            case EXPEDITION -> List.of("..BBBB..", ".BBBBBBY", "BB....BY", "BBBBBBBB", "BB.....Y", "BB....BY",
                    ".BBBBBB.", "Y.BBBB..");
            case FIREFERRET -> List.of("..BBBO..", ".BBBBOO.", "OBBBBBOO", "OOBBBBBO", "OOOBBBBO", "OOOOBBO.",
                    ".OOOOOO.", "..OOOO..");
            case CHROMO -> List.of("..RRRR..", ".RRRRRRY", "GRwwwwYY", "GGwBBwYY", "GGwBBwYY", "GGwwwwYY",
                    ".GGGYYY.", "..GGYY..");
            case SAFARO -> List.of("..BBBB..", ".BBBBBB.", "BBBBBRRB", "BBBBRRBB", "BBwwBBBB", "BwwBBBBB",
                    ".BBBBBB.", "..BBBB..");
            case LEDGE -> List.of("..BBBB..", ".BBBBBB.", "BBB..BBB", "BB....BB", "BB.GGGGG", "BB.G....",
                    ".BB.GGG.", "..BBBB..");
        };
    }

    /*
     * The marks' colours: each browser's blue (B), the white in it (w), and its other colours: Expedition's gold
     * ring (Y), Fireferret's orange (O), Chromo's red, yellow and green (R, Y, G), Safaro's red needle (R), Ledge's
     * green wave (G).
     */
    private record MarkColours(int white, int mosaikBlue, int netscopeNavy, int expeditionBlue, int expeditionGold,
                               int ferretBlue, int ferretOrange, int chromoRed, int chromoYellow, int chromoGreen,
                               int chromoBlue, int safaroBlue, int safaroRed, int ledgeBlue, int ledgeGreen) {

        int of(final BrowserKind kind, final char key) {
            if (key == 'w') {
                return white;
            }
            return switch (kind) {
                case MOSAIK -> key == 'B' ? mosaikBlue : 0;
                case NETSCOPE -> key == 'B' ? netscopeNavy : 0;
                case EXPEDITION -> key == 'B' ? expeditionBlue : key == 'Y' ? expeditionGold : 0;
                case FIREFERRET -> key == 'B' ? ferretBlue : key == 'O' ? ferretOrange : 0;
                case CHROMO -> switch (key) {
                    case 'R' -> chromoRed;
                    case 'Y' -> chromoYellow;
                    case 'G' -> chromoGreen;
                    case 'B' -> chromoBlue;
                    default -> 0;
                };
                case SAFARO -> key == 'B' ? safaroBlue : key == 'R' ? safaroRed : 0;
                case LEDGE -> key == 'B' ? ledgeBlue : key == 'G' ? ledgeGreen : 0;
            };
        }
    }
}
