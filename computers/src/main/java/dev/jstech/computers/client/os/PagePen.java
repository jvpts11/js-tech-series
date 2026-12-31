/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * What a program's pages are drawn with for one frame: the small text a packed page is written in, cards, buttons,
 * bars and graphs, all in the colours of the system the window is on, and a note of whatever was drawn that a click
 * answers to.
 */
final class PagePen {

    private final GuiGraphics g;
    private final Font font;
    private final OsSkin skin;
    private final TaskHits hits;
    private final int mouseX;
    private final int mouseY;
    /* Where the ground this pen draws on has its corner in the window, and how large it is drawn. */
    private final double left;
    private final double top;
    private final double scale;

    /** A button's height, and a chip's and a field's beside it. */
    static final int BUTTON_H = 13;
    /** How far under the last a small line stands. */
    static final int LINE_H = 9;
    private static final int PAD = 6;
    private static final float HEADLINE = 1.5F;
    /* How much of the page's ground a tint keeps: a graph's body, a card's shade. */
    private static final double FAINT = 0.75;
    /* The shares of a load from which its bar is amber, then red, in percent. */
    private static final int HIGH = 70;
    private static final int FULL = 90;
    private static final int WHOLE = 100;

    PagePen(final GuiGraphics g, final Font font, final OsSkin skin, final TaskHits hits, final int mouseX,
            final int mouseY) {
        this(g, font, skin, hits, mouseX, mouseY, 0.0, 0.0, 1.0);
    }

    private PagePen(final GuiGraphics g, final Font font, final OsSkin skin, final TaskHits hits, final int mouseX,
                    final int mouseY, final double left, final double top, final double scale) {
        this.g = g;
        this.font = font;
        this.skin = skin;
        this.hits = hits;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.left = left;
        this.top = top;
        this.scale = scale;
    }

    /**
     * A pen for what is drawn on a ground of its own, its corner at {@code x}, {@code y} and {@code times} as large:
     * the pointer is told on that ground, and what is noted on it answers where it is seen. The ground itself, the
     * caller moves and scales.
     */
    PagePen within(final double x, final double y, final double times) {
        return new PagePen(this.g, this.font, this.skin, this.hits, (int) Math.floor((this.mouseX - x) / times),
                (int) Math.floor((this.mouseY - y) / times), x, y, times);
    }

    /** Where a point of the pen's ground is in the window. */
    int[] inWindow(final int x, final int y) {
        return new int[] {(int) Math.round(this.left + x * this.scale), (int) Math.round(this.top + y * this.scale)};
    }

    GuiGraphics graphics() {
        return this.g;
    }

    Font font() {
        return this.font;
    }

    OsSkin skin() {
        return this.skin;
    }

    int ink() {
        return this.skin.text();
    }

    int dim() {
        return this.skin.dim();
    }

    int line() {
        return this.skin.edge();
    }

    int accent() {
        return this.skin.accent();
    }

    /** The ground a page is drawn on. */
    int page() {
        return this.skin.fieldBg();
    }

    /** The ground of what stands beside the page or along its edges: a rail, a table's head, a foot. */
    int soft() {
        return this.skin.windowBg();
    }

    /** How far along the pen's ground the pointer is. */
    int pointerX() {
        return this.mouseX;
    }

    int pointerY() {
        return this.mouseY;
    }

    /** Whether the pointer is over that box. */
    boolean over(final int x, final int y, final int w, final int h) {
        return this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + h;
    }

    void fill(final int x, final int y, final int w, final int h, final int colour) {
        if (w > 0 && h > 0) {
            this.g.fill(x, y, x + w, y + h, colour);
        }
    }

    void outline(final int x, final int y, final int w, final int h, final int colour) {
        Draw.outline(this.g, x, y, w, h, colour);
    }

    /** What a click on that box does, known to a test by {@code id}. */
    void spot(final String id, final int x, final int y, final int w, final int h, final Runnable pressed) {
        final int[] at = this.inWindow(x, y);
        this.hits.add(id, at[0], at[1], (int) Math.round(w * this.scale), (int) Math.round(h * this.scale), pressed);
    }

