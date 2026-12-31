/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.autodeck.AdkFile;
import dev.jstech.computers.client.os.ParadoxRecipes.Way;
import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.automation.AutomationJobs;
import dev.jstech.computers.diagram.plan.PlanReading;
import dev.jstech.computers.diagram.plan.PlanReading.Flow;
import dev.jstech.computers.diagram.plan.PlanReading.Part;
import dev.jstech.computers.diagram.plan.PlanShapes;
import dev.jstech.computers.diagram.plan.PlanSolver.Amount;
import dev.jstech.computers.diagram.plan.PlanStores;
import dev.jstech.computers.operation.payload.paradox.ParadoxFactsPayload;
import dev.jstech.computers.operation.payload.paradox.RequestParadoxFactsPayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.jetbrains.annotations.Nullable;

/**
 * A plan of production: the steps that make its goals, what has to be brought to them and what they leave over, worked
 * out again at every change; compared with the machines the network has, and seen at work once it was sent there.
 */
final class ParadoxPlanPage extends ParadoxPage {

    private PlanReading read;
    @Nullable
    private ParadoxFactsPayload facts;
    /** The plans used as steps of this one, by their files; one not read yet has no drawing. */
    private final Map<String, Drawing> inside = new HashMap<>();
    private final ParadoxPlanSide beside = new ParadoxPlanSide(this);
    private final ParadoxWays ways = new ParadoxWays(this);
    private boolean live;
    private boolean comparing;
    private long askedAt;
    private long countedAt;
    /** The step whose time is being taken, how many of its runs were timed then, and since when. */
    private int timing = -1;
    private int timedThen;
    private long timedFrom;
    /** The choice of making no more than the machines there are allow. */
    static final String ONLY_HAVE = "only_have";
    /** The choice of keeping the plan laid out as it grows, let go of by moving something by hand. */
    private static final String LAID_OUT = "laid_out";
    private static final String YES = "yes";
    static final String ICON = "icon";
    static final String MACHINES = "machines";
    private static final int FREE_W = 96;
    private static final long ASK_MS = 10_000L;
    private static final long ASK_LIVE_MS = 2_000L;
    private static final long COUNT_MS = 60_000L;
    private static final float ROW = 12.67F;
    private static final float HEAD = 13.33F;

    ParadoxPlanPage(final ParadoxApp app, final Drawing drawing, final String path) {
        super(app, drawing, path);
        this.changed();
    }

    // what it comes to

    PlanReading reading() {
        return this.read;
    }

    @Nullable
    ParadoxFactsPayload facts() {
        return this.facts;
    }

    boolean live() {
        return this.live;
    }

    /** Has the plan seen at work, or as it was drawn. */
    void live(final boolean on) {
        this.live = on;
        this.comparing = false;
        this.ask();
    }

    void compare(final boolean on) {
        this.comparing = on;
        this.live = false;
        this.ask();
    }

    @Override
    void changed() {
        tellEnergy(this.drawing());
        this.measure();
        this.read = PlanReading.of(this.drawing(), this::planIn);
        // A store drawn or taken off changes what goes where, never how much.
        if (PlanStores.settle(this.drawing(), this.read)) {
            this.measure();
            this.read = PlanReading.of(this.drawing(), this::planIn);
        }
        // Until something of it is moved by hand the plan is kept laid out, what is new in its own column.
        if (!this.drawing().choice(LAID_OUT, "").isEmpty()) {
            PlanStores.arrange(this.drawing(), this.read);
        }
        this.askedAt = 0L;
    }

    /* A plan inside this one, read from its file the first time it is asked for. */
    @Nullable
    private Drawing planIn(final String file) {
        if (!this.inside.containsKey(file)) {
            this.inside.put(file, null);
            this.app().readDrawing(file, found -> {
                if (found != null) {
                    tellEnergy(found);
                }
                this.inside.put(file, found);
                this.changed();
            });
        }
        return this.inside.get(file);
    }

    /*
     * A step keeps what a run of it spends as its recipe told it when it was drawn. One drawn while its recipe told
     * nothing takes what the recipe says now, or the plan would call a working machine free for ever.
     */
    private static void tellEnergy(final Drawing plan) {
        for (final Shape step : plan.of(PlanShapes.STEP)) {
            if (step.number(PlanShapes.JOULES, 0.0) <= 0.0) {
                final Way way = ParadoxRecipes.byId(step.says(PlanShapes.RECIPE));
                if (way != null && way.joules() > 0.0) {
                    step.say(PlanShapes.JOULES, PlanShapes.plain(way.joules()));
                }
            }
        }
    }

    /** What a plan used as a step is called, by its file. */
    String nameOf(final Shape plan) {
        final Drawing other = this.inside.get(plan.says(PlanShapes.FILE));
        return other == null ? plan.says(PlanShapes.NAME) : other.title();
    }

    /** How many machines of a step's kind the network feeds. */
    int have(final Shape step) {
        return this.facts == null ? 0
                : step.list(MACHINES).stream().mapToInt(one -> this.facts.machines().getOrDefault(one, 0)).sum();
    }

