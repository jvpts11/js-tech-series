/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.automation.AutomationJobs;
import dev.jstech.computers.diagram.plan.PlanReading.Part;
import dev.jstech.computers.diagram.plan.PlanShapes;
import dev.jstech.computers.operation.payload.paradox.ParadoxFactsPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxSendPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxSentPayload;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.jetbrains.annotations.Nullable;

/**
 * Shows what sending a plan to the network would do, and does it: each recipe with the machines that run it and
 * whether they take it, the jobs that keep its goals in store, and whether to start with the machines there are.
 */
final class ParadoxSendDialog extends ParadoxDialog {

    private final ParadoxPlanPage page;
    private final List<Shape> steps;
    private final List<Keep> keeps = new ArrayList<>();
    @Nullable
    private ParadoxSentPayload told;
    private boolean files;
    private boolean loadsNew;
    private boolean waits;
    private boolean sent;
    private long askedAt;
    private int scroll;
    private static final int W = 396;
    private static final int ROW_H = 18;
    private static final int MOST_ROWS = 6;
    private static final long ASK_MS = 3_000L;
    /* A goal is kept between what ten minutes and twenty make of it, to begin with. */
    private static final double MINUTES_KEPT = 10.0;

    /** How much of a goal is kept in store: a craft of it starts below the one, up to the other. */
    private static final class Keep {

        private final String thing;
        private double below;
        private double until;

        Keep(final String thing, final double below, final double until) {
            this.thing = thing;
            this.below = below;
            this.until = until;
        }

        String job(final String plan) {
            final String name = (plan + "_" + AutomationJobs.item(this.thing)).toLowerCase(Locale.ROOT)
                    .replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
            return "CREATE JOB " + name.substring(0, Math.min(60, name.length())) + " AS CRAFT "
                    + Math.max(1L, Math.round(this.until - this.below)) + " " + AutomationJobs.item(this.thing)
                    + " WHEN qty(" + AutomationJobs.item(this.thing) + ") < " + Math.round(this.below);
        }
    }

    ParadoxSendDialog(final ParadoxPlanPage page) {
        super(page.app(), title(page), W, 256 + Math.max(0, Math.min(MOST_ROWS, rowsOf(page)) - 4) * ROW_H
                + Math.max(0, (page.reading().makes().size() + 1) / 2 - 1) * 18);
        this.page = page;
        this.steps = page.drawing().shapes().stream().filter(one -> one.type().equals(PlanShapes.STEP)
                || one.type().equals(PlanShapes.FREE)).toList();
        this.loadsNew = !page.drawing().choice("loads_new", "1").equals("0");
        page.reading().makes().forEach((thing, rate) -> {
            final double below = Math.max(1.0, Math.round(rate * MINUTES_KEPT / 64.0) * 64.0);
            this.keeps.add(new Keep(thing, below, below * 2));
        });
        this.look(false);
    }

    private static int rowsOf(final ParadoxPlanPage page) {
        return page.drawing().of(PlanShapes.STEP).size() + page.drawing().of(PlanShapes.FREE).size();
    }

    private static String title(final ParadoxPlanPage page) {
        final ParadoxFactsPayload facts = page.facts();
        return facts == null || facts.network().isEmpty() ? PagePen.say(ParadoxDialogTexts.SEND_TITLE)
                : PagePen.say(ParadoxDialogTexts.SEND_TO.with(facts.network()));
    }

    /* Asks what sending the plan would come to, or has it sent. */
    private void look(final boolean really) {
        this.askedAt = System.currentTimeMillis();
        final List<ParadoxSendPayload.Recipe> recipes = new ArrayList<>();
        for (final Shape step : this.steps) {
            final NetworkRecipe recipe = this.recipeOf(step);
            if (recipe != null) {
                final Part part = this.page.reading().parts().get(step.id());
                recipes.add(new ParadoxSendPayload.Recipe(step.list(ParadoxPlanPage.MACHINES), recipe,
                        part == null || this.page.bench(step) ? 1 : part.whole()));
            }
        }
        this.app().session().send(new ParadoxSendPayload(this.app().session().host(), this.page.drawing().title(),
                recipes, new ParadoxSendPayload.How(really, this.files, this.loadsNew, this.waits),
                really ? this.keeps.stream().map(one -> one.job(this.page.drawing().title())).toList() : List.of()));
        this.sent |= really;
    }

