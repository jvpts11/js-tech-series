/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.benchmark.BenchJob;
import dev.jstech.computers.benchmark.BenchTest;
import dev.jstech.computers.operation.payload.benchmark.BenchStatePayload;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;

/** Where a run is begun and followed: each test as it is made, one core first, then all of them and the graphics. */
final class NerdRunPage {

    private final NerdbenchApp app;

    private static final int PAD = 12;
    private static final List<BenchTest> ALL = List.of(BenchTest.values());
    private static final int TESTS = ALL.size();
    private static final int ROW_H = 14;

    NerdRunPage(final NerdbenchApp app) {
        this.app = app;
    }

    void draw(final PagePen pen, final BenchStatePayload state, final int x, final int y, final int w, final int h) {
        final NerdLook.Colours c = NerdLook.PALETTE.get();
        final BenchJob job = state.job();
        final boolean running = job.at(BenchJob.RUN);
        pen.title(PagePen.say(BenchTexts.RUN), x + PAD, y + 10, c.ink());
        if (running) {
            pen.small(pen.cut(PagePen.say(BenchTexts.RUNNING.with(Math.min(job.step() + 1, job.steps()), job.steps(),
                    test(job.step()))), w - 90), x + PAD, y + 22, c.dim());
            pen.fill(x + PAD, y + 34, w - 2 * PAD, 3, c.line());
            pen.fill(x + PAD, y + 34, (w - 2 * PAD) * job.percent() / 100, 3, c.accent());
            this.app.plainButton(pen, "run.stop", PagePen.say(BenchTexts.STOP), x + w - 62, y + 9, 50, this.app::stop);
        } else {
            final boolean busy = !job.what().isEmpty();
            pen.wrap(PagePen.say(busy ? BenchTexts.BUSY : BenchTexts.ABOUT_RUN), x + PAD, y + 22, w - 110, c.dim());
            if (!busy) {
                this.app.accentButton(pen, "run.begin", PagePen.say(BenchTexts.RUN_IT), x + w - 88, y + 9, 76,
                        this.app::run);
            }
        }
        int top = y + 46;
        if (state.fell() && !running) {
            top = this.app.fell(pen, x + PAD, top, w - 2 * PAD) + 6;
        }
        final int half = (w - 2 * PAD - 12) / 2;
        final int step = running ? job.step() : -1;
        this.column(pen, c, BenchTexts.ONE_CORE, x + PAD, top, half, step, 0, running ? job.made() : List.of());
        this.column(pen, c, BenchTexts.EVERY_CORE, x + PAD + half + 12, top, half, step, TESTS, List.of());
        final int below = top + 14 + TESTS * ROW_H + 6;
        if (below + 30 > y + h) {
            return;
        }
        pen.fill(x + PAD, below, w - 2 * PAD, 1, c.line());
        pen.strong(PagePen.say(BenchTexts.GRAPHICS), x + PAD, below + 7, c.ink());
        this.state(pen, c, step, 2 * TESTS, x + PAD + half, below + 7);
        pen.strong(PagePen.say(BenchTexts.MACHINE_NOW), x + PAD + half + 12, below + 7, c.ink());
        final BenchStatePayload.Machine now = state.machine();
        pen.small(pen.cut(BenchTexts.setting(now.setting()), half), x + PAD + half + 12, below + 18, now.clockPercent()
                < 100 ? c.weakInk() : c.dim());
    }

    /* The nine tests, each with what it made or whether it waits, from the step they begin at. */
    private void column(final PagePen pen, final NerdLook.Colours c, final TextKey title, final int x, final int y,
                        final int w, final int step, final int from, final List<Integer> made) {
        pen.strong(PagePen.say(title), x, y, c.ink());
        for (int i = 0; i < TESTS; i++) {
            final int at = y + 14 + i * ROW_H;
            final boolean on = step == from + i;
            pen.fill(x, at, w, ROW_H - 2, on ? c.mine() : c.soft());
            pen.small(pen.cut(PagePen.say(BenchTexts.test(ALL.get(i))), w - 60), x + 6, at + 3, c.ink());
            if (i < made.size()) {
                pen.smallTo(BenchTexts.number(made.get(i)), x + w - 6, at + 3, c.ink());
            } else {
                this.state(pen, c, step, from + i, x + w - 6, at + 3);
            }
        }
    }

    private void state(final PagePen pen, final NerdLook.Colours c, final int step, final int mine, final int right,
                       final int y) {
        if (step >= 0) {
            pen.smallTo(PagePen.say(step == mine ? BenchTexts.AT_WORK : step > mine ? BenchTexts.DONE
                    : BenchTexts.WAITS), right, y, step == mine ? c.accent() : step > mine ? c.good() : c.dim());
        }
    }

    private static Text test(final int step) {
        return step >= 2 * TESTS ? BenchTexts.GRAPHICS.text() : BenchTexts.test(ALL.get(step % TESTS)).text();
    }
}
