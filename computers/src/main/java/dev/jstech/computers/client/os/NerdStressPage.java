/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.benchmark.BenchDesk;
import dev.jstech.computers.benchmark.BenchJob;
import dev.jstech.computers.benchmark.StressTest;
import dev.jstech.computers.operation.payload.benchmark.BenchStatePayload;
import dev.jstech.computers.operation.payload.benchmark.BenchStatePayload.Stress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;

/** Every core at work for minutes on end: the clock, the heat and the watts as they go, and which core gave first. */
final class NerdStressPage {

    private final NerdbenchApp app;

    private static final int PAD = 12;
    private static final int GRAPH_H = 53;
    private static final int GRAPH_STEP = 56;
    private static final int LEAST_GRAPH = 36;
    private static final float FIGURE = 2.67F;
    private static final int GRID_W = 204;
    private static final int GRID_H = 34;
    private static final int MOST_EVENTS = 4;
    private static final int MINUTE_TICKS = 1_000;
    private static final TextKey[] LENGTHS = {BenchTexts.HALF_HOUR, BenchTexts.TWO_HOURS, BenchTexts.A_NIGHT};

    NerdStressPage(final NerdbenchApp app) {
        this.app = app;
    }

    void draw(final PagePen pen, final BenchStatePayload state, final int x, final int y, final int w, final int h) {
        final NerdLook.Colours c = NerdLook.PALETTE.get();
        final boolean running = state.job().at(BenchJob.STRESS);
        final Stress test = state.stress().orElse(null);
        pen.title(PagePen.say(BenchTexts.STRESS), x + PAD, y + 10, c.ink());
        int top = y + 34;
        if (running && test != null) {
            final String done = PagePen.say(BenchTexts.MINUTES_OF.with(test.done(), test.minutes()));
            pen.small(done, x + PAD, y + 22, c.dim());
            final int bar = x + PAD + pen.smallW(done) + 10;
            final int wide = Math.max(20, x + w - 74 - bar);
            pen.fill(bar, y + 24, wide, 3, c.line());
            pen.fill(bar, y + 24, wide * state.job().percent() / 100, 3, c.accent());
            this.app.plainButton(pen, "stress.stop", PagePen.say(BenchTexts.STOP), x + w - 62, y + 9, 50,
                    this.app::stop);
        } else {
            top = this.begin(pen, c, state, test, x, y, w);
        }
        if (test == null) {
            pen.small(PagePen.say(BenchTexts.NONE_YET), x + PAD, top + 6, c.dim());
            return;
        }
        final int step = Math.clamp((y + h - top - 84) / 3, LEAST_GRAPH, GRAPH_STEP);
        final int tall = Math.min(GRAPH_H, step - 3);
        final int now = last(test.mhz());
        this.graph(pen, c, BenchTexts.CLOCK, now >= 1_000 ? BenchTexts.giga(now) : Integer.toString(now), now >= 1_000
                        ? "GHz" : "MHz", BenchTexts.NEVER_UNDER.with(BenchTexts.clock(test.lowest())), test.mhz(),
                Math.max(1, state.machine().setting().mhz()) * 115 / 100, c.clock(), -1, x + PAD, top, w - 2 * PAD,
                tall);
        this.graph(pen, c, BenchTexts.TEMPERATURE, Integer.toString(last(test.celsius())), "C",
                BenchTexts.THE_LIMIT.with(state.machine().limit()), test.celsius(), state.machine().limit() + 10,
                c.heat(), state.machine().limit(), x + PAD, top + step, w - 2 * PAD, tall);
        this.graph(pen, c, BenchTexts.POWER, Integer.toString(last(test.watts())), "W", BenchTexts.SUPPLY_GIVES.with(
                state.machine().supply()), test.watts(), Math.max(1, most(test.watts()) * 135 / 100), c.weak(), -1,
                x + PAD, top + 2 * step, w - 2 * PAD, tall);
        final int below = top + 3 * step + 4;
        this.cores(pen, c, test, x + PAD, below);
        if (w >= 330) {
            this.events(pen, c, test, running, state.machine().now(), x + 228, below, x + w - PAD);
        }
        if (below + 72 <= y + h) {
            pen.fill(x + PAD, below + 58, w - 2 * PAD, 1, c.line());
            pen.small(pen.cut(PagePen.say(this.verdict(test, running, state.machine().setting().mhz())), w - 2 * PAD),
                    x + PAD, below + 65, c.ink());
        }
    }

