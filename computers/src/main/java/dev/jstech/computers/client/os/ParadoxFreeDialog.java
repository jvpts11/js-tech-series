/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.plan.PlanShapes;
import dev.jstech.computers.diagram.plan.PlanSolver.Amount;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;
import org.jetbrains.annotations.Nullable;

/** Asks for a step no recipe of the game tells of: who does it, what goes in and comes out, how long and how often. */
final class ParadoxFreeDialog extends ParadoxDialog {

    private final ParadoxPlanPage page;
    @Nullable
    private final Shape step;
    private String name = "";
    private String by = PlanShapes.BY_PLAYER;
    private final List<Amount> takes = new ArrayList<>();
    private final List<Amount> gives = new ArrayList<>();
    private double seconds = 60.0;
    private int atOnce = 1;
    private double worksOut = 100.0;
    private boolean begun;
    private static final int W = 288;
    private static final int LIST_W = 130;
    private static final int ROW_H = 17;
    private static final int FEWEST = 3;
    private static final int MOST = 6;
    private static final String OTHER = "other";

    /** @param step the step to change, or null for a new one */
    ParadoxFreeDialog(final ParadoxPlanPage page, @Nullable final Shape step) {
        super(page.app(), PagePen.say(ParadoxDialogTexts.FREE_TITLE), W, 184 + 22 + ROW_H * extra(step));
        this.page = page;
        this.step = step;
        if (step != null) {
            this.name = step.says(PlanShapes.NAME);
            this.by = step.says(PlanShapes.BY);
            this.takes.addAll(PlanShapes.amounts(step, PlanShapes.TAKES));
            this.gives.addAll(PlanShapes.amounts(step, PlanShapes.GIVES));
            this.seconds = step.number(PlanShapes.SECONDS, 60.0);
            this.atOnce = (int) step.number(PlanShapes.AT_ONCE, 1.0);
            this.worksOut = step.number(PlanShapes.WORKS_OUT, 100.0);
        }
    }

    private static int extra(@Nullable final Shape step) {
        return step == null ? 0 : Math.max(0, Math.min(MOST, Math.max(step.list(PlanShapes.TAKES).size(),
                step.list(PlanShapes.GIVES).size()) + 1) - FEWEST);
    }

    @Override
    void ask(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        final int dim = pen.page().dim();
        pen.text(PagePen.say(ParadoxTexts.NAME), x + EDGE, y + 11, dim, ShellPen.SMALL);
        this.field(pen, ctx, "name", this.name, x + 48, y + 8, w - 58, words -> this.name = words);
        if (!this.begun) {
            this.begun = true;
            this.fields().enter("name");
        }
        pen.text(PagePen.say(ParadoxDialogTexts.DONE_BY), x + EDGE, y + 28, dim, ShellPen.SMALL);
        int at = this.who(pen, x + 48, y + 25, PlanShapes.BY_PLAYER, ParadoxSigns.HAND, ParadoxDialogTexts.A_PLAYER);
        at = this.who(pen, at + 2, y + 25, PlanShapes.BY_MACHINE, ParadoxSigns.STEP, ParadoxDialogTexts.A_MACHINE);
        this.who(pen, at + 2, y + 25, OTHER, ParadoxSigns.FREE, ParadoxDialogTexts.SOMETHING_ELSE);
        final int rows = (h - 48 - 9 - 78) / ROW_H;
        this.list(pen, ctx, "in", this.takes, ParadoxDialogTexts.GOES_IN, x + EDGE, y + 48, rows);
        this.list(pen, ctx, "out", this.gives, ParadoxDialogTexts.COMES_OUT, x + w - EDGE - LIST_W, y + 48, rows);
        final int low = y + h - 70;
        this.number(pen, ctx, "seconds", ParadoxDialogTexts.ONE_TAKES, this.seconds, ParadoxDialogTexts.SECONDS,
                x + EDGE, low, typed -> this.seconds = typed);
        this.number(pen, ctx, "once", ParadoxDialogTexts.AT_A_TIME, this.atOnce, null, x + EDGE + 90, low,
                typed -> this.atOnce = (int) Math.max(1.0, typed));
        this.number(pen, ctx, "works", ParadoxDialogTexts.WORKS_OUT, this.worksOut, ParadoxDialogTexts.IN_HUNDRED,
                x + EDGE + 180, low, typed -> this.worksOut = Math.min(100.0, typed));
        pen.rect(x + EDGE, low + 31, w - 2 * EDGE, 25, PagePen.mix(pen.page().page(), pen.page().accent(), 0.07));
        pen.glyph(ParadoxSigns.CLOCK, x + 16, low + 41, pen.page().accent());
        final double most = 60.0 / Math.max(0.05, this.seconds) * this.atOnce * this.worksOut / 100.0
                * (this.gives.isEmpty() ? 1.0 : this.gives.getFirst().amount());
        pen.text(PagePen.say(ParadoxDialogTexts.AT_MOST.with(ParadoxThings.number(most))), x + 28, low + 34.6F,
                pen.page().ink(), ShellPen.SMALL);
        pen.text(pen.cut(PagePen.say(this.by.equals(PlanShapes.BY_PLAYER) ? ParadoxDialogTexts.FOR_MORE
                : ParadoxDialogTexts.FOR_MORE_MACHINES), w - 44, ShellPen.SMALL), x + 28, low + 44.6F, dim,
                ShellPen.SMALL);
    }

