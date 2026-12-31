/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareHouseState;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Hardware Management Console of IMB's later Mainframes (computers/docs/design/operating-systems.md): the cabinet
 * and its partition in a tree, the partition in a table with what can be done to it, the panel that loads it, its
 * disks, and what the hardware has to report. A common Mainframe is one partition, which holds all there is in it.
 */
@PaletteHolder
final class ManagementConsoleFace extends AbstractHouseFace {

    private Panel panel = Panel.LOAD;
    /* The device the load panel is on, by its place among those the machine lists, and which disk is shown first. */
    private int device;
    private int scroll;
    private boolean clear;
    @Nullable
    private FirmwareStatePayload.Entry erasing;
    @Nullable
    private Text notice;

    private static final Palette<Paper> PAPER = Palettes.declare(JsComputers.MODID, "firmware/management_console",
            new Paper(0xFFF4F6FA, 0xFF12161E, 0xFFE8EEF6, 0xFF8AA0BC, 0xFF38C8F0, 0xFFFFFFFF, 0xFFC4D0E0, 0xFF1C2430,
                    0xFF5E6B7E, 0xFFDBE9F8, 0xFF1F5FAE, 0xFF9AB0C8, 0xFFE8EEF6, 0xFFE2E8F0, 0xFFC8781A, 0xFF38A0D8,
                    0xFFE4EEF6, 0xFF1F5F84));

