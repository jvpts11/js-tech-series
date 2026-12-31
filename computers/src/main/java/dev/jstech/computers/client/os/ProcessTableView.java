/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.gui.layout.ProcessTableLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.ProcessCommandPayload;
import dev.jstech.computers.operation.payload.desktop.ProcessTablePayload;
import dev.jstech.computers.operation.payload.desktop.RequestProcessTablePayload;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The processes a task manager lists, as each system's own draws them (computers/docs/design/operating-systems.md):
 * Frames 10's and 11's Processes in their three groups with a column per resource, each headed by its total and tinted
 * by how busy a cell is, and their Details with End task, End process tree and Set priority; Frames XP's image names;
 * GNOME System Monitor's tree; the users and what starts with the system. A critical process is asked about before it
 * is ended, as Frames asks. The processes come a page at a time, only while a task manager asks for them.
 */
@PaletteHolder
@TextHolder
final class ProcessTableView {

    private final IHostAddress host;
    private final ContextMenu menu = new ContextMenu(110, 11);
    @Nullable
    private ProcessTablePayload table;
    private int selectedPid;
    private int scroll;
    private boolean allUsers = true;
    private boolean abandonTicked;
    /* Where each row was drawn last, by its top, and the box of each button, for a click to land where it was drawn. */
    private final List<int[]> rowBoxes = new ArrayList<>();
    private final List<Integer> rowPids = new ArrayList<>();
    /** The name on each row drawn, for a test to find a process by it. */
    private final List<String> rowNames = new ArrayList<>();
    @Nullable
    private int[] endBox;
    @Nullable
    private int[] tickBox;
    @Nullable
    private int[] shutDownBox;
    @Nullable
    private int[] cancelBox;
    @Nullable
    private int[] allUsersBox;
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    private static final int ROW_H = 10;
    private static final int HEAD_H = 18;
    private static final int PERMILLE = 1_000;
    /* How many tints a busy cell turns through, the palette's heat1 to heat5. */
    private static final int HEAT_STEPS = 5;
    /** The heat a busy cell is tinted with, as the approved pictures draw it, and the words on it. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/task_manager_processes",
            new Colours(0xFFFFF9E5, 0xFFFFF1C4, 0xFFFFE39B, 0xFFFFD280, 0xFFF9B65C, 0xFFE5E5E5, 0xFF000000,
                    0xFF6C6C6C));

    private static final TextKey APPS = TextKey.of("jsc.task_manager.proc.apps", "Apps (%s)");
    private static final TextKey BACKGROUND = TextKey.of("jsc.task_manager.proc.background",
            "Background processes (%s)");
    private static final TextKey FRAMES_PROCESSES = TextKey.of("jsc.task_manager.proc.system",
            "Frames processes (%s)");
    private static final TextKey NAME = TextKey.of("jsc.task_manager.proc.name", "Name");
    private static final TextKey STATUS = TextKey.of("jsc.task_manager.proc.status", "Status");
    private static final TextKey CPU = TextKey.of("jsc.task_manager.proc.cpu", "CPU");
    private static final TextKey MEMORY = TextKey.of("jsc.task_manager.proc.memory", "Memory");
    private static final TextKey DISK = TextKey.of("jsc.task_manager.proc.disk", "Disk");
    private static final TextKey NETWORK = TextKey.of("jsc.task_manager.proc.network", "Network");
    private static final TextKey GPU = TextKey.of("jsc.task_manager.proc.gpu", "GPU");
    private static final TextKey POWER = TextKey.of("jsc.task_manager.proc.power", "Power usage");
    private static final TextKey PID = TextKey.of("jsc.task_manager.proc.pid", "PID");
    private static final TextKey USER = TextKey.of("jsc.task_manager.proc.user", "User name");
    private static final TextKey DESCRIPTION = TextKey.of("jsc.task_manager.proc.description", "Description");
    private static final TextKey RUNNING = TextKey.of("jsc.task_manager.proc.running", "Running");
    private static final TextKey IMAGE = TextKey.of("jsc.task_manager.proc.image", "Image Name");
    private static final TextKey MEM_USAGE = TextKey.of("jsc.task_manager.proc.mem_usage", "Mem Usage");
    private static final TextKey ALL_USERS = TextKey.of("jsc.task_manager.proc.all_users",
            "Show processes from all users");
    private static final TextKey END_PROCESS = TextKey.of("jsc.task_manager.proc.end_process", "End Process");
    private static final TextKey END_TASK = TextKey.of("jsc.task_manager.proc.end_task", "End task");
    private static final TextKey END_TREE = TextKey.of("jsc.task_manager.proc.end_tree", "End process tree");
    private static final TextKey SET_PRIORITY = TextKey.of("jsc.task_manager.proc.set_priority", "Set priority");
    private static final TextKey PROCESS_NAME = TextKey.of("jsc.task_manager.proc.process_name", "Process Name");
    private static final TextKey ID = TextKey.of("jsc.task_manager.proc.id", "ID");
    private static final TextKey PERCENT_CPU = TextKey.of("jsc.task_manager.proc.percent_cpu", "% CPU");
    static final TextKey ASK_TITLE = TextKey.of("jsc.task_manager.proc.ask_title",
            "Do you want to end the system process \"%s\"?");
    static final TextKey ASK_TEXT = TextKey.of("jsc.task_manager.proc.ask_text",
            "Ending this process will shut down the operating system immediately. You will lose all unsaved data."
                    + " Are you sure you want to continue?");
    static final TextKey ABANDON = TextKey.of("jsc.task_manager.proc.abandon",
            "Abandon unsaved data and shut down.");
    static final TextKey SHUT_DOWN = TextKey.of("jsc.task_manager.proc.shut_down", "Shut down");
    static final TextKey CANCEL = TextKey.of("jsc.task_manager.proc.cancel", "Cancel");
    private static final TextKey USERS_ROW = TextKey.of("jsc.task_manager.proc.users_row", "%s (%s)");
    private static final TextKey STARTUP_NONE = TextKey.of("jsc.task_manager.proc.startup_none",
            "There are no startup items to display.");
    private static final TextKey POWER_VERY_LOW = TextKey.of("jsc.task_manager.proc.power.very_low", "Very low");
    private static final TextKey POWER_LOW = TextKey.of("jsc.task_manager.proc.power.low", "Low");
    private static final TextKey POWER_MODERATE = TextKey.of("jsc.task_manager.proc.power.moderate", "Moderate");
    private static final TextKey POWER_HIGH = TextKey.of("jsc.task_manager.proc.power.high", "High");
    private static final TextKey POWER_VERY_HIGH = TextKey.of("jsc.task_manager.proc.power.very_high", "Very high");
    static final TextKey PRIORITY_REALTIME = TextKey.of("jsc.task_manager.proc.priority.realtime",
            "Realtime");
    static final TextKey PRIORITY_HIGH = TextKey.of("jsc.task_manager.proc.priority.high", "High");
    static final TextKey PRIORITY_ABOVE = TextKey.of("jsc.task_manager.proc.priority.above_normal",
            "Above normal");
    static final TextKey PRIORITY_NORMAL = TextKey.of("jsc.task_manager.proc.priority.normal", "Normal");
    static final TextKey PRIORITY_BELOW = TextKey.of("jsc.task_manager.proc.priority.below_normal",
            "Below normal");
    static final TextKey PRIORITY_LOW = TextKey.of("jsc.task_manager.proc.priority.low", "Low");
    /* Power usage's words, by step. */
    private static final Map<LiveProcess.PowerUse, TextKey> POWER_WORDS = new EnumMap<>(Map.of(
            LiveProcess.PowerUse.VERY_LOW, POWER_VERY_LOW, LiveProcess.PowerUse.LOW, POWER_LOW,
            LiveProcess.PowerUse.MODERATE, POWER_MODERATE, LiveProcess.PowerUse.HIGH, POWER_HIGH,
            LiveProcess.PowerUse.VERY_HIGH, POWER_VERY_HIGH));
    /* Set priority's choices, top to bottom. */
    private static final Map<ProcessFigures.Priority, TextKey> PRIORITY_WORDS = new EnumMap<>(Map.of(
            ProcessFigures.Priority.REALTIME, PRIORITY_REALTIME, ProcessFigures.Priority.HIGH, PRIORITY_HIGH,
            ProcessFigures.Priority.ABOVE_NORMAL, PRIORITY_ABOVE, ProcessFigures.Priority.NORMAL, PRIORITY_NORMAL,
            ProcessFigures.Priority.BELOW_NORMAL, PRIORITY_BELOW, ProcessFigures.Priority.LOW, PRIORITY_LOW));
    /* Frames XP's last line: what is left of the processors, and whose it is. */
    static final String IDLE_PROCESS = "System Idle Process";
    private static final String IDLE_USER = "SYSTEM";
    /* The groups of Frames' Processes page in their order, each with its heading. */
    private static final Map<ProcessDef.Group, TextKey> GROUPS = new EnumMap<>(Map.of(ProcessDef.Group.APPS, APPS,
            ProcessDef.Group.BACKGROUND, BACKGROUND, ProcessDef.Group.SYSTEM, FRAMES_PROCESSES));