    /** Whether it is known what the network has at all. */
    boolean knows() {
        return this.facts != null && !this.facts.network().isEmpty();
    }

    /** How many machines there are of each kind the plan uses; none told of while the network is not known. */
    Map<String, Integer> haves() {
        final Map<String, Integer> out = new LinkedHashMap<>();
        if (this.knows()) {
            this.drawing().of(PlanShapes.STEP).forEach(step -> out.put(step.says(PlanShapes.MACHINE),
                    this.have(step)));
            for (final Drawing other : this.inside.values()) {
                if (other != null) {
                    other.of(PlanShapes.STEP).forEach(step -> out.put(step.says(PlanShapes.MACHINE),
                            this.have(step)));
                }
            }
        }
        return out;
    }

    /** What a machine is called, by the item the plan counts it by. */
    String machineName(final String machine) {
        return Stream.concat(Stream.of(this.drawing()), this.inside.values().stream())
                .filter(one -> one != null).flatMap(one -> one.of(PlanShapes.STEP).stream())
                .filter(step -> step.says(PlanShapes.MACHINE).equals(machine) && !this.bench(step)).findFirst()
                .map(step -> step.says(PlanShapes.NAME)).orElseGet(() -> ParadoxThings.itemName(machine));
    }

    String machineIcon(final String machine) {
        return this.drawing().of(PlanShapes.STEP).stream().filter(step -> step.says(PlanShapes.MACHINE).equals(machine)
                && !step.says(ICON).isEmpty()).findFirst().map(step -> step.says(ICON)).orElse(machine);
    }

    boolean bench(final Shape step) {
        final Way way = ParadoxRecipes.byId(step.says(PlanShapes.RECIPE));
        return way != null && !way.grid().isEmpty();
    }

    /** The share of what was drawn a step does: all of it, what the machines there are allow, or what it did now. */
    double share(final Shape step) {
        if (this.live) {
            return this.liveShare(step);
        }
        return this.drawing().choice(ONLY_HAVE, "").isEmpty() ? 1.0 : this.read.share(this.haves());
    }

    private double liveShare(final Shape step) {
        final Part part = this.read.parts().get(step.id());
        final ParadoxFactsPayload.Runs runs = this.runsOf(step);
        final List<Amount> gives = PlanShapes.amounts(step, PlanShapes.GIVES);
        if (part == null || runs == null || gives.isEmpty() || part.gives().isEmpty()
                || part.gives().getFirst().amount() <= 0.0) {
            return 0.0;
        }
        return runs.perMinute() * gives.getFirst().amount() / part.gives().getFirst().amount();
    }

    /** What the network knows of a step's runs, or null. */
    @Nullable
    ParadoxFactsPayload.Runs runsOf(final Shape step) {
        return this.facts == null ? null : this.facts.recipes().get(ParadoxRecipes.timeKey(step));
    }

    /** How much of a thing comes out of the plan's steps a minute, as {@link #share} has them. */
    double made(final String thing) {
        double out = 0.0;
        for (final Shape shape : this.drawing().shapes()) {
            final Part part = this.read.parts().get(shape.id());
            if (part != null) {
                out += part.gives().stream().filter(one -> one.thing().equals(thing)).mapToDouble(Amount::amount)
                        .sum() * this.share(shape);
            }
        }
        return out;
    }

    /** How much of a thing goes into them. */
    double taken(final String thing) {
        double out = 0.0;
        for (final Shape shape : this.drawing().shapes()) {
            final Part part = this.read.parts().get(shape.id());
            if (part != null) {
                out += part.takes().stream().filter(one -> one.thing().equals(thing)).mapToDouble(Amount::amount)
                        .sum() * this.share(shape);
            }
        }
        return out;
    }

    double watts() {
        return this.drawing().shapes().stream().filter(one -> this.read.parts().containsKey(one.id()))
                .mapToDouble(one -> this.read.parts().get(one.id()).watts() * this.share(one)).sum();
    }

    // asking the network

    @Override
    void looked() {
        final long now = System.currentTimeMillis();
        if (now - this.askedAt >= (this.live || this.timing >= 0 ? ASK_LIVE_MS : ASK_MS)) {
            this.ask();
        }
        if (now - this.countedAt >= COUNT_MS) {
            this.countedAt = now;
            this.drawing().of(PlanShapes.GOAL).stream().filter(one -> !one.says(PlanShapes.TABLE).isEmpty())
                    .forEach(this::count);
        }
    }

    private void ask() {
        this.askedAt = System.currentTimeMillis();
        final Set<String> things = new LinkedHashSet<>();
        final Set<String> recipes = new LinkedHashSet<>();
        for (final Shape shape : this.drawing().shapes()) {
            things.add(shape.says(PlanShapes.THING));
            PlanShapes.amounts(shape, PlanShapes.GIVES).forEach(one -> things.add(one.thing()));
            if (PlanShapes.works(shape)) {
                recipes.add(ParadoxRecipes.timeKey(shape));
            }
        }
        things.remove("");
        this.app().session().send(new RequestParadoxFactsPayload(this.app().session().host(), this.drawing().title(),
                List.copyOf(things), List.copyOf(recipes)));
    }

