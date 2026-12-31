/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Texts;
import java.util.List;

/**
 * Kate: nine menus and a bar of signs, tools that stand on their sides at the left and open the documents, the folder
 * or the bookmarks, tabs over a page with the marks of what changed beside its lines and the whole text small at its
 * right, and what it finds asked for in a strip at the foot.
 */
final class KateFace extends EditorFace {

    /** Which of the tools at the side is open. */
    private Side side = Side.DOCUMENTS;
    /** What the marks were last weighed for, and what came of it, a colour for each line. */
    private String weighedFor = "";
    private int[] marks = {};

    private static final int TOOLBAR_H = 19;
    private static final int STRIP_W = 14;
    private static final int SIDE_W = 84;
    private static final int TABS_H = 14;
    private static final int MAP_W = 34;
    private static final int FIND_H = 28;
    private static final int STATUS_H = 14;
    private static final int TINY_LINE = 3;
    private static final String[] FLAG = {"X....", "XXXX.", "XXXXX", "XXXX.", "X...."};

    KateFace(final EditorApp app) {
        super(app);
    }

    private enum Side {
        DOCUMENTS,
        FILES,
        BOOKMARKS
    }

    @Override
    int[] size() {
        return new int[] {468, 298};
    }

    @Override
    List<MenuStrip.Menu> menus() {
        return EditorMenus.kate(this.app);
    }

    @Override
    boolean fillsWindow() {
        return true;
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        PageMenus.draw(pen, this.app.list(), x + 2, y, w, 15, this.menus(), false);
        int top = y + 15;
        pen.fill(x, top, w, 1, pen.line());
        if (this.app.toolbar()) {
            this.toolbar(pen, x, top + 1);
            top += TOOLBAR_H;
            pen.fill(x, top, w, 1, pen.line());
        }
        top++;
        final int foot = y + h - (this.app.statusBar() ? STATUS_H : 0);
        final boolean finds = this.app.find().open();
        final int under = foot - (finds ? FIND_H : 0);
        this.strip(pen, x, top, foot - top);
        int left = x + STRIP_W;
        if (this.app.sidePanel()) {
            this.side(pen, left, top, SIDE_W, under - top);
            left += SIDE_W + 1;
        }
        this.tabs(pen, left, top, w - (left - x), TABS_H, 74, (tx, ty, tw, th, page, on) -> {
            pen.fill(tx, ty, tw - 1, th, on ? pen.page() : PagePen.mix(pen.soft(), pen.ink(), 0.1));
            if (on) {
                pen.fill(tx, ty, tw - 1, 1, pen.accent());
            }
            pen.small(pen.cut(page.name(), tw - 26), tx + 8, ty + 4, pen.ink());
        });
        final int map = this.app.smallMap() ? MAP_W : 0;
        this.letters(13.0F);
        this.app.page(pen, left, top + TABS_H, x + w - left - map, under - top - TABS_H, this.look(pen,
                this.gutter(pen) == 0 ? 8 : this.gutter(pen) + 6, 4, 5, WritingArea.Bars.THIN, false, this::mark)
                .numbered(PagePen.mix(pen.page(), pen.ink(), 0.06)));
        if (map > 0) {
            this.map(pen, x + w - map, top + TABS_H, under - top - TABS_H);
        }
        if (finds) {
            this.finding(pen, x + STRIP_W, under, w - STRIP_W);
        }
        if (this.app.statusBar()) {
            this.status(pen, x, foot, w);
        }
    }

    private void toolbar(final PagePen pen, final int x, final int y) {
        final boolean named = this.app.pages().named();
        this.sign(pen, "tool.new", NEW, x + 4, y + 2, 14, pen.ink(), this.app.pages()::openNew);
        this.sign(pen, "tool.open", OPEN, x + 22, y + 2, 14, pen.ink(), this.app::open);
        this.sign(pen, "tool.save", SAVE, x + 40, y + 2, 14, named && !this.app.pages().current().dirty() ? pen.dim()
                : pen.ink(), this.app::save);
        pen.fill(x + 63, y + 3, 1, 12, pen.line());
        this.sign(pen, "tool.undo", UNDO, x + 76, y + 2, 14, pen.ink(), this.app.area()::undo);
        this.sign(pen, "tool.redo", REDO, x + 94, y + 2, 14, pen.ink(), this.app.area()::redo);
        pen.fill(x + 117, y + 3, 1, 12, pen.line());
        this.sign(pen, "tool.find", FIND, x + 130, y + 2, 14, pen.ink(),
                () -> this.app.find().show(EditorFind.Mode.FIND));
    }

