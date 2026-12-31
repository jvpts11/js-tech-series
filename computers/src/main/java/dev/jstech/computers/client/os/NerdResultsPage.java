/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.benchmark.BenchBoard;
import dev.jstech.computers.benchmark.BenchRun;
import dev.jstech.computers.benchmark.BenchScores;
import dev.jstech.computers.benchmark.BenchTest;
import dev.jstech.computers.operation.payload.benchmark.BenchStatePayload;
import dev.jstech.core.text.GameText;
import java.util.List;
import net.minecraft.client.Minecraft;

/** What one run made: its three scores, every test beside the same machine at its own settings, and who is on the list. */
final class NerdResultsPage {

    private final NerdbenchApp app;

    private static final int PAD = 12;
    private static final int LIST_W = 120;
    private static final int BARS_TOP = 110;
    private static final int BARS_LEFT = 91;
    private static final int NOTE_H = 40;
    private static final double PITCH = 13.6;
    private static final double LEAST_PITCH = 10.0;
    private static final int MOST_PLACES = 5;
    private static final float FIGURE = 2.67F;
    private static final double HEADROOM = 1.025;

    NerdResultsPage(final NerdbenchApp app) {
        this.app = app;
    }

    void draw(final PagePen pen, final BenchStatePayload state, final int x, final int y, final int w, final int h) {
        final NerdLook.Colours c = NerdLook.PALETTE.get();
        final BenchRun run = this.app.shownRun();
        if (run == null) {
            this.nothing(pen, c, x, y, w);
            return;
        }
        final String again = PagePen.say(BenchTexts.RUN_AGAIN);
        pen.title(pen.cut(PagePen.say(BenchTexts.NAMED_AT.with(NerdbenchApp.nameOf(run), BenchTexts.when(run.at(),
                state.machine().now()))), (int) ((w - 110) * 0.8)), x + PAD, y + 10, c.ink());
        pen.small(pen.cut(BenchTexts.setting(run.setting()), w - 110), x + PAD, y + 22, c.dim());
        this.app.accentButton(pen, "run.again", again, x + w - 88, y + 9, 76, this.app::run);
        final int card = (w - 2 * PAD - 12) / 3;
        this.card(pen, c, x + PAD, y + 36, card, PagePen.say(BenchTexts.ONE_CORE), run.scores().one(), run.own().one(),
                run);
        this.card(pen, c, x + PAD + card + 6, y + 36, card, PagePen.say(BenchTexts.EVERY_CORE), run.scores().every(),
                run.own().every(), run);
        this.card(pen, c, x + PAD + 2 * (card + 6), y + 36, card, PagePen.say(BenchTexts.GRAPHICS), run.scores()
                .graphics(), run.own().graphics(), run);
        final boolean listed = w >= 330;
        final int split = listed ? x + w - LIST_W : x + w;
        final boolean noted = h >= BARS_TOP + (int) (BenchTest.values().length * LEAST_PITCH) + NOTE_H + 6;
        final int foot = y + h - (noted ? NOTE_H + 8 : 6);
        this.tests(pen, c, run, x, y, split, foot);
        if (listed) {
            this.list(pen, c, state, run, split, y + BARS_TOP, x + w - PAD, foot - 4);
        }
        if (noted) {
            pen.fill(x + PAD, foot, w - 2 * PAD, 1, c.line());
            this.note(pen, c, state, run, x + PAD, foot + 8, w - 2 * PAD);
        }
    }

    private void nothing(final PagePen pen, final NerdLook.Colours c, final int x, final int y, final int w) {
        int at = y + 10;
        pen.title(PagePen.say(BenchTexts.NOTHING_YET), x + PAD, at, c.ink());
        at = pen.wrap(PagePen.say(BenchTexts.NOTHING_YET_WHY), x + PAD, at + 16, w - 2 * PAD, c.dim());
        if (this.app.state().fell()) {
            at = this.app.fell(pen, x + PAD, at + 6, w - 2 * PAD);
        }
        this.app.accentButton(pen, "run.first", PagePen.say(BenchTexts.RUN), x + PAD, at + 8, 80, this.app::run);
    }