    @Override
    void example(final String part) {
        this.told(ParadoxExamples.facts(this.app().session().host(), this.drawing()));
        this.live = part.equals("live");
        this.comparing = part.equals("ways");
    }

    void told(final ParadoxFactsPayload now) {
        this.facts = now;
        boolean other = false;
        for (final Shape step : this.drawing().of(PlanShapes.STEP)) {
            final ParadoxFactsPayload.Runs runs = this.runsOf(step);
            if (runs != null && runs.timed() > 0) {
                final String seconds = PlanShapes.plain(Math.round(runs.seconds() * 10.0F) / 10.0);
                other |= !seconds.equals(step.says(PlanShapes.MEASURED))
                        && step.says(PlanShapes.TIME).equals(PlanShapes.MEASURED);
                step.say(PlanShapes.MEASURED, seconds);
                if (step.id() == this.timing && runs.timed() > this.timedThen) {
                    this.timing = -1;
                }
            }
        }
        if (other) {
            this.read = PlanReading.of(this.drawing(), this::planIn);
        }
    }

    /** Reads what the table of a goal adds up to now. */
    void count(final Shape goal) {
        final String table = goal.says(PlanShapes.TABLE);
        final String column = goal.says(PlanShapes.COLUMN);
        if (table.isEmpty() || column.isEmpty()) {
            return;
        }
        final String where = goal.says(PlanShapes.WHERE);
        this.app().session().aside("QUERY SUM(" + column + ") AS wanted FROM " + table
                + (where.isBlank() ? "" : " WHERE " + where), reply -> {
            if (reply.ok() && !reply.answer().rows().isEmpty() && !reply.answer().rows().getFirst().isEmpty()) {
                goal.say(PlanShapes.SUM, PlanShapes.plain(Math.max(0.0,
                        ParadoxThings.typed(reply.answer().rows().getFirst().getFirst()))));
                this.changed();
            } else if (!reply.ok()) {
                this.app().refuse(reply.said());
            }
        });
    }

    /** Has the network run a step once, to take its time. */
    void time(final Shape step) {
        final List<Amount> gives = PlanShapes.amounts(step, PlanShapes.GIVES);
        if (gives.isEmpty()) {
            return;
        }
        final ParadoxFactsPayload.Runs runs = this.runsOf(step);
        this.timing = step.id();
        this.timedThen = runs == null ? 0 : runs.timed();
        this.timedFrom = System.currentTimeMillis();
        this.change(() -> step.say(PlanShapes.TIME, PlanShapes.MEASURED));
        this.app().session().aside("CRAFT " + Math.max(1L, Math.round(gives.getFirst().amount())) + " "
                + AutomationJobs.item(gives.getFirst().thing()), reply -> {
            if (reply.ok()) {
                this.app().tell(PagePen.say(ParadoxPlanTexts.TIMED_BY));
            } else {
                this.app().refuse(reply.said());
                this.timing = -1;
            }
        });
    }

    /** How long the step's time has been taken for, in seconds, or -1. */
    long timing(final Shape step) {
        return step.id() == this.timing ? (System.currentTimeMillis() - this.timedFrom) / 1_000L : -1L;
    }

    // drawing it

    private void measure() {
        for (final Shape shape : this.drawing().shapes()) {
            if (shape.type().equals(PlanShapes.PLAN)) {
                final Part part = this.read == null ? null : this.read.parts().get(shape.id());
                shape.size(FREE_W, Math.round(HEAD + (part == null ? 1 : Math.max(1, part.gives().size())) * ROW + 14));
            } else if (PlanShapes.works(shape)) {
                final int rows = Math.max(1, Math.max(shape.list(PlanShapes.TAKES).size(),
                        shape.list(PlanShapes.GIVES).size()));
                shape.size(PlanStores.STEP_W, Math.round(HEAD + 3 + rows * ROW + HEAD));
            } else if (shape.type().equals(PlanShapes.GOAL)) {
                shape.size(PlanStores.CHIP_W, shape.says(PlanShapes.TABLE).isEmpty() ? 24 : 36);
            } else if (shape.type().equals(PlanShapes.STORE)) {
                shape.size(this.app().wide(ParadoxThings.name(shape.says(PlanShapes.THING))) <= 28 ? 50 : 78, 24);
            }
        }
    }

    @Override
    boolean whole(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        if (this.comparing) {
            this.ways.draw(pen, x, y, w, h);
        }
        return this.comparing;
    }

    /* A machine's whole name beside how many the plan asks and how many there are. */
    @Override
    int sideWidth() {
        return this.comparing ? 0 : 130;
    }