    @Nullable
    private NetworkRecipe recipeOf(final Shape step) {
        // What a player does no machine can be told.
        return step.type().equals(PlanShapes.FREE) ? null : ParadoxRecipes.forNetwork(step);
    }

    void told(final ParadoxSentPayload now) {
        this.told = now;
        if (now.done() || this.sent) {
            this.sent = false;
            if (now.done()) {
                this.app().tell(GameText.resolve(now.said()));
                this.close();
                this.page.live(true);
            } else {
                this.app().refuse(now.said());
            }
        }
    }

    @Override
    void ask(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        if (System.currentTimeMillis() - this.askedAt > ASK_MS && !this.sent) {
            this.look(false);
        }
        final PagePen page = pen.page();
        pen.bold(PagePen.say(ParadoxDialogTexts.RECIPES), x + EDGE, y + 10, page.ink(), ShellPen.SMALL);
        final int next = this.choice(pen, "into", x + 60, y + 6, 86, 14, PagePen.say(
                ParadoxDialogTexts.INTO_MACHINES), !this.files, () -> this.files = false);
        this.choice(pen, "files", next, y + 6, 72, 14, PagePen.say(ParadoxDialogTexts.AS_FILES), this.files,
                () -> this.files = true);
        final int found = this.told == null ? 0 : this.told.rows().stream().mapToInt(ParadoxSentPayload.Row::found)
                .sum();
        pen.textTo(PagePen.say(ParadoxDialogTexts.SO_MANY.with(this.steps.size(), found)), x + w - EDGE, y + 10,
                page.dim(), ShellPen.SMALL);
        pen.text(PagePen.say(ParadoxDialogTexts.RECIPE).toUpperCase(Locale.ROOT), x + 25, y + 26, page.dim(),
                ShellPen.TINY);
        pen.text(PagePen.say(ParadoxDialogTexts.FOUND).toUpperCase(Locale.ROOT), x + 96, y + 26, page.dim(),
                ShellPen.TINY);
        pen.text(PagePen.say(ParadoxDialogTexts.DRIVEN_BY).toUpperCase(Locale.ROOT), x + 196, y + 26, page.dim(),
                ShellPen.TINY);
        final int rows = Math.max(1, Math.min(MOST_ROWS, this.steps.size()));
        this.scroll = Math.max(0, Math.min(this.scroll, this.steps.size() - rows));
        int told = 0;
        for (int i = 0; i < this.steps.size(); i++) {
            final Shape step = this.steps.get(i);
            final boolean goes = this.recipeOf(step) != null;
            final ParadoxSentPayload.Row row = !goes || this.told == null || told >= this.told.rows().size() ? null
                    : this.told.rows().get(told);
            told += goes ? 1 : 0;
            if (i >= this.scroll && i < this.scroll + rows) {
                this.row(pen, step, goes, row, x + EDGE, y + 34 + (i - this.scroll) * ROW_H, w - 2 * EDGE);
            }
        }
        page.scrolled(x + w - EDGE + 3, y + 34, rows * ROW_H, this.scroll, this.steps.size(), rows,
                to -> this.scroll = to);
        int at = y + 38 + rows * ROW_H;
        if (!this.files) {
            pen.rect(x + EDGE, at, w - 2 * EDGE, 24, PagePen.mix(page.page(), page.accent(), 0.08));
            pen.tick("loads", x + 16, at + 4, PagePen.say(ParadoxDialogTexts.LOADS_NEW), this.loadsNew, w - 40, () -> {
                this.loadsNew = !this.loadsNew;
                this.page.drawing().choose("loads_new", this.loadsNew ? "1" : "0");
            });
            pen.text(pen.cut(PagePen.say(ParadoxDialogTexts.LOADS_NEW_SAYS), w - 44, ShellPen.SMALL), x + 27,
                    at + 13.6F, page.dim(), ShellPen.SMALL);
        }
        at += 31;
        pen.section(x + EDGE, at, w - 2 * EDGE, PagePen.say(ParadoxDialogTexts.JOBS),
                PagePen.say(ParadoxDialogTexts.TO_MAKE.with(this.keeps.size())));
        for (int i = 0; i < this.keeps.size(); i++) {
            this.keep(pen, ctx, this.keeps.get(i), i, x + EDGE + i % 2 * 189, at + 8 + i / 2 * 18);
        }
        at += 14 + (this.keeps.size() + 1) / 2 * 18;
        this.machines(pen, x, at, w);
    }