    /** The tools that stand on their sides: a press on the one that is open puts the panel away. */
    private void strip(final PagePen pen, final int x, final int y, final int h) {
        pen.fill(x, y, STRIP_W, h, PagePen.mix(pen.soft(), pen.ink(), 0.06));
        final List<String[]> signs = List.of(COPY, OPEN, FLAG);
        final Side[] sides = Side.values();
        for (int i = 0; i < sides.length; i++) {
            final Side one = sides[i];
            final int at = y + 2 + i * 17;
            final boolean on = this.app.sidePanel() && one == this.side;
            if (on) {
                pen.fill(x, at, STRIP_W, 16, PagePen.mix(pen.page(), pen.accent(), 0.22));
                pen.fill(x + STRIP_W - 1, at, 1, 16, pen.accent());
            }
            pen.glyph(signs.get(i), x + 4, at + 6, pen.ink());
            pen.spot("side." + i, x, at, STRIP_W, 16, () -> {
                if (on || !this.app.sidePanel()) {
                    this.app.turnSidePanel();
                }
                this.side = one;
            });
        }
    }

    private void side(final PagePen pen, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, pen.page());
        pen.fill(x + w, y, 1, h, pen.line());
        Texts.scaled(pen.graphics(), pen.font(), PagePen.say(switch (this.side) {
            case DOCUMENTS -> EditorMenuTexts.DOCUMENTS;
            case FILES -> EditorMenuTexts.FILES;
            case BOOKMARKS -> EditorMenuTexts.BOOKMARKS;
        }), x + 6, y + 5, 0.67F, pen.dim());
        switch (this.side) {
            case DOCUMENTS -> {
                final List<EditorPages.Page> pages = this.app.pages().all();
                for (int i = 0; i < pages.size(); i++) {
                    final int at = i;
                    this.listed(pen, "document." + i, pages.get(i).name(), i == this.app.pages().active(), x,
                            y + 14 + i * 14, w, () -> this.app.pages().switchTo(at));
                }
            }
            case FILES -> {
                final List<String> files = this.app.beside();
                if (files.isEmpty()) {
                    pen.wrap(PagePen.say(EditorMenuTexts.NO_FOLDER), x + 6, y + 16, w - 10, pen.dim());
                }
                for (int i = 0; i < files.size() && 28 + i * 14 <= h; i++) {
                    final String path = files.get(i);
                    this.listed(pen, "file." + i, path.substring(Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'))
                            + 1), path.equals(this.app.openFile()), x, y + 14 + i * 14, w,
                            () -> this.app.openFile(path));
                }
            }
            case BOOKMARKS -> {
                final List<Integer> lines = this.app.bookmarks();
                if (lines.isEmpty()) {
                    pen.wrap(PagePen.say(EditorMenuTexts.NO_BOOKMARKS), x + 6, y + 16, w - 10, pen.dim());
                }
                for (int i = 0; i < lines.size() && 28 + i * 14 <= h; i++) {
                    final int line = lines.get(i);
                    if (line < this.app.area().document().lineCount()) {
                        this.listed(pen, "bookmark." + i,
                                line + 1 + "  " + this.app.area().document().line(line).strip(),
                                line == this.app.area().document().cursorLine(), x, y + 14 + i * 14, w,
                                () -> this.app.goTo(line));
                    }
                }
            }
        }
    }

    /** One of the names in the panel at the side. */
    private void listed(final PagePen pen, final String id, final String name, final boolean on, final int x,
                        final int y, final int w, final Runnable pressed) {
        if (on) {
            pen.fill(x + 2, y, w - 4, 13, pen.accent());
        } else if (pen.over(x + 2, y, w - 4, 13)) {
            pen.fill(x + 2, y, w - 4, 13, pen.skin().listHover());
        }
        ProgramIcons.draw(pen.graphics(), x + 5, y + 1, 11, 11, ICON, pen.skin().iconSet());
        pen.small(pen.cut(name, w - 24), x + 19, y + 4, on ? UnixInk.onColour(pen.accent()) : pen.ink());
        pen.spot(id, x + 2, y, w - 4, 13, pressed);
    }

    /** The whole text a hair high, what of it is on the page shaded; a press goes there. */
    private void map(final PagePen pen, final int x, final int y, final int h) {
        pen.fill(x, y, MAP_W, h, PagePen.mix(pen.page(), pen.ink(), 0.03));
        final int lines = this.app.area().document().lineCount();
        final int step = Math.max(1, Math.min(TINY_LINE, (h - 10) / Math.max(1, lines)));
        for (int i = 0; i < lines && 6 + i * step < h; i++) {
            final String line = this.app.area().document().line(i);
            final int in = line.length() - line.stripLeading().length();
            final int wide = Math.min(MAP_W - 6 - in, Math.round((line.stripTrailing().length() - in) * 0.7F));
            pen.fill(x + 4 + in, y + 6 + i * step, wide, 1, PagePen.mix(pen.page(), pen.ink(), 0.3));
        }
        final int shown = Math.max(1, (h - 5) / 13);
        final int first = this.app.area().firstLine();
        pen.graphics().fill(x, y + 4 + first * step, x + MAP_W, Math.min(y + h, y + 6 + (first + shown) * step),
                0x24 << 24 | pen.accent() & 0xFFFFFF);
        pen.spot("map", x, y, MAP_W, h, () -> this.app.goTo(first));
    }

    private void finding(final PagePen pen, final int x, final int y, final int w) {
        final EditorFind find = this.app.find();
        final boolean replace = find.mode() == EditorFind.Mode.REPLACE;
        pen.fill(x, y, w, FIND_H, pen.soft());
        pen.fill(x, y, w, 1, pen.line());
        pen.spot("find.panel", x, y, w, FIND_H, () -> { });
        this.sign(pen, "find.close", CROSS, x + 4, y + 7, 14, pen.ink(), find::close);
        final String label = PagePen.say(find.mode() == EditorFind.Mode.LINE ? EditorMenuTexts.LINE_LABEL
                : EditorMenuTexts.FIND_LABEL);
        pen.small(label, x + 22, y + 11, pen.ink());
        int at = x + 26 + pen.smallW(label);
        final int field = replace ? 84 : Math.max(60, Math.min(170, w - 270));
        find.placeWords(at, y + 7, field, 14);
        at += field + 6;
        if (replace) {
            find.placeOther(at, y + 7, field, 14);
            at += field + 6;
            this.key(pen, "find.replace", at, y + 7, 46, PagePen.say(EditorMenuTexts.REPLACE_ONE), false,
                    find::replace);
            this.key(pen, "find.replace_all", at + 49, y + 7, 60, PagePen.say(EditorMenuTexts.REPLACE_ALL), false,
                    find::replaceAll);
            pen.small(pen.cut(find.found(), 60), at + 114, y + 11, pen.dim());
        } else {
            this.key(pen, "find.next", at, y + 7, 42, PagePen.say(EditorMenuTexts.NEXT), false, () -> find.go(false));
            this.key(pen, "find.previous", at + 45, y + 7, 54, PagePen.say(EditorMenuTexts.PREVIOUS), false,
                    () -> find.go(true));
            this.tick(pen, "find.case", at + 106, y + 9, PagePen.say(EditorMenuTexts.MATCH_CASE), find.matchCase(),
                    () -> find.setMatchCase(!find.matchCase()));
        }
        this.app.fields(pen);
    }

    private void status(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, STATUS_H, pen.soft());
        pen.fill(x, y, w, 1, pen.line());
        final String at = PagePen.say(EditorMenuTexts.LINE_COLUMN.with(this.app.area().document().cursorLine() + 1,
                this.app.area().document().cursorCol() + 1));
        pen.small(at, x + 8, y + 5, pen.ink());
        final int left = x + 20 + pen.smallW(at);
        pen.small(pen.cut(this.app.pages().status(), x + w * 230 / 468 - left - 4), left, y + 5, pen.dim());
        pen.small(PagePen.say(this.app.area().overstrike() ? EditorMenuTexts.OVERWRITE : EditorMenuTexts.INSERT),
                x + w * 230 / 468, y + 5, pen.ink());
        pen.small(PagePen.say(EditorMenuTexts.SOFT_TABS.with(TAB_BLANKS)), x + w * 290 / 468, y + 5, pen.ink());
        pen.small(EditorPages.LETTERS, x + w * 362 / 468, y + 5, pen.ink());
        pen.smallTo(PagePen.say(EditorMenuTexts.NORMAL), x + w - 8, y + 5, pen.ink());
    }

    /** The mark beside a line: changed since it was saved, or since the page was opened and saved since. */
    private int mark(final int line) {
        final EditorPages.Page page = this.app.pages().current();
        final long now = this.app.area().document().revision();
        final String asked = System.identityHashCode(page) + "|" + now + "|" + System.identityHashCode(page.saved());
        if (!asked.equals(this.weighedFor)) {
            this.weighedFor = asked;
            this.marks = this.app.pages().marks(EditorFace.palette().changed(), EditorFace.palette().saved());
        }
        return line < this.marks.length ? this.marks[line] : 0;
    }
}
