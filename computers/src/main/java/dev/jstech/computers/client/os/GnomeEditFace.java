/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.List;

/**
 * GNOME's Text Editor: no menus but the one under its three lines, what was opened lately under Open, the name of the
 * page and its folder in the middle of the window's own bar, and a page with its numbers beside it.
 */
final class GnomeEditFace extends EditorFace {

    private static final int TABS_H = 16;
    private static final int STATUS_H = 14;
    private static final int FIND_W = 168;
    private static final String[] WHOLE = {"..XXX", "..X.X", "XXX.X", "XXXXX"};

    GnomeEditFace(final EditorApp app) {
        super(app);
    }

    @Override
    int[] size() {
        return new int[] {400, 288};
    }

    @Override
    List<MenuStrip.Menu> menus() {
        return List.of();
    }

    @Override
    boolean fillsWindow() {
        return true;
    }

    @Override
    String title(final EditorPages.Page page, final String shown) {
        return shown;
    }

    @Override
    boolean drawTitle(final PagePen pen, final int x, final int y, final int w, final int end) {
        final int tall = pen.skin().titleHeight();
        final int top = y + (tall - 14) / 2;
        final int plate = PagePen.mix(pen.soft(), pen.skin().titleText(), 0.08);
        final int ink = pen.skin().titleText();
        final String open = PagePen.say(EditorTexts.OPEN);
        final int wide = pen.smallW(open) + 19;
        pen.fill(x + 6, top, wide, 14, plate);
        pen.small(open, x + 11, top + 4, ink);
        pen.glyph(DOWN, x + 6 + wide - 9, top + 6, ink);
        final int[] from = pen.inWindow(x + 6, y + tall);
        pen.spot("open", x + 6, top, wide, 14, () -> PageMenus.drop(this.app.list(), EditorMenus.recent(this.app),
                from[0], from[1]));
        pen.fill(x + 10 + wide, top, 14, 14, plate);
        pen.glyph(PLUS, x + 14 + wide, top + 5, ink);
        pen.spot("page.new", x + 10 + wide, top, 14, 14, this.app.pages()::openNew);
        final EditorPages.Page page = this.app.pages().current();
        final int middle = x + w / 2;
        final String name = pen.cut((page.dirty() ? "* " : "") + page.name(), end - x - 190);
        final String folder = page.place();
        final int nameY = folder.isEmpty() ? y + (tall - 6) / 2 : y + 4;
        pen.strong(name, middle - pen.strongW(name) / 2, nameY, ink);
        if (!folder.isEmpty()) {
            pen.smallMid(pen.cut(folder, 150), middle, y + 13, pen.dim());
        }
        this.sign(pen, "whole", WHOLE, end - 40, top, 14, ink, this.app::fillDesktop);
        this.sign(pen, "menu", LINES, end - 22, top, 14, ink, () -> PageMenus.drop(this.app.list(),
                EditorMenus.gnome(this.app), end - 122, y + tall));
        return true;
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        int top = y;
        if (this.app.pages().all().size() > 1) {
            pen.fill(x, y, w, TABS_H, pen.soft());
            final int all = this.app.pages().all().size();
            this.tabs(pen, x + 4, y, w - 8, TABS_H - 1, (w - 8) / all, (tx, ty, tw, th, page, on) -> {
                if (on) {
                    pen.fill(tx, ty, tw - 2, th + 1, pen.page());
                }
                pen.smallMid(pen.cut(page.name(), tw - 30), tx + tw / 2, ty + 5, on ? pen.ink() : pen.dim());
            });
            top += TABS_H;
        }
        this.letters(13.4F);
        this.app.page(pen, x, top, w, y + h - STATUS_H - top, this.look(pen, this.gutter(pen), 8, 6,
                WritingArea.Bars.THIN, false, line -> 0));
        final int foot = y + h - STATUS_H;
        pen.fill(x, foot, w, STATUS_H, pen.page());
        pen.fill(x, foot, w, 1, pen.line());
        final String kind = this.kind() + "   " + PagePen.say(EditorMenuTexts.SPACES.with(TAB_BLANKS));
        pen.small(kind, x + 10, foot + 5, pen.dim());
        final String at = this.lineAndColumn();
        pen.smallTo(at, x + w - 10, foot + 5, pen.dim());
        final int room = w - pen.smallW(kind) - pen.smallW(at) - 44;
        pen.smallMid(pen.cut(this.app.pages().status(), room), x + 10 + pen.smallW(kind) + 12 + room / 2, foot + 5,
                pen.dim());
        if (this.app.find().open()) {
            this.finding(pen, x + w - FIND_W - 8, top + 4);
        }
    }

    private void finding(final PagePen pen, final int x, final int y) {
        final EditorFind find = this.app.find();
        final boolean replace = find.mode() == EditorFind.Mode.REPLACE;
        final int tall = replace ? 40 : 22;
        pen.fill(x, y, FIND_W, tall, pen.soft());
        pen.outline(x, y, FIND_W, tall, pen.line());
        pen.spot("find.panel", x, y, FIND_W, tall, () -> { });
        find.placeWords(x + 5, y + 4, 96, 14);
        this.sign(pen, "find.up", UP, x + 106, y + 4, 14, pen.ink(), () -> find.go(true));
        this.sign(pen, "find.down", DOWN, x + 124, y + 4, 14, pen.ink(), () -> find.go(false));
        this.sign(pen, "find.close", CROSS, x + 147, y + 4, 14, pen.ink(), find::close);
        if (replace) {
            find.placeOther(x + 5, y + 22, 96, 14);
            this.sign(pen, "find.replace", REDO, x + 106, y + 22, 14, pen.ink(), find::replace);
            this.key(pen, "find.replace_all", x + 122, y + 22, 42, PagePen.say(EditorMenuTexts.REPLACE_ALL), false,
                    find::replaceAll);
        }
        this.app.fields(pen);
    }
}
