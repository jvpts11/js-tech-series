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
 * Xed, Cinnamon's editor, and GNOME's as it was while it had menus: a bar of painted signs, tabs with the page's icon,
 * numbers beside the lines, and a foot that says where the page was last saved.
 */
final class XedFace extends EditorFace {

    private static final int TOOLBAR_H = 24;
    private static final int TABS_H = 16;
    private static final int FIND_H = 20;
    private static final int STATUS_H = 14;
    private static final int TAB_W = 92;

    XedFace(final EditorApp app) {
        super(app);
    }

    @Override
    int[] size() {
        return new int[] {392, 290};
    }

    @Override
    List<MenuStrip.Menu> menus() {
        return EditorMenus.xed(this.app);
    }

    @Override
    String title(final EditorPages.Page page, final String shown) {
        return page.place().isEmpty() ? shown : shown + " (" + page.place() + ")";
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        PageMenus.draw(pen, this.app.list(), x, y, w, PageMenus.HEIGHT, this.menus(), false);
        int top = y + PageMenus.HEIGHT;
        if (this.app.toolbar()) {
            this.toolbar(pen, x, top);
            top += TOOLBAR_H;
            pen.fill(x, top - 1, w, 1, pen.line());
        }
        this.tabs(pen, x + 2, top + 1, w - 4, TABS_H - 1, TAB_W, (tx, ty, tw, th, page, on) -> {
            final int lower = on ? 0 : 1;
            pen.fill(tx, ty + lower, tw - 2, th - lower, on ? pen.page() : PagePen.mix(pen.soft(), pen.ink(), 0.08));
            pen.outline(tx, ty + lower, tw - 2, th + 1 - lower, pen.line());
            if (on) {
                pen.fill(tx, ty, tw - 2, 2, pen.accent());
            }
            ProgramIcons.draw(pen.graphics(), tx + 4, ty + 3, 11, 11, ICON, pen.skin().iconSet());
            pen.small(pen.cut(page.name(), tw - 36), tx + 18, ty + 6, pen.ink());
        });
        top += TABS_H;
        final int foot = y + h - (this.app.statusBar() ? STATUS_H : 0);
        final boolean finds = this.app.find().open();
        final int under = foot - (finds ? FIND_H : 0);
        this.letters(13.0F);
        this.app.page(pen, x + 2, top, w - 4, under - top - 2, this.look(pen, this.gutter(pen), 7, 6,
                WritingArea.Bars.THIN, true, line -> 0));
        if (this.app.numbers()) {
            pen.fill(x + 3 + this.gutter(pen), top + 1, 1, under - top - 4, PagePen.mix(pen.page(), pen.line(), 0.5));
        }
        if (finds) {
            this.finding(pen, x, under, w);
        }
        if (this.app.statusBar()) {
            this.status(pen, x, foot, w);
        }
    }

    private void toolbar(final PagePen pen, final int x, final int y) {
        final Colours c = EditorFace.palette();
        final Object[][] signs = {{"new", NEW, c.paper(), (Runnable) this.app.pages()::openNew},
            {"open", OPEN, c.folder(), (Runnable) this.app::open}, {"save", SAVE, c.disk(), (Runnable) this.app::save},
            {"print", PRINT, c.paper(), (Runnable) this.app::print}, null,
            {"undo", UNDO, c.arrow(), (Runnable) this.app.area()::undo},
            {"redo", REDO, c.arrow(), (Runnable) this.app.area()::redo}, null,
            {"cut", CUT, c.scissors(), (Runnable) this.app.area()::cut},
            {"copy", COPY, c.paper(), (Runnable) this.app.area()::copy},
            {"paste", PASTE, c.clipboard(), (Runnable) this.app.area()::paste}, null,
            {"find", FIND, c.disk(), (Runnable) () -> this.app.find().show(EditorFind.Mode.FIND)}};
        int at = x + 5;
        for (final Object[] sign : signs) {
            if (sign == null) {
                pen.fill(at + 2, y + 3, 1, 17, pen.line());
                at += 7;
                continue;
            }
            this.painted(pen, "tool." + sign[0], (String[]) sign[1], at, y + 2, (Integer) sign[2], (Runnable) sign[3]);
            at += 22;
        }
    }

    /** A sign half as large again as the others', as the bar's painted ones are. */
    private void painted(final PagePen pen, final String id, final String[] rows, final int x, final int y,
                         final int ink, final Runnable pressed) {
        if (pen.over(x, y, 19, 19)) {
            pen.fill(x, y, 19, 19, pen.skin().listHover());
        }
        pen.graphics().pose().pushPose();
        pen.graphics().pose().translate(x + (19 - rows[0].length() * 1.67F) / 2, y + (19 - rows.length * 1.67F) / 2, 0);
        pen.graphics().pose().scale(1.67F, 1.67F, 1.0F);
        pen.glyph(rows, 0, 0, ink);
        pen.graphics().pose().popPose();
        pen.spot(id, x, y, 19, 19, pressed);
    }

    private void finding(final PagePen pen, final int x, final int y, final int w) {
        final EditorFind find = this.app.find();
        final boolean replace = find.mode() == EditorFind.Mode.REPLACE;
        pen.fill(x, y, w, FIND_H, pen.soft());
        pen.spot("find.panel", x, y, w, FIND_H, () -> { });
        this.sign(pen, "find.close", CROSS, x + 2, y + 3, 14, pen.ink(), find::close);
        int at = x + 19;
        final int field = replace ? 92 : 140;
        find.placeWords(at, y + 3, field, 14);
        at += field + 4;
        if (replace) {
            find.placeOther(at, y + 3, field, 14);
            at += field + 4;
            this.key(pen, "find.replace", at, y + 3, 44, PagePen.say(EditorMenuTexts.REPLACE_ONE), false,
                    find::replace);
            this.key(pen, "find.replace_all", at + 47, y + 3, 58, PagePen.say(EditorMenuTexts.REPLACE_ALL), false,
                    find::replaceAll);
        } else {
            this.sign(pen, "find.up", UP, at, y + 3, 14, pen.ink(), () -> find.go(true));
            this.sign(pen, "find.down", DOWN, at + 17, y + 3, 14, pen.ink(), () -> find.go(false));
            this.tick(pen, "find.case", at + 38, y + 5, PagePen.say(EditorMenuTexts.MATCH_CASE), find.matchCase(),
                    () -> find.setMatchCase(!find.matchCase()));
            pen.smallTo(pen.cut(find.found(), 80), x + w - 8, y + 7, pen.dim());
        }
        this.app.fields(pen);
    }

    private void status(final PagePen pen, final int x, final int y, final int w) {
        final String at = this.lineAndColumn();
        final String blanks = PagePen.say(EditorMenuTexts.TAB_WIDTH.with(TAB_BLANKS));
        final String kind = this.kind();
        int right = x + w - 8;
        for (final String one : List.of(at, blanks, kind)) {
            pen.smallTo(one, right, y + 4, pen.dim());
            right -= pen.smallW(one) + 14;
        }
        pen.small(pen.cut(this.app.pages().status(), right - x - 12), x + 8, y + 4, pen.dim());
    }
}
