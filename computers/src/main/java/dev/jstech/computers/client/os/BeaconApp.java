/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.BeaconPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Beacon's dashboard of the network (computers/docs/design/programs.md): the machines that answer, the alerts firing,
 * the items stored and the power drawn, each with its line over the scrapes; the three busiest machines' processors and
 * the network's traffic; every machine as a square, the storage used as a ring, and the alerts. Beacon scrapes every
 * fifteen seconds while the dashboard is open.
 */
@PaletteHolder
@TextHolder
public final class BeaconApp implements IDesktopApp {

    private final IHostAddress host;
    private final Deque<Integer> upHistory = new ArrayDeque<>();
    private final Deque<Integer> alertHistory = new ArrayDeque<>();
    private final Deque<Long> itemHistory = new ArrayDeque<>();
    private final Deque<Integer> wattHistory = new ArrayDeque<>();
    private final Deque<Integer> inHistory = new ArrayDeque<>();
    private final Deque<Integer> outHistory = new ArrayDeque<>();
    private final Map<String, Deque<Integer>> cpuHistory = new HashMap<>();
    private BeaconPayload last;
    private long askedAt = Long.MIN_VALUE / 2;

    private static final Set<BeaconApp> OPEN = new HashSet<>();
    private static final int HISTORY = 40;
    private static final long ASK_EVERY = 300L;
    private static final int HEAD_H = 16;
    private static final int GAP = 4;
    /** Beacon's colours: the dark ground, its panels and lines, and the series. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/beacon",
            new Colours(0xFF111217, 0xFF181B1F, 0xFF2C3036, 0xFFD8D9DA, 0xFF8E8E8E, 0xFF73BF69, 0xFFF2495C,
                    0xFF5794F2, 0xFFFADE2A, 0xFFFF9830));

    private static final TextKey TITLE = TextKey.of("jsc.beacon.title", "Beacon");
    private static final TextKey CRUMB = TextKey.of("jsc.beacon.crumb", "Dashboards / Network");
    private static final TextKey RANGE = TextKey.of("jsc.beacon.range", "Last 6 hours");
    private static final TextKey EVERY = TextKey.of("jsc.beacon.every", "every 15 s");
    private static final TextKey MACHINES_UP = TextKey.of("jsc.beacon.machines_up", "Machines up");
    private static final TextKey ALERTS = TextKey.of("jsc.beacon.alerts", "Alerts");
    private static final TextKey ITEMS = TextKey.of("jsc.beacon.items", "Items stored");
    private static final TextKey POWER = TextKey.of("jsc.beacon.power", "Power drawn");
    private static final TextKey CPU = TextKey.of("jsc.beacon.cpu", "CPU by machine");
    private static final TextKey TRAFFIC = TextKey.of("jsc.beacon.traffic", "Network traffic");
    private static final TextKey IN = TextKey.of("jsc.beacon.in", "in %s");
    private static final TextKey OUT = TextKey.of("jsc.beacon.out", "out %s");
    private static final TextKey EVERY_MACHINE = TextKey.of("jsc.beacon.every_machine", "Every machine");
    private static final TextKey STORAGE = TextKey.of("jsc.beacon.storage", "Storage used");
    private static final TextKey STORAGE_OF = TextKey.of("jsc.beacon.storage_of", "of %s");
    private static final TextKey FIRING = TextKey.of("jsc.beacon.firing", "Firing alerts");
    private static final TextKey DOWN = TextKey.of("jsc.beacon.down", "%s down");
    private static final TextKey HOT = TextKey.of("jsc.beacon.hot", "%s hot, %s C");
    private static final TextKey NONE = TextKey.of("jsc.beacon.none", "Nothing firing.");
    private static final TextKey SCRAPING = TextKey.of("jsc.beacon.scraping", "Scraping the network...");

    public BeaconApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
    }

    /** A scrape: each open dashboard of that machine adds it to its lines. */
    public static void accept(final BeaconPayload payload) {
        for (final BeaconApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.take(payload);
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 420;
    }

    @Override
    public int defaultHeight() {
        return 270;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        poll();
        final Colours c = PALETTE.get();
        g.fill(x, y, x + width, y + height, c.ground());
        Draw.text(g, font, GameText.resolve(CRUMB), x + 6, y + 4, c.ink());
        final String range = GameText.resolve(RANGE) + "   " + GameText.resolve(EVERY);
        Draw.text(g, font, range, x + width - 6 - font.width(range), y + 4, c.dim());
        if (last == null) {
            Draw.text(g, font, GameText.resolve(SCRAPING), x + 6, y + HEAD_H + 6, c.dim());
            return;
        }
        final int top = y + HEAD_H;
        final int cardW = (width - GAP * 5) / 4;
        final int cardH = 40;
        stat(g, font, c, x + GAP, top, cardW, cardH, GameText.resolve(MACHINES_UP), last.up() + " / " + last.total(),
                c.good(), toInts(upHistory));
        stat(g, font, c, x + GAP * 2 + cardW, top, cardW, cardH, GameText.resolve(ALERTS),
                String.valueOf(last.alerts().size()), c.bad(), toInts(alertHistory));
        stat(g, font, c, x + GAP * 3 + cardW * 2, top, cardW, cardH, GameText.resolve(ITEMS),
                compact(last.itemsStored()), c.blue(), longsToInts(itemHistory));
        stat(g, font, c, x + GAP * 4 + cardW * 3, top, cardW, cardH, GameText.resolve(POWER), power(last.watts()),
                c.yellow(), toInts(wattHistory));
        final int midY = top + cardH + GAP;
        final int midH = (height - HEAD_H - cardH - GAP * 3) / 2;
        final int halfW = (width - GAP * 3) / 2;
        renderCpu(g, font, c, x + GAP, midY, halfW, midH);
        renderTraffic(g, font, c, x + GAP * 2 + halfW, midY, halfW, midH);
        final int lowY = midY + midH + GAP;
        final int lowH = y + height - lowY - GAP;
        final int thirdW = (width - GAP * 4) / 3;
        renderGrid(g, font, c, x + GAP, lowY, thirdW, lowH);
        renderStorage(g, font, c, x + GAP * 2 + thirdW, lowY, thirdW, lowH);
        renderAlerts(g, font, c, x + GAP * 3 + thirdW * 2, lowY, thirdW, lowH);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    private void take(final BeaconPayload payload) {
        last = payload;
        push(upHistory, payload.up());
        push(alertHistory, payload.alerts().size());
        push(itemHistory, payload.itemsStored());
        push(wattHistory, payload.watts());
        push(inHistory, payload.inKbps());
        push(outHistory, payload.outKbps());
        for (final BeaconPayload.Machine m : payload.machines()) {
            push(cpuHistory.computeIfAbsent(m.name(), key -> new ArrayDeque<>()), m.cpuPercent());
        }
    }

    private void poll() {
        final Minecraft minecraft = Minecraft.getInstance();
        final long now = minecraft.level == null ? 0L : minecraft.level.getGameTime();
        if (now - askedAt >= ASK_EVERY) {
            askedAt = now;
            PacketDistributor.sendToServer(BeaconPayload.asking(host));
        }
    }

    /* The three busiest machines' processors over the scrapes, each its line and its name in the legend. */
    private void renderCpu(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                           final int w, final int h) {
        panel(g, font, c, x, y, w, h, GameText.resolve(CPU));
        final List<BeaconPayload.Machine> busiest = new ArrayList<>(last.machines());
        busiest.removeIf(m -> !m.up());
        busiest.sort((a, b) -> Integer.compare(b.cpuPercent(), a.cpuPercent()));
        final int[] series = {c.good(), c.blue(), c.yellow()};
        int lx = x + 4;
        for (int i = 0; i < Math.min(3, busiest.size()); i++) {
            final List<Integer> points = toInts(cpuHistory.getOrDefault(busiest.get(i).name(), new ArrayDeque<>()));
            chart(g, c, x + 4, y + 12, w - 8, h - 24, points, 100, series[i]);
            g.fill(lx, y + h - 8, lx + 6, y + h - 6, series[i]);
            final String name = Texts.clip(font, busiest.get(i).name(), w / 3 - 12);
            Draw.text(g, font, name, lx + 8, y + h - 10, c.dim());
            lx += font.width(name) + 16;
        }
    }

    private void renderTraffic(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                               final int w, final int h) {
        panel(g, font, c, x, y, w, h, GameText.resolve(TRAFFIC));
        int top = 1;
        for (final int v : inHistory) {
            top = Math.max(top, v);
        }
        for (final int v : outHistory) {
            top = Math.max(top, v);
        }
        chart(g, c, x + 4, y + 12, w - 8, h - 24, toInts(inHistory), top + top / 4, c.blue());
        chart(g, c, x + 4, y + 12, w - 8, h - 24, toInts(outHistory), top + top / 4, c.orange());
        g.fill(x + 4, y + h - 8, x + 10, y + h - 6, c.blue());
        final String in = GameText.resolve(IN.with(rate(last.inKbps())));
        Draw.text(g, font, in, x + 12, y + h - 10, c.dim());
        g.fill(x + 20 + font.width(in), y + h - 8, x + 26 + font.width(in), y + h - 6, c.orange());
        Draw.text(g, font, GameText.resolve(OUT.with(rate(last.outKbps()))), x + 28 + font.width(in), y + h - 10,
                c.dim());
    }

    /* Every machine as a square: green when it answers, orange when it needs a look, red when it stopped. */
    private void renderGrid(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                            final int w, final int h) {
        panel(g, font, c, x, y, w, h, GameText.resolve(EVERY_MACHINE));
        final int size = 7;
        final int perRow = Math.max(1, (w - 8) / (size + 2));
        for (int i = 0; i < last.machines().size(); i++) {
            final BeaconPayload.Machine m = last.machines().get(i);
            final int gx = x + 4 + (i % perRow) * (size + 2);
            final int gy = y + 13 + (i / perRow) * (size + 2);
            if (gy + size > y + h - 2) {
                break;
            }
            g.fill(gx, gy, gx + size, gy + size, !m.up() ? c.bad() : m.warn() ? c.orange() : c.good());
        }
    }

    private void renderStorage(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                               final int w, final int h) {
        panel(g, font, c, x, y, w, h, GameText.resolve(STORAGE));
        final int percent = last.storageTotalMb() <= 0 ? 0
                : (int) (last.storageUsedMb() * 100L / last.storageTotalMb());
        final int cx = x + w / 3;
        final int cy = y + h / 2 + 4;
        final int radius = Math.max(6, Math.min(w / 4, h / 2 - 10));
        for (int step = 0; step < 120; step++) {
            final double angle = step / 120.0 * Math.PI * 2 - Math.PI / 2;
            final int px = cx + (int) Math.round(Math.cos(angle) * radius);
            final int py = cy + (int) Math.round(Math.sin(angle) * radius);
            g.fill(px - 1, py - 1, px + 2, py + 2, step * 100 / 120 < percent ? c.orange() : c.line());
        }
        final String share = percent + "%";
        Draw.text(g, font, share, cx - font.width(share) / 2, cy - 4, c.ink());
        Draw.text(g, font, size(last.storageUsedMb()), x + w * 2 / 3 - 10, cy - 8, c.ink());
        Draw.text(g, font, GameText.resolve(STORAGE_OF.with(size(last.storageTotalMb()))), x + w * 2 / 3 - 10, cy + 2,
                c.dim());
    }

    private void renderAlerts(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                              final int w, final int h) {
        panel(g, font, c, x, y, w, h, GameText.resolve(FIRING));
        if (last.alerts().isEmpty()) {
            Draw.text(g, font, GameText.resolve(NONE), x + 4, y + 14, c.dim());
            return;
        }
        for (int i = 0; i < last.alerts().size() && y + 14 + (i + 1) * 12 < y + h; i++) {
            final BeaconPayload.Alert a = last.alerts().get(i);
            final int ry = y + 14 + i * 12;
            g.fill(x + 4, ry - 1, x + 6, ry + 9, a.down() ? c.bad() : c.orange());
            Draw.text(g, font, Texts.clip(font, GameText.resolve(a.down() ? DOWN.with(a.machine())
                    : HOT.with(a.machine(), a.celsius())), w - 14), x + 9, ry, c.ink());
        }
    }

    private static void stat(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                             final int w, final int h, final String label, final String value, final int colour,
                             final List<Integer> history) {
        g.fill(x, y, x + w, y + h, c.panel());
        Draw.text(g, font, Texts.clip(font, label, w - 6), x + 3, y + 3, c.ink());
        g.pose().pushPose();
        g.pose().translate(x + 3, y + 13, 0);
        g.pose().scale(1.5F, 1.5F, 1F);
        Draw.text(g, font, value, 0, 0, colour);
        g.pose().popPose();
        int top = 1;
        for (final int v : history) {
            top = Math.max(top, v);
        }
        for (int i = 0; i < history.size(); i++) {
            final int bar = Math.max(1, history.get(i) * 8 / top);
            final int bx = x + 3 + i * (w - 6) / HISTORY;
            g.fill(bx, y + h - 2 - bar, bx + Math.max(1, (w - 6) / HISTORY), y + h - 2, colour);
        }
    }

    private static void panel(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                              final int w, final int h, final String title) {
        g.fill(x, y, x + w, y + h, c.panel());
        Draw.text(g, font, Texts.clip(font, title, w - 6), x + 3, y + 3, c.ink());
    }

    /* A line over the scrapes, the newest at the right edge, scaled to {@code top}. */
    private static void chart(final GuiGraphics g, final Colours c, final int x, final int y, final int w,
                              final int h, final List<Integer> points, final int top, final int colour) {
        Draw.outline(g, x, y, w, h, c.line());
        if (points.size() < 2) {
            return;
        }
        final int step = Math.max(1, w / HISTORY);
        int px = x + w - (points.size() - 1) * step;
        int py = y + h - 1 - points.getFirst() * (h - 2) / Math.max(1, top);
        for (int i = 1; i < points.size(); i++) {
            final int nx = px + step;
            final int ny = y + h - 1 - points.get(i) * (h - 2) / Math.max(1, top);
            segment(g, px, py, nx, ny, colour);
            px = nx;
            py = ny;
        }
    }

    private static void segment(final GuiGraphics g, final int x0, final int y0, final int x1, final int y1,
                                final int colour) {
        final int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= steps; i++) {
            final int px = x0 + (steps == 0 ? 0 : (x1 - x0) * i / steps);
            final int py = y0 + (steps == 0 ? 0 : (y1 - y0) * i / steps);
            g.fill(px, py, px + 1, py + 1, colour);
        }
    }

    private static <T> void push(final Deque<T> line, final T value) {
        line.addLast(value);
        while (line.size() > HISTORY) {
            line.removeFirst();
        }
    }

    private static List<Integer> toInts(final Deque<Integer> line) {
        return new ArrayList<>(line);
    }

    private static List<Integer> longsToInts(final Deque<Long> line) {
        final List<Integer> out = new ArrayList<>();
        for (final long v : line) {
            out.add((int) Math.min(Integer.MAX_VALUE, v));
        }
        return out;
    }

    private static String compact(final long n) {
        if (n >= 1_000_000L) {
            return n / 1_000_000L + "." + n % 1_000_000L / 100_000L + " M";
        }
        return n >= 1_000L ? n / 1_000L + "." + n % 1_000L / 100L + " k" : String.valueOf(n);
    }

    private static String power(final int watts) {
        return watts >= 1_000 ? watts / 1_000 + "." + watts % 1_000 / 100 + " kW" : watts + " W";
    }

    private static String rate(final int kbps) {
        return kbps >= 1_000 ? kbps / 1_000 + "." + kbps % 1_000 / 100 + " MB/s" : kbps + " kB/s";
    }

    private static String size(final long mb) {
        if (mb >= 1_048_576L) {
            return mb / 1_048_576L + "." + mb % 1_048_576L * 10 / 1_048_576L + " TB";
        }
        return mb >= 1_024L ? mb / 1_024L + " GB" : mb + " MB";
    }

    /** Beacon's colours. */
    public record Colours(int ground, int panel, int line, int ink, int dim, int good, int bad, int blue, int yellow,
                          int orange) {
    }
}