    ProcessTableView(final IHostAddress host) {
        this.host = host;
    }

    /** A page of the machine's processes, as it now stands. */
    void accept(final ProcessTablePayload page) {
        if (page.hostPos().equals(host)) {
            this.table = page;
            if (page.askPid() != 0) {
                abandonTicked = false;
            }
        }
    }

    /** Asks the machine for the page in sight, as the task manager draws it. */
    void ask() {
        PacketDistributor.sendToServer(new RequestProcessTablePayload(host, pageOffset()));
    }

    /** Whether the machine has sent its processes at all. */
    boolean ready() {
        return table != null;
    }

    /** The machine's totals as it last sent them, or null before it has. */
    @Nullable
    ProcessTablePayload.Totals totals() {
        return table == null ? null : table.totals();
    }

    /** Frames 10's and 11's Processes: the three groups, a column per resource, each headed by its total. */
    void renderGrouped(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                       final int w, final int h, final int mx, final int my) {
        begin(x, y, w, h);
        final ProcessTablePayload up = table;
        if (up == null) {
            return;
        }
        // A narrow page gives up its least needed columns rather than the name's room (ProcessTableLayout).
        final int[] col = ProcessTableLayout.grouped(w);
        for (int i = 0; i < col.length; i++) {
            col[i] = col[i] < 0 ? -1 : x + col[i];
        }
        final Colours c = PALETTE.get();
        final ProcessTablePayload.Totals totals = up.totals();
        header(g, font, skin, col, y, new String[] {GameText.resolve(NAME), GameText.resolve(STATUS),
                percent(totals.cpuPermille()) + " " + GameText.resolve(CPU),
                percent(totals.memPermille()) + " " + GameText.resolve(MEMORY),
                percent(totals.diskPermille()) + " " + GameText.resolve(DISK),
                percent(Math.min(1_000, totals.netKbps() / 100)) + " " + GameText.resolve(NETWORK),
                percent(totals.gpuPermille()) + " " + GameText.resolve(GPU), GameText.resolve(POWER)}, w);
        int ry = y + HEAD_H;
        int shown = 0;
        // The page holds the rows from its offset on: the scroll is counted from there.
        final int skip = Math.max(0, scroll - up.offset());
        for (final ProcessDef.Group group : ProcessDef.Group.values()) {
            final List<LiveProcess> rows = inGroup(up.rows(), group);
            if (rows.isEmpty()) {
                continue;
            }
            if (shown++ >= skip && ry + ROW_H <= y + h) {
                Texts.small(g, font, "v " + GameText.resolve(GROUPS.get(group).with(rows.size())), x + 2, ry + 2,
                        skin.text());
                ry += ROW_H;
            }
            for (final LiveProcess p : rows) {
                if (shown++ < skip || ry + ROW_H > y + h) {
                    continue;
                }
                row(g, skin, x, ry, w, p, mx, my);
                groupedRow(g, font, skin, c, col, x + w, ry, p);
                ry += ROW_H;
            }
        }
        renderMenu(g, font, skin, mx, my);
        renderAsk(g, font, skin, x, y, w, h);
    }

