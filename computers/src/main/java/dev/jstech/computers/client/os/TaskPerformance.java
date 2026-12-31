/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.hardware.ThermalModel;
import dev.jstech.computers.operation.payload.MachineReadingsPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.desktop.ProcessTablePayload;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * The Performance page of Frames 10 and the ones after it: down its left side each part of the machine with a small
 * graph and its figure, and beside them the one picked, with its name, its graph and what there is to say of it. The
 * graphics card's shows its engines one by one and what fills its memory, a model's weights and each of its
 * conversations among the windows and the monitors.
 */
final class TaskPerformance {

    private final TaskFace face;
    private Part picked = Part.CPU;
    private int disk;

    private static final int SIDE_ROW = 30;
    private static final int GRAPH_W = 34;
    private static final int GRAPH_H = 23;
    private static final float TITLE = 2.0F;
    private static final int FACT = 9;
    /* A row of figures, and the room between two of them. */
    private static final int FIGURE_ROW = 23;
    private static final int FIGURE_GAP = 10;
    /* The least room what is said beside the figures reads in. */
    private static final int FACTS_LEAST = 78;
    /* The least a line's graph is drawn against, in kilobits: what a quiet machine says fills a part of it. */
    private static final int LEAST_LINE = 500;
    private static final int KB_PER_MB = 1_024;

    TaskPerformance(final TaskFace face) {
        this.face = face;
    }

    /** A part of the machine with a page of its own. */
    enum Part { CPU, MEMORY, DISK, NETWORK, GPU, POWER }

    /**
     * The page's colours.
     *
     * @param accent the line and the mark of the edition's own, {@code selected} the ground of the part picked
     * @param fills  what each part's graph is drawn in: its line and the fill under it
     * @param shares the colours of what fills the graphics card's memory, in turn
     */
    record Ink(int ink, int dim, int paper, int rule, int selected, int accent, boolean marked, int grid,
               Map<Part, int[]> fills, int[] shares, int shareGround) {
    }

    void pick(final Part part) {
        this.picked = part;
    }

