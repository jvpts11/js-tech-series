/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.benchmark.BenchBoard;
import dev.jstech.computers.benchmark.BenchDesk;
import dev.jstech.computers.benchmark.BenchRun;
import dev.jstech.computers.operation.payload.benchmark.BenchStatePayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Nerdbench's two tables: the runs this computer keeps, and the scores the server's players sent. */
final class NerdListsPage {

    private final NerdbenchApp app;
    private int runsFrom;
    private int placesFrom;

    private static final int PAD = 12;
    private static final int TOP = 48;
    private static final int ROW_H = 15;
    private static final int FIGURE_W = 48;

    NerdListsPage(final NerdbenchApp app) {
        this.app = app;
    }

    void runs(final PagePen pen, final BenchStatePayload state, final int x, final int y, final int w, final int h) {
        final NerdLook.Colours c = NerdLook.PALETTE.get();
        final List<BenchRun> runs = state.runs();
        pen.title(PagePen.say(BenchTexts.MINE), x + PAD, y + 10, c.ink());
        pen.small(pen.cut(PagePen.say(BenchTexts.MINE_NOTE.with(BenchDesk.MOST_RUNS)), w - 2 * PAD), x + PAD, y + 22,
                c.dim());
        final int right = x + w - PAD;
        final int clockAt = right - 3 * FIGURE_W - 44;
        final int whenAt = Math.max(x + PAD + 90, clockAt - 92);
        this.head(pen, c, BenchTexts.RUN_COLUMN, x + PAD + 4, y + TOP - 12, false);
        this.head(pen, c, BenchTexts.WHEN_COLUMN, whenAt, y + TOP - 12, false);
        this.head(pen, c, BenchTexts.CLOCK_COLUMN, clockAt + 40, y + TOP - 12, true);
        this.figures(pen, c, right, y + TOP - 12, false);
        final int room = Math.max(1, (h - TOP - 6) / ROW_H);
        this.runsFrom = Math.clamp(this.runsFrom, 0, Math.max(0, runs.size() - room));
        for (int i = this.runsFrom; i < Math.min(runs.size(), this.runsFrom + room); i++) {
            final BenchRun run = runs.get(i);
            final int at = y + TOP + (i - this.runsFrom) * ROW_H;
            this.ground(pen, c, x, at, w, run == this.app.shownRun());
            pen.small(pen.cut(PagePen.say(NerdbenchApp.nameOf(run)), whenAt - x - PAD - 8), x + PAD + 4, at + 3,
                    c.ink());
            pen.small(pen.cut(BenchTexts.when(run.at(), state.machine().now()), clockAt - whenAt), whenAt, at + 3,
                    c.dim());
            pen.smallTo(BenchTexts.clock(run.setting().mhz()), clockAt + 40, at + 3, c.dim());
            this.figure(pen, c, run.scores().one(), right - 2 * FIGURE_W, at + 3);
            this.figure(pen, c, run.scores().every(), right - FIGURE_W, at + 3);
            this.figure(pen, c, run.scores().graphics(), right, at + 3);
            pen.spot("mine." + run.id(), x + PAD, at, w - 2 * PAD, ROW_H - 1, () -> this.app.show(run.id()),
                    () -> this.app.drop(List.of(
                            new ContextMenu.Item(PagePen.say(BenchTexts.OPEN), true, () -> this.app.show(run.id())),
                            new ContextMenu.Item(PagePen.say(BenchTexts.SEND_THIS), true, () -> this.app.send(
                                    run.id())),
                            new ContextMenu.Item(PagePen.say(BenchTexts.FORGET), true, () -> this.app.forget(
                                    run.id()))), pen.pointerX(), pen.pointerY()));
        }
        if (runs.isEmpty()) {
            pen.small(PagePen.say(BenchTexts.NOTHING_YET), x + PAD + 4, y + TOP + 4, c.dim());
        }
        pen.scrolled(x + w - 5, y + TOP, room * ROW_H, this.runsFrom, runs.size(), room, to -> this.runsFrom = to);
    }

