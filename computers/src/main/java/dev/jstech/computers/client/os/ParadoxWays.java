/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.os.ParadoxRecipes.Way;
import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.plan.PlanReading;
import dev.jstech.computers.diagram.plan.PlanReading.Part;
import dev.jstech.computers.diagram.plan.PlanShapes;
import dev.jstech.computers.diagram.plan.PlanSolver.Amount;
import dev.jstech.computers.operation.payload.paradox.ParadoxFactsPayload;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * The ways a plan's goals can be had, side by side: building every machine it lacks, having another network or another
 * recipe give what the slowest step cannot, or making do with the machines there are.
 */
final class ParadoxWays {

    private final ParadoxPlanPage page;
    private Matters matters = Matters.SPEED;
    private static final int EDGE = 10;
    private static final int HEAD = 24;
    private static final float ROW = 14.4F;
    private static final int MOST_BOXES = 4;
    private static final List<Matters> FROM_THE_RIGHT = List.of(Matters.BUILDING, Matters.ENERGY, Matters.SPEED);

    ParadoxWays(final ParadoxPlanPage page) {
        this.page = page;
    }

    private enum Matters {
        SPEED(ParadoxPlanTexts.SPEED),
        ENERGY(ParadoxPlanTexts.ENERGY),
        BUILDING(ParadoxPlanTexts.BUILDING);

        private final TextKey name;

        Matters(final TextKey name) {
            this.name = name;
        }
    }

    /**
     * A way.
     *
     * @param read    the plan as it would be
     * @param share   how much of it there would be
     * @param build   the machines it lacks
     * @param outside what comes from another network, and how much of it a minute
     * @param chosen  whether the plan is drawn that way now
     * @param use     draws it that way
     */
    private record Option(String name, String says, PlanReading read, double share, Map<String, Integer> build,
                          Map<String, Double> outside, boolean chosen, Runnable use) {

        double watts() {
            return this.read.watts() * this.share;
        }

        int toBuild() {
            return this.build.values().stream().mapToInt(Integer::intValue).sum();
        }
    }

    int count() {
        return this.options().size();
    }

    private List<Option> options() {
        final List<Option> out = new ArrayList<>();
        final Map<String, Integer> have = this.page.haves();
        final Drawing plain = this.page.drawing().copy();
        plain.choose(ParadoxPlanPage.ONLY_HAVE, "");
        plain.of(PlanShapes.STORE).forEach(store -> store.say(PlanShapes.FROM, "").say(PlanShapes.RATE, ""));
        final PlanReading read = PlanReading.of(plain);
        final boolean little = !this.page.drawing().choice(ParadoxPlanPage.ONLY_HAVE, "").isEmpty();
        final boolean given = this.page.drawing().of(PlanShapes.STORE).stream()
                .anyMatch(one -> !one.says(PlanShapes.FROM).isEmpty());
        final Map<String, Integer> lacking = this.page.knows() ? read.lacking(have) : Map.of();
        out.add(new Option(PagePen.say(ParadoxPlanTexts.EVERYTHING), this.buildWords(lacking), read, 1.0, lacking,
                Map.of(), !little && !given, () -> this.use(plain)));
        final String slowest = this.page.knows() ? read.holdsBack(have) : null;
        if (slowest != null) {
            this.besides(plain, read, slowest, have, given && !little, out);
            final double share = read.share(have);
            out.add(new Option(PagePen.say(ParadoxPlanTexts.ONLY_HAVE), PagePen.say(ParadoxPlanTexts.ONLY_HAVE_SAYS),
                    read, share, Map.of(), Map.of(), little, () -> {
                        plain.choose(ParadoxPlanPage.ONLY_HAVE, "1");
                        this.use(plain);
                    }));
        }
        final Comparator<Option> by = switch (this.matters) {
            case SPEED -> Comparator.comparingDouble((Option one) -> -one.share()).thenComparing(one ->
                    one.outside().isEmpty() ? 0 : 1);
            case ENERGY -> Comparator.comparingDouble(Option::watts);
            case BUILDING -> Comparator.comparingInt(Option::toBuild).thenComparingDouble(one -> -one.share());
        };
        out.sort(by);
        return out;
    }

