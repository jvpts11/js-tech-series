/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.knot.KnotLanguage;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;

/** How a KnotHub's pages are drawn: the same white pages and dark bar in every browser, on every system. */
@PaletteHolder
final class KnotHubLook {

    static final String[] STAR = {"..X..", "XXXXX", ".XXX.", "X...X"};
    static final String[] FOLDER = {"XXX....", "XXXXXXX", "XXXXXXX", "XXXXXXX", "XXXXXXX"};
    static final String[] FILE = {"XXXX..", "X..XX.", "X...X.", "X...X.", "XXXXX."};
    static final String[] PLUS = {"..X..", "..X..", "XXXXX", "..X..", "..X.."};
    static final String[] BELL = {"..X..", ".XXX.", ".XXX.", "XXXXX", "..X.."};
    static final String[] LIST = {"X.X.X", ".....", "X.X.X", ".....", "X.X.X"};
    static final String[] TICK = {"......X", ".....XX", "X...XX.", "XX.XX..", ".XXX...", "..X...."};
    static final String[] COPY = {"XXXX..", "X..X..", "X.XXXX", "XXX..X", "..XXXX"};
    static final String[] RING = {".XXX.", "X...X", "X.X.X", "X...X", ".XXX."};
    static final int BAR_H = 20;
    static final int BUTTON_H = 14;
    private static final float TINY = 0.67F;
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "site/knothub",
            new Colours(0xFF24292F, 0xFF3A424C, 0xFFAAB4C0, 0xFFFFFFFF, 0xFF1F2328, 0xFF656D76, 0xFFD0D7DE, 0xFFF6F8FA,
                    0xFF2A6FD6, 0xFF2F9E4F, 0xFFD1453B, 0xFF8A5AD0, 0xFFE8862A, 0xFFE34C26, 0xFF3A9EA5, 0xFF8A6A1A,
                    0xFFFD8C73, 0xFFE7EBEF, 0xFFE6F6EA, 0xFFEBEDF0, 0xFFA6E3B4, 0xFF58C476, 0xFF1C6A34));

    private KnotHubLook() {
    }

    /** The site's colours: its bar, its page, what is said on it, its marks and the greens of a day's commits. */
    record Colours(int bar, int barField, int barDim, int page, int ink, int dim, int line, int head, int link,
                   int green, int red, int violet, int orange, int brick, int teal, int brown, int tab, int count,
                   int greenGround, int day0, int day1, int day2, int day4) {

        /** The colour of a day with {@code many} commits. */
        int day(final int many) {
            return many <= 0 ? this.day0 : many == 1 ? this.day1 : many == 2 ? this.day2 : many == 3 ? this.green
                    : this.day4;
        }

        /** The colour of the language called {@code name}. */
        int language(final String name) {
            final KnotLanguage language = KnotLanguage.named(name);
            return language == null ? this.dim : switch (language) {
                case SIGMA_SHARP -> this.violet;
                case SIGMA -> this.link;
                case IQL -> this.orange;
                case HTML -> this.brick;
                case CSS -> this.teal;
                case ASSEMBLY -> this.brown;
                case SHELL -> this.green;
            };
        }
    }

    static Colours c() {
        return PALETTE.get();
    }

    /** A button, green for what the page is there for; its width, which is its words' when {@code w} is 0. */
    static int button(final PagePen pen, final String id, final int x, final int y, final int w, final String words,
                      final boolean main, final Runnable pressed) {
        final Colours c = c();
        final int wide = w > 0 ? w : pen.smallW(words) + 16;
        final boolean over = pen.over(x, y, wide, BUTTON_H);
        final int ground = main ? c.green() : c.head();
        pen.fill(x, y, wide, BUTTON_H, over ? PagePen.mix(ground, main ? c.page() : c.ink(), 0.12) : ground);
        if (!main) {
            pen.outline(x, y, wide, BUTTON_H, c.line());
        }
        pen.smallMid(pen.cut(words, wide - 6), x + wide / 2, y + 4, main ? c.page() : c.ink());
        pen.spot(id, x, y, wide, BUTTON_H, pressed);
        return wide;
    }

    /** Words that lead somewhere; how wide they are. */
    static int link(final PagePen pen, final String id, final int x, final int y, final String words,
                    final boolean strong, final Runnable pressed) {
        final int wide = strong ? pen.strongW(words) : pen.smallW(words);
        if (strong) {
            pen.strong(words, x, y, c().link());
        } else {
            pen.small(words, x, y, c().link());
        }
        if (pen.over(x, y - 2, wide, 10)) {
            pen.fill(x, y + 7, wide, 1, c().link());
        }
        pen.spot(id, x, y - 2, wide, 11, pressed);
        return wide;
    }

    /** A small tag with an edge; its width. */
    static int tag(final PagePen pen, final int x, final int y, final String words, final int colour) {
        final int wide = pen.smallW(words) + 8;
        pen.outline(x, y, wide, 10, PagePen.mix(c().page(), colour, 0.5));
        pen.small(words, x + 4, y + 2, colour);
        return wide;
    }

    /** A box to tick, with what it is for beside it. */
    static void tick(final PagePen pen, final String id, final int x, final int y, final String words,
                     final boolean on, final Runnable pressed) {
        final Colours c = c();
        pen.fill(x, y, 9, 9, on ? c.link() : c.page());
        if (on) {
            pen.glyph(TICK, x + 1, y + 2, c.page());
        } else {
            pen.outline(x, y, 9, 9, c.line());
        }
        pen.small(words, x + 15, y + 2, c.ink());
        pen.spot(id, x, y - 2, pen.smallW(words) + 17, 13, pressed);
    }

    /** One of a few to choose from, with a line under it. */
    static void choice(final PagePen pen, final String id, final int x, final int y, final String words,
                       final String under, final boolean on, final Runnable pressed) {
        final Colours c = c();
        pen.fill(x + 1, y, 6, 8, on ? c.link() : c.line());
        pen.fill(x, y + 1, 8, 6, on ? c.link() : c.line());
        pen.fill(x + 1, y + 1, 6, 6, c.page());
        if (on) {
            pen.fill(x + 2, y + 2, 4, 4, c.link());
        }
        pen.small(words, x + 14, y, c.ink());
        Texts.scaled(pen.graphics(), pen.font(), under, x + 14, y + 10, TINY, c.dim());
        pen.spot(id, x, y - 2, Math.max(pen.smallW(words), pen.smallW(under)) + 14, 22, pressed);
    }

    /** A box with a head, its page under it. */
    static void box(final PagePen pen, final int x, final int y, final int w, final int h, final int head) {
        final Colours c = c();
        pen.fill(x, y, w, h, c.page());
        if (head > 0) {
            pen.fill(x, y, w, head, c.head());
            pen.fill(x, y + head, w, 1, c.line());
        }
        pen.outline(x, y, w, h, c.line());
    }

    /**
     * A README the way it asks to be read: its headings larger, its lists with a dot, what stands between two lines
     * of three marks or is set in by four spaces as it is, and everything else in paragraphs. How tall it came to.
     */
    static int readme(final PagePen pen, final List<String> lines, final int x, final int y, final int w) {
        final Colours c = c();
        int at = y;
        boolean code = false;
        for (final String line : lines) {
            if (line.startsWith("```")) {
                code = !code;
            } else if (code || line.startsWith("    ") && !line.isBlank()) {
                pen.fill(x, at, w, 12, c.head());
                pen.small(pen.cut(code ? line : line.substring(4), w - 12), x + 6, at + 3, c.ink());
                at += 12;
            } else if (line.isBlank()) {
                at += 5;
            } else if (line.startsWith("# ")) {
                pen.headline(line.substring(2), x, at, c.ink());
                at += 16;
            } else if (line.startsWith("#")) {
                at += 3;
                pen.title(line.replaceFirst("^#+\\s*", ""), x, at, c.ink());
                at += 12;
            } else if (line.startsWith("- ") || line.startsWith("* ")) {
                pen.fill(x + 3, at + 3, 2, 2, c.dim());
                at = pen.wrap(plain(line.substring(2)), x + 10, at, w - 10, c.ink()) + 2;
            } else {
                at = pen.wrap(plain(line), x, at, w, c.ink()) + 2;
            }
        }
        return at - y;
    }

    /* A line without the marks that only say how its letters stand. */
    private static String plain(final String line) {
        return line.replace("**", "").replace("`", "");
    }
}
