/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.os.ParadoxRecipes.Way;
import dev.jstech.computers.crafting.MachineTimes;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.plan.PlanReading;
import dev.jstech.computers.diagram.plan.PlanReading.Part;
import dev.jstech.computers.diagram.plan.PlanShapes;
import dev.jstech.computers.diagram.plan.PlanSolver.Amount;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxFactsPayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

/** What stands beside a plan of production: what it all comes to, how it does live, or whatever of it is picked. */
final class ParadoxPlanSide {

    private final ParadoxPlanPage page;
    private static final int EDGE = 7;
    private static final int CHOICE_H = 13;
    private static final int BAR_ROOM = 5;
    private static final double MINUTE = 60.0;

    ParadoxPlanSide(final ParadoxPlanPage page) {
        this.page = page;
    }

    void draw(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        final Shape picked = this.page.picked();
        final int left = x + EDGE;
        final int wide = w - 2 * EDGE;
        if (picked == null) {
            if (this.page.live()) {
                this.live(pen, left, y, wide, h);
            } else {
                this.plan(pen, left, y, wide, h);
            }
            return;
        }
        switch (picked.type()) {
            case PlanShapes.STORE -> this.store(pen, ctx, picked, left, y, wide, h);
            case PlanShapes.GOAL -> this.goal(pen, ctx, picked, left, y, wide, h);
            case PlanShapes.NOTE -> this.page.noteSide(pen, ctx, picked, left, y, wide);
            case PlanShapes.PLAN -> this.inside(pen, picked, left, y, wide, h);
            default -> this.step(pen, ctx, picked, left, y, wide, h);
        }
    }

    // the whole

    private void plan(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        final PlanReading read = this.page.reading();
        final int ink = pen.page().ink();
        pen.bold(PagePen.say(ParadoxPlanTexts.THIS_PLAN), x, y + 6, ink, ShellPen.WORDS);
        final Map<String, Integer> have = this.page.haves();
        final Map<String, Integer> lacking = this.page.knows() ? read.lacking(have) : Map.of();
        final int room = h - (lacking.isEmpty() ? 0 : 37);
        // Each list gives way to the next where they would not all fit.
        final int rows = read.makes().size() + read.takes().size() + read.left().size() + read.machines().size();
        final int spare = Math.max(1, (room - 20 - 5 * 16 - 12) / 12);
        final int most = rows <= spare ? Integer.MAX_VALUE : Math.max(1, spare / 4);
        int at = y + 20;
        at = this.things(pen, x, at, w, ParadoxPlanTexts.MAKES, PagePen.say(ParadoxPlanTexts.A_MINUTE), read.makes(),
                most);
        at = this.things(pen, x, at, w, ParadoxPlanTexts.TAKES, null, read.takes(), most);
        at = this.things(pen, x, at, w, ParadoxPlanTexts.LEFT_OVER, null, read.left(), most);
        if (!read.machines().isEmpty()) {
            pen.section(x, at, w, PagePen.say(ParadoxPlanTexts.MACHINES), this.page.knows()
                    ? PagePen.say(ParadoxPlanTexts.YOU_HAVE) : null);
            at += 7;
            int shown = 0;
            for (final Map.Entry<String, Integer> one : read.machines().entrySet()) {
                if (shown == most && read.machines().size() > most) {
                    pen.text(PagePen.say(ParadoxPlanTexts.MORE.with(read.machines().size() - most)), x + 14, at + 3,
                            pen.page().dim(), ShellPen.TINY);
                    at += 9;
                    break;
                }
                pen.item(ParadoxThings.stack(this.page.machineIcon(one.getKey())), x, at, ParadoxPen.PICTURE);
                pen.text(pen.cut(this.page.machineName(one.getKey()), w - 40, ShellPen.TINY), x + 14, at + 3, ink,
                        ShellPen.TINY);
                pen.textTo(Integer.toString(one.getValue()), this.page.knows() ? x + w - 11 : x + w, at + 2.4F, ink,
                        ShellPen.SMALL);
                if (this.page.knows()) {
                    final int there = have.getOrDefault(one.getKey(), 0);
                    pen.textTo(Integer.toString(there), x + w, at + 2.4F, there >= one.getValue()
                            ? pen.colours().good() : pen.colours().bad(), ShellPen.SMALL);
                }
                at += 12;
                shown++;
            }
            at += 4;
        }
        if (this.page.watts() > 0.0) {
            pen.section(x, at, w, PagePen.say(ParadoxPlanTexts.ENERGY), null);
            pen.glyph(ParadoxSigns.BOLT, x + 3, at + 10, pen.colours().bolt());
            pen.text(ParadoxThings.watts(this.page.watts()), x + 14, at + 9.4F, ink, ShellPen.SMALL);
        }
        if (!lacking.isEmpty()) {
            final Map.Entry<String, Integer> worst = lacking.entrySet().stream().max(Map.Entry.comparingByValue())
                    .orElseThrow();
            final double first = read.makes().values().stream().findFirst().orElse(0.0) * read.share(have);
            pen.said(x, y + h - 33, w, pen.colours().badSoft(), pen.colours().bad(), List.of(pen.cut(PagePen.say(
                    ParadoxPlanTexts.SHORT_OF.with(worst.getValue(), this.page.machineName(worst.getKey()))), w - 8,
                    ShellPen.SMALL), PagePen.say(ParadoxPlanTexts.WITHOUT_THEM.with(ParadoxThings.number(first)))),
                    pen.colours().bad());
        }
    }

