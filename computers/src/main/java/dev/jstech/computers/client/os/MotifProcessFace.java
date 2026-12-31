/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.CdePalette;
import dev.jstech.computers.gui.CdeScheme;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/**
 * CDE's Process Manager: the menus along its top, a field that finds a process and how often the list is taken again,
 * the processes by their numbers in a well, and along its foot how many there are and how much of the machine they have.
 * The list stands still between two samples, as it says it does.
 */
final class MotifProcessFace extends AbstractMonitorFace {

    private final ProcessGrid grid = new ProcessGrid(List.of(
            new ProcessGrid.Column(MonitorTexts.ID, 42, true, one -> Integer.toString(one.pid()),
                    Comparator.comparingInt(LiveProcess::pid)),
            new ProcessGrid.Column(MonitorTexts.PROCESS_NAME, 50, false, LiveProcess::name, TaskColumns.BY_NAME),
            new ProcessGrid.Column(MonitorTexts.OWNER, 140, false, TaskColumns::user, USER.order()),
            new ProcessGrid.Column(MonitorTexts.CPU_PERCENT, 212, true, one -> tenths(one.cpuPermille()),
                    TaskColumns.BY_CPU),
            new ProcessGrid.Column(MonitorTexts.RAM, 256, true, one -> Long.toString(one.memKb()),
                    TaskColumns.BY_MEMORY),
            new ProcessGrid.Column(MonitorTexts.SIZE, 300, true, one -> Long.toString(promisedKb(one)),
                    TaskColumns.BY_MEMORY),
            new ProcessGrid.Column(MonitorTexts.COMMAND, 312, false, MotifProcessFace::command,
                    Comparator.comparing(MotifProcessFace::command))), GRID_W, 1, CPU_COLUMN);
    private final MenuStrip menus = new MenuStrip(List.of(
            new MenuStrip.Menu(MonitorTexts.MENU_PROCESS, this::processMenu),
            new MenuStrip.Menu(MonitorTexts.MENU_VIEW, this::viewMenu),
            new MenuStrip.Menu(MonitorTexts.MENU_SAMPLING, this::samplingMenu),
            new MenuStrip.Menu(MonitorTexts.HELP, this::helpMenu)), true);
    /** Whose processes are listed. */
    private Whose whose = Whose.ALL;
    /** What the last sample took, when, and how often one is taken; 0 for one that was stopped. */
    private List<LiveProcess> sampled = List.of();
    private long sampledAt;
    private int every = 5;

    private static final int GRID_W = 417;
    private static final int CPU_COLUMN = 3;
    private static final int W = 436;
    private static final int H = 222;
    private static final int MENUS_H = 12;
    private static final int HEAD_H = 14;
    private static final int FOOT_H = 22;
    private static final int BAR_W = 10;
    private static final int METER_W = 52;
    private static final int METER_STEP = 90;
    private static final long MS_PER_SECOND = 1_000L;
    private static final List<Integer> SECONDS = List.of(1, 2, 5, 10, 30);

    /** Whose processes a list is of. */
    private enum Whose {
        ALL(MonitorTexts.ALL_PROCESSES), MINE(MonitorTexts.MY_PROCESSES), SYSTEM(MonitorTexts.SYSTEM_PROCESSES);

        private final TextKey words;

        Whose(final TextKey words) {
            this.words = words;
        }

        private boolean lists(final LiveProcess process) {
            return this == ALL || mine(process) == (this == MINE);
        }
    }

    MotifProcessFace(final TaskMachine machine, final IWindow window) {
        super(machine, window);
    }

    @Override
    TextKey title() {
        return MonitorTexts.PROCESS_MANAGER;
    }

    @Override
    List<TextKey> pages() {
        return List.of(MonitorTexts.PROCESSES);
    }

    @Override
    int defaultWidth() {
        return W;
    }

    @Override
    int defaultHeight() {
        return H;
    }

    @Override
    int minWidth() {
        return 300;
    }

    @Override
    List<String> listed() {
        return this.grid.names();
    }