    /* How long the next one goes on, a button for each, and how long the last one did. */
    private int begin(final PagePen pen, final NerdLook.Colours c, final BenchStatePayload state, final Stress test,
                      final int x, final int y, final int w) {
        int right = x + w - PAD;
        final boolean busy = !state.job().what().isEmpty();
        for (int i = LENGTHS.length - 1; i >= 0 && !busy; i--) {
            final int minutes = BenchDesk.MINUTES.get(i);
            final String word = PagePen.say(LENGTHS[i]);
            final int wide = pen.smallW(word) + 14;
            right -= wide;
            if (i == 0) {
                this.app.accentButton(pen, "stress." + minutes, word, right, y + 9, wide, () -> this.app.stress(minutes));
            } else {
                this.app.plainButton(pen, "stress." + minutes, word, right, y + 9, wide, () -> this.app.stress(minutes));
            }
            right -= 4;
        }
        final Text said = busy ? BenchTexts.BUSY.text() : test == null ? BenchTexts.HOW_LONG.text()
                : BenchTexts.LASTED.with(test.done(), test.minutes());
        return Math.max(y + 34, pen.wrap(PagePen.say(said), x + PAD, y + 24, test == null ? w - 2 * PAD : Math.max(80,
                right - x - PAD), c.dim()) + 2);
    }