    private int things(final ParadoxPen pen, final int x, final int y, final int w, final TextKey title,
                       @Nullable final String right, final Map<String, Double> all, final int most) {
        if (all.isEmpty()) {
            return y;
        }
        pen.section(x, y, w, PagePen.say(title), right);
        int at = y + 7;
        int shown = 0;
        for (final Map.Entry<String, Double> one : all.entrySet()) {
            if (shown == most && all.size() > most) {
                pen.text(PagePen.say(ParadoxPlanTexts.MORE.with(all.size() - most)), x + 14, at + 3, pen.page().dim(),
                        ShellPen.TINY);
                at += 9;
                break;
            }
            pen.line(x, at, w, one.getKey(), ParadoxThings.name(one.getKey()),
                    ParadoxThings.amount(one.getKey(), one.getValue()), pen.page().ink());
            at += 12;
            shown++;
        }
        return at + 4;
    }

    // at work

    private void live(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        final ParadoxPalette.Colours c = pen.colours();
        final PlanReading read = this.page.reading();
        pen.glyph(ParadoxSigns.SPOT, x, y + 8, c.bad());
        pen.bold(PagePen.say(ParadoxPlanTexts.LIVE), x + 9, y + 6, pen.page().ink(), ShellPen.WORDS);
        pen.textTo(PagePen.say(ParadoxPlanTexts.TEN_MINUTES), x + w, y + 7, pen.page().dim(), ShellPen.SMALL);
        if (!this.page.knows()) {
            wrapped(pen, PagePen.say(ParadoxTexts.NO_NETWORK), x, y + 26, w);
            return;
        }
        final String back = read.holdsBack(this.page.haves());
        final int goals = Math.min(read.makes().size(), Math.max(1, (h - (back == null ? 40 : 100)) / 53));
        int at = y + 21;
        int shown = 0;
        for (final Map.Entry<String, Double> goal : read.makes().entrySet()) {
            if (shown == goals) {
                break;
            }
            this.graph(pen, goal.getKey(), goal.getValue(), x, at, w);
            at += 53;
            shown++;
        }
        if (back != null) {
            at = this.heldBack(pen, back, x, at, w);
        } else if (this.page.facts() != null && !this.page.facts().sent()) {
            at = wrapped(pen, PagePen.say(ParadoxPlanTexts.NOT_SENT), x, at, w) + 4;
        }
        if (read.watts() <= 0.0) {
            return;
        }
        pen.section(x, at, w, PagePen.say(ParadoxPlanTexts.ENERGY), null);
        pen.glyph(ParadoxSigns.BOLT, x + 2, at + 10, c.bolt());
        pen.text(PagePen.say(ParadoxPlanTexts.OF_GOAL.with(ParadoxThings.watts(this.page.watts()),
                ParadoxThings.watts(read.watts()))), x + 12, at + 9.4F, pen.page().ink(), ShellPen.SMALL);
    }

