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
 * Dolphin: one row of buttons with the way to the folder in a field, the places in their groups down the left, and how
 * much there is along the foot.
 */
final class DolphinFiles extends UnixFiles {

    private static final int SIDE_W = 78;
    private static final int BAR_H = 19;
    private static final int FOOT_H = 12;
    private static final int ROW_H = 15;

    DolphinFiles(final IFilesWindow window, final OsSkin skin) {
        super(window, skin, UnixInk.Desk.PLASMA);
    }

    @Override
    int sideW() {
        return SIDE_W;
    }

    @Override
    int sideTop() {
        return BAR_H + 2;
    }

    @Override
    int sideRowH() {
        return ROW_H;
    }

    @Override
    int top() {
        return BAR_H + 1;
    }

    @Override
    int foot() {
        return FOOT_H;
    }

    @Override
    int cellW() {
        return 50;
    }

    @Override
    int cellH() {
        return 44;
    }

    @Override
    int cellsX() {
        return 4;
    }

    @Override
    int cellsY() {
        return 6;
    }

    @Override
    int nameTop() {
        return 25;
    }

    @Override
    int[] pathField(final int width) {
        return new int[] {68, 3, width - 100, 13};
    }

    @Override
    void draw(final ShellPen shell, final int x, final int y, final int width, final int height) {
        final UnixPen pen = (UnixPen) shell;
        final UnixInk.Colours c = this.colours();
        pen.rect(x, y, width, BAR_H, c.win());
        this.sign(pen, "back", UnixMarks.LEFT, x + 9, y + 7, this.window.canGoBack(), this.window::goBack);
        this.sign(pen, "forward", UnixMarks.RIGHT, x + 23, y + 7, this.window.canGoForward(),
                this.window::goForward);
        this.view(pen, "icons", UnixMarks.VIEWS, x + 40, y + 7, this.window.icons(),
                () -> this.window.showIcons(true));
        this.view(pen, "list", UnixMarks.LINES, x + 54, y + 7, !this.window.icons(),
                () -> this.window.showIcons(false));
        this.road(pen, x + 68, y + 3, width - 100);
        this.sign(pen, "search", UnixMarks.FIND, x + width - 24, y + 6, true, this.window::search);
        this.sign(pen, "menu", UnixMarks.LINES, x + width - 12, y + 7, true,
                () -> this.window.openMenu(x + width - 14, y + 17));
        pen.rect(x, y + BAR_H, width, ShellPen.THIN, c.line());
        final float bodyY = y + BAR_H + ShellPen.THIN;
        final float bodyH = height - BAR_H - FOOT_H - ShellPen.THIN;
        pen.rect(x, bodyY, SIDE_W, bodyH, c.side());
        pen.rect(x + SIDE_W, bodyY, ShellPen.THIN, bodyH, c.line());
        pen.rect(x + SIDE_W + ShellPen.THIN, bodyY, width - SIDE_W - ShellPen.THIN, bodyH, c.view());
        final float footY = y + height - FOOT_H;
        pen.rect(x, footY, width, FOOT_H, c.win());
        pen.rect(x, footY, width, ShellPen.THIN, c.line());
        final String chosen = this.window.chosen();
        final String free = this.window.free();
        final String left = chosen.isEmpty() ? this.window.items() : chosen;
        pen.text(pen.cut(free.isEmpty() ? left : left + ", " + free, width - SIDE_W - 14, ShellPen.SMALL),
                x + SIDE_W + 8, footY + 3.4F, c.dim(), ShellPen.SMALL);
    }

    @Override
    void place(final ShellPen shell, final Place place, final int x, final int y, final int w, final int h,
               final boolean over) {
        final UnixPen pen = (UnixPen) shell;
        final UnixInk.Colours c = this.colours();
        if (place.kind() == Kind.HEADING || place.kind() == Kind.GAP) {
            pen.text(place.name(), x + 6, y + h - 8, c.dim(), ShellPen.TINY);
            return;
        }
        if (place.here() || over) {
            pen.rect(x + 2, y, w - 4, h - 1, place.here() ? c.chosen() : pen.hover());
        }
        final int ink = place.here() ? c.onChosen() : c.ink();
        final float mid = y + (h - 1) / 2.0F;
        pen.icon(picture(place), this.skin.iconSet(), x + 7, mid - SIDE_ICON / 2, SIDE_ICON);
        pen.text(pen.cut(place.name(), w - 26 - (place.removable() ? 10 : 0), ShellPen.SMALL), x + 22,
                mid - (place.used() >= 0 ? 4 : 3), ink, ShellPen.SMALL);
        drive(pen, place, x + 22, x, y, w, h, c.line(), place.here() ? c.onChosen() : c.accent(), ink);
    }

    @Override
    Cell cell(final ShellPen shell, final int x, final int y, final int w, final int h, final boolean over,
              final boolean chosen) {
        this.picked((UnixPen) shell, x + 1, y, 48, 38, over, chosen);
        // A name may run a little past its cell, whose neighbours keep clear of it.
        return new Cell(x + 25 - 10.67F, y + 3, 21.33F, x + 25, y + 28, 53, this.colours().ink());
    }

    private void view(final UnixPen pen, final String id, final String[] mark, final float x, final float y,
                      final boolean on, final Runnable pressed) {
        if (pen.over(x - 3, y - 4, mark[0].length() + 6, 13)) {
            pen.rect(x - 3, y - 4, mark[0].length() + 6, 13, pen.hover());
        }
        pen.glyph(mark, x, y, on ? this.colours().ink() : PagePen.mix(this.colours().dim(), this.colours().solid(),
                0.35));
        pen.hit(id, x - 3, y - 5, mark[0].length() + 6, 15, pressed);
    }

    /* The way to the folder, each part of it a place to go; a press past the last turns it into a field. */
    private void road(final UnixPen pen, final float x, final float y, final float w) {
        final UnixInk.Colours c = this.colours();
        pen.rect(x, y, w, 13, c.view());
        pen.frame(x, y, w, 13, c.line(), ShellPen.THIN);
        pen.hit("path", x, y, w, 13, this.window::typePath);
        final List<IFilesWindow.Step> road = this.window.road();
        int first = road.size();
        float wide = 0;
        while (first > 0) {
            final float each = pen.wide(road.get(first - 1).name(), ShellPen.SMALL) + 12;
            if (wide + each > w - 14 && first < road.size()) {
                break;
            }
            wide += each;
            first--;
        }
        float at = x + 6;
        for (int i = first; i < road.size(); i++) {
            final IFilesWindow.Step step = road.get(i);
            if (i > first) {
                pen.glyph(UnixMarks.RIGHT, at, y + 4, c.dim());
                at += 7;
            }
            final String shown = pen.cut(step.name(), w - 12, ShellPen.SMALL);
            final float each = pen.wide(shown, ShellPen.SMALL);
            final boolean last = i == road.size() - 1;
            if (!last && pen.over(at - 2, y + 1, each + 4, 11)) {
                pen.rect(at - 2, y + 1.33F, each + 4, 10.33F, pen.hover());
            }
            pen.text(shown, at, y + 3.4F, last ? c.ink() : c.dim(), ShellPen.SMALL);
            pen.hit("road." + i, at - 2, y, each + 4, 13, () -> this.window.go(step.target()));
            at += each + 5;
        }
    }
}