    private void graph(final PagePen pen, final NerdLook.Colours c, final TextKey title, final String figure,
                       final String unit, final Text note, final List<Integer> values, final int most, final int colour,
                       final int limit, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, c.soft());
        pen.small(PagePen.say(title), x + 8, y + (h < 46 ? 3 : 7), c.dim());
        final int wide = pen.figure(figure, x + 8, y + (h < 46 ? 12 : 18), h < 46 ? 1.7F : FIGURE, c.ink());
        pen.small(unit, x + 12 + wide, y + (h < 46 ? 17 : 30), c.dim());
        if (h >= 46) {
            DbGrid.Tiny.draw(pen, PagePen.say(note), x + 8, y + 43, c.dim());
        }
        final int left = x + 84;
        final int room = w - 100;
        final int tall = h - 11;
        if (room < 20) {
            return;
        }
        for (int i = 1; i < 4; i++) {
            pen.fill(left, y + 5 + tall * i / 4, room, 1, c.grid());
        }
        pen.area(left, y + 5, room, tall, values.stream().mapToInt(Integer::intValue).toArray(), most, colour);
        if (limit > 0) {
            final int at = y + 5 + tall - limit * tall / Math.max(1, most);
            for (int i = 0; i + 3 <= room; i += 6) {
                pen.fill(left + i, at, 3, 1, c.heat());
            }
        }
    }

    /* A square a core, the one that slipped marked; smaller, and without their numbers, for a machine of many. */
    private void cores(final PagePen pen, final NerdLook.Colours c, final Stress test, final int x, final int y) {
        pen.strong(PagePen.say(BenchTexts.CORES), x, y, c.ink());
        final int columns = test.cores() <= 24 ? 12 : test.cores() <= 64 ? 16 : 32;
        final int rows = Math.max(1, (test.cores() + columns - 1) / columns);
        final int wide = GRID_W / columns;
        final int tall = Math.max(3, Math.min(17, GRID_H / rows));
        for (int i = 0; i < test.cores() && i / columns * tall < GRID_H; i++) {
            final int cx = x + i % columns * wide;
            final int cy = y + 11 + i / columns * tall;
            final int colour = i == test.slipped() ? c.weak() : c.good();
            pen.fill(cx, cy, wide - 2, tall - (tall > 4 ? 2 : 1), PagePen.mix(colour, c.page(), 0.72));
            pen.fill(cx, cy, wide - 2, 1, colour);
            if (tall >= 12 && wide >= 12) {
                final String number = Integer.toString(i + 1);
                DbGrid.Tiny.draw(pen, number, cx + (wide - 2 - DbGrid.Tiny.width(pen, number)) / 2, cy + (tall - 6) / 2,
                        c.ink());
            }
        }
    }

    private void events(final PagePen pen, final NerdLook.Colours c, final Stress test, final boolean running,
                        final long now, final int x, final int y, final int right) {
        pen.strong(PagePen.say(BenchTexts.HAPPENED), x, y, c.ink());
        final List<StressTest.Event> all = new ArrayList<>(test.events());
        final StressTest.Event last = all.isEmpty() ? null : all.getLast();
        final int quiet = running && last != null && last.kind() == StressTest.Kind.HELD ? (int) ((now - last.at())
                * 60 / MINUTE_TICKS) : 0;
        final int room = MOST_EVENTS - (quiet > 0 ? 1 : 0);
        final List<StressTest.Event> shown = all.size() <= room ? all : all.subList(all.size() - room, all.size());
        int at = y + 12;
        for (final StressTest.Event event : shown) {
            this.event(pen, c, event.at(), word(event), colour(c, event.kind()), x, at, right);
            at += 11;
        }
        if (quiet > 0) {
            this.event(pen, c, now, BenchTexts.NO_FAULT_FOR.with(quiet), c.good(), x, at, right);
        }
    }

    private void event(final PagePen pen, final NerdLook.Colours c, final long when, final Text words, final int colour,
                       final int x, final int y, final int right) {
        pen.small(BenchTexts.hour(when), x, y, c.dim());
        pen.small(pen.cut(PagePen.say(words), right - x - 26), x + 26, y, colour);
    }

    private static Text word(final StressTest.Event event) {
        return switch (event.kind()) {
            case STARTED -> BenchTexts.STARTED.with(event.number());
            case WRONG -> BenchTexts.WRONG.with(event.number());
            case HELD -> BenchTexts.TRIED_AGAIN.text();
            case SLOWED -> BenchTexts.HEAT_SLOWS.with(BenchTexts.clock(event.number()));
            case DONE -> BenchTexts.ENDED.with(event.number());
            case FELL -> BenchTexts.SYSTEM_FELL.text();
            case STOPPED -> BenchTexts.STOPPED.text();
        };
    }

    private static int colour(final NerdLook.Colours c, final StressTest.Kind kind) {
        return switch (kind) {
            case WRONG, SLOWED -> c.weakInk();
            case FELL -> c.bad();
            case DONE -> c.good();
            default -> c.dim();
        };
    }

    /* What gives first, and what would settle it. */
    private Text verdict(final Stress test, final boolean running, final int mhz) {
        final boolean fell = test.events().stream().anyMatch(one -> one.kind() == StressTest.Kind.FELL);
        if (fell) {
            return BenchTexts.DOES_NOT_HOLD.with(StressTest.millivoltsFor(test.least()), StressTest.clockLess(
                    test.least()));
        }
        if (test.slips() > 0) {
            return BenchTexts.WEAKEST.with(test.slipped() + 1, StressTest.millivoltsFor(test.least()),
                    StressTest.clockLess(test.least()));
        }
        if (test.lowest() > 0 && test.lowest() < mhz * 99 / 100) {
            return BenchTexts.HELD_BACK.with(BenchTexts.clock(test.lowest()));
        }
        final int more = test.least() - StressTest.SAFE;
        return running ? BenchTexts.SO_FAR.text() : test.least() < StressTest.HOLDS_EASILY && more > 0
                ? BenchTexts.HOLDS_MORE.with(more) : BenchTexts.HOLDS.text();
    }

    private static int last(final List<Integer> values) {
        return values.isEmpty() ? 0 : values.getLast();
    }

    private static int most(final List<Integer> values) {
        return values.stream().mapToInt(Integer::intValue).max().orElse(1);
    }
}