    @Override
    void shapes(final ParadoxPen pen) {
        final ParadoxPalette.Colours c = pen.colours();
        this.heading(pen);
        for (final Flow flow : this.read.flows()) {
            final Shape from = this.drawing().shape(flow.from());
            final Shape to = this.drawing().shape(flow.to());
            if (from != null && to != null) {
                pen.arrow(this.route(from, to, flow.thing()), ParadoxThings.pours(flow.thing()) ? c.liquid()
                        : c.flow(), ParadoxPen.LINE, this.live && this.share(from) + this.share(to) > 0.0);
            }
        }
        for (final Shape shape : this.drawing().shapes()) {
            switch (shape.type()) {
                case PlanShapes.STORE -> this.store(pen, shape);
                case PlanShapes.GOAL -> this.goal(pen, shape);
                case PlanShapes.NOTE -> pen.note(shape);
                case PlanShapes.PLAN -> this.block(pen, shape);
                default -> this.step(pen, shape);
            }
            if (this.isPicked(shape)) {
                pen.picked(shape.x(), shape.y(), shape.w(), shape.h());
            }
        }
        if (this.drawing().shapes().isEmpty()) {
            pen.text(PagePen.say(ParadoxPlanTexts.NO_GOAL), 8, 40, c.dim(), ShellPen.SMALL);
        }
        this.arrival(pen);
    }

    private void store(final ParadoxPen pen, final Shape shape) {
        final String thing = shape.says(PlanShapes.THING);
        final boolean left = this.read.left().containsKey(thing);
        final double much = left ? this.made(thing) - this.taken(thing) : this.taken(thing) - this.made(thing);
        final String amount = ParadoxThings.amount(thing, Math.max(0.0, much));
        final String from = shape.says(PlanShapes.FROM);
        pen.chip(shape, pen.colours().store(), thing, ParadoxThings.name(thing), left
                ? PagePen.say(ParadoxPlanTexts.KEPT.with(amount)) : from.isEmpty() ? amount
                : PagePen.say(ParadoxPlanTexts.FROM_NETWORK.with(amount, from)), false);
    }

    private void goal(final ParadoxPen pen, final Shape shape) {
        final ParadoxPalette.Colours c = pen.colours();
        final String thing = shape.says(PlanShapes.THING);
        final double rate = PlanShapes.rate(shape);
        final double all = this.read.makes().getOrDefault(thing, 0.0);
        final double made = all <= 0.0 ? 0.0 : Math.min(rate, this.made(thing) * rate / all);
        pen.chip(shape, c.goal(), thing, ParadoxThings.name(thing), made < rate - 0.05 && (this.live
                || !this.drawing().choice(ONLY_HAVE, "").isEmpty())
                ? PagePen.say(ParadoxPlanTexts.OF_GOAL.with(ParadoxThings.amount(thing, made),
                ParadoxThings.amount(thing, rate)))
                : PagePen.say(ParadoxPlanTexts.GOAL_IS.with(ParadoxThings.amount(thing, rate))), true);
        if (!shape.says(PlanShapes.TABLE).isEmpty()) {
            final float y = shape.y() + 24;
            pen.rect(shape.x(), y, shape.w(), 12, c.goalSoft());
            pen.frame(shape.x(), y - 0.6F, shape.w(), 12.6F, c.goal(), ShellPen.THIN);
            pen.glyph(ParadoxSigns.TABLE, shape.x() + 4, y + 3.4F, c.goal());
            pen.text(pen.cut(shape.says(PlanShapes.TABLE), shape.w() - 18, ShellPen.SMALL), shape.x() + 15, y + 2.6F,
                    c.goalInk(), ShellPen.SMALL);
        }
    }

    /* Another plan, as two leaves, one behind the other. */
    private void block(final ParadoxPen pen, final Shape shape) {
        final ParadoxPalette.Colours c = pen.colours();
        final float x = shape.x();
        final float y = shape.y();
        final float w = shape.w();
        final float h = shape.h();
        pen.rect(x + 3, y - 3, w, h, c.paper());
        pen.frame(x + 3, y - 3, w, h, c.plan(), ShellPen.THIN);
        pen.rect(x, y, w, h, c.paper());
        pen.rect(x, y, w, HEAD, c.plan());
        pen.glyph(ParadoxSigns.PLAN, x + 4, y + 4, c.paper());
        pen.text(pen.cut(this.nameOf(shape), w - 18, ShellPen.SMALL), x + 15, y + 3.8F, c.paper(), ShellPen.SMALL);
        final Part part = this.read.parts().get(shape.id());
        final List<Amount> gives = part == null ? List.of() : part.gives();
        for (int i = 0; i < gives.size(); i++) {
            this.out(pen, shape, gives.get(i), y + 15 + i * ROW, this.share(shape));
        }
        pen.rect(x, y + h - 13, w, 13, c.planSoft());
        pen.text(this.inside.get(shape.says(PlanShapes.FILE)) == null ? PagePen.say(ParadoxPlanTexts.NOT_READ)
                : PagePen.say(ParadoxPlanTexts.MACHINES_IN.with(part == null ? 0 : Math.round(part.machines()))),
                x + 4, y + h - 9.6F, c.plan(), ShellPen.SMALL);
        pen.frame(x, y, w, h, c.plan(), ShellPen.THIN);
    }

