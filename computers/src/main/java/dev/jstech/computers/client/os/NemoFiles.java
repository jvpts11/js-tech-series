/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

/**
 * Nemo: its menus over a row of buttons with the folder's path in a field, the places in their groups down the left,
 * and how much there is in the middle of the foot.
 */
final class NemoFiles extends UnixFiles {

    /** The band its menus stand in, under the window's bar. */
    static final int MENUS_H = 14;
    private static final int SIDE_W = 80;
    private static final int BAR_Y = 15;
    private static final int BARS_H = 33;
    private static final int FOOT_H = 14;
    private static final int ROW_H = 15;
    private static final int BUTTON_W = 15;
    private static final int BUTTON_H = 14;

    NemoFiles(final IFilesWindow window, final OsSkin skin) {
        super(window, skin, UnixInk.Desk.CINNAMON);
    }

    @Override
    int sideW() {
        return SIDE_W;
    }

    @Override
    int sideTop() {
        return BARS_H + 2;
    }

    @Override
    int sideRowH() {
        return ROW_H;
    }

    @Override
    int top() {
        return BARS_H + 1;
    }

    @Override
    int foot() {
        return FOOT_H;
    }

    @Override
    int cellW() {
        return 64;
    }

    @Override
    int cellH() {
        return 51;
    }

    @Override
    int cellsX() {
        return 5;
    }

    @Override
    int cellsY() {
        return 6;
    }

    @Override
    int nameTop() {
        return 31;
    }

    @Override
    int[] pathField(final int width) {
        return new int[] {72, BAR_Y, width - 130, BUTTON_H};
    }

    @Override
    void draw(final ShellPen shell, final int x, final int y, final int width, final int height) {
        final UnixPen pen = (UnixPen) shell;
        final UnixInk.Colours c = this.colours();
        pen.rect(x, y, width, BARS_H, c.win());
        this.button(pen, "back", UnixMarks.LEFT, x + 6, y + BAR_Y, this.window.canGoBack(), false,
                this.window::goBack);
        this.button(pen, "forward", UnixMarks.RIGHT, x + 22, y + BAR_Y, this.window.canGoForward(), false,
                this.window::goForward);
        this.button(pen, "up", UnixMarks.UP, x + 38, y + BAR_Y, true, false, this.window::goUp);
        this.button(pen, "home", UnixMarks.HOUSE, x + 54, y + BAR_Y, true, false, this.window::goHome);
        final float fieldW = width - 130;
        pen.rect(x + 72, y + BAR_Y, fieldW, BUTTON_H, c.view());
        pen.frame(x + 72, y + BAR_Y, fieldW, BUTTON_H, c.line(), ShellPen.THIN);
        pen.icon(FOLDER, this.skin.iconSet(), x + 75, y + BAR_Y + 1.67F, SIDE_ICON);
        pen.text(pen.cut(this.window.path(), fieldW - 20, ShellPen.SMALL), x + 90, y + BAR_Y + 4, c.ink(),
                ShellPen.SMALL);
        pen.hit("path", x + 72, y + BAR_Y, fieldW, BUTTON_H, this.window::typePath);
        this.button(pen, "search", UnixMarks.FIND, x + width - 53, y + BAR_Y, true, this.window.searching(),
                this.window::search);
        this.button(pen, "icons", UnixMarks.VIEWS, x + width - 37, y + BAR_Y, true, this.window.icons(),
                () -> this.window.showIcons(true));
        this.button(pen, "list", UnixMarks.LINES, x + width - 21, y + BAR_Y, true, !this.window.icons(),
                () -> this.window.showIcons(false));
        pen.rect(x, y + BARS_H, width, ShellPen.THIN, c.line());
        final float bodyY = y + BARS_H + ShellPen.THIN;
        final float bodyH = height - BARS_H - FOOT_H - ShellPen.THIN;
        pen.rect(x, bodyY, SIDE_W, bodyH, c.side());
        pen.rect(x + SIDE_W, bodyY, ShellPen.THIN, bodyH, c.line());
        pen.rect(x + SIDE_W + ShellPen.THIN, bodyY, width - SIDE_W - ShellPen.THIN, bodyH, c.view());
        final float footY = y + height - FOOT_H;
        pen.rect(x, footY, width, FOOT_H, this.ink().glass() ? c.win() : c.side());
        pen.rect(x, footY, width, ShellPen.THIN, c.line());
        final String chosen = this.window.chosen();
        final String free = this.window.free();
        final String left = chosen.isEmpty() ? this.window.items() : chosen;
        pen.textMid(pen.cut(free.isEmpty() ? left : left + ", " + free, width - 12, ShellPen.SMALL),
                x + width / 2.0F, footY + 4.4F, c.dim(), ShellPen.SMALL);
    }

    @Override
    void place(final ShellPen shell, final Place place, final int x, final int y, final int w, final int h,
               final boolean over) {
        final UnixPen pen = (UnixPen) shell;
        final UnixInk.Colours c = this.colours();
        if (place.kind() == Kind.HEADING || place.kind() == Kind.GAP) {
            pen.glyph(UnixMarks.DOWN, x + 5, y + h - 7, c.dim());
            pen.bold(pen.cut(place.name(), w - 18, ShellPen.TINY), x + 13, y + h - 8.2F, c.dim(), ShellPen.TINY);
            return;
        }
        final boolean glass = this.ink().glass();
        if (place.here() || over) {
            pen.rect(x, y, w, h - 1, !place.here() ? pen.hover() : glass ? c.picked() : c.chosen());
        }
        if (place.here() && glass) {
            pen.rect(x, y, ShellPen.EDGE, h - 1, c.accent());
        }
        final int ink = place.here() && !glass ? c.onChosen() : c.ink();
        final float mid = y + (h - 1) / 2.0F;
        pen.icon(picture(place), this.skin.iconSet(), x + 13, mid - SIDE_ICON / 2, SIDE_ICON);
        pen.text(pen.cut(place.name(), w - 32 - (place.removable() ? 10 : 0), ShellPen.SMALL), x + 28,
                mid - (place.used() >= 0 ? 4 : 3), ink, ShellPen.SMALL);
        drive(pen, place, x + 28, x, y, w, h, c.line(), place.here() && !glass ? c.onChosen() : c.accent(), ink);
    }

    @Override
    Cell cell(final ShellPen shell, final int x, final int y, final int w, final int h, final boolean over,
              final boolean chosen) {
        this.picked((UnixPen) shell, x + 4, y, 56, 46, over, chosen);
        return new Cell(x + 32 - 13.33F, y + 4, 26.67F, x + 32, y + 34.3F, 58, this.colours().ink());
    }

    private void button(final UnixPen pen, final String id, final String[] mark, final float x, final float y,
                        final boolean can, final boolean on, final Runnable pressed) {
        final UnixInk.Colours c = this.colours();
        pen.rect(x, y, BUTTON_W, BUTTON_H, on ? c.picked() : c.card());
        if (can && pen.over(x, y, BUTTON_W, BUTTON_H)) {
            pen.rect(x, y, BUTTON_W, BUTTON_H, pen.hover());
        }
        pen.glyphMid(mark, x + BUTTON_W / 2.0F, y + BUTTON_H / 2.0F, can ? c.ink()
                : PagePen.mix(c.dim(), c.solid(), 0.4));
        pen.hit(id, x, y, BUTTON_W, BUTTON_H, can ? pressed : () -> { });
    }
}