    /* One process on the Processes page: its name, then each column the page's width kept, a load drawn as heat. */
    private void groupedRow(final GuiGraphics g, final Font font, final OsSkin skin, final Colours c, final int[] col,
                            final int end, final int ry, final LiveProcess p) {
        final int textY = ry + 2;
        Texts.small(g, font, "> " + Texts.clip(font, shownName(p), ProcessTableLayout.next(col, ProcessTableLayout.NAME,
                end) - col[0] - 14), col[0] + 4, textY, skin.text());
        heatColumn(g, c, col, end, ProcessTableLayout.CPU, ry, p.cpuPermille());
        Texts.small(g, font, percent(p.cpuPermille()), col[ProcessTableLayout.CPU], textY, skin.text());
        Texts.small(g, font, megabytes(p.memKb()), col[ProcessTableLayout.MEMORY], textY, skin.text());
        if (col[ProcessTableLayout.DISK] >= 0) {
            heatColumn(g, c, col, end, ProcessTableLayout.DISK, ry, p.diskKbps());
            Texts.small(g, font, thousandths(p.diskKbps()) + " MB/s", col[ProcessTableLayout.DISK], textY, skin.text());
        }
        if (col[ProcessTableLayout.NETWORK] >= 0) {
            Texts.small(g, font, thousandths(p.netKbps()) + " Mbps", col[ProcessTableLayout.NETWORK], textY,
                    skin.text());
        }
        if (col[ProcessTableLayout.GPU] >= 0) {
            heatColumn(g, c, col, end, ProcessTableLayout.GPU, ry, p.gpuPermille());
            Texts.small(g, font, percent(p.gpuPermille()), col[ProcessTableLayout.GPU], textY, skin.text());
        }
        if (col[ProcessTableLayout.POWER] >= 0) {
            Texts.small(g, font, GameText.resolve(POWER_WORDS.get(p.power())), col[ProcessTableLayout.POWER], textY,
                    skin.text());
        }
    }