    private void out(final ParadoxPen pen, final Shape shape, final Amount one, final float y, final double share) {
        pen.thing(one.thing(), shape.x() + shape.w() - 13.67F, y);
        pen.textTo(ParadoxThings.amount(one.thing(), one.amount() * share), shape.x() + shape.w() - 16, y + 2.4F,
                pen.colours().ink(), ShellPen.SMALL);
    }

    private void step(final ParadoxPen pen, final Shape shape) {
        final ParadoxPalette.Colours c = pen.colours();
        final float x = shape.x();
        final float y = shape.y();
        final float w = shape.w();
        final float h = shape.h();
        final boolean free = shape.type().equals(PlanShapes.FREE);
        final int colour = free ? c.free() : c.step();
        final Part part = this.read.parts().getOrDefault(shape.id(), new Part(List.of(), List.of(), 0.0, 0.0));
        final double share = this.share(shape);
        final boolean bad = this.live && this.knows() && !free
                && shape.says(PlanShapes.MACHINE).equals(this.read.holdsBack(this.haves()));
        pen.box(x, y, w, h, c.paper());
        pen.rect(x, y, w, HEAD, colour);
        if (free) {
            pen.glyph(shape.says(PlanShapes.BY).equals(PlanShapes.BY_PLAYER) ? ParadoxSigns.HAND
                    : ParadoxSigns.FREE, x + 4, y + 4, c.paper());
        } else {
            pen.item(ParadoxThings.stack(shape.says(ICON).isEmpty() ? shape.says(PlanShapes.MACHINE)
                    : shape.says(ICON)), x + 1.33F, y + 1.33F, ParadoxPen.PICTURE);
        }
        pen.text(pen.cut(shape.says(PlanShapes.NAME), w - 16, ShellPen.SMALL), x + 15, y + 3.8F, c.paper(),
                ShellPen.SMALL);
        final double busy = bad ? 1.0 : part.busy() * share;
        pen.rect(x, y + HEAD, w, 2.67F, c.track());
        pen.rect(x, y + HEAD, (float) (w * Math.min(1.0, busy)), 2.67F, bad ? c.bad() : busy > 0.6 ? c.good()
                : c.idle());
        for (int i = 0; i < part.takes().size(); i++) {
            final Amount one = part.takes().get(i);
            final float at = y + 17.33F + i * ROW;
            pen.thing(one.thing(), x + 3, at);
            pen.text(ParadoxThings.amount(one.thing(), one.amount() * share), x + 16, at + 2.4F, c.ink(),
                    ShellPen.SMALL);
        }
        for (int i = 0; i < part.gives().size(); i++) {
            this.out(pen, shape, part.gives().get(i), y + 17.33F + i * ROW, share);
        }
        final float foot = y + h - HEAD;
        pen.rect(x, foot, w, HEAD, bad ? c.badSoft() : c.foot());
        final String count = bad ? PagePen.say(ParadoxPlanTexts.OF_GOAL.with(this.have(shape), part.whole()))
                : "x" + part.whole();
        if (bad) {
            pen.text(count, x + 4, foot + 3.4F, c.bad(), ShellPen.SMALL);
        } else {
            pen.bold(count, x + 4, foot + 3.4F, c.ink(), ShellPen.SMALL);
        }
        pen.textTo(bad ? PagePen.say(this.have(shape) == 0 ? ParadoxPlanTexts.NONE_THERE : ParadoxPlanTexts.ALL_BUSY)
                : this.footOf(shape, part, share), x + w - 4, foot + 3.4F, c.dim(), ShellPen.SMALL);
        pen.frame(x, y, w, h, bad ? c.bad() : colour, bad ? ShellPen.EDGE : ShellPen.THIN);
    }

    private String footOf(final Shape shape, final Part part, final double share) {
        if (shape.type().equals(PlanShapes.FREE)) {
            return shape.says(PlanShapes.BY).equals(PlanShapes.BY_PLAYER) ? PagePen.say(ParadoxPlanTexts.BY_HAND) : "";
        }
        if (this.bench(shape)) {
            return PagePen.say(ParadoxPlanTexts.BENCH);
        }
        return part.watts() <= 0.0 ? PagePen.say(ParadoxPlanTexts.NO_ENERGY)
                : ParadoxThings.watts(part.watts() * share);
    }

