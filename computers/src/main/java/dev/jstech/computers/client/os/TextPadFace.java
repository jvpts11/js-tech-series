/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.writing.TextAlign;
import dev.jstech.computers.writing.TextStyle;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Texts;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * TextPad, on Quince OS X and quinceOS: the letters' face, style, size and colour on a bar over the page, the sides a
 * paragraph may keep to, and a ruler with its stops; its menus stand at the top of the screen.
 */
final class TextPadFace extends EditorFace {

    private static final int BAR_H = 22;
    private static final int RULER_H = 14;
    private static final int FIND_H = 20;
    private static final String[] B = {"XXX..", "X..X.", "XXX..", "X..X.", "XXX.."};
    private static final String[] I = {".XXX.", "..X..", "..X..", "..X..", ".XXX."};
    private static final String[] U = {"X..X.", "X..X.", "X..X.", ".XX..", "XXXX."};
    private static final String[] STOP = {"X....", "XXX..", "XXXXX", "XXX..", "X...."};
    private static final int[] LINE_WIDTHS = {8, 5, 8, 6};

    TextPadFace(final EditorApp app) {
        super(app);
    }

    @Override
    int[] size() {
        return new int[] {340, 200};
    }

    @Override
    List<MenuStrip.Menu> menus() {
        return EditorMenus.textPad(this.app);
    }

    @Override
    boolean single() {
        return true;
    }

    @Override
    boolean rich() {
        return true;
    }

    @Override
    boolean menusAtTop() {
        return true;
    }

    @Override
    String title(final EditorPages.Page page, final String shown) {
        return shown;
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        int top = y;
        if (this.app.toolbar()) {
            this.bar(pen, x, y, w);
            top += BAR_H;
        }
        if (this.app.ruler()) {
            this.ruler(pen, x, top, w);
            top += RULER_H;
        }
        if (this.app.find().open()) {
            this.finding(pen, x, top, w);
            top += FIND_H;
        }
        this.letters(13.0F);
        this.app.page(pen, x, top, w, y + h - top, this.look(pen, 0, 8, 6, WritingArea.Bars.HANDLE, false, line -> 0)
                .choosing(PagePen.mix(pen.page(), pen.accent(), 0.35), 0));
        final String said = this.app.pages().status();
        // It has no foot to speak from: what it has to say stands over the page's lower edge until something is typed.
        if (!said.isEmpty() && !said.equals(this.app.openFile())) {
            pen.smallTo(pen.cut(said, w - 16), x + w - 8, y + h - 10, pen.dim());
        }
    }

