/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.WorkspaceSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Every window of Droidix's at once: the desks along the top, each a small picture of itself, and under them the
 * windows of the desk that is up, as large as there is room for. A press goes to one; a window held and let go over a
 * desk goes to live there.
 */
final class DroidixDesks {

    private final DesktopState desktop;
    private final DroidixShell shell;
    /** The window held over the desks, and whether it was moved since. */
    @Nullable
    private DesktopWindow held;
    private double takenX;
    private double takenY;
    private double atX;
    private double atY;
    private boolean moved;
    /** Where each desk was drawn last. */
    private final List<DroidixPen.Hit> places = new ArrayList<>();
    /** How many desks there are to go to, at least as many as have a window. */
    private int desks = 1;

    private static final float DESK_W = 72;
    private static final float DESK_H = 45.33F;
    private static final int DESK_STEP = 84;
    private static final int NEW_W = 46;
    private static final int DESKS_Y = 24;
    private static final int CARDS_Y = 98;
    private static final int GAP = 18;
    private static final int SIDE = 24;
    private static final int MOST_ACROSS = 3;
    private static final double SLOP = 3.0;

    DroidixDesks(final DesktopState desktop, final DroidixShell shell) {
        this.desktop = desktop;
        this.shell = shell;
    }

    void render(final DroidixPen pen, final int sw, final int sh) {
        final DroidixInk.Colours c = pen.colours();
        pen.rect(0, 0, sw, sh, c.deep());
        pen.hit("desks", 0, 0, sw, sh - DroidixShell.BAND, this.shell::close);
        this.desks(pen, sw, sh);
        this.cards(pen, sw, sh);
        if (this.held != null && this.moved) {
            final float w = DESK_W * 0.8F;
            this.miniature(pen, this.held, (float) this.atX - w / 2, (float) this.atY - 12, w, w * 0.6F, true);
        }
    }

    /** The pointer moved with a window in hand; answers whether one was. */
    boolean dragged(final double mx, final double my) {
        if (this.held == null) {
            return false;
        }
        this.moved |= Math.abs(mx - this.takenX) + Math.abs(my - this.takenY) > SLOP;
        this.atX = mx;
        this.atY = my;
        return true;
    }

    /** The button let go: the window goes to the desk under it, or, when it never moved, comes forward. */
    void released() {
        final DesktopWindow window = this.held;
        this.held = null;
        if (window == null) {
            return;
        }
        if (!this.moved) {
            this.shell.close();
            this.desktop.wm().focus(window);
            return;
        }
        for (int i = 0; i < this.places.size(); i++) {
            if (this.places.get(i).holds(this.atX, this.atY)) {
                this.desktop.wm().occupy(window, WorkspaceSet.only(i));
                this.desks = Math.max(this.desks, i + 1);
                return;
            }
        }
    }

    private void desks(final DroidixPen pen, final int sw, final int sh) {
        final DroidixInk.Colours c = pen.colours();
        this.places.clear();
        int used = this.desktop.wm().workspace() + 1;
        for (final DesktopWindow window : this.desktop.wm().all()) {
            used = Math.max(used, WorkspaceSet.first(window.workspaces()) + 1);
        }
        this.desks = Math.min(WorkspaceSet.COUNT, Math.max(this.desks, used));
        final boolean more = this.desks < WorkspaceSet.COUNT;
        int x = (sw - this.desks * DESK_STEP - (more ? NEW_W : -12)) / 2;
        for (int i = 0; i < this.desks; i++) {
            final int desk = i;
            if (i == this.desktop.wm().workspace()) {
                pen.rect(x - 2, DESKS_Y - 2, DESK_W + 4, DESK_H + 4, c.accent());
            }
            this.picture(pen, i, x, sw, sh);
            pen.textMid(DroidixPen.say(DroidixTexts.DESK.with(i + 1)), x + DESK_W / 2, DESKS_Y + 51, c.bar(),
                    DroidixPen.SMALL);
            pen.hit("desk." + i, x - 2, DESKS_Y - 2, DESK_W + 4, DESK_H + 16, () -> this.go(desk));
            this.places.add(new DroidixPen.Hit("", x - 2, DESKS_Y - 2, DESK_W + 4, DESK_H + 16, () -> { }));
            x += DESK_STEP;
        }
        if (more) {
            pen.rect(x, DESKS_Y, NEW_W, DESK_H, c.solid());
            pen.hover(x, DESKS_Y, NEW_W, DESK_H);
            pen.glyphMid(DroidixMarks.PLUS, x + NEW_W / 2.0F, DESKS_Y + DESK_H / 2, c.accent());
            pen.textMid(DroidixPen.say(DroidixTexts.NEW_DESK), x + NEW_W / 2.0F, DESKS_Y + 51, c.bar(),
                    DroidixPen.SMALL);
            final int next = this.desks;
            pen.hit("desk.new", x, DESKS_Y, NEW_W, DESK_H + 14, () -> {
                this.desks = next + 1;
                this.go(next);
            });
            this.places.add(new DroidixPen.Hit("", x, DESKS_Y, NEW_W, DESK_H + 14, () -> { }));
        }
    }