    /* What the slowest step cannot make, from a network that holds it, or else by another recipe for it. */
    private void besides(final Drawing plain, final PlanReading read, final String slowest,
                         final Map<String, Integer> have, final boolean chosen, final List<Option> out) {
        final Shape step = plain.of(PlanShapes.STEP).stream()
                .filter(one -> one.says(PlanShapes.MACHINE).equals(slowest)).findFirst().orElse(null);
        final Part part = step == null ? null : read.parts().get(step.id());
        if (part == null || part.gives().isEmpty()) {
            return;
        }
        final Amount main = part.gives().getFirst();
        final double lacks = main.amount() * (1.0 - Math.min(1.0, have.getOrDefault(slowest, 0) / part.machines()));
        final ParadoxFactsPayload.Offer offer = this.page.facts().offers().stream()
                .filter(one -> one.thing().equals(main.thing()))
                .max(Comparator.comparingLong(ParadoxFactsPayload.Offer::amount)).orElse(null);
        final Drawing trial = plain.copy();
        if (offer != null) {
            final Shape store = trial.of(PlanShapes.STORE).stream()
                    .filter(one -> one.says(PlanShapes.THING).equals(main.thing())).findFirst()
                    .orElseGet(() -> trial.add(PlanShapes.STORE, Math.max(6, step.x() + 10), step.y() - 34));
            store.say(PlanShapes.THING, main.thing()).say(PlanShapes.FROM, offer.network())
                    .say(PlanShapes.RATE, PlanShapes.plain(lacks)).size(78, 24);
            final PlanReading with = PlanReading.of(trial);
            out.add(new Option(PagePen.say(ParadoxPlanTexts.FROM_THERE.with(ParadoxThings.name(main.thing()),
                    offer.network())), PagePen.say(ParadoxPlanTexts.IT_HOLDS.with(ParadoxThings.amount(main.thing(),
                    offer.amount()))), with, 1.0, with.lacking(have), Map.of(main.thing(), lacks), chosen,
                    () -> this.use(trial)));
            return;
        }
        final Way other = ParadoxRecipes.of(main.thing()).stream().filter(one -> !one.machines().contains(slowest)
                && one.gives().getFirst().thing().equals(main.thing())).findFirst().orElse(null);
        final Shape changed = trial.shape(step.id());
        if (other != null && changed != null) {
            other.into(changed);
            final PlanReading with = PlanReading.of(trial);
            final Map<String, Integer> lacking = new LinkedHashMap<>(with.machines());
            lacking.replaceAll((machine, needed) -> needed - this.there(trial, machine));
            lacking.values().removeIf(one -> one <= 0);
            out.add(new Option(PagePen.say(ParadoxPlanTexts.FROM_THERE.with(ParadoxThings.name(main.thing()),
                    other.name())), PagePen.say(ParadoxPlanTexts.OTHER_RECIPE), with, 1.0, lacking, Map.of(), false,
                    () -> this.use(trial)));
        }
    }

    private int there(final Drawing plan, final String machine) {
        return plan.of(PlanShapes.STEP).stream().filter(one -> one.says(PlanShapes.MACHINE).equals(machine))
                .findFirst().map(this.page::have).orElse(0);
    }

    private void use(final Drawing as) {
        this.page.become(as);
    }

    private String buildWords(final Map<String, Integer> lacking) {
        return lacking.isEmpty() ? PagePen.say(ParadoxPlanTexts.ALL_THERE) : lacking.entrySet().stream()
                .max(Map.Entry.comparingByValue()).map(one -> PagePen.say(ParadoxPlanTexts.BUILD_THEM.with(
                        one.getValue(), this.page.machineName(one.getKey())))).orElse("");
    }

