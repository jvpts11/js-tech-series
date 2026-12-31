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
 * SimpleText, on the classic Quince systems: a page and its two bars, and everything else in the menus at the top of
 * the screen, the letters' face, size and style among them.
 */
final class SimpleTextFace extends EditorFace {

    private static final int PANEL_W = 236;

    SimpleTextFace(final EditorApp app) {
        super(app);
    }

    @Override
    int[] size() {
        return new int[] {330, 200};
    }

    @Override
    List<MenuStrip.Menu> menus() {
        return EditorMenus.simpleText(this.app);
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

    /** The name without its ending, which these systems never showed. */
    @Override
    String title(final EditorPages.Page page, final String shown) {
        final int dot = shown.lastIndexOf('.');
        return dot > 0 ? shown.substring(0, dot) : shown;
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        this.letters(13.0F);
        this.app.page(pen, x, y, w, h - WritingArea.BAR, this.look(pen, 0, 8, 7, WritingArea.Bars.ARROWS, true,
                line -> 0));
        // Its lines always end at the window's side, so the bar along the foot is there and never has a handle.
        final int foot = y + h - WritingArea.BAR;
        pen.fill(x, foot, w, WritingArea.BAR, pen.skin().windowBg());
        pen.fill(x, foot, w - WritingArea.BAR, WritingArea.BAR - 1, PagePen.mix(pen.skin().windowBg(), pen.ink(), 0.15));
        pen.outline(x, foot - 1, w - WritingArea.BAR, WritingArea.BAR, pen.line());
        if (this.app.find().open()) {
            this.panel(pen, x, y, w);
        }
    }

    private void panel(final PagePen pen, final int x, final int y, final int w) {
        final EditorFind find = this.app.find();
        final boolean replace = find.mode() == EditorFind.Mode.REPLACE;
        final int wide = Math.min(PANEL_W, w - 14);
        final int tall = replace ? 58 : 40;
        final int px = x + (w - wide) / 2;
        final int py = y + 8;
        pen.skin().windowFrame(pen.graphics(), px - 2, py - 2, wide + 4, tall + 4);
        pen.fill(px, py, wide, tall, pen.skin().windowBg());
        pen.spot("find.panel", px, py, wide, tall, () -> { });
        pen.small(PagePen.say(find.mode() == EditorFind.Mode.LINE ? EditorMenuTexts.LINE_LABEL
                : EditorMenuTexts.FIND_LABEL), px + 6, py + 9, pen.ink());
        find.placeWords(px + 42, py + 5, wide - 48, 14);
        if (replace) {
            pen.small(PagePen.say(EditorMenuTexts.WITH_LABEL), px + 6, py + 27, pen.ink());
            find.placeOther(px + 42, py + 23, wide - 48, 14);
        }
        final int foot = py + tall - 17;
        pen.small(pen.cut(find.found(), 56), px + 6, foot + 4, pen.dim());
        int right = px + wide - 6;
        final String next = PagePen.say(EditorMenuTexts.FIND_ONE);
        this.key(pen, "find.next", right - 44, foot, 44, next, true, () -> find.go(false));
        right -= 49;
        if (replace) {
            this.key(pen, "find.replace", right - 50, foot, 50, PagePen.say(EditorMenuTexts.REPLACE_ONE), false,
                    find::replace);
            right -= 55;
        }
        this.key(pen, "find.close", right - 44, foot, 44, PagePen.say(EditorMenuTexts.CANCEL), false, find::close);
        this.app.fields(pen);
    }
}
