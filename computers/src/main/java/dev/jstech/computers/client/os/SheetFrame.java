/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.List;
import java.util.function.IntConsumer;
import org.jetbrains.annotations.Nullable;

/** What stands round a page of a window of tabs: the tabs over it, one of them up, and the keys at its foot. */
final class SheetFrame {

    /** How much of the window the tabs take, and the keys. */
    static final int TAB_H = 14;
    static final int FOOT_H = 22;
    static final int EDGE = 4;
    private static final int KEY_W = 53;
    /** What a tab keeps round its name, and round one that had to be cut. */
    private static final int AIR = 14;
    private static final int LEAST_AIR = 6;

    private SheetFrame() {
    }

    /**
     * Draws the panel and its tabs; gives where the page under them begins.
     *
     * @param h      how tall the tabs and the panel are together
     * @param picked what a press on a tab does, told which
     */
    static int tabs(final PagePen pen, final int x, final int y, final int w, final int h, final List<Tab> tabs,
                    final int chosen, final IntConsumer picked) {
        final int top = y + EDGE + TAB_H;
        pen.skin().panel(pen.graphics(), x + EDGE, top, w - 2 * EDGE, h - EDGE - TAB_H);
        // Tabs with no room for the air round their names give of it first, all alike, and are cut only after that.
        final int room = w - 12;
        final int names = tabs.stream().mapToInt(one -> pen.smallW(one.name())).sum();
        final int air = Math.max(LEAST_AIR, Math.min(AIR, (room - names) / tabs.size()));
        final int most = names + air * tabs.size() <= room ? room : room / tabs.size();
        int tx = x + 6;
        for (int i = 0; i < tabs.size(); i++) {
            final int nth = i;
            final String name = tabs.get(i).name();
            final int wide = Math.min(pen.smallW(name) + air, most);
            final boolean up = i == chosen;
            pen.skin().tab(pen.graphics(), pen.font(), tx - (up ? 1 : 0), top - TAB_H + (up ? 0 : 2),
                    wide + (up ? 2 : 0), TAB_H - (up ? -1 : 2), "", up);
            final String shown = pen.cut(name, wide - LEAST_AIR);
            pen.small(shown, tx + (wide - pen.smallW(shown)) / 2, top - TAB_H + (up ? 4 : 5), pen.ink());
            pen.spot("tab." + tabs.get(i).id(), tx, top - TAB_H, wide, TAB_H, () -> picked.accept(nth));
            tx += wide;
        }
        return top;
    }

    /**
     * Draws OK, Cancel and Apply at a window's foot.
     *
     * @param foot  the window's bottom edge
     * @param apply what Apply does, or null while there is nothing to apply
     */
    static void keys(final PagePen pen, final int x, final int foot, final int w, final Runnable ok,
                     final Runnable cancel, @Nullable final Runnable apply) {
        final int at = foot - 17;
        final int right = x + w - EDGE;
        pen.button("ok", right - 3 * KEY_W - 8, at, KEY_W, PagePen.say(SettingsTexts.OK), true, ok);
        pen.button("cancel", right - 2 * KEY_W - 4, at, KEY_W, PagePen.say(SettingsTexts.CANCEL), false, cancel);
        if (apply != null) {
            pen.button("apply", right - KEY_W, at, KEY_W, PagePen.say(SettingsTexts.APPLY), false, apply);
        } else {
            pen.buttonOff(right - KEY_W, at, KEY_W, PagePen.say(SettingsTexts.APPLY));
        }
    }

    /** A tab: what it is known by, as {@code tab.<id>}, and what is written on it. */
    record Tab(String id, String name) {
    }
}