    // drawing them

    void draw(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        final PagePen page = pen.page();
        final List<Option> all = this.options();
        pen.bold(PagePen.say(ParadoxPlanTexts.WAYS_TITLE.of(all.size())), x + EDGE, y + 8, pen.colours().ink(),
                ShellPen.WORDS);
        int right = x + w - 18;
        for (final Matters one : FROM_THE_RIGHT) {
            final String label = PagePen.say(one.name);
            final int wide = Math.round(pen.wide(label, ShellPen.SMALL)) + 9;
            final boolean on = one == this.matters;
            right -= wide;
            pen.rect(right, y + 5, wide, 13, on ? page.accent() : page.page());
            pen.frame(right, y + 5, wide, 13, on ? page.accent() : page.line(), ShellPen.THIN);
            pen.textMid(label, right + wide / 2.0F, y + 8.4F, on ? page.skin().buttonText(true) : page.ink(),
                    ShellPen.SMALL);
            pen.spot("matters." + FROM_THE_RIGHT.indexOf(one), right, y + 5, wide, 13, () -> this.matters = one);
            right -= 3;
        }
        pen.textTo(PagePen.say(ParadoxPlanTexts.MATTERS), right - 2, y + 9, pen.colours().dim(), ShellPen.SMALL);
        final float each = (w - 40) / 3.0F;
        for (int i = 0; i < all.size(); i++) {
            this.column(pen, all.get(i), i, x + EDGE + i * (each + EDGE), y + 26, each, h - 36);
        }
    }

    private void column(final ParadoxPen pen, final Option way, final int place, final float x, final float y,
                        final float w, final float h) {
        final ParadoxPalette.Colours c = pen.colours();
        final PagePen page = pen.page();
        pen.box(x, y, w, h, c.paper());
        pen.rect(x, y, w, HEAD, way.chosen() ? c.step() : c.dim());
        pen.bold(pen.cutBold(way.name(), w - 12, ShellPen.SMALL), x + 7, y + 4, c.paper(), ShellPen.SMALL);
        pen.text(pen.cut(way.says(), w - 12, ShellPen.SMALL), x + 7, y + 14, c.track(), ShellPen.SMALL);
        this.little(pen, way, x + 4, y + 28, w - 8);
        final List<String[]> rows = this.rows(way);
        final int most = (int) ((h - 84 - 24) / ROW);
        for (int i = 0; i < Math.min(most, rows.size()); i++) {
            final float at = y + 84 + i * ROW;
            if (i % 2 == 0) {
                pen.rect(x + ShellPen.THIN, at - 3, w - 2 * ShellPen.THIN, ROW, c.foot());
            }
            final String[] row = rows.get(i);
            final int colour = row[2].equals("+") ? c.good() : row[2].equals("-") ? c.bad() : c.ink();
            pen.text(pen.cut(row[0], w - 20 - pen.wide(row[1], ShellPen.SMALL), ShellPen.SMALL), x + 8, at + 1,
                    c.dim(), ShellPen.SMALL);
            pen.textTo(row[1], x + w - 8, at + 1, colour, ShellPen.SMALL);
        }
        pen.frame(x, y, w, h, way.chosen() ? c.step() : page.line(), way.chosen() ? ShellPen.EDGE : ShellPen.THIN);
        page.button("use." + place, Math.round(x + 8), Math.round(y + h - 18), Math.round(w - 16),
                PagePen.say(way.chosen() ? ParadoxPlanTexts.CHOSEN : ParadoxPlanTexts.USE_THIS), way.chosen(),
                way.use());
    }