    /* The heat behind column {@code column} of a row, as wide as the column runs. */
    private static void heatColumn(final GuiGraphics g, final Colours c, final int[] col, final int end,
                                   final int column, final int ry, final int load) {
        heat(g, c, col[column] - 2, ry, ProcessTableLayout.next(col, column, end) - col[column] - 2, load);
    }

    /** Frames 10's and 11's Details: every process by its file, with its number, user, CPU, memory and description. */
    void renderDetails(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                       final int w, final int h, final int mx, final int my) {
        begin(x, y, w, h);
        final ProcessTablePayload up = table;
        if (up == null) {
            return;
        }
        final int[] col = {x + 2, x + w / 3, x + w / 3 + 26, x + w / 3 + 64, x + w / 2 + 36, x + w / 2 + 58,
                x + w / 2 + 104};
        header(g, font, skin, col, y, new String[] {GameText.resolve(NAME), GameText.resolve(PID),
                GameText.resolve(STATUS), GameText.resolve(USER), GameText.resolve(CPU), GameText.resolve(MEMORY),
                GameText.resolve(DESCRIPTION)}, w);
        int ry = y + HEAD_H;
        final List<LiveProcess> rows = new ArrayList<>(up.rows());
        rows.sort((a, b) -> a.image().compareToIgnoreCase(b.image()));
        for (int i = first(up, rows.size()); i < rows.size() && ry + ROW_H <= y + h; i++) {
            final LiveProcess p = rows.get(i);
            row(g, skin, x, ry, w, p, mx, my);
            Texts.small(g, font, Texts.clip(font, fileOf(p), col[1] - col[0] - 4), col[0], ry + 2, skin.text());
            Texts.small(g, font, String.valueOf(p.pid()), col[1], ry + 2, skin.text());
            Texts.small(g, font, GameText.resolve(RUNNING), col[2], ry + 2, skin.text());
            Texts.small(g, font, Texts.clip(font, p.user(), col[4] - col[3] - 4), col[3], ry + 2, skin.text());
            Texts.small(g, font, String.format(Locale.ROOT, "%02d", Math.min(99, p.cpuPermille() / 10)), col[4],
                    ry + 2, skin.text());
            Texts.small(g, font, String.format(Locale.ROOT, "%,d K", p.memKb()), col[5], ry + 2, skin.text());
            Texts.small(g, font, Texts.clip(font, p.description(), x + w - col[6] - 2), col[6], ry + 2,
                    skin.text());
            ry += ROW_H;
        }
        renderMenu(g, font, skin, mx, my);
        renderAsk(g, font, skin, x, y, w, h);
    }

