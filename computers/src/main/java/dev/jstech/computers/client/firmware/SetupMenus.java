/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import java.util.List;

/** Moving about a home menu of two columns, whose lines are counted down one column and then down the next. */
final class SetupMenus {

    private SetupMenus() {
    }

    /** The line at that place, counted down the columns. */
    static ISetupFace.Item at(final List<List<ISetupFace.Item>> menu, final int line) {
        int left = line;
        for (final List<ISetupFace.Item> column : menu) {
            if (left < column.size()) {
                return column.get(left);
            }
            left -= column.size();
        }
        return menu.getLast().getLast();
    }

    /** The line above or below, staying on the menu. */
    static int vertical(final List<List<ISetupFace.Item>> menu, final int line, final int way) {
        return Math.clamp(line + way, 0, menu.stream().mapToInt(List::size).sum() - 1);
    }

    /** The line beside it in the column to the left or the right, or the same line at the edge. */
    static int horizontal(final List<List<ISetupFace.Item>> menu, final int line, final int way) {
        int start = 0;
        for (int column = 0; column < menu.size(); column++) {
            final int size = menu.get(column).size();
            if (line < start + size) {
                final int to = column + way;
                if (to < 0 || to >= menu.size()) {
                    return line;
                }
                final int down = Math.min(line - start, menu.get(to).size() - 1);
                return way > 0 ? start + size + down : start - menu.get(to).size() + down;
            }
            start += size;
        }
        return line;
    }
}