    /* How much of a goal was made in the last ten minutes, under a line where it was meant to be. */
    private void graph(final ParadoxPen pen, final String thing, final double goal, final int x, final int y,
                       final int w) {
        final ParadoxPalette.Colours c = pen.colours();
        final double now = Math.min(goal, this.page.made(thing));
        pen.line(x, y, w, thing, ParadoxThings.name(thing), ParadoxThings.amount(thing, now),
                now >= goal * 0.95 ? c.good() : c.bad());
        final float top = y + 13;
        final float h = 34;
        pen.rect(x, top, w, h, pen.page().page());
        pen.frame(x, top, w, h, pen.page().line(), ShellPen.THIN);
        final double[] spans = this.spans(thing);
        final double most = Math.max(goal * 1.2, 0.001);
        final float each = (w - 1.33F) / spans.length;
        float before = -1;
        for (int i = 0; i < spans.length; i++) {
            final float high = (float) (Math.min(1.0, spans[i] / most) * (h - 2));
            final float left = x + 0.67F + i * each;
            pen.rect(left, top + h - 1 - high, each, high, c.area());
            pen.rect(left, top + h - 1 - high - 0.67F, each, 1.33F, c.step());
            if (before >= 0 && Math.abs(before - high) > 0.7F) {
                pen.rect(left, top + h - 1 - Math.max(before, high), 1, Math.abs(before - high), c.step());
            }
            before = high;
        }
        final float wanted = top + h - 1 - (float) (goal / most * (h - 2));
        pen.path(new float[] {x + 1, wanted, x + w - 1, wanted}, c.goal(), 1, 4, 2);
        pen.textTo(ParadoxThings.amount(thing, goal), x + w - 2, wanted + 2.4F, c.goal(), ShellPen.TINY);
    }

    /* What came of a thing in each span of the last ten minutes, as a rate a minute. */
    private double[] spans(final String thing) {
        final double[] out = new double[MachineTimes.SPANS - 1];
        for (final Shape shape : this.page.drawing().shapes()) {
            final ParadoxFactsPayload.Runs runs = PlanShapes.works(shape) ? this.page.runsOf(shape) : null;
            if (runs == null) {
                continue;
            }
            for (final Amount one : PlanShapes.amounts(shape, PlanShapes.GIVES)) {
                for (int i = 0; one.thing().equals(thing) && i < out.length && i < runs.spans().size(); i++) {
                    out[i] += runs.spans().get(i) * one.amount() * MINUTE * 20.0 / MachineTimes.SPAN_TICKS;
                }
            }
        }
        return out;
    }

    private int heldBack(final ParadoxPen pen, final String machine, final int x, final int y, final int w) {
        final ParadoxPalette.Colours c = pen.colours();
        final PlanReading read = this.page.reading();
        final int have = this.page.haves().getOrDefault(machine, 0);
        final int needed = read.machines().getOrDefault(machine, 0);
        pen.section(x, y, w, PagePen.say(ParadoxPlanTexts.HELD_BACK), null);
        final Shape step = this.page.drawing().of(PlanShapes.STEP).stream()
                .filter(one -> one.says(PlanShapes.MACHINE).equals(machine)).findFirst().orElse(null);
        final Part part = step == null ? null : read.parts().get(step.id());
        String more = "";
        if (part != null && !part.gives().isEmpty()) {
            final Amount main = part.gives().getFirst();
            more = PagePen.say(ParadoxPlanTexts.BUILD_OR_FETCH.with(needed - have, ParadoxThings.amount(main.thing(),
                    main.amount() * (1.0 - Math.min(1.0, have / part.machines()))),
                    ParadoxThings.name(main.thing())));
        }
        final List<String> lines = pen.lines(more, w - 10);
        final float h = 31 + lines.size() * 10;
        pen.rect(x, y + 8, w, h, c.badSoft());
        pen.frame(x, y + 8, w, h, c.bad(), ShellPen.THIN);
        pen.item(ParadoxThings.stack(this.page.machineIcon(machine)), x + 4, y + 11, ParadoxPen.PICTURE);
        pen.text(pen.cut(this.page.machineName(machine), w - 24, ShellPen.SMALL), x + 18, y + 13.4F, c.ink(),
                ShellPen.SMALL);
        pen.text(PagePen.say(ParadoxPlanTexts.WORK_OF.with(have, needed)), x + 5, y + 26, c.ink(), ShellPen.SMALL);
        for (int i = 0; i < lines.size(); i++) {
            pen.text(lines.get(i), x + 5, y + 37 + i * 10, c.dim(), ShellPen.SMALL);
        }
        return Math.round(y + h + 14);
    }

    // a step