    /** The same, with what the right button does there. */
    void spot(final String id, final int x, final int y, final int w, final int h, final Runnable pressed,
              final Runnable right) {
        final int[] at = this.inWindow(x, y);
        this.hits.add(id, at[0], at[1], (int) Math.round(w * this.scale), (int) Math.round(h * this.scale), pressed,
                right);
    }

    static String say(final TextKey key) {
        return GameText.resolve(key);
    }

    static String say(final Text text) {
        return GameText.resolve(text);
    }

    // text

    void small(final String words, final int x, final int y, final int colour) {
        Texts.small(this.g, this.font, words, x, y, colour);
    }

    /** Small text that ends at {@code right}. */
    void smallTo(final String words, final int right, final int y, final int colour) {
        this.small(words, right - this.smallW(words), y, colour);
    }

    /** Small text with {@code middle} at its middle. */
    void smallMid(final String words, final int middle, final int y, final int colour) {
        this.small(words, middle - this.smallW(words) / 2, y, colour);
    }

    int smallW(final String words) {
        return Texts.smallWidth(this.font, words);
    }

    /** As much of the words as {@code room} pixels hold in small text, with two dots where they were cut. */
    String cut(final String words, final int room) {
        return Texts.clip(this.font, words, Texts.smallFits(Math.max(0, room)));
    }

    /** Small and bold; gives how wide it came out. */
    int strong(final String words, final int x, final int y, final int colour) {
        return this.bold(words, x, y, colour, Texts.SMALL);
    }

    /** Bold at full size; gives how wide it came out. */
    int title(final String words, final int x, final int y, final int colour) {
        return this.bold(words, x, y, colour, 1.0F);
    }

    int strongW(final String words) {
        return Math.round(this.font.width(boldly(words)) * Texts.SMALL);
    }

    /** A figure large enough to be read across a room. */
    void headline(final String words, final int x, final int y, final int colour) {
        Texts.scaled(this.g, this.font, words, x, y, HEADLINE, colour);
    }

    int headlineW(final String words) {
        return Math.round(this.font.width(words) * HEADLINE);
    }

    /** A figure {@code times} as large as the font is; gives how wide it came out. */
    int figure(final String words, final int x, final int y, final float times, final int colour) {
        Texts.scaled(this.g, this.font, words, x, y, times, colour);
        return Math.round(this.font.width(words) * times);
    }

    /** Small text broken to {@code room} pixels; gives where the line after it goes. */
    int wrap(final String words, final int x, final int y, final int room, final int colour) {
        int at = y;
        for (final String part : this.lines(words, room)) {
            this.small(part, x, at, colour);
            at += LINE_H;
        }
        return at;
    }

    /** The lines small text breaks into at {@code room} pixels. */
    List<String> lines(final String words, final int room) {
        return TextTable.wrap(words, Texts.smallFits(room), this.font::width);
    }

    // parts

    /** A box of the page's own, its edge a hair of a line. */
    void card(final int x, final int y, final int w, final int h) {
        this.fill(x, y, w, h, this.page());
        this.outline(x, y, w, h, this.line());
    }

    /** A push button as the system draws one, its label small; gives its width, worked out for {@code w} of 0. */
    int button(final String id, final int x, final int y, final int w, final String label, final boolean primary,
               final Runnable pressed) {
        final int wide = w > 0 ? w : this.smallW(label) + 2 * PAD;
        this.skin.button(this.g, this.font, x, y, wide, BUTTON_H, "", this.over(x, y, wide, BUTTON_H), false,
                primary);
        final String shown = this.cut(label, wide - 4);
        this.small(shown, x + (wide - this.smallW(shown)) / 2, y + 3, this.skin.buttonText(primary));
        this.spot(id, x, y, wide, BUTTON_H, pressed);
        return wide;
    }

    /** A button nothing answers to now. */
    void buttonOff(final int x, final int y, final int w, final String label) {
        this.skin.deadButton(this.g, x, y, w, BUTTON_H);
        final String shown = this.cut(label, w - 4);
        this.small(shown, x + (w - this.smallW(shown)) / 2, y + 3, this.dim());
    }

