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
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/**
 * GNOME's System Monitor, which Cinnamon ships too: three pages chosen in the middle of its title bar, the processes in
 * a table with one button to end what is picked, the machine's resources as graphs of the last minute one over another,
 * and the disks with how full each is. The graphs go on under the network with the card and with what the machine draws.
 */
@PaletteHolder
final class GnomeMonitorFace extends AbstractMonitorFace {

    /** How far the resources are scrolled, and how far they may be. */
    private int down;
    private int most;
    /* Where the pages' names stand on the title bar. */
    private int barX;
    private int barY;

    private static final int PROCESSES = 0;
    private static final int RESOURCES = 1;
    private static final int FILE_SYSTEMS = 2;
    private static final int W = 444;
    private static final int H = 282;
    private static final int TAB_W = 65;
    private static final int TAB_STEP = 67;
    private static final int TABS_H = 20;
    private static final int PAD = 14;
    private static final int FOOT_H = 22;
    private static final int GRAPH_H = 48;
    private static final int SECTION_H = 90;
    private static final int SCALE_W = 46;
    private static final int MOST_CORES = 8;
    private static final int LEAST_NETWORK = 2_000;
    private static final int KBPS_PER_MBPS = 1_000;
    private static final int PERMILLE = 1_000;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/gnome_monitor",
            new Colours(0xFFE01B24, 0xFFFF7800, 0xFFF6D32D, 0xFF33D17A, 0xFF3584E4, 0xFF9141AC, 0xFF986A44,
                    0xFF5E5C64, 0xFFC01C28, 0xFFFFFFFF));

    GnomeMonitorFace(final TaskMachine machine, final IWindow window, final boolean processes) {
        super(machine, window);
        this.keep(PROCESSES, new TaskTable(List.of(NAME, USER, CPU, ID, MEMORY, DISK, PRIORITY),
                List.of(2, 4, 1, 3, 5, 6)));
        this.turnTo(processes ? PROCESSES : RESOURCES);
    }

    @Override
    List<TextKey> pages() {
        return List.of(MonitorTexts.PROCESSES, MonitorTexts.RESOURCES, MonitorTexts.FILE_SYSTEMS);
    }

    @Override
    int defaultWidth() {
        return W;
    }

    @Override
    int defaultHeight() {
        return H;
    }

    /** Draws the three pages' names in the middle of the title bar, where the desktop gives a window that. */
    boolean title(final ShellPen pen, final int x, final int y, final int width, final int end) {
        if (!this.inTitle()) {
            return false;
        }
        this.barX = Math.max(x + 4, Math.min(end - 3 * TAB_STEP, x + (width - 3 * TAB_STEP) / 2));
        this.barY = y + (this.skin().titleHeight() - 16) / 2;
        this.tabs(pen, this.barX, this.barY, this.skin().text());
        return true;
    }

    @Override
    void scrollBy(final int rows) {
        if (this.page() == RESOURCES) {
            this.down = Math.max(0, Math.min(this.most, this.down + rows * 10));
        } else {
            super.scrollBy(rows);
        }
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final ShellPen pen = this.pen(g);
        int top = y;
        if (this.inTitle()) {
            // The bar was drawn before the page, which begins by forgetting what answered a press.
            this.answerTabs(this.barX, this.barY);
        } else {
            this.tabs(pen, x + (w - 3 * TAB_STEP) / 2, y + 2, this.skin().text());
            this.answerTabs(x + (w - 3 * TAB_STEP) / 2, y + 2);
            g.fill(x, y + TABS_H, x + w, y + TABS_H + 1, this.skin().edge());
            top = y + TABS_H + 1;
        }
        final int room = y + h - top;
        switch (this.page()) {
            case PROCESSES -> this.drawProcesses(g, pen, x, top, w, room);
            case RESOURCES -> this.drawResources(g, pen, x, top, w, room);
            default -> this.drawFileSystems(pen, x, top, w, room);
        }
    }

    /* GNOME from the Standard on puts them in its header bar; every other desktop under its title. */
    private boolean inTitle() {
        final UnixInk ink = this.skin().unixInk();
        return ink != null && ink.desk() == UnixInk.Desk.GNOME;
    }

    private void tabs(final ShellPen pen, final int x, final int y, final int ink) {
        final List<TextKey> pages = this.pages();
        for (int i = 0; i < pages.size(); i++) {
            final int left = x + i * TAB_STEP;
            final boolean on = i == this.page();
            if (on || pen.over(left, y, TAB_W, 16)) {
                pen.rect(left, y, TAB_W, 16, PagePen.mix(this.skin().windowBg(), ink, on ? 0.18 : 0.09));
            }
            final String said = ShellPen.say(pages.get(i));
            if (on) {
                pen.boldMid(pen.cutBold(said, TAB_W - 2, ShellPen.SMALL), left + TAB_W / 2F, y + 5, ink,
                        ShellPen.SMALL);
            } else {
                pen.textMid(pen.cut(said, TAB_W - 2, ShellPen.SMALL), left + TAB_W / 2F, y + 5, ink, ShellPen.SMALL);
            }
        }
    }

    private void answerTabs(final int x, final int y) {
        for (int i = 0; i < this.pages().size(); i++) {
            final int index = i;
            this.hits().add("page:" + i, x + i * TAB_STEP, y, TAB_W, 16, () -> this.turnTo(index));
        }
    }

    // Processes

    private void drawProcesses(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                               final int h) {
        final OsSkin skin = this.skin();
        final TaskTable table = this.table();
        table.render(g, this.font(), this.hits(), x, y, w, h - FOOT_H, this.mouseX(), this.mouseY(),
                table.ordered(this.found()).stream().map(TaskTable.Row::of).toList(),
                new TaskTable.Style(13, 14, SMALL, null, false, true, false, new int[0], skin.text(), skin.dim(),
                        skin.text(), skin.listSelect(), skin.listRowText(true), PagePen.mix(skin.windowBg(),
                        skin.text(), 0.06), skin.edge(), PagePen.mix(skin.windowBg(), skin.text(), 0.08),
                        PagePen.mix(skin.windowBg(), skin.text(), 0.35), skin.iconSet()),
                (graphics, hx, hy, hw, hh) -> graphics.fill(hx, hy, hx + hw, hy + hh, skin.fieldBg()),
                this.window().menu());
        final int foot = y + h - FOOT_H;
        g.fill(x, foot, x + w, foot + 1, skin.edge());
        this.field(pen, "search", x + 6, foot + 5, 120, 13);
        final boolean can = this.picked() != 0;
        final Colours c = PALETTE.get();
        final int bx = x + w - 78;
        pen.rect(bx, foot + 4, 72, 14, can ? pen.over(bx, foot + 4, 72, 14) ? c.first() : c.end()
                : PagePen.mix(skin.windowBg(), skin.text(), 0.12));
        pen.textMid(pen.cut(ShellPen.say(MonitorTexts.END_PROCESS), 68, ShellPen.SMALL), bx + 36, foot + 8.4F,
                can ? c.onEnd() : skin.dim(), ShellPen.SMALL);
        this.hits().add("end", bx, foot + 4, 72, 14, () -> {
            if (can) {
                this.window().end(this.picked());
            }
        });
    }

    /* The box that looks for a process, its lens before what is typed. */
    private void field(final ShellPen pen, final String id, final int x, final int y, final int w, final int h) {
        final OsSkin skin = this.skin();
        pen.rect(x, y, w, h, skin.fieldBg());
        pen.frame(x, y, w, h, this.seeking() ? skin.accent() : skin.edge(), ShellPen.THIN);
        pen.glyph(UnixMarks.FIND, x + 4, y + 3, skin.dim());
        final String said = this.sought();
        pen.text(said.isEmpty() && !this.seeking() ? ShellPen.say(MonitorTexts.SEARCH) : said
                + (this.seeking() ? "_" : ""), x + 15, y + 3.6F, said.isEmpty() && !this.seeking() ? skin.dim()
                : skin.text(), ShellPen.SMALL);
        this.hits().add(id, x, y, w, h, () -> this.seek(true));
    }

    // Resources

    private void drawResources(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                               final int h) {
        final TaskMachine m = this.machine();
        final Colours c = PALETTE.get();
        final MachineReadingsPayload now = m.readings().latest();
        final int sections = 3 + (m.graphics().present() ? 1 : 0) + (now == null ? 0 : 1);
        this.most = Math.max(0, sections * SECTION_H + 4 - h);
        this.down = Math.min(this.down, this.most);
        // On a window as tall as it opens the first three stand whole; the rest are under them.
        Draw.pushScissor(g, x, y, x + w, y + h);
        int at = y + 8 - this.down;
        this.cores(g, pen, x, at, w, c);
        at += SECTION_H;
        this.ground(g, pen, x, at, w, MonitorTexts.MEMORY_AND_SWAP, "100 %", "50 %", "0 %");
        final SettingsSnapshotPayload.Swap swap = m.swap();
        TaskGraphs.trace(g, x + PAD, at + 13, w - PAD - SCALE_W, GRAPH_H, m.memory(), PERMILLE, c.first());
        if (swap.sizeMb() > 0) {
            final int level = at + 13 + GRAPH_H - 2 - (GRAPH_H - 3) * swap.usedMb() / Math.max(1, swap.sizeMb());
            g.fill(x + PAD + 1, level, x + w - SCALE_W - 1, level + 1, c.fourth());
        }
        this.key(pen, x + PAD, at + 65, c.first(), MonitorTexts.MEMORY, this.say(MonitorTexts.SHARE_OF.with(
                amount(m.usedMb()), Math.round(100.0 * m.usedMb() / m.totalMb()), amount(m.totalMb()))));
        this.key(pen, x + PAD + 170, at + 65, c.fourth(), MonitorTexts.SWAP, swap.sizeMb() <= 0
                ? this.words(MonitorTexts.NO_SWAP) : this.say(MonitorTexts.OF.with(amount(swap.usedMb()),
                amount(swap.sizeMb()))));
        at += SECTION_H;
        this.network(g, pen, x, at, w, c);
        at += SECTION_H;
        if (m.graphics().present()) {
            this.card(g, pen, x, at, w, c);
            at += SECTION_H;
        }
        if (now != null) {
            this.power(g, pen, x, at, w, now, c);
        }
        Draw.popScissor(g);
        if (this.most > 0) {
            final int thumb = Math.max(12, h * h / (h + this.most));
            final int ty = y + (h - thumb) * this.down / this.most;
            pen.rect(x + w - 4, ty, 3, thumb, PagePen.mix(this.skin().windowBg(), this.skin().text(), 0.35));
            ScrollGrips.upright(g, x + w - 4, y, 3, h, ty, thumb, this.most, to -> this.down = to);
        }
    }

    private void cores(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                       final Colours c) {
        final TaskMachine m = this.machine();
        final int cores = Math.max(1, Math.min(MOST_CORES, m.processors().threads()));
        this.ground(g, pen, x, y, w, MonitorTexts.CPU, "100 %", "50 %", "0 %");
        for (int i = 0; i < cores; i++) {
            TaskGraphs.trace(g, x + PAD, y + 13, w - PAD - SCALE_W, GRAPH_H, m.core(i, cores), 100, c.core(i));
        }
        final float step = Math.min(48F, (w - PAD * 2) / (float) cores);
        for (int i = 0; i < cores; i++) {
            pen.rect(x + PAD + i * step, y + 65, 7, 7, c.core(i));
            pen.text(this.say(MonitorTexts.CPU_N.with(i + 1, m.core(i, cores).last())), x + PAD + i * step + 9,
                    y + 65.4F, this.skin().text(), ShellPen.TINY);
        }
    }

    private void network(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                         final Colours c) {
        final TaskSeries in = this.machine().received();
        final TaskSeries out = this.machine().sent();
        final int top = in.most(out.most(LEAST_NETWORK));
        this.ground(g, pen, x, y, w, MonitorTexts.NETWORK, this.say(MonitorTexts.MBPS.with(TaskColumns.tenths(
                top / (double) KBPS_PER_MBPS))), this.say(MonitorTexts.MBPS.with(TaskColumns.tenths(top
                / 2.0 / KBPS_PER_MBPS))), "0");
        TaskGraphs.trace(g, x + PAD, y + 13, w - PAD - SCALE_W, GRAPH_H, in, top, c.fifth());
        TaskGraphs.trace(g, x + PAD, y + 13, w - PAD - SCALE_W, GRAPH_H, out, top, c.end());
        this.key(pen, x + PAD, y + 65, c.fifth(), MonitorTexts.RECEIVING, this.say(MonitorTexts.MBPS.with(
                this.receiving())));
        this.key(pen, x + PAD + 170, y + 65, c.end(), MonitorTexts.SENDING, this.say(MonitorTexts.MBPS.with(
                this.sending())));
    }

    private void card(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                      final Colours c) {
        final SettingsSnapshotPayload.Gpu card = this.machine().graphics();
        this.ground(g, pen, x, y, w, MonitorTexts.GRAPHICS, "100 %", "50 %", "0 %");
        TaskGraphs.trace(g, x + PAD, y + 13, w - PAD - SCALE_W, GRAPH_H, this.machine().gpu(), 100, c.sixth());
        TaskGraphs.trace(g, x + PAD, y + 13, w - PAD - SCALE_W, GRAPH_H, this.machine().video(),
                (int) Math.max(1L, card.totalKb() / VramLedger.KB_PER_MB), c.second());
        this.key(pen, x + PAD, y + 65, c.sixth(), MonitorTexts.GRAPHICS, card.load() + "%");
        this.key(pen, x + PAD + 170, y + 65, c.second(), MonitorTexts.VIDEO_MEMORY, this.say(MonitorTexts.OF.with(
                VramLedger.label(card.usedKb()), VramLedger.label(card.totalKb()))));
    }

    private void power(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                       final MachineReadingsPayload now, final Colours c) {
        final int rating = Math.max(1, now.rating());
        this.ground(g, pen, x, y, w, now.hasTemperature() ? MonitorTexts.POWER_AND_TEMPERATURE : MonitorTexts.POWER,
                this.say(MonitorTexts.WATTS.with(rating)), this.say(MonitorTexts.WATTS.with(rating / 2)), "0");
        TaskGraphs.trace(g, x + PAD, y + 13, w - PAD - SCALE_W, GRAPH_H, TaskSeries.of(MachineReadingsView.filled(
                now.draw())), rating, c.third());
        this.key(pen, x + PAD, y + 65, c.third(), MonitorTexts.POWER, this.say(MonitorTexts.WATTS.with(
                now.drawNow())));
        if (now.hasTemperature()) {
            TaskGraphs.trace(g, x + PAD, y + 13, w - PAD - SCALE_W, GRAPH_H, TaskSeries.of(
                    MachineReadingsView.filled(now.temperature())), (int) ThermalModel.TRIP_AT, c.first());
            this.key(pen, x + PAD + 170, y + 65, c.first(), MonitorTexts.TEMPERATURE, this.say(
                    MonitorTexts.DEGREES.with(now.celsius())));
        }
    }

    /* The name of a graph, its white ground with three rules across it, and its scale down the right. */
    private void ground(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                        final TextKey name, final String top, final String middle, final String foot) {
        final OsSkin skin = this.skin();
        final int wide = w - PAD - SCALE_W;
        pen.bold(ShellPen.say(name), x + PAD, y, skin.text(), ShellPen.WORDS);
        pen.rect(x + PAD, y + 13, wide, GRAPH_H, skin.fieldBg());
        final int rule = PagePen.mix(skin.fieldBg(), skin.edge(), 0.5);
        for (int k = 1; k < 4; k++) {
            pen.rect(x + PAD, y + 13 + GRAPH_H * k / 4F, wide, ShellPen.THIN, rule);
        }
        pen.frame(x + PAD, y + 13, wide, GRAPH_H, skin.edge(), ShellPen.THIN);
        final String[] scale = {top, middle, foot};
        for (int k = 0; k < scale.length; k++) {
            pen.text(scale[k], x + w - SCALE_W + 6, y + 12 + k * (GRAPH_H - 7) / 2F, skin.dim(), ShellPen.TINY);
        }
    }

    /* What a line of the graph is, after a square of its colour, and what it reads now. */
    private void key(final ShellPen pen, final int x, final int y, final int colour, final TextKey name,
                     final String now) {
        pen.rect(x, y, 7, 7, colour);
        pen.text(ShellPen.say(name) + "  " + now, x + 11, y, this.skin().text(), ShellPen.SMALL);
    }

    // File Systems

    private void drawFileSystems(final ShellPen pen, final int x, final int y, final int w, final int h) {
        final OsSkin skin = this.skin();
        final TextKey[] heads = {MonitorTexts.DEVICE, MonitorTexts.TOTAL, MonitorTexts.AVAILABLE, MonitorTexts.USED};
        final int[] at = {x + PAD, x + w * 50 / 100, x + w * 66 / 100, x + w * 70 / 100};
        pen.rect(x, y, w, 14, skin.fieldBg());
        for (int i = 0; i < heads.length; i++) {
            if (i == 1 || i == 2) {
                pen.textTo(ShellPen.say(heads[i]), at[i], y + 4, skin.dim(), ShellPen.SMALL);
            } else {
                pen.text(ShellPen.say(heads[i]), at[i], y + 4, skin.dim(), ShellPen.SMALL);
            }
        }
        pen.rect(x, y + 14, w, ShellPen.THIN, skin.edge());
        int ry = y + 20;
        for (final SettingsSnapshotPayload.DiskUse disk : this.machine().disks()) {
            if (ry + 14 > y + h) {
                break;
            }
            final String name = this.say(disk.label());
            pen.text(pen.cut(disk.system() ? this.say(MonitorTexts.SYSTEM_DISK.with(name)) : name,
                    w * 40 / 100F, ShellPen.SMALL), at[0], ry, skin.text(), ShellPen.SMALL);
            pen.textTo(amount(disk.capMb()), at[1], ry, skin.text(), ShellPen.SMALL);
            pen.textTo(amount(Math.max(0L, disk.capMb() - disk.usedMb())), at[2], ry, skin.text(), ShellPen.SMALL);
            final float room = x + w - PAD - at[3] - 34;
            final double full = Math.min(1.0, disk.usedMb() / (double) Math.max(1L, disk.capMb()));
            pen.rect(at[3], ry + 1, room, 5, PagePen.mix(skin.windowBg(), skin.text(), 0.14));
            pen.rect(at[3], ry + 1, (float) (room * full), 5, full > 0.9 ? PALETTE.get().end() : skin.accent());
            pen.textTo(this.say(MonitorTexts.PERCENT.with(Math.round(full * 100))), x + w - PAD, ry, skin.text(),
                    ShellPen.SMALL);
            ry += 16;
        }
        final SettingsSnapshotPayload.Swap swap = this.machine().swap();
        if (swap.sizeMb() > 0 && ry + 14 <= y + h) {
            pen.text(this.words(MonitorTexts.SWAP) + "  " + swap.where(), at[0], ry, skin.dim(), ShellPen.SMALL);
            pen.textTo(amount(swap.sizeMb()), at[1], ry, skin.dim(), ShellPen.SMALL);
        }
    }

    /**
     * The colours of its lines: a core's, one after another, the red it ends a process with and sends in, and what is
     * written on that.
     */
    private record Colours(int first, int second, int third, int fourth, int fifth, int sixth, int seventh, int eighth,
                           int end, int onEnd) {

        int core(final int i) {
            return new int[] {this.first, this.second, this.third, this.fourth, this.fifth, this.sixth, this.seventh,
                this.eighth}[i % MOST_CORES];
        }
    }
}
