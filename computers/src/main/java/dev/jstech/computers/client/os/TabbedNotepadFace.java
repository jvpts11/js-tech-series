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
 * Notepad on Frames 11 and 12: its pages in tabs on the window's own bar, three menus and a gear under them, what it
 * finds with hung at the top of the page, and all there is to know of the text along the foot.
 */
final class TabbedNotepadFace extends EditorFace {

    private static final int BAR_H = 17;
    private static final int STATUS_H = 14;
    private static final int TAB_W = 78;
    private static final int FIND_W = 204;
    private static final int FIELD_W = 108;
    private static final String[] GEAR = {"..XX..", ".XXXX.", "XX..XX", "XX..XX", ".XXXX.", "..XX.."};

    TabbedNotepadFace(final EditorApp app) {
        super(app);
    }

    @Override
    int[] size() {
        return new int[] {424, 282};
    }

    @Override
    List<MenuStrip.Menu> menus() {
        return EditorMenus.tabbed(this.app);
    }

    @Override
    boolean fillsWindow() {
        return true;
    }

    @Override
    boolean drawTitle(final PagePen pen, final int x, final int y, final int w, final int end) {
        final int tall = pen.skin().titleHeight();
        // The bar a shade off the page, so the tab in front is of a piece with what is under it.
        pen.fill(x + 1, y + 1, w - 2, tall - 1, PagePen.mix(pen.page(), pen.accent(), 0.08));
        ProgramIcons.draw(pen.graphics(), x + 6, y + (tall - 11) / 2, 11, 11, ICON, pen.skin().iconSet());
        final int from = x + 24;
        final int to = this.tabs(pen, from, y + 3, end - from - 22, tall - 3, TAB_W, (tx, ty, tw, th, page, on) -> {
            if (on) {
                pen.fill(tx, ty, tw - 2, th, pen.page());
            } else if (pen.over(tx, ty, tw - 2, th)) {
                pen.fill(tx, ty, tw - 2, th, pen.skin().listHover());
            }
            pen.small(pen.cut(page.name(), tw - 26), tx + 8, ty + (th - 6) / 2, on ? pen.ink() : pen.dim());
        });
        this.sign(pen, "page.new", PLUS, to + 3, y + 4, tall - 6, pen.ink(), this.app.pages()::openNew);
        return true;
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, pen.page());
        PageMenus.draw(pen, this.app.list(), x + 4, y, w - 24, BAR_H, this.menus(), false);
        this.sign(pen, "sight", GEAR, x + w - 21, y + 2, 13, pen.dim(), () -> PageMenus.drop(this.app.list(),
                EditorMenus.sight(this.app), x + w - 110, y + BAR_H));
        pen.fill(x, y + BAR_H, w, 1, pen.line());
        final int foot = this.app.statusBar() ? STATUS_H : 0;
        this.letters(12.6F);
        this.app.page(pen, x, y + BAR_H + 1, w, h - BAR_H - 1 - foot, this.look(pen, 0, 11, 6,
                WritingArea.Bars.THIN, false, line -> 0).choosing(pen.accent(), UnixInk.onColour(pen.accent())));
        if (foot > 0) {
            this.status(pen, x, y + h - STATUS_H, w);
        }
        if (this.app.find().open()) {
            this.finding(pen, x + w - FIND_W - 10, y + BAR_H + 6);
        }
    }

    private void status(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, STATUS_H, pen.soft());
        pen.fill(x, y, w, 1, pen.line());
        final int all = this.app.text().length();
        final int chosen = this.app.selected().length();
        final List<String> told = List.of(this.lineAndColumn(), PagePen.say(chosen > 0
                        ? EditorMenuTexts.CHOSEN_OF.with(chosen, all) : EditorMenuTexts.CHARACTERS.with(all)),
                PagePen.say(EditorMenuTexts.PERCENT.with(this.app.zoom())), PagePen.say(EditorMenuTexts.LINE_ENDS),
                EditorPages.LETTERS);
        final int[] at = {10, 76, 210, 252, 318};
        for (int i = 0; i < told.size(); i++) {
            // In a narrower window the ones at the end give way, and what the editor last said keeps its place.
            final int tx = x + at[i] * Math.min(w, 424) / 424;
            if (i > 0) {
                pen.fill(tx - 6, y + 3, 1, STATUS_H - 5, pen.line());
            }
            pen.small(told.get(i), tx, y + 5, pen.dim());
        }
        // The tab says which file it is, so its path is not said again in what little room there is.
        final String said = this.app.pages().status().equals(this.app.openFile()) ? "" : this.app.pages().status();
        pen.smallTo(pen.cut(said, Math.max(0, w - 356)), x + w - 8, y + 5, pen.dim());
    }

    private void finding(final PagePen pen, final int x, final int y) {
        final EditorFind find = this.app.find();
        final boolean replace = find.mode() == EditorFind.Mode.REPLACE;
        final int tall = replace ? 40 : 22;
        pen.fill(x + 1, y + 2, FIND_W, tall, PagePen.mix(pen.page(), pen.ink(), 0.15));
        pen.fill(x, y, FIND_W, tall, pen.soft());
        pen.outline(x, y, FIND_W, tall, pen.line());
        pen.spot("find.panel", x, y, FIND_W, tall, () -> { });
        if (find.mode() != EditorFind.Mode.LINE) {
            this.sign(pen, "find.more", replace ? UP : DOWN, x + 2, y + 4, 14, pen.ink(),
                    () -> find.show(replace ? EditorFind.Mode.FIND : EditorFind.Mode.REPLACE));
        }
        find.placeWords(x + 18, y + 4, FIELD_W, 14);
        final int signs = x + 18 + FIELD_W + 4;
        this.sign(pen, "find.next", FIND, signs, y + 4, 14, pen.ink(), () -> find.go(false));
        this.sign(pen, "find.up", UP, signs + 17, y + 4, 14, pen.ink(), () -> find.go(true));
        this.sign(pen, "find.down", DOWN, signs + 34, y + 4, 14, pen.ink(), () -> find.go(false));
        this.sign(pen, "find.close", CROSS, signs + 54, y + 4, 14, pen.ink(), find::close);
        if (replace) {
            find.placeOther(x + 18, y + 22, FIELD_W, 14);
            this.sign(pen, "find.replace", REDO, signs, y + 22, 14, pen.ink(), find::replace);
            this.key(pen, "find.replace_all", signs + 17, y + 22, 51, PagePen.say(EditorMenuTexts.REPLACE_ALL), false,
                    find::replaceAll);
        }
        this.app.fields(pen);
    }
}
