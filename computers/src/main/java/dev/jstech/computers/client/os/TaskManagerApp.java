/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.ThermalModel;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.EndProcessPayload;
import dev.jstech.computers.operation.payload.MachineReadingsPayload;
import dev.jstech.computers.operation.payload.RequestSettingsPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload.DiskUse;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload.RamUse;
import dev.jstech.computers.operation.payload.desktop.ProcessTablePayload;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollBar;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The Task Manager: what this machine is running and what it is spending. Every desktop gets the tool it
 * really had, not one window repainted: Frames 95 the Close Program box it actually shipped, Frames XP the
 * four-tab manager with its menu bar and status bar, Frames 11 the rail and the wide table, and each Linux
 * desktop the system monitor its own package brings. They all read the same machine: the memory ledger the
 * notification area draws from, the disks, the processor, and the network link.
 */
@PaletteHolder
public final class TaskManagerApp implements IDesktopApp, ITaskManager {

    /** The shape this window takes, decided by the desktop it opened on. */
    private enum Form { CLOSE_BOX, LUNA, MODERN, PLASMA, GNOME }

    /** The meters' and graphs' own colours, {@code jsc:app/task_manager}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/task_manager",
            new Colours(0xFF2EA043, 0xFF001400, 0xFF1F8B1F, 0xFF39D639, 0xFF0F3D0F, 0xFFFFFFFF, 0xFFD1495B,
                    0xFFE0A020, 0xFF2EA043));

    private static final long REFRESH_MS = 1_000L;
    private static final long SAMPLE_MS = 1000L;
    /** How many seconds of history the graphs keep. */
    private static final int HISTORY = 60;
    private static final int ROW_H = 10;
    private static final int MENU_H = 11;
    private static final int STATUS_H = 11;
    /** A box of three facts under the performance page's graphs. */
    private static final int FACTS_H = 3 * 9 + 4;
    /* The Performance page's boxes: three names, each with its figure on a line of its own under it. */
    private static final int STACKED_ROW = 18;
    private static final int STACKED_FACTS_H = 3 * STACKED_ROW + 4;
    /* How much of the memory nobody uses Frames keeps on standby with what it read. */
    private static final int STANDBY_PERCENT = 40;
    /* Where each form keeps its Power page: XP's fifth tab, Frames 11's seventh page on the rail. */
    private static final int LUNA_POWER = 4;
    /* The pages of the rail of Frames 10 and 11, in its order. */
    private static final int MODERN_PERFORMANCE = 1;
    private static final int MODERN_DETAILS = 2;
    private static final int MODERN_STARTUP = 3;
    private static final int MODERN_USERS = 4;
    private static final int MODERN_MEMORY = 5;
    private static final int MODERN_SERVICES = 6;
    private static final int MODERN_STORAGE = 7;
    private static final int MODERN_NETWORK = 8;
    private static final int MODERN_GPU = 9;
    private static final int MODERN_POWER = 10;
    /* Watts are joules a second, and a tick a twentieth of one: what makes the line's watts FE a tick. */
    private static final double TICKS_A_SECOND = 20.0;
    /* The temperature a machine trips at, the top of its temperature's graphs. */
    private static final double TRIP_C = ThermalModel.TRIP_AT;

    private final IHostAddress host;
    private final Form form;
    private OsSkin skin = OsSkin.fallback();
    /* When the window last asked from a monitor's face in the world. */
    private long faceAskedAt;
    @Nullable
    private SettingsSnapshotPayload data;
    /* Showing a manual's example machine, which is asked nothing. */
    private boolean example;
    private final Every refresh = new Every(REFRESH_MS);
    private int page;
    private int selected = -1;
    private int scroll;
    private int lastMouseX;
    private int lastMouseY;
    /** The content rectangle of the last frame, so a click is read against exactly what was drawn. */
    private int cx;
    private int cy;
    private int cw;
    private int ch;

    /* How hard the machine works, in whole percent, as its server last said: the share its processor is busy. */
    private int cpu;
    private final int[] cpuHistory = new int[HISTORY];
    private final int[] memHistory = new int[HISTORY];
    /* What was promised, the memory and the page file together, a sample a second. */
    private final int[] commitHistory = new int[HISTORY];
    /* The video memory held, in megabytes, and how busy the card was, a sample a second. */
    private final int[] vramHistory = new int[HISTORY];
    private final int[] gpuHistory = new int[HISTORY];
    private int samples;
    private long lastSampleAt;
    /* The machine's power and temperature over the period the Power page shows. */
    private final MachineReadingsView readings;
    /* Where Frames 11's period buttons were drawn, for the clicks on them: x, y, width of each, and their height. */
    private final int[][] periodButtons = new int[3][4];
    /* The machine's own processes, a page at a time, while a page that lists them is in front. */
    private final ProcessTableView procs;

    /* The Task Managers open, each told what its machine holds: two on one machine both stay up to date. */
    private static final List<TaskManagerApp> OPEN = new ArrayList<>();

    public TaskManagerApp(final IHostAddress host, final ResourceLocation desktopId) {
        this.host = host;
        this.form = formOf(desktopId);
        this.readings = new MachineReadingsView(host);
        this.procs = new ProcessTableView(host);
        OPEN.add(this);
        PacketDistributor.sendToServer(new RequestSettingsPayload(host));
    }

    /** The shape the window takes on that desktop, by the family of chrome the desktop declares. */
    private static Form formOf(@Nullable final ResourceLocation desktopId) {
        final DesktopEnvironmentDef desktop = desktopId == null ? null : OsRegistry.getDesktop(desktopId);
        if (desktop == null) {
            return Form.LUNA;
        }
        return switch (desktop.panelStyle()) {
            // Quince's Force Quit is the same short list with one button to end what is chosen.
            case FRAMES_95, QUINCE_CLASSIC, QUINCE_X -> Form.CLOSE_BOX;
            // Frames 10's Task Manager was already the one 11 kept, with its graphs; 7's was still XP's tabs.
            case FRAMES_10, FRAMES_11 -> Form.MODERN;
            case KDE -> Form.PLASMA;
            case GNOME, CINNAMON, PLAYER, DROIDIX, CHROMO -> Form.GNOME;
            case FRAMES_XP, FRAMES_7, CDE, OPEN_LOOK, CTWM -> Form.LUNA;
        };
    }

    @Override
    public void showMachine(final SettingsSnapshotPayload snapshot) {
        this.example = true;
        OPEN.remove(this);
        this.data = snapshot;
    }

    /** Routes a settings snapshot to the open Task Manager (shared with Settings and the System Monitor). */
    public static void accept(final SettingsSnapshotPayload payload) {
        for (final TaskManagerApp manager : OPEN) {
            if (manager.host.equals(payload.hostPos())) {
                manager.take(payload);
            }
        }
    }

    /** Routes a page of a machine's processes to its open Task Managers. */
    public static void acceptProcesses(final ProcessTablePayload payload) {
        for (final TaskManagerApp manager : OPEN) {
            manager.procs.accept(payload);
        }
    }

    /**
     * The desktop-local centre of the page picker's entry for {@code index} as the last frame drew it (a tab, a row of
     * the rail, a segment), the place a player clicks to turn to that page; null before the first frame.
     */
    @Nullable
    public int[] pageCentre(final int index) {
        final String[] names = pages();
        if (cw <= 0 || index < 0 || index >= names.length) {
            return null;
        }
        return switch (form) {
            case LUNA -> {
                int tx = cx + 3;
                for (int i = 0; i < index; i++) {
                    tx += Texts.smallWidth(font(), names[i]) + 9;
                }
                yield new int[] {tx + (Texts.smallWidth(font(), names[index]) + 8) / 2, cy + MENU_H + 6};
            }
            case MODERN, PLASMA -> new int[] {cx + 20, cy + 4 + index * 13 + 6};
            case GNOME -> {
                int segW = 0;
                for (final String name : names) {
                    segW += Texts.smallWidth(font(), name) + 10;
                }
                int sx = cx + (cw - segW) / 2;
                for (int i = 0; i < index; i++) {
                    sx += Texts.smallWidth(font(), names[i]) + 10;
                }
                yield new int[] {sx + (Texts.smallWidth(font(), names[index]) + 10) / 2, cy + 6};
            }
            case CLOSE_BOX -> null;
        };
    }

    /** The page in front, counted from the first of the picker. */
    public int page() {
        return page;
    }

    /** Whether the last snapshot gave the window any graphics to show. */
    public boolean showsGraphics() {
        return gpu().present();
    }

    /** What the list of the page in front reads, top to bottom: the windows, programs and services it shows. */
    public List<String> rowLabels() {
        final List<String> out = new ArrayList<>();
        for (final RamUse use : rows()) {
            out.add(shownName(use));
        }
        return out;
    }

    /**
     * The desktop-local point on the row of that name as the last frame drew it, the place a player clicks to pick
     * it; null when the page has no list, nothing listed has that name, or it is scrolled out of sight.
     */
    @Nullable
    public int[] rowPoint(final String label) {
        /*
         * A page that lists the machine's own processes draws them, and a click picks from them, once they have come:
         * until then there is no row of theirs to point at, only the list that stands in while they are asked for.
         */
        if (listsProcesses()) {
            return procs.ready() ? procs.rowPointOf(label) : null;
        }
        final int[] list = cw <= 0 ? null : listRect(cx, cy, cw, ch);
        final int index = rowLabels().indexOf(label) - scroll;
        if (list == null || index < 0 || (index + 1) * ROW_H > list[3]) {
            return null;
        }
        return new int[] {list[0] + 20, list[1] + index * ROW_H + ROW_H / 2};
    }

    /** The desktop-local centre of the End button of the page in front, or null when it has none. */
    @Nullable
    public int[] endPoint() {
        final int[] end = cw <= 0 ? null : endButtonRect(cx, cy, cw, ch);
        return end == null ? null : new int[] {end[0] + end[2] / 2, end[1] + end[3] / 2};
    }