    /** Frames XP's Processes: image name, user, CPU and memory, the player's own or everyone's, End Process. */
    void renderImages(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                      final int w, final int h, final int mx, final int my) {
        begin(x, y, w, h);
        final ProcessTablePayload up = table;
        if (up == null) {
            return;
        }
        final int listH = h - 30;
        final int[] col = {x + 2, x + w / 2, x + w - 74, x + w - 44};
        header(g, font, skin, col, y, new String[] {GameText.resolve(IMAGE), GameText.resolve(USER),
                GameText.resolve(CPU), GameText.resolve(MEM_USAGE)}, w);
        int ry = y + HEAD_H;
        int idle = PERMILLE;
        for (final LiveProcess p : up.rows()) {
            idle -= p.cpuPermille();
        }
        final List<LiveProcess> rows = new ArrayList<>();
        for (final LiveProcess p : up.rows()) {
            if (allUsers || ProcessDef.PLAYER.equals(p.user())) {
                rows.add(p);
            }
        }
        for (int i = first(up, rows.size()); i < rows.size() && ry + ROW_H <= y + listH; i++) {
            final LiveProcess p = rows.get(i);
            row(g, skin, x, ry, w, p, mx, my);
            Texts.small(g, font, Texts.clip(font, p.image(), col[1] - col[0] - 4), col[0], ry + 2, skin.text());
            Texts.small(g, font, Texts.clip(font, p.user(), col[2] - col[1] - 4), col[1], ry + 2, skin.text());
            Texts.small(g, font, String.format(Locale.ROOT, "%02d", Math.min(99, p.cpuPermille() / 10)), col[2],
                    ry + 2, skin.text());
            Texts.small(g, font, String.format(Locale.ROOT, "%,d K", p.memKb()), col[3], ry + 2, skin.text());
            ry += ROW_H;
        }
        if (allUsers && ry + ROW_H <= y + listH) {
            Texts.small(g, font, IDLE_PROCESS, col[0], ry + 2, skin.text());
            Texts.small(g, font, IDLE_USER, col[1], ry + 2, skin.text());
            Texts.small(g, font, String.format(Locale.ROOT, "%02d", Math.max(0, idle) / 10), col[2], ry + 2,
                    skin.text());
        }
        final int by = y + h - 13;
        allUsersBox = new int[] {x + 2, by + 2, 8, 8};
        skin.field(g, x + 2, by + 2, 8, 8, false);
        if (allUsers) {
            g.fill(x + 4, by + 4, x + 8, by + 8, skin.text());
        }
        Texts.small(g, font, GameText.resolve(ALL_USERS), x + 14, by + 3, skin.text());
        endBox = new int[] {x + w - 58, by, 56, 12};
        skin.button(g, font, x + w - 58, by, 56, 12, GameText.resolve(END_PROCESS), false, false, false);
        // The right button's menu and the critical question are drawn on every form that takes their clicks.
        renderMenu(g, font, skin, mx, my);
        renderAsk(g, font, skin, x, y, w, h);
    }

    /** GNOME System Monitor's Processes: all of them as a tree from the first process down. */
    void renderTree(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                    final int w, final int h, final int mx, final int my) {
        begin(x, y, w, h);
        final ProcessTablePayload up = table;
        if (up == null) {
            return;
        }
        final int listH = h - 18;
        final int[] col = {x + 2, x + w - 150, x + w - 100, x + w - 70, x + w - 40};
        header(g, font, skin, col, y, new String[] {GameText.resolve(PROCESS_NAME), GameText.resolve(USER),
                GameText.resolve(PERCENT_CPU), GameText.resolve(ID), GameText.resolve(MEMORY)}, w);
        final List<Indented> ordered = new ArrayList<>();
        final Map<Integer, List<LiveProcess>> children = new HashMap<>();
        for (final LiveProcess p : up.rows()) {
            children.computeIfAbsent(p.ppid(), any -> new ArrayList<>()).add(p);
        }
        walk(children, 0, 0, ordered);
        int ry = y + HEAD_H;
        for (int i = first(up, ordered.size()); i < ordered.size() && ry + ROW_H <= y + listH; i++) {
            final LiveProcess p = ordered.get(i).process();
            row(g, skin, x, ry, w, p, mx, my);
            final int indent = ordered.get(i).depth() * 6;
            Texts.small(g, font, Texts.clip(font, shownName(p), col[1] - col[0] - indent - 4), col[0] + indent, ry + 2,
                    skin.text());
            Texts.small(g, font, Texts.clip(font, p.user(), col[2] - col[1] - 4), col[1], ry + 2, skin.text());
            Texts.small(g, font, String.valueOf(p.cpuPermille() / 10), col[2], ry + 2, skin.text());
            Texts.small(g, font, String.valueOf(p.pid()), col[3], ry + 2, skin.text());
            Texts.small(g, font, megabytes(p.memKb()), col[4], ry + 2, skin.text());
            ry += ROW_H;
        }
        final int by = y + h - 14;
        endBox = new int[] {x + w - 64, by, 62, 12};
        skin.button(g, font, x + w - 64, by, 62, 12, GameText.resolve(END_PROCESS), false, false, false);
        renderMenu(g, font, skin, mx, my);
        renderAsk(g, font, skin, x, y, w, h);
    }

