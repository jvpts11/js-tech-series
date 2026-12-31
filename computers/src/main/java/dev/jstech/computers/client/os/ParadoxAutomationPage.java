/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Line;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.automation.AutomationJobs;
import dev.jstech.computers.diagram.automation.AutomationJobs.Job;
import dev.jstech.computers.diagram.automation.AutomationJobs.Trouble;
import dev.jstech.computers.diagram.plan.PlanShapes;
import dev.jstech.computers.operation.payload.paradox.ParadoxFactsPayload;
import dev.jstech.computers.operation.payload.paradox.RequestParadoxFactsPayload;
import dev.jstech.computers.program.IqlJobAgent;
import dev.jstech.computers.program.iql.IqlColouring;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import dev.jstech.core.world.event.WorldEvents;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** A drawing of automation: what sets things going, the questions asked and what is done, and the jobs it becomes. */
final class ParadoxAutomationPage extends ParadoxPage {

    private AutomationJobs.Reading read;
    @Nullable
    private ParadoxFactsPayload facts;
    private boolean trying;
    private int job;
    private long askedAt;
    private static final int BOX_W = 106;
    private static final int BOX_H = 30;
    private static final int ASK_W = 92;
    private static final int ASK_H = 48;
    private static final int EDGE = 7;
    private static final long ASK_MS = 3_000L;
    private static final int DAYS = 7;

    ParadoxAutomationPage(final ParadoxApp app, final Drawing drawing, final String path) {
        super(app, drawing, path);
        this.changed();
    }

    @Override
    void changed() {
        for (final Shape shape : this.drawing().shapes()) {
            if (shape.type().equals(AutomationJobs.IF)) {
                shape.size(ASK_W, ASK_H);
            } else if (shape.type().equals(AutomationJobs.HEADING)) {
                shape.size(Math.max(30, Math.round(this.app().wide(shape.says(AutomationJobs.WORDS)) * 1.4F)), 12);
            } else if (!shape.type().equals(AutomationJobs.NOTE)) {
                shape.size(Math.max(96, Math.min(140, (int) Math.ceil(Math.max(this.app().wide(this.head(shape)),
                        this.app().wide(this.body(shape)) + (thing(shape).isEmpty() ? 0 : 13))) + 24)), BOX_H);
            }
        }
        this.read = AutomationJobs.of(this.drawing());
        this.job = Math.max(0, Math.min(this.job, this.read.jobs().size() - 1));
    }

    // trying it

    @Override
    void looked() {
        if (System.currentTimeMillis() - this.askedAt < ASK_MS) {
            return;
        }
        this.askedAt = System.currentTimeMillis();
        final Set<String> things = new HashSet<>();
        this.drawing().shapes().forEach(one -> things.add(thing(one)));
        things.remove("");
        this.app().session().send(new RequestParadoxFactsPayload(this.app().session().host(), this.drawing().title(),
                List.copyOf(things), List.of()));
    }

    void told(final ParadoxFactsPayload now) {
        this.facts = now;
    }

    private static long dayTime() {
        final Minecraft game = Minecraft.getInstance();
        return game.level == null ? 0L : game.level.getDayTime();
    }

