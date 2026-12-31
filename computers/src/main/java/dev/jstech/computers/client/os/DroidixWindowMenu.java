/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextKey;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The menu a Droidix window's name opens: the whole screen, half of it, kept over the others, or another window of the
 * same app.
 */
final class DroidixWindowMenu {

    private final DesktopState desktop;
    private final DroidixShell shell;
    @Nullable
    private DesktopWindow window;

    private static final int WIDE = 108;
    private static final int ROW = 14;

    DroidixWindowMenu(final DesktopState desktop, final DroidixShell shell) {
        this.desktop = desktop;
        this.shell = shell;
    }

    void open(final DesktopWindow of) {
        this.window = of;
    }

    void render(final DroidixPen pen) {
        final DesktopWindow of = this.window;
        if (of == null || !this.desktop.wm().all().contains(of)) {
            this.shell.close();
            return;
        }
        final DroidixInk.Colours c = pen.colours();
        final List<Entry> entries = List.of(
                new Entry(DroidixMarks.FULL, of.maximized() ? DroidixTexts.LEAVE_FULL_SCREEN
                        : DroidixTexts.FULL_SCREEN, false, of::toggleMaximize),
                new Entry(DroidixMarks.LEFT, DroidixTexts.LEFT_HALF, false, () -> this.half(of, 0)),
                new Entry(DroidixMarks.RIGHT, DroidixTexts.RIGHT_HALF, false, () -> this.half(of, 1)),
                new Entry(DroidixMarks.FLOAT, DroidixTexts.KEEP_ON_TOP, of.onTop(), () -> {
                    of.keepOnTop(!of.onTop());
                    this.desktop.wm().bringToFront(of);
                }),
                new Entry(DroidixMarks.AGAIN, DroidixTexts.NEW_WINDOW, false, () -> this.again(of)));
        final int h = entries.size() * ROW + 7;
        final int x = Math.max(0, Math.min(this.desktop.view().width() - WIDE, of.x()));
        final int y = Math.min(this.desktop.view().height() - h, of.y() + of.titleHeight());
        pen.panel(x, y, WIDE, h);
        pen.hit("window_menu", x, y, WIDE, h, () -> { });
        for (int i = 0; i < entries.size(); i++) {
            final Entry entry = entries.get(i);
            final float at = y + 4 + i * ROW;
            final boolean over = pen.over(x + 3, at, WIDE - 6, ROW);
            if (over || entry.on()) {
                pen.rect(x + 3, at, WIDE - 6, ROW - 1, over ? c.chosen() : c.card());
            }
            pen.glyph(entry.mark(), x + 13 - entry.mark()[0].length() / 2.0F, at + 4, over ? c.onChosen()
                    : entry.on() ? c.accent() : c.dim());
            pen.text(DroidixPen.say(entry.name()), x + 25, at + 3.8F, over ? c.onChosen() : c.ink(),
                    DroidixPen.SMALL);
            pen.hit("window_menu." + i, x + 3, at, WIDE - 6, ROW, () -> {
                this.shell.close();
                entry.does().run();
            });
        }
    }

    /* Half of the desk, the left or the right. */
    private void half(final DesktopWindow of, final int side) {
        this.desktop.wm().half(of, side == 0);
    }

    private void again(final DesktopWindow of) {
        final IDesktopApp app = this.desktop.opener().factoryFor(of.appKey());
        if (app != null && this.desktop.memory().allowOpen(of.appKey())) {
            this.desktop.wm().open(of.appKey(), app);
        }
    }

    /** One of its rows: a mark, what it says, whether it is on and what it does. */
    private record Entry(String[] mark, TextKey name, boolean on, Runnable does) {
    }
}