    /* The last machine that joined the plan by itself, told over the drawing's foot. */
    private void arrival(final ParadoxPen pen) {
        final ParadoxFactsPayload.Arrival last = this.facts == null || !this.live ? ParadoxFactsPayload.Arrival.NONE
                : this.facts.arrival();
        if (last.machine().isEmpty()) {
            return;
        }
        final ParadoxPalette.Colours c = pen.colours();
        final Shape step = this.drawing().of(PlanShapes.STEP).stream()
                .filter(one -> one.list(MACHINES).contains(last.machine())).findFirst().orElse(null);
        final String who = PagePen.say(ParadoxPlanTexts.CAME_IN.with(step == null
                ? ParadoxThings.itemName(last.machine()) : step.says(PlanShapes.NAME)));
        final int wide = Math.max(112, Math.min(170, (int) Math.ceil(pen.wide(who, ShellPen.SMALL)) + 26));
        final int[] at = this.drawing().free(wide, 36, 390);
        pen.box(at[0], at[1], wide, 36, c.paper());
        pen.frame(at[0], at[1], wide, 36, c.good(), ShellPen.THIN);
        pen.rect(at[0], at[1], 2.67F, 36, c.good());
        pen.item(ParadoxThings.stack(step == null || step.says(ICON).isEmpty() ? last.machine() : step.says(ICON)),
                at[0] + 7, at[1] + 5, ParadoxPen.PICTURE);
        pen.text(pen.cut(who, wide - 24, ShellPen.SMALL), at[0] + 22, at[1] + 5, c.ink(), ShellPen.SMALL);
        pen.text(PagePen.say(ParadoxPlanTexts.LOADED_IN), at[0] + 22, at[1] + 15, c.dim(), ShellPen.SMALL);
        pen.text(PagePen.say(ParadoxPlanTexts.OF_NOW.with(last.count(), last.needed())), at[0] + 22, at[1] + 25,
                c.good(), ShellPen.SMALL);
    }

    // the lines

    /* The way from the row a thing comes out at to the row it goes in at. */
    private float[] route(final Shape from, final Shape to, final String thing) {
        final float fromY = this.rowOf(from, thing, false);
        final float toY = this.rowOf(to, thing, true);
        final float right = from.x() + from.w();
        final float middle = to.x() + to.w() / 2.0F;
        final boolean chip = to.type().equals(PlanShapes.GOAL) || to.type().equals(PlanShapes.STORE);
        if (chip && middle > from.x() && middle < right) {
            return to.y() > from.y() ? new float[] {middle, from.y() + from.h(), middle, to.y() - 3}
                    : new float[] {middle, from.y(), middle, to.y() + to.h() + 3};
        }
        if (to.x() - 3 >= right) {
            final float elbow = to.x() - right > 14 ? to.x() - 10 : (right + to.x()) / 2.0F - 1;
            return Math.abs(fromY - toY) < 0.5F ? new float[] {right, toY, to.x() - 3, toY}
                    : new float[] {right, fromY, elbow, fromY, elbow, toY, to.x() - 3, toY};
        }
        final float into = Math.max(to.x() + 8, Math.min(to.x() + to.w() - 8, right + 12));
        if (into > right && (to.y() > from.y() + from.h() || to.y() + to.h() < from.y())) {
            return to.y() > from.y() ? new float[] {right, fromY, into, fromY, into, to.y() - 3}
                    : new float[] {right, fromY, into, fromY, into, to.y() + to.h() + 3};
        }
        // Back to a step before it: out, under both, and round to its left.
        final float under = Math.max(from.y() + from.h(), to.y() + to.h()) + 8;
        return new float[] {right, fromY, right + 6, fromY, right + 6, under, to.x() - 10, under, to.x() - 10, toY,
                to.x() - 3, toY};
    }

    private float rowOf(final Shape shape, final String thing, final boolean in) {
        if (!PlanShapes.works(shape)) {
            return shape.y() + 12;
        }
        final Part part = this.read.parts().get(shape.id());
        final List<Amount> rows = part == null ? List.of() : in ? part.takes() : part.gives();
        int row = 0;
        while (row < rows.size() - 1 && !rows.get(row).thing().equals(thing)) {
            row++;
        }
        return shape.type().equals(PlanShapes.PLAN) && in ? shape.y() + shape.h() / 2.0F
                : shape.y() + (shape.type().equals(PlanShapes.PLAN) ? 15 : 17.33F) + row * ROW + 5.33F;
    }

    // what its tools do

    @Override
    String[] sign() {
        return this.drawing().of(PlanShapes.PLAN).isEmpty() ? ParadoxSigns.STEP : ParadoxSigns.PLAN;
    }

    @Override
    List<Tool> tools() {
        return List.of(
                new Tool("step", ParadoxSigns.STEP, ParadoxPlanTexts.STEP, false, false, this::askStep),
                new Tool("free", ParadoxSigns.FREE, ParadoxPlanTexts.FREE_STEP, false, false,
                        () -> this.app().show(new ParadoxFreeDialog(this, null))),
                new Tool("store", ParadoxSigns.STORE, ParadoxPlanTexts.STORE, false, false, () -> this.askThing(
                        ParadoxPlanTexts.STORE, thing -> this.change(() -> this.draw(PlanShapes.STORE, 78, 24)
                                .say(PlanShapes.THING, thing)))),
                new Tool("goal", ParadoxSigns.GOAL, ParadoxPlanTexts.GOAL, false, false, () -> this.askThing(
                        ParadoxPlanTexts.GOAL, this::addGoal)),
                new Tool("note", ParadoxSigns.NOTE, ParadoxTexts.NOTE, false, false, this::addNote),
                Tool.APART,
                new Tool("ways", ParadoxSigns.WAYS, ParadoxPlanTexts.WAYS, false, this.comparing,
                        () -> this.compare(!this.comparing)),
                new Tool("build", ParadoxSigns.BUILD, ParadoxTexts.BUILD, false, false, this::build),
                new Tool("live", ParadoxSigns.LIVE, ParadoxPlanTexts.LIVE, true, this.live,
                        () -> this.live(!this.live)),
                new Tool("send", ParadoxSigns.SEND, ParadoxTexts.SEND, true, false,
                        () -> this.app().show(new ParadoxSendDialog(this))));
    }