    private void row(final ParadoxPen pen, final Shape step, final boolean goes,
                     @Nullable final ParadoxSentPayload.Row row, final int x, final int y, final int w) {
        final PagePen page = pen.page();
        final ParadoxPalette.Colours c = pen.colours();
        final int trouble = row == null ? 0 : row.full() + row.unrouted();
        final boolean none = goes && row != null && row.found() == 0 && !this.files;
        final int colour = !goes || row == null ? page.dim() : none ? c.bad() : trouble > 0 && !this.files ? c.warn()
                : row.takes() == 0 && !this.files ? page.dim() : c.good();
        pen.rect(x, y, w, 16.4F, page.page());
        pen.frame(x, y, w, 16.4F, colour == c.warn() || colour == c.bad() ? colour : page.line(), ShellPen.THIN);
        final List<String> gives = step.list(PlanShapes.GIVES);
        final String thing = gives.isEmpty() ? "" : PlanShapes.amounts(step, PlanShapes.GIVES).getFirst().thing();
        pen.thing(thing, x + 3, y + 2.6F);
        pen.text(pen.cut(ParadoxThings.name(thing), 66, ShellPen.SMALL), x + 17, y + 5, page.ink(), ShellPen.SMALL);
        if (goes) {
            pen.item(ParadoxThings.stack(step.says(ParadoxPlanPage.ICON).isEmpty() ? step.says(PlanShapes.MACHINE)
                    : step.says(ParadoxPlanPage.ICON)), x + 86, y + 2.6F, ParadoxPen.PICTURE);
        }
        final String machine = this.page.bench(step) ? PagePen.say(ParadoxPlanTexts.BENCH)
                : step.says(PlanShapes.NAME);
        pen.text(pen.cut((row == null ? "" : row.found() + " ") + machine, 82, ShellPen.SMALL), x + 100, y + 5,
                page.ink(), ShellPen.SMALL);
        if (row != null) {
            pen.text(pen.cut(row.drivenBy(), 62, ShellPen.SMALL), x + 186, y + 5, page.dim(), ShellPen.SMALL);
        }
        pen.rect(x + 254, y + 5.6F, 5, 5, colour);
        final Text says = !goes ? ParadoxDialogTexts.NOT_FOR_NETWORK.text() : this.files
                ? ParadoxDialogTexts.A_FILE.text() : row == null ? ParadoxDialogTexts.ASKING.text()
                : none ? ParadoxDialogTexts.NO_MACHINE.text() : row.unrouted() > 0
                ? ParadoxDialogTexts.UNROUTED.with(row.unrouted()) : row.full() > 0
                ? ParadoxDialogTexts.SOME_FULL.with(row.takes() + row.there(), row.full()) : row.takes() == 0
                ? ParadoxDialogTexts.ALREADY.text() : ParadoxDialogTexts.GOES_INTO.with(row.takes());
        final boolean look = trouble > 0 && !this.files;
        pen.text(pen.cut(PagePen.say(says), w - 270 - (look ? 26 : 0), ShellPen.SMALL), x + 264, y + 5,
                colour == page.dim() ? page.dim() : page.ink(), ShellPen.SMALL);
        if (look) {
            pen.textTo(PagePen.say(ParadoxDialogTexts.LOOK), x + w - 6, y + 5, page.accent(), ShellPen.SMALL);
            pen.spot("look." + step.id(), x + w - 30, y, 30, 16, () -> ActiveDesktop.openOrFocus("crafting_manager"));
        }
    }