    @Override
    void scrollBy(final int rows) {
        this.grid.scrollBy(rows);
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final CdePalette p = palette();
        final ShellPen pen = this.pen(g);
        this.sample(false);
        this.menus.draw(g, this.font(), this.skin(), x, y, w, MENUS_H, this.mouseX(), this.mouseY());
        this.hits().add("menus", x, y, w, MENUS_H, () -> this.unfold(y + MENUS_H));
        pen.rect(x, y + MENUS_H, w, ShellPen.THIN, p.shade());

        final int top = y + MENUS_H + 1;
        pen.text(ShellPen.say(MonitorTexts.FIND), x + 8, top + 9, p.ink(), ShellPen.SMALL);
        this.well(g, pen, "find", x + 34, top + 5, 140, 15, this.sought() + (this.seeking() ? "_" : ""), p,
                () -> this.seek(true));
        pen.textTo(ShellPen.say(MonitorTexts.SAMPLING_EVERY), x + 258, top + 9, p.ink(), ShellPen.SMALL);
        this.well(g, pen, "every", x + 262, top + 5, 34, 15, this.every == 0 ? "-" : Integer.toString(this.every), p,
                this::nextRate);
        pen.text(ShellPen.say(MonitorTexts.SECS), x + 301, top + 9, p.ink(), ShellPen.SMALL);

        final int listY = top + 26;
        final int listH = h - (listY - y) - FOOT_H;
        final int listW = w - 19;
        MotifChrome.raised(g, x + 4, listY, listW, HEAD_H, p.window(), p);
        MotifChrome.sunken(g, x + 4, listY + HEAD_H, listW, listH - HEAD_H, p.inset(), p);
        this.grid.render(pen, this.hits(), x + 6, listY, listW - 4, listH - 2, this.shown(),
                new ProcessGrid.Style(12.4F, HEAD_H + 1, p.ink(), p.ink(), p.inset(), PagePen.mix(p.inset(), p.ink(),
                        0.1), 0, ""), (hx, hw, sorted) -> { }, this::processOf, this.mouseX(), this.mouseY());
        this.bar(g, x + w - 13, listY, listH, p);
        this.foot(g, pen, x, y + h - FOOT_H, w, p);
    }

