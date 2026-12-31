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
 * CDE's Text Editor, and the one of the other desktops of X's early years: one page to a window on cream paper, Help
 * at the right of its menus, the line one is on in a field that goes to any other, and Find/Change in a window of its
 * own with its four keys.
 */
final class MotifEditFace extends EditorFace {

    private final boolean cream;
    private static final int STATUS_H = 18;
    private static final int PANEL_W = 248;
    private static final int PANEL_H = 90;

    /**
     * The editor of one of those desktops.
     *
     * @param cream whether its page is CDE's cream rather than the desktop's own field
     */
    MotifEditFace(final EditorApp app, final boolean cream) {
        super(app);
        this.cream = cream;
    }

    @Override
    int[] size() {
        return new int[] {360, 270};
    }

    @Override
    List<MenuStrip.Menu> menus() {
        return EditorMenus.cde(this.app);
    }

    @Override
    boolean single() {
        return true;
    }

    @Override
    String title(final EditorPages.Page page, final String shown) {
        return PagePen.say(EditorAppTexts.TITLE.with(ActiveDesktop.windowName(EditorApp.PROGRAM), shown));
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        PageMenus.draw(pen, this.app.list(), x, y, w, PageMenus.HEIGHT, this.menus(), true);
        pen.fill(x, y + PageMenus.HEIGHT, w, 1, pen.line());
        final int top = y + PageMenus.HEIGHT + 3;
        final int foot = this.app.statusBar() ? STATUS_H : 0;
        this.letters(12.0F);
        final WritingArea.Look look = this.look(pen, 0, 7, 6, WritingArea.Bars.ARROWS, true, line -> 0);
        this.app.page(pen, x + 2, top, w - 4, y + h - foot - top - 2,
                this.cream ? look.on(EditorFace.palette().cream()) : look);
        if (foot > 0) {
            final int at = y + h - STATUS_H;
            final String label = PagePen.say(EditorMenuTexts.LINE_LABEL);
            pen.small(label, x + 6, at + 6, pen.ink());
            final int fx = x + 10 + pen.smallW(label);
            pen.skin().field(pen.graphics(), fx, at + 2, 34, 13, false);
            pen.small(Integer.toString(this.app.area().document().cursorLine() + 1), fx + 6, at + 6,
                    pen.skin().fieldText());
            pen.spot("line", fx, at + 2, 34, 13, () -> this.app.find().show(EditorFind.Mode.LINE));
            final String total = PagePen.say(EditorMenuTexts.TOTAL.with(this.app.area().document().lineCount()));
            pen.small(total, fx + 48, at + 6, pen.ink());
            final int left = fx + 60 + pen.smallW(total);
            final String over = PagePen.say(EditorMenuTexts.OVERSTRIKE);
            final int right = x + w - 8 - (this.app.area().overstrike() ? pen.smallW(over) + 10 : 0);
            if (this.app.area().overstrike()) {
                pen.smallTo(over, x + w - 8, at + 6, pen.dim());
            }
            pen.smallTo(pen.cut(this.app.pages().status(), right - left), right, at + 6, pen.dim());
        }
        if (this.app.find().open()) {
            this.panel(pen, x, y, w, h);
        }
    }

    /** Find/Change: both fields always there, and four keys along its foot. */
    private void panel(final PagePen pen, final int x, final int y, final int w, final int h) {
        final EditorFind find = this.app.find();
        final boolean line = find.mode() == EditorFind.Mode.LINE;
        final int wide = Math.min(PANEL_W, w - 8);
        final int tall = line ? PANEL_H - 20 : PANEL_H;
        final int px = x + w - wide - 5;
        final int py = Math.max(y + 16, y + h - tall - STATUS_H - 4);
        pen.skin().windowFrame(pen.graphics(), px - 2, py - 2, wide + 4, tall + 4);
        pen.fill(px, py, wide, tall, pen.skin().windowBg());
        pen.spot("find.panel", px, py, wide, tall, () -> { });
        pen.skin().titleBar(pen.graphics(), px, py, wide, 13, true);
        pen.smallMid(PagePen.say(line ? EditorMenuTexts.GO_TITLE : EditorMenuTexts.CHANGE_TITLE), px + wide / 2, py + 4,
                pen.skin().titleText());
        final int fieldX = px + 60;
        pen.smallTo(PagePen.say(line ? EditorMenuTexts.LINE_LABEL : EditorMenuTexts.FIND_LABEL), fieldX - 5, py + 22,
                pen.ink());
        find.placeWords(fieldX, py + 18, wide - 68, 14);
        if (!line) {
            pen.smallTo(PagePen.say(EditorMenuTexts.CHANGE_TO), fieldX - 5, py + 42, pen.ink());
            find.placeOther(fieldX, py + 38, wide - 68, 14);
        }
        final int foot = py + tall - 24;
        pen.fill(px + 4, foot, wide - 8, 1, pen.line());
        if (line) {
            this.key(pen, "find.go", px + 8, foot + 6, 50, PagePen.say(EditorMenuTexts.GO_THERE), true,
                    () -> find.go(false));
        } else {
            this.key(pen, "find.next", px + 8, foot + 6, 44, PagePen.say(EditorMenuTexts.FIND_ONE), true,
                    () -> find.go(false));
            this.key(pen, "find.replace", px + 60, foot + 6, 50, PagePen.say(EditorMenuTexts.CHANGE), false,
                    find::replace);
            this.key(pen, "find.replace_all", px + 118, foot + 6, 62, PagePen.say(EditorMenuTexts.CHANGE_ALL), false,
                    find::replaceAll);
        }
        this.key(pen, "find.close", px + wide - 58, foot + 6, 50, PagePen.say(EditorMenuTexts.CLOSE), false,
                find::close);
        this.app.fields(pen);
    }
}
