/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the columns of a task manager's table stand: the first takes what the others leave and never less than its
 * least, and the others keep their own widths from the right edge in, the least needed of them left out while there is
 * no room for all. Every heading and every figure keeps to its own column, so none is ever drawn over another.
 */
public record TaskTableLayout(int[] x, int[] w) {

    public TaskTableLayout {
        x = x.clone();
        w = w.clone();
    }

    /**
     * A table {@code width} wide.
     *
     * @param widths what each column asks for; the first is the least the first column makes do with
     * @param keep   the columns after the first in the order they are kept when room is short, the most needed first
     */
    public static TaskTableLayout of(final int width, final int[] widths, final List<Integer> keep) {
        final int[] x = new int[widths.length];
        final int[] w = new int[widths.length];
        final List<Integer> kept = new ArrayList<>();
        int left = width - widths[0];
        for (final int column : keep) {
            if (widths[column] <= left) {
                kept.add(column);
                left -= widths[column];
            } else {
                left = 0;
            }
        }
        int right = width;
        for (int i = widths.length - 1; i > 0; i--) {
            if (!kept.contains(i)) {
                x[i] = -1;
                continue;
            }
            right -= widths[i];
            x[i] = right;
            w[i] = widths[i];
        }
        w[0] = Math.max(0, right);
        return new TaskTableLayout(x, w);
    }

    /** Whether column {@code i} has room on the table. */
    public boolean shows(final int i) {
        return this.x[i] >= 0;
    }

    /** The column at {@code at} from the table's left, or -1. */
    public int columnAt(final double at) {
        for (int i = 0; i < this.x.length; i++) {
            if (this.shows(i) && at >= this.x[i] && at < this.x[i] + this.w[i]) {
                return i;
            }
        }
        return -1;
    }

    /** The column whose left border is within two of {@code at}, which a hand drags to widen it, or -1. */
    public int borderAt(final double at) {
        for (int i = 1; i < this.x.length; i++) {
            if (this.shows(i) && Math.abs(at - this.x[i]) <= 2) {
                return i;
            }
        }
        return -1;
    }
}