    // the machine, as this window reads it

    private List<RamUse> processes() {
        return data == null ? List.of() : data.ramUses();
    }

    /* How many things hold memory: all of them, though only the first rows travel to be listed. */
    private int processCount() {
        return data == null ? 0 : data.ramUseTotal();
    }

    /** Only the windows the player opened: what the older managers called tasks. */
    private List<RamUse> tasks() {
        final List<RamUse> out = new ArrayList<>();
        for (final RamUse use : processes()) {
            if (kindOf(use) == RamLedger.Kind.WINDOW) {
                out.add(use);
            }
        }
        return out;
    }

    private List<RamUse> services() {
        final List<RamUse> out = new ArrayList<>();
        for (final RamUse use : processes()) {
            if (kindOf(use) == RamLedger.Kind.SERVICE) {
                out.add(use);
            }
        }
        return out;
    }

    /** The rows the page in front is showing, so selection and ending act on what is under the cursor. */
    private List<RamUse> rows() {
        if (form == Form.CLOSE_BOX) {
            return tasks();
        }
        if (form == Form.LUNA) {
            return page == 0 ? tasks() : processes();
        }
        if (form == Form.MODERN && page == MODERN_SERVICES) {
            return services();
        }
        if (form == Form.PLASMA && page == 1) {
            return tasks();
        }
        return processes();
    }

    @Nullable
    private RamUse selectedRow() {
        final List<RamUse> rows = rows();
        return selected >= 0 && selected < rows.size() ? rows.get(selected) : null;
    }

    /*
     * The machine as it stands now. What was picked stays picked by what it is, wherever the new list has it, and
     * nothing is when it is gone: kept by its place, a program closing moved the pick to the next one, which End Task
     * then ended.
     */
    private void take(final SettingsSnapshotPayload snapshot) {
        final RamUse picked = selectedRow();
        int alike = 0;
        for (int i = 0; picked != null && i < selected; i++) {
            alike += same(rows().get(i), picked) ? 1 : 0;
        }
        data = snapshot;
        selected = picked == null ? -1 : placeOf(picked, alike);
    }

    /* The row of the page in front that {@code picked} is, the one after {@code alike} others like it; -1 for none. */
    private int placeOf(final RamUse picked, final int alike) {
        final List<RamUse> rows = rows();
        int before = 0;
        for (int i = 0; i < rows.size(); i++) {
            if (!same(rows.get(i), picked)) {
                continue;
            }
            if (before == alike) {
                return i;
            }
            before++;
        }
        return -1;
    }

    /* Whether two rows are the same thing at two moments: what it holds moves, its kind, number and name do not. */
    private static boolean same(final RamUse one, final RamUse other) {
        return one.kind().equals(other.kind()) && one.id() == other.id() && one.label().equals(other.label());
    }

    /**
     * Ends the picked process. Only a window can be ended: the system, its desktop and its services are what
     * the machine IS, not something the player started, and no real manager lets those be killed either.
     */
    private void endSelected() {
        final RamUse use = selectedRow();
        if (use == null) {
            return;
        }
        final RamLedger.Kind kind = kindOf(use);
        if (kind == RamLedger.Kind.WINDOW) {
            ActiveDesktop.requestClose(use.label());
        } else if (kind == RamLedger.Kind.PROCESS) {
            /*
             * A script is ended by its number: two of them can have come from the same file, and the
             * machine is the one that knows which is which.
             */
            PacketDistributor.sendToServer(
                    new EndProcessPayload(host, use.id()));
        } else {
            return;
        }
        selected = -1;
        PacketDistributor.sendToServer(new RequestSettingsPayload(host));
    }

    private boolean canEnd() {
        if (listsProcesses() && procs.ready()) {
            return procs.hasSelection();
        }
        final RamUse use = selectedRow();
        return use != null && (kindOf(use) == RamLedger.Kind.WINDOW || kindOf(use) == RamLedger.Kind.PROCESS);
    }

    /* Whether the page in front lists the machine's own processes, which are asked for only then. */
    private boolean listsProcesses() {
        return switch (form) {
            case MODERN -> page == 0 || page == MODERN_DETAILS || page == MODERN_USERS || page == MODERN_STORAGE;
            case LUNA -> page == 1;
            case GNOME -> page == 0;
            case PLASMA, CLOSE_BOX -> false;
        };
    }

    private int totalMb() {
        return data == null ? 0 : Math.max(1, data.ramMb());
    }

    private int usedMb() {
        return data == null ? 0 : data.ramUsedMb();
    }

    /* The swap behind the memory, the page file on a Frames; none before the first snapshot. */
    private SettingsSnapshotPayload.Swap swap() {
        return data == null ? SettingsSnapshotPayload.Swap.NONE : data.swap();
    }

    /* What the machine may promise, the commit limit: its memory and its page file together. */
    private int limitMb() {
        return totalMb() + swap().sizeMb();
    }

    /**
     * The bytes the machine is really holding this moment. The committed megabytes above are what it promised
     * and what says whether one more program fits; this is what moves while the programs run.
     */
    private long heldBytes() {
        long sum = 0L;
        for (final RamUse use : processes()) {
            sum += use.heldBytes();
        }
        return sum;
    }

    /** The same in whole megabytes, for the meters and the history, which are drawn against the installed RAM. */
    private int heldMb() {
        return (int) (heldBytes() / RamLedger.BYTES_PER_MB);
    }

    /**
     * This process's share of the processors about the last second, as the machine counts it: a program by the
     * instructions it spent, the system by the work it does itself; nothing for a window or a service. It was the load
     * shared out by what each holds, so a busy program read as idle as a quiet one its size.
     */
    private static int cpuOf(final RamUse use) {
        return use.cpuPercent();
    }

    /**
     * Samples the load and the memory once a second, so the graphs read a minute of the machine's life. The load is
     * the server's: how hard the machine works (computers/docs/design/temperature.md), its programs, its Operations and
     * its crafts, which its parts draw and heat it by; its readings are asked for again all the while it is open.
     */
    private void sample() {
        readings.tick();
        final long now = System.currentTimeMillis();
        if (now - lastSampleAt < SAMPLE_MS) {
            return;
        }
        lastSampleAt = now;
        final MachineReadingsPayload latest = readings.latest();
        cpu = latest == null ? 0 : latest.loadNow();
        final int at = samples % HISTORY;
        cpuHistory[at] = cpu;
        // The graph follows what is held, so a program filling memory draws a rising line.
        memHistory[at] = heldMb();
        commitHistory[at] = usedMb();
        vramHistory[at] = (int) (gpu().usedKb() / VramLedger.KB_PER_MB);
        gpuHistory[at] = gpu().load();
        samples++;
    }

    /** The machine's graphics as the last snapshot gave them; none before the first. */
    private SettingsSnapshotPayload.Gpu gpu() {
        return data == null ? SettingsSnapshotPayload.Gpu.NONE : data.gpu();
    }

    /** The video memory in whole megabytes, the scale the graphs are drawn against. */
    private int vramTotalMb() {
        return (int) Math.max(1L, gpu().totalKb() / VramLedger.KB_PER_MB);
    }

    // window

    @Override
    public String title() {
        return switch (form) {
            case CLOSE_BOX -> GameText.resolve(TaskManagerTexts.TITLE_CLOSE_PROGRAM);
            case PLASMA, GNOME -> GameText.resolve(TaskManagerTexts.TITLE_SYSTEM_MONITOR);
            default -> GameText.resolve(TaskManagerTexts.TITLE);
        };
    }

    @Override
    public int defaultWidth() {
        return form == Form.CLOSE_BOX ? 190 : 300;
    }

    @Override
    public int defaultHeight() {
        return form == Form.CLOSE_BOX ? 150 : 200;
    }

    @Override
    public int minWidth() {
        return form == Form.CLOSE_BOX ? 170 : 240;
    }

