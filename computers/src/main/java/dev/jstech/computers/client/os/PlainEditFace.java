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
 * The editor of the desktops with none of their own to show: Droidix's, ChromoOS's and those a player wrote. Its
 * buttons stand over the page in words, tabs under them, and a foot says where the caret is.
 */
final class PlainEditFace extends EditorFace {

    private static final int BAR_H = 17;
    private static final int TABS_H = 14;
    private static final int FIND_H = 20;
    private static final int STATUS_H = 13;

    PlainEditFace(final EditorApp app) {
        super(app);
    }

    @Override
    int[] size() {
        return new int[] {340, 230};
    }

    @Override
    List<MenuStrip.Menu> menus() {
        return List.of();
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        int at = x + 4;
        at = this.word(pen, "tool.new", at, y + 2, PagePen.say(EditorMenuTexts.NEW), this.app.pages()::openNew);
        at = this.word(pen, "tool.open", at, y + 2, PagePen.say(EditorTexts.OPEN), this.app::open);
        at = this.word(pen, "tool.save", at, y + 2, PagePen.say(EditorTexts.SAVE), this.app::save);
        at = this.word(pen, "tool.save_as", at, y + 2, PagePen.say(EditorTexts.SAVE_AS), this.app::saveAs);
        this.word(pen, "tool.find", at, y + 2, PagePen.say(EditorTexts.FIND),
                () -> this.app.find().show(EditorFind.Mode.FIND));
        this.sign(pen, "menu", LINES, x + w - 18, y + 2, 13, pen.ink(), () -> PageMenus.drop(this.app.list(),
                EditorMenus.gnome(this.app), x + w - 122, y + BAR_H));
        final int top = y + BAR_H + 1;
        this.tabs(pen, x + 4, top, w - 8, TABS_H, 90, (tx, ty, tw, th, page, on) -> {
            pen.fill(tx, ty, tw - 2, th, on ? pen.page() : pen.over(tx, ty, tw - 2, th) ? pen.skin().listHover()
                    : pen.soft());
            if (on) {
                pen.fill(tx, ty, tw - 2, 1, pen.accent());
            }
            pen.small(pen.cut(page.name(), tw - 24), tx + 5, ty + 5, on ? pen.ink() : pen.dim());
        });
        final boolean finds = this.app.find().open();
        final int foot = y + h - STATUS_H;
        final int under = foot - (finds ? FIND_H : 0);
        this.letters(12.0F);
        this.app.page(pen, x, top + TABS_H, w, under - top - TABS_H, this.look(pen, this.gutter(pen), 6, 4,
                WritingArea.Bars.THIN, true, line -> 0));
        if (finds) {
            this.finding(pen, x, under, w);
        }
        final String where = this.lineAndColumn();
        pen.smallTo(where, x + w - 6, foot + 4, pen.ink());
        pen.small(pen.cut(this.app.pages().status(), w - pen.smallW(where) - 24), x + 6, foot + 4, pen.dim());
    }

    private int word(final PagePen pen, final String id, final int x, final int y, final String words,
                     final Runnable pressed) {
        return x + pen.button(id, x, y, 0, words, false, pressed) + 3;
    }

    private void finding(final PagePen pen, final int x, final int y, final int w) {
        final EditorFind find = this.app.find();
        final boolean replace = find.mode() == EditorFind.Mode.REPLACE;
        pen.fill(x, y, w, FIND_H, pen.soft());
        pen.spot("find.panel", x, y, w, FIND_H, () -> { });
        final int field = replace ? 84 : 130;
        find.placeWords(x + 5, y + 3, field, 14);
        int at = x + 9 + field;
        if (replace) {
            find.placeOther(at, y + 3, field, 14);
            at += field + 4;
            this.key(pen, "find.replace_all", at, y + 3, 58, PagePen.say(EditorMenuTexts.REPLACE_ALL), false,
                    find::replaceAll);
        } else {
            this.sign(pen, "find.up", UP, at, y + 3, 14, pen.ink(), () -> find.go(true));
            this.sign(pen, "find.down", DOWN, at + 17, y + 3, 14, pen.ink(), () -> find.go(false));
            pen.small(pen.cut(find.found(), 90), at + 38, y + 7, pen.dim());
        }
        this.sign(pen, "find.close", CROSS, x + w - 18, y + 3, 14, pen.ink(), find::close);
        this.app.fields(pen);
    }
}
