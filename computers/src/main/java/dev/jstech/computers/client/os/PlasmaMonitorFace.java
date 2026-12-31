/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.hardware.ThermalModel;
import dev.jstech.computers.operation.payload.MachineReadingsPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * KDE Plasma's System Monitor: its pages down the left, and first of them an Overview of three dials, the processors',
 * the memory's and the disk's, over the network's last minute and what is using the machine the most. Applications and
 * Processes list what runs, History keeps a graph of everything, Cards tells of the graphics card and of the neural
 * processor, and Network of the traffic and of who makes it.
 */
@PaletteHolder
final class PlasmaMonitorFace extends AbstractMonitorFace {

    private static final int OVERVIEW = 0;
    private static final int APPLICATIONS = 1;
    private static final int HISTORY = 2;
    private static final int PROCESSES = 3;
    private static final int CARDS = 4;
    private static final int W = 456;
    private static final int H = 276;
    private static final int SIDE_W = 92;
    private static final int PAGE_STEP = 21;
    private static final int DIAL_H = 112;
    private static final int GAP = 6;
    private static final int USING_STEP = 18;
    private static final int FOOT_H = 20;
    private static final int LEAST_NETWORK = 2_000;
    private static final int PERMILLE = 1_000;
    /* What a busy program takes of the processors, which fills its bar. */
    private static final double BUSY = 140.0;
    private static final double BUSY_NET = 2_000.0;
    /* How much of a graph's colour the ground under its line has. */
    private static final int FAINT = 0x40;
    private static final List<String> PICTURES = List.of("system_monitor", "files", "storage_insights", "task_manager",
            "neural_manager", "network");

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/plasma_monitor",
            new Colours(0xFF3DAEE9, 0xFF8E6AD8, 0xFFF0A030, 0xFFE8743A, 0xFF27AE60, 0xFFDA4453));

    PlasmaMonitorFace(final TaskMachine machine, final IWindow window, final boolean processes) {
        super(machine, window);
        this.keep(APPLICATIONS, new TaskTable(List.of(NAME, CPU, MEMORY, DISK), List.of(1, 2, 3)));
        this.keep(PROCESSES, new TaskTable(List.of(NAME, USER, CPU, MEMORY, THREADS, ID, PRIORITY),
                List.of(2, 3, 1, 5, 4, 6)));
        this.turnTo(processes ? PROCESSES : OVERVIEW);
    }

    @Override
    List<TextKey> pages() {
        return List.of(MonitorTexts.OVERVIEW, MonitorTexts.APPLICATIONS, MonitorTexts.HISTORY,
                MonitorTexts.PROCESSES, MonitorTexts.CARDS, MonitorTexts.NETWORK);
    }

    @Override
    int defaultWidth() {
        return W;
    }

    @Override
    int defaultHeight() {
        return H;
    }

    /** The window's name, which says the page it is on first. */
    Text named() {
        return MonitorTexts.PAGE_OF.with(this.pages().get(this.page()).text(), MonitorTexts.TITLE.text());
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final ShellPen pen = this.pen(g);
        this.drawSide(pen, x, y, h);
        final int left = x + SIDE_W + 8;
        final int wide = w - SIDE_W - 14;
        switch (this.page()) {
            case OVERVIEW -> this.drawOverview(g, pen, left, y + 6, wide, h - 14);
            case HISTORY -> this.drawHistory(g, pen, left, y + 6, wide, h - 14);
            case APPLICATIONS, PROCESSES -> this.drawTable(g, pen, x + SIDE_W, y, w - SIDE_W, h);
            case CARDS -> this.drawCards(g, pen, left, y + 6, wide, h - 14);
            default -> this.drawNetwork(g, pen, left, y + 6, wide, h - 14);
        }
    }

    private void drawSide(final ShellPen pen, final int x, final int y, final int h) {
        final OsSkin skin = this.skin();
        final Colours c = PALETTE.get();
        pen.rect(x, y, SIDE_W, h, skin.fieldBg());
        pen.rect(x + SIDE_W - ShellPen.THIN, y, ShellPen.THIN, h, skin.edge());
        for (int i = 0; i < this.pages().size(); i++) {
            final int at = y + 8 + i * PAGE_STEP;
            final int index = i;
            if (i == this.page()) {
                pen.rect(x + 3, at - 3, 86, 19, PagePen.mix(skin.fieldBg(), c.cpu(), 0.25));
                pen.frame(x + 3, at - 3, 86, 19, c.cpu(), ShellPen.THIN);
            } else if (pen.over(x + 3, at - 3, 86, 19)) {
                pen.rect(x + 3, at - 3, 86, 19, PagePen.mix(skin.fieldBg(), c.cpu(), 0.1));
            }
            this.picture(pen, ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, PICTURES.get(i)), x + 8, at - 1);
            pen.text(pen.cut(ShellPen.say(this.pages().get(i)), SIDE_W - 30, ShellPen.SMALL), x + 26, at + 3,
                    skin.text(), ShellPen.SMALL);
            this.hits().add("page:" + i, x + 3, at - 3, 86, 19, () -> this.turnTo(index));
        }
    }

    // Overview

    private void drawOverview(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                              final int h) {
        final TaskMachine m = this.machine();
        final Colours c = PALETTE.get();
        final int each = (w - 2 * GAP) / 3;
        final MachineReadingsPayload now = m.readings().latest();
        this.dial(pen, x, y, each, m.cpuNow(), now != null && now.hasTemperature()
                ? MonitorTexts.CLOCK_AND_HEAT.with(this.gigahertz(), now.celsius())
                : MonitorTexts.CLOCK.with(this.gigahertz()), MonitorTexts.CPU, c.cpu());
        this.dial(pen, x + each + GAP, y, each, Math.round(m.memoryPermille() / 10F), MonitorTexts.OF.with(
                amount(m.usedMb()), amount(m.totalMb())), MonitorTexts.MEMORY, c.memory());
        final SettingsSnapshotPayload.DiskUse disk = this.systemDisk();
        this.dial(pen, x + 2 * (each + GAP), y, each, disk == null ? 0 : (int) Math.round(100.0 * disk.usedMb()
                / Math.max(1L, disk.capMb())), disk == null ? Text.EMPTY : MonitorTexts.OF.with(
                amount(disk.usedMb()), amount(disk.capMb())), MonitorTexts.DISK, c.disk());

        final int under = y + DIAL_H + 8;
        final int room = h - DIAL_H - 8;
        if (room < 40) {
            return;
        }
        final int half = (w - GAP) / 2;
        this.box(pen, x, under, half, room, MonitorTexts.NETWORK_MBPS);
        this.traffic(g, pen, x + 8, under + 20, half - 16, room - 40);
        this.key(pen, x + 8, under + room - 13, c.cpu(), MonitorTexts.DOWN.with(this.receiving()));
        this.key(pen, x + 78, under + room - 13, c.up(), MonitorTexts.UP.with(this.sending()));
        this.box(pen, x + half + GAP, under, half, room, MonitorTexts.USING_MOST);
        this.using(pen, x + half + GAP, under, half, room, Comparator.comparingInt(LiveProcess::cpuPermille),
                one -> one.cpuPermille() / BUSY, one -> MonitorTexts.SHARE.with(tenths(one.cpuPermille())));
    }

    /* A dial of three quarters of a ring, filled as far as the figure in its middle says. */
    private void dial(final ShellPen pen, final int x, final int y, final int w, final int percent, final Text under,
                      final TextKey name, final int colour) {
        final OsSkin skin = this.skin();
        pen.rect(x, y, w, DIAL_H, skin.fieldBg());
        pen.frame(x, y, w, DIAL_H, skin.edge(), ShellPen.THIN);
        final float cx = x + w / 2F;
        final float cy = y + 56;
        DialRing.draw(pen, cx, cy, percent, colour, PagePen.mix(skin.fieldBg(), skin.text(), 0.12));
        pen.textMid(this.say(MonitorTexts.SHARE.with(percent)), cx, cy - 8, skin.text(), 2.0F);
        pen.textMid(pen.cut(this.say(under), w - 40, ShellPen.TINY), cx, cy + 10, skin.dim(), ShellPen.TINY);
        pen.boldMid(ShellPen.say(name), cx, y + 99, skin.text(), ShellPen.SMALL);
    }

    private void box(final ShellPen pen, final int x, final int y, final int w, final int h, final TextKey name) {
        pen.rect(x, y, w, h, this.skin().fieldBg());
        pen.frame(x, y, w, h, this.skin().edge(), ShellPen.THIN);
        pen.bold(pen.cutBold(ShellPen.say(name), w - 14, ShellPen.SMALL), x + 8, y + 6, this.skin().text(),
                ShellPen.SMALL);
    }

    /* What comes in, filled, and what goes out over it, against the most of the last minute. */
    private void traffic(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w, final int h) {
        final Colours c = PALETTE.get();
        final TaskSeries in = this.machine().received();
        final TaskSeries out = this.machine().sent();
        final int top = in.most(out.most(LEAST_NETWORK));
        final int rule = PagePen.mix(this.skin().fieldBg(), this.skin().text(), 0.1);
        for (int k = 1; k < 4; k++) {
            pen.rect(x, y + h * k / 4F, w, ShellPen.THIN, rule);
        }
        TaskGraphs.area(g, x, y, w, h, in, top, c.cpu(), faint(c.cpu()));
        TaskGraphs.trace(g, x, y, w, h, out, top, c.up());
    }

    private void key(final ShellPen pen, final int x, final int y, final int colour, final Text words) {
        pen.rect(x, y, 6, 6, colour);
        pen.text(this.say(words), x + 9, y, this.skin().dim(), ShellPen.SMALL);
    }

    /* The programs that take the most of something, each with a bar of how much. */
    private void using(final ShellPen pen, final int x, final int y, final int w, final int h,
                       final Comparator<LiveProcess> by, final IShare share, final IFigure figure) {
        final OsSkin skin = this.skin();
        int at = y + 20;
        for (final LiveProcess one : this.machine().feed().rows().stream().sorted(by.reversed()).toList()) {
            if (at + 14 > y + h - 4) {
                return;
            }
            TaskTable.picture(pen.graphics(), one, x + 7, at, 12, skin.iconSet());
            pen.text(pen.cut(one.name(), w - 80, ShellPen.SMALL), x + 25, at + 1, skin.text(), ShellPen.SMALL);
            final float bar = w - 74;
            pen.rect(x + 25, at + 10.67F, bar, 2, PagePen.mix(skin.fieldBg(), skin.text(), 0.12));
            pen.rect(x + 25, at + 10.67F, (float) (bar * Math.min(1.0, share.of(one))), 2, PALETTE.get().cpu());
            pen.textTo(this.say(figure.of(one)), x + w - 8, at + 3, skin.dim(), ShellPen.SMALL);
            at += USING_STEP;
        }
    }

    // Applications and Processes

    private void drawTable(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                           final int h) {
        final OsSkin skin = this.skin();
        final Colours c = PALETTE.get();
        final TaskTable table = this.table();
        final List<LiveProcess> rows = this.page() == PROCESSES ? this.found() : this.found().stream()
                .filter(one -> one.group() == ProcessDef.Group.APPS).toList();
        table.render(g, this.font(), this.hits(), x, y, w, h - FOOT_H, this.mouseX(), this.mouseY(),
                table.ordered(rows).stream().map(TaskTable.Row::of).toList(), new TaskTable.Style(13, 14, SMALL, null,
                        false, true, false, new int[0], skin.text(), skin.dim(), skin.text(), PagePen.mix(
                        skin.fieldBg(), c.cpu(), 0.35), skin.text(), PagePen.mix(skin.fieldBg(), c.cpu(), 0.12),
                        skin.edge(), skin.windowBg(), PagePen.mix(skin.windowBg(), skin.text(), 0.35),
                        skin.iconSet()),
                (graphics, hx, hy, hw, hh) -> graphics.fill(hx, hy, hx + hw, hy + hh, skin.windowBg()),
                this.window().menu());
        final int foot = y + h - FOOT_H;
        g.fill(x, foot, x + w, foot + 1, skin.edge());
        pen.rect(x + 6, foot + 4, 120, 13, skin.fieldBg());
        pen.frame(x + 6, foot + 4, 120, 13, this.seeking() ? c.cpu() : skin.edge(), ShellPen.THIN);
        pen.glyph(UnixMarks.FIND, x + 10, foot + 7, skin.dim());
        final boolean hint = this.sought().isEmpty() && !this.seeking();
        pen.text(hint ? ShellPen.say(MonitorTexts.SEARCH) : this.sought() + (this.seeking() ? "_" : ""), x + 21,
                foot + 7.6F, hint ? skin.dim() : skin.text(), ShellPen.SMALL);
        this.hits().add("search", x + 6, foot + 4, 120, 13, () -> this.seek(true));
        this.button(g, "end", x + w - 76, foot + 4, 70, 13, MonitorTexts.END_PROCESS, this.picked() != 0,
                () -> this.window().end(this.picked()));
    }

    // History

    private void drawHistory(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                             final int h) {
        final TaskMachine m = this.machine();
        final Colours c = PALETTE.get();
        final MachineReadingsPayload now = m.readings().latest();
        final int half = (w - GAP) / 2;
        final int tall = (h - 2 * GAP) / 3;
        this.past(g, pen, x, y, half, tall, MonitorTexts.CPU, m.cpu(), 100, c.cpu(),
                this.say(MonitorTexts.SHARE.with(m.cpuNow())));
        this.past(g, pen, x + half + GAP, y, half, tall, MonitorTexts.MEMORY, m.memory(), PERMILLE, c.memory(),
                amount(m.usedMb()));
        this.past(g, pen, x, y + tall + GAP, half, tall, MonitorTexts.DISK, m.disk(), 100, c.disk(),
                this.say(MonitorTexts.SHARE.with(this.diskNow())));
        this.past(g, pen, x + half + GAP, y + tall + GAP, half, tall, MonitorTexts.NETWORK, m.network(),
                m.network().most(LEAST_NETWORK), c.up(), this.say(MonitorTexts.MBPS.with(this.receiving())));
        if (now == null) {
            return;
        }
        final int last = y + 2 * (tall + GAP);
        this.past(g, pen, x, last, half, tall, MonitorTexts.POWER, TaskSeries.of(MachineReadingsView.filled(
                now.draw())), Math.max(1, now.rating()), c.power(), this.say(MonitorTexts.WATTS.with(
                now.drawNow())));
        if (now.hasTemperature()) {
            this.past(g, pen, x + half + GAP, last, half, tall, MonitorTexts.TEMPERATURE, TaskSeries.of(
                    MachineReadingsView.filled(now.temperature())), (int) ThermalModel.TRIP_AT, c.heat(),
                    this.say(MonitorTexts.DEGREES.with(now.celsius())));
        }
    }

    private void past(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w, final int h,
                      final TextKey name, final TaskSeries series, final int most, final int colour,
                      final String now) {
        this.box(pen, x, y, w, h, name);
        pen.textTo(now, x + w - 8, y + 6, this.skin().dim(), ShellPen.SMALL);
        TaskGraphs.area(g, x + 8, y + 17, w - 16, h - 24, series, most, colour, faint(colour));
        pen.rect(x + 8, y + h - 7, w - 16, ShellPen.THIN, PagePen.mix(this.skin().fieldBg(), this.skin().text(), 0.2));
    }

    private static int faint(final int colour) {
        return FAINT << 24 | colour & 0xFFFFFF;
    }

    // Cards

    private void drawCards(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                           final int h) {
        final TaskMachine m = this.machine();
        final Colours c = PALETTE.get();
        final SettingsSnapshotPayload.Gpu card = m.graphics();
        final int npu = m.processors().npuTops();
        final int tall = npu > 0 ? (h - GAP) / 2 : h;
        if (card.present()) {
            final int half = (w - GAP) / 2;
            this.past(g, pen, x, y, half, tall, MonitorTexts.GRAPHICS, m.gpu(), 100, c.memory(),
                    this.say(MonitorTexts.SHARE.with(card.load())));
            this.past(g, pen, x + half + GAP, y, half, tall, MonitorTexts.VIDEO_MEMORY, m.video(),
                    (int) Math.max(1L, card.totalKb() / VramLedger.KB_PER_MB), c.disk(), this.say(MonitorTexts.OF.with(
                            VramLedger.label(card.usedKb()), VramLedger.label(card.totalKb()))));
        } else {
            this.box(pen, x, y, w, Math.min(tall, 40), MonitorTexts.GRAPHICS);
            pen.text(ShellPen.say(MonitorTexts.NO_CARD), x + 8, y + 20, this.skin().dim(), ShellPen.SMALL);
        }
        if (npu > 0) {
            this.past(g, pen, x, y + tall + GAP, w, tall, MonitorTexts.NEURAL, m.npu(), 100, c.power(),
                    this.say(MonitorTexts.SHARE.with(m.npuNow())) + "  " + this.say(MonitorTexts.TOPS.with(npu)));
        }
    }

    // Network

    private void drawNetwork(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                             final int h) {
        final Colours c = PALETTE.get();
        final int top = h * 55 / 100;
        this.box(pen, x, y, w, top, MonitorTexts.NETWORK_MBPS);
        this.traffic(g, pen, x + 8, y + 20, w - 16, top - 40);
        this.key(pen, x + 8, y + top - 13, c.cpu(), MonitorTexts.DOWN.with(this.receiving()));
        this.key(pen, x + 98, y + top - 13, c.up(), MonitorTexts.UP.with(this.sending()));
        this.box(pen, x, y + top + GAP, w, h - top - GAP, MonitorTexts.USING_NETWORK);
        this.using(pen, x, y + top + GAP, w, h - top - GAP, Comparator.comparingInt(LiveProcess::netKbps),
                one -> one.netKbps() / BUSY_NET, one -> MonitorTexts.MBPS.with(TaskColumns.tenths(
                        one.netKbps() / 1_000.0)));
    }

    private void picture(final ShellPen pen, final ResourceLocation program, final float x, final float y) {
        final GuiGraphics g = pen.graphics();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(0.87F, 0.87F, 1);
        ProgramIcons.draw(g, 0, 0, ProgramIcons.SIZE, ProgramIcons.SIZE, program, this.skin().iconSet());
        g.pose().popPose();
    }

    /** How much of a machine a process takes of the thing a list is about, from 0 to 1. */
    private interface IShare {
        double of(LiveProcess process);
    }

    /** What it takes of it, as it is written. */
    private interface IFigure {
        Text of(LiveProcess process);
    }

    /**
     * The colours of its dials and graphs: the processors' and what comes in, the memory's, the disk's, what goes out,
     * what the machine draws, and its heat.
     */
    private record Colours(int cpu, int memory, int disk, int up, int power, int heat) {
    }
}