    void places(final PagePen pen, final int x, final int y, final int w, final int h) {
        final NerdLook.Colours c = NerdLook.PALETTE.get();
        final List<BenchBoard.Place> places = this.app.places();
        final String me = Minecraft.getInstance().getUser().getName();
        pen.title(PagePen.say(BenchTexts.LIST), x + PAD, y + 10, c.ink());
        pen.small(pen.cut(PagePen.say(BenchTexts.LIST_NOTE), w - 2 * PAD), x + PAD, y + 22, c.dim());
        final int right = x + w - PAD;
        final int machineAt = x + PAD + 96;
        this.head(pen, c, BenchTexts.PLAYER_COLUMN, x + PAD + 22, y + TOP - 12, false);
        this.head(pen, c, BenchTexts.MACHINE_COLUMN, machineAt, y + TOP - 12, false);
        this.figures(pen, c, right, y + TOP - 12, true);
        final int tall = ROW_H + 7;
        final int room = Math.max(1, (h - TOP - 6) / tall);
        this.placesFrom = Math.clamp(this.placesFrom, 0, Math.max(0, places.size() - room));
        for (int i = this.placesFrom; i < Math.min(places.size(), this.placesFrom + room); i++) {
            final BenchBoard.Place one = places.get(i);
            final int at = y + TOP + (i - this.placesFrom) * tall;
            pen.fill(x + PAD, at, w - 2 * PAD, tall - 1, one.player().equals(me) ? c.mine() : c.soft());
            pen.smallTo(Integer.toString(i + 1), x + PAD + 16, at + 6, c.dim());
            pen.small(pen.cut(one.player(), machineAt - x - PAD - 26), x + PAD + 22, at + 6, c.ink());
            final int wide = right - 3 * FIGURE_W - machineAt;
            pen.small(pen.cut(GameText.resolve(one.setting().processor()), wide), machineAt, at + 3, c.ink());
            DbGrid.Tiny.draw(pen, pen.cut(BenchTexts.setting(one.setting()), (int) (wide * 1.25)), machineAt, at + 13,
                    c.dim());
            this.figure(pen, c, one.one(), right - 2 * FIGURE_W, at + 6);
            this.figure(pen, c, one.every(), right - FIGURE_W, at + 6);
            this.figure(pen, c, one.graphics(), right, at + 6);
        }
        if (places.isEmpty()) {
            pen.small(PagePen.say(BenchTexts.NOBODY), x + PAD + 4, y + TOP + 4, c.dim());
        }
        pen.scrolled(x + w - 5, y + TOP, room * tall, this.placesFrom, places.size(), room,
                to -> this.placesFrom = to);
    }

    void shares(final SharedFields fields) {
        fields.number("runs_from", () -> this.runsFrom, told -> this.runsFrom = Math.max(0, told))
                .number("places_from", () -> this.placesFrom, told -> this.placesFrom = Math.max(0, told));
    }

    void scrolled(final boolean mine, final double delta) {
        final int by = (int) -Math.signum(delta);
        if (mine) {
            this.runsFrom = Math.max(0, this.runsFrom + by);
        } else {
            this.placesFrom = Math.max(0, this.placesFrom + by);
        }
    }

    private void ground(final PagePen pen, final NerdLook.Colours c, final int x, final int y, final int w,
                        final boolean on) {
        pen.fill(x + PAD, y, w - 2 * PAD, ROW_H - 1, on ? c.mine() : pen.over(x + PAD, y, w - 2 * PAD, ROW_H - 1)
                ? c.line() : c.soft());
    }

    private void head(final PagePen pen, final NerdLook.Colours c, final TextKey words, final int x, final int y,
                      final boolean ends) {
        final String said = PagePen.say(words);
        DbGrid.Tiny.draw(pen, said, ends ? x - DbGrid.Tiny.width(pen, said) : x, y + 3, c.dim());
    }

    /* The three scores' heads; on the server's list a press on one goes by it. */
    private void figures(final PagePen pen, final NerdLook.Colours c, final int right, final int y,
                         final boolean chosen) {
        final TextKey[] heads = {BenchTexts.ONE_CORE, BenchTexts.EVERY_CORE, BenchTexts.GRAPHICS};
        for (int i = 0; i < heads.length; i++) {
            final int which = i;
            final String said = PagePen.say(heads[i]);
            final int at = right - (heads.length - 1 - i) * FIGURE_W;
            final int wide = DbGrid.Tiny.width(pen, said);
            final boolean on = chosen && this.app.measureIndex() == i;
            DbGrid.Tiny.draw(pen, said, at - wide - 4, y + 3, on ? c.accent() : c.dim());
            if (chosen) {
                pen.spot("by." + i, at - wide - 6, y, wide + 4, 11, () -> this.app.measureBy(which));
            }
        }
    }

    private void figure(final PagePen pen, final NerdLook.Colours c, final int value, final int right, final int y) {
        pen.smallTo(value == 0 ? "-" : BenchTexts.number(value), right - 4, y, c.ink());
    }
}