    private void step(final ParadoxPen pen, final UiContext ctx, final Shape step, final int x, final int y,
                      final int w, final int h) {
        final boolean free = step.type().equals(PlanShapes.FREE);
        final Part part = this.page.reading().parts().getOrDefault(step.id(), new Part(List.of(), List.of(), 0, 0));
        final int ink = pen.page().ink();
        final List<Amount> gives = PlanShapes.amounts(step, PlanShapes.GIVES);
        final List<Amount> takes = PlanShapes.amounts(step, PlanShapes.TAKES);
        if (free) {
            pen.glyph(step.says(PlanShapes.BY).equals(PlanShapes.BY_PLAYER) ? ParadoxSigns.HAND : ParadoxSigns.FREE,
                    x + 4, y + 11, pen.colours().free(), 1.33F);
        } else {
            pen.item(ParadoxThings.stack(step.says(ParadoxPlanPage.ICON).isEmpty() ? step.says(PlanShapes.MACHINE)
                    : step.says(ParadoxPlanPage.ICON)), x, y + 5, 16);
        }
        pen.bold(pen.cutBold(step.says(PlanShapes.NAME), w - 20, ShellPen.SMALL), x + 20, y + 5, ink, ShellPen.SMALL);
        if (!gives.isEmpty() && !takes.isEmpty()) {
            final String said = PagePen.say(ParadoxPlanTexts.FROM.with(ParadoxThings.name(gives.getFirst().thing()),
                    ParadoxThings.name(takes.getFirst().thing())));
            final float size = pen.wide(said, ShellPen.SMALL) <= w - 20 ? ShellPen.SMALL : ShellPen.TINY;
            pen.text(pen.cut(said, w - 20, size), x + 20, y + 14, pen.page().dim(), size);
        }
        int at = y + 29;
        if (!free) {
            at = this.times(pen, ctx, step, x, at, w);
        }
        pen.section(x, at, w, PagePen.say(ParadoxPlanTexts.MACHINES), null);
        this.pair(pen, x, at + 10, w, ParadoxPlanTexts.NEEDED, Integer.toString(part.whole()), ink);
        int next = at + 20;
        if (!free && this.page.knows()) {
            final int have = this.page.have(step);
            this.pair(pen, x, next, w, ParadoxPlanTexts.ON_NETWORK, Integer.toString(have), have >= part.whole()
                    ? pen.colours().good() : pen.colours().bad());
            next += 10;
        }
        final double busy = part.busy();
        pen.text(PagePen.say(ParadoxPlanTexts.BUSY), x, next, ink, ShellPen.SMALL);
        pen.rect(x + 34, next + 1.4F, w - 62, 4, pen.colours().track());
        pen.rect(x + 34, next + 1.4F, (float) ((w - 62) * Math.min(1.0, busy)), 4, pen.colours().good());
        pen.textTo(Math.round(busy * 100) + "%", x + w, next, ink, ShellPen.SMALL);
        at = next + 16;
        if (free) {
            pen.page().button("free.change", x, y + h - 20, w, PagePen.say(ParadoxPlanTexts.CHANGE_STEP), false,
                    () -> this.page.app().show(new ParadoxFreeDialog(this.page, step)));
            return;
        }
        this.otherWays(pen, step, gives, x, at, w, y + h - 24);
        final long timed = this.page.timing(step);
        if (timed >= 0) {
            pen.page().buttonOff(x, y + h - 20, w, PagePen.say(ParadoxPlanTexts.TIMING.with(clock(timed))));
        } else {
            pen.page().button("time", x, y + h - 20, w, PagePen.say(ParadoxPlanTexts.TIME_IT), true,
                    () -> this.page.time(step));
        }
    }

    private static String clock(final long seconds) {
        return PagePen.say(ParadoxPlanTexts.SECONDS.with(seconds));
    }

    /* Which of the three times a run goes by: its recipe's, the one measured, or the player's own. */
    private int times(final ParadoxPen pen, final UiContext ctx, final Shape step, final int x, final int y,
                      final int w) {
        pen.section(x, y, w, PagePen.say(ParadoxPlanTexts.TIME_OF_ONE), null);
        final ParadoxFactsPayload.Runs runs = this.page.runsOf(step);
        final int timed = runs == null ? 0 : runs.timed();
        final String by = step.says(PlanShapes.TIME);
        int at = y + 8;
        at = this.time(pen, step, "", by.isEmpty(), ParadoxPlanTexts.ITS_RECIPE, step.says(PlanShapes.SECONDS), "", x,
                at, w);
        at = this.time(pen, step, PlanShapes.MEASURED, by.equals(PlanShapes.MEASURED), ParadoxPlanTexts.MEASURED,
                timed == 0 ? "" : step.says(PlanShapes.MEASURED), PagePen.say(timed == 0
                        ? ParadoxPlanTexts.NOT_YET.text() : ParadoxPlanTexts.LAST_RUNS.with(timed)), x, at, w);
        final int own = at;
        at = this.time(pen, step, PlanShapes.OWN, by.equals(PlanShapes.OWN), ParadoxPlanTexts.MY_OWN, "", "", x, at,
                w);
        this.page.app().field(pen, ctx, "own", step.says(PlanShapes.OWN), x + w - 32, own + 1, 31, words -> {
            final double seconds = ParadoxThings.typed(words);
            if (seconds > 0.0) {
                this.page.change(() -> step.say(PlanShapes.OWN, PlanShapes.plain(seconds))
                        .say(PlanShapes.TIME, PlanShapes.OWN));
            }
        });
        return at + 5;
    }

