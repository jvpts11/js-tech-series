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
 * Notepad on Frames 95, XP, 7 and 10: one page to a window under its menus, the bars of its scrolling always there,
 * a line of where the caret is from XP on, and what it finds asked for in a small window of its own.
 */
final class NotepadFace extends EditorFace {

    /** Whether it is the one of 1995, with Search among its menus and no status bar. */
    private final boolean first;

    private static final int STATUS_H = 12;
    private static final int PANEL_W = 222;
    private static final int KEY_W = 56;

    NotepadFace(final EditorApp app, final boolean first) {
        super(app);
        this.first = first;
    }

    @Override
    int[] size() {
        return this.first ? new int[] {372, 262} : new int[] {390, 268};
    }

    @Override
    List<MenuStrip.Menu> menus() {
        return this.first ? EditorMenus.ninetyFive(this.app) : EditorMenus.later(this.app);
    }

    /** A page nobody has saved yet is Untitled, with no name of a file, as Notepad always called it. */
    @Override
    String title(final EditorPages.Page page, final String shown) {
        return page.path().isEmpty() && EditorPages.UNTITLED.equals(page.name())
                ? super.title(page, (page.dirty() ? "*" : "") + PagePen.say(EditorAppTexts.UNTITLED))
                : super.title(page, shown);
    }

    @Override
    boolean single() {
        return true;
    }

    /** The first one had to be asked to, and so came with a bar along its foot. */
    @Override
    boolean wrapsAtFirst() {
        return !this.first;
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        PageMenus.draw(pen, this.app.list(), x, y, w, PageMenus.HEIGHT, this.menus(), false);
        final boolean told = !this.first && this.app.statusBar();
        final int top = y + PageMenus.HEIGHT;
        this.letters(11.4F);
        this.app.page(pen, x, top, w, h - PageMenus.HEIGHT - (told ? STATUS_H : 0),
                this.look(pen, 0, 5, 4, WritingArea.Bars.ARROWS, true, line -> 0));
        if (told) {
            final int foot = y + h - STATUS_H;
            pen.skin().statusBar(pen.graphics(), x, foot, w, STATUS_H);
            pen.small(pen.cut(this.app.pages().status(), w - 140), x + 5, foot + 3, pen.dim());
            pen.fill(x + w - 126, foot + 2, 1, STATUS_H - 4, pen.line());
            pen.small(this.lineAndColumn(), x + w - 118, foot + 3, pen.ink());
        }
        if (this.app.find().open()) {
            this.panel(pen, x, y, w, h);
        }
    }

    /** The small window it finds with, over the page's lower right as Notepad's stood over the desk. */
    private void panel(final PagePen pen, final int x, final int y, final int w, final int h) {
        final EditorFind find = this.app.find();
        final boolean replace = find.mode() == EditorFind.Mode.REPLACE;
        final boolean line = find.mode() == EditorFind.Mode.LINE;
        final int tall = line ? 62 : 82;
        final int wide = Math.min(PANEL_W, w - 8);
        final int px = Math.max(x + 4, x + w - wide - 14);
        final int py = Math.max(y + 16, y + h - tall - 26);
        pen.skin().windowFrame(pen.graphics(), px - 2, py - 2, wide + 4, tall + 4);
        pen.fill(px, py, wide, tall, pen.skin().windowBg());
        pen.spot("find.panel", px, py, wide, tall, () -> { });
        pen.skin().titleBar(pen.graphics(), px, py, wide, 13, true);
        pen.small(PagePen.say(line ? EditorMenuTexts.GO_TITLE : replace ? EditorMenuTexts.REPLACE_TITLE
                : EditorMenuTexts.FIND_TITLE), px + 5, py + 4, pen.skin().titleText());
        this.sign(pen, "find.close", CROSS, px + wide - 12, py + 1, 11, pen.skin().titleText(), find::close);
        final int top = py + 17;
        final String asked = PagePen.say(line ? EditorMenuTexts.LINE_LABEL : EditorMenuTexts.FIND_WHAT);
        final int fieldX = px + (replace ? 66 : 56);
        final int keyX = px + wide - KEY_W - 5;
        pen.small(asked, px + 5, top + 4, pen.ink());
        find.placeWords(fieldX, top, keyX - fieldX - 6, 14);
        if (line) {
            this.key(pen, "find.go", keyX, top, KEY_W, PagePen.say(EditorMenuTexts.GO_THERE), true,
                    () -> find.go(false));
            this.key(pen, "find.cancel", keyX, top + 16, KEY_W, PagePen.say(EditorMenuTexts.CANCEL), false,
                    find::close);
            this.app.fields(pen);
            return;
        }
        this.key(pen, "find.next", keyX, top, KEY_W, PagePen.say(EditorMenuTexts.FIND_NEXT), true,
                () -> find.go(find.backward()));
        if (replace) {
            pen.small(PagePen.say(EditorMenuTexts.REPLACE_WITH), px + 5, top + 21, pen.ink());
            find.placeOther(fieldX, top + 17, keyX - fieldX - 6, 14);
            this.key(pen, "find.replace", keyX, top + 16, KEY_W, PagePen.say(EditorMenuTexts.REPLACE_ONE), false,
                    find::replace);
            this.key(pen, "find.replace_all", keyX, top + 32, KEY_W, PagePen.say(EditorMenuTexts.REPLACE_ALL), false,
                    find::replaceAll);
            this.tick(pen, "find.case", px + 5, top + 38, PagePen.say(EditorMenuTexts.MATCH_CASE), find.matchCase(),
                    () -> find.setMatchCase(!find.matchCase()));
        } else {
            this.key(pen, "find.cancel", keyX, top + 16, KEY_W, PagePen.say(EditorMenuTexts.CANCEL), false,
                    find::close);
            this.tick(pen, "find.case", px + 5, top + 38, PagePen.say(EditorMenuTexts.MATCH_CASE), find.matchCase(),
                    () -> find.setMatchCase(!find.matchCase()));
            this.direction(pen, find, px + 74, top + 20);
        }
        pen.small(pen.cut(find.found(), 90), px + 5, top + 54, pen.dim());
        this.app.fields(pen);
    }

    private void direction(final PagePen pen, final EditorFind find, final int x, final int y) {
        final String head = PagePen.say(EditorMenuTexts.DIRECTION);
        pen.outline(x, y + 4, 76, 26, pen.line());
        pen.fill(x + 5, y + 2, pen.smallW(head) + 4, 6, pen.skin().windowBg());
        pen.small(head, x + 7, y + 1, pen.ink());
        for (int i = 0; i < 2; i++) {
            final boolean back = i == 0;
            final int at = x + 6 + i * 30;
            pen.skin().radio(pen.graphics(), at, y + 14, 8, find.backward() == back, pen.over(at, y + 12, 28, 12));
            pen.small(PagePen.say(back ? EditorMenuTexts.UP : EditorMenuTexts.DOWN), at + 11, y + 15, pen.ink());
            pen.spot(back ? "find.up" : "find.down", at, y + 12, 28, 12, () -> find.setBackward(back));
        }
    }
}