    @Override
    public int minHeight() {
        return form == Form.CLOSE_BOX ? 130 : 150;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
        // A window brought back with the machine's layout is told again what its machine holds.
        if (!OPEN.contains(this)) {
            OPEN.add(this);
        }
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("page", () -> this.page, told -> this.page = Math.max(0, told))
                .number("selected", () -> this.selected, told -> this.selected = told)
                .number("scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
        this.procs.shares(fields);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    /** The page names of the rail or the tab strip this form carries, in the player's language. */
    private String[] pages() {
        final TextKey[] keys = switch (form) {
            case LUNA -> new TextKey[] {TaskManagerTexts.APPLICATIONS, TaskManagerTexts.PROCESSES,
                TaskManagerTexts.PERFORMANCE, TaskManagerTexts.NETWORKING, TaskManagerTexts.POWER};
            case MODERN -> new TextKey[] {TaskManagerTexts.PROCESSES, TaskManagerTexts.PERFORMANCE,
                TaskManagerTexts.DETAILS, TaskManagerTexts.STARTUP, TaskManagerTexts.USERS, TaskManagerTexts.MEMORY,
                TaskManagerTexts.SERVICES, TaskManagerTexts.STORAGE, TaskManagerTexts.NETWORK, TaskManagerTexts.GPU,
                TaskManagerTexts.POWER};
            case PLASMA -> new TextKey[] {TaskManagerTexts.OVERVIEW, TaskManagerTexts.APPLICATIONS,
                TaskManagerTexts.PROCESSES, TaskManagerTexts.HISTORY};
            case GNOME -> new TextKey[] {TaskManagerTexts.PROCESSES, TaskManagerTexts.RESOURCES,
                TaskManagerTexts.FILE_SYSTEMS};
            case CLOSE_BOX -> new TextKey[0];
        };
        return words(keys);
    }

    /* The words for those keys, in the player's language. */
    private static String[] words(final TextKey... keys) {
        final String[] out = new String[keys.length];
        for (int i = 0; i < keys.length; i++) {
            out[i] = GameText.resolve(keys[i]);
        }
        return out;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        // On a face in the world it asks too, less often and from near enough.
        final boolean face = OffscreenDesktop.drawingFace();
        if (!example && (face ? FaceReach.due(host, faceAskedAt, System.currentTimeMillis(), 0L)
                : refresh.due())) {
            faceAskedAt = System.currentTimeMillis();
            PacketDistributor.sendToServer(new RequestSettingsPayload(host));
            // The processes are worked out only while a page that lists them is in front.
            if (listsProcesses()) {
                procs.ask();
            }
        }
        sample();
        cx = x;
        cy = y;
        cw = width;
        ch = height;
        g.fill(x, y, x + width, y + height, skin.windowBg());
        if (data == null) {
            Draw.text(g, font, GameText.resolve(TaskManagerTexts.READING), x + 6, y + 8, skin.dim());
            return;
        }
        switch (form) {
            case CLOSE_BOX -> renderCloseBox(g, font, x, y, width, height);
            case LUNA -> renderLuna(g, font, x, y, width, height);
            case MODERN -> renderModern(g, font, x, y, width, height);
            case PLASMA -> renderPlasma(g, font, x, y, width, height);
            case GNOME -> renderGnome(g, font, x, y, width, height);
        }
    }

    // Frames 95: the Close Program box

    private void renderCloseBox(final GuiGraphics g, final Font font, final int x, final int y,
                               final int width, final int height) {
        final int pad = 6;
        final int btnH = 13;
        final int listH = height - 2 * pad - btnH - 24;
        final int lx = x + pad;
        final int lw = width - 2 * pad;
        skin.field(g, lx, y + pad, lw, listH, false);
        drawRows(g, font, tasks(), lx + 2, y + pad + 2, lw - 4, listH - 4, null);
        final int textY = y + pad + listH + 3;
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.MAY_LOSE_WORK), lx, textY, skin.dim());
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.RESTARTS), lx, textY + 8, skin.dim());
        final int by = y + height - pad - btnH;
        final int bw = (lw - 8) / 3;
        button(g, font, lx, by, bw, btnH, TaskManagerTexts.END_TASK, canEnd());
        button(g, font, lx + bw + 4, by, bw, btnH, TaskManagerTexts.SHUT_DOWN, true);
        button(g, font, lx + 2 * (bw + 4), by, bw, btnH, TaskManagerTexts.CANCEL, true);
    }

    // Frames XP: the four-tab manager

    private void renderLuna(final GuiGraphics g, final Font font, final int x, final int y,
                            final int width, final int height) {
        // Menu bar, tab strip, the page, then the status bar along the foot.
        final String[] menus = words(TaskManagerTexts.FILE, TaskManagerTexts.OPTIONS, TaskManagerTexts.VIEW,
                TaskManagerTexts.WINDOWS, TaskManagerTexts.SHUT_DOWN, TaskManagerTexts.HELP);
        int mx = x + 4;
        for (final String menu : menus) {
            Texts.small(g, font, menu, mx, y + 2, skin.text());
            mx += Texts.smallWidth(font, menu) + 7;
        }
        final int tabY = y + MENU_H;
        drawTabs(g, font, x + 3, tabY, width - 6);
        final int px = x + 5;
        final int py = tabY + 14;
        final int pw = width - 10;
        final int ph = y + height - STATUS_H - py - 4;
        Draw.outline(g, px - 1, py - 1, pw + 2, ph + 2, skin.edge());
        switch (page) {
            case 0 -> {
                final int listH = ph - 17;
                skin.field(g, px, py, pw, listH, false);
                columns(g, font, px + 2, py + 1, pw - 4, words(TaskManagerTexts.TASK, TaskManagerTexts.STATUS),
                        new int[] {0, pw - 52});
                drawRows(g, font, tasks(), px + 2, py + 10, pw - 4, listH - 11, null);
                final int by = py + listH + 3;
                final int bw = (pw - 8) / 3;
                button(g, font, px + pw - 3 * bw - 8, by, bw, 13, TaskManagerTexts.END_TASK, canEnd());
                button(g, font, px + pw - 2 * bw - 4, by, bw, 13, TaskManagerTexts.SWITCH_TO, canEnd());
                button(g, font, px + pw - bw, by, bw, 13, TaskManagerTexts.NEW_TASK, true);
            }
            case 1 -> {
                // The machine's own processes, image by image, once it has sent them.
                if (procs.ready()) {
                    skin.field(g, px, py, pw, ph, false);
                    procs.renderImages(g, font, skin, px + 2, py + 1, pw - 4, ph - 2, lastMouseX, lastMouseY);
                    break;
                }
                final int listH = ph - 17;
                skin.field(g, px, py, pw, listH, false);
                final int[] at = {0, pw - 118, pw - 74, pw - 48};
                columns(g, font, px + 2, py + 1, pw - 4,
                        words(TaskManagerTexts.IMAGE_NAME, TaskManagerTexts.KIND, TaskManagerTexts.CPU,
                                TaskManagerTexts.MEM_USAGE), at);
                drawRows(g, font, processes(), px + 2, py + 10, pw - 4, listH - 11, at);
                button(g, font, px + pw - 60, py + listH + 3, 60, 13, TaskManagerTexts.END_PROCESS, canEnd());
            }
            case 2 -> renderPerformance(g, font, px, py, pw, ph);
            case 3 -> renderNetworking(g, font, px, py, pw, ph);
            default -> renderLunaPower(g, font, px, py, pw, ph);
        }
        final int sy = y + height - STATUS_H;
        g.fill(x, sy, x + width, sy + 1, skin.edge());
        final int third = width / 3;
        if (page == LUNA_POWER) {
            // The Power tab's own status: the draw, the processor's heat, and the period its histories cover.
            final MachineReadingsPayload now = readings.latest();
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.STATUS_POWER.with(now == null ? 0 : now.drawNow())),
                    x + 4, sy + 2, skin.text());
            if (now != null && now.hasTemperature()) {
                Texts.small(g, font, GameText.resolve(TaskManagerTexts.STATUS_CPU_TEMPERATURE.with(now.celsius())),
                        x + third + 4, sy + 2, skin.text());
            }
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.STATUS_HISTORY.with(readings.periodWords())),
                    x + 2 * third + 4, sy + 2, skin.text());
            return;
        }
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.PROCESS_COUNT.with(processCount())), x + 4, sy + 2,
                skin.text());
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.CPU_USAGE_IS.with(cpu)), x + third + 4,
                sy + 2, skin.text());
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.COMMIT.with(usedMb(), limitMb())),
                x + 2 * third + 4, sy + 2, skin.text());
    }

    /*
     * XP's Power tab: the draw, what the line gives and the temperature, each a meter beside its history over the
     * period the status bar names, and three boxes of figures under them (the draw against the supply, the line and
     * the day's energy, the processor's heat and its surroundings').
     */
    private void renderLunaPower(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                                 final int h) {
        final MachineReadingsPayload now = readings.latest();
        if (now == null) {
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.READING_POWER), x + 2, y + 2, skin.dim());
            return;
        }
        final int rows = now.hasTemperature() ? 3 : 2;
        final int meterW = 68;
        final int pitch = (h - FACTS_H - 4) / rows;
        final int graphH = pitch - 8;
        final int gx = x + meterW + 8;
        final int gw = w - meterW - 10;
        final int rating = Math.max(1, now.rating());
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.POWER), x + 2, y, skin.dim());
        gauge(g, font, x + 2, y + 8, meterW, graphH - 2, GameText.resolve(TaskManagerTexts.WATTS.with(now.drawNow())),
                (double) now.drawNow() / rating);
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.POWER_HISTORY), gx, y, skin.dim());
        seriesGraph(g, gx, y + 8, gw, graphH - 2, now.draw(), rating);
        final int ly = y + pitch;
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.FROM_LINE), x + 2, ly, skin.dim());
        gauge(g, font, x + 2, ly + 8, meterW, graphH - 2,
                GameText.resolve(TaskManagerTexts.FE_PER_TICK.with(Math.round(now.lineNow() / TICKS_A_SECOND))),
                (double) now.lineNow() / rating);
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.LINE_HISTORY), gx, ly, skin.dim());
        seriesGraph(g, gx, ly + 8, gw, graphH - 2, now.line(), rating);
        if (now.hasTemperature()) {
            final int ty = y + 2 * pitch;
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.TEMPERATURE), x + 2, ty, skin.dim());
            gauge(g, font, x + 2, ty + 8, meterW, graphH - 2,
                    GameText.resolve(TaskManagerTexts.CELSIUS.with(now.celsius())), now.celsius() / TRIP_C);
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.TEMPERATURE_HISTORY), gx, ty, skin.dim());
            seriesGraph(g, gx, ty + 8, gw, graphH - 2, now.temperature(), (int) TRIP_C);
        }
        final int fy = y + rows * pitch;
        final int box = w / 3;
        facts(g, font, x + 2, fy, box - 4, new String[][] {
            {GameText.resolve(TaskManagerTexts.DRAW), GameText.resolve(TaskManagerTexts.WATTS.with(now.drawNow()))},
            {GameText.resolve(TaskManagerTexts.RATING), GameText.resolve(TaskManagerTexts.WATTS.with(now.rating()))},
            {GameText.resolve(TaskManagerTexts.EFFICIENCY), GameText.resolve(TaskManagerTexts.PERCENT
                    .with(now.lineNow() <= 0 ? 0 : Math.round(100.0 * now.drawNow() / now.lineNow())))}});
        facts(g, font, x + box + 2, fy, box - 4, new String[][] {
            {GameText.resolve(TaskManagerTexts.FROM_THE_LINE),
                GameText.resolve(TaskManagerTexts.WATTS.with(now.lineNow()))},
            {GameText.resolve(TaskManagerTexts.RATE),
                GameText.resolve(TaskManagerTexts.FE_PER_TICK.with(Math.round(now.lineNow() / TICKS_A_SECOND)))},
            {GameText.resolve(TaskManagerTexts.TODAY), MachineReadingsView.kwh(now.joulesToday())}});
        if (now.hasTemperature()) {
            facts(g, font, x + 2 * box + 2, fy, box - 4, new String[][] {
                {GameText.resolve(TaskManagerTexts.CPU), GameText.resolve(TaskManagerTexts.CELSIUS
                        .with(now.celsius()))},
                {GameText.resolve(TaskManagerTexts.AROUND), GameText.resolve(TaskManagerTexts.CELSIUS
                        .with(now.ambient()))}});
        }
    }

    /*
     * Frames 11's Power page: the supply by name and the period's buttons, the draw and the processor's temperature as
     * the GPU page draws its graphs, and the figures under them.
     */
    private void renderModernPower(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                                   final int h) {
        Draw.text(g, font, GameText.resolve(TaskManagerTexts.POWER), x, y, skin.text(), skin.windowBg());
        int bx = x;
        final String[] periods = words(NetworkEventLogTexts.LAST_HOUR, NetworkEventLogTexts.LAST_DAY,
                NetworkEventLogTexts.LAST_WEEK);
        for (int i = 0; i < periods.length; i++) {
            final int bw = Texts.smallWidth(font, periods[i]) + 8;
            periodButtons[i] = new int[] {bx, y + 11, bw, 10};
            if (i == readings.period()) {
                g.fill(bx, y + 11, bx + bw, y + 21, skin.accent());
            } else {
                Draw.outline(g, bx, y + 11, bw, 10, skin.edge());
            }
            Texts.small(g, font, periods[i], bx + 4, y + 13, i == readings.period() ? skin.windowBg() : skin.text());
            bx += bw + 2;
        }
        final MachineReadingsPayload now = readings.latest();
        if (now == null) {
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.READING_POWER), x, y + 26, skin.dim());
            return;
        }
        final int graphH = 22;
        int row = y + 25;
        final String rating = GameText.resolve(TaskManagerTexts.WATTS.with(now.rating()));
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.DRAW), x, row, skin.dim());
        Texts.small(g, font, rating, x + w - Texts.smallWidth(font, rating), row, skin.dim());
        seriesGraph(g, x, row + 8, w, graphH, now.draw(), Math.max(1, now.rating()));
        row += graphH + 10;
        if (now.hasTemperature()) {
            final String trip = GameText.resolve(TaskManagerTexts.CELSIUS.with((int) TRIP_C));
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.CPU_TEMPERATURE), x, row, skin.dim());
            Texts.small(g, font, trip, x + w - Texts.smallWidth(font, trip), row, skin.dim());
            seriesGraph(g, x, row + 8, w, graphH, now.temperature(), (int) TRIP_C);
            row += graphH + 11;
        } else {
            Texts.small(g, font, Texts.clip(font, GameText.resolve(TaskManagerTexts.NO_TEMPERATURE), w), x, row,
                    skin.dim());
            row += 11;
        }
        final String line = GameText.resolve(TaskManagerTexts.WATTS_AND_RATE.with(now.lineNow(),
                Math.round(now.lineNow() / TICKS_A_SECOND)));
        final String[][] figures = now.hasTemperature() ? new String[][] {
            {GameText.resolve(TaskManagerTexts.DRAW), GameText.resolve(TaskManagerTexts.WATTS.with(now.drawNow()))},
            {GameText.resolve(TaskManagerTexts.FROM_THE_LINE), line},
            {GameText.resolve(TaskManagerTexts.LOAD_ON_SUPPLY), loadOnSupply(now)},
            {GameText.resolve(TaskManagerTexts.CPU_TEMPERATURE), GameText.resolve(TaskManagerTexts.CELSIUS
                    .with(now.celsius()))},
            {GameText.resolve(TaskManagerTexts.ENERGY_TODAY), MachineReadingsView.kwh(now.joulesToday())}}
            : new String[][] {
                {GameText.resolve(TaskManagerTexts.DRAW), GameText.resolve(TaskManagerTexts.WATTS
                        .with(now.drawNow()))},
                {GameText.resolve(TaskManagerTexts.FROM_THE_LINE), line},
                {GameText.resolve(TaskManagerTexts.LOAD_ON_SUPPLY), loadOnSupply(now)},
                {GameText.resolve(TaskManagerTexts.ENERGY_TODAY), MachineReadingsView.kwh(now.joulesToday())}};
        facts(g, font, x, row, w, figures);
    }

    private static String loadOnSupply(final MachineReadingsPayload now) {
        return GameText.resolve(TaskManagerTexts.PERCENT.with(now.rating() <= 0 ? 0
                : Math.round(100.0 * now.drawNow() / now.rating())));
    }

    /* A series of the readings, oldest at the left, on the managers' green grid; an empty sample keeps the line. */
    private void seriesGraph(final GuiGraphics g, final int x, final int y, final int w, final int h,
                             final int[] series, final int max) {
        g.fill(x, y, x + w, y + h, PALETTE.get().meterFace());
        Draw.outline(g, x, y, w, h, skin.edge());
        grid(g, x, y, w, h);
        final int[] values = MachineReadingsView.filled(series);
        if (values.length < 2) {
            return;
        }
        final int span = Math.max(1, max);
        int prevX = x;
        int prevY = y + h - 1;
        for (int i = 0; i < values.length; i++) {
            final int px = x + (int) ((long) i * (w - 1) / (values.length - 1));
            final int py = y + h - 1 - (int) ((long) Math.max(0, Math.min(span, values[i])) * (h - 2) / span);
            if (i > 0) {
                line(g, prevX, prevY, px, py);
            }
            prevX = px;
            prevY = py;
        }
    }

    /**
     * The XP performance page: the meters on the left, their histories on the right, facts underneath; a machine with
     * graphics gets a third row, its video memory, and a third box of facts about it.
     */
    private void renderPerformance(final GuiGraphics g, final Font font, final int x, final int y,
                                   final int w, final int h) {
        final SettingsSnapshotPayload.Gpu gpu = gpu();
        final int rows = gpu.present() ? 3 : 2;
        final int meterW = 68;
        final int pitch = (h - STACKED_FACTS_H - 4) / rows;
        final int graphH = pitch - 8;
        final int gx = x + meterW + 8;
        final int gw = w - meterW - 10;
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.CPU_USAGE), x + 2, y, skin.dim());
        gauge(g, font, x + 2, y + 8, meterW, graphH - 2,
                GameText.resolve(TaskManagerTexts.PERCENT.with(cpu)), cpu / 100.0);
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.CPU_HISTORY), gx, y, skin.dim());
        history(g, gx, y + 8, gw, graphH - 2, cpuHistory, 100);
        final int my = y + pitch;
        if (form == Form.LUNA) {
            // XP shows what is promised against the memory and the page file together, the commit charge.
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.PF_USAGE), x + 2, my, skin.dim());
            gauge(g, font, x + 2, my + 8, meterW, graphH - 2,
                    GameText.resolve(TaskManagerTexts.MEGABYTES.with(usedMb())), (double) usedMb() / limitMb());
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.PAGE_FILE_HISTORY), gx, my, skin.dim());
            history(g, gx, my + 8, gw, graphH - 2, commitHistory, limitMb());
        } else {
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.MEMORY_USAGE), x + 2, my, skin.dim());
            gauge(g, font, x + 2, my + 8, meterW, graphH - 2,
                    GameText.resolve(TaskManagerTexts.MEGABYTES.with(heldMb())), (double) heldMb() / totalMb());
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.MEMORY_HISTORY), gx, my, skin.dim());
            history(g, gx, my + 8, gw, graphH - 2, memHistory, totalMb());
        }
        if (gpu.present()) {
            final int vy = y + 2 * pitch;
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.VIDEO_MEMORY), x + 2, vy, skin.dim());
            gauge(g, font, x + 2, vy + 8, meterW, graphH - 2, VramLedger.label(gpu.usedKb()),
                    (double) gpu.usedKb() / Math.max(1L, gpu.totalKb()));
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.VIDEO_MEMORY_HISTORY), gx, vy, skin.dim());
            history(g, gx, vy + 8, gw, graphH - 2, vramHistory, vramTotalMb());
        }
        final int fy = y + rows * pitch;
        final int box = w / rows;
        // Each name with its figure under it, so a narrow box never draws one over the other.
        stackedFacts(g, font, x + 2, fy, box - 4, new String[][] {
            {GameText.resolve(TaskManagerTexts.PROCESSES), String.valueOf(processCount())},
            {GameText.resolve(TaskManagerTexts.PROGRAMS), String.valueOf(tasks().size())},
            {GameText.resolve(TaskManagerTexts.SERVICES), String.valueOf(services().size())}});
        stackedFacts(g, font, x + box + 2, fy, box - 4, form == Form.LUNA ? new String[][] {
            {GameText.resolve(TaskManagerTexts.IN_USE), RamLedger.heldLabel(heldBytes())},
            {GameText.resolve(TaskManagerTexts.PAGE_FILE),
                GameText.resolve(TaskManagerTexts.MEGABYTES.with(swap().usedMb()))},
            {GameText.resolve(TaskManagerTexts.LIMIT), GameText.resolve(TaskManagerTexts.MEGABYTES.with(limitMb()))}}
            : new String[][] {
                // Both in whole megabytes, grouped the same way, so the two figures read as one machine's memory.
                {GameText.resolve(TaskManagerTexts.IN_USE),
                    GameText.resolve(TaskManagerTexts.MEGABYTES.with(JsTechTheme.fmt(usedMb())))},
                {GameText.resolve(TaskManagerTexts.FREE_MB), GameText.resolve(TaskManagerTexts.MEGABYTES.with(
                    JsTechTheme.fmt(Math.max(0, totalMb() - usedMb()))))},
                {GameText.resolve(TaskManagerTexts.PROCESSOR), clock()}});
        if (gpu.present()) {
            stackedFacts(g, font, x + 2 * box + 2, fy, box - 4, new String[][] {
                {GameText.resolve(TaskManagerTexts.VIDEO_TOTAL), VramLedger.label(gpu.totalKb())},
                {GameText.resolve(TaskManagerTexts.VIDEO_MONITORS), VramLedger.label(gpu.monitorsKb())},
                {GameText.resolve(TaskManagerTexts.VIDEO_FREE),
                    VramLedger.label(Math.max(0L, gpu.totalKb() - gpu.usedKb()))}});
        }
    }

    /**
     * The Memory page of Frames 10 and 11 (computers/docs/design/hardware.md): how much is held and what is promised,
     * the memory and the page file together, its figures, and the programs with part of themselves in the page file,
     * each with how much and the speed that leaves it.
     */
    private void renderMemory(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h) {
        Draw.text(g, font, GameText.resolve(TaskManagerTexts.MEMORY), x, y, skin.text(), skin.windowBg());
        // The size and, after it, the memory's kind, a name the same in every language.
        final String kind = data == null ? "" : GameText.resolve(data.ramKind());
        final String size = GameText.resolve(TaskManagerTexts.GIGABYTES.with(gb(totalMb())))
                + (kind.isEmpty() ? "" : " " + kind);
        Texts.small(g, font, size, x + w - Texts.smallWidth(font, size), y + 1, skin.dim());
        final int graphH = 20;
        int row = y + 11;
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.MEMORY_USAGE_LOWER), x, row, skin.dim());
        history(g, x, row + 8, w, graphH, memHistory, totalMb());
        row += graphH + 10;
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.COMMITTED_GRAPH), x, row, skin.dim());
        history(g, x, row + 8, w, graphH, commitHistory, limitMb());
        row += graphH + 11;
        final SettingsSnapshotPayload.Swap swap = swap();
        facts(g, font, x, row, w, new String[][] {
            {GameText.resolve(TaskManagerTexts.IN_USE),
                GameText.resolve(TaskManagerTexts.GIGABYTES.with(gb(heldMb())))},
            {GameText.resolve(TaskManagerTexts.AVAILABLE),
                GameText.resolve(TaskManagerTexts.GIGABYTES.with(gb(Math.max(0, totalMb() - usedMb()))))},
            {GameText.resolve(TaskManagerTexts.COMMITTED),
                GameText.resolve(TaskManagerTexts.OF_GB.with(gb(usedMb()), gb(limitMb())))},
            // Frames keeps what it read in the memory nobody uses, on standby, and gives it back when asked.
            {GameText.resolve(TaskManagerTexts.CACHED),
                GameText.resolve(TaskManagerTexts.GIGABYTES.with(gb(Math.max(0, totalMb() - usedMb())
                        * STANDBY_PERCENT / 100)))},
            {GameText.resolve(TaskManagerTexts.PAGE_FILE), swap.sizeMb() <= 0
                ? GameText.resolve(TaskManagerTexts.NO_PAGE_FILE)
                : GameText.resolve(TaskManagerTexts.PAGE_FILE_USED.with(
                        GameText.resolve(TaskManagerTexts.GIGABYTES.with(gb(swap.sizeMb()))),
                        GameText.resolve(TaskManagerTexts.GIGABYTES.with(gb(swap.usedMb())))))}});
        row += 5 * 9 + 6;
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.IN_THE_PAGE_FILE), x, row, skin.dim());
        row += 9;
        for (final RamUse use : data.ramUses()) {
            if (use.inSwapMb() <= 0) {
                continue;
            }
            if (row + 8 > y + h) {
                break;
            }
            final String runs = GameText.resolve(TaskManagerTexts.RUNS_AT.with(use.speedPercent()));
            final String held = GameText.resolve(TaskManagerTexts.MEGABYTES.with(use.inSwapMb()));
            Texts.small(g, font, Texts.clip(font, use.label(), w / 2 - 4), x + 2, row, skin.text());
            Texts.small(g, font, held, x + w / 2, row, skin.text());
            Texts.small(g, font, runs, x + w - Texts.smallWidth(font, runs), row, skin.accent());
            row += 9;
        }
    }

    /* Megabytes as gigabytes with one decimal, as the Memory page writes them. */
    private static String gb(final int mb) {
        return String.format(Locale.ROOT, "%.1f", mb / 1024.0);
    }

    /**
     * Frames 11's GPU page: the card, how busy it is and how full its memory, its figures, and what holds its memory,
     * each monitor and graphics window with its share.
     */
    private void renderGpu(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h) {
        final SettingsSnapshotPayload.Gpu gpu = gpu();
        if (!gpu.present()) {
            Texts.small(g, font, GameText.resolve(TaskManagerTexts.NO_GPU), x, y + 2, skin.dim());
            return;
        }
        Draw.text(g, font, GameText.resolve(TaskManagerTexts.GPU), x, y, skin.text(), skin.windowBg());
        final String card = Texts.clip(font, GameText.resolve(gpu.card()), w - 30);
        Texts.small(g, font, card, x + w - Texts.smallWidth(font, card), y + 1, skin.dim());
        final int graphH = 22;
        int row = y + 11;
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.GPU_3D), x, row, skin.dim());
        history(g, x, row + 8, w, graphH, gpuHistory, 100);
        row += graphH + 10;
        // The card's engines as Frames 10 and 11 show them, what is copied to it and the video it decodes among them.
        final ProcessTablePayload.Totals said = procs.totals();
        final ProcessTablePayload.Engines working = said == null ? ProcessTablePayload.Totals.NONE.engines()
                : said.engines();
        final TextKey[] engines = {TaskManagerTexts.GPU_3D, TaskManagerTexts.GPU_COPY,
            TaskManagerTexts.GPU_VIDEO_DECODE, TaskManagerTexts.GPU_COMPUTE};
        final int[] engineLoads = {gpu.drawingLoad(), Math.ceilDiv(working.copy(), 10),
            Math.max(Math.ceilDiv(working.decode(), 10), MediaPlayerApp.playsFilm(host) ? TaskMachine.FILM_DECODED : 0),
            gpu.computeLoad()};
        final int engineW = (w - 9) / engines.length;
        for (int i = 0; i < engines.length; i++) {
            final int ex = x + i * (engineW + 3);
            Texts.small(g, font, Texts.clip(font, GameText.resolve(engines[i]), engineW - 14), ex, row, skin.dim());
            final String percent = engineLoads[i] + "%";
            Texts.small(g, font, percent, ex + engineW - Texts.smallWidth(font, percent), row, skin.text());
            Draw.outline(g, ex, row + 8, engineW, 6, skin.edge());
            g.fill(ex + 1, row + 9, ex + 1 + (engineW - 2) * Math.min(100, engineLoads[i]) / 100, row + 13,
                    PALETTE.get().meterFill());
        }
        row += 18;
        Texts.small(g, font, GameText.resolve(gpu.shared() ? TaskManagerTexts.SHARED_MEMORY_USAGE
                : TaskManagerTexts.DEDICATED_MEMORY_USAGE), x, row, skin.dim());
        history(g, x, row + 8, w, graphH, vramHistory, vramTotalMb());
        row += graphH + 11;
        final String memory = VramLedger.label(gpu.usedKb()) + "/" + VramLedger.label(gpu.totalKb());
        final String cores = GameText.resolve(TaskManagerTexts.CORES_AT.with(gpu.cores(), mhzLabel(gpu.mhz())));
        final String slot = gpu.slot().isEmpty() ? GameText.resolve(TaskManagerTexts.ON_THE_PROCESSOR) : gpu.slot();
        // The card's figures, each on a line of its own across the page, so a long slot name never meets its label.
        facts(g, font, x, row, w, new String[][] {
            {GameText.resolve(TaskManagerTexts.UTILIZATION), GameText.resolve(TaskManagerTexts.PERCENT
                    .with(gpu.load()))},
            {GameText.resolve(gpu.shared() ? TaskManagerTexts.SHARED_MEMORY : TaskManagerTexts.DEDICATED_MEMORY),
                memory},
            {GameText.resolve(TaskManagerTexts.CORES), cores},
            {GameText.resolve(TaskManagerTexts.SLOT), Texts.clip(font, slot, w - 50)}});
        row += 4 * 9 + 8;
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.USED_BY), x, row, skin.dim());
        row += 9;
        for (final SettingsSnapshotPayload.VramRow use : gpu.usedBy()) {
            if (row + 8 > y + h) {
                break;
            }
            final String size = VramLedger.label(use.kb());
            Texts.small(g, font, Texts.clip(font, GameText.resolve(use.name()), w - 40), x + 2, row, skin.text());
            Texts.small(g, font, size, x + w - Texts.smallWidth(font, size), row, skin.dim());
            row += 9;
        }
    }

    /* A clock as a person reads it: megahertz below a gigahertz, gigahertz with a decimal above. */
    private static String mhzLabel(final int mhz) {
        return mhz >= 1000 ? String.format(Locale.ROOT, "%.1f GHz", mhz / 1000.0) : mhz + " MHz";
    }

    /** The XP networking page: the link, and what the network is doing through it. */
    private void renderNetworking(final GuiGraphics g, final Font font, final int x, final int y,
                                  final int w, final int h) {
        final boolean up = DesktopState.hostNetworked(host);
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.NETWORK), x + 2, y + 2, skin.dim());
        Draw.text(g, font, GameText.resolve(up ? TaskManagerTexts.CONNECTED : TaskManagerTexts.NOT_CONNECTED), x + 2,
                y + 11, up ? PALETTE.get().connected() : skin.dim());
        history(g, x + 2, y + 24, w - 4, h - 30, cpuHistory, 100);
        Texts.small(g, font, GameText.resolve(TaskManagerTexts.LINK_ACTIVITY), x + 2, y + h - 8, skin.dim());
    }

    // Frames 11: the rail and the wide table

    private void renderModern(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height) {
        final int railW = 74;
        drawRail(g, font, x, y, railW, height);
        final int px = x + railW + 4;
        final int pw = width - railW - 8;
        switch (page) {
            case MODERN_PERFORMANCE -> renderPerformance(g, font, px, y + 4, pw, height - 8);
            case MODERN_DETAILS -> procs.renderDetails(g, font, skin, px, y + 4, pw, height - 8, lastMouseX,
                    lastMouseY);
            case MODERN_STARTUP -> procs.renderStartup(g, font, skin, px, y + 4, pw);
            case MODERN_USERS -> procs.renderUsers(g, font, skin, px, y + 4, pw, height - 8);
            case MODERN_MEMORY -> renderMemory(g, font, px, y + 4, pw, height - 8);
            case MODERN_STORAGE -> {
                // It reads the processes' totals and draws no rows of them: no row of another page stays clickable.
                procs.forget(px, y + 4, pw);
                renderDisks(g, font, px, y + 4, pw, height - 8);
            }
            case MODERN_NETWORK -> renderNetworking(g, font, px, y + 4, pw, height - 8);
            case MODERN_GPU -> renderGpu(g, font, px, y + 4, pw, height - 8);
            case MODERN_POWER -> renderModernPower(g, font, px, y + 4, pw, height - 8);
            default -> {
                button(g, font, x + width - 48, y + 3, 44, 12, TaskManagerTexts.END_TASK_LOWER, canEnd());
                // The crowd in its three groups, a column per resource, once the machine has sent it.
                if (procs.ready() && page == 0) {
                    procs.renderGrouped(g, font, skin, px, y + 18, pw, height - 22, lastMouseX, lastMouseY);
                    break;
                }
                final int[] at = {0, pw - 104, pw - 62, pw - 40};
                columns(g, font, px, y + 18, pw, listColumns(TaskManagerTexts.NAME), at);
                drawRows(g, font, rows(), px, y + 27, pw, height - 31, at);
            }
        }
    }

    /** The page rail of the modern desktops: one row per page, the one in front marked with its own bar. */
    private void drawRail(final GuiGraphics g, final Font font, final int x, final int y,
                          final int w, final int h) {
        g.fill(x, y, x + w, y + h, skin.panelBg());
        g.fill(x + w - 1, y, x + w, y + h, skin.edge());
        final String[] names = pages();
        for (int i = 0; i < names.length; i++) {
            final int ry = y + 4 + i * 13;
            final boolean on = i == page;
            if (on) {
                g.fill(x + 2, ry, x + w - 3, ry + 12, skin.listHover());
                g.fill(x + 2, ry + 2, x + 4, ry + 10, skin.accent());
            }
            Texts.small(g, font, names[i], x + 7, ry + 3, on ? skin.text() : skin.dim());
        }
    }

    // KDE Plasma and GNOME

    private void renderPlasma(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height) {
        final int railW = 62;
        drawRail(g, font, x, y, railW, height);
        final int px = x + railW + 4;
        final int pw = width - railW - 8;
        if (page == 3) {
            renderPerformance(g, font, px, y + 4, pw, height - 8);
            return;
        }
        final int cardH = 22;
        if (page == 0) {
            // A machine with graphics shows a third card: its video memory, as the Plasma monitor's GPU tile does.
            final SettingsSnapshotPayload.Gpu gpu = gpu();
            final int cards = gpu.present() ? 3 : 2;
            final int cw = pw / cards;
            card(g, font, px, y + 4, cw - 2, cardH, GameText.resolve(TaskManagerTexts.MEMORY),
                    GameText.resolve(TaskManagerTexts.MEMORY_OF.with(heldMb(), totalMb())));
            card(g, font, px + cw + 2, y + 4, cw - 2, cardH, GameText.resolve(TaskManagerTexts.PROCESSOR),
                    GameText.resolve(TaskManagerTexts.LOAD_AND_CLOCK.with(cpu, clock())));
            if (gpu.present()) {
                card(g, font, px + 2 * cw + 4, y + 4, cw - 4, cardH, GameText.resolve(TaskManagerTexts.GPU),
                        GameText.resolve(TaskManagerTexts.VIDEO_OF.with(VramLedger.label(gpu.usedKb()),
                                VramLedger.label(gpu.totalKb()))));
            }
        }
        final int ty = page == 0 ? y + cardH + 8 : y + 4;
        button(g, font, x + width - 46, ty - 1, 42, 11, TaskManagerTexts.END, canEnd());
        final int[] at = {0, pw - 104, pw - 62, pw - 40};
        columns(g, font, px, ty + 12, pw, listColumns(TaskManagerTexts.NAME), at);
        drawRows(g, font, rows(), px, ty + 21, pw, y + height - (ty + 25), at);
    }

    private void renderGnome(final GuiGraphics g, final Font font, final int x, final int y,
                             final int width, final int height) {
        // A header bar with the segmented control centred, and the action at its right end.
        final int barH = 14;
        g.fill(x, y, x + width, y + barH, skin.panelBg());
        g.fill(x, y + barH - 1, x + width, y + barH, skin.edge());
        final String[] names = pages();
        int segW = 0;
        for (final String name : names) {
            segW += Texts.smallWidth(font, name) + 10;
        }
        int sx = x + (width - segW) / 2;
        for (int i = 0; i < names.length; i++) {
            final int w = Texts.smallWidth(font, names[i]) + 10;
            if (i == page) {
                g.fill(sx, y + 2, sx + w, y + barH - 3, skin.listHover());
            }
            Texts.small(g, font, names[i], sx + 5, y + 4, i == page ? skin.text() : skin.dim());
            sx += w;
        }
        button(g, font, x + width - 42, y + 2, 40, 11, TaskManagerTexts.END, canEnd());
        final int py = y + barH + 2;
        switch (page) {
            case 1 -> renderPerformance(g, font, x + 4, py + 2, width - 8, height - barH - 8);
            case 2 -> renderDisks(g, font, x + 4, py + 2, width - 8, height - barH - 8);
            default -> {
                // All the machine's processes as a tree under its first, once it has sent them.
                if (procs.ready()) {
                    procs.renderTree(g, font, skin, x + 4, py, width - 8, y + height - py - 2, lastMouseX,
                            lastMouseY);
                    break;
                }
                final int[] at = {0, width - 112, width - 70, width - 48};
                columns(g, font, x + 4, py, width - 8, listColumns(TaskManagerTexts.PROCESS_NAME), at);
                drawRows(g, font, rows(), x + 4, py + 9, width - 8, y + height - (py + 12), at);
            }
        }
    }

    // shared pieces

    /** The disks page: one bar per volume, the same figures the System Monitor shows. */
    private void renderDisks(final GuiGraphics g, final Font font, final int x, final int y,
                             final int w, final int h) {
        int row = y;
        for (final DiskUse disk : data == null ? List.<DiskUse>of() : data.disks()) {
            if (row + 18 > y + h) {
                break;
            }
            final String tag = GameText.resolve(disk.system() ? TaskManagerTexts.SYSTEM_DISK.with(disk.label())
                    : disk.label());
            Texts.small(g, font, Texts.clip(font, tag, w - 70), x, row, skin.text());
            final String use = DiskSpec.sizeLabel(disk.usedMb())
                    + " / " + DiskSpec.sizeLabel(disk.capMb());
            Texts.small(g, font, use, x + w - Texts.smallWidth(font, use), row, skin.dim());
            final double frac = Math.min(1.0, (double) disk.usedMb() / Math.max(1L, disk.capMb()));
            g.fill(x, row + 9, x + w, row + 15, skin.fieldBg());
            g.fill(x, row + 9, x + (int) (w * frac), row + 15, usageColor(frac));
            Draw.outline(g, x, row + 9, w, 6, skin.edge());
            row += 19;
            // The system disk's active time and response time, a hard disk pegged by small reads while it moves little.
            final ProcessTablePayload.Totals totals = procs.totals();
            if (disk.system() && totals != null && row + 9 <= y + h) {
                Texts.small(g, font, GameText.resolve(TaskManagerTexts.ACTIVE_TIME.with(totals.diskPermille() / 10)),
                        x, row, skin.dim());
                final String response = GameText.resolve(TaskManagerTexts.RESPONSE_TIME.with(String.format(Locale.ROOT,
                        "%.1f", totals.responseHundredthsMs() / 100.0)));
                Texts.small(g, font, response, x + w - Texts.smallWidth(font, response), row, skin.dim());
                row += 10;
            }
        }
    }

    /** One label-over-value card, as the Plasma monitor lays its overview out. */
    private void card(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                      final int h, final String name, final String value) {
        g.fill(x, y, x + w, y + h, skin.fieldBg());
        Draw.outline(g, x, y, w, h, skin.edge());
        Texts.small(g, font, name, x + 4, y + 3, skin.dim());
        Draw.text(g, font, Texts.clip(font, value, w - 8), x + 4, y + 11, skin.text());
    }

    /** A boxed pair-list, as the XP performance page groups its totals. */
    private void facts(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                       final String[][] pairs) {
        Draw.outline(g, x, y, w, pairs.length * 9 + 4, skin.edge());
        int row = y + 2;
        for (final String[] pair : pairs) {
            Texts.small(g, font, pair[0], x + 3, row, skin.dim());
            Texts.small(g, font, pair[1], x + w - 3 - Texts.smallWidth(font, pair[1]), row, skin.text());
            row += 9;
        }
    }

    /* A box of figures as the Performance page sets them: each name small and dim, its figure under it. */
    private void stackedFacts(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final String[][] pairs) {
        Draw.outline(g, x, y, w, pairs.length * STACKED_ROW + 4, skin.edge());
        int row = y + 2;
        for (final String[] pair : pairs) {
            Texts.small(g, font, pair[0], x + 3, row, skin.dim());
            Draw.text(g, font, font.plainSubstrByWidth(pair[1], w - 6), x + 3, row + 8, skin.text(),
                    skin.windowBg());
            row += STACKED_ROW;
        }
    }

    /**
     * One of the boxed meters: a dark face with the figure over a foot filled to {@code fraction}, as those managers
     * drew them.
     */
    private void gauge(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                       final int h, final String figure, final double fraction) {
        final Colours c = PALETTE.get();
        g.fill(x, y, x + w, y + h, c.meterFace());
        Draw.outline(g, x, y, w, h, skin.edge());
        grid(g, x, y, w, h);
        final int fill = (int) ((h - 2) * Math.max(0.0, Math.min(1.0, fraction)));
        g.fill(x + 1, y + h - 1 - fill, x + w - 1, y + h - 1, c.meterFill());
        Texts.small(g, font, figure, x + (w - Texts.smallWidth(font, figure)) / 2, y + h / 2 - 4, c.trace());
    }

    /** A history graph: the same green grid and line those managers all drew, over the last minute. */
    private void history(final GuiGraphics g, final int x, final int y, final int w, final int h,
                         final int[] series, final int max) {
        g.fill(x, y, x + w, y + h, PALETTE.get().meterFace());
        Draw.outline(g, x, y, w, h, skin.edge());
        // The grid moves left a step with every sample, as the real one scrolls with the minute it shows.
        grid(g, x, y, w, h, (int) ((long) samples * (w - 1) / (HISTORY - 1)));
        if (samples < 2) {
            return;
        }
        final int count = Math.min(samples, HISTORY);
        final int span = Math.max(1, max);
        int prevX = x;
        int prevY = y + h - 1;
        for (int i = 0; i < count; i++) {
            // The newest at the right edge and a minute across the width, so a new machine's line grows from the right.
            final int idx = ((samples - count + i) % HISTORY + HISTORY) % HISTORY;
            final int px = x + w - 1 - (int) ((long) (count - 1 - i) * (w - 1) / (HISTORY - 1));
            final int py = y + h - 1 - (int) ((long) series[idx] * (h - 2) / span);
            if (i > 0) {
                line(g, prevX, prevY, px, py);
            }
            prevX = px;
            prevY = py;
        }
    }

    private static void grid(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        grid(g, x, y, w, h, 0);
    }

    /* The grid, its upright lines moved {@code moved} pixels to the left of where they stand on a still one. */
    private static void grid(final GuiGraphics g, final int x, final int y, final int w, final int h,
                             final int moved) {
        final int grid = PALETTE.get().grid();
        for (int gy = y + h / 4; gy < y + h; gy += Math.max(4, h / 4)) {
            g.fill(x + 1, gy, x + w - 1, gy + 1, grid);
        }
        final int step = Math.max(6, w / 6);
        for (int gx = x + w / 6 - moved % step; gx < x + w; gx += step) {
            if (gx > x) {
                g.fill(gx, y + 1, gx + 1, y + h - 1, grid);
            }
        }
    }

    /** A one-pixel line between two points, walked along its longer axis. */
    private static void line(final GuiGraphics g, final int x1, final int y1, final int x2, final int y2) {
        final int dx = x2 - x1;
        final int dy = y2 - y1;
        final int steps = Math.max(1, Math.max(Math.abs(dx), Math.abs(dy)));
        for (int i = 0; i <= steps; i++) {
            final int px = x1 + dx * i / steps;
            final int py = y1 + dy * i / steps;
            g.fill(px, py, px + 1, py + 1, PALETTE.get().trace());
        }
    }

    /** The tab strip of the Luna form, drawn in the skin's own tab shape. */
    private void drawTabs(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        final String[] names = pages();
        int tx = x;
        for (int i = 0; i < names.length; i++) {
            final int tw = Texts.smallWidth(font, names[i]) + 8;
            skin.tab(g, font, tx, y, tw, 12, "", i == page);
            Texts.small(g, font, names[i], tx + 4, y + 3, i == page ? skin.text() : skin.dim());
            tx += tw + 1;
        }
        g.fill(x, y + 11, x + w, y + 12, skin.edge());
    }

    /* The columns of the detailed lists: the name, as each desktop heads it, then kind, load and memory. */
    private static String[] listColumns(final TextKey name) {
        return words(name, TaskManagerTexts.KIND, TaskManagerTexts.CPU, TaskManagerTexts.MEMORY);
    }

    /** A column header row, each name at its own offset from the left of the list. */
    private void columns(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                         final String[] names, final int[] offsets) {
        for (int i = 0; i < names.length && i < offsets.length; i++) {
            Texts.small(g, font, names[i], x + offsets[i], y, skin.dim());
        }
        g.fill(x, y + 8, x + w, y + 9, skin.edge());
    }

    /**
     * The process rows themselves. With the header's column offsets {@code at} (name, kind, load, memory, from
     * {@code x}) each row puts its kind, its load and its memory under their headings, every row at the same places;
     * without them it is the older managers' task list, the name and whether it is running.
     */
    private void drawRows(final GuiGraphics g, final Font font, final List<RamUse> list, final int x,
                          final int y, final int w, final int h, @Nullable final int[] at) {
        final boolean detailed = at != null && at.length >= 4;
        // A Blazar site picked opens under the list into what its memory is made of.
        final RamUse picked = selected >= 0 && selected < list.size() ? list.get(selected) : null;
        final boolean siteOpen = detailed && picked != null && picked.site().present()
                && h > SiteWeightPanel.HEIGHT + 2 * ROW_H;
        final int rowsH = siteOpen ? h - SiteWeightPanel.HEIGHT : h;
        if (siteOpen) {
            SiteWeightPanel.draw(g, font, x + 2, y + rowsH + 4, w - 4, picked.site(), skin.text(), skin.dim());
        }
        final int fit = Math.max(1, rowsH / ROW_H);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, list.size() - fit)));
        for (int i = 0; i < fit && scroll + i < list.size(); i++) {
            final int index = scroll + i;
            final RamUse use = list.get(index);
            final int ry = y + i * ROW_H;
            if (index == selected) {
                g.fill(x, ry, x + w, ry + ROW_H, skin.accent());
            } else if (lastMouseY >= ry && lastMouseY < ry + ROW_H && lastMouseX >= x && lastMouseX < x + w) {
                g.fill(x, ry, x + w, ry + ROW_H, skin.listHover());
            }
            final int text = index == selected ? PALETTE.get().selectedInk() : skin.text();
            final int dim = index == selected ? PALETTE.get().selectedInk() : skin.dim();
            if (detailed) {
                // What it is holding, not what it was promised: the number that moves while a program runs. A site
                // holds its base, its pages and its sessions, and its kind is how many sessions it holds.
                final boolean site = use.site().present();
                final String mb = site ? SiteWeightPanel.memory(use.site()) : RamLedger.heldLabel(use.heldBytes());
                final String cpu = cpuOf(use) + "%";
                final String kind = site ? SiteWeightPanel.sessions(use.site()) : kindLabel(use.kind());
                final int kindX = x + at[1];
                final int cpuX = x + at[2];
                final int memX = x + at[3];
                final String name = site ? GameText.resolve(SiteWeightPanel.ROW.with(shownName(use)))
                        : shownName(use);
                Texts.small(g, font, Texts.clip(font, name, kindX - x - 4), x + 1, ry + 2, text);
                Texts.small(g, font, Texts.clip(font, kind, cpuX - kindX - 2), kindX, ry + 2, dim);
                Texts.small(g, font, cpu, cpuX, ry + 2, dim);
                Texts.small(g, font, Texts.clip(font, mb, x + w - memX), memX, ry + 2, dim);
            } else {
                // The task list has only the two columns its own manager had, at the header's own offsets.
                Texts.small(g, font, Texts.clip(font, shownName(use), w - 54), x + 1, ry + 2, text);
                Texts.small(g, font, GameText.resolve(TaskManagerTexts.RUNNING), x + w - 48, ry + 2, dim);
            }
        }
        ScrollBar.beside(g, skin, x + w, y, fit * ROW_H, scroll, fit, list.size(), to -> scroll = to);
    }

    /** A button in the skin's own shape, greyed when the action behind it cannot run. */
    private void button(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                        final int h, final TextKey key, final boolean enabled) {
        if (enabled) {
            skin.button(g, font, x, y, w, h, "", lastMouseX >= x && lastMouseX < x + w && lastMouseY >= y
                    && lastMouseY < y + h, false, false);
        } else {
            skin.deadButton(g, x, y, w, h);
        }
        final String label = GameText.resolve(key);
        final int tw = Texts.smallWidth(font, label);
        Texts.small(g, font, label, x + (w - tw) / 2, y + (h - 7) / 2, enabled ? skin.text() : skin.dim());
    }

    /** The ledger kind a row names, or null for a name the ledger does not declare. */
    @Nullable
    private static RamLedger.Kind kindOf(final RamUse use) {
        return RamLedger.Kind.find(use.kind());
    }

    /**
     * What a row reads as: a window by the name the desktop gives its program, the graphics' share by what it is,
     * anything else as the ledger has it.
     */
    private static String shownName(final RamUse use) {
        final RamLedger.Kind kind = kindOf(use);
        if (kind == RamLedger.Kind.WINDOW) {
            return ActiveDesktop.windowName(use.label());
        }
        return kind == RamLedger.Kind.GRAPHICS ? GameText.resolve(TaskManagerTexts.SHARED_GRAPHICS) : use.label();
    }

    private static String kindLabel(final String kind) {
        final RamLedger.Kind known = RamLedger.Kind.find(kind);
        return known == null ? kind.toLowerCase(Locale.ROOT) : GameText.resolve(switch (known) {
            case SYSTEM -> TaskManagerTexts.KIND_SYSTEM;
            case DESKTOP -> TaskManagerTexts.KIND_DESKTOP;
            case SERVICE -> TaskManagerTexts.KIND_SERVICE;
            case WINDOW -> TaskManagerTexts.KIND_PROGRAM;
            case PROCESS -> TaskManagerTexts.KIND_SCRIPT;
            case GRAPHICS -> TaskManagerTexts.KIND_GRAPHICS;
        });
    }

    private String clock() {
        final int mhz = data == null ? 0 : data.cpuMhz();
        if (mhz <= 0) {
            return "-";
        }
        return mhz >= 1000 ? String.format(Locale.ROOT, "%.2f GHz", mhz / 1000.0) : mhz + " MHz";
    }

    private static int usageColor(final double frac) {
        final Colours c = PALETTE.get();
        if (frac >= 0.9) {
            return c.high();
        }
        if (frac >= 0.7) {
            return c.busy();
        }
        return c.calm();
    }

    // input

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY,
                            final int button) {
        final int x = cx;
        final int y = cy;
        final int w = cw;
        final int h = ch;
        if (data == null || w <= 0) {
            return;
        }
        // The page picker first: a tab strip, a rail, or a segmented control, depending on the form.
        final String[] names = pages();
        switch (form) {
            case LUNA -> {
                if (mouseY >= y + MENU_H && mouseY < y + MENU_H + 12) {
                    int tx = x + 3;
                    for (int i = 0; i < names.length; i++) {
                        final int tw = Texts.smallWidth(font(), names[i]) + 8;
                        if (mouseX >= tx && mouseX < tx + tw) {
                            page = i;
                            selected = -1;
                            scroll = 0;
                            return;
                        }
                        tx += tw + 1;
                    }
                }
            }
            case MODERN, PLASMA -> {
                final int railW = form == Form.MODERN ? 74 : 62;
                if (mouseX < x + railW) {
                    final int row = (int) ((mouseY - (y + 4)) / 13);
                    if (row >= 0 && row < names.length) {
                        page = row;
                        selected = -1;
                        scroll = 0;
                    }
                    return;
                }
            }
            case GNOME -> {
                if (mouseY < y + 14) {
                    int segW = 0;
                    for (final String name : names) {
                        segW += Texts.smallWidth(font(), name) + 10;
                    }
                    int sx = x + (w - segW) / 2;
                    for (int i = 0; i < names.length; i++) {
                        final int tw = Texts.smallWidth(font(), names[i]) + 10;
                        if (mouseX >= sx && mouseX < sx + tw) {
                            page = i;
                            selected = -1;
                            scroll = 0;
                            return;
                        }
                        sx += tw;
                    }
                }
            }
            default -> {
            }
        }
        // The Power page's period: XP's status bar moves it on, Frames 11's buttons pick it.
        if (form == Form.LUNA && page == LUNA_POWER && mouseY >= y + h - STATUS_H) {
            readings.next();
            return;
        }
        if (form == Form.MODERN && page == MODERN_POWER) {
            for (int i = 0; i < periodButtons.length; i++) {
                final int[] b = periodButtons[i];
                if (mouseX >= b[0] && mouseX < b[0] + b[2] && mouseY >= b[1] && mouseY < b[1] + b[3]) {
                    readings.choose(i);
                    return;
                }
            }
        }
        // A page that lists the machine's own processes answers for its rows, its menu and its question.
        if (listsProcesses() && procs.ready()) {
            if (form == Form.MODERN && page == 0 && endButtonHit(mouseX, mouseY, x, y, w, h)) {
                procs.endSelected(false);
                return;
            }
            if (procs.click(mouseX, mouseY, button, page)) {
                return;
            }
        }
        // Then the buttons, then the rows: whichever the click actually landed on.
        if (endButtonHit(mouseX, mouseY, x, y, w, h)) {
            endSelected();
            return;
        }
        if (pressBeside(mouseX, mouseY, x, y, w, h)) {
            return;
        }
        final int[] list = listRect(x, y, w, h);
        if (list != null && mouseX >= list[0] && mouseX < list[0] + list[2]
                && mouseY >= list[1] && mouseY < list[1] + list[3]) {
            final int row = scroll + (int) ((mouseY - list[1]) / ROW_H);
            selected = row >= 0 && row < rows().size() ? row : -1;
        }
    }

    /** The vanilla font, which the hit-tests measure with exactly as the drawing does. */
    private static Font font() {
        return Minecraft.getInstance().font;
    }

    /** Whether a click at the point lands on the End button of the page in front. */
    private boolean endButtonHit(final double mx, final double my, final int x, final int y,
                                 final int w, final int h) {
        final int[] end = endButtonRect(x, y, w, h);
        return end != null && mx >= end[0] && mx < end[0] + end[2] && my >= end[1] && my < end[1] + end[3];
    }

    /*
     * The two buttons that stand after End on Frames 95's Close Program box and on the Applications page of XP's
     * manager, each a button and its gap further on; whether the click landed on one.
     */
    private boolean pressBeside(final double mx, final double my, final int x, final int y, final int w,
                                final int h) {
        final boolean closeBox = form == Form.CLOSE_BOX;
        final int[] end = closeBox || form == Form.LUNA && page == 0 ? endButtonRect(x, y, w, h) : null;
        if (end == null || my < end[1] || my >= end[1] + end[3]) {
            return false;
        }
        // End answers across the gap after it on XP's page, and only on its own face in the box.
        final int pitch = closeBox ? end[2] + 4 : end[2];
        final int which = (int) Math.floor((mx - end[0]) / pitch);
        if (which < 1 || which > 2 || mx - end[0] - which * pitch >= pitch - 4) {
            return false;
        }
        if (closeBox) {
            shutDownOrCancel(which == 1);
        } else if (which == 2) {
            // A new task is started by its name, which this system takes at its prompt.
            ActiveDesktop.openOrFocus(WindowKeys.of(Programs.COMMAND_PROMPT));
        } else if (canEnd()) {
            ActiveDesktop.openOrFocus(selectedRow().label());
        }
        return true;
    }

    /* The Close Program box's other two: Shut Down asks how to, as the Start menu does, and Cancel puts it away. */
    private void shutDownOrCancel(final boolean shutDown) {
        if (!shutDown) {
            ActiveDesktop.closeWindowFor(this);
            return;
        }
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.power().open();
        }
    }

    /*
     * Where the End button of the page in front answers a click, as x, y, width and height, or null when the page
     * has none: the one place both the click and a test read it from, so they never disagree.
     */
    @Nullable
    private int[] endButtonRect(final int x, final int y, final int w, final int h) {
        return switch (form) {
            case CLOSE_BOX -> {
                final int btnH = 13;
                final int bw = (w - 12 - 8) / 3;
                yield new int[] {x + 6, y + h - 6 - btnH, bw, btnH};
            }
            case LUNA -> {
                if (page > 1) {
                    yield null;
                }
                final int py = y + MENU_H + 14;
                final int ph = y + h - STATUS_H - py - 4;
                final int by = py + ph - 17 + 3;
                final int pw = w - 10;
                final int bw = (pw - 8) / 3;
                yield page == 1 ? new int[] {x + 5 + pw - 60, by, 60, 13}
                        : new int[] {x + 5 + pw - 3 * bw - 8, by, bw + 4, 13};
            }
            case MODERN -> page == 0 ? new int[] {x + w - 48, y + 3, 48, 12} : null;
            case PLASMA -> new int[] {x + w - 46, y + (page == 0 ? 29 : 3), 46, 11};
            case GNOME -> page == 0 ? new int[] {x + w - 42, y + 2, 42, 11} : null;
        };
    }

    /** The rectangle the rows of the page in front occupy, or null when this page shows no list. */
    @Nullable
    private int[] listRect(final int x, final int y, final int w, final int h) {
        return switch (form) {
            case CLOSE_BOX -> new int[] {x + 8, y + 8, w - 16, h - 12 - 13 - 24};
            case LUNA -> page > 1 ? null
                    : new int[] {x + 7, y + MENU_H + 24, w - 14, y + h - STATUS_H - (y + MENU_H + 24) - 21};
            case MODERN -> page == 0 || page == MODERN_SERVICES
                    ? new int[] {x + 78, y + 27, w - 86, h - 31} : null;
            case PLASMA -> page == 3 ? null
                    : new int[] {x + 66, y + (page == 0 ? 51 : 25), w - 74, h - (page == 0 ? 55 : 29)};
            case GNOME -> page == 0 ? new int[] {x + 4, y + 25, w - 8, h - 29} : null;
        };
    }

    /** Delete ends what is picked, as the button does. */
    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (key != GLFW.GLFW_KEY_DELETE || !canEnd()) {
            return false;
        }
        if (listsProcesses() && procs.ready()) {
            procs.endSelected(false);
        } else {
            endSelected();
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (listsProcesses() && procs.ready()) {
            procs.scrollBy(-(int) Math.signum(delta));
            return true;
        }
        scroll = Math.max(0, scroll - (int) Math.signum(delta));
        return true;
    }

    /**
     * The Task Manager's colours: a link that is up, the meters' dark face, their fill, the green of their figures
     * and of the graphs' line, the graphs' grid, the words on a chosen row, and how full something is (nearly,
     * fairly, or not).
     */
    private record Colours(int connected, int meterFace, int meterFill, int trace, int grid, int selectedInk,
                           int high, int busy, int calm) {
    }
}
