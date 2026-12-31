/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.core.gui.layout.GuiLayout;

/**
 * Where everything stands in Quince OS X's Console: a bar with the filter at its right, the queries on the left and the
 * messages beside them.
 */
public final class QuinceConsoleLayout {

    public static final int PAD = 5;
    /** The bar at the top, with the filter in it. */
    public static final int BAR_H = 22;
    public static final int FILTER_W = 110;
    public static final int FILTER_H = 12;
    /** The queries on the left. */
    public static final int LIST_W = 104;
    public static final int QUERY_H = 14;
    /** A message's line. */
    public static final int ROW_H = 10;
    public static final int DEFAULT_W = 460;
    public static final int DEFAULT_H = 230;
    public static final int MIN_W = 300;
    public static final int MIN_H = 120;

    private QuinceConsoleLayout() {
    }

    /** Where the query {@code index} of the list on the left stands. */
    public static int queryY(final int index) {
        return BAR_H + PAD + index * QUERY_H;
    }

    /** Where the filter starts in a window {@code width} wide. */
    public static int filterX(final int width) {
        return width - FILTER_W - PAD;
    }

    /** The window laid out {@code width} by {@code height}, with {@code queries} of them; for its test. */
    public static GuiLayout layout(final int width, final int height, final int queries) {
        final GuiLayout layout = new GuiLayout(width, height);
        layout.box("filter", filterX(width), PAD, FILTER_W, FILTER_H);
        for (int i = 0; i < queries; i++) {
            layout.box("query" + i, 0, queryY(i), LIST_W, QUERY_H);
        }
        layout.box("messages", LIST_W + 1, BAR_H, width - LIST_W - 1, height - BAR_H);
        return layout;
    }
}
