/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import java.util.Arrays;

/**
 * Where the columns of Frames 10's and 11's Processes page stand (computers/docs/design/operating-systems.md): the
 * name, then a column for each resource, laid from the page's right edge. On a page too narrow for all of them the
 * least needed go, power usage first, so the name always keeps room to be read; CPU and memory always stay. Pure
 * numbers, from the page's left edge, which the page draws by and its test checks.
 */
public final class ProcessTableLayout {

    /** The columns by their place: name, status, CPU, memory, disk, network, GPU, power usage. */
    public static final int NAME = 0;
    public static final int STATUS = 1;
    public static final int CPU = 2;
    public static final int MEMORY = 3;
    public static final int DISK = 4;
    public static final int NETWORK = 5;
    public static final int GPU = 6;
    public static final int POWER = 7;
    /** The least the name column keeps, while there are columns left to give up for it. */
    public static final int NAME_MIN = 72;
    /* How wide each column right of the name is, by its place. */
    private static final int[] WIDTHS = {0, 48, 42, 48, 44, 34, 24, 46};
    /** All the columns right of the name together, summed from their widths so the two never disagree. */
    public static final int RIGHT_W = Arrays.stream(WIDTHS).sum();
    /* The order the columns go in on a narrow page: power usage, GPU, network, status, disk. */
    private static final int[] GIVEN_UP = {POWER, GPU, NETWORK, STATUS, DISK};
    private static final int NAME_X = 2;

    private ProcessTableLayout() {
    }

    /** Each column's left edge on a page {@code width} wide, or -1 for a column the page has no room for. */
    public static int[] grouped(final int width) {
        final boolean[] shown = new boolean[WIDTHS.length];
        Arrays.fill(shown, true);
        int right = RIGHT_W;
        for (final int column : GIVEN_UP) {
            if (width - right - NAME_X >= NAME_MIN) {
                break;
            }
            shown[column] = false;
            right -= WIDTHS[column];
        }
        final int[] col = new int[WIDTHS.length];
        col[NAME] = NAME_X;
        int at = width;
        for (int i = WIDTHS.length - 1; i > NAME; i--) {
            if (shown[i]) {
                at -= WIDTHS[i];
                col[i] = at;
            } else {
                col[i] = -1;
            }
        }
        return col;
    }

    /** Where column {@code index} ends: the next column shown, or the page's right edge. */
    public static int next(final int[] col, final int index, final int width) {
        for (int i = index + 1; i < col.length; i++) {
            if (col[i] >= 0) {
                return col[i];
            }
        }
        return width;
    }
}