    private static final ResourceLocation MARK = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "textures/gui/house/imb_mark_dark.png");
    private static final int MARK_W = 47;
    private static final int MARK_H = 16;
    private static final String PARTITION = "LP1";
    private static final String FIRMWARE = "9.0.2";
    private static final int HEAD = 24;
    private static final int TREE_W = 112;
    private static final int LEFT = 122;
    private static final int TABLE_Y = 60;
    private static final int TABLE_H = 82;
    private static final int PANEL_Y = 190;
    private static final int PANEL_W = 236;
    private static final int PANEL_H = 138;
    private static final int REPORT_X = LEFT + 244;
    private static final int REPORT_W = 136;
    private static final int DISK_ROWS = 6;
    private static final int DISK_ROW_H = 17;
    private static final int MOST_MESSAGES = 5;
    private static final int TICKS_A_SECOND = 20;
    /* How worn a supply is when the console starts to report it. */
    private static final float WORN = 0.8f;
    private static final int[] COLUMNS = {6, 78, 150, 232, 294, 340};
    private static final List<TextKey> HEADS = List.of(HouseTexts.HMC_PARTITION, HouseTexts.HMC_STATUS,
            HouseTexts.HMC_SYSTEM, HouseTexts.HMC_PROCESSORS, HouseTexts.HMC_MEMORY, HouseTexts.HMC_USES);

    @Override
    public void paint(final SetupCanvas c, final Setup setup) {
        final Paper p = PAPER.get();
        final HouseMachine m = new HouseMachine(setup);
        frame(c, setup, m, false);
        HousePen.bold(c, PARTITION, LEFT, 153, p.ink(), 1.0f);
        if (notice != null) {
            HousePen.text(c, words(notice), LEFT + 34, 154, W - LEFT - 48, p.warn());
        }
        final HousePen.Look on = new HousePen.Look(p.accent(), p.accent(), p.paper());
        final HousePen.Look off = new HousePen.Look(p.paper(), p.edge(), p.ink());
        int x = LEFT;
        for (final Task task : Task.values()) {
            HousePen.button(c, words(task.name), x, 166, 58, 15, task.panel == panel ? on : off,
                    () -> does(task, setup));
            x += 63;
        }
        c.box(LEFT, PANEL_Y, PANEL_W, PANEL_H, p.paper(), p.line());
        c.fill(LEFT + 1, PANEL_Y + 1, PANEL_W - 2, 13, p.band());
        switch (panel) {
            case LOAD -> load(c, setup, m, on, off);
            case DISKS -> disks(c, setup, m, off);
            case MESSAGES -> messages(c, setup, m);
        }
        report(c, setup, m);
    }

    @Override
    public void paintStart(final SetupCanvas c, final Setup setup, final int elapsed, final int total) {
        final Paper p = PAPER.get();
        final HouseMachine m = new HouseMachine(setup);
        frame(c, setup, m, true);
        final int left = Math.max(1, (total - elapsed + TICKS_A_SECOND - 1) / TICKS_A_SECOND);
        HousePen.text(c, words(HouseTexts.HMC_COUNTS.of(left)), LEFT, 154, W - LEFT - 14, p.ink());
        final int room = W - LEFT - 10;
        c.fill(LEFT, 168, room, 5, p.row());
        c.fill(LEFT, 168, total <= 0 ? room : Math.min(room, room * elapsed / total), 5, p.accent());
        report(c, setup, m);
    }

    @Override
    void pressed(final int key, final Setup setup) {
        final List<FirmwareStatePayload.Entry> all = setup.rows();
        switch (key) {
            case GLFW.GLFW_KEY_TAB -> turn(panel.next());
            case GLFW.GLFW_KEY_UP -> move(setup, -1);
            case GLFW.GLFW_KEY_DOWN -> move(setup, 1);
            case GLFW.GLFW_KEY_SPACE -> clear = !clear;
            default -> {
                if (enter(key) && !all.isEmpty()) {
                    start(setup);
                }
            }
        }
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.one("panel", () -> panel, to -> panel = to == null ? Panel.LOAD : to, Panel.values())
                .number("device", () -> device, to -> device = Math.max(0, to))
                .number("scroll", () -> scroll, to -> scroll = Math.max(0, to))
                .on("clear", () -> clear, to -> clear = to)
                .coded("notice", TextCodecs.CODEC, () -> notice, to -> notice = to);
    }

    @Override
    public void told(final Setup setup) {
        device = Math.clamp(device, 0, Math.max(0, setup.rows().size() - 1));
    }

    @Override
    public NetColours network() {
        final Paper p = PAPER.get();
        return new NetColours(p.ground(), p.paper(), p.chosen(), p.accent(), p.paper(), p.ink(), p.dim());
    }

    private void turn(final Panel to) {
        panel = to;
        scroll = 0;
        erasing = null;
    }

    private void move(final Setup setup, final int way) {
        if (panel == Panel.DISKS) {
            scroll = Math.clamp(scroll + way, 0, Math.max(0, new HouseMachine(setup).disks().size() - DISK_ROWS));
        } else {
            device = Math.clamp(device + way, 0, Math.max(0, setup.rows().size() - 1));
        }
    }

    private void does(final Task task, final Setup setup) {
        notice = null;
        switch (task) {
            case LOAD, DISKS, MESSAGES -> turn(task.panel);
            // Activating is testing it all and then loading what it loads by itself; a reset only tests it.
            case ACTIVATE -> {
                final FirmwareStatePayload.Entry first = new HouseMachine(setup).first();
                if (first == null) {
                    notice = HouseTexts.NOTHING_TO_START.text();
                } else {
                    setup.startNow(first, true);
                }
            }
            case STOP -> setup.switchOff();
            case RESET -> setup.act(FirmwareActionPayload.ACTION_RESET, 0L);
        }
    }

    private void start(final Setup setup) {
        final FirmwareStatePayload.Entry e = setup.rows().get(Math.min(device, setup.rows().size() - 1));
        final String why = setup.refusal(e);
        notice = why.isEmpty() ? null : Text.literal(why);
        if (why.isEmpty()) {
            setup.startNow(e, clear);
        }
    }

    /* The bar along the top, the tree, the cabinet's name and state, and the table of its partitions. */
    private void frame(final SetupCanvas c, final Setup setup, final HouseMachine m, final boolean testing) {
        final Paper p = PAPER.get();
        c.fill(0, 0, W, H, p.ground());
        c.fill(0, 0, W, HEAD, p.bar());
        HousePen.picture(c, MARK, MARK_W, MARK_H, 8.0f, 5.0f, HousePen.SIZE);
        c.text(words(HouseTexts.HMC_TITLE), 62, 8, p.barInk());
        HousePen.right(c, words(HouseTexts.HMC_SERIAL.with(m.name(), "02-" + m.hex().toUpperCase(Locale.ROOT))), W - 10,
                9, 200, p.barDim());
        c.fill(0, HEAD, W, 1, p.stripe());
        c.fill(0, HEAD + 1, TREE_W, H - HEAD - 1, p.paper());
        c.fill(TREE_W, HEAD + 1, 1, H - HEAD - 1, p.line());
        tree(c, setup, m);
        c.sized(c.cut(m.name(), 180), LEFT, 33, p.ink(), 1.5f);
        final FirmwareStatePayload.Machine of = m.machine();
        final FirmwareHouseState.Part part = part(m);
        final int celsius = setup.state() == null || setup.state().thermal() == null ? 0
                : setup.state().thermal().celsius();
        HousePen.text(c, words(HouseTexts.HMC_ABOUT.of(part.processors(), of.eraLabel(), part.processors(),
                HouseMachine.amount(of.ramMb()), celsius)), LEFT, 48, 290, p.dim());
        final String state = words(testing ? HouseTexts.HMC_ACTIVATING : HouseTexts.HMC_NOT_OPERATING);
        c.box(W - 84, 34, 72, 14, p.stateGround(), p.standby());
        HousePen.middle(c, state, W - 48, 38, 68, p.stateInk());
        c.box(LEFT, TABLE_Y, W - LEFT - 10, TABLE_H, p.paper(), p.line());
        c.fill(LEFT + 1, TABLE_Y + 1, W - LEFT - 12, 13, p.band());
        for (int i = 0; i < HEADS.size(); i++) {
            HousePen.text(c, words(HEADS.get(i)), LEFT + COLUMNS[i], 64, 60, p.dim());
        }
        final int y = TABLE_Y + 14;
        c.fill(LEFT + 1, y, W - LEFT - 12, DISK_ROW_H, p.chosen());
        c.box(LEFT + 6, y + 5, 7, 7, p.accent(), p.accent());
        HousePen.bold(c, PARTITION, LEFT + 18, y + 5, p.ink(), HousePen.SIZE);
        c.fill(LEFT + 78, y + 6, 5, 5, testing ? p.standby() : p.edge());
        HousePen.text(c, state, LEFT + 87, y + 5, 60, p.ink());
        final FirmwareStatePayload.Entry first = m.first();
        HousePen.text(c, first == null ? words(HouseTexts.HMC_NOTHING_LOADED) : HouseMachine.holds(first), LEFT + 150,
                y + 5, 78, p.ink());
        HousePen.text(c, String.valueOf(part.processors()), LEFT + 232, y + 5, 50, p.ink());
        HousePen.text(c, HouseMachine.amount(part.memoryMb()), LEFT + 294, y + 5, 44, p.ink());
        c.fill(LEFT + 340, y + 6, 30, 5, p.row());
    }

    private void tree(final SetupCanvas c, final Setup setup, final HouseMachine m) {
        final Paper p = PAPER.get();
        final int count = reports(setup, m).size();
        int y = 34;
        y = branch(c, words(HouseTexts.HMC_SYSTEMS), 0, y, false, null);
        y = branch(c, m.name(), 1, y, false, null);
        y = branch(c, PARTITION, 2, y, true, null);
        y = branch(c, words(HouseTexts.HMC_TASKS), 0, y, false, null);
        for (final Panel each : Panel.values()) {
            final int top = y;
            y = branch(c, words(each.title), 1, y, false, () -> turn(each));
            if (each == Panel.MESSAGES && count > 0) {
                c.fill(96, top - 1, 10, 9, p.warn());
                HousePen.middle(c, String.valueOf(count), 101, top + 1, 10, p.paper());
            }
        }
    }

    private static int branch(final SetupCanvas c, final String name, final int depth, final int y, final boolean on,
                              @Nullable final Runnable pressed) {
        final Paper p = PAPER.get();
        if (on) {
            c.fill(0, y - 3, TREE_W, 13, p.chosen());
            c.fill(0, y - 3, 2, 13, p.accent());
        }
        final int x = 10 + depth * 9;
        if (depth == 0) {
            HousePen.bold(c, name, x, y, p.dim(), HousePen.SIZE);
        } else {
            HousePen.text(c, name, x, y, TREE_W - x - 4, p.ink());
        }
        if (pressed != null) {
            c.answers(0, y - 3, TREE_W, 13, pressed);
        }
        return y + 14;
    }

    /* The panel that loads the partition: from what, how, and what it loads by itself. */
    private void load(final SetupCanvas c, final Setup setup, final HouseMachine m, final HousePen.Look on,
                      final HousePen.Look off) {
        final Paper p = PAPER.get();
        final List<FirmwareStatePayload.Entry> all = setup.rows();
        title(c, words(HouseTexts.HMC_LOAD_PARTITION.with(PARTITION)));
        final FirmwareStatePayload.Entry e = all.isEmpty() ? null : all.get(Math.min(device, all.size() - 1));
        final FirmwareStatePayload.Entry first = m.first();
        field(c, 211, HouseTexts.HMC_LOAD_FROM, e == null ? "" : described(e),
                () -> device = all.isEmpty() ? 0 : (device + 1) % all.size());
        field(c, 230, HouseTexts.HMC_LOAD_TYPE, words(clear ? HouseTexts.HMC_CLEAR : HouseTexts.HMC_NORMAL),
                () -> clear = !clear);
        field(c, 249, HouseTexts.HMC_FIRST, first == null ? "" : described(first), null);
        tick(c, 270, HouseTexts.HMC_CLEAR_MEMORY, clear, () -> clear = !clear);
        final boolean auto = m.house().autoBoot();
        tick(c, 283, HouseTexts.HMC_BY_ITSELF, auto, () -> setup.autoBoot(!auto));
        HousePen.button(c, words(HouseTexts.HMC_KEEP_FIRST), LEFT + 8, 306, 100, 14, off, () -> {
            if (e != null && e.kind() == FirmwareStatePayload.KIND_DISK) {
                notice = null;
                setup.act(FirmwareActionPayload.ACTION_SET_BOOT, e.ref());
            } else {
                notice = HouseTexts.ONLY_DISKS_FIRST.text();
            }
        });
        HousePen.button(c, words(HouseTexts.CHIP_CANCEL), LEFT + 116, 306, 52, 14, off, () -> {
            device = 0;
            clear = false;
            notice = null;
        });
        HousePen.button(c, words(HouseTexts.HMC_LOAD), LEFT + 174, 306, 52, 14, on, () -> {
            if (!all.isEmpty()) {
                start(setup);
            }
        });
        if (setup.hasInstaller()) {
            c.installs(LEFT + 174, 306, 52, 14);
        }
    }

    private void disks(final SetupCanvas c, final Setup setup, final HouseMachine m, final HousePen.Look off) {
        final Paper p = PAPER.get();
        title(c, words(HouseTexts.HMC_DISKS));
        final List<FirmwareStatePayload.Entry> all = m.disks();
        final FirmwareStatePayload.Entry first = m.first();
        scroll = Math.clamp(scroll, 0, Math.max(0, all.size() - DISK_ROWS));
        for (int i = 0; i < Math.min(DISK_ROWS, all.size() - scroll); i++) {
            final FirmwareStatePayload.Entry e = all.get(scroll + i);
            final int y = PANEL_Y + 18 + i * DISK_ROW_H;
            HousePen.bold(c, "D" + (e.ref() + 1), LEFT + 8, y + 4, p.ink(), HousePen.SIZE);
            HousePen.text(c, HouseMachine.holds(e), LEFT + 34, y + 4, 82, e.bootable() ? p.ink() : p.dim());
            HousePen.text(c, e.size(), LEFT + 118, y + 4, 34, p.dim());
            if (first != null && first.ref() == e.ref() && first.kind() == e.kind()) {
                HousePen.right(c, words(HouseTexts.HMC_FIRST_IS), LEFT + 194, y + 4, 44, p.accent());
            }
            final boolean armed = erasing != null && erasing.ref() == e.ref();
            HousePen.button(c, words(armed ? HouseTexts.HMC_ERASE_SURE : HouseTexts.HMC_ERASE), LEFT + 198, y + 2, 32,
                    12, off, () -> {
                        if (armed) {
                            erasing = null;
                            setup.act(FirmwareActionPayload.ACTION_FORMAT, e.ref());
                        } else {
                            erasing = e;
                        }
                    });
            c.fill(LEFT + 1, y + DISK_ROW_H - 1, PANEL_W - 2, 1, p.row());
        }
    }

    private static void messages(final SetupCanvas c, final Setup setup, final HouseMachine m) {
        title(c, words(HouseTexts.HMC_MESSAGES));
        final List<Report> all = reports(setup, m);
        if (all.isEmpty()) {
            HousePen.text(c, words(HouseTexts.HMC_NO_MESSAGES), LEFT + 8, PANEL_Y + 22, PANEL_W - 16, PAPER.get().dim());
        }
        for (int i = 0; i < Math.min(MOST_MESSAGES, all.size()); i++) {
            report(c, all.get(i), LEFT + 8, PANEL_Y + 20 + i * 23, PANEL_W - 24);
        }
    }

    /* What the hardware has to say, and how it is, in the panel at the right. */
    private static void report(final SetupCanvas c, final Setup setup, final HouseMachine m) {
        final Paper p = PAPER.get();
        c.box(REPORT_X, PANEL_Y, REPORT_W, PANEL_H, p.paper(), p.line());
        c.fill(REPORT_X + 1, PANEL_Y + 1, REPORT_W - 2, 13, p.band());
        HousePen.bold(c, words(HouseTexts.HMC_HARDWARE), REPORT_X + 8, 194, p.ink(), HousePen.SIZE);
        final List<Report> all = reports(setup, m);
        if (all.isEmpty()) {
            HousePen.text(c, words(HouseTexts.HMC_NO_MESSAGES), REPORT_X + 8, 212, REPORT_W - 16, p.dim());
        } else {
            report(c, all.getFirst(), REPORT_X + 8, 210, REPORT_W - 26);
        }
        final FirmwareStatePayload state = setup.state();
        final FirmwareStatePayload.Psu psu = state == null ? null : state.psu();
        final FirmwareStatePayload.Thermal thermal = state == null ? null : state.thermal();
        int y = 256;
        if (psu != null) {
            y = fact(c, y, HouseTexts.HMC_POWER, words(HouseTexts.HMC_POWER_IS.with(kilowatts(m.house().watts()),
                    kilowatts(psu.spec().wattage()))));
        }
        if (thermal != null) {
            y = fact(c, y, HouseTexts.HMC_TEMPERATURE, words(HouseTexts.HMC_CELSIUS.with(thermal.celsius())));
            y = fact(c, y, HouseTexts.HMC_FANS, words(HouseTexts.HMC_FANS_ARE.with(thermal.fans(),
                    thermal.fanSeats())));
        }
        fact(c, y, HouseTexts.HMC_FIRMWARE, FIRMWARE);
    }

    private static int fact(final SetupCanvas c, final int y, final TextKey name, final String value) {
        HousePen.text(c, words(name), REPORT_X + 8, y, 56, PAPER.get().dim());
        HousePen.right(c, value, REPORT_X + REPORT_W - 8, y, 70, PAPER.get().ink());
        return y + 14;
    }

    private static void report(final SetupCanvas c, final Report said, final int x, final int y, final int room) {
        c.fill(x, y, 3, 19, PAPER.get().warn());
        HousePen.text(c, words(said.what()), x + 8, y + 1, room, PAPER.get().ink());
        HousePen.text(c, words(said.more()), x + 8, y + 11, room, PAPER.get().dim());
    }

    /* Everything worth reporting: a load that failed, a supply that is worn, a trip for heat, and empty bays. */
    private static List<Report> reports(final Setup setup, final HouseMachine m) {
        final FirmwareStatePayload state = setup.state();
        final List<Report> out = new ArrayList<>();
        if (state == null) {
            return out;
        }
        if (m.house().failed()) {
            out.add(new Report(HouseTexts.HMC_LOAD_FAILED.text(), m.house().complaint().isEmpty()
                    ? HouseTexts.NOTHING_TO_START.text() : m.house().complaint()));
        }
        if (state.psu() != null && state.psu().condition().worst(state.psu().spec()) >= WORN) {
            out.add(new Report(HouseTexts.HMC_SUPPLY_WORN.text(), state.psu().name()));
        }
        if (state.thermal() != null && state.thermal().lastTrip() > 0) {
            out.add(new Report(HouseTexts.HMC_TRIPPED.text(),
                    HouseTexts.HMC_TRIPPED_AT.with(state.thermal().lastTrip())));
        }
        final Set<Long> taken = new LinkedHashSet<>();
        m.disks().forEach(e -> taken.add(e.ref()));
        final int empty = m.house().bays() - taken.size();
        if (empty == 1) {
            long bay = 0L;
            while (taken.contains(bay)) {
                bay++;
            }
            out.add(new Report(HouseTexts.HMC_NO_DISK.with(bay + 1), HouseTexts.HMC_SEE_BAYS.text()));
        } else if (empty > 1) {
            out.add(new Report(HouseTexts.HMC_NO_DISKS.with(empty), HouseTexts.HMC_SEE_BAYS.text()));
        }
        return out;
    }

    private static void title(final SetupCanvas c, final String title) {
        HousePen.bold(c, title, LEFT + 8, PANEL_Y + 4, PAPER.get().ink(), HousePen.SIZE);
    }

    private static void field(final SetupCanvas c, final int y, final TextKey name, final String value,
                              @Nullable final Runnable pressed) {
        final Paper p = PAPER.get();
        HousePen.text(c, words(name), LEFT + 8, y + 3, 56, p.dim());
        c.box(LEFT + 66, y, 160, 13, p.paper(), p.edge());
        HousePen.text(c, value, LEFT + 71, y + 4, 150, p.ink());
        if (pressed != null) {
            c.answers(LEFT + 66, y, 160, 13, pressed);
        }
    }

    private static void tick(final SetupCanvas c, final int y, final TextKey name, final boolean on,
                             final Runnable pressed) {
        final Paper p = PAPER.get();
        c.box(LEFT + 66, y, 8, 8, on ? p.accent() : p.paper(), on ? p.accent() : p.edge());
        if (on) {
            // The tick, a pixel at a time: down to its foot and up.
            for (int i = 0; i < 5; i++) {
                c.fill(LEFT + 68 + i, y + (i < 2 ? 4 + i : 7 - i), 1, 1, p.paper());
            }
        }
        HousePen.text(c, words(name), LEFT + 79, y + 1, 150, p.ink());
        c.answers(LEFT + 66, y, 160, 9, pressed);
    }

    private static String described(final FirmwareStatePayload.Entry e) {
        if (e.kind() == FirmwareStatePayload.KIND_DISK) {
            return "D" + (e.ref() + 1) + ", " + e.size() + ", " + HouseMachine.holds(e);
        }
        return HouseMachine.device(e) + ", " + HouseMachine.holds(e);
    }

    private static String kilowatts(final int watts) {
        return String.format(Locale.ROOT, "%.1f", watts / 1_000.0);
    }

    private static FirmwareHouseState.Part part(final HouseMachine m) {
        return m.house().parts().isEmpty() ? new FirmwareHouseState.Part(0, 0, 0, 0) : m.house().parts().getFirst();
    }

    /** What the panel under the table is for. */
    private enum Panel {
        LOAD(HouseTexts.HMC_LOAD),
        DISKS(HouseTexts.HMC_DISKS),
        MESSAGES(HouseTexts.HMC_MESSAGES);

        private final TextKey title;

        Panel(final TextKey title) {
            this.title = title;
        }

        private Panel next() {
            return switch (this) {
                case LOAD -> DISKS;
                case DISKS -> MESSAGES;
                case MESSAGES -> LOAD;
            };
        }
    }

    /** What can be done to the partition. */
    private enum Task {
        LOAD(HouseTexts.HMC_LOAD, Panel.LOAD),
        ACTIVATE(HouseTexts.HMC_ACTIVATE, null),
        STOP(HouseTexts.HMC_STOP, null),
        RESET(HouseTexts.HMC_RESET, null),
        DISKS(HouseTexts.HMC_DISKS, Panel.DISKS),
        MESSAGES(HouseTexts.HMC_MESSAGES, Panel.MESSAGES);

        private final TextKey name;
        @Nullable
        private final Panel panel;

        Task(final TextKey name, @Nullable final Panel panel) {
            this.name = name;
            this.panel = panel;
        }
    }

    /** Something the hardware has to say, and the line under it. */
    private record Report(Text what, Text more) {
    }

    /**
     * The console's colours: its ground, the bar along the top with what is written on it and what matters less there,
     * the stripe under it, the panels, their lines, the ink, what matters less, a row that is chosen, the accent, a
     * field's edge, a panel's head, the lines between rows, a warning, what stands by, and the state's ground and ink.
     */
    private record Paper(int ground, int bar, int barInk, int barDim, int stripe, int paper, int line, int ink,
                         int dim, int chosen, int accent, int edge, int band, int row, int warn, int standby,
                         int stateGround, int stateInk) {
    }
}
