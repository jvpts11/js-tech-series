/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import dev.jstech.computers.operation.payload.NetworkPulsePayload.Issue;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.OperationPalette;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * The Network Manager's first page: whether the network is well, what wants a hand and where to give it, what crossed
 * it over the last hour, what runs now and which machines work hardest.
 */
final class NetOverviewPage implements INetPage {

    private final NetManagerModel model;
    private final INetManager manager;
    private int scroll;
    private int over;

    private static final int BANNER_H = 33;
    private static final int PAD = 10;
    private static final int GAP = 6;
    private static final int FIGURE_H = 54;
    private static final int LEAST_MIDDLE_H = 76;
    private static final int MOST_MIDDLE_H = 130;
    private static final int LEAST_FOOT_H = 71;
    private static final int ISSUE_H = 26;
    private static final int RUN_H = 23;
    private static final int BUSY_H = 18;
    private static final int NOTCH = 18;
    /* A machine in this many down is a network that wants a hand, and servers this full. */
    private static final int ONE_IN = 4;
    private static final String[] TICK = {"........X", ".......XX", "X.....XX.", "XX...XX..", ".XX.XX...", "..XXX....",
        "...X....."};
    private static final String[] BANG = {"..XX..", "..XX..", "..XX..", "..XX..", "......", "..XX..", "..XX.."};

    NetOverviewPage(final NetManagerModel model, final INetManager manager) {
        this.model = model;
        this.manager = manager;
    }

    @Override
    public void shares(final SharedFields fields, final String page) {
        fields.number(page + "scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public boolean scrolled(final int notches) {
        this.scroll = Math.max(0, Math.min(this.over, this.scroll - notches * NOTCH));
        return this.over > 0;
    }

    @Override
    public void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        // What the band and the figures leave is shared by the two rows under them, down to what each can be read at.
        final int free = h - BANNER_H - FIGURE_H - 4 * 8;
        final int middle = Math.clamp(free * 52L / 100, LEAST_MIDDLE_H, MOST_MIDDLE_H);
        final int foot = Math.max(LEAST_FOOT_H, free - middle);
        final int whole = BANNER_H + FIGURE_H + 4 * 8 + middle + foot;
        this.over = Math.max(0, whole - h);
        this.scroll = Math.min(this.scroll, this.over);
        int at = y - this.scroll;
        this.banner(pen, x, at, w);
        at += BANNER_H + 8;
        this.figures(pen, x + PAD, at, w - 2 * PAD);
        at += FIGURE_H + 8;
        final int left = (w - 2 * PAD - GAP) * 63 / 100;
        final int right = w - 2 * PAD - GAP - left;
        this.traffic(pen, x + PAD, at, left, middle);
        this.issues(pen, x + PAD + left + GAP, at, right, middle);
        at += middle + 8;
        this.running(pen, x + PAD, at, left, foot);
        this.busiest(pen, x + PAD + left + GAP, at, right, foot);
        pen.scrolled(x + w - 4, y, h, this.scroll, whole, h, to -> this.scroll = to);
    }