    private void card(final PagePen pen, final NerdLook.Colours c, final int x, final int y, final int w,
                      final String title, final int score, final int own, final BenchRun run) {
        pen.fill(x, y, w, 54, c.soft());
        pen.fill(x, y, w, 1, c.accent());
        pen.small(title, x + 8, y + 7, c.dim());
        if (score == 0) {
            pen.small(PagePen.say(BenchTexts.NO_GRAPHICS), x + 8, y + 26, c.dim());
            return;
        }
        pen.figure(BenchTexts.number(score), x + 8, y + 19, w < 100 ? 2.0F : FIGURE, c.ink());
        final int over = BenchScores.over(score, own);
        final String under = PagePen.say(run.setting().overclocked() || over != 0 ? BenchTexts.OVER_ITS_OWN
                : BenchTexts.AT_ITS_OWN);
        if (run.setting().overclocked() || over != 0) {
            pen.smallTo(PagePen.say((over < 0 ? BenchTexts.LESS : BenchTexts.MORE).with(Math.abs(over))), x + w - 8,
                    y + 7, over < 0 ? c.bad() : c.good());
        }
        DbGrid.Tiny.draw(pen, under, x + w - 8 - DbGrid.Tiny.width(pen, under), y + 45, c.dim());
    }

    private void tests(final PagePen pen, final NerdLook.Colours c, final BenchRun run, final int x, final int y,
                       final int split, final int foot) {
        final int end = split - PAD;
        int room = split - x - 20;
        if (split - x > 250) {
            final String own = PagePen.say(BenchTexts.OWN_KEY);
            final String now = PagePen.say(BenchTexts.NOW);
            final int right = this.app.right() - PAD;
            final int ownAt = right - DbGrid.Tiny.width(pen, own);
            final int nowAt = ownAt - 18 - DbGrid.Tiny.width(pen, now);
            pen.fill(ownAt - 9, y + 99, 6, 6, c.own());
            DbGrid.Tiny.draw(pen, own, ownAt, y + 99, c.dim());
            pen.fill(nowAt - 9, y + 99, 6, 6, c.accent());
            DbGrid.Tiny.draw(pen, now, nowAt, y + 99, c.dim());
            // The heading ends before what the two colours are, on the same line.
            room = Math.min(room, nowAt - 18 - x - PAD);
        }
        pen.small(pen.cut(PagePen.say(BenchTexts.EVERY_TEST), room), x + PAD, y + 98, c.ink());
        final List<Integer> made = run.scores().tests();
        final List<Integer> own = run.own().tests();
        final int most = (int) (Math.max(1, made.stream().mapToInt(Integer::intValue).max().orElse(1)) * HEADROOM);
        final int bar = Math.max(20, end - 30 - (x + BARS_LEFT));
        final double pitch = Math.clamp((foot - y - BARS_TOP) / (double) BenchTest.values().length, LEAST_PITCH, PITCH);
        int i = 0;
        for (final BenchTest test : BenchTest.values()) {
            if (i >= made.size() || i >= own.size()) {
                return;
            }
            final int at = y + BARS_TOP + (int) Math.round(i * pitch);
            pen.small(pen.cut(PagePen.say(BenchTexts.test(test)), 77), x + PAD, at + 2, c.ink());
            pen.fill(x + BARS_LEFT, at, Math.max(1, made.get(i) * bar / most), 5, c.accent());
            pen.fill(x + BARS_LEFT, at + 5, Math.max(1, Math.min(bar, own.get(i) * bar / most)), 3, c.own());
            pen.smallTo(BenchTexts.number(made.get(i)), end, at + 2, c.ink());
            i++;
        }
    }