    private static CdePalette palette() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null || desktop.panelStyle() != PanelStyle.CDE ? CdeScheme.DEFAULT.colours()
                : desktop.prefs().cdePalette();
    }

    /* The file a process runs from, as its command line gives it. */
    private static String command(final LiveProcess process) {
        final String image = process.image();
        return image.startsWith("/") ? image : image.substring(image.indexOf(':') + 1);
    }

    private List<LiveProcess> shown() {
        final List<Integer> found = this.found().stream().map(LiveProcess::pid).toList();
        final boolean all = this.sought().isBlank();
        return this.sampled.stream().filter(this.whose::lists).filter(one -> all || found.contains(one.pid()))
                .toList();
    }

    /* Takes the list again once its time has come, or at once when it is asked. */
    private void sample(final boolean now) {
        final long at = System.currentTimeMillis();
        if (now || this.sampled.isEmpty() || this.every > 0 && at - this.sampledAt >= this.every * MS_PER_SECOND) {
            this.sampled = this.machine().feed().rows();
            this.sampledAt = at;
        }
    }

    private void nextRate() {
        final int at = SECONDS.indexOf(this.every);
        this.every = SECONDS.get((at + 1) % SECONDS.size());
    }

    private void well(final GuiGraphics g, final ShellPen pen, final String id, final int x, final int y, final int w,
                      final int h, final String said, final CdePalette p, final Runnable pressed) {
        MotifChrome.sunken(g, x, y, w, h, p.inset(), p);
        pen.text(pen.cut(said, w - 10, ShellPen.SMALL), x + 6, y + 4.6F, p.ink(), ShellPen.SMALL);
        this.hits().add(id, x, y, w, h, pressed);
    }

    /* Motif's bar: a trough, its two arrows, and a raised slider as long as what is in sight. */
    private void bar(final GuiGraphics g, final int x, final int y, final int h, final CdePalette p) {
        MotifChrome.sunken(g, x, y, BAR_W, h, PagePen.mix(p.window(), p.shade(), 0.35), p);
        for (int i = 0; i < 4; i++) {
            g.fill(x + BAR_W / 2 - 1 - i, y + 3 + i, x + BAR_W / 2 + 1 + i, y + 4 + i, p.window());
            g.fill(x + BAR_W / 2 - 1 - i, y + h - 4 - i, x + BAR_W / 2 + 1 + i, y + h - 3 - i, p.window());
        }
        final int room = h - 20;
        final int slider = Math.max(8, (int) (room * this.grid.inSight()));
        final int at = y + 10 + (int) ((room - slider) * Math.min(1.0, this.grid.from()
                / Math.max(0.001, 1.0 - this.grid.inSight())));
        MotifChrome.raised(g, x + 1, at, BAR_W - 2, slider, p.window(), p);
        this.hits().add("bar:up", x, y, BAR_W, at - y, () -> this.grid.scrollBy(-6));
        this.hits().add("bar:down", x, at + slider, BAR_W, y + h - at - slider, () -> this.grid.scrollBy(6));
    }

    private void foot(final GuiGraphics g, final ShellPen pen, final int x, final int y, final int w,
                      final CdePalette p) {
        final TaskMachine m = this.machine();
        final int count = this.shown().size();
        final String sorted = ShellPen.say(this.grid.sortedBy());
        pen.text(pen.cut(this.say(count == 1 ? MonitorTexts.SORTED.one().with(sorted) : MonitorTexts.SORTED.many()
                .with(count, sorted)), w - 3 * METER_STEP - 6, ShellPen.SMALL), x + 8, y + 9, p.ink(), ShellPen.SMALL);
        final double[] shares = {m.cpuNow() / 100.0, m.memoryPermille() / 1_000.0, m.swap().usedMb()
                / (double) Math.max(1, m.swap().sizeMb())};
        final TextKey[] names = {MonitorTexts.CPU, MonitorTexts.MEMORY, MonitorTexts.SWAP};
        for (int i = 0; i < names.length; i++) {
            final int left = x + w - (names.length - i) * METER_STEP + METER_STEP - METER_W - 12;
            pen.textTo(ShellPen.say(names[i]), left - 4, y + 9, p.ink(), ShellPen.SMALL);
            MotifChrome.sunken(g, left, y + 6, METER_W, 12, p.inset(), p);
            pen.rect(left + ShellPen.EDGE, y + 7.33F, (float) ((METER_W - 2.67) * Math.min(1.0, shares[i])), 9.33F,
                    p.active());
        }
    }

    // Its menus

    private void unfold(final int under) {
        final MenuStrip.Menu menu = this.menus.at(this.mouseX(), this.mouseY());
        if (menu != null) {
            this.window().unfold(menu.items().get(), this.mouseX(), under);
        }
    }

    private void processOf(final LiveProcess process, final int mx, final int my) {
        this.window().unfold(this.processMenu(), mx, my);
    }

    private List<ContextMenu.Item> processMenu() {
        final int pid = this.grid.selected();
        final boolean any = this.machine().feed().process(pid) != null;
        return List.of(new ContextMenu.Item(GameText.resolve(MonitorTexts.KILL), any, () -> this.window().end(pid)),
                new ContextMenu.Item(GameText.resolve(MonitorTexts.KILL_TREE), any,
                        () -> this.machine().feed().endTree(pid)),
                ContextMenu.Item.submenu(GameText.resolve(MonitorTexts.CHANGE_PRIORITY), UnixMonitorApp.priorities(
                        this.machine().feed(), pid, any)),
                ContextMenu.Item.separator(),
                new ContextMenu.Item(GameText.resolve(MonitorTexts.EXIT), true, () -> this.window().close()));
    }

    private List<ContextMenu.Item> viewMenu() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final Whose each : Whose.values()) {
            out.add(ContextMenu.Item.ticked(GameText.resolve(each.words), "", each == this.whose, true,
                    () -> this.whose = each));
        }
        return out;
    }

    private List<ContextMenu.Item> samplingMenu() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(new ContextMenu.Item(GameText.resolve(MonitorTexts.SAMPLE_NOW), true, () -> this.sample(true)));
        out.add(ContextMenu.Item.separator());
        for (final int seconds : SECONDS) {
            out.add(ContextMenu.Item.ticked(GameText.resolve(MonitorTexts.EVERY.with(seconds)), "",
                    seconds == this.every, true, () -> this.every = seconds));
        }
        out.add(ContextMenu.Item.ticked(GameText.resolve(MonitorTexts.STOP_SAMPLING), "", this.every == 0, true,
                () -> this.every = 0));
        return out;
    }

    private List<ContextMenu.Item> helpMenu() {
        return List.of(new ContextMenu.Item(GameText.resolve(MonitorTexts.HELP), true,
                () -> this.window().open("help_viewer")));
    }
}
