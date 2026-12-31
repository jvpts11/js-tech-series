/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.client.term.TermFace;
import dev.jstech.computers.client.term.TextScreenPainter;
import dev.jstech.core.gui.TextScreen;
import org.jetbrains.annotations.Nullable;

/**
 * A maker's firmware that is all characters: a screen of 84 columns and 33 rows, each cell in its own colours, as the
 * terminals those machines were set up at.
 */
abstract class AbstractTextFace extends AbstractHouseFace {

    static final int COLUMNS = 84;
    static final int ROWS = 33;
    /* Where the first cell is on the glass, and how far apart the cells are. */
    static final int LEFT = 4;
    static final int TOP = 6;
    static final int CELL_W = 6;
    static final int CELL_H = 10;
    private static final long BLINK_MS = 500L;

    /** The whole screen as it stands. */
    abstract TextScreen screen(Setup setup);

    /** The same while the machine tests itself, {@code elapsed} of {@code total} ticks into it. */
    abstract TextScreen testing(Setup setup, int elapsed, int total);

    /** The colour of the glass behind the characters. */
    abstract int ground();

    /** Says on the glass which places answer a click; none, unless the firmware's screen has any. */
    void places(final SetupCanvas c, final Setup setup) {
    }

    @Override
    public void paint(final SetupCanvas c, final Setup setup) {
        draw(c, screen(setup));
        places(c, setup);
    }

    @Override
    public void paintStart(final SetupCanvas c, final Setup setup, final int elapsed, final int total) {
        draw(c, testing(setup, elapsed, total));
    }

    /** The card's own agent paints the systems from the network, in its own characters. */
    @Override
    @Nullable
    public NetColours network() {
        return null;
    }

    /** Whether the cursor shows, which blinks. */
    static boolean blink() {
        return System.currentTimeMillis() / BLINK_MS % 2L == 0L;
    }

    /** {@code text} cut to the columns it has. */
    static String cut(final String text, final int columns) {
        return text.length() <= columns ? text : text.substring(0, Math.max(0, columns - 2)) + "..";
    }

    /** Has a block of cells answer a click. */
    static void answers(final SetupCanvas c, final int column, final int row, final int columns, final int rows,
                        final Runnable pressed) {
        c.answers(LEFT + column * CELL_W, TOP + row * CELL_H, columns * CELL_W, rows * CELL_H, pressed);
    }

    private void draw(final SetupCanvas c, final TextScreen screen) {
        c.fill(0, 0, W, H, ground());
        TextScreenPainter.paint(c.graphics(), c.font(), TermFace.SMALL, screen, LEFT, TOP, CELL_H);
    }
}