    /* What a way comes to: a name, a figure, and whether that is as good as it gets or falls short. */
    private List<String[]> rows(final Option way) {
        final List<String[]> out = new ArrayList<>();
        way.read().makes().forEach((thing, much) -> out.add(new String[] {ParadoxThings.name(thing),
                ParadoxThings.amount(thing, much * way.share()), way.share() >= 0.999 ? "+" : "-"}));
        final Map.Entry<String, Integer> build = way.build().entrySet().stream().max(Map.Entry.comparingByValue())
                .orElse(null);
        out.add(new String[] {PagePen.say(ParadoxPlanTexts.TO_BUILD), build == null
                ? PagePen.say(ParadoxTexts.NOTHING) : way.toBuild() + " x " + this.page.machineName(build.getKey()),
                build == null ? "+" : ""});
        out.add(new String[] {PagePen.say(ParadoxPlanTexts.ENERGY), ParadoxThings.watts(way.watts()), ""});
        way.read().takes().forEach((thing, much) -> {
            if (!way.outside().containsKey(thing)) {
                out.add(new String[] {ParadoxThings.name(thing), ParadoxThings.amount(thing, much * way.share()), ""});
            }
        });
        final Map.Entry<String, Double> from = way.outside().entrySet().stream().findFirst().orElse(null);
        out.add(new String[] {PagePen.say(ParadoxPlanTexts.OUTSIDE), from == null
                ? PagePen.say(ParadoxTexts.NOTHING) : ParadoxThings.amount(from.getKey(), from.getValue()) + " "
                + ParadoxThings.name(from.getKey()), from == null ? "+" : ""});
        return out;
    }

    /* The way in little: its machines one after the other, and the cloud what is brought comes from. */
    private void little(final ParadoxPen pen, final Option way, final float x, final float y, final float w) {
        final ParadoxPalette.Colours c = pen.colours();
        pen.rect(x, y, w, 50, c.foot());
        final List<Map.Entry<String, Integer>> machines = way.read().machines().entrySet().stream().limit(MOST_BOXES)
                .toList();
        final String slowest = way.share() < 0.999 ? way.read().holdsBack(this.page.haves()) : null;
        final float each = (w - 12) / Math.max(1, machines.size());
        for (int i = 0; i < machines.size(); i++) {
            final String machine = machines.get(i).getKey();
            final boolean first = i == 0 && !way.outside().isEmpty();
            final float left = x + 6 + i * each;
            final float top = first ? y + 1 : y + 14;
            final int many = way.share() < 0.999 ? Math.min(machines.get(i).getValue(),
                    this.page.haves().getOrDefault(machine, 0)) : machines.get(i).getValue();
            final int edge = machine.equals(slowest) ? c.bad() : c.step();
            pen.rect(left, top, 26, 17, c.paper());
            pen.frame(left, top, 26, 17, edge, ShellPen.THIN);
            pen.rect(left, top, 1.33F, 17, edge);
            pen.item(ParadoxThings.stack(this.page.machineIcon(machine)), left + 8, top + 3, ParadoxPen.PICTURE);
            pen.textMid("x" + many, left + 13, top + 19, c.dim(), ShellPen.TINY);
            if (i + 1 < machines.size()) {
                final float to = x + 6 + (i + 1) * each - 3;
                pen.arrow(first ? new float[] {left + 26, top + 8, left + 33, top + 8, left + 33, y + 21, to, y + 21}
                        : new float[] {left + 26, top + 8, to, top + 8}, c.flow(), 1, false);
            }
            if (first) {
                pen.rect(left, y + 27, 26, 17, c.paper());
                pen.frame(left, y + 27, 26, 17, ParadoxPalette.kinds().network(), ShellPen.THIN);
                MachinePictures.cloud(pen.graphics(), Math.round(left + 5), Math.round(y + 27), pen.page().skin());
                pen.path(new float[] {left + 26, y + 36, left + 33, y + 36, left + 33, y + 24},
                        ParadoxPalette.kinds().network(), 1, 0, 0);
            }
        }
    }
}
