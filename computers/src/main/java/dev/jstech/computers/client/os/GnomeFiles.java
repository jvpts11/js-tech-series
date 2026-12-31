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
 * GNOME's Files: its buttons on the window's own bar, the list of places down the left, which from the Advanced on
 * reaches to the top of the window, and no bar at the foot. Ubuntu's has the way to the folder in place of its name.
 */
final class GnomeFiles extends UnixFiles {

    private static final int SIDE_W = 84;
    private static final int BUTTON_W = 13;
    private static final int BUTTON_H = 14;
    private static final int ROW_H = 16;

    GnomeFiles(final IFilesWindow window, final OsSkin skin) {
        super(window, skin, UnixInk.Desk.GNOME);
    }

    @Override
    int sideW() {
        return SIDE_W;
    }

    @Override
    int sideTop() {
        return 2;
    }

    @Override
    int sideRowH() {
        return ROW_H;
    }

    @Override
    int top() {
        return 0;
    }

    @Override
    int foot() {
        return 0;
    }

    @Override
    int cellW() {
        return 56;
    }

    @Override
    int cellH() {
        return 52;
    }

    @Override
    int cellsX() {
        return 5;
    }

    @Override
    int cellsY() {
        return 9;
    }

    @Override
    int nameTop() {
        return 31;
    }

    @Override
    int[] pathField(final int width) {
        return new int[] {SIDE_W + 6, 2, width - SIDE_W - 12, 13};
    }

    @Override
    void draw(final ShellPen pen, final int x, final int y, final int width, final int height) {
        final UnixInk.Colours c = this.colours();
        pen.rect(x, y, SIDE_W, height, c.side());
        pen.rect(x + SIDE_W, y, ShellPen.THIN, height, c.line());
        pen.rect(x + SIDE_W + ShellPen.THIN, y, width - SIDE_W - ShellPen.THIN, height, c.view());
    }

    /* What is chosen floats in the corner of the view: there is no bar to say it on. */
    @Override
    void drawOver(final ShellPen pen, final int x, final int y, final int width, final int height) {
        final String chosen = this.window.chosen();
        if (chosen.isEmpty()) {
            return;
        }
        final String shown = pen.cut(chosen, width - SIDE_W - 24, ShellPen.SMALL);
        final float wide = pen.wide(shown, ShellPen.SMALL);
        pen.rect(x + width - wide - 14, y + height - 16, wide + 12, 13, this.colours().solid());
        pen.textTo(shown, x + width - 8, y + height - 12, this.colours().dim(), ShellPen.SMALL);
    }

    @Override
    boolean drawTitle(final ShellPen shell, final int x, final int y, final int width, final int end) {
        final UnixPen pen = (UnixPen) shell;
        final UnixInk.Colours c = this.colours();
        if (this.ink().ubuntu() && !this.ink().glass()) {
            this.road(pen, x, y, end);
            return true;
        }
        if (this.old()) {
            for (int i = 0; i < 2; i++) {
                this.button(pen, i == 0 ? "back" : "forward", i == 0 ? UnixMarks.LEFT : UnixMarks.RIGHT,
                        x + 7 + i * BUTTON_W, y + 4, BUTTON_W, i == 0 ? this.window.canGoBack()
                                : this.window.canGoForward(), i == 0 ? this.window::goBack : this.window::goForward);
            }
            this.button(pen, "search", UnixMarks.FIND, end - 39, y + 4, 15, true, this.window::search);
            this.button(pen, "menu", UnixMarks.LINES, end - 22, y + 4, 15, true,
                    () -> this.window.openMenu(end - 22, y + 19));
            this.name(pen, x + width / 2.0F, y, end - x - 110);
            return true;
        }
        // The list of places reaches to the top of the window, with the program's own name over it.
        pen.rect(x, y, SIDE_W, 22, c.side());
        pen.rect(x + SIDE_W, y, ShellPen.THIN, 22, c.line());
        this.sign(pen, "search", UnixMarks.FIND, x + 9, y + 7.5F, true, this.window::search);
        pen.boldMid(ShellPen.say(FilesAppTexts.TITLE), x + SIDE_W / 2.0F, y + 7.6F, c.headInk(), ShellPen.SMALL);
        this.sign(pen, "menu", UnixMarks.LINES, x + SIDE_W - 14, y + 8.6F, true,
                () -> this.window.openMenu(x + SIDE_W - 16, y + 19));
        this.sign(pen, "back", UnixMarks.LEFT, x + SIDE_W + 11, y + 8.6F, this.window.canGoBack(),
                this.window::goBack);
        this.sign(pen, "forward", UnixMarks.RIGHT, x + SIDE_W + 25, y + 8.6F, this.window.canGoForward(),
                this.window::goForward);
        this.sign(pen, "view", this.window.icons() ? UnixMarks.VIEWS : UnixMarks.LINES, end - 21, y + 8.6F, true,
                () -> this.window.showIcons(!this.window.icons()));
        this.name(pen, x + (SIDE_W + width) / 2.0F, y, end - x - SIDE_W - 90);
        return true;
    }

