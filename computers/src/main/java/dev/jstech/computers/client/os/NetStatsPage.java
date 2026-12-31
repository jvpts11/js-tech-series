/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.NetworkStatistics;
import dev.jstech.computers.operation.payload.NetworkManagerPayload;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.OperationPalette;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The figures of the network's Operations over the last hour, day or 7 days: how many of each kind and when, what was
 * asked for most, how much of the orchestration was used and how they ended.
 */
final class NetStatsPage implements INetPage {

    private final NetManagerModel model;
    private int hours = NetworkStatistics.DAY;
    private int scroll;
    private int over;

    private static final int CHART_H = 118;
    private static final int LEAST_FOOT_H = 126;
    private static final int TOP = 25;
    private static final int NOTCH = 18;
    private static final int ASKED_H = 20;
    /* The kinds a bar is split among; what is left of it is told as others. */
    private static final int MOST_KINDS = 5;

    NetStatsPage(final NetManagerModel model) {
        this.model = model;
    }

    /** The hours it looks back over: 1, 24 or 168. */
    int hours() {
        return this.hours;
    }

    @Override
    public void shares(final SharedFields fields, final String page) {
        fields.number(page + "hours", () -> this.hours, told -> {
            for (final Period each : Period.values()) {
                if (each.hours == told) {
                    this.hours = told;
                }
            }
        })
                .number(page + "scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public boolean scrolled(final int notches) {
        this.scroll = Math.max(0, Math.min(this.over, this.scroll - notches * NOTCH));
        return this.over > 0;
    }

    @Override
    public void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        final int foot = Math.max(LEAST_FOOT_H, h - TOP - CHART_H - 6 - 8);
        final int whole = TOP + CHART_H + 6 + foot + 8;
        this.over = Math.max(0, whole - h);
        this.scroll = Math.min(this.scroll, this.over);
        int at = y - this.scroll;
        int chip = x + 8;
        for (final Period period : Period.values()) {
            chip = pen.chip("stats." + period.id, chip, at + 6, PagePen.say(period.title), this.hours == period.hours,
                    () -> this.hours = period.hours);
        }
        at += TOP;
        this.chart(pen, x + 8, at, w - 16);
        at += CHART_H + 6;
        final int half = (w - 22) / 2;
        this.asked(pen, x + 8, at, half, foot);
        this.ended(pen, x + 14 + half, at, half, foot);
        pen.scrolled(x + w - 4, y, h, this.scroll, whole, h, to -> this.scroll = to);
    }

    /* How many settled in each part of the period, the kinds one upon another. */
    private void chart(final PagePen pen, final int x, final int y, final int w) {
        pen.card(x, y, w, CHART_H);
        pen.strong(PagePen.say(this.hours == NetworkStatistics.DAY ? NetManagerTexts.EACH_HOUR
                : NetManagerTexts.BY_KIND), x + 6, y + 5, pen.ink());
        final List<Kind> kinds = this.kinds();
        if (kinds.isEmpty()) {
            pen.small(PagePen.say(NetManagerTexts.NOTHING_COUNTED), x + 6, y + 20, pen.dim());
            return;
        }
        int legend = x + w - 6;
        for (int i = kinds.size() - 1; i >= 0; i--) {
            legend -= pen.smallW(kinds.get(i).name());
            if (legend < x + 130) {
                break;
            }
            pen.small(kinds.get(i).name(), legend, y + 5, pen.dim());
            pen.fill(legend - 8, y + 6, 5, 5, kinds.get(i).colour());
            legend -= 16;
        }
        final int parts = kinds.getFirst().counts().length;
        int most = 1;
        for (int i = 0; i < parts; i++) {
            int sum = 0;
            for (final Kind kind : kinds) {
                sum += kind.counts()[i];
            }
            most = Math.max(most, sum);
        }
        final int top = Math.max(3, (most + 2) / 3 * 3);
        final int gx = x + 28;
        final int gy = y + 19;
        final int gw = w - 36;
        final int gh = 82;
        for (int i = 0; i <= 3; i++) {
            pen.fill(gx, gy + i * gh / 3, gw, 1, pen.line());
            pen.smallTo(NetOverviewPage.number(top * (3 - i) / 3), gx - 3, gy + i * gh / 3 - 3, pen.dim());
        }
        for (int i = 0; i < parts; i++) {
            final int from = gx + gw * i / parts + 1;
            final int to = Math.max(from + 1, gx + gw * (i + 1) / parts - 1);
            int foot = gy + gh;
            for (final Kind kind : kinds) {
                final int high = kind.counts()[i] == 0 ? 0 : Math.max(1, kind.counts()[i] * gh / top);
                pen.fill(from, foot - high, to - from, high, kind.colour());
                foot -= high;
            }
            if (this.hours == NetworkStatistics.DAY && i % 4 == 0) {
                final long then = NetManagerModel.dayTime()
                        - (parts - 1L - i) * NetworkStatistics.TICKS_PER_HOUR;
                // Nothing is said under an hour before the world began.
                if (then >= 0L) {
                    pen.small(String.format(Locale.ROOT, "%s:00", NetManagerModel.clock(then).substring(0, 2)), from,
                            gy + gh + 4, pen.dim());
                }
            }
        }
        if (this.hours != NetworkStatistics.DAY) {
            pen.smallTo(PagePen.say(NetManagerTexts.NOW), gx + gw, gy + gh + 4, pen.dim());
        }
    }