    /* A desk as it is, small: its wallpaper and the places of its windows. */
    private void picture(final DroidixPen pen, final int desk, final int x, final int sw, final int sh) {
        final DroidixInk.Colours c = pen.colours();
        final ResourceLocation wall = WallpaperPainter.of(this.desktop, this.desktop.prefs().wallpaper())
                .picture(WallpaperPainter.hangsDark(this.desktop));
        final int wide = (int) DESK_W;
        final int tall = Math.round(DESK_H);
        pen.graphics().blit(wall, x, DESKS_Y, wide, tall, 0.0F, 0.0F, IWallpaper.PICTURE_W, IWallpaper.PICTURE_H,
                IWallpaper.PICTURE_W, IWallpaper.PICTURE_H);
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (window.minimized() || window.dialog() || !window.on(desk)) {
                continue;
            }
            final float wx = x + window.x() * DESK_W / sw;
            final float wy = DESKS_Y + window.y() * DESK_H / sh;
            final float ww = window.width() * DESK_W / sw;
            final float wh = window.height() * DESK_H / sh;
            pen.rect(wx, wy, ww, wh, c.solid());
            pen.frame(wx, wy, ww, wh, c.line(), DroidixPen.THIN);
            pen.rect(wx, wy, ww, 2, c.chosen());
        }
    }

    /* The windows of the desk that is up, in rows of three, each keeping its shape. */
    private void cards(final DroidixPen pen, final int sw, final int sh) {
        final List<DesktopWindow> shown = new ArrayList<>();
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (!window.dialog() && window.on(this.desktop.wm().workspace())) {
                shown.addFirst(window);
            }
        }
        final int foot = sh - DroidixShell.BAND - 8;
        if (shown.isEmpty()) {
            pen.textMid(DroidixPen.say(DroidixTexts.NO_WINDOWS), sw / 2.0F, (CARDS_Y + foot) / 2.0F,
                    pen.colours().bar(), DroidixPen.WORDS);
            return;
        }
        final int rows = (shown.size() + MOST_ACROSS - 1) / MOST_ACROSS;
        final float tall = (foot - CARDS_Y - (rows - 1) * GAP) / (float) rows;
        for (int row = 0; row < rows; row++) {
            final List<DesktopWindow> across = shown.subList(row * MOST_ACROSS,
                    Math.min(shown.size(), (row + 1) * MOST_ACROSS));
            float wide = (across.size() - 1) * (float) GAP;
            for (final DesktopWindow window : across) {
                wide += window.width() * tall / Math.max(1, window.height());
            }
            final float fit = Math.min(1.0F, (sw - 2 * SIDE) / wide);
            float x = (sw - wide * fit) / 2;
            for (final DesktopWindow window : across) {
                final float w = window.width() * tall / Math.max(1, window.height()) * fit;
                final float h = tall * fit;
                final float y = CARDS_Y + row * (tall + GAP) + (tall - h) / 2;
                this.card(pen, window, x, y, w, h);
                x += w + GAP * fit;
            }
        }
    }

    private void card(final DroidixPen pen, final DesktopWindow window, final float x, final float y, final float w,
                      final float h) {
        final DroidixInk.Colours c = pen.colours();
        this.miniature(pen, window, x, y, w, h, window == this.desktop.wm().focused());
        pen.hit("window." + window.appKey(), x, y, w, h, () -> {
            this.held = window;
            this.moved = false;
            this.takenX = this.shell.pressedX();
            this.takenY = this.shell.pressedY();
        });
        if (pen.over(x, y, w, h)) {
            pen.frame(x - 1.33F, y - 1.33F, w + 2.67F, h + 2.67F, c.accent(), DroidixPen.EDGE);
            pen.rect(x + w - 15, y + 2, 13, 13, c.solid());
            pen.glyphMid(DroidixMarks.CROSS, x + w - 8.5F, y + 8.5F, c.ink());
            pen.hit("close." + window.appKey(), x + w - 15, y + 2, 13, 13,
                    () -> this.desktop.wm().askClose(window));
        }
    }

    private void miniature(final DroidixPen pen, final DesktopWindow window, final float x, final float y,
                           final float w, final float h, final boolean lit) {
        window.renderThumbnail(pen.graphics(), this.desktop.textFont(), this.desktop.prefs().skin(), Math.round(x),
                Math.round(y), Math.round(w), Math.round(h), this.desktop.view().width(),
                this.desktop.view().height(), this.desktop.view().panelReserve(), this.desktop.view().workAreaTop());
        if (lit) {
            pen.frame(x - 1.33F, y - 1.33F, w + 2.67F, h + 2.67F, pen.colours().accent(), DroidixPen.EDGE);
        }
    }

    private void go(final int desk) {
        this.desktop.switchWorkspace(desk);
    }
}