    @Override
    void place(final ShellPen shell, final Place place, final int x, final int y, final int w, final int h,
               final boolean over) {
        final UnixPen pen = (UnixPen) shell;
        final UnixInk.Colours c = this.colours();
        if (place.kind() == Kind.GAP || place.kind() == Kind.HEADING) {
            pen.rect(x + 7, y + h / 2.0F, w - 14, ShellPen.THIN, c.line());
            return;
        }
        final int in = this.old() ? 0 : 4;
        if (place.here() || over) {
            pen.rect(x + in, y, w - 2 * in, h - 1, place.here() ? c.chosen() : pen.hover());
        }
        if (place.here() && this.ink().ubuntu() && !this.ink().glass()) {
            pen.rect(x, y, 2, h - 1, c.accent());
        }
        final int ink = place.here() ? c.onChosen() : c.ink();
        final float mid = y + (h - 1) / 2.0F;
        if (place.kind() == Kind.RECENT || place.kind() == Kind.STARRED) {
            pen.glyphMid(place.kind() == Kind.RECENT ? UnixMarks.CLOCK : UnixMarks.STAR, x + 13.5F, mid,
                    place.here() ? ink : c.dim());
        } else {
            pen.icon(picture(place), this.skin.iconSet(), x + 8, mid - SIDE_ICON / 2, SIDE_ICON);
        }
        pen.text(pen.cut(place.name(), w - 28 - (place.removable() ? 10 : 0), ShellPen.SMALL), x + 24, mid - 3, ink,
                ShellPen.SMALL);
        drive(pen, new Place(place.kind(), "", false, place.removable(), -1), x + 24, x, y, w, h, 0, 0, ink);
    }

    @Override
    Cell cell(final ShellPen shell, final int x, final int y, final int w, final int h, final boolean over,
              final boolean chosen) {
        final UnixPen pen = (UnixPen) shell;
        this.picked(pen, x + 2, y, 52, 46, over, chosen);
        if (chosen && this.ink().ubuntu() && !this.ink().glass()) {
            pen.frame(x + 2, y, 52, 46, this.colours().accent(), ShellPen.THIN);
        }
        return new Cell(x + 28 - 13.33F, y + 4, 26.67F, x + 28, y + 34.3F, 52, this.colours().ink());
    }

    /* The folder's name in the middle of the bar, which a press turns into the folders on the way to it. */
    private void name(final UnixPen pen, final float middle, final int y, final float room) {
        final String shown = pen.cut(this.window.place(), room / 1.2F, ShellPen.SMALL);
        final float wide = pen.boldWide(shown, ShellPen.SMALL);
        pen.boldMid(shown, middle, y + 7.6F, this.colours().headInk(), ShellPen.SMALL);
        pen.hit("road", middle - wide / 2 - 2, y + 4, wide + 4, 14,
                () -> this.window.openRoad((int) (middle - wide / 2), y + 18));
    }