    private int time(final ParadoxPen pen, final Shape step, final String which, final boolean on, final TextKey name,
                     final String seconds, final String under, final int x, final int y, final int w) {
        final int h = on && !under.isEmpty() ? 21 : CHOICE_H;
        this.choiceBox(pen, "time." + (which.isEmpty() ? "recipe" : which), x, y, w, h, on,
                () -> this.page.change(() -> step.say(PlanShapes.TIME, which)));
        pen.choice(x + 4, y + 4, on);
        pen.text(PagePen.say(name), x + 13, y + 3.4F, pen.page().ink(), ShellPen.SMALL);
        if (!seconds.isEmpty()) {
            pen.textTo(PagePen.say(ParadoxPlanTexts.SECONDS.with(ParadoxThings.number(ParadoxThings.typed(seconds)))),
                    x + w - 4, y + 3.4F, pen.page().ink(), ShellPen.SMALL);
        }
        if (h > CHOICE_H) {
            pen.text(under, x + 13, y + 12.4F, pen.page().dim(), ShellPen.SMALL);
        }
        return y + h + 2;
    }

    private void choiceBox(final ParadoxPen pen, final String id, final int x, final int y, final int w, final int h,
                           final boolean on, final Runnable pressed) {
        pen.rect(x, y, w, h, on ? PagePen.mix(pen.page().page(), pen.page().accent(), 0.15)
                : pen.page().over(x, y, w, h) ? pen.page().skin().listHover() : pen.page().page());
        pen.frame(x, y, w, h, on ? pen.page().accent() : pen.page().line(), ShellPen.THIN);
        pen.spot(id, x, y, w, h, pressed);
    }

    private void otherWays(final ParadoxPen pen, final Shape step, final List<Amount> gives, final int x, final int y,
                           final int w, final int foot) {
        if (gives.isEmpty()) {
            return;
        }
        pen.section(x, y, w, PagePen.say(ParadoxPlanTexts.ANOTHER_WAY), null);
        final List<Way> all = ParadoxRecipes.of(gives.getFirst().thing());
        final int room = Math.max(14, foot - y - 8);
        final int scroll = this.page.sideScroll((all.size() + 1) * 14, room) / 14;
        final int rows = room / 14;
        // Beside a bar the ways are as much narrower, so that none of them is under it.
        final int wide = all.size() + 1 > rows ? w - BAR_ROOM : w;
        pen.page().scrolled(x + w - 3, y + 8, room, scroll, all.size() + 1, rows, to ->
                this.page.sideScrollTo(to * 14));
        int at = y + 8;
        for (int i = scroll; i < all.size() && at + CHOICE_H <= foot - 14; i++) {
            final Way way = all.get(i);
            final boolean on = way.recipe().equals(step.says(PlanShapes.RECIPE));
            this.wayBox(pen, "way." + i, way, on, x, at, wide, () -> this.page.remake(step, way));
            at += 14;
        }
        if (at + CHOICE_H <= foot) {
            this.choiceBox(pen, "way.store", x, at, wide, CHOICE_H, false, this.page::delete);
            pen.thing(gives.getFirst().thing(), x + 2, at + 1.2F);
            pen.text(PagePen.say(ParadoxPlanTexts.FROM_A_STORE), x + 16, at + 3.4F, pen.page().ink(), ShellPen.SMALL);
        }
    }

    private void wayBox(final ParadoxPen pen, final String id, final Way way, final boolean on, final int x,
                        final int y, final int w, final Runnable pressed) {
        this.choiceBox(pen, id, x, y, w, CHOICE_H, on, pressed);
        pen.thing(way.mainly(), x + 2, y + 1.2F);
        final String station = way.grid().isEmpty() ? way.name() : PagePen.say(ParadoxPlanTexts.BENCH);
        final String name = ParadoxThings.name(way.mainly());
        pen.text(pen.cut(name, w - 28, ShellPen.SMALL), x + 16, y + 3.4F, pen.page().ink(), ShellPen.SMALL);
        final float left = w - 22 - pen.wide(name, ShellPen.SMALL);
        if (on) {
            pen.glyph(ParadoxSigns.TICK, x + w - 9, y + 4, pen.page().accent());
        } else if (left > 20) {
            pen.textTo(pen.cut(station, left, ShellPen.TINY), x + w - 3, y + 4.4F, pen.page().dim(), ShellPen.TINY);
        }
        if (pen.over(x, y, w, CHOICE_H)) {
            this.page.app().hint(station);
        }
    }