    private void askThing(final TextKey what, final Consumer<String> then) {
        this.app().show(new ParadoxThingDialog(this.app(), what, false, then));
    }

    private void askStep() {
        this.app().show(new ParadoxThingDialog(this.app(), ParadoxPlanTexts.STEP, true, this::addMaker));
    }

    /** Draws a goal for a thing, with the first way of making it when there is one. */
    void addGoal(final String thing) {
        this.change(() -> {
            final Shape goal = this.draw(PlanShapes.GOAL, PlanStores.CHIP_W, 24).say(PlanShapes.THING, thing)
                    .say(PlanShapes.RATE, "60");
            final List<Way> all = ParadoxRecipes.of(thing);
            if (!all.isEmpty() && this.read.parts().values().stream().noneMatch(part ->
                    part.gives().stream().anyMatch(one -> one.thing().equals(thing)))) {
                this.stepFor(all.getFirst());
                this.pick(goal);
            }
        });
    }

    /** Draws the first way of making a thing. */
    void addMaker(final String thing) {
        final List<Way> all = ParadoxRecipes.of(thing);
        if (!all.isEmpty()) {
            this.add(all.getFirst());
        }
    }

    /** Draws a step for a way of making something. */
    void add(final Way way) {
        this.change(() -> this.stepFor(way));
    }

    private void stepFor(final Way way) {
        final int rows = Math.max(way.takes().size(), way.gives().size());
        if (this.drawing().of(PlanShapes.STEP).isEmpty()) {
            this.drawing().choose(LAID_OUT, YES);
        }
        final Shape step = this.draw(PlanShapes.STEP, PlanStores.STEP_W, Math.round(HEAD * 2 + 3 + rows * ROW));
        way.into(step);
    }

    /**
     * A plan for so many of a thing a minute, with a step for everything a network was found to make on the way to it.
     *
     * @param title what the plan is called
     * @param goal  the thing
     * @param rate  how many of it a minute
     * @param made  the things the network makes for it, itself among them
     */
    static Drawing planOf(final String title, final String goal, final long rate, final Collection<String> made) {
        final Drawing out = new Drawing(Drawing.Kind.PLAN, title);
        out.choose(LAID_OUT, YES);
        out.add(PlanShapes.GOAL, 0, 0).say(PlanShapes.THING, goal).say(PlanShapes.RATE, Long.toString(rate));
        for (final String thing : made) {
            ParadoxRecipes.of(thing).stream().filter(way -> way.takes().stream().noneMatch(one ->
                    one.thing().equals(goal))).findFirst().ifPresent(way -> way.into(out.add(PlanShapes.STEP, 0, 0)));
        }
        return out;
    }

    /** Has the plan take the making of a thing from another recipe. */
    void remake(final Shape step, final Way way) {
        this.change(() -> way.into(step));
    }

    private void build() {
        final Map<String, Integer> lacking = this.read.lacking(this.haves());
        this.app().show(new ParadoxMissingDialog(this.app(), this.drawing().title(), ParadoxStructures.blocks(lacking),
                lacking));
    }

    @Override
    void side(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        this.beside.draw(pen, ctx, x, y, w, h);
    }

    @Override
    void opened(final Shape shape) {
        if (shape.type().equals(PlanShapes.PLAN)) {
            this.app().open(shape.says(PlanShapes.FILE));
        } else if (shape.type().equals(PlanShapes.FREE)) {
            this.app().show(new ParadoxFreeDialog(this, shape));
        }
    }

    @Override
    void arranged() {
        this.change(() -> this.drawing().choose(LAID_OUT, YES));
    }

    @Override
    void moved(final Shape shape, final int x, final int y) {
        super.moved(shape, x, y);
        this.drawing().choose(LAID_OUT, "");
    }

    @Override
    String says() {
        if (this.comparing) {
            return PagePen.say(ParadoxPlanTexts.WAYS_FOUND.with(this.ways.count()));
        }
        if (!this.read.settles()) {
            return PagePen.say(ParadoxPlanTexts.NEVER);
        }
        final String back = this.live && this.knows() ? this.read.holdsBack(this.haves()) : null;
        return back != null ? PagePen.say(ParadoxPlanTexts.HOLDS_BACK.with(this.machineName(back)))
                : PagePen.say(this.read.makes().isEmpty() ? ParadoxPlanTexts.NO_GOAL : ParadoxPlanTexts.ADDS_UP);
    }

    @Override
    boolean troubled() {
        return !this.read.settles() || this.live && this.knows() && this.read.holdsBack(this.haves()) != null;
    }