    /** One of a row of choices; gives where the next one goes. */
    int chip(final String id, final int x, final int y, final String label, final boolean on, final Runnable pressed) {
        final int wide = this.smallW(label) + 10;
        this.fill(x, y, wide, BUTTON_H, on ? this.skin.listSelect() : this.over(x, y, wide, BUTTON_H)
                ? this.skin.listHover() : this.page());
        this.outline(x, y, wide, BUTTON_H, on ? this.accent() : this.line());
        this.small(label, x + 5, y + 3, this.skin.listRowText(on));
        this.spot(id, x, y, wide, BUTTON_H, pressed);
        return x + wide + 3;
    }

    /** The head of a table: a strip over the columns, their names drawn by whoever lays them out. */
    void head(final int x, final int y, final int w) {
        this.fill(x, y, w, 11, this.soft());
        this.fill(x, y + 10, w, 1, this.line());
    }

    /** How full something is, green, then amber, then red. */
    void load(final int x, final int y, final int w, final int percent) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        this.bar(x, y, w, 4, percent, percent >= FULL ? c.bad() : percent >= HIGH ? c.warn() : c.good());
    }

    void bar(final int x, final int y, final int w, final int h, final int percent, final int colour) {
        final int share = Math.max(0, Math.min(WHOLE, percent));
        this.fill(x, y, w, h, this.line());
        this.fill(x, y, share == 0 ? 0 : Math.max(1, w * share / WHOLE), h, colour);
    }

    /**
     * A history as a filled step line over that box, the newest at the right; {@code top} is what its top edge stands
     * for. One shorter than the box is wide is stretched over it.
     */
    void area(final int x, final int y, final int w, final int h, final int[] values, final int top,
              final int colour) {
        if (values.length == 0 || w <= 0) {
            return;
        }
        final int body = mix(colour, this.page(), FAINT);
        int before = -1;
        for (int i = 0; i < w; i++) {
            final int value = values[Math.min(values.length - 1, i * values.length / w)];
            final int high = Math.max(1, Math.min(h, (int) Math.round((double) value * h / Math.max(1, top))));
            final int at = y + h - high;
            this.fill(x + i, at, 1, high, body);
            final int from = before < 0 ? at : Math.min(before, at);
            this.fill(x + i, from, 1, (before < 0 ? at : Math.max(before, at)) - from + 1, colour);
            before = at;
        }
    }

    /** A little picture of dots, a row a string, each {@code X} one of them. */
    void glyph(final String[] rows, final int x, final int y, final int colour) {
        for (int r = 0; r < rows.length; r++) {
            final String row = rows[r];
            for (int from = 0; from < row.length(); from++) {
                if (row.charAt(from) != 'X') {
                    continue;
                }
                int to = from;
                while (to + 1 < row.length() && row.charAt(to + 1) == 'X') {
                    to++;
                }
                this.fill(x + from, y + r, to - from + 1, 1, colour);
                from = to;
            }
        }
    }

    /**
     * Where a list or a page longer than its room stands, along its right edge; {@code to} is told where its bar was
     * dragged, in what {@code at} is counted in.
     */
    void scrolled(final int x, final int y, final int h, final int at, final int whole, final int shown,
                  final IntConsumer to) {
        if (whole <= shown || h <= 0) {
            return;
        }
        this.fill(x, y, 3, h, this.line());
        final int thumb = Math.max(8, h * shown / whole);
        final int top = y + (h - thumb) * at / Math.max(1, whole - shown);
        this.fill(x, top, 3, thumb, this.dim());
        ScrollGrips.upright(this.g, x, y, 3, h, top, thumb, whole - shown, to);
    }

    /** {@code a} with {@code share} of {@code b} in it, solid. */
    static int mix(final int a, final int b, final double share) {
        int out = 0xFF;
        for (int shift = 16; shift >= 0; shift -= 8) {
            final int from = a >> shift & 0xFF;
            final int to = b >> shift & 0xFF;
            out = out << 8 | (int) Math.round(from + (to - from) * share);
        }
        return out;
    }

    private int bold(final String words, final int x, final int y, final int colour, final float scale) {
        final Component drawn = boldly(words);
        this.g.pose().pushPose();
        this.g.pose().translate(x, y, 0);
        this.g.pose().scale(scale, scale, 1.0F);
        Draw.text(this.g, this.font, drawn, 0, 0, colour);
        this.g.pose().popPose();
        return Math.round(this.font.width(drawn) * scale);
    }

    private static Component boldly(final String words) {
        return Component.literal(words).withStyle(ChatFormatting.BOLD);
    }
}