    // a store

    private void store(final ParadoxPen pen, final UiContext ctx, final Shape store, final int x, final int y,
                       final int w, final int h) {
        final String thing = store.says(PlanShapes.THING);
        final PlanReading read = this.page.reading();
        final int ink = pen.page().ink();
        pen.thing(thing, x, y + 5);
        pen.bold(pen.cutBold(ParadoxThings.name(thing), w - 15, ShellPen.SMALL), x + 15, y + 7, ink, ShellPen.SMALL);
        final double brought = read.takes().getOrDefault(thing, 0.0);
        int at = y + 23;
        pen.section(x, at, w, PagePen.say(brought > 0.0 ? ParadoxPlanTexts.TAKES : ParadoxPlanTexts.LEFT_OVER),
                PagePen.say(ParadoxPlanTexts.A_MINUTE));
        this.pair(pen, x, at + 9, w, ParadoxPlanTexts.NEEDED, ParadoxThings.amount(thing, brought > 0.0 ? brought
                : read.left().getOrDefault(thing, 0.0)), ink);
        at += 19;
        if (this.page.facts() != null && this.page.knows()) {
            final long there = this.page.facts().stock().getOrDefault(thing, 0L);
            this.pair(pen, x, at, w, ParadoxPlanTexts.IN_STORE, ParadoxThings.amount(thing, there), ink);
            at += 10;
            if (brought > 0.0) {
                final double minutes = there / brought;
                this.pair(pen, x, at, w, ParadoxPlanTexts.LASTS, minutes >= MINUTE
                        ? ParadoxThings.number(minutes / MINUTE) + " h" : ParadoxThings.number(minutes) + " min",
                        minutes < 5.0 ? pen.colours().bad() : ink);
                at += 10;
            }
        }
        at += 5;
        if (brought <= 0.0) {
            return;
        }
        at = this.networks(pen, ctx, store, thing, x, at, w);
        pen.section(x, at, w, PagePen.say(ParadoxPlanTexts.MAKE_IT), null);
        final List<Way> all = ParadoxRecipes.of(thing);
        at += 8;
        if (all.isEmpty()) {
            wrapped(pen, PagePen.say(ParadoxPlanTexts.NOTHING_MAKES), x, at, w);
            return;
        }
        final int first = this.page.sideScroll(all.size() * 14, Math.max(14, y + h - at)) / 14;
        for (int i = first; i < all.size() && at + CHOICE_H <= y + h - 2; i++) {
            final Way way = all.get(i);
            this.wayBox(pen, "make." + i, way, false, x, at, w, () -> this.page.add(way));
            at += 14;
        }
    }

    /* Where a thing comes from besides: a network that holds it and lets ours take it, and how much of it a minute. */
    private int networks(final ParadoxPen pen, final UiContext ctx, final Shape store, final String thing,
                         final int x, final int y, final int w) {
        final List<ParadoxFactsPayload.Offer> offers = this.page.facts() == null ? List.of()
                : this.page.facts().offers().stream().filter(one -> one.thing().equals(thing)).toList();
        final String from = store.says(PlanShapes.FROM);
        if (offers.isEmpty() && from.isEmpty()) {
            return y;
        }
        pen.section(x, y, w, PagePen.say(ParadoxPlanTexts.BRING_FROM), null);
        final List<ContextMenu.Item> items = new ArrayList<>(List.of(new ContextMenu.Item(PagePen.say(
                ParadoxPlanTexts.FROM_US), true, () -> this.page.change(() -> store.say(PlanShapes.FROM, "")
                        .say(PlanShapes.RATE, "")))));
        offers.forEach(one -> items.add(new ContextMenu.Item(one.network(), true, () -> this.page.change(() ->
                store.say(PlanShapes.FROM, one.network()).say(PlanShapes.RATE, PlanShapes.plain(
                        Math.ceil(this.page.reading().takes().getOrDefault(thing, 0.0))))))));
        this.page.app().dropDown(pen, "from", from.isEmpty() ? PagePen.say(ParadoxPlanTexts.FROM_US) : from, x, y + 8,
                w, items);
        if (from.isEmpty()) {
            return y + 27;
        }
        this.page.app().field(pen, ctx, "rate.from", store.says(PlanShapes.RATE), x, y + 24, 30, this.number(store,
                PlanShapes.RATE));
        pen.text(pen.cut(PagePen.say(ParadoxPlanTexts.HOW_MUCH), w - 34, ShellPen.TINY), x + 34, y + 27.4F,
                pen.page().dim(), ShellPen.TINY);
        return y + 42;
    }