    @Override
    String unit() {
        return PagePen.say(ParadoxPlanTexts.RATES);
    }

    @Override
    List<ContextMenu.Item> exports() {
        final boolean any = !this.read.machines().isEmpty();
        return List.of(ParadoxApp.item(ParadoxTexts.BLUEPRINT, "", any, this::drawMachines),
                ParadoxApp.item(ParadoxTexts.A_TABLE, PagePen.say(ParadoxTexts.DATABASE_WORD), any, this::intoTable));
    }

    /* Every machine of the plan side by side, for AutodeckCAD and the projector. */
    private void drawMachines() {
        final Map<String, Integer> machines = new LinkedHashMap<>(this.read.machines());
        machines.remove(PlanShapes.BENCH);
        this.app().files().saveAs(ParadoxTexts.BLUEPRINT, ParadoxTexts.BLUEPRINT, AdkFile.EXTENSION,
                ParadoxApp.plain(this.title()) + "." + AdkFile.EXTENSION, AdkFile.write(ParadoxStructures.drawn(
                        this.title(), machines)), path -> this.app().tell(PagePen.say(
                                ParadoxTexts.SAVED.with(path))));
    }

    /*
     * What the plan comes to as rows of a table of its own in the database "plans", written over at each time: a word
     * for what the row is of, the thing or the machine, and how much of it a minute or how many.
     */
    private void intoTable() {
        final String table = "plans." + this.title().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");
        final List<String> rows = new ArrayList<>();
        this.read.makes().forEach((thing, much) -> rows.add(row("makes", AutomationJobs.item(thing), much)));
        this.read.takes().forEach((thing, much) -> rows.add(row("takes", AutomationJobs.item(thing), much)));
        this.read.left().forEach((thing, much) -> rows.add(row("left", AutomationJobs.item(thing), much)));
        this.read.machines().forEach((machine, many) -> rows.add(row("machine", machine, many)));
        // The first two are refused where the database and the table are there already, which is as good.
        this.app().session().aside("CREATE DATABASE plans", first -> this.app().session().aside("CREATE TABLE " + table
                + " (kind TEXT, what TEXT, amount REAL)", second -> this.app().session().aside("DELETE FROM " + table,
                        third -> this.app().session().aside("INSERT INTO " + table + " VALUES "
                                + String.join(", ", rows), reply -> this.kept(table, reply)))));
    }

    private void kept(final String table, final DbSession.Reply reply) {
        if (reply.ok()) {
            this.app().tell(PagePen.say(ParadoxTexts.SAVED.with(table)));
        } else {
            this.app().refuse(reply.said());
        }
    }

    private static String row(final String kind, final String what, final double much) {
        return "('" + kind + "', '" + what.replace("'", "''") + "', " + PlanShapes.plain(Math.round(much * 100.0)
                / 100.0) + ")";
    }

    @Override
    List<ContextMenu.Item> planItems() {
        final List<ContextMenu.Item> out = new ArrayList<>(List.of(
                ParadoxApp.item(ParadoxPlanTexts.PLAN_INSIDE, "", true, () -> this.app().pickDrawing((path, other) ->
                        this.change(() -> this.draw(PlanShapes.PLAN, FREE_W, 40).say(PlanShapes.FILE, path)
                                .say(PlanShapes.NAME, other.title())))),
                ContextMenu.Item.separator()));
        this.tools().stream().filter(one -> one.name() != null).forEach(one -> out.add(ParadoxApp.item(one.name(), "",
                true, one.pressed())));
        return out;
    }

    @Override
    List<ContextMenu.Item> serverItems() {
        return List.of(ParadoxApp.item(ParadoxTexts.SEND, "", true, () ->
                        this.app().show(new ParadoxSendDialog(this))),
                ParadoxApp.item(ParadoxPlanTexts.LIVE, "", true, () -> this.live(!this.live)));
    }

    @Override
    String listed() {
        final StringBuilder out = new StringBuilder();
        list(out, PagePen.say(ParadoxPlanTexts.MAKES), this.read.makes());
        list(out, PagePen.say(ParadoxPlanTexts.TAKES), this.read.takes());
        list(out, PagePen.say(ParadoxPlanTexts.LEFT_OVER), this.read.left());
        out.append(PagePen.say(ParadoxPlanTexts.MACHINES)).append('\n');
        this.read.machines().forEach((machine, many) -> out.append("  ").append(many).append(" x ")
                .append(this.machineName(machine)).append('\n'));
        return out.append('\n').append(PagePen.say(ParadoxPlanTexts.ENERGY)).append("  ")
                .append(ParadoxThings.watts(this.read.watts())).append('\n').toString();
    }

    private static void list(final StringBuilder out, final String title, final Map<String, Double> all) {
        if (!all.isEmpty()) {
            out.append(title).append('\n');
            all.forEach((thing, much) -> out.append("  ").append(ParadoxThings.amount(thing, much)).append("  ")
                    .append(ParadoxThings.name(thing)).append('\n'));
            out.append('\n');
        }
    }
}