    /* Whether the network is well, in a band across the top. */
    private void banner(final PagePen pen, final int x, final int y, final int w) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        final int machines = this.model.machines().size();
        final int down = this.model.down();
        final boolean well = down * ONE_IN < Math.max(1, machines)
                && this.model.issues().stream().noneMatch(issue -> issue.kind() == Issue.STORAGE_FULL);
        final int tone = well ? c.good() : c.warn();
        pen.fill(x, y, w, BANNER_H, PagePen.mix(tone, pen.page(), 0.86));
        pen.fill(x, y + BANNER_H - 1, w, 1, PagePen.mix(tone, pen.page(), 0.55));
        pen.fill(x + PAD, y + 8, 17, 17, tone);
        pen.glyph(well ? TICK : BANG, x + PAD + (well ? 4 : 6), y + 13 - (well ? 0 : 1), c.cardInk());
        final String name = this.model.networkName();
        pen.title(PagePen.say((well ? NetManagerTexts.WELL : NetManagerTexts.WANTS_A_HAND).with(name)), x + PAD + 24,
                y + 7, pen.ink());
        final Text count = down == 0 ? NetManagerTexts.ALL_UP.of(machines)
                : NetManagerTexts.SOME_DOWN.of(down, down, machines);
        final int issues = this.model.issues().size();
        final Text look = issues == 0 ? NetManagerTexts.NOTHING_TO_LOOK_AT.text()
                : NetManagerTexts.TO_LOOK_AT_COUNT.of(issues);
        pen.small(pen.cut(PagePen.say(NetManagerTexts.SENTENCES.with(count, look)), w - PAD * 3 - 80), x + PAD + 24,
                y + 19, pen.dim());
        pen.button("rename", x + w - 60, y + 10, 50, PagePen.say(NetManagerTexts.RENAME), false,
                this.manager::rename);
    }

    /* Four figures, each with what it did over the last hour. */
    private void figures(final PagePen pen, final int x, final int y, final int w) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        final NetworkPulsePayload.Overview now = this.model.overview();
        final int each = (w - 3 * GAP) / 4;
        this.figure(pen, x, y, each, NetManagerTexts.ORCHESTRATION,
                PagePen.say(NetManagerTexts.PERCENT.with(last(now.orchestration()))), now.orchestration(), 100,
                c.orchestration());
        final int storageX = x + each + GAP;
        final long total = Math.max(1L, now.storageTotal());
        this.figure(pen, storageX, y, each, NetManagerTexts.STORAGE,
                PagePen.say(NetManagerTexts.PERCENT.with(now.storageUsed() * 100L / total)), new int[0], 1, 0);
        // The room taken, by what takes it: items, then fluids and gases, then the rest.
        pen.fill(storageX + 6, y + 39, each - 12, 7, pen.line());
        int from = storageX + 6;
        final long[] parts = {now.items(), now.fluids(), Math.max(0L, now.storageUsed() - now.items() - now.fluids())};
        final int[] shades = {c.files(), c.storageSecond(), c.storageThird()};
        for (int i = 0; i < parts.length; i++) {
            final int wide = (int) Math.min(storageX + each - 6 - from, (each - 12) * parts[i] / total);
            pen.fill(from, y + 39, wide, 7, shades[i]);
            from += wide;
        }
        final int[] traffic = this.together(now);
        this.figure(pen, x + 2 * (each + GAP), y, each, NetManagerTexts.TRAFFIC,
                PagePen.say(NetManagerTexts.PER_TICK.with(number(last(traffic)))), traffic, highest(traffic),
                c.traffic());
        this.figure(pen, x + 3 * (each + GAP), y, each, NetManagerTexts.POWER,
                NetManagerModel.watts(last(now.watts())), now.watts(),
                highest(now.watts()), c.power());
    }

    private void figure(final PagePen pen, final int x, final int y, final int w, final TextKey title,
                        final String value, final int[] history, final int top, final int colour) {
        pen.card(x, y, w, FIGURE_H);
        pen.small(pen.cut(PagePen.say(title), w - 10), x + 6, y + 5, pen.dim());
        if (pen.headlineW(value) <= w - 10) {
            pen.headline(value, x + 6, y + 15, pen.ink());
        } else {
            pen.title(value, x + 6, y + 18, pen.ink());
        }
        pen.area(x + 1, y + 33, w - 2, 20, history, top, colour);
    }

    /* What crossed over the last hour, by the sort of work it was for, one upon another. */
    private void traffic(final PagePen pen, final int x, final int y, final int w, final int h) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        pen.card(x, y, w, h);
        pen.strong(PagePen.say(NetManagerTexts.TRAFFIC_HOUR), x + 6, y + 5, pen.ink());
        final TextKey[] names = {NetManagerTexts.FILES, NetManagerTexts.CRAFTING, NetManagerTexts.ITEMS};
        final int[] colours = {c.files(), c.crafts(), c.items()};
        int legend = x + w - 6;
        final int titleEnd = x + 6 + pen.strongW(PagePen.say(NetManagerTexts.TRAFFIC_HOUR)) + 6;
        for (int i = 0; i < names.length; i++) {
            final String name = PagePen.say(names[i]);
            legend -= pen.smallW(name);
            if (legend - 8 < titleEnd) {
                break;
            }
            pen.small(name, legend, y + 5, pen.dim());
            pen.fill(legend - 8, y + 6, 5, 5, colours[i]);
            legend -= 15;
        }
        final NetworkPulsePayload.Overview now = this.model.overview();
        final int[][] series = {now.fileFlow(), now.craftFlow(), now.itemFlow()};
        final int top = rounded(highest(this.together(now)));
        final int gx = x + 28;
        final int gy = y + 18;
        final int gw = w - 34;
        final int gh = h - 34;
        for (int i = 0; i <= 2; i++) {
            pen.fill(gx, gy + i * gh / 2, gw, 1, pen.line());
            pen.smallTo(number(top * (2 - i) / 2), gx - 3, gy + i * gh / 2 - 3, pen.dim());
        }
        for (int i = 0; i < gw; i++) {
            int under = 0;
            for (int s = 0; s < series.length; s++) {
                final int[] values = series[s];
                if (values.length == 0) {
                    continue;
                }
                final int value = values[Math.min(values.length - 1, i * values.length / gw)];
                final int foot = under * gh / top;
                under += value;
                final int head = Math.min(gh, under * gh / top);
                if (head > foot) {
                    pen.fill(gx + i, gy + gh - head, 1, head - foot, PagePen.mix(colours[s], pen.page(), 0.35));
                    pen.fill(gx + i, gy + gh - head, 1, 1, colours[s]);
                }
            }
        }
        pen.small(PagePen.say(NetManagerTexts.HOUR_AGO), gx, gy + gh + 5, pen.dim());
        pen.smallTo(PagePen.say(NetManagerTexts.NOW), gx + gw, gy + gh + 5, pen.dim());
    }

    /* What wants a hand, the worst first, each with the way to it. */
    private void issues(final PagePen pen, final int x, final int y, final int w, final int h) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        pen.card(x, y, w, h);
        pen.strong(PagePen.say(NetManagerTexts.TO_LOOK_AT), x + 6, y + 5, pen.ink());
        final List<Issue> issues = this.model.issues();
        if (issues.isEmpty()) {
            pen.wrap(PagePen.say(NetManagerTexts.ALL_IS_WELL), x + 6, y + 20, w - 12, pen.dim());
            return;
        }
        // Each keeps its own room where three have some, and they lie closer where not.
        final int step = h >= 3 * ISSUE_H + 17 ? ISSUE_H : ISSUE_H - 4;
        for (int i = 0; i < Math.min((h - 17) / step, issues.size()); i++) {
            final Issue issue = issues.get(i);
            final int at = y + 17 + i * step;
            final int tone = issue.kind() <= Issue.NO_LINK ? c.bad() : issue.kind() == Issue.CERTIFICATE
                    ? pen.accent() : c.warn();
            pen.fill(x + 6, at + 1, 2, 18, tone);
            pen.small(pen.cut(PagePen.say(titleOf(issue)), w - 20), x + 12, at + 1, pen.ink());
            final String act = PagePen.say(actOf(issue));
            final int actW = pen.smallW(act);
            pen.small(pen.cut(PagePen.say(underOf(issue)), w - 26 - actW), x + 12, at + 10, pen.dim());
            pen.smallTo(act, x + w - 6, at + 10, pen.accent());
            pen.spot("issue." + i, x + 4, at, w - 8, ISSUE_H - 4, () -> this.handle(issue));
        }
    }

    private void handle(final Issue issue) {
        switch (issue.kind()) {
            case Issue.STORAGE_FULL -> this.manager.go(NetPage.HARDWARE);
            case Issue.CERTIFICATE -> this.manager.showCertificates();
            default -> {
                this.model.pick(issue.node());
                this.manager.go(NetPage.DEVICES);
            }
        }
    }

    private static Text titleOf(final Issue issue) {
        return switch (issue.kind()) {
            case Issue.SUPPLY_FAILED -> NetManagerTexts.HAS_NO_POWER.with(issue.name());
            case Issue.NO_LINK -> NetManagerTexts.HAS_NO_LINK.with(issue.name());
            case Issue.NO_SYSTEM -> NetManagerTexts.HAS_NO_SYSTEM.with(issue.name());
            case Issue.SAME_NAME -> NetManagerTexts.SHARES_NAME.with(issue.name());
            case Issue.STORAGE_FULL -> NetManagerTexts.STORAGE_IS_FULL.with(issue.value());
            case Issue.BUSY -> NetManagerTexts.IS_BUSY.with(issue.name(), issue.value());
            case Issue.CERTIFICATE -> NetManagerTexts.CERTIFICATE_OF.with(issue.name());
            default -> NetManagerTexts.IS_DOWN.with(issue.name());
        };
    }

    private static Text underOf(final Issue issue) {
        return switch (issue.kind()) {
            case Issue.SUPPLY_FAILED -> NetManagerTexts.PUT_ANOTHER_SUPPLY.text();
            case Issue.NO_SYSTEM -> NetManagerTexts.INSTALL_A_SYSTEM.text();
            case Issue.SAME_NAME -> NetManagerTexts.NAMES_ANSWER_ONE.text();
            case Issue.STORAGE_FULL -> NetManagerTexts.ROOM_RUNS_OUT.text();
            case Issue.BUSY -> NetManagerTexts.FOR_MINUTES.of(Math.max(1L,
                    issue.since() * 60L / GameCalendar.HOUR_TICKS));
            case Issue.CERTIFICATE -> issue.value() <= 0 ? NetManagerTexts.RAN_OUT.text()
                    : NetManagerTexts.RUNS_OUT_IN.of(issue.value());
            default -> issue.since() == NetworkPulsePayload.NEVER ? NetManagerTexts.SINCE_BEFORE.text()
                    : NetManagerTexts.SINCE.with(NetManagerTexts.DAY_AT.with(GameCalendar.day(issue.since()),
                            NetManagerModel.clock(issue.since())));
        };
    }

    private static TextKey actOf(final Issue issue) {
        return switch (issue.kind()) {
            case Issue.STORAGE_FULL -> NetManagerTexts.OPEN_HARDWARE;
            case Issue.CERTIFICATE -> NetManagerTexts.RENEW;
            default -> NetManagerTexts.SHOW_IT;
        };
    }

    /* The first Operations in flight and how far along each is. */
    private void running(final PagePen pen, final int x, final int y, final int w, final int h) {
        pen.card(x, y, w, h);
        pen.strong(PagePen.say(NetManagerTexts.RUNNING_NOW), x + 6, y + 5, pen.ink());
        final List<OperationRecord> running = this.model.running();
        if (running.isEmpty()) {
            pen.small(PagePen.say(NetManagerTexts.NOTHING_RUNS), x + 6, y + 20, pen.dim());
            return;
        }
        final String all = PagePen.say(NetManagerTexts.ALL_OPERATIONS.of(running.size()));
        pen.smallTo(all, x + w - 6, y + 5, pen.accent());
        pen.spot("all_operations", x + w - 8 - pen.smallW(all), y + 3, pen.smallW(all) + 4, 11,
                () -> this.manager.go(NetPage.OPERATIONS));
        final int barX = x + w * 55 / 100;
        final int barW = x + w - 34 - barX;
        for (int i = 0; i < Math.min(running.size(), (h - 18) / RUN_H); i++) {
            final OperationRecord operation = running.get(i);
            final int at = y + 18 + i * RUN_H;
            final int percent = NetManagerModel.percent(operation);
            pen.small(pen.cut(OperationPalette.labelFor(operation.type()) + " " + number(operation.requested()) + " "
                    + operation.name().getString(), barX - x - 10), x + 6, at, pen.ink());
            pen.small(pen.cut(who(operation), barX - x - 10), x + 6, at + 9, pen.dim());
            pen.bar(barX, at + 4, barW, 6, percent, OperationPalette.colorFor(operation.type()));
            pen.smallTo(PagePen.say(NetManagerTexts.PERCENT.with(percent)), x + w - 6, at + 3, pen.ink());
            pen.spot("running." + i, x + 2, at - 1, w - 4, RUN_H - 2, () -> this.manager.detail(operation));
        }
    }

    private static String who(final OperationRecord operation) {
        final String by = operation.by();
        final String on = operation.machine();
        return by.isEmpty() ? on : on.isEmpty() || on.equals(by) ? PagePen.say(NetManagerTexts.BY.with(by))
                : PagePen.say(NetManagerTexts.BY_ON.with(by, on));
    }

    /* The machines whose processors work hardest. */
    private void busiest(final PagePen pen, final int x, final int y, final int w, final int h) {
        pen.card(x, y, w, h);
        pen.strong(PagePen.say(NetManagerTexts.BUSIEST), x + 6, y + 5, pen.ink());
        final List<NetManagerModel.Machine> busiest = this.model.machines().stream()
                .filter(machine -> machine.up() && machine.cpu() >= 0)
                .sorted(Comparator.comparingInt(NetManagerModel.Machine::cpu).reversed()).toList();
        final int nameW = Math.max(36, w * 26 / 100);
        for (int i = 0; i < Math.min(busiest.size(), (h - 16) / BUSY_H); i++) {
            final NetManagerModel.Machine machine = busiest.get(i);
            final int at = y + 16 + i * BUSY_H;
            MachinePictures.draw(pen.graphics(), x + 6, at, machine.node().kind(), machine.era(), pen.skin());
            pen.small(pen.cut(machine.hostname().isEmpty() ? machine.name() : machine.hostname(), nameW), x + 26,
                    at + 5, pen.ink());
            pen.load(x + 30 + nameW, at + 6, w - 60 - nameW, machine.cpu());
            pen.smallTo(PagePen.say(NetManagerTexts.PERCENT.with(machine.cpu())), x + w - 6, at + 5, pen.dim());
            pen.spot("busiest." + i, x + 2, at, w - 4, BUSY_H - 1, () -> {
                this.model.pick(machine.id());
                this.manager.go(NetPage.DEVICES);
            });
        }
    }

    /* What crossed of every sort, second by second. */
    private int[] together(final NetworkPulsePayload.Overview now) {
        final int[] out = new int[now.itemFlow().length];
        for (int i = 0; i < out.length; i++) {
            out[i] = now.itemFlow()[i] + at(now.craftFlow(), i) + at(now.fileFlow(), i);
        }
        return out;
    }

    private static int at(final int[] values, final int index) {
        return index < values.length ? values[index] : 0;
    }

    private static int last(final int[] values) {
        return values.length == 0 ? 0 : values[values.length - 1];
    }

    private static int highest(final int[] values) {
        return Math.max(1, Arrays.stream(values).max().orElse(1));
    }

    /* A round number a graph's top can stand for: 1, 2, 4, 8 or ten times as much, and so on. */
    private static int rounded(final int value) {
        int step = 2;
        while (step < value && step < Integer.MAX_VALUE / 10) {
            for (final int times : new int[] {2, 4, 5}) {
                if (step * times >= value) {
                    return step * times;
                }
            }
            step *= 10;
        }
        return step;
    }

    static String number(final long value) {
        return UnitFormatter.forCurrentLocale().compact(value);
    }
}