    /** Frames' Users: whoever runs processes, with what they use between them. */
    void renderUsers(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                     final int w, final int h) {
        begin(x, y, w, h);
        final ProcessTablePayload up = table;
        if (up == null) {
            return;
        }
        int cpu = 0;
        long mem = 0;
        int count = 0;
        for (final LiveProcess p : up.rows()) {
            if (ProcessDef.PLAYER.equals(p.user())) {
                cpu += p.cpuPermille();
                mem += p.memKb();
                count++;
            }
        }
        final int[] col = {x + 2, x + w - 120, x + w - 60};
        header(g, font, skin, col, y, new String[] {GameText.resolve(USER), GameText.resolve(CPU),
                GameText.resolve(MEMORY)}, w);
        Texts.small(g, font, GameText.resolve(USERS_ROW.with(ProcessDef.PLAYER, count)), col[0], y + HEAD_H + 2,
                skin.text());
        Texts.small(g, font, percent(cpu), col[1], y + HEAD_H + 2, skin.text());
        Texts.small(g, font, megabytes(mem), col[2], y + HEAD_H + 2, skin.text());
        renderAsk(g, font, skin, x, y, w, h);
    }

    /** For a page that reads the totals and draws no rows: what another page drew takes no clicks here. */
    void forget(final int x, final int y, final int w) {
        begin(x, y, w, 0);
    }

    /** Frames' Startup: nothing of the player's starts with the system on these machines. */
    void renderStartup(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                       final int w) {
        // No rows here: the last page's boxes go, so a click on this page picks nothing it does not show.
        begin(x, y, w, 0);
        Texts.small(g, font, GameText.resolve(STARTUP_NONE), x + 4, y + 6, skin.dim());
    }

    /**
     * A click on the list: picks a row, the right button opening its menu on Frames' Details; End and the critical
     * question's buttons send their commands. Returns whether it took the click.
     */
    boolean click(final double mx, final double my, final int button, final int page) {
        if (table == null) {
            return false;
        }
        if (menu.isOpen()) {
            menu.mouseClicked(mx, my, button);
            return true;
        }
        // The question takes the clicks only where it is drawn: a form without it is never left stuck.
        if (table.askPid() != 0 && cancelBox != null) {
            if (in(tickBox, mx, my)) {
                abandonTicked = !abandonTicked;
            } else if (in(shutDownBox, mx, my) && abandonTicked) {
                send(table.askPid(), ProcessCommandPayload.ACTION_END_CONFIRMED, "");
            } else if (in(cancelBox, mx, my)) {
                table = new ProcessTablePayload(table.hostPos(), table.offset(), table.total(), table.totals(),
                        table.cores(), 0, table.rows());
            }
            return true;
        }
        if (in(allUsersBox, mx, my)) {
            allUsers = !allUsers;
            return true;
        }
        if (in(endBox, mx, my)) {
            endSelected(false);
            return true;
        }
        for (int i = 0; i < rowBoxes.size(); i++) {
            if (in(rowBoxes.get(i), mx, my)) {
                selectedPid = rowPids.get(i);
                if (button == 1) {
                    openMenu((int) mx, (int) my);
                }
                return true;
            }
        }
        return mx >= lastX && mx < lastX + lastW && my >= lastY && my < lastY + lastH;
    }

    /** The process picked, how far down the table is, and whose processes it lists. */
    void shares(final SharedFields fields) {
        fields.number("process", () -> this.selectedPid, told -> this.selectedPid = Math.max(0, told))
                .number("processes_from", () -> this.scroll, told -> this.scroll = Math.max(0, told))
                .on("all_users", () -> this.allUsers, told -> this.allUsers = told);
    }

    /** Ends the picked process: Frames' End task, or End process tree with its children. */
    void endSelected(final boolean tree) {
        if (selectedPid == 0) {
            return;
        }
        // A window the player opened is the desktop's: it is closed there, as its own close box closes it.
        final LiveProcess picked = picked();
        if (picked != null && picked.group() == ProcessDef.Group.APPS && picked.role() == ProcessDef.Role.NONE) {
            ActiveDesktop.requestClose(picked.name());
            selectedPid = 0;
            return;
        }
        send(selectedPid, tree ? ProcessCommandPayload.ACTION_END_TREE : ProcessCommandPayload.ACTION_END, "");
    }

    /** Whether a process is picked that can be ended. */
    boolean hasSelection() {
        return selectedPid != 0;
    }

    /** Where the row of the process named {@code name} was last drawn, desktop-local; null when it was not drawn. */
    @Nullable
    int[] rowPointOf(final String name) {
        for (int i = 0; i < rowNames.size(); i++) {
            if (rowNames.get(i).equals(name)) {
                final int[] box = rowBoxes.get(i);
                return new int[] {box[0] + 20, box[1] + ROW_H / 2};
            }
        }
        return null;
    }