    /* The kinds with the most Operations in the period, the rest together. */
    private List<Kind> kinds() {
        final NetworkManagerPayload network = this.model.network();
        if (network == null) {
            return List.of();
        }
        final List<Kind> all = new ArrayList<>();
        for (final NetworkManagerPayload.TypeCounts counts : network.statistics().counts()) {
            final int[] parts = this.hours == NetworkStatistics.HOUR ? counts.hour()
                    : this.hours == NetworkStatistics.DAY ? counts.day() : counts.week();
            if (parts.length > 0) {
                all.add(new Kind(OperationPalette.labelFor(counts.type()), parts,
                        OperationPalette.colorFor(counts.type())));
            }
        }
        all.sort(Comparator.comparingInt((Kind kind) -> Arrays.stream(kind.counts()).sum()).reversed());
        if (all.size() <= MOST_KINDS) {
            return all;
        }
        final List<Kind> out = new ArrayList<>(all.subList(0, MOST_KINDS - 1));
        final int[] rest = new int[all.getFirst().counts().length];
        for (final Kind kind : all.subList(MOST_KINDS - 1, all.size())) {
            for (int i = 0; i < rest.length; i++) {
                rest[i] += kind.counts()[i];
            }
        }
        out.add(new Kind(PagePen.say(NetManagerTexts.OTHERS), rest, NetManagerPalette.get().ethernet()));
        return out;
    }

    /* What moved the most in the period, by the Operations the log still holds. */
    private void asked(final PagePen pen, final int x, final int y, final int w, final int h) {
        pen.card(x, y, w, h);
        pen.strong(PagePen.say(NetManagerTexts.MOST_ASKED), x + 6, y + 5, pen.ink());
        final long since = NetManagerModel.gameTime() - this.hours * NetworkStatistics.TICKS_PER_HOUR;
        final Map<StorageKey, Long> moved = new HashMap<>();
        for (final OperationRecord one : this.model.logged()) {
            if (one.settledAt() >= since && one.moved() > 0L && !one.ofAnotherMod()) {
                moved.merge(one.key(), one.moved(), Long::sum);
            }
        }
        final List<Map.Entry<StorageKey, Long>> most = moved.entrySet().stream()
                .sorted(Map.Entry.<StorageKey, Long>comparingByValue().reversed()).toList();
        if (most.isEmpty()) {
            pen.wrap(PagePen.say(NetManagerTexts.NOTHING_COUNTED), x + 6, y + 20, w - 12, pen.dim());
            return;
        }
        final long top = most.getFirst().getValue();
        for (int i = 0; i < Math.min(most.size(), (h - 18) / ASKED_H); i++) {
            final int at = y + 18 + i * ASKED_H;
            final Map.Entry<StorageKey, Long> one = most.get(i);
            final String count = NetOverviewPage.number(one.getValue());
            DesktopItems.data(pen.graphics(), pen.font(), one.getKey(), x + 6, at, null);
            pen.small(pen.cut(one.getKey().displayName().getString(), w - 38 - pen.smallW(count)), x + 26, at + 1,
                    pen.ink());
            pen.smallTo(count, x + w - 6, at + 1, pen.dim());
            pen.bar(x + 26, at + 10, w - 32, 4, (int) Math.max(1L, one.getValue() * 100L / top),
                    NetManagerPalette.get().items());
        }
    }

