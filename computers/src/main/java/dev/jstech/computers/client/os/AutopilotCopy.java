/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import org.jetbrains.annotations.Nullable;

/**
 * Frames 12's copy window: how far it is with its two buttons, the speed so far under Autopilot's line and faded below
 * it, and the file in hand, the time and the items left. What is copied and from where to where is on the window's bar.
 */
@TextHolder
final class AutopilotCopy {

    static final int W = 238;
    static final int H = 124;
    private static final int GRAPH_H = 36;
    private static final int STEP = 10;
    private static final int PAUSE_W = 38;
    private static final int CANCEL_W = 42;
    private static final int BUTTON_H = 13;
    private static final int FIGURES_X = 76;
    /* How much of the card's own colour the area under the line has in it. */
    private static final double FADED = 0.62;

    private static final CountText COPYING = new CountText(TextKey.of("jsc.copy_12.copying.one", "Copying one item"),
            TextKey.of("jsc.copy_12.copying", "Copying %s items"));
    private static final CountText MOVING = new CountText(TextKey.of("jsc.copy_12.moving.one", "Moving one item"),
            TextKey.of("jsc.copy_12.moving", "Moving %s items"));
    private static final TextKey FROM_TO = TextKey.of("jsc.copy_12.from_to", "From %s to %s");
    private static final TextKey PAUSE = TextKey.of("jsc.copy_12.pause", "Pause");
    private static final TextKey GO_ON = TextKey.of("jsc.copy_12.go_on", "Resume");
    private static final TextKey NAME = TextKey.of("jsc.copy_12.name", "Name");
    private static final TextKey TIME = TextKey.of("jsc.copy_12.time", "Time remaining");
    private static final TextKey ITEMS = TextKey.of("jsc.copy_12.items", "Items remaining");

    private AutopilotCopy() {
    }

    /** What the window is called: how many things are on their way. */
    static String title(@Nullable final CopyRun run, final boolean moves) {
        return GameText.resolve((moves ? MOVING : COPYING).of(run == null ? 0 : run.items()));
    }

    /** What it is about: where from and where to. */
    static String about(@Nullable final CopyRun run) {
        return run == null ? "" : GameText.resolve(FROM_TO.with(run.current().from(), run.current().to()));
    }

    /** Draws it, and answers where Pause and Cancel are, each its left, top, width and height. */
    static int[][] draw(final AutopilotPen pen, final CopyRun run, final int x, final int y, final int w) {
        pen.text(CopyProgressApp.percentLine(run), x + 8, y + 7, pen.ink(), ShellPen.SMALL);
        final int[] pause = {x + w - 92, y + 3, PAUSE_W, BUTTON_H};
        final int[] cancel = {x + w - 50, y + 3, CANCEL_W, BUTTON_H};
        pen.button("pause", ShellPen.say(run.paused() ? GO_ON : PAUSE), pause[0], pause[1], PAUSE_W, BUTTON_H,
                run.paused(), () -> { });
        pen.button("cancel", ShellPen.say(CopyTexts.CANCEL), cancel[0], cancel[1], CANCEL_W, BUTTON_H, false,
                () -> { });
        graph(pen, run, x + 8, y + 21, w - 16);
        figure(pen, NAME, run.current().name(), x, y + 63, w);
        figure(pen, TIME, GameText.resolve(CopyTexts.ABOUT_SECONDS.with(Math.max(1, run.secondsLeft()))), x, y + 73,
                w);
        figure(pen, ITEMS, GameText.resolve(CopyTexts.ITEMS_LEFT.with(run.itemsLeft(),
                CopyProgressApp.mb(run.mbTotal() - run.mbDone()))), x, y + 83, w);
        return new int[][] {pause, cancel};
    }

    private static void figure(final AutopilotPen pen, final TextKey said, final String value, final int x,
                               final int y, final int w) {
        final float at = x + Math.max(FIGURES_X, 8 + pen.wide(ShellPen.say(said), ShellPen.SMALL) + 6);
        pen.text(ShellPen.say(said), x + 8, y, pen.dim(), ShellPen.SMALL);
        pen.text(pen.cut(value, x + w - 8 - at, ShellPen.SMALL), at, y, pen.ink(), ShellPen.SMALL);
    }

    /* The speed so far, the line going from blue to rose with it: the same waver every time for the same copy. */
    private static void graph(final AutopilotPen pen, final CopyRun run, final int x, final int y, final int w) {
        final AutopilotArt.Colours c = pen.colours();
        pen.rect(x, y, w, GRAPH_H, c.card());
        pen.frame(x, y, w, GRAPH_H, c.paneEdge(), ShellPen.THIN);
        for (int at = x + STEP; at < x + w; at += STEP) {
            pen.rect(at, y + ShellPen.THIN, ShellPen.THIN, GRAPH_H - 2 * ShellPen.THIN, c.paneLow());
        }
        final int reached = (int) Math.floor((w - 2) * run.fraction());
        for (int i = 0; i < reached; i++) {
            final double along = i / (double) reached * 2;
            final int ink = along < 1 ? PagePen.mix(c.fadeFrom(), c.fadeMid(), along)
                    : PagePen.mix(c.fadeMid(), c.fadeTo(), along - 1);
            final float top = y + GRAPH_H - 1 - (float) (CopyProgressApp.speedAt(i / (double) Math.max(1, w - 2),
                    run.current().job()) * (GRAPH_H - 2));
            pen.rect(x + ShellPen.THIN + i, top, 1, y + GRAPH_H - ShellPen.THIN - top, PagePen.mix(ink, c.card(),
                    FADED));
            pen.rect(x + ShellPen.THIN + i, top, 1, ShellPen.EDGE, ink);
        }
    }
}