    /** Turns the wheel over the list. */
    void scrollBy(final int rows) {
        final int total = table == null ? 0 : table.total();
        scroll = Math.max(0, Math.min(Math.max(0, total - 1), scroll + rows));
    }

    /* The process picked, as the page last listed it; null when it is no longer listed. */
    @Nullable
    private LiveProcess picked() {
        if (table == null) {
            return null;
        }
        for (final LiveProcess process : table.rows()) {
            if (process.pid() == selectedPid) {
                return process;
            }
        }
        return null;
    }

    private void begin(final int x, final int y, final int w, final int h) {
        lastX = x;
        lastY = y;
        lastW = w;
        lastH = h;
        rowBoxes.clear();
        rowPids.clear();
        rowNames.clear();
        endBox = null;
        allUsersBox = null;
        tickBox = null;
        shutDownBox = null;
        cancelBox = null;
    }

    private int pageOffset() {
        return scroll / ProcessTablePayload.PAGE * ProcessTablePayload.PAGE;
    }

    /* The first row of the page to draw: the scroll counted from where the page starts, within its rows. */
    private int first(final ProcessTablePayload up, final int size) {
        return Math.max(0, Math.min(size, scroll - up.offset()));
    }

    /* A row's ground: the selection's tint, or the hover's, and where it was drawn. */
    private void row(final GuiGraphics g, final OsSkin skin, final int x, final int ry, final int w,
                     final LiveProcess p, final int mx, final int my) {
        if (p.pid() == selectedPid) {
            g.fill(x, ry, x + w, ry + ROW_H, Tones.of(skin).chosen());
        } else if (mx >= x && mx < x + w && my >= ry && my < ry + ROW_H) {
            g.fill(x, ry, x + w, ry + ROW_H, skin.listHover());
        }
        rowBoxes.add(new int[] {x, ry, w, ROW_H});
        rowPids.add(p.pid());
        rowNames.add(shownName(p));
    }

    /*
     * The name a process is listed by: a window the player opened is kept under its program's key, and is listed by
     * the name the desktop gives that program, as the System Monitor lists it.
     */
    private static String shownName(final LiveProcess p) {
        return p.group() == ProcessDef.Group.APPS ? ActiveDesktop.windowName(p.name()) : p.name();
    }

    private void header(final GuiGraphics g, final Font font, final OsSkin skin, final int[] col, final int y,
                        final String[] names, final int w) {
        for (int i = 0; i < names.length && i < col.length; i++) {
            // A column a narrow page gave up has no heading.
            if (col[i] < 0) {
                continue;
            }
            Texts.small(g, font, names[i], col[i], y + 8, skin.dim());
            if (i > 0) {
                g.fill(col[i] - 3, y, col[i] - 2, y + HEAD_H - 2, skin.isDark() ? skin.edge()
                        : PALETTE.get().divider());
            }
        }
        g.fill(col[0] - 2, y + HEAD_H - 2, col[0] - 2 + w, y + HEAD_H - 1, skin.edge());
    }

    /* A cell tinted by how busy it is, from the lightest step to the strongest. */
    private static void heat(final GuiGraphics g, final Colours c, final int x, final int y, final int w,
                             final int permille) {
        final int step = Math.min(HEAT_STEPS - 1, Math.max(0, permille) * HEAT_STEPS / (PERMILLE / 2));
        final int colour = switch (step) {
            case 0 -> c.heat1();
            case 1 -> c.heat2();
            case 2 -> c.heat3();
            case 3 -> c.heat4();
            default -> c.heat5();
        };
        g.fill(x, y, x + w, y + ROW_H, colour);
    }

    private void openMenu(final int mx, final int my) {
        final List<ContextMenu.Item> priorities = new ArrayList<>();
        for (final ProcessFigures.Priority priority : ProcessFigures.Priority.values()) {
            priorities.add(new ContextMenu.Item(GameText.resolve(PRIORITY_WORDS.get(priority)), true,
                    () -> send(selectedPid, ProcessCommandPayload.ACTION_PRIORITY, priority.name())));
        }
        menu.open(List.of(new ContextMenu.Item(GameText.resolve(END_TASK), true, () -> endSelected(false)),
                new ContextMenu.Item(GameText.resolve(END_TREE), true, () -> endSelected(true)),
                ContextMenu.Item.separator(),
                ContextMenu.Item.submenu(GameText.resolve(SET_PRIORITY), priorities)), mx, my, lastX, lastY, lastW,
                lastH);
    }