    Part picked() {
        return this.picked;
    }

    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h, final Ink c) {
        final int side = Math.min(118, w * 32 / 100);
        int at = y + 4;
        for (final Entry entry : this.entries()) {
            if (at + SIDE_ROW > y + h) {
                break;
            }
            final boolean on = entry.part() == this.picked && (entry.part() != Part.DISK || entry.index() == this.disk);
            if (on) {
                g.fill(x + 3, at - 2, x + side - 3, at + SIDE_ROW - 3, c.selected());
                if (c.marked()) {
                    g.fill(x + 3, at + 5, x + 5, at + SIDE_ROW - 10, c.accent());
                }
            }
            TaskGraphs.chart(g, x + 7, at, GRAPH_W, GRAPH_H, entry.series(), entry.most(), this.chart(entry.part(),
                    c, c.paper()), 1, 1);
            Draw.text(g, this.face.font(), this.face.font().plainSubstrByWidth(entry.name(), side - GRAPH_W - 16),
                    x + GRAPH_W + 12, at + 1, c.ink());
            this.face.small(g, this.face.cut(entry.said(), side - GRAPH_W - 16), x + GRAPH_W + 12, at + 12, c.dim());
            this.face.hits().add("part:" + entry.part() + ":" + entry.index(), x + 3, at - 2, side - 6, SIDE_ROW - 1,
                    () -> {
                        this.picked = entry.part();
                        this.disk = entry.index();
                    });
            at += SIDE_ROW;
        }
        g.fill(x + side, y, x + side + 1, y + h, c.rule());
        final int px = x + side + 9;
        final int pw = w - side - 18;
        switch (this.picked) {
            case CPU -> this.drawProcessor(g, px, y + 4, pw, h - 6, c);
            case MEMORY -> this.drawMemory(g, px, y + 4, pw, h - 6, c);
            case DISK -> this.drawDisk(g, px, y + 4, pw, h - 6, c);
            case NETWORK -> this.drawNetwork(g, px, y + 4, pw, h - 6, c);
            case GPU -> this.drawGraphics(g, px, y + 4, pw, h - 6, c);
            case POWER -> this.drawPower(g, px, y + 4, pw, h - 6, c);
        }
    }

    /** What is said of the graphics card's memory, drawn alone where an edition has a page for it. */
    int drawShares(final GuiGraphics g, final int x, final int y, final int w, final int bottom, final Ink c) {
        final SettingsSnapshotPayload.Gpu gpu = this.face.machine().graphics();
        this.face.small(g, this.face.words(gpu.shared() ? FramesTaskTexts.SHARED : FramesTaskTexts.DEDICATED), x, y,
                c.dim());
        this.face.smallTo(g, VramLedger.label(gpu.totalKb()), x + w, y, c.dim());
        g.fill(x, y + 8, x + w, y + 19, c.shareGround());
        int px = x;
        final List<SettingsSnapshotPayload.VramRow> rows = gpu.usedBy();
        for (int i = 0; i < rows.size(); i++) {
            final int wide = (int) Math.max(1L, Math.round((double) w * rows.get(i).kb()
                    / Math.max(1L, gpu.totalKb())));
            g.fill(px, y + 8, Math.min(x + w, px + wide), y + 19, c.shares()[i % c.shares().length]);
            px += wide;
        }
        Draw.outline(g, x, y + 8, w, 11, c.fills().get(Part.GPU)[0]);
        int ry = y + 24;
        for (int i = 0; i < rows.size() && ry + 8 <= bottom; i++) {
            final SettingsSnapshotPayload.VramRow row = rows.get(i);
            final String size = VramLedger.label(row.kb());
            g.fill(x, ry, x + 5, ry + 5, c.shares()[i % c.shares().length]);
            this.face.small(g, this.face.cut(GameText.resolve(row.name()), w * 34 / 100 - 9), x + 9, ry, c.ink());
            this.face.small(g, this.face.cut(GameText.resolve(row.what()), w * 66 / 100 - this.face.smallW(size) - 6),
                    x + w * 34 / 100, ry, c.dim());
            this.face.smallTo(g, size, x + w, ry, c.ink());
            ry += FACT;
        }
        return ry;
    }

    /* What stands down the side: each part, its last minute and what it reads now. */
    private List<Entry> entries() {
        final TaskMachine m = this.face.machine();
        final ProcessTablePayload.Totals totals = m.feed().totals();
        final List<Entry> out = new ArrayList<>();
        out.add(new Entry(Part.CPU, 0, this.face.words(TaskManagerTexts.CPU), m.cpuNow() + "%  " + clock(m),
                m.cpu(), 100));
        out.add(new Entry(Part.MEMORY, 0, this.face.words(TaskManagerTexts.MEMORY), GameText.resolve(
                FramesTaskTexts.OF_GB.with(TaskColumns.gigabytes(m.usedMb()), TaskColumns.gigabytes(m.totalMb()))),
                m.memory(), 1_000));
        final List<SettingsSnapshotPayload.DiskUse> disks = m.disks();
        for (int i = 0; i < disks.size(); i++) {
            // The machine reads its system's disk; the others work for what they keep of the network's.
            final TaskSeries active = disks.get(i).system() ? m.disk() : m.store();
            out.add(new Entry(Part.DISK, i, GameText.resolve(FramesTaskTexts.DISK_N.with(i,
                    (char) ('C' + i) + ":")), active.last() + "%", active, 100));
        }
        if (DesktopState.hostNetworked(this.face.host())) {
            out.add(new Entry(Part.NETWORK, 0, this.face.words(FramesTaskTexts.ETHERNET), upAndDown(totals.traffic()),
                    m.network(), m.network().most(LEAST_LINE)));
        }
        if (m.graphics().present()) {
            out.add(new Entry(Part.GPU, 0, GameText.resolve(FramesTaskTexts.GPU_N.with(0)), m.graphicsNow() + "%",
                    m.gpu(), 100));
        }
        final MachineReadingsPayload now = m.readings().latest();
        if (now != null) {
            out.add(new Entry(Part.POWER, 0, this.face.words(TaskManagerTexts.POWER), GameText.resolve(
                    TaskManagerTexts.WATTS.with(now.drawNow())) + (now.hasTemperature() ? "  " + GameText.resolve(
                    TaskManagerTexts.CELSIUS.with(now.celsius())) : ""),
                    TaskSeries.of(MachineReadingsView.filled(now.draw())), Math.max(1, now.rating())));
        }
        return out;
    }

    private void drawProcessor(final GuiGraphics g, final int x, final int y, final int w, final int h, final Ink c) {
        final TaskMachine m = this.face.machine();
        final ProcessTablePayload.Processors cores = m.processors();
        final SettingsSnapshotPayload data = m.data();
        this.page(g, x, y, w, h, new Head(this.face.words(TaskManagerTexts.CPU), GameText.resolve(cores.name()),
                FramesTaskTexts.UTILIZATION_OF.with(), "100%", Part.CPU, m.cpu(), 100), List.of(
                List.of(new Figure(TaskManagerTexts.UTILIZATION, m.cpuNow() + "%"),
                        new Figure(FramesTaskTexts.SPEED, clock(m))),
                List.of(new Figure(TaskManagerTexts.PROCESSES, String.valueOf(m.feed().rows().size())),
                        new Figure(FramesTaskTexts.THREADS, String.valueOf(m.threads())),
                        new Figure(FramesTaskTexts.HANDLES, String.valueOf(m.handles()))),
                List.of(new Figure(FramesTaskTexts.UP_TIME_LOWER, TaskColumns.upTime(cores.upTicks())))), List.of(
                new Fact(FramesTaskTexts.BASE_SPEED, clock(m)),
                new Fact(FramesTaskTexts.SOCKETS, String.valueOf(cores.sockets())),
                new Fact(FramesTaskTexts.CORES, String.valueOf(cores.cores())),
                new Fact(FramesTaskTexts.LOGICAL, String.valueOf(cores.threads())),
                // The instruction set alone: how wide it is stands in This PC, and there is no room here for both.
                new Fact(FramesTaskTexts.ARCHITECTURE, data == null ? ""
                        : GameText.resolve(data.cpuArch()).split(",", 2)[0])), c);
    }

    private void drawMemory(final GuiGraphics g, final int x, final int y, final int w, final int h, final Ink c) {
        final TaskMachine m = this.face.machine();
        final SettingsSnapshotPayload data = m.data();
        final String size = GameText.resolve(FramesTaskTexts.GB.with(TaskColumns.gigabytes(m.totalMb())));
        final SettingsSnapshotPayload.Swap swap = m.swap();
        final List<List<Figure>> rows = List.of(
                List.of(new Figure(FramesTaskTexts.MEMORY_IN_USE, gb(m.usedMb())),
                        new Figure(FramesTaskTexts.AVAILABLE, gb(m.availableMb()))),
                List.of(new Figure(TaskManagerTexts.COMMITTED, GameText.resolve(TaskManagerTexts.OF_GB.with(
                                TaskColumns.gigabytes(m.commitMb()), TaskColumns.gigabytes(m.limitMb())))),
                        new Figure(FramesTaskTexts.CACHED, gb(m.availableMb() * 40 / 100))),
                List.of(new Figure(TaskManagerTexts.PAGE_FILE, swap.sizeMb() <= 0
                        ? this.face.words(TaskManagerTexts.NO_PAGE_FILE) : GameText.resolve(TaskManagerTexts.OF_GB
                        .with(TaskColumns.gigabytes(swap.usedMb()), TaskColumns.gigabytes(swap.sizeMb()))))));
        final List<Fact> facts = new ArrayList<>();
        // The programs with part of themselves in the page file, and the speed that leaves each at.
        for (final SettingsSnapshotPayload.RamUse use : data == null
                ? List.<SettingsSnapshotPayload.RamUse>of() : data.ramUses()) {
            if (use.inSwapMb() > 0 && facts.size() < 6) {
                facts.add(new Fact(null, use.label() + ": " + GameText.resolve(TaskManagerTexts.RUNS_AT.with(
                        use.speedPercent()))));
            }
        }
        this.page(g, x, y, w, h, new Head(this.face.words(TaskManagerTexts.MEMORY),
                data == null ? size : size + " " + GameText.resolve(data.ramKind()),
                TaskManagerTexts.MEMORY_USAGE_LOWER.text(), size, Part.MEMORY, m.memory(), 1_000), rows, facts, c);
    }

    private void drawDisk(final GuiGraphics g, final int x, final int y, final int w, final int h, final Ink c) {
        final TaskMachine m = this.face.machine();
        final List<SettingsSnapshotPayload.DiskUse> disks = m.disks();
        if (disks.isEmpty()) {
            return;
        }
        final int index = Math.min(this.disk, disks.size() - 1);
        final SettingsSnapshotPayload.DiskUse use = disks.get(index);
        // The system's disk carries the machine's own work; the others only what they keep for the network.
        final boolean busy = use.system();
        final ProcessTablePayload.Totals totals = m.feed().totals();
        final ProcessTablePayload.Traffic traffic = totals.traffic();
        final TaskSeries active = busy ? m.disk() : m.store();
        this.page(g, x, y, w, h, new Head(GameText.resolve(FramesTaskTexts.DISK_N.with(index,
                (char) ('C' + index) + ":")), GameText.resolve(use.label()), FramesTaskTexts.ACTIVE_TIME.text(), "100%",
                Part.DISK, active, 100), List.of(
                List.of(new Figure(FramesTaskTexts.ACTIVE_TIME, active.last() + "%"),
                        new Figure(FramesTaskTexts.RESPONSE, String.format(Locale.ROOT, "%.1f ms",
                                busy ? totals.responseHundredthsMs() / 100.0 : 0.0))),
                List.of(new Figure(FramesTaskTexts.READ, speed(busy ? traffic.readKbps() : 0)),
                        new Figure(FramesTaskTexts.WRITE, speed(busy ? traffic.writtenKbps() : 0)))), List.of(
                new Fact(FramesTaskTexts.CAPACITY, gb(use.capMb())),
                new Fact(FramesTaskTexts.USED, gb(use.usedMb()))), c);
    }

    private void drawNetwork(final GuiGraphics g, final int x, final int y, final int w, final int h, final Ink c) {
        final TaskMachine m = this.face.machine();
        final int most = m.network().most(LEAST_LINE);
        final ProcessTablePayload.Traffic traffic = m.feed().totals().traffic();
        this.page(g, x, y, w, h, new Head(this.face.words(FramesTaskTexts.ETHERNET), "",
                FramesTaskTexts.THROUGHPUT.text(), TaskColumns.tenths(most / 1_000.0) + " Mbps", Part.NETWORK,
                m.network(), most), List.of(List.of(
                new Figure(FramesTaskTexts.SEND, TaskColumns.tenths(traffic.sentKbps() / 1_000.0) + " Mbps"),
                new Figure(FramesTaskTexts.RECEIVE, TaskColumns.tenths(traffic.receivedKbps() / 1_000.0)
                        + " Mbps"))), List.of(), c);
    }

    private void drawGraphics(final GuiGraphics g, final int x, final int y, final int w, final int h, final Ink c) {
        final TaskMachine m = this.face.machine();
        final SettingsSnapshotPayload.Gpu gpu = m.graphics();
        if (!gpu.present()) {
            this.face.small(g, this.face.words(TaskManagerTexts.NO_GPU), x, y + 4, c.dim());
            return;
        }
        this.title(g, x, y, w, this.face.words(TaskManagerTexts.GPU), GameText.resolve(gpu.card()), c);
        final int half = (w - 7) / 2;
        final int gh = Math.max(16, Math.min(37, (h - 150) / 2));
        final TextKey[] engines = {TaskManagerTexts.GPU_3D, TaskManagerTexts.GPU_COMPUTE, TaskManagerTexts.GPU_COPY,
            TaskManagerTexts.GPU_VIDEO_DECODE};
        final TaskSeries[] series = {m.drawing(), m.compute(), m.copy(), m.decode()};
        for (int i = 0; i < engines.length; i++) {
            final int gx = x + i % 2 * (half + 7);
            final int gy = y + 19 + i / 2 * (gh + 13);
            this.face.small(g, this.face.words(engines[i]), gx, gy, c.dim());
            this.face.smallTo(g, series[i].last() + "%", gx + half, gy, c.dim());
            TaskGraphs.chart(g, gx, gy + 8, half, gh, series[i], 100, this.chart(Part.GPU, c, c.paper()), 6, 4);
        }
        final int sy = y + 19 + 2 * (gh + 13) + 2;
        final int ry = this.drawShares(g, x, sy, w, y + h - 24, c);
        final MachineReadingsPayload now = m.readings().latest();
        final int fy = Math.min(ry + 3, y + h - 22);
        final List<Figure> said = new ArrayList<>(List.of(
                new Figure(TaskManagerTexts.UTILIZATION, m.graphicsNow() + "%"),
                new Figure(FramesTaskTexts.MEMORY_IN_USE, VramLedger.label(gpu.usedKb()))));
        if (now != null && now.hasTemperature()) {
            said.add(new Figure(TaskManagerTexts.TEMPERATURE, GameText.resolve(TaskManagerTexts.CELSIUS.with(
                    now.celsius()))));
        }
        this.figures(g, x, fy, List.of(said), c);
    }

    /* The machine's draw and its temperature over the hour, the day or the week, as its buttons pick. */
    private void drawPower(final GuiGraphics g, final int x, final int y, final int w, final int h, final Ink c) {
        final MachineReadingsView readings = this.face.machine().readings();
        final MachineReadingsPayload now = readings.latest();
        if (now == null) {
            this.face.small(g, this.face.words(TaskManagerTexts.READING_POWER), x, y + 4, c.dim());
            return;
        }
        this.title(g, x, y, w, this.face.words(TaskManagerTexts.POWER), "", c);
        int bx = x + w;
        final List<TextKey> periods = List.of(NetworkEventLogTexts.LAST_WEEK, NetworkEventLogTexts.LAST_DAY,
                NetworkEventLogTexts.LAST_HOUR);
        for (int i = 0; i < periods.size(); i++) {
            final String said = this.face.words(periods.get(i));
            final int bw = this.face.smallW(said) + 8;
            final int index = periods.size() - 1 - i;
            bx -= bw;
            if (index == readings.period()) {
                g.fill(bx, y + 4, bx + bw, y + 15, c.selected());
            }
            this.face.small(g, said, bx + 4, y + 7, index == readings.period() ? c.ink() : c.dim());
            this.face.hits().add("period:" + index, bx, y + 4, bw, 11, () -> readings.choose(index));
            bx -= 2;
        }
        final int graphs = now.hasTemperature() ? 2 : 1;
        final int gh = Math.max(20, Math.min(62, (h - 72) / graphs - 11));
        int gy = y + 20;
        gy = this.history(g, x, gy, w, gh, TaskManagerTexts.POWER, now.draw(), Math.max(1, now.rating()),
                GameText.resolve(TaskManagerTexts.WATTS.with(now.rating())), c);
        if (now.hasTemperature()) {
            gy = this.history(g, x, gy, w, gh, TaskManagerTexts.TEMPERATURE, now.temperature(),
                    (int) ThermalModel.TRIP_AT, GameText.resolve(TaskManagerTexts.CELSIUS.with(
                    Math.round(ThermalModel.TRIP_AT))), c);
        }
        final List<Figure> under = new ArrayList<>(List.of(new Figure(TaskManagerTexts.FROM_THE_LINE, GameText.resolve(
                TaskManagerTexts.WATTS_AND_RATE.with(now.lineNow(), Math.round(now.lineNow() / 20.0))))));
        if (now.hasTemperature()) {
            under.add(new Figure(TaskManagerTexts.CPU_TEMPERATURE, GameText.resolve(TaskManagerTexts.CELSIUS.with(
                    now.celsius()))));
        }
        this.figures(g, x, gy, List.of(List.of(
                new Figure(TaskManagerTexts.DRAW, GameText.resolve(TaskManagerTexts.WATTS.with(now.drawNow()))),
                new Figure(TaskManagerTexts.LOAD_ON_SUPPLY, now.rating() <= 0 ? "-"
                        : Math.round(100.0 * now.drawNow() / now.rating()) + "%"),
                new Figure(TaskManagerTexts.ENERGY_TODAY, MachineReadingsView.kwh(now.joulesToday()))), under), c);
    }

    private int history(final GuiGraphics g, final int x, final int y, final int w, final int h, final TextKey name,
                        final int[] history, final int most, final String top, final Ink c) {
        this.face.small(g, this.face.words(name), x, y, c.dim());
        this.face.smallTo(g, top, x + w, y, c.dim());
        TaskGraphs.chart(g, x, y + 8, w, h, TaskSeries.of(MachineReadingsView.filled(history)), most,
                this.chart(Part.POWER, c, c.paper()), 12, 4);
        return y + h + 12;
    }

    private void title(final GuiGraphics g, final int x, final int y, final int w, final String name,
                       final String model, final Ink c) {
        Draw.textScaled(g, this.face.font(), name, x, y, c.ink(), TITLE);
        final int left = x + (int) (this.face.font().width(name) * TITLE) + 6;
        final String shown = StartCascade.cut(this.face.font(), model, x + w - left, 1.0F);
        Draw.text(g, this.face.font(), shown, x + w - this.face.font().width(shown), y + 7, c.ink());
    }

    /*
     * A part's page: its head and its graph, and under them its figures with what else there is to say beside them, or
     * below them where the window leaves no room beside. The graph takes the height the rest leaves it.
     */
    private void page(final GuiGraphics g, final int x, final int y, final int w, final int h, final Head head,
                      final List<List<Figure>> rows, final List<Fact> facts, final Ink c) {
        final List<List<Figure>> fitted = this.fitted(rows, w);
        int figuresW = 0;
        for (final List<Figure> row : fitted) {
            figuresW = Math.max(figuresW, row.stream().mapToInt(this::widthOf).sum());
        }
        final int figuresH = fitted.size() * FIGURE_ROW;
        final int factsH = facts.size() * FACT;
        final boolean beside = w - figuresW >= FACTS_LEAST;
        final int below = (beside ? Math.max(figuresH, factsH) : figuresH + factsH) + 4;
        this.title(g, x, y, w, head.name(), head.model(), c);
        this.face.small(g, GameText.resolve(head.scale()), x, y + 20, c.dim());
        this.face.smallTo(g, head.top(), x + w, y + 20, c.dim());
        final int gh = Math.max(24, h - 28 - 14 - below);
        TaskGraphs.chart(g, x, y + 28, w, gh, head.series(), head.most(), this.chart(head.part(), c, c.paper()), 12, 8);
        this.face.small(g, this.face.words(FramesTaskTexts.SECONDS), x, y + 30 + gh, c.dim());
        this.face.smallTo(g, "0", x + w, y + 30 + gh, c.dim());
        final int foot = y + 28 + gh + 14;
        this.figures(g, x, foot, fitted, c);
        if (beside) {
            // To the right as Frames has it, however little the figures take.
            final int side = x + Math.max(figuresW, w * 58 / 100);
            this.facts(g, side, foot, x + w - side, facts, c);
        } else {
            this.facts(g, x, foot + figuresH, w, facts, c);
        }
    }

    /* The same rows, a figure that would end past {@code w} going to a row of its own under the one it was in. */
    private List<List<Figure>> fitted(final List<List<Figure>> rows, final int w) {
        final List<List<Figure>> out = new ArrayList<>();
        for (final List<Figure> row : rows) {
            int at = 0;
            List<Figure> now = new ArrayList<>();
            for (final Figure each : row) {
                final int wide = this.widthOf(each);
                if (!now.isEmpty() && at + wide - FIGURE_GAP > w) {
                    out.add(now);
                    now = new ArrayList<>();
                    at = 0;
                }
                now.add(each);
                at += wide;
            }
            out.add(now);
        }
        return out;
    }

    private int widthOf(final Figure figure) {
        return Math.max(this.face.smallW(this.face.words(figure.name())), this.face.largeW(figure.value()))
                + FIGURE_GAP;
    }

    /* Rows of figures, each as wide as its name or its value asks and the next past it, so none runs into another. */
    private void figures(final GuiGraphics g, final int x, final int y, final List<List<Figure>> rows, final Ink c) {
        for (int i = 0; i < rows.size(); i++) {
            int at = x;
            for (final Figure each : rows.get(i)) {
                this.face.small(g, this.face.words(each.name()), at, y + i * FIGURE_ROW, c.dim());
                this.face.large(g, each.value(), at, y + i * FIGURE_ROW + 8, c.ink());
                at += this.widthOf(each);
            }
        }
    }

    private void facts(final GuiGraphics g, final int x, final int y, final int w, final List<Fact> facts,
                       final Ink c) {
        for (int i = 0; i < facts.size(); i++) {
            final Fact fact = facts.get(i);
            if (fact.name() == null) {
                this.face.small(g, this.face.cut(fact.value(), w), x, y + i * FACT, c.dim());
                continue;
            }
            final String name = this.face.words(fact.name());
            this.face.small(g, name, x, y + i * FACT, c.dim());
            final int left = Math.max(w * 54 / 100, this.face.smallW(name) + 4);
            this.face.small(g, this.face.cut(fact.value(), w - left), x + left, y + i * FACT, c.ink());
        }
    }

    private TaskGraphs.Ink chart(final Part part, final Ink c, final int paper) {
        final int[] of = c.fills().get(part);
        return new TaskGraphs.Ink(of[0], of[1], paper, c.grid(), of[0]);
    }

    private static String clock(final TaskMachine machine) {
        final int mhz = machine.data() == null ? 0 : machine.data().cpuMhz();
        return mhz >= 1_000 ? String.format(Locale.ROOT, "%.2f GHz", mhz / 1_000.0) : mhz + " MHz";
    }

    private static String gb(final double mb) {
        return GameText.resolve(FramesTaskTexts.GB.with(TaskColumns.gigabytes(mb)));
    }

    private static String upAndDown(final ProcessTablePayload.Traffic traffic) {
        return GameText.resolve(FramesTaskTexts.UP_DOWN.with(TaskColumns.tenths(traffic.sentKbps() / 1_000.0),
                TaskColumns.tenths(traffic.receivedKbps() / 1_000.0)));
    }

    private static String speed(final int kbps) {
        return kbps > 0 && kbps < KB_PER_MB / 10 ? kbps + " KB/s" : TaskColumns.tenths(kbps / (double) KB_PER_MB)
                + " MB/s";
    }

    /* What heads a part's page: its name and its own, what its graph shows and up to what, and the graph. */
    private record Head(String name, String model, Text scale, String top, Part part, TaskSeries series, int most) {
    }

    private record Figure(TextKey name, String value) {
    }

    private record Entry(Part part, int index, String name, String said, TaskSeries series, int most) {
    }

    private record Fact(@Nullable TextKey name, String value) {
    }
}
