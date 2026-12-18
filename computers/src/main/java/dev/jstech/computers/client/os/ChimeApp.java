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
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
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
import java.util.function.ToLongFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Chime, DTrace's face on Solarix (computers/docs/design/operating-systems.md): a tree of traces on the left, and for
 * the chosen one each process with its count and its share, over the last minute stacked by the three busiest. Start
 * and Pause run and hold the trace; the counts come from what each process is doing now, as the task managers read.
 */
@PaletteHolder
@TextHolder
public final class ChimeApp implements IDesktopApp {

    private static final Set<ChimeApp> OPEN = new HashSet<>();

    private final IHostAddress host;
    private final ContextMenu context = new ContextMenu(110, 11);
    /* The three busiest processes' counts, a sample a second, the oldest first. */
    private final Deque<long[]> history = new ArrayDeque<>();
    private List<LiveProcess> rows = List.of();
    private List<String> stacked = List.of();
    private int total;
    private Trace trace = Trace.CALLS;
    private boolean running = true;
    /* A single reading asked for while paused, taken from the next answer alone. */
    private boolean snapshot;
    private boolean kernelOpen;
    private long askedAt = Long.MIN_VALUE;
    private OsSkin skin = OsSkin.fallback();
    private final AppIcons icons = new AppIcons("chime");
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    private static final int MENU_H = 11;
    private static final int BAR_H = 15;
    private static final int STATUS_H = 11;
    private static final int TREE_W = 104;
    private static final int ROW_H = 10;
    /* A probe folder's picture in the tree: a row's height less a pixel and a half. */
    private static final int FOLDER_ICON = 8;
    private static final int SHOWN = 5;
    private static final int SAMPLES = 60;
    private static final long ASK_EVERY_TICKS = 20L;
    private static final String KEY = "jsc:chime";
    /** Chime's colours: the five processes' swatches, the graph's ground and grid. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/chime",
            new Colours(0xFF5B6FC4, 0xFF3C9A5A, 0xFFC8902E, 0xFFA04A8A, 0xFF707070, 0xFFFFFFFF, 0xFFE4E4EC,
                    0xFFD8B860));

    private static final TextKey TITLE = TextKey.of("jsc.chime.title", "Chime: %s by Process");
    private static final TextKey FILE = TextKey.of("jsc.chime.file", "File");
    private static final TextKey EDIT = TextKey.of("jsc.chime.edit", "Edit");
    private static final TextKey VIEW = TextKey.of("jsc.chime.view", "View");
    private static final TextKey TRACES = TextKey.of("jsc.chime.traces", "Traces");
    private static final TextKey HELP = TextKey.of("jsc.chime.help", "Help");
    private static final TextKey START = TextKey.of("jsc.chime.start", "Start");
    private static final TextKey PAUSE = TextKey.of("jsc.chime.pause", "Pause");
    private static final TextKey SNAPSHOT = TextKey.of("jsc.chime.snapshot", "Snapshot");
    private static final TextKey INTERVAL = TextKey.of("jsc.chime.interval", "Interval");
    private static final TextKey ONE_SECOND = TextKey.of("jsc.chime.one_second", "1 s");
    private static final TextKey PROCESSES = TextKey.of("jsc.chime.processes", "Processes");
    private static final TextKey FILE_SYSTEMS = TextKey.of("jsc.chime.file_systems", "File Systems");
    private static final TextKey KERNEL = TextKey.of("jsc.chime.kernel", "Kernel");
    private static final TextKey LOCKS = TextKey.of("jsc.chime.locks", "Locks");
    private static final TextKey MY_TRACES = TextKey.of("jsc.chime.my_traces", "My Traces");
    private static final TextKey NONE = TextKey.of("jsc.chime.none", "(none)");
    private static final TextKey PROCESS = TextKey.of("jsc.chime.process", "Process");
    private static final TextKey PID = TextKey.of("jsc.chime.pid", "PID");
    private static final TextKey SHARE = TextKey.of("jsc.chime.share", "Share");
    private static final TextKey LAST_MINUTE = TextKey.of("jsc.chime.last_minute", "The last minute");
    private static final TextKey STATUS = TextKey.of("jsc.chime.status",
            "%s   every 1 s   probes %s   %s of %s processes shown");
    private static final TextKey RUNNING = TextKey.of("jsc.chime.running", "Running");
    private static final TextKey PAUSED = TextKey.of("jsc.chime.paused", "Paused");
    private static final TextKey CLOSE = TextKey.of("jsc.chime.close", "Close");
    private static final TextKey HELP_TOPICS = TextKey.of("jsc.chime.help_topics", "Help Topics");
    private static final TextKey TRACE_CALLS = TextKey.of("jsc.chime.trace.calls", "System Calls");
    private static final TextKey TRACE_DISK = TextKey.of("jsc.chime.trace.disk", "Disk I/O");
    private static final TextKey TRACE_NETWORK = TextKey.of("jsc.chime.trace.network", "Network");
    private static final TextKey TRACE_CPU = TextKey.of("jsc.chime.trace.cpu", "CPU Time");
    private static final TextKey TRACE_READS = TextKey.of("jsc.chime.trace.reads", "Reads by File");
    private static final TextKey TRACE_WRITES = TextKey.of("jsc.chime.trace.writes", "Writes by File");
    private static final TextKey UNIT_CALLS = TextKey.of("jsc.chime.unit.calls", "Calls/s");
    private static final TextKey UNIT_KB = TextKey.of("jsc.chime.unit.kb", "KB/s");
    private static final TextKey UNIT_KBIT = TextKey.of("jsc.chime.unit.kbit", "Kbit/s");
    private static final TextKey UNIT_SAMPLES = TextKey.of("jsc.chime.unit.samples", "Samples/s");

    public ChimeApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
        ask();
    }

    /** A page of a machine's processes came back: each open Chime on that machine counts it. */
    public static void acceptProcesses(final ProcessTablePayload payload) {
        for (final ChimeApp chime : List.copyOf(OPEN)) {
            if (chime.host.equals(payload.hostPos())) {
                chime.onProcesses(payload);
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE.with(GameText.resolve(trace.name)));
    }

    @Override
    public int defaultWidth() {
        return 440;
    }

    @Override
    public int defaultHeight() {
        return 250;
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
        if (running && mc.level != null && mc.level.getGameTime() - askedAt >= ASK_EVERY_TICKS) {
            ask();
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        int mx = x + 4;
        for (final TextKey menu : List.of(FILE, EDIT, VIEW, TRACES, HELP)) {
            final String words = GameText.resolve(menu);
            Draw.text(g, font, words, mx, y + 2, skin.text());
            mx += font.width(words) + 10;
        }
        final int barY = y + MENU_H + 1;
        int bx = x + 4;
        for (final TextKey label : List.of(START, PAUSE, SNAPSHOT)) {
            final String words = GameText.resolve(label);
            final int w = font.width(words) + 12;
            skin.button(g, font, bx, barY, w, BAR_H - 2, words, false, label == START ? running : !running && label
                    == PAUSE, false);
            bx += w + 4;
        }
        Draw.text(g, font, GameText.resolve(INTERVAL), bx + 6, barY + 3, skin.text());
        final int fieldX = bx + 10 + font.width(GameText.resolve(INTERVAL));
        skin.field(g, fieldX, barY, 34, BAR_H - 2, false);
        Draw.text(g, font, GameText.resolve(ONE_SECOND), fieldX + 3, barY + 3, skin.text());
        final int top = barY + BAR_H + 1;
        final int bottom = y + height - STATUS_H;
        renderTree(g, font, x + 2, top, bottom);
        renderTable(g, font, x + TREE_W + 6, top, width - TREE_W - 8, bottom);
        skin.statusBar(g, x, bottom, width, STATUS_H);
        final String status = GameText.resolve(STATUS.with(GameText.resolve(running ? RUNNING : PAUSED),
                trace.probe, Math.min(SHOWN, rows.size()), total));
        Draw.text(g, font, Texts.clip(font, status, width - 8), x + 4, bottom + 2, skin.text());
        if (context.isOpen()) {
            context.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (context.isOpen()) {
            context.mouseClicked(mouseX, mouseY, button);
            return;
        }
        final Font font = Minecraft.getInstance().font;
        if (mouseY < lastY + MENU_H) {
            int mx = lastX + 4;
            for (final TextKey menu : List.of(FILE, EDIT, VIEW, TRACES, HELP)) {
                final int w = font.width(GameText.resolve(menu));
                if (mouseX >= mx - 2 && mouseX < mx + w + 4) {
                    context.open(menuItems(menu), mx - 2, lastY + MENU_H, lastX, lastY, lastW, lastH);
                    return;
                }
                mx += w + 10;
            }
            return;
        }
        final int barY = lastY + MENU_H + 1;
        if (mouseY >= barY && mouseY < barY + BAR_H) {
            int bx = lastX + 4;
            for (final TextKey label : List.of(START, PAUSE, SNAPSHOT)) {
                final int w = font.width(GameText.resolve(label)) + 12;
                if (mouseX >= bx && mouseX < bx + w) {
                    // Snapshot takes one reading and leaves a paused trace paused; Start runs it, Pause holds it.
                    if (label == SNAPSHOT) {
                        snapshot = true;
                    } else {
                        running = label == START;
                    }
                    if (label != PAUSE) {
                        ask();
                    }
                    return;
                }
                bx += w + 4;
            }
            return;
        }
        if (mouseX < lastX + TREE_W + 4) {
            clickTree(mouseY);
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
        if (!running && !snapshot) {
            return;
        }
        snapshot = false;
        total = payload.total();
        final List<LiveProcess> sorted = new ArrayList<>(payload.rows());
        sorted.sort(Comparator.comparingLong(trace.count).reversed());
        rows = List.copyOf(sorted);
        final List<String> busiest = new ArrayList<>();
        final long[] sample = new long[3];
        for (int i = 0; i < Math.min(3, sorted.size()); i++) {
            busiest.add(sorted.get(i).name());
            sample[i] = trace.count.applyAsLong(sorted.get(i));
        }
        if (!busiest.equals(stacked)) {
            history.clear();
            stacked = List.copyOf(busiest);
        }
        history.addLast(sample);
        while (history.size() > SAMPLES) {
            history.removeFirst();
        }
    }

    /* The tree of traces: the processes' four, the file systems' two, and three groups kept shut. */
    private void renderTree(final GuiGraphics g, final Font font, final int x, final int top, final int bottom) {
        skin.field(g, x, top, TREE_W, bottom - top - 1, false);
        int y = top + 3;
        y = folder(g, font, x, y, PROCESSES, true);
        for (final Trace t : List.of(Trace.CALLS, Trace.DISK, Trace.NETWORK, Trace.CPU)) {
            y = leaf(g, font, x, y, t);
        }
        y = folder(g, font, x, y, FILE_SYSTEMS, true);
        y = leaf(g, font, x, y, Trace.READS);
        y = leaf(g, font, x, y, Trace.WRITES);
        y = folder(g, font, x, y, KERNEL, kernelOpen);
        if (kernelOpen) {
            Draw.text(g, font, GameText.resolve(NONE), x + 22, y, skin.dim());
            y += ROW_H;
        }
        y = folder(g, font, x, y, LOCKS, false);
        folder(g, font, x, y, MY_TRACES, false);
    }

    private int folder(final GuiGraphics g, final Font font, final int x, final int y, final TextKey name,
                       final boolean open) {
        Draw.outline(g, x + 3, y + 1, 7, 7, skin.edge());
        g.fill(x + 5, y + 4, x + 8, y + 5, skin.text());
        if (!open) {
            g.fill(x + 6, y + 3, x + 7, y + 6, skin.text());
        }
        icons.draw(g, "folder", skin.iconSet(), x + 13, y, FOLDER_ICON);
        Draw.text(g, font, GameText.resolve(name), x + 24, y, skin.text());
        return y + ROW_H;
    }

    private int leaf(final GuiGraphics g, final Font font, final int x, final int y, final Trace t) {
        final String words = GameText.resolve(t.name);
        if (t == trace) {
            g.fill(x + 20, y - 1, x + 23 + font.width(words), y + 8, skin.listSelect());
        }
        Draw.text(g, font, words, x + 22, y, skin.listRowText(t == trace));
        return y + ROW_H;
    }

    private void clickTree(final double mouseY) {
        final int row = (int) ((mouseY - lastY - MENU_H - BAR_H - 5) / ROW_H);
        final Trace[] order = {null, Trace.CALLS, Trace.DISK, Trace.NETWORK, Trace.CPU, null, Trace.READS,
            Trace.WRITES};
        if (row >= 0 && row < order.length && order[row] != null) {
            trace = order[row];
            history.clear();
            stacked = List.of();
            ask();
        } else if (row == order.length) {
            kernelOpen = !kernelOpen;
        }
    }

    /* The chosen trace's table, then its last minute stacked by the three busiest. */
    private void renderTable(final GuiGraphics g, final Font font, final int x, final int top, final int w,
                             final int bottom) {
        final Colours c = PALETTE.get();
        final int tableH = ROW_H * (SHOWN + 1) + 4;
        skin.field(g, x, top, w, tableH, false);
        g.fill(x + 1, top + 1, x + w - 1, top + ROW_H + 1, skin.panelBg());
        final int[] cols = {x + 4, x + w * 36 / 100, x + w * 52 / 100, x + w * 70 / 100};
        final TextKey[] heads = {PROCESS, PID, trace.unit, SHARE};
        for (int i = 0; i < heads.length; i++) {
            Draw.text(g, font, GameText.resolve(heads[i]), cols[i], top + 2, skin.text());
        }
        final long most = rows.isEmpty() ? 1L : Math.max(1L, trace.count.applyAsLong(rows.getFirst()));
        for (int i = 0; i < Math.min(SHOWN, rows.size()); i++) {
            final LiveProcess p = rows.get(i);
            final long n = trace.count.applyAsLong(p);
            final int ry = top + ROW_H * (i + 1) + 3;
            g.fill(x + 4, ry + 1, x + 10, ry + 7, swatch(c, i));
            Draw.text(g, font, Texts.clip(font, p.name(), cols[1] - cols[0] - 14), cols[0] + 10, ry, skin.text());
            Draw.text(g, font, String.valueOf(p.pid()), cols[1], ry, skin.text());
            Draw.text(g, font, String.format(Locale.ROOT, "%,d", n), cols[2], ry, skin.text());
            final int barW = (int) ((x + w - 6 - cols[3]) * n / most);
            g.fill(cols[3], ry + 1, cols[3] + Math.max(1, barW), ry + 7, swatch(c, i));
        }
        int y = top + tableH + 3;
        Draw.text(g, font, GameText.resolve(LAST_MINUTE), x + 2, y, skin.text());
        int lx = x + 8 + font.width(GameText.resolve(LAST_MINUTE));
        for (int i = 0; i < stacked.size(); i++) {
            g.fill(lx, y + 1, lx + 6, y + 7, swatch(c, i));
            Draw.text(g, font, stacked.get(i), lx + 8, y, skin.dim());
            lx += 14 + font.width(stacked.get(i));
        }
        y += 10;
        drawStack(g, font, c, x, y, w, bottom - y - 2);
    }

    /* The three busiest, stacked, a column a second, the newest at the right. */
    private void drawStack(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                           final int w, final int h) {
        if (h < 10) {
            return;
        }
        g.fill(x, y, x + w, y + h, c.ground());
        g.fill(x, y + h / 3, x + w, y + h / 3 + 1, c.grid());
        Draw.outline(g, x, y, w, h, skin.edge());
        long peak = 1L;
        for (final long[] sample : history) {
            peak = Math.max(peak, sample[0] + sample[1] + sample[2]);
        }
        final long scale = Math.max(peak * 3 / 2, 1L);
        Texts.small(g, font, scaleLabel(scale * 2 / 3), x + 3, y + h / 3 - 7, skin.dim());
        final List<long[]> samples = new ArrayList<>(history);
        final int columnW = Math.max(1, (w - 2) / SAMPLES);
        for (int s = 0; s < samples.size(); s++) {
            final int cx = x + w - 1 - (samples.size() - s) * columnW;
            int base = y + h - 1;
            for (int layer = 0; layer < 3; layer++) {
                final int layerH = (int) ((h - 2) * samples.get(s)[layer] / scale);
                g.fill(cx, base - layerH, cx + columnW, base, swatch(c, layer));
                base -= layerH;
            }
        }
    }

    private List<ContextMenu.Item> menuItems(final TextKey menu) {
        if (menu == TRACES) {
            final List<ContextMenu.Item> out = new ArrayList<>();
            for (final Trace t : Trace.values()) {
                out.add(new ContextMenu.Item(GameText.resolve(t.name), true, () -> {
                    trace = t;
                    history.clear();
                    stacked = List.of();
                    ask();
                }));
            }
            return out;
        }
        if (menu == HELP) {
            return List.of(new ContextMenu.Item(GameText.resolve(HELP_TOPICS), true,
                    () -> ActiveDesktop.openProgramById("help_viewer")));
        }
        return List.of(new ContextMenu.Item(GameText.resolve(CLOSE), true, () -> ActiveDesktop.requestClose(KEY)));
    }

    private static String scaleLabel(final long value) {
        return value >= 1_000 ? value / 1_000 + " k" : String.valueOf(value);
    }

    private static int swatch(final Colours c, final int index) {
        final int[] swatches = {c.first(), c.second(), c.third(), c.fourth(), c.fifth()};
        return swatches[Math.min(index, swatches.length - 1)];
    }

    /* The traces Chime runs: what each counts of a process, the probe it names and its column's unit. */
    private enum Trace {
        CALLS(TRACE_CALLS, "syscall:::entry", UNIT_CALLS, ChimeApp::calls),
        DISK(TRACE_DISK, "io:::start", UNIT_KB, p -> p.diskKbps()),
        NETWORK(TRACE_NETWORK, "ip:::send", UNIT_KBIT, p -> p.netKbps()),
        CPU(TRACE_CPU, "profile-997", UNIT_SAMPLES, p -> p.cpuPermille()),
        READS(TRACE_READS, "io:::start /args[0]->b_flags & B_READ/", UNIT_KB, p -> p.diskKbps() * 3L / 5L),
        WRITES(TRACE_WRITES, "io:::start /args[0]->b_flags & B_WRITE/", UNIT_KB, p -> p.diskKbps() * 2L / 5L);

        private final TextKey name;
        private final String probe;
        private final TextKey unit;
        private final ToLongFunction<LiveProcess> count;

        Trace(final TextKey name, final String probe, final TextKey unit, final ToLongFunction<LiveProcess> count) {
            this.name = name;
            this.probe = probe;
            this.unit = unit;
            this.count = count;
        }
    }

    /* The system calls a process makes in a second, as dtrace counts them at the prompt. */
    private static long calls(final LiveProcess p) {
        return (long) p.cpuPermille() * 150L + p.diskKbps() * 2L + p.netKbps();
    }

    /** Chime's colours. */
    public record Colours(int first, int second, int third, int fourth, int fifth, int ground, int grid,
                          int folder) {
    }
}