    private void button(final UnixPen pen, final String id, final String[] mark, final float x, final float y,
                        final float w, final boolean can, final Runnable pressed) {
        final UnixInk.Colours c = this.colours();
        pen.fall(x, y, w, BUTTON_H, c.card(), PagePen.mix(c.card(), 0xFF << 24, 0.075));
        pen.frame(x, y, w, BUTTON_H, c.line(), ShellPen.THIN);
        if (can && pen.over(x, y, w, BUTTON_H)) {
            pen.rect(x, y, w, BUTTON_H, pen.hover());
        }
        pen.glyphMid(mark, x + w / 2, y + BUTTON_H / 2.0F, can ? c.ink() : PagePen.mix(c.dim(), c.card(), 0.4));
        pen.hit(id, x, y, w, BUTTON_H, can ? pressed : () -> { });
    }

    /* Ubuntu's: back and forward, then a button for each folder on the way, on its dark bar. */
    private void road(final UnixPen pen, final int x, final int y, final int end) {
        final int ground = this.colours().head();
        final int ink = this.colours().headInk();
        final int plain = PagePen.mix(ground, ink, 0.12);
        for (int i = 0; i < 2; i++) {
            final boolean can = i == 0 ? this.window.canGoBack() : this.window.canGoForward();
            final float bx = x + 6 + i * BUTTON_W;
            pen.rect(bx, y + 5, BUTTON_W - ShellPen.THIN, 12, can && pen.over(bx, y + 5, BUTTON_W, 12)
                    ? PagePen.mix(ground, ink, 0.24) : plain);
            pen.glyphMid(i == 0 ? UnixMarks.LEFT : UnixMarks.RIGHT, bx + 6, y + 11, can ? ink
                    : PagePen.mix(ground, ink, 0.5));
            pen.hit(i == 0 ? "back" : "forward", bx, y + 5, BUTTON_W, 12, !can ? () -> { }
                    : i == 0 ? this.window::goBack : this.window::goForward);
        }
        this.lightSign(pen, "search", UnixMarks.FIND, end - 37, y + 7.5F, ink, this.window::search);
        this.lightSign(pen, "menu", UnixMarks.LINES, end - 19, y + 8.6F, ink,
                () -> this.window.openMenu(end - 22, y + 19));
        final List<IFilesWindow.Step> road = this.window.road();
        final float room = end - 46 - (x + 38);
        int first = road.size();
        float wide = 0;
        while (first > 0) {
            final float each = Math.min(room, pen.wide(road.get(first - 1).name(), ShellPen.SMALL) + 12.67F);
            if (wide + each > room && first < road.size()) {
                break;
            }
            wide += each;
            first--;
        }
        float px = x + 38;
        for (int i = first; i < road.size(); i++) {
            final IFilesWindow.Step step = road.get(i);
            final boolean last = i == road.size() - 1;
            final String shown = pen.cut(step.name(), room - 12, ShellPen.SMALL);
            final float each = pen.wide(shown, ShellPen.SMALL) + 12;
            pen.rect(px, y + 5, each, 12, last || pen.over(px, y + 5, each, 12) ? PagePen.mix(ground, ink, 0.24)
                    : plain);
            pen.text(shown, px + 6, y + 8.4F, ink, ShellPen.SMALL);
            pen.hit("road." + i, px, y + 5, each, 12, () -> this.window.go(step.target()));
            px += each + ShellPen.THIN;
        }
    }

    private void lightSign(final UnixPen pen, final String id, final String[] mark, final float x, final float y,
                           final int ink, final Runnable pressed) {
        if (pen.over(x - 4, y - 4, mark[0].length() + 8, mark.length + 8)) {
            pen.rect(x - 4, y - 4, mark[0].length() + 8, mark.length + 8, pen.hover());
        }
        pen.glyph(mark, x, y, ink);
        pen.hit(id, x - 4, y - 5, mark[0].length() + 8, mark.length + 10, pressed);
    }
}