    // a goal

    private void goal(final ParadoxPen pen, final UiContext ctx, final Shape goal, final int x, final int y,
                      final int w, final int h) {
        final String thing = goal.says(PlanShapes.THING);
        final boolean table = !goal.says(PlanShapes.TABLE).isEmpty();
        final int ink = pen.page().ink();
        final int dim = pen.page().dim();
        pen.thing(thing, x, y + 5);
        pen.bold(pen.cutBold(ParadoxThings.name(thing), w - 15, ShellPen.SMALL), x + 15, y + 7, ink, ShellPen.SMALL);
        pen.section(x, y + 23, w, PagePen.say(ParadoxPlanTexts.HOW_MANY), null);
        pen.choice(x + 1, y + 33, !table);
        pen.text(PagePen.say(ParadoxPlanTexts.A_NUMBER), x + 11, y + 32, ink, ShellPen.SMALL);
        pen.spot("goal.number", x, y + 30, w, 12, () -> this.page.change(() -> goal.say(PlanShapes.TABLE, "")));
        pen.choice(x + 1, y + 46, table);
        pen.text(PagePen.say(ParadoxPlanTexts.FROM_A_TABLE), x + 11, y + 45, ink, ShellPen.SMALL);
        pen.spot("goal.table", x, y + 43, w, 12, () -> this.pickTable(goal));
        if (!table) {
            this.page.app().field(pen, ctx, "rate", goal.says(PlanShapes.RATE), x + 11, y + 60, 40, this.number(goal,
                    PlanShapes.RATE));
            pen.text(PagePen.say(ParadoxPlanTexts.WANTED), x + 11, y + 76, dim, ShellPen.TINY);
            return;
        }
        pen.text(PagePen.say(ParadoxPlanTexts.TABLE), x + 11, y + 60, dim, ShellPen.TINY);
        this.page.app().dropDown(pen, "table", goal.says(PlanShapes.TABLE), x + 11, y + 67, w - 11,
                this.tables(goal));
        pen.text(PagePen.say(ParadoxPlanTexts.COLUMN), x + 11, y + 84, dim, ShellPen.TINY);
        this.page.app().dropDown(pen, "column", goal.says(PlanShapes.COLUMN), x + 11, y + 91, w - 11,
                this.columns(goal));
        pen.text(PagePen.say(ParadoxPlanTexts.WHERE), x + 11, y + 108, dim, ShellPen.TINY);
        this.page.app().field(pen, ctx, "where", goal.says(PlanShapes.WHERE), x + 11, y + 115, w - 11, words -> {
            this.page.change(() -> goal.say(PlanShapes.WHERE, words));
            this.page.count(goal);
        });
        pen.section(x, y + 135, w, PagePen.say(ParadoxPlanTexts.READY_IN), null);
        this.page.app().field(pen, ctx, "minutes", goal.says(PlanShapes.MINUTES), x + 11, y + 143, 30,
                this.number(goal, PlanShapes.MINUTES));
        pen.text(PagePen.say(ParadoxPlanTexts.MINUTES), x + 46, y + 146.4F, ink, ShellPen.SMALL);
        if (h > 206) {
            pen.said(x, y + 163, w, pen.colours().told(), pen.colours().goal(), List.of(PagePen.say(
                    ParadoxPlanTexts.NOW_OPEN.with(ParadoxThings.number(goal.number(PlanShapes.SUM, 0.0)))),
                    PagePen.say(ParadoxPlanTexts.SO_MANY.with(ParadoxThings.amount(thing, PlanShapes.rate(goal)))),
                    PagePen.say(ParadoxPlanTexts.READ_EACH)), pen.colours().ink());
        }
        final Shape inside = this.page.drawing().of(PlanShapes.PLAN).stream().findFirst().orElse(null);
        if (inside != null) {
            pen.page().button("open.inside", x, y + h - 20, w, PagePen.say(ParadoxPlanTexts.OPEN_PLAN.with(
                    this.page.nameOf(inside))), false, () -> this.page.opened(inside));
        }
    }

    private void pickTable(final Shape goal) {
        if (this.tables(goal).isEmpty()) {
            this.page.app().session().askSchema();
            this.page.app().tell(PagePen.say(ParadoxPlanTexts.NO_TABLES));
            return;
        }
        this.page.app().dropAt("goal.table", this.tables(goal));
    }