    private void bar(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, BAR_H, pen.soft());
        pen.fill(x, y + BAR_H - 1, w, 1, pen.line());
        final TextStyle now = this.app.area().styleNow();
        int at = x + 6;
        at = this.pill(pen, "face", at, y + 4, 82, now.face().laterName(), () -> EditorMenus.faces(this.app, false));
        at = this.pill(pen, "style", at, y + 4, 54, PagePen.say(now.bold() && now.italic()
                ? EditorMenuTexts.BOLD_ITALIC : now.bold() ? EditorMenuTexts.BOLD : now.italic()
                ? EditorMenuTexts.ITALIC : EditorMenuTexts.REGULAR), () -> EditorMenus.styles(this.app));
        at = this.pill(pen, "size", at, y + 4, 28, Integer.toString(now.size()), () -> EditorMenus.sizes(this.app));
        this.turn(pen, "bold", B, at, y + 4, now.bold(), () -> this.app.style(one -> one.withBold(!one.bold())));
        this.turn(pen, "italic", I, at + 13, y + 4, now.italic(),
                () -> this.app.style(one -> one.withItalic(!one.italic())));
        this.turn(pen, "underline", U, at + 26, y + 4, now.underline(),
                () -> this.app.style(one -> one.withUnderline(!one.underline())));
        at += 45;
        final TextAlign side = this.app.area().alignNow();
        for (final TextAlign one : TextAlign.values()) {
            this.plate(pen, "align." + one.name().toLowerCase(Locale.ROOT), at, y + 4, one == side,
                    () -> this.app.area().align(one));
            for (int j = 0; j < LINE_WIDTHS.length; j++) {
                final int off = one == TextAlign.LEFT ? 0 : one == TextAlign.CENTER ? (8 - LINE_WIDTHS[j]) / 2
                        : 8 - LINE_WIDTHS[j];
                pen.fill(at + 3 + off, y + 7 + j * 2, LINE_WIDTHS[j], 1, pen.ink());
            }
            at += 13;
        }
        at += 6;
        if (at + 14 <= x + w) {
            this.plate(pen, "colour", at, y + 4, false, () -> PageMenus.drop(this.app.list(),
                    EditorMenus.colours(this.app), pen.pointerX(), y + BAR_H));
            pen.fill(at + 3, y + 7, 8, 8, now.colour() == TextStyle.INK ? pen.ink() : 0xFF << 24 | now.colour());
        }
    }

    /** A field that says what is so and drops what else may be; gives where the next goes. */
    private int pill(final PagePen pen, final String id, final int x, final int y, final int w, final String words,
                     final Supplier<List<ContextMenu.Item>> items) {
        final int foot = PagePen.mix(pen.page(), pen.ink(), pen.over(x, y, w, 14) ? 0.05 : 0.14);
        pen.graphics().fillGradient(x, y, x + w, y + 14, pen.page(), foot);
        pen.outline(x, y, w, 14, pen.line());
        pen.small(pen.cut(words, w - 14), x + 5, y + 4, pen.ink());
        pen.glyph(DOWN, x + w - 9, y + 6, pen.ink());
        final int[] from = pen.inWindow(x, y + 14);
        pen.spot(id, x, y, w, 14, () -> PageMenus.drop(this.app.list(), items.get(), from[0], from[1]));
        return x + w + 4;
    }

    private void turn(final PagePen pen, final String id, final String[] sign, final int x, final int y,
                      final boolean on, final Runnable pressed) {
        this.plate(pen, id, x, y, on, pressed);
        pen.glyph(sign, x + 4, y + 5, pen.ink());
    }

    private void plate(final PagePen pen, final String id, final int x, final int y, final boolean on,
                       final Runnable pressed) {
        pen.fill(x, y, 14, 14, on ? PagePen.mix(pen.page(), pen.accent(), 0.35)
                : pen.over(x, y, 14, 14) ? pen.skin().listHover() : pen.page());
        pen.outline(x, y, 14, 14, pen.line());
        pen.spot(id, x, y, 14, 14, pressed);
    }

    private void ruler(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, RULER_H, PagePen.mix(pen.page(), pen.soft(), 0.4));
        pen.fill(x, y + RULER_H - 1, w, 1, pen.line());
        for (int i = 0; 8 + i * 8 < w; i++) {
            final int tall = i % 5 == 0 ? 9 : 5;
            pen.fill(x + 8 + i * 8, y + RULER_H - 1 - tall, 1, tall, pen.dim());
            if (i % 5 == 0) {
                Texts.scaled(pen.graphics(), pen.font(), Integer.toString(i / 5), x + 11 + i * 8, y + 3, 0.67F,
                        pen.dim());
            }
        }
        for (int at = 48; at < w - 20 && at <= 208; at += 80) {
            pen.glyph(STOP, x + at, y + 8, EditorFace.palette().stop());
        }
    }

    private void finding(final PagePen pen, final int x, final int y, final int w) {
        final EditorFind find = this.app.find();
        final boolean replace = find.mode() == EditorFind.Mode.REPLACE;
        pen.fill(x, y, w, FIND_H, pen.soft());
        pen.fill(x, y + FIND_H - 1, w, 1, pen.line());
        pen.spot("find.panel", x, y, w, FIND_H, () -> { });
        final int field = replace ? 84 : 130;
        find.placeWords(x + 6, y + 3, field, 14);
        int at = x + 10 + field;
        if (replace) {
            find.placeOther(at, y + 3, field, 14);
            at += field + 4;
            this.key(pen, "find.replace", at, y + 3, 44, PagePen.say(EditorMenuTexts.REPLACE_ONE), false,
                    find::replace);
            at += 47;
        }
        this.sign(pen, "find.up", UP, at, y + 3, 14, pen.ink(), () -> find.go(true));
        this.sign(pen, "find.down", DOWN, at + 16, y + 3, 14, pen.ink(), () -> find.go(false));
        this.sign(pen, "find.close", CROSS, x + w - 18, y + 3, 14, pen.ink(), find::close);
        pen.smallTo(pen.cut(find.found(), 60), x + w - 22, y + 7, pen.dim());
        this.app.fields(pen);
    }
}