    private void keep(final ParadoxPen pen, final UiContext ctx, final Keep one, final int place, final int x,
                      final int y) {
        final PagePen page = pen.page();
        pen.rect(x, y, 185.4F, 16, page.page());
        pen.frame(x, y, 185.4F, 16, page.line(), ShellPen.THIN);
        pen.thing(one.thing, x + 3, y + 2.6F);
        pen.text(pen.cut(ParadoxThings.name(one.thing), 52, ShellPen.SMALL), x + 17, y + 5, page.ink(),
                ShellPen.SMALL);
        pen.text(PagePen.say(ParadoxDialogTexts.BELOW), x + 72, y + 5, page.dim(), ShellPen.SMALL);
        this.field(pen, ctx, "below." + place, ParadoxThings.number(one.below), x + 97, y + 2, 30, words -> {
            final double typed = ParadoxThings.typed(words);
            if (typed > 0.0) {
                one.below = typed;
                one.until = Math.max(one.until, typed + 1.0);
            }
        });
        pen.text(PagePen.say(ParadoxDialogTexts.UNTIL), x + 130, y + 5, page.dim(), ShellPen.SMALL);
        this.field(pen, ctx, "until." + place, ParadoxThings.number(one.until), x + 151, y + 2, 32, words -> {
            final double typed = ParadoxThings.typed(words);
            if (typed > one.below) {
                one.until = typed;
            }
        });
    }

    /* Whether to start with the machines there are or once the rest are in. */
    private void machines(final ParadoxPen pen, final int x, final int y, final int w) {
        final Map<String, Integer> have = this.page.haves();
        final Map.Entry<String, Integer> worst = this.page.reading().lacking(have).entrySet().stream()
                .max(Map.Entry.comparingByValue()).orElse(null);
        pen.section(x + EDGE, y, w - 2 * EDGE, PagePen.say(ParadoxDialogTexts.MACHINES), worst == null
                ? PagePen.say(ParadoxDialogTexts.NONE_LACKING) : PagePen.say(ParadoxDialogTexts.LACKING.with(
                        worst.getValue(), this.page.machineName(worst.getKey()))));
        final Map.Entry<String, Double> first = this.page.reading().makes().entrySet().stream().findFirst()
                .orElse(null);
        final double share = this.page.reading().share(have);
        this.start(pen, "start", x + EDGE, y + 8, ParadoxDialogTexts.START_NOW, first == null ? ""
                : PagePen.say(ParadoxDialogTexts.FOR_NOW.with(ParadoxThings.amount(first.getKey(),
                first.getValue() * share), ParadoxThings.name(first.getKey()))), !this.waits, () ->
                this.waits = false);
        if (worst != null) {
            this.start(pen, "wait", x + EDGE + 189, y + 8, ParadoxDialogTexts.WAIT_FOR,
                    PagePen.say(ParadoxDialogTexts.WAIT_SAYS), this.waits, () -> this.waits = true);
        }
    }

    private void start(final ParadoxPen pen, final String id, final int x, final int y, final TextKey name,
                       final String says, final boolean on, final Runnable pressed) {
        final PagePen page = pen.page();
        pen.rect(x, y, 185.4F, 24, on ? PagePen.mix(page.page(), page.accent(), 0.15) : page.page());
        pen.frame(x, y, 185.4F, 24, on ? page.accent() : page.line(), ShellPen.THIN);
        pen.choice(x + 5, y + 9, on);
        pen.text(PagePen.say(name), x + 15, y + 4, page.ink(), ShellPen.SMALL);
        pen.text(pen.cut(says, 166, ShellPen.SMALL), x + 15, y + 13.6F, page.dim(), ShellPen.SMALL);
        pen.spot(id, x, y, 185, 24, pressed);
    }

    @Override
    void scrolled(final int mx, final int my, final double delta) {
        this.scroll -= (int) Math.signum(delta);
    }

    @Override
    void foot(final ParadoxPen pen, final int x, final int y, final int w) {
        pen.text(pen.cut(PagePen.say(ParadoxDialogTexts.NOTHING_OUT), w - 130, ShellPen.SMALL), x + EDGE, y + 8,
                pen.page().dim(), ShellPen.SMALL);
        final int left = this.footButton(pen, "send", x + w - 8, y, PagePen.say(ParadoxTexts.SEND), true, () -> {
            this.fields().leave();
            this.look(true);
        });
        this.footButton(pen, "cancel", left, y, PagePen.say(ParadoxTexts.CANCEL), false, this::close);
    }

    /* A minute in ticks reads as one in a sentence. */
    static long minutes(final long ticks) {
        return Math.max(1L, TimeUnit.MILLISECONDS.toMinutes(ticks * 50L));
    }
}