    /* Every table of the network's databases, each to be the one a goal is read from. */
    private List<ContextMenu.Item> tables(final Shape goal) {
        final IsmsSchemaPayload schema = this.page.app().session().schema();
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final IsmsSchemaPayload.Db database : schema == null ? List.<IsmsSchemaPayload.Db>of()
                : schema.databases()) {
            for (final IsmsSchemaPayload.DbTable table : database.tables()) {
                final String name = database.name().equals(DbSession.MASTER) ? table.name()
                        : database.name() + "." + table.name();
                out.add(new ContextMenu.Item(name, !table.columns().isEmpty(), () -> {
                    this.page.change(() -> goal.say(PlanShapes.TABLE, name).say(PlanShapes.COLUMN,
                            table.columns().contains("qty") ? "qty" : table.columns().getFirst())
                            .say(PlanShapes.MINUTES, goal.says(PlanShapes.MINUTES).isEmpty() ? "60"
                                    : goal.says(PlanShapes.MINUTES)));
                    this.page.count(goal);
                }));
            }
        }
        return out;
    }

    private List<ContextMenu.Item> columns(final Shape goal) {
        final IsmsSchemaPayload schema = this.page.app().session().schema();
        final Set<String> names = new LinkedHashSet<>();
        for (final IsmsSchemaPayload.Db database : schema == null ? List.<IsmsSchemaPayload.Db>of()
                : schema.databases()) {
            database.tables().stream().filter(one -> goal.says(PlanShapes.TABLE).equals(database.name() + "."
                    + one.name()) || goal.says(PlanShapes.TABLE).equals(one.name()))
                    .forEach(one -> names.addAll(one.columns()));
        }
        return names.stream().map(name -> new ContextMenu.Item(name, true, () -> {
            this.page.change(() -> goal.say(PlanShapes.COLUMN, name));
            this.page.count(goal);
        })).toList();
    }

    // a plan inside

    private void inside(final ParadoxPen pen, final Shape plan, final int x, final int y, final int w, final int h) {
        final Part part = this.page.reading().parts().getOrDefault(plan.id(), new Part(List.of(), List.of(), 0, 0));
        pen.glyph(ParadoxSigns.PLAN, x + 2, y + 9, pen.colours().plan());
        pen.bold(pen.cutBold(this.page.nameOf(plan), w - 15, ShellPen.SMALL), x + 15, y + 7, pen.page().ink(),
                ShellPen.SMALL);
        int at = y + 23;
        at = this.things(pen, x, at, w, ParadoxPlanTexts.MAKES, PagePen.say(ParadoxPlanTexts.A_MINUTE),
                asMap(part.gives()), 5);
        at = this.things(pen, x, at, w, ParadoxPlanTexts.TAKES, null, asMap(part.takes()), 5);
        this.pair(pen, x, at + 2, w, ParadoxPlanTexts.MACHINES, Long.toString(Math.round(part.machines())),
                pen.page().ink());
        this.pair(pen, x, at + 13, w, ParadoxPlanTexts.ENERGY, ParadoxThings.watts(part.watts()), pen.page().ink());
        pen.page().button("open.inside", x, y + h - 20, w, PagePen.say(ParadoxPlanTexts.OPEN_PLAN.with(
                this.page.nameOf(plan))), false, () -> this.page.opened(plan));
    }

    private static Map<String, Double> asMap(final List<Amount> all) {
        final Map<String, Double> out = new LinkedHashMap<>();
        all.forEach(one -> out.merge(one.thing(), one.amount(), Double::sum));
        return out;
    }

    // the little there is in common

    private void pair(final ParadoxPen pen, final int x, final int y, final int w, final TextKey name,
                      final String value, final int colour) {
        pen.text(PagePen.say(name), x, y, pen.page().ink(), ShellPen.SMALL);
        pen.textTo(value, x + w, y, colour, ShellPen.SMALL);
    }

    private Consumer<String> number(final Shape shape, final String name) {
        return words -> {
            final double typed = ParadoxThings.typed(words);
            if (typed >= 0.0) {
                this.page.change(() -> shape.say(name, PlanShapes.plain(typed)));
            }
        };
    }

    private static int wrapped(final ParadoxPen pen, final String words, final int x, final int y, final int w) {
        int at = y;
        for (final String line : pen.lines(words, w)) {
            pen.text(line, x, at, pen.page().dim(), ShellPen.SMALL);
            at += 10;
        }
        return at;
    }
}
