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
import dev.jstech.computers.operation.payload.desktop.ProcessTablePayload;
import dev.jstech.computers.operation.payload.desktop.RequestProcessTablePayload;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * GlancePlus, Glimpse's window on PK-UX (computers/docs/design/operating-systems.md): the processors, the memory, the
 * disk and the network, each a graph of the last minutes with its current, average and highest; a light per alarm,
 * yellow when one is over its line; Process List and Thread List show what runs, the busiest first.
 */
@PaletteHolder
@TextHolder
public final class GlancePlusApp implements IDesktopApp {

    private static final Set<GlancePlusApp> OPEN = new HashSet<>();

    private final IHostAddress host;
    /* Each figure's samples, in thousandths: processors, memory, disk, network. */
    private final List<Deque<Integer>> samples = List.of(new ArrayDeque<>(), new ArrayDeque<>(), new ArrayDeque<>(),
            new ArrayDeque<>());
    private final Every sampling = new Every(SAMPLE_GAP_MS);
    private List<LiveProcess> rows = List.of();
    private boolean listing;
    private long askedAt = Long.MIN_VALUE;
    private OsSkin skin = OsSkin.fallback();
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    private static final int MENU_H = 11;
    private static final int STATUS_H = 11;
    private static final int SAMPLES = 60;
    /* How soon after a sample the next may be taken: short of the second between two of this window's own. */
    private static final long SAMPLE_GAP_MS = 750L;
    /* How much of a graph's line shows through its area under it, out of 255. */
    private static final int AREA_ALPHA = 96;
    private static final long ASK_EVERY_TICKS = 20L;
    private static final int ALARM_PERMILLE = 850;
    private static final int NET_FULL_KBPS = 10_000;
    /** GlancePlus's colours: a graph per figure, the graphs' ground and grid, the alarm lights. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/glanceplus",
            new Colours(0xFFC84A3A, 0xFF2E8A3A, 0xFFC8902E, 0xFF7A4AB0, 0xFFFAF8EE, 0xFFE0DCCB, 0xFFE8C030,
                    0xFF3CC050));

    private static final TextKey TITLE = TextKey.of("jsc.glanceplus.title", "GlancePlus - Main");
    private static final TextKey FILE = TextKey.of("jsc.glanceplus.file", "File");
    private static final TextKey REPORTS = TextKey.of("jsc.glanceplus.reports", "Reports");
    private static final TextKey MONITOR = TextKey.of("jsc.glanceplus.monitor", "Monitor");
    private static final TextKey CONFIGURE = TextKey.of("jsc.glanceplus.configure", "Configure");
    private static final TextKey HELP = TextKey.of("jsc.glanceplus.help", "Help");
    private static final TextKey SYSTEM = TextKey.of("jsc.glanceplus.system", "System: ia64   PK-UX");
    private static final TextKey CPU = TextKey.of("jsc.glanceplus.cpu", "CPU");
    private static final TextKey MEMORY = TextKey.of("jsc.glanceplus.memory", "Memory");
    private static final TextKey DISK = TextKey.of("jsc.glanceplus.disk", "Disk");
    private static final TextKey NETWORK = TextKey.of("jsc.glanceplus.network", "Network");
    private static final TextKey ALARM = TextKey.of("jsc.glanceplus.alarm", "Alarm");
    private static final TextKey CUR = TextKey.of("jsc.glanceplus.cur", "Cur %s %%");
    private static final TextKey AVG = TextKey.of("jsc.glanceplus.avg", "Avg %s %%");
    private static final TextKey HIGH = TextKey.of("jsc.glanceplus.high", "High %s %%");
    private static final TextKey PROCESS_LIST = TextKey.of("jsc.glanceplus.process_list", "Process List");
    private static final TextKey THREAD_LIST = TextKey.of("jsc.glanceplus.thread_list", "Thread List");
    private static final TextKey MAIN = TextKey.of("jsc.glanceplus.main", "Main");
    private static final TextKey STATUS = TextKey.of("jsc.glanceplus.status",
            "Update every 1 s   Alarms: %s yellow");
    private static final TextKey PROCESS_HEAD = TextKey.of("jsc.glanceplus.process_head",
            "Process Name        PID     CPU %%    RSS      Disk KB/s");

    public GlancePlusApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
        ask();
    }

    /** A page of a machine's processes came back: each open GlancePlus on that machine samples it. */
    public static void acceptProcesses(final ProcessTablePayload payload) {
        for (final GlancePlusApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.onProcesses(payload);
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 440;
    }

    @Override
    public int defaultHeight() {
        return 260;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getGameTime() - askedAt >= ASK_EVERY_TICKS) {
            ask();
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        int mx = x + 4;
        for (final TextKey menu : List.of(FILE, REPORTS, MONITOR, CONFIGURE, HELP)) {
            final String words = GameText.resolve(menu);
            Draw.text(g, font, words, mx, y + 2, skin.text());
            mx += font.width(words) + 10;
        }
        Draw.text(g, font, GameText.resolve(SYSTEM), x + 4, y + MENU_H + 2, skin.text());
        final int top = y + MENU_H + 13;
        final int buttonsY = y + height - STATUS_H - 15;
        if (listing) {
            renderList(g, font, x, top, width, buttonsY - 3);
        } else {
            renderGraphs(g, font, x, top, width, buttonsY - 3);
        }
        renderButtons(g, font, x, buttonsY);
        skin.statusBar(g, x, y + height - STATUS_H, width, STATUS_H);
        Draw.text(g, font, GameText.resolve(STATUS.with(alarms())), x + 4, y + height - STATUS_H + 2, skin.text());
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final int buttonsY = lastY + lastH - STATUS_H - 15;
        if (mouseY < buttonsY || mouseY >= buttonsY + 13) {
            return;
        }
        final Font font = Minecraft.getInstance().font;
        final String list = GameText.resolve(listing ? MAIN : PROCESS_LIST);
        final String threads = GameText.resolve(THREAD_LIST);
        final int threadsX = lastX + lastW - 8 - font.width(threads) - 12;
        final int listX = threadsX - 6 - font.width(list) - 12;
        if (mouseX >= threadsX) {
            // What runs is listed either way; from the list, this button never leads back to the graphs.
            listing = true;
        } else if (mouseX >= listX && mouseX < threadsX - 6) {
            listing = !listing;
        }
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    private void ask() {
        final Minecraft mc = Minecraft.getInstance();
        askedAt = mc.level == null ? 0L : mc.level.getGameTime();
        PacketDistributor.sendToServer(new RequestProcessTablePayload(host, 0));
    }

    private void onProcesses(final ProcessTablePayload payload) {
        /*
         * One sample a second, whoever asked: a task manager or a second GlancePlus on this machine asks for the same
         * table, and its answers would squeeze the last minutes into half the graph.
         */
        if (samples.getFirst().isEmpty() || sampling.due()) {
            final ProcessTablePayload.Totals t = payload.totals();
            final int[] now = {t.cpuPermille(), t.memPermille(), t.diskPermille(),
                Math.min(1_000, t.netKbps() * 1_000 / NET_FULL_KBPS)};
            for (int i = 0; i < now.length; i++) {
                samples.get(i).addLast(now[i]);
                while (samples.get(i).size() > SAMPLES) {
                    samples.get(i).removeFirst();
                }
            }
        }
        if (payload.offset() != 0) {
            // A later page, asked for by a task manager scrolled down: the list here is of the first.
            return;
        }
        final List<LiveProcess> sorted = new ArrayList<>(payload.rows());
        sorted.sort(Comparator.comparingInt(LiveProcess::cpuPermille).reversed());
        rows = List.copyOf(sorted);
    }

    private int alarms() {
        int count = 0;
        for (final Deque<Integer> figure : samples) {
            count += !figure.isEmpty() && figure.peekLast() >= ALARM_PERMILLE ? 1 : 0;
        }
        return count;
    }

    /* The four graphs, each with its name, its graph, its level bar and its current, average and highest. */
    private void renderGraphs(final GuiGraphics g, final Font font, final int x, final int top, final int width,
                              final int bottom) {
        final Colours c = PALETTE.get();
        final TextKey[] names = {CPU, MEMORY, DISK, NETWORK};
        final int[] colours = {c.cpu(), c.memory(), c.disk(), c.network()};
        final int bandH = (bottom - top) / names.length;
        for (int i = 0; i < names.length; i++) {
            final int by = top + i * bandH;
            skin.panel(g, x + 3, by, width - 6, bandH - 2);
            Draw.text(g, font, GameText.resolve(names[i]), x + 7, by + 3, skin.text());
            final int gx = x + 62;
            final int gw = width - 62 - 86;
            final int gh = bandH - 8;
            g.fill(gx, by + 3, gx + gw, by + 3 + gh, c.ground());
            for (int v = 1; v < 6; v++) {
                g.fill(gx + gw * v / 6, by + 3, gx + gw * v / 6 + 1, by + 3 + gh, c.grid());
            }
            Draw.outline(g, gx, by + 3, gw, gh, skin.edge());
            final List<Integer> points = new ArrayList<>(samples.get(i));
            for (int s = 0; s < points.size(); s++) {
                final int px = gx + 1 + (gw - 2) * (SAMPLES - points.size() + s) / SAMPLES;
                final int ph = (gh - 2) * points.get(s) / 1_000;
                g.fill(px, by + 3 + gh - 1 - ph, px + Math.max(1, (gw - 2) / SAMPLES), by + 3 + gh - 1,
                        MachineArt.alpha(colours[i], AREA_ALPHA));
                g.fill(px, by + 3 + gh - 1 - ph, px + Math.max(1, (gw - 2) / SAMPLES), by + 4 + gh - 1 - ph,
                        colours[i]);
            }
            final int cur = points.isEmpty() ? 0 : points.getLast() / 10;
            int sum = 0;
            int high = 0;
            for (final int p : points) {
                sum += p;
                high = Math.max(high, p);
            }
            final int avg = points.isEmpty() ? 0 : sum / points.size() / 10;
            final int lx = gx + gw + 6;
            g.fill(lx, by + 3, lx + 8, by + 3 + gh, c.ground());
            Draw.outline(g, lx, by + 3, 8, gh, skin.edge());
            g.fill(lx + 1, by + 3 + gh - 1 - (gh - 2) * cur / 100, lx + 7, by + 3 + gh - 1, colours[i]);
            Texts.small(g, font, GameText.resolve(CUR.with(cur)), lx + 12, by + 4, skin.text());
            Texts.small(g, font, GameText.resolve(AVG.with(avg)), lx + 12, by + 12, skin.text());
            Texts.small(g, font, GameText.resolve(HIGH.with(high / 10)), lx + 12, by + 20, skin.text());
        }
    }

    private void renderList(final GuiGraphics g, final Font font, final int x, final int top, final int width,
                            final int bottom) {
        skin.field(g, x + 3, top, width - 6, bottom - top, false);
        Draw.text(g, font, GameText.resolve(PROCESS_HEAD), x + 7, top + 3, skin.text());
        int ry = top + 14;
        for (final LiveProcess p : rows) {
            if (ry > bottom - 9) {
                break;
            }
            Draw.text(g, font, Texts.clip(font, String.format(Locale.ROOT, "%-18s %6d %7.1f %7dK %9d",
                    p.name(), p.pid(), p.cpuPermille() / 10.0, p.memKb(), p.diskKbps()), width - 14), x + 7, ry,
                    skin.text());
            ry += 9;
        }
    }

    /* The alarm lights, then Process List and Thread List at the right. */
    private void renderButtons(final GuiGraphics g, final Font font, final int x, final int y) {
        final Colours c = PALETTE.get();
        final TextKey[] lights = {ALARM, CPU, MEMORY, DISK, NETWORK};
        int bx = x + 4;
        for (int i = 0; i < lights.length; i++) {
            final String words = GameText.resolve(lights[i]);
            final int bw = font.width(words) + 20;
            skin.button(g, font, bx, y, bw, 13, "", false, false, false);
            final boolean hot = i == 0 ? alarms() > 0
                    : !samples.get(i - 1).isEmpty() && samples.get(i - 1).peekLast() >= ALARM_PERMILLE;
            g.fill(bx + 4, y + 3, bx + 10, y + 9, hot ? c.alarm() : c.clear());
            Draw.text(g, font, words, bx + 13, y + 3, skin.text());
            bx += bw + 3;
        }
        final String list = GameText.resolve(listing ? MAIN : PROCESS_LIST);
        final String threads = GameText.resolve(THREAD_LIST);
        int rx = x + lastW - 8 - font.width(threads) - 12;
        skin.button(g, font, rx, y, font.width(threads) + 12, 13, threads, false, false, false);
        rx -= font.width(list) + 12 + 6;
        skin.button(g, font, rx, y, font.width(list) + 12, 13, list, false, listing, false);
    }

    /** GlancePlus's colours. */
    public record Colours(int cpu, int memory, int disk, int network, int ground, int grid, int alarm, int clear) {
    }
}