    private int who(final ParadoxPen pen, final int x, final int y, final String which, final String[] sign,
                    final TextKey name) {
        final String label = PagePen.say(name);
        final int w = Math.round(pen.wide(label, ShellPen.SMALL)) + 20;
        final boolean on = this.by.equals(which);
        final PagePen page = pen.page();
        pen.rect(x, y, w, 13, on ? PagePen.mix(page.page(), page.accent(), 0.15) : page.over(x, y, w, 13)
                ? page.skin().listHover() : page.page());
        pen.frame(x, y, w, 13, on ? page.accent() : page.line(), ShellPen.THIN);
        pen.glyph(sign, x + 5, y + 6.4F - sign.length / 2.0F, on ? page.accent() : page.dim());
        pen.text(label, x + 15, y + 3.4F, page.ink(), ShellPen.SMALL);
        pen.spot("by." + which, x, y, w, 13, () -> this.by = which);
        return x + w;
    }

    private void list(final ParadoxPen pen, final UiContext ctx, final String id, final List<Amount> all,
                      final TextKey title, final int x, final int y, final int rows) {
        final PagePen page = pen.page();
        pen.section(x, y, LIST_W, PagePen.say(title), null);
        for (int i = 0; i < Math.min(rows, all.size() + 1); i++) {
            final int at = y + 9 + i * ROW_H;
            pen.rect(x, at, LIST_W, 15, page.page());
            pen.frame(x, at, LIST_W, 15, page.line(), ShellPen.THIN);
            if (i == all.size()) {
                pen.text(PagePen.say(ParadoxDialogTexts.ANYTHING), x + 6, at + 4.4F, page.dim(), ShellPen.SMALL);
                pen.spot(id + ".add", x, at, LIST_W, 15, () -> this.app().show(new ParadoxThingDialog(this.app(),
                        title, false, true, thing -> all.add(new Amount(thing, ParadoxThings.pours(thing) ? 1000
                                : 1)))));
                return;
            }
            final int place = i;
            final Amount one = all.get(i);
            pen.thing(one.thing(), x + 3, at + 2);
            pen.text(pen.cut(ParadoxThings.name(one.thing()), LIST_W - 58, ShellPen.SMALL), x + 17, at + 4.4F,
                    page.ink(), ShellPen.SMALL);
            this.field(pen, ctx, id + "." + i, PlanShapes.plain(one.amount()), x + LIST_W - 39, at + 1, 28, words -> {
                final double typed = ParadoxThings.typed(words);
                if (typed > 0.0 && place < all.size()) {
                    all.set(place, new Amount(all.get(place).thing(), typed));
                }
            });
            pen.glyph(ParadoxSigns.CLOSE, x + LIST_W - 7, at + 6, pen.over(x + LIST_W - 10, at, 10, 15)
                    ? pen.colours().bad() : page.dim());
            pen.spot(id + ".off." + i, x + LIST_W - 10, at, 10, 15, () -> all.remove(place));
        }
    }

    private void number(final ParadoxPen pen, final UiContext ctx, final String id, final TextKey name,
                        final double value, @Nullable final TextKey after, final int x, final int y,
                        final DoubleConsumer kept) {
        pen.text(PagePen.say(name), x, y, pen.page().dim(), ShellPen.SMALL);
        this.field(pen, ctx, id, PlanShapes.plain(value), x, y + 10, 34, words -> {
            final double typed = ParadoxThings.typed(words);
            if (typed > 0.0) {
                kept.accept(typed);
            }
        });
        if (after != null) {
            pen.text(PagePen.say(after), x + 38, y + 13.4F, pen.page().ink(), ShellPen.SMALL);
        }
    }

    private void keep() {
        this.fields().leave();
        this.close();
        this.page.change(() -> {
            final int rows = Math.max(1, Math.max(this.takes.size(), this.gives.size()));
            final Shape into = this.step != null ? this.step : this.page.draw(PlanShapes.FREE, 98,
                    Math.round(29.67F + rows * 12.67F));
            into.say(PlanShapes.NAME, this.name.isBlank() ? PagePen.say(ParadoxDialogTexts.NEW_STEP) : this.name)
                    .say(PlanShapes.BY, this.by).say(PlanShapes.SECONDS, PlanShapes.plain(this.seconds))
                    .say(PlanShapes.AT_ONCE, Integer.toString(this.atOnce))
                    .say(PlanShapes.WORKS_OUT, PlanShapes.plain(this.worksOut));
            PlanShapes.amounts(into, PlanShapes.TAKES, this.takes);
            PlanShapes.amounts(into, PlanShapes.GIVES, this.gives);
        });
    }

    @Override
    void foot(final ParadoxPen pen, final int x, final int y, final int w) {
        final int left = this.footButton(pen, "keep", x + w - 8, y, PagePen.say(this.step == null
                ? ParadoxDialogTexts.ADD_STEP : ParadoxDialogTexts.KEEP_STEP), true, this::keep);
        this.footButton(pen, "cancel", left, y, PagePen.say(ParadoxTexts.CANCEL), false, this::close);
    }
}