    private void list(final PagePen pen, final NerdLook.Colours c, final BenchStatePayload state, final BenchRun run,
                      final int x, final int y, final int right, final int bottom) {
        pen.fill(x, y, 1, bottom - y, c.line());
        pen.strong(PagePen.say(BenchTexts.ON_THIS_SERVER), x + 8, y + 1, c.ink());
        final List<BenchBoard.Place> places = this.app.places();
        final String me = Minecraft.getInstance().getUser().getName();
        int at = y + 13;
        if (places.isEmpty()) {
            at = pen.wrap(PagePen.say(BenchTexts.NOBODY), x + 8, at, right - x - 10, c.dim());
        }
        final int mine = (int) places.stream().takeWhile(one -> !one.player().equals(me)).count();
        final boolean sent = mine < places.size() && places.get(mine).every() == run.scores().every()
                && places.get(mine).one() == run.scores().one();
        for (int i = 0; i < Math.min(MOST_PLACES, places.size()); i++) {
            // The first ones, and the player's own in place of the last when it is further down.
            final int rank = i == MOST_PLACES - 1 && mine > i && mine < places.size() ? mine : i;
            final BenchBoard.Place one = places.get(rank);
            if (rank == mine) {
                pen.fill(x + 5, at - 2, right - x - 5, 12, c.mine());
            }
            pen.smallTo(Integer.toString(rank + 1), x + 14, at + 1, c.dim());
            pen.small(pen.cut(one.player(), right - x - 58), x + 20, at + 1, c.ink());
            pen.smallTo(BenchTexts.number(this.app.measured(one)), right - 4, at + 1, c.ink());
            at += 14;
        }
        final String by = PagePen.say(BenchTexts.SHOWN_BY.with(this.app.measure()));
        final int byAt = Math.max(at + 4, Math.min(bottom - 26, y + 88));
        DbGrid.Tiny.draw(pen, by, x + 8, byAt, c.dim());
        pen.spot("list.by", x + 6, byAt - 3, DbGrid.Tiny.width(pen, by) + 4, 10, this.app::nextMeasure);
        final String send = PagePen.say(sent ? BenchTexts.SENT : BenchTexts.SEND);
        pen.small(send, x + 8, byAt + 13, sent ? c.dim() : c.accent());
        if (!sent) {
            pen.spot("list.send", x + 6, byAt + 10, pen.smallW(send) + 4, 12, () -> this.app.send(run.id()));
        }
    }

    /* Whether it held, and what is left in it. */
    private void note(final PagePen pen, final NerdLook.Colours c, final BenchStatePayload state, final BenchRun run,
                      final int x, final int y, final int w) {
        final boolean slowed = run.slowed() > 0;
        pen.fill(x, y, w, 26, slowed ? c.weakGround() : c.goodGround());
        pen.fill(x, y, 2, 26, slowed ? c.weak() : c.good());
        pen.small(pen.cut(PagePen.say(slowed ? BenchTexts.SLOWED.with(run.slowed(), BenchRun.TESTS)
                : BenchTexts.HELD.text()), w - 16), x + 8, y + 5, c.ink());
        final String why = GameText.resolve(slowed ? BenchTexts.SLOWED_WHY.with(run.setting().celsius())
                : run.cooler() < 3 || run.watts() < 5 ? BenchTexts.NOTHING_LEFT.text()
                : run.setting().overclocked() ? BenchTexts.MORE_IN_IT.with(run.cooler(), run.watts())
                : !state.machine().tunes() ? BenchTexts.NO_CLOCK.text() : state.machine().open()
                ? BenchTexts.OPEN_CLOCK.with(run.cooler(), run.watts()) : BenchTexts.SHUT_CLOCK.text());
        DbGrid.Tiny.draw(pen, pen.cut(why, (int) ((w - 16) * 1.25)), x + 8, y + 16, c.dim());
    }
}
