/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * Droidix's Files on a computer: a rail of places by their names, the folder's own name over its icons, and along the
 * foot what is picked, with the search and the menu at its end.
 */
final class DroidixFiles extends FilesFace {

    private static final int RAIL_W = 70;
    private static final int ROW_H = 17;
    private static final int HEAD_H = 22;
    private static final int FOOT_H = 14;
    private static final int CELL_W = 49;
    private static final int CELL_H = 46;
    private static final int PICKED_W = 46;
    private static final int PICKED_H = 42;

    DroidixFiles(final IFilesWindow window, final OsSkin skin) {
        super(window, skin);
    }

    @Override
    boolean suits(final OsSkin now, final boolean droidix) {
        return droidix;
    }

    @Override
    int sideW() {
        return RAIL_W;
    }

    @Override
    int sideTop() {
        return 4;
    }

    @Override
    int sideRowH() {
        return ROW_H;
    }

    @Override
    int top() {
        return HEAD_H;
    }

    @Override
    int foot() {
        return FOOT_H;
    }

    @Override
    int cellW() {
        return CELL_W;
    }

    @Override
    int cellH() {
        return CELL_H;
    }

    @Override
    int cellsX() {
        return 8;
    }

    @Override
    int cellsY() {
        return 1;
    }

    @Override
    int nameTop() {
        return 26;
    }

    @Override
    int[] pathField(final int width) {
        return new int[] {RAIL_W + 8, 5, width - RAIL_W - 16, 13};
    }

    @Override
    ShellPen pen(final GuiGraphics g, final Font font, @Nullable final List<ShellPen.Hit> to, final int mouseX,
                 final int mouseY) {
        return new DroidixPen(g, font, to, mouseX, mouseY);
    }

    @Override
    void draw(final ShellPen shell, final int x, final int y, final int width, final int height) {
        final DroidixPen pen = (DroidixPen) shell;
        final DroidixInk.Colours c = pen.colours();
        pen.rect(x, y, RAIL_W, height, c.card());
        final int left = x + RAIL_W + 9;
        float at = left;
        if (this.window.canGoBack()) {
            pen.glyph(UnixMarks.LEFT, left, y + 9, c.ink());
            pen.hit("back", left - 4, y + 3, 12, 17, this.window::goBack);
            at += 10;
        }
        final String items = this.window.items();
        final String name = pen.cut(this.window.place(), width - RAIL_W - 34 - pen.wide(items, ShellPen.SMALL),
                ShellPen.WORDS);
        final float wide = pen.text(name, at, y + 8, c.ink(), ShellPen.WORDS);
        final float from = at;
        pen.hit("road", at - 2, y + 4, wide + 4, 15, () -> this.window.openRoad((int) from, y + 18));
        pen.textTo(items, x + width - 8, y + 9, c.dim(), ShellPen.SMALL);
        final int foot = y + height - FOOT_H;
        pen.rect(x + RAIL_W + 1, foot, width - RAIL_W - 1, FOOT_H, c.card());
        pen.text(pen.cut(this.window.chosen(), width - RAIL_W - 50, ShellPen.SMALL), left, foot + 4, c.dim(),
                ShellPen.SMALL);
        pen.glyph(UnixMarks.LINES, x + width - 13, foot + 4, c.dim());
        pen.hit("menu", x + width - 18, foot, 18, FOOT_H, () -> this.window.openMenu(x + width - 16, foot));
        pen.glyph(UnixMarks.FIND, x + width - 27, foot + 3, c.dim());
        pen.hit("search", x + width - 32, foot, 14, FOOT_H, this.window::search);
    }

    @Override
    void place(final ShellPen shell, final Place place, final int x, final int y, final int w, final int h,
               final boolean over) {
        final DroidixPen pen = (DroidixPen) shell;
        final DroidixInk.Colours c = pen.colours();
        if (place.kind() == Kind.HEADING || place.kind() == Kind.GAP) {
            pen.rect(x + 8, y + h / 2.0F, w - 16, ShellPen.THIN, c.line());
            return;
        }
        if (place.here() || over) {
            pen.rect(x + 3, y + 1, w - 6, 15, place.here() ? c.chosen() : c.high());
        }
        final int ink = place.here() ? c.onChosen() : c.ink();
        pen.text(pen.cut(place.name(), w - 16 - (place.removable() ? 10 : 0), ShellPen.SMALL), x + 10, y + 6, ink,
                ShellPen.SMALL);
        drive(pen, place, x + 10, x, y, w, h, c.high(), c.accent(), ink);
    }

    @Override
    Cell cell(final ShellPen shell, final int x, final int y, final int w, final int h, final boolean over,
              final boolean chosen) {
        final DroidixInk.Colours c = ((DroidixPen) shell).colours();
        if (chosen || over) {
            shell.rect(x + 1, y, PICKED_W, PICKED_H, chosen ? c.chosen() : c.card());
        }
        return new Cell(x + 1 + (PICKED_W - DroidixPen.SHELF_ICON) / 2, y + 5, DroidixPen.SHELF_ICON,
                x + 1 + PICKED_W / 2, y + 29, PICKED_W, chosen ? c.onChosen() : c.ink());
    }
}