    /* The orchestration over the last 2 hours, and how the period's Operations ended. */
    private void ended(final PagePen pen, final int x, final int y, final int w, final int h) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        pen.card(x, y, w, h);
        pen.strong(PagePen.say(NetManagerTexts.ORCHESTRATION_USED), x + 6, y + 5, pen.ink());
        final NetworkManagerPayload network = this.model.network();
        if (network == null) {
            return;
        }
        final NetworkManagerPayload.Statistics statistics = network.statistics();
        final int[] graph = new int[statistics.graph().length];
        for (int i = 0; i < graph.length; i++) {
            graph[i] = statistics.graph()[i];
        }
        final int graphH = Math.max(30, h - 90);
        for (int i = 1; i < 4; i++) {
            pen.fill(x + 1, y + 17 + i * graphH / 4, w - 2, 1, PagePen.mix(pen.line(), pen.page(), 0.4));
        }
        pen.area(x + 1, y + 17, w - 2, graphH, graph, 100, c.orchestration());
        long count = 0L;
        long failed = 0L;
        long waited = 0L;
        long ran = 0L;
        for (final NetworkManagerPayload.TypeStat stat : statistics.of(this.hours)) {
            count += stat.count();
            failed += stat.failed();
            waited += (long) stat.averageWait() * stat.count();
            ran += (long) stat.averageRun() * stat.count();
        }
        int at = y + 17 + graphH + 6;
        at = fact(pen, x, at, w, NetManagerTexts.FINISHED, NetOverviewPage.number(count - failed), c.good());
        at = fact(pen, x, at, w, NetManagerTexts.FELL_SHORT, NetOverviewPage.number(failed),
                failed > 0L ? c.bad() : pen.ink());
        at = fact(pen, x, at, w, NetManagerTexts.AVERAGE_WAIT, NetManagerModel.seconds(count == 0L ? 0.0
                : (double) waited / count), pen.ink());
        at = fact(pen, x, at, w, NetManagerTexts.AVERAGE_RUN, NetManagerModel.seconds(count == 0L ? 0.0
                : (double) ran / count), pen.ink());
        if (statistics.peakToday() > 0) {
            final long then = NetManagerModel.dayTime() - (NetManagerModel.gameTime() - statistics.peakAt());
            pen.smallTo(pen.cut(PagePen.say(NetManagerTexts.PEAK_AT.with(statistics.peakToday(),
                    NetManagerModel.clock(Math.max(0L, then)))), w - 12), x + w - 6, at, pen.dim());
        }
    }

    private static int fact(final PagePen pen, final int x, final int y, final int w, final TextKey name,
                            final String value, final int colour) {
        pen.small(pen.cut(PagePen.say(name), w - 18 - pen.smallW(value)), x + 6, y, pen.dim());
        pen.smallTo(value, x + w - 6, y, colour);
        return y + 12;
    }

    private enum Period {

        HOUR("hour", NetworkStatistics.HOUR, NetManagerTexts.LAST_HOUR),
        DAY("day", NetworkStatistics.DAY, NetManagerTexts.LAST_DAY),
        WEEK("week", NetworkStatistics.WEEK, NetManagerTexts.LAST_WEEK);

        private final String id;
        private final int hours;
        private final TextKey title;

        Period(final String id, final int hours, final TextKey title) {
            this.id = id;
            this.hours = hours;
            this.title = title;
        }
    }

    private record Kind(String name, int[] counts, int colour) {
    }
}