    private void renderMenu(final GuiGraphics g, final Font font, final OsSkin skin, final int mx, final int my) {
        if (menu.isOpen()) {
            menu.render(g, new UiContext(skin, font, mx, my, 0F));
        }
    }

    /* Frames' question before a critical process is ended: Shut down stays grey until the box is ticked. */
    private void renderAsk(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                           final int w, final int h) {
        final ProcessTablePayload up = table;
        tickBox = null;
        shutDownBox = null;
        cancelBox = null;
        if (up == null || up.askPid() == 0) {
            return;
        }
        String name = String.valueOf(up.askPid());
        for (final LiveProcess p : up.rows()) {
            if (p.pid() == up.askPid()) {
                name = fileOf(p);
            }
        }
        final int dw = Math.min(w - 10, 220);
        final int dh = 92;
        final int dx = x + (w - dw) / 2;
        final int dy = y + (h - dh) / 2;
        skin.windowShadow(g, dx, dy, dw, dh);
        skin.windowFrame(g, dx, dy, dw, dh);
        Texts.small(g, font, Texts.clip(font, GameText.resolve(ASK_TITLE.with(name)), dw - 10), dx + 6, dy + 6,
                skin.accent());
        TextWall.paragraph(g, font, GameText.resolve(ASK_TEXT), dx + 6, dy + 18, dw - 12, skin.text());
        tickBox = new int[] {dx + 6, dy + dh - 30, 8, 8};
        skin.field(g, dx + 6, dy + dh - 30, 8, 8, false);
        if (abandonTicked) {
            g.fill(dx + 8, dy + dh - 28, dx + 12, dy + dh - 24, skin.text());
        }
        Texts.small(g, font, GameText.resolve(ABANDON), dx + 18, dy + dh - 29, skin.text());
        shutDownBox = new int[] {dx + dw - 104, dy + dh - 16, 50, 12};
        cancelBox = new int[] {dx + dw - 52, dy + dh - 16, 46, 12};
        skin.button(g, font, shutDownBox[0], shutDownBox[1], 50, 12, GameText.resolve(SHUT_DOWN), false, false,
                abandonTicked);
        skin.button(g, font, cancelBox[0], cancelBox[1], 46, 12, GameText.resolve(CANCEL), false, false, false);
    }

    private void send(final int pid, final int action, final String value) {
        PacketDistributor.sendToServer(new ProcessCommandPayload(host, pid, action, pageOffset(), value));
    }

    private static void walk(final Map<Integer, List<LiveProcess>> children, final int parent, final int depth,
                             final List<Indented> out) {
        for (final LiveProcess p : children.getOrDefault(parent, List.of())) {
            out.add(new Indented(p, depth));
            if (p.pid() != parent) {
                walk(children, p.pid(), depth + 1, out);
            }
        }
    }

    private static List<LiveProcess> inGroup(final List<LiveProcess> rows, final ProcessDef.Group group) {
        final List<LiveProcess> out = new ArrayList<>();
        for (final LiveProcess p : rows) {
            if (p.group() == group) {
                out.add(p);
            }
        }
        return out;
    }

    /* The file a process runs from, as Details names it: the last part of its path. */
    private static String fileOf(final LiveProcess p) {
        final int slash = p.image().lastIndexOf('/');
        return slash < 0 ? p.image() : p.image().substring(slash + 1);
    }

    private static String percent(final int permille) {
        return tenths(permille) + "%";
    }

    private static String megabytes(final long kb) {
        return tenths(Math.round(kb * 10 / 1_024.0)) + " MB";
    }

    /* {@code thousandths} in whole units to one place, 1234 as 1.2. */
    private static String thousandths(final long thousandths) {
        return tenths(Math.round(thousandths / 100.0));
    }

    /* {@code tenths} as a figure to one place, 12 as 1.2: written by hand, as every row of every frame needs one. */
    private static String tenths(final long tenths) {
        final long kept = Math.max(0L, tenths);
        return kept / 10 + "." + kept % 10;
    }

    private static boolean in(@Nullable final int[] box, final double mx, final double my) {
        return box != null && mx >= box[0] && mx < box[0] + box[2] && my >= box[1] && my < box[1] + box[3];
    }

    /** A process and how deep it stands in the tree. */
    private record Indented(LiveProcess process, int depth) {
    }

    /** The list's colours, as the palette names them. */
    private record Colours(int heat1, int heat2, int heat3, int heat4, int heat5, int divider, int ink, int dim) {
    }
}