    private static String clockNow() {
        return String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(dayTime()),
                GameCalendar.minuteOf(dayTime()));
    }

    private static String dayNow() {
        return IqlJobAgent.WEEKDAYS[GameCalendar.dayOfWeek(dayTime())];
    }

    private boolean runs(final Job one) {
        return this.facts != null && !this.facts.network().isEmpty()
                && one.holds(this.facts.stock(), clockNow(), dayNow());
    }

    /* The shapes the network would go through now, when it is tried. */
    private Set<Integer> lit() {
        final Set<Integer> out = new HashSet<>();
        if (this.trying) {
            this.read.jobs().stream().filter(this::runs).forEach(one -> out.addAll(one.path()));
        }
        return out;
    }

    /* The shapes only a job that would not run goes through, of a drawing where another would. */
    private Set<Integer> unlit(final Set<Integer> lit) {
        final Set<Integer> out = new HashSet<>();
        if (this.trying) {
            this.read.jobs().stream().filter(one -> !this.runs(one)
                    && lit.contains(one.path().getFirst())).forEach(one -> out.addAll(one.path()));
        }
        out.removeAll(lit);
        return out;
    }

    // drawing it

    private static String thing(final Shape shape) {
        return shape.says(AutomationJobs.THING);
    }

    private String head(final Shape shape) {
        if (shape.type().equals(AutomationJobs.TELL)) {
            return PagePen.say(ParadoxAutomationTexts.TELL);
        }
        final TextKey key = switch (shape.says(AutomationJobs.KIND)) {
            case AutomationJobs.BELOW -> ParadoxAutomationTexts.FALLS_BELOW;
            case AutomationJobs.ABOVE -> ParadoxAutomationTexts.RISES_TO;
            case AutomationJobs.CLOCK -> ParadoxAutomationTexts.IT_IS;
            case AutomationJobs.EVENT -> ParadoxAutomationTexts.WHEN;
            case AutomationJobs.EVERY -> ParadoxAutomationTexts.EVERY;
            case AutomationJobs.CRAFT -> ParadoxAutomationTexts.CRAFT;
            case AutomationJobs.BUS -> ParadoxAutomationTexts.BUS;
            case AutomationJobs.REDSTONE -> ParadoxAutomationTexts.REDSTONE;
            case AutomationJobs.BACKUP -> ParadoxAutomationTexts.BACK_UP;
            default -> ParadoxAutomationTexts.STATEMENT;
        };
        return shape.says(AutomationJobs.KIND).equals(AutomationJobs.BRING)
                ? PagePen.say(ParadoxAutomationTexts.BRING.with(shape.says(AutomationJobs.FROM))) : PagePen.say(key);
    }

    private String body(final Shape shape) {
        final String nothing = PagePen.say(ParadoxAutomationTexts.PICK_IT);
        if (shape.type().equals(AutomationJobs.TELL)) {
            return or(shape.says(AutomationJobs.WORDS), nothing);
        }
        return switch (shape.says(AutomationJobs.KIND)) {
            case AutomationJobs.BELOW, AutomationJobs.ABOVE, AutomationJobs.CRAFT, AutomationJobs.BRING ->
                    thing(shape).isEmpty() ? nothing : ParadoxThings.amount(thing(shape),
                            shape.number(AutomationJobs.AMOUNT, 0));
            case AutomationJobs.CLOCK -> PagePen.say(ParadoxAutomationTexts.DAY_AT.with(dayName(shape.says(
                    AutomationJobs.DAY)), shape.says(AutomationJobs.CLOCK)));
            case AutomationJobs.EVENT -> shape.says(AutomationJobs.EVENT).isEmpty() ? nothing
                    : PagePen.say(ParadoxAutomationTexts.EVENT_DOES.with(eventName(shape.says(AutomationJobs.EVENT)),
                            PagePen.say(stage(shape.says(AutomationJobs.STAGE)))));
            case AutomationJobs.EVERY -> or(shape.says(AutomationJobs.EVERY), nothing);
            case AutomationJobs.BUS, AutomationJobs.REDSTONE -> shape.says(AutomationJobs.NAME).isEmpty() ? nothing
                    : PagePen.say(ParadoxAutomationTexts.SWITCHED.with(shape.says(AutomationJobs.NAME),
                            PagePen.say(shape.says(AutomationJobs.STATE).equals("off") ? ParadoxAutomationTexts.OFF
                                    : ParadoxAutomationTexts.ON)));
            case AutomationJobs.BACKUP -> or(shape.says(AutomationJobs.NAME), nothing);
            default -> or(shape.says(AutomationJobs.WORDS), nothing);
        };
    }

    private static String or(final String words, final String otherwise) {
        return words.isBlank() ? otherwise : words;
    }

    private static String dayName(final String day) {
        for (int i = 0; i < DAYS; i++) {
            if (IqlJobAgent.WEEKDAYS[i].equals(day)) {
                return PagePen.say(ParadoxAutomationTexts.DAYS.get(i));
            }
        }
        return PagePen.say(ParadoxAutomationTexts.EACH_DAY);
    }

    private static TextKey stage(final String stage) {
        return stage.equals("ENDED") ? ParadoxAutomationTexts.ENDED : stage.equals("UNDER WAY")
                ? ParadoxAutomationTexts.UNDER_WAY : ParadoxAutomationTexts.COMING;
    }

    private static String eventName(final String id) {
        final Minecraft game = Minecraft.getInstance();
        final ResourceLocation at = ResourceLocation.tryParse(id);
        final String plain = at == null ? id : at.getPath().replace('_', ' ');
        // One the world does not know, of a drawing from another, says at least what its id does.
        return game.level == null || at == null ? id : WorldEvents.get(game.level, at)
                .map(one -> GameText.resolve(one.title())).orElse(plain.substring(0, 1).toUpperCase(Locale.ROOT)
                        + plain.substring(1));
    }

    @Override
    void example(final String part) {
        if (part.equals("try")) {
            this.facts = ParadoxExamples.facts(this.app().session().host(), this.drawing());
            this.trying = true;
        }
    }

    @Override
    void shapes(final ParadoxPen pen) {
        final ParadoxPalette.Colours c = pen.colours();
        final Set<Integer> lit = this.lit();
        final Set<Integer> unlit = this.unlit(lit);
        for (final Line line : this.drawing().lines()) {
            final Shape from = this.drawing().shape(line.from());
            final Shape to = this.drawing().shape(line.to());
            if (from != null && to != null) {
                final boolean on = lit.contains(from.id()) && lit.contains(to.id());
                final int colour = on ? c.good() : unlit.contains(to.id()) ? c.quiet() : c.flow();
                final float[] way = route(from, to, line.kind());
                pen.arrow(way, colour, on ? 2 : ParadoxPen.LINE, on);
                if (!line.kind().equals(AutomationJobs.THEN)) {
                    final boolean down = way[0] == way[2];
                    pen.label(PagePen.say(line.kind().equals(AutomationJobs.YES) ? ParadoxAutomationTexts.YES
                            : ParadoxAutomationTexts.NO), down ? way[0] : way[0] + 16,
                            down ? way[1] + (way[3] > way[1] ? 13 : -13) : way[1], on ? c.good() : c.quiet());
                }
            }
        }
        for (final Shape shape : this.drawing().shapes()) {
            switch (shape.type()) {
                case AutomationJobs.IF -> this.question(pen, shape, lit.contains(shape.id()));
                case AutomationJobs.HEADING -> pen.bold(shape.says(AutomationJobs.WORDS), shape.x(), shape.y() + 1,
                        c.ink(), ShellPen.WORDS);
                case AutomationJobs.NOTE -> pen.note(shape);
                default -> this.box(pen, shape, lit.contains(shape.id()), unlit.contains(shape.id()));
            }
            if (this.read.wrong(shape.id())) {
                pen.rect(shape.x() + shape.w() - 6, shape.y() - 4, 9, 9, c.warn());
                pen.glyph(ParadoxSigns.TROUBLE, shape.x() + shape.w() - 4, shape.y() - 2, c.paper());
            }
            if (this.isPicked(shape)) {
                pen.picked(shape.x(), shape.y(), shape.w(), shape.h());
            }
        }
        if (this.drawing().shapes().isEmpty()) {
            pen.text(PagePen.say(ParadoxTexts.NOTHING_HERE), 8, 30, c.dim(), ShellPen.SMALL);
        }
    }

    private void box(final ParadoxPen pen, final Shape shape, final boolean lit, final boolean unlit) {
        final ParadoxPalette.Colours c = pen.colours();
        final ParadoxPalette.Kinds k = ParadoxPalette.kinds();
        final int own = shape.type().equals(AutomationJobs.WHEN) ? k.when() : shape.type().equals(AutomationJobs.TELL)
                ? k.tell() : c.step();
        final int colour = unlit ? PagePen.mix(own, c.paper(), 0.45) : own;
        final float x = shape.x();
        final float y = shape.y();
        pen.box(x, y, shape.w(), BOX_H, c.paper());
        pen.rect(x, y, 14, BOX_H, colour);
        final String[] sign = shape.type().equals(AutomationJobs.WHEN) ? ParadoxSigns.CLOCK
                : shape.type().equals(AutomationJobs.TELL) ? ParadoxSigns.TELL : ParadoxSigns.DO;
        pen.glyphMid(sign, x + 7, y + 15, c.paper());
        final int dim = unlit ? c.quiet() : c.dim();
        pen.text(pen.cut(this.head(shape), shape.w() - 22, ShellPen.SMALL), x + 19, y + 5, dim, ShellPen.SMALL);
        float at = x + 19;
        if (!thing(shape).isEmpty()) {
            pen.thing(thing(shape), at - 1, y + 15.6F);
            at += 13;
        }
        pen.text(pen.cut(this.body(shape), shape.w() - (at - x) - 4, ShellPen.SMALL), at, y + 18, unlit ? c.quiet()
                : c.ink(), ShellPen.SMALL);
        pen.frame(x, y, shape.w(), BOX_H, lit ? c.good() : colour, lit ? ShellPen.EDGE : ShellPen.THIN);
    }

    private void question(final ParadoxPen pen, final Shape shape, final boolean lit) {
        final ParadoxPalette.Colours c = pen.colours();
        final int colour = lit ? c.good() : c.free();
        final float middleX = shape.x() + ASK_W / 2.0F;
        final int rows = ASK_H * 3 / 2;
        for (int i = 0; i < rows; i++) {
            final float down = (i + 0.5F) / rows;
            final float half = ASK_W / 2.0F * (1 - Math.abs(down - 0.5F) * 2);
            final float y = shape.y() + (float) i * ASK_H / rows;
            pen.rect(middleX - half, y, 2 * half, (float) ASK_H / rows, colour);
            if (half > 2.4F && i > 0 && i < rows - 1) {
                pen.rect(middleX - half + 2.4F, y, 2 * half - 4.8F, (float) ASK_H / rows, c.paper());
            }
        }
        final boolean day = shape.says(AutomationJobs.KIND).equals(AutomationJobs.DAY);
        final String thing = thing(shape);
        final String first = day ? PagePen.say(ParadoxAutomationTexts.IS_IT) : thing.isEmpty()
                ? PagePen.say(ParadoxAutomationTexts.PICK_IT) : ParadoxThings.name(thing);
        final String second = day ? PagePen.say(ParadoxAutomationTexts.THAT_DAY.with(dayName(shape.says(
                AutomationJobs.DAY)))) : thing.isEmpty() ? "" : PagePen.say((shape.says(AutomationJobs.KIND)
                        .equals(AutomationJobs.BELOW) ? ParadoxAutomationTexts.LESS_THAN
                        : ParadoxAutomationTexts.OR_MORE).with(ParadoxThings.amount(thing,
                                shape.number(AutomationJobs.AMOUNT, 0))));
        final float middleY = shape.y() + ASK_H / 2.0F;
        pen.textMid(pen.cut(first, 58, ShellPen.SMALL), middleX, middleY - 9, c.ink(), ShellPen.SMALL);
        pen.textMid(pen.cut(second, 66, ShellPen.SMALL), middleX, middleY + 2, c.ink(), ShellPen.SMALL);
    }

    /* Out of the right side, or for a question's no out of its foot, and into the next one's left or top. */
    private static float[] route(final Shape from, final Shape to, final String kind) {
        final float middle = from.x() + from.w() / 2.0F;
        final float foot = from.y() + from.h();
        final float toY = to.y() + to.h() / 2.0F;
        final float right = from.x() + from.w();
        final float into = to.x() + to.w() / 2.0F;
        if (kind.equals(AutomationJobs.NO) && Math.abs(toY - (from.y() + from.h() / 2.0F)) > 8) {
            final float out = toY > foot ? foot : from.y();
            return into > from.x() && into < right ? new float[] {into, out, into, toY > foot ? to.y() - 3
                    : to.y() + to.h() + 3} : new float[] {middle, out, middle, toY, to.x() > middle ? to.x() - 3
                    : to.x() + to.w() + 3, toY};
        }
        if (into > from.x() && into < right && (to.y() >= foot || to.y() + to.h() <= from.y())) {
            return to.y() >= foot ? new float[] {into, foot, into, to.y() - 3}
                    : new float[] {into, from.y(), into, to.y() + to.h() + 3};
        }
        final float fromY = from.y() + from.h() / 2.0F;
        if (to.x() >= right) {
            final float elbow = (right + to.x()) / 2;
            return Math.abs(fromY - toY) < 1 ? new float[] {right, toY, to.x() - 3, toY}
                    : new float[] {right, fromY, elbow, fromY, elbow, toY, to.x() - 3, toY};
        }
        final float under = Math.max(foot, to.y() + to.h()) + 8;
        return new float[] {right, fromY, right + 6, fromY, right + 6, under, into, under, into, to.y() + to.h() + 3};
    }

    // the panel

    @Override
    int sideWidth() {
        return 136;
    }

    @Override
    void side(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        final int left = x + EDGE;
        final int wide = w - 2 * EDGE;
        final Shape picked = this.picked();
        if (picked != null && picked.type().equals(AutomationJobs.NOTE)) {
            this.noteSide(pen, ctx, picked, left, y, wide);
        } else if (picked != null) {
            this.shapeSide(pen, ctx, picked, left, y, wide);
        } else {
            this.jobs(pen, left, y, wide, h);
        }
    }

    private void jobs(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        final PagePen page = pen.page();
        final List<Job> all = this.read.jobs();
        pen.bold(PagePen.say(ParadoxAutomationTexts.IT_BECOMES), x, y + 6, page.ink(), ShellPen.WORDS);
        final int most = Math.max(3, (h - 20 - 91 - 40) / 13);
        final int scroll = this.sideScroll(all.size() * 13, most * 13) / 13;
        int at = y + 20;
        for (int i = scroll; i < Math.min(all.size(), scroll + most); i++) {
            final Job one = all.get(i);
            final boolean now = this.trying && this.runs(one);
            final int which = i;
            if (i == this.job) {
                pen.rect(x - 3, at - 2.4F, w + 6, 13, PagePen.mix(page.soft(), page.accent(), 0.2));
            }
            final String how = now ? PagePen.say(ParadoxAutomationTexts.WOULD_RUN) : this.waits(one);
            pen.glyph(ParadoxSigns.DO, x, at + 1, now ? pen.colours().good() : pen.colours().quiet());
            pen.text(pen.cut(one.name(), w - 12 - pen.wide(how, ShellPen.SMALL), ShellPen.SMALL), x + 9, at + 0.6F,
                    page.ink(), ShellPen.SMALL);
            pen.textTo(how, x + w, at + 0.6F, now ? pen.colours().good() : page.dim(), ShellPen.SMALL);
            pen.spot("job." + i, x - 3, at - 2, w + 6, 13, () -> this.job = which);
            at += 13;
        }
        if (all.isEmpty()) {
            for (final String line : pen.lines(this.says(), w)) {
                pen.text(line, x, at, page.dim(), ShellPen.SMALL);
                at += 10;
            }
        }
        at = Math.max(at + 6, y + 91);
        final int room = y + h - 41 - at - 9;
        pen.section(x, at, w, PagePen.say(ParadoxTableTexts.AS_IQL), null);
        pen.rect(x, at + 9, w, room, page.page());
        pen.frame(x, at + 9, w, room, page.line(), ShellPen.THIN);
        if (!all.isEmpty()) {
            final List<String> lines = ParadoxCode.folded(pen, all.get(this.job).written(), w - 8);
            ParadoxCode.draw(pen, lines, IqlColouring.spans(lines), 0, (room - 6) / 11, x + 4, at + 14, w - 8, 11);
        }
        page.button("save.iql", x, y + h - 37, w, PagePen.say(ParadoxTableTexts.SAVE_AS_IQL), false, this::saveScript);
        if (all.isEmpty()) {
            page.buttonOff(x, y + h - 20, w, PagePen.say(ParadoxAutomationTexts.SEND_JOBS.of(0)));
        } else {
            page.button("send.jobs", x, y + h - 20, w, PagePen.say(ParadoxAutomationTexts.SEND_JOBS.of(all.size())),
                    true, this::send);
        }
    }

    private String waits(final Job one) {
        if (one.clock().isEmpty()) {
            return PagePen.say(ParadoxAutomationTexts.WAITS);
        }
        final int days = one.day().isEmpty() ? 0 : Math.floorMod(List.of(IqlJobAgent.WEEKDAYS).indexOf(one.day())
                - GameCalendar.dayOfWeek(dayTime()), DAYS);
        return days == 0 ? PagePen.say(ParadoxAutomationTexts.AT_TIME.with(one.clock()))
                : PagePen.say(ParadoxAutomationTexts.IN_DAYS.of(days));
    }

    private void shapeSide(final ParadoxPen pen, final UiContext ctx, final Shape shape, final int x, final int y,
                           final int w) {
        final PagePen page = pen.page();
        final TextKey name = switch (shape.type()) {
            case AutomationJobs.WHEN -> ParadoxAutomationTexts.WHEN;
            case AutomationJobs.IF -> ParadoxAutomationTexts.IF;
            case AutomationJobs.TELL -> ParadoxAutomationTexts.TELL;
            case AutomationJobs.HEADING -> ParadoxAutomationTexts.HEADING;
            default -> ParadoxAutomationTexts.DO;
        };
        pen.bold(PagePen.say(name), x, y + 6, page.ink(), ShellPen.WORDS);
        int at = y + 22;
        if (shape.type().equals(AutomationJobs.HEADING)) {
            this.typed(pen, ctx, shape, ParadoxTexts.WORDS, AutomationJobs.WORDS, x, at, w);
            return;
        }
        if (shape.type().equals(AutomationJobs.TELL)) {
            at = this.typed(pen, ctx, shape, ParadoxTexts.WORDS, AutomationJobs.WORDS, x, at, w);
            at = this.typed(pen, ctx, shape, ParadoxAutomationTexts.ROOM, AutomationJobs.ROOM, x, at, w);
        } else {
            at = this.kind(pen, shape, x, at, w);
            at = this.about(pen, ctx, shape, x, at, w);
        }
        if (shape.type().equals(AutomationJobs.DO) || shape.type().equals(AutomationJobs.TELL)) {
            this.typed(pen, ctx, shape, ParadoxAutomationTexts.JOB_NAME, "job", x, at, w);
        }
    }

    private record Choice(String word, TextKey name) {
    }

    private static List<Choice> kindsOf(final Shape shape) {
        return switch (shape.type()) {
            case AutomationJobs.WHEN -> List.of(new Choice(AutomationJobs.BELOW, ParadoxAutomationTexts.FALLS_BELOW),
                    new Choice(AutomationJobs.ABOVE, ParadoxAutomationTexts.RISES_TO),
                    new Choice(AutomationJobs.CLOCK, ParadoxAutomationTexts.IT_IS),
                    new Choice(AutomationJobs.EVENT, ParadoxAutomationTexts.HAPPENS),
                    new Choice(AutomationJobs.EVERY, ParadoxAutomationTexts.EVERY));
            case AutomationJobs.IF -> List.of(new Choice(AutomationJobs.ABOVE, ParadoxAutomationTexts.AT_LEAST),
                    new Choice(AutomationJobs.BELOW, ParadoxAutomationTexts.FEWER),
                    new Choice(AutomationJobs.DAY, ParadoxAutomationTexts.ON_THAT_DAY));
            default -> List.of(new Choice(AutomationJobs.CRAFT, ParadoxAutomationTexts.CRAFT),
                    new Choice(AutomationJobs.BRING, ParadoxAutomationTexts.BRING_KIND),
                    new Choice(AutomationJobs.BUS, ParadoxAutomationTexts.BUS_KIND),
                    new Choice(AutomationJobs.REDSTONE, ParadoxAutomationTexts.REDSTONE_KIND),
                    new Choice(AutomationJobs.BACKUP, ParadoxAutomationTexts.BACK_UP),
                    new Choice(AutomationJobs.STATEMENT, ParadoxAutomationTexts.STATEMENT_KIND));
        };
    }

    private int kind(final ParadoxPen pen, final Shape shape, final int x, final int y, final int w) {
        final List<Choice> all = kindsOf(shape);
        final String now = shape.says(AutomationJobs.KIND);
        pen.section(x, y, w, PagePen.say(ParadoxAutomationTexts.KIND), null);
        this.app().dropDown(pen, "kind", PagePen.say(all.stream().filter(one -> one.word().equals(now)).findFirst()
                .orElse(all.getFirst()).name()), x, y + 8, w, all.stream().map(one -> new ContextMenu.Item(
                        PagePen.say(one.name()), true, () -> this.change(() -> shape.say(AutomationJobs.KIND,
                                one.word())))).toList());
        return y + 26;
    }

    private int about(final ParadoxPen pen, final UiContext ctx, final Shape shape, final int x, final int y,
                      final int w) {
        return switch (shape.says(AutomationJobs.KIND)) {
            case AutomationJobs.BELOW, AutomationJobs.ABOVE, AutomationJobs.CRAFT ->
                    this.much(pen, ctx, shape, x, y, w);
            case AutomationJobs.BRING -> this.typed(pen, ctx, shape, ParadoxAutomationTexts.NETWORK,
                    AutomationJobs.FROM, x, this.much(pen, ctx, shape, x, y, w), w);
            case AutomationJobs.CLOCK -> this.day(pen, shape, x, this.typed(pen, ctx, shape,
                    ParadoxAutomationTexts.TIME, AutomationJobs.CLOCK, x, y, w), w, true);
            case AutomationJobs.DAY -> this.day(pen, shape, x, y, w, false);
            case AutomationJobs.EVENT -> this.event(pen, shape, x, y, w);
            case AutomationJobs.EVERY -> this.typed(pen, ctx, shape, ParadoxAutomationTexts.HOW_OFTEN,
                    AutomationJobs.EVERY, x, y, w);
            case AutomationJobs.BUS, AutomationJobs.REDSTONE -> this.onOff(pen, shape, x, this.typed(pen, ctx, shape,
                    ParadoxAutomationTexts.ITS_NAME, AutomationJobs.NAME, x, y, w), w);
            case AutomationJobs.BACKUP -> this.typed(pen, ctx, shape, ParadoxAutomationTexts.ITS_NAME,
                    AutomationJobs.NAME, x, y, w);
            default -> this.typed(pen, ctx, shape, ParadoxAutomationTexts.STATEMENT, AutomationJobs.WORDS, x, y, w);
        };
    }

    private int typed(final ParadoxPen pen, final UiContext ctx, final Shape shape, final TextKey name,
                      final String word, final int x, final int y, final int w) {
        pen.section(x, y, w, PagePen.say(name), null);
        this.app().field(pen, ctx, "say." + word, shape.says(word), x, y + 8, w, words ->
                this.change(() -> shape.say(word, words.strip())));
        return y + 26;
    }

    private int much(final ParadoxPen pen, final UiContext ctx, final Shape shape, final int x, final int y,
                     final int w) {
        pen.section(x, y, w, PagePen.say(ParadoxAutomationTexts.THING), null);
        final String thing = thing(shape);
        final Consumer<String> kept = picked -> this.change(() -> shape.say(AutomationJobs.THING, picked));
        pen.rect(x, y + 8, w, 14, pen.page().page());
        pen.frame(x, y + 8, w, 14, pen.page().line(), ShellPen.THIN);
        if (!thing.isEmpty()) {
            pen.thing(thing, x + 2, y + 9.6F);
        }
        pen.text(pen.cut(thing.isEmpty() ? PagePen.say(ParadoxAutomationTexts.PICK_IT) : ParadoxThings.name(thing),
                w - 18, ShellPen.SMALL), x + 16, y + 11.8F, pen.page().ink(), ShellPen.SMALL);
        pen.spot("thing", x, y + 8, w, 14, () -> this.app().show(new ParadoxThingDialog(this.app(),
                ParadoxAutomationTexts.THING, shape.says(AutomationJobs.KIND).equals(AutomationJobs.CRAFT), kept)));
        pen.section(x, y + 27, w, PagePen.say(ParadoxAutomationTexts.HOW_MUCH), null);
        this.app().field(pen, ctx, "amount", shape.says(AutomationJobs.AMOUNT), x, y + 35, 44, words -> {
            final double typed = ParadoxThings.typed(words);
            if (typed >= 0.0) {
                this.change(() -> shape.say(AutomationJobs.AMOUNT, PlanShapes.plain(Math.floor(typed))));
            }
        });
        return y + 53;
    }

    private int day(final ParadoxPen pen, final Shape shape, final int x, final int y, final int w,
                    final boolean any) {
        final List<ContextMenu.Item> items = new ArrayList<>();
        if (any) {
            items.add(new ContextMenu.Item(PagePen.say(ParadoxAutomationTexts.EACH_DAY), true, () ->
                    this.change(() -> shape.say(AutomationJobs.DAY, ""))));
        }
        for (int i = 0; i < DAYS; i++) {
            final String day = IqlJobAgent.WEEKDAYS[i];
            items.add(new ContextMenu.Item(PagePen.say(ParadoxAutomationTexts.DAYS.get(i)), true, () ->
                    this.change(() -> shape.say(AutomationJobs.DAY, day))));
        }
        pen.section(x, y, w, PagePen.say(ParadoxAutomationTexts.DAY), null);
        this.app().dropDown(pen, "day", dayName(shape.says(AutomationJobs.DAY)), x, y + 8, w, items);
        return y + 26;
    }

    private int event(final ParadoxPen pen, final Shape shape, final int x, final int y, final int w) {
        final Minecraft game = Minecraft.getInstance();
        final Map<ResourceLocation, ?> all = game.level == null ? Map.of() : WorldEvents.all(game.level);
        final String now = shape.says(AutomationJobs.EVENT);
        pen.section(x, y, w, PagePen.say(ParadoxAutomationTexts.EVENT), null);
        this.app().dropDown(pen, "event", now.isEmpty() ? PagePen.say(ParadoxAutomationTexts.PICK_IT)
                : eventName(now), x, y + 8, w, all.keySet().stream().map(id -> new ContextMenu.Item(
                        eventName(id.toString()), true, () -> this.change(() -> shape.say(AutomationJobs.EVENT,
                                id.toString())))).toList());
        pen.section(x, y + 26, w, PagePen.say(ParadoxAutomationTexts.STAGE), null);
        this.app().dropDown(pen, "stage", PagePen.say(stage(shape.says(AutomationJobs.STAGE))), x, y + 34, w,
                List.of("COMING", "UNDER WAY", "ENDED").stream().map(one -> new ContextMenu.Item(PagePen.say(
                        stage(one)), true, () -> this.change(() -> shape.say(AutomationJobs.STAGE, one)))).toList());
        return y + 52;
    }

    private int onOff(final ParadoxPen pen, final Shape shape, final int x, final int y, final int w) {
        final boolean off = shape.says(AutomationJobs.STATE).equals("off");
        pen.section(x, y, w, PagePen.say(ParadoxAutomationTexts.SWITCH_IT), null);
        final int next = pen.page().chip("on", x, y + 8, PagePen.say(ParadoxAutomationTexts.ON), !off, () ->
                this.change(() -> shape.say(AutomationJobs.STATE, "on")));
        pen.page().chip("off", next, y + 8, PagePen.say(ParadoxAutomationTexts.OFF), off, () ->
                this.change(() -> shape.say(AutomationJobs.STATE, "off")));
        return y + 27;
    }

    // what its tools do

    @Override
    String[] sign() {
        return ParadoxSigns.IF;
    }

    @Override
    List<Tool> tools() {
        return List.of(
                new Tool("when", ParadoxSigns.CLOCK, ParadoxAutomationTexts.WHEN, false, false, () ->
                        this.add(AutomationJobs.WHEN, AutomationJobs.BELOW)),
                new Tool("if", ParadoxSigns.IF, ParadoxAutomationTexts.IF, false, false, () ->
                        this.add(AutomationJobs.IF, AutomationJobs.ABOVE)),
                new Tool("do", ParadoxSigns.DO, ParadoxAutomationTexts.DO, false, false, () ->
                        this.add(AutomationJobs.DO, AutomationJobs.CRAFT)),
                new Tool("tell", ParadoxSigns.TELL, ParadoxAutomationTexts.TELL, false, false, () ->
                        this.add(AutomationJobs.TELL, "")),
                new Tool("link", ParadoxSigns.LINK, ParadoxTexts.LINK, false, !this.linking().isEmpty(), this::join),
                new Tool("note", ParadoxSigns.NOTE, ParadoxTexts.NOTE, false, false, this::addNote),
                Tool.APART,
                new Tool("try", ParadoxSigns.LIVE, ParadoxAutomationTexts.TRY_IT, true, this.trying, () -> {
                    this.trying = !this.trying;
                    this.askedAt = 0L;
                    this.pick(null);
                }),
                new Tool("send", ParadoxSigns.SEND, ParadoxTexts.SEND, true, false, this::send));
    }

    /* A new shape comes after the one picked, joined to it, when that one leads nowhere yet. */
    private void add(final String type, final String kind) {
        final Shape before = this.picked();
        this.change(() -> {
            final boolean asks = type.equals(AutomationJobs.IF);
            final Shape made = this.draw(type, asks ? ASK_W : BOX_W, asks ? ASK_H : BOX_H)
                    .say(AutomationJobs.KIND, kind);
            if (before != null && !type.equals(AutomationJobs.WHEN) && leads(before)) {
                final String way = this.nextWay(before);
                if (!way.isEmpty()) {
                    this.drawing().join(new Line(before.id(), made.id(), way, ""));
                    made.move(before.x() + before.w() + 34, way.equals(AutomationJobs.NO) ? before.y() + before.h() + 8
                            : before.y() + (before.h() - made.h()) / 2);
                }
            }
        });
    }

    private static boolean leads(final Shape shape) {
        return !shape.type().equals(AutomationJobs.NOTE) && !shape.type().equals(AutomationJobs.HEADING);
    }

    /* The line that would go out of a shape next: a question's yes, then its no; anything else's one way on. */
    private String nextWay(final Shape from) {
        final List<String> out = this.drawing().lines().stream().filter(one -> one.from() == from.id())
                .map(Line::kind).toList();
        if (from.type().equals(AutomationJobs.IF)) {
            return !out.contains(AutomationJobs.YES) ? AutomationJobs.YES : !out.contains(AutomationJobs.NO)
                    ? AutomationJobs.NO : "";
        }
        return from.type().equals(AutomationJobs.WHEN) || out.isEmpty() ? AutomationJobs.THEN : "";
    }

    private void join() {
        this.link(AutomationJobs.THEN);
    }

    @Override
    void linked(final String kind, final Shape from, final Shape to) {
        final String way = leads(from) && leads(to) && !to.type().equals(AutomationJobs.WHEN) ? this.nextWay(from)
                : "";
        if (!way.isEmpty()) {
            this.change(() -> this.drawing().join(new Line(from.id(), to.id(), way, "")));
        }
    }

    @Override
    List<ContextMenu.Item> itemsOf(final Shape shape) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final Line line : this.drawing().lines()) {
            if (line.from() == shape.id()) {
                final Shape to = this.drawing().shape(line.to());
                out.add(new ContextMenu.Item(PagePen.say(ParadoxTexts.DELETE) + ": " + (to == null ? ""
                        : this.head(to)), true, () -> this.change(() -> this.drawing().part(line))));
            }
        }
        return out;
    }

    private void send() {
        final List<Job> all = this.read.jobs();
        if (all.isEmpty()) {
            this.app().tell(this.says());
            return;
        }
        this.send(all, 0);
    }

    private void send(final List<Job> all, final int next) {
        if (next >= all.size()) {
            this.app().tell(PagePen.say(ParadoxAutomationTexts.SENT.of(all.size())));
            return;
        }
        this.app().session().aside(all.get(next).written(), reply -> {
            if (reply.ok()) {
                this.send(all, next + 1);
            } else {
                this.app().refuse(reply.said());
            }
        });
    }

    private void saveScript() {
        this.app().files().saveAs(ParadoxTableTexts.SCRIPT_TITLE, ParadoxTableTexts.SCRIPTS, DbSheet.EXTENSION,
                ParadoxApp.plain(this.title()) + "." + DbSheet.EXTENSION, this.listed(), path -> { });
    }

    @Override
    void arranged() {
        this.change(() -> {
            int y = 32;
            for (final Shape when : this.drawing().of(AutomationJobs.WHEN)) {
                y = this.lay(when, 8, y, new HashSet<>()) + 14;
            }
        });
    }

    /* Each shape after the one before it, a question's no under its yes; gives where the last one's foot is. */
    private int lay(final Shape shape, final int x, final int y, final Set<Integer> done) {
        if (!done.add(shape.id())) {
            return y;
        }
        shape.move(x, y + (shape.type().equals(AutomationJobs.IF) ? 0 : (ASK_H - BOX_H) / 2));
        int foot = y;
        for (final Line line : this.drawing().lines()) {
            final Shape next = line.from() == shape.id() ? this.drawing().shape(line.to()) : null;
            if (next != null) {
                foot = this.lay(next, x + shape.w() + 34, foot, done);
            }
        }
        return Math.max(foot, y + ASK_H);
    }

    @Override
    String says() {
        if (!this.read.troubles().isEmpty()) {
            return PagePen.say(switch (this.read.troubles().getFirst().kind()) {
                case UNFINISHED -> ParadoxAutomationTexts.UNFINISHED;
                case LEADS_NOWHERE -> ParadoxAutomationTexts.LEADS_NOWHERE;
                case NEVER_REACHED -> ParadoxAutomationTexts.NEVER_REACHED;
                case ONE_OR_THE_OTHER -> ParadoxAutomationTexts.ONE_OR_OTHER;
            });
        }
        return PagePen.say(this.trying ? ParadoxAutomationTexts.TRIED : ParadoxAutomationTexts.READY);
    }

    @Override
    boolean troubled() {
        return this.read.troubles().stream().map(Trouble::kind).anyMatch(one -> one != null);
    }

    @Override
    String unit() {
        return PagePen.say(ParadoxAutomationTexts.JOBS.of(this.read.jobs().size()));
    }

    @Override
    List<ContextMenu.Item> planItems() {
        return List.of(ParadoxApp.item(ParadoxAutomationTexts.HEADING, "", true, () -> this.change(() ->
                        this.draw(AutomationJobs.HEADING, 60, 12).say(AutomationJobs.WORDS,
                                PagePen.say(ParadoxAutomationTexts.HEADING)))),
                ParadoxApp.item(ParadoxAutomationTexts.LINK_THEM, "", true, this::join));
    }

    @Override
    List<ContextMenu.Item> serverItems() {
        return List.of(ParadoxApp.item(ParadoxTableTexts.SAVE_AS_IQL, "", true, this::saveScript),
                ParadoxApp.item(ParadoxTexts.SEND, "", !this.read.jobs().isEmpty(), this::send));
    }

    @Override
    String listed() {
        final StringBuilder out = new StringBuilder();
        this.read.jobs().forEach(one -> out.append(one.written()).append(";\n"));
        return out.toString();
    }
}
