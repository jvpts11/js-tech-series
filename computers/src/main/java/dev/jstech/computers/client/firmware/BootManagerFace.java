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
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The EFI Boot Manager of Pakard's machines with an Itanic (computers/docs/design/operating-systems.md): the machine
 * read out on one side, the menu of what it can start on the other, and under them what the line chosen is. The
 * self-test is this same menu counting down to its first line, and any key keeps the machine here.
 */
@PaletteHolder
final class BootManagerFace extends AbstractTextFace {

    private Page page = Page.MENU;
    private int at;
    /* The disk whose erasing was asked for once. */
    @Nullable
    private FirmwareStatePayload.Entry erasing;
    @Nullable
    private Text notice;

    private static final Palette<Glass> GLASS = Palettes.declare(JsComputers.MODID, "firmware/boot_manager",
            new Glass(0xFF0A1A4A, 0xFFC8CCD4, 0xFFFFFFFF, 0xFF8EA0D0, 0xFFF0D060, 0xFF5A74C0, 0xFF3A4C8A));

    private static final String FIRMWARE = "2.31";
    private static final int BOX_W = 40;
    private static final int RIGHT = 43;
    private static final int BOX_ROW = 2;
    private static final int BOX_H = 13;
    private static final int LINES_ROW = 4;
    private static final int MOST_LINES = 9;
    private static final int VALUE_X = 14;
    private static final int ABOUT_ROW = 16;
    private static final int ABOUT_H = 11;
    /* The columns a device's reason has on each of its rows. */
    private static final int REASON_W = 78;
    private static final int BAR = 50;
    private static final int KEYS_ROW = 29;
    private static final int TICKS_A_SECOND = 20;

    @Override
    TextScreen screen(final Setup setup) {
        final List<Line> lines = lines(setup);
        at = Math.clamp(at, 0, Math.max(0, lines.size() - 1));
        final TextScreen s = frame(setup, lines, at);
        final Glass g = GLASS.get();
        // Why the device picked does not start stands under it already: asking for it anyway lights it, once.
        final boolean refused = notice != null && !lines.isEmpty() && words(notice).equals(lines.get(at).about());
        if (refused) {
            reason(s, words(notice), g.hot());
        }
        final String said = notice == null || refused ? "" : words(notice);
        s.put(3, 23, cut(said.isEmpty() ? words(HouseTexts.EFI_WAITS) : said, 78), said.isEmpty() ? g.dim() : g.hot());
        keys(s, page == Page.MENU
                ? List.of(new Hint(HouseTexts.EFI_KEY_ARROWS, HouseTexts.EFI_CHOOSE),
                        new Hint(HouseTexts.EFI_KEY_ENTER, HouseTexts.EFI_START))
                : List.of(new Hint(HouseTexts.EFI_KEY_ARROWS, HouseTexts.EFI_CHOOSE),
                        new Hint(HouseTexts.EFI_KEY_BACK, HouseTexts.EFI_BACK)), setup);
        return s;
    }

    @Override
    TextScreen testing(final Setup setup, final int elapsed, final int total) {
        final Text starting = setup.house().starting();
        final TextScreen s = frame(setup, menu(setup), starting.isEmpty() ? 0 : mediumAt(setup));
        final Glass g = GLASS.get();
        if (!starting.isEmpty()) {
            // Told what to start, it starts that: nothing is counted down and nothing is there to choose.
            s.put(3, 23, cut(words(HouseTexts.EFI_BOOTING.with(starting)), 78), g.hot());
            final int along = total <= 0 ? BAR : Math.clamp((long) BAR * elapsed / total, 0, BAR);
            s.put(3, 25, "■".repeat(along), g.hot());
            s.put(3 + along, 25, "─".repeat(BAR - along), g.rest());
            return s;
        }
        final int left = Math.max(1, (total - elapsed + TICKS_A_SECOND - 1) / TICKS_A_SECOND);
        final String counts = words(HouseTexts.EFI_COUNTS);
        s.put(3, 23, counts, g.dim());
        s.put(3 + counts.length(), 23, words(HouseTexts.EFI_SECONDS.of(left)), g.hot());
        final int done = total <= 0 ? BAR : Math.clamp((long) BAR * elapsed / total, 0, BAR);
        s.put(3, 25, "■".repeat(done), g.hot());
        s.put(3 + done, 25, "─".repeat(BAR - done), g.rest());
        s.put(2, KEYS_ROW, words(HouseTexts.EFI_KEY_ANY), g.bright());
        s.put(4 + words(HouseTexts.EFI_KEY_ANY).length(), KEYS_ROW, words(HouseTexts.EFI_STOPS), g.dim());
        return s;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.one("menu", () -> page, to -> page = to == null ? Page.MENU : to, Page.values())
                .number("at", () -> at, to -> at = Math.max(0, to))
                .coded("notice", TextCodecs.CODEC, () -> notice, to -> notice = to);
    }

    @Override
    int ground() {
        return GLASS.get().ground();
    }

    @Override
    void places(final SetupCanvas c, final Setup setup) {
        final int shown = Math.min(MOST_LINES, lines(setup).size() - from());
        for (int i = 0; i < shown; i++) {
            final int row = from() + i;
            answers(c, RIGHT + 1, LINES_ROW + i, BOX_W - 2, 1, () -> {
                if (at == row) {
                    pressed(GLFW.GLFW_KEY_ENTER, setup);
                } else {
                    at = row;
                }
            });
        }
    }

    @Override
    void pressed(final int key, final Setup setup) {
        final List<Line> lines = lines(setup);
        final Line on = lines.isEmpty() ? null : lines.get(Math.clamp(at, 0, lines.size() - 1));
        if (key != GLFW.GLFW_KEY_F) {
            erasing = null;
        }
        notice = null;
        switch (key) {
            case GLFW.GLFW_KEY_UP -> at = Math.max(0, at - 1);
            case GLFW.GLFW_KEY_DOWN -> at = Math.min(Math.max(0, lines.size() - 1), at + 1);
            case GLFW.GLFW_KEY_BACKSPACE -> turn(Page.MENU);
            case GLFW.GLFW_KEY_B -> turn(Page.ORDER);
            case GLFW.GLFW_KEY_S -> {
                if (array(setup)) {
                    turn(Page.STORAGE);
                }
            }
            case GLFW.GLFW_KEY_F -> {
                if (page == Page.ORDER && on != null && on.device() != null) {
                    erase(setup, on.device());
                }
            }
            default -> {
                if (enter(key) && on != null) {
                    on.enter().run();
                }
            }
        }
    }

    private void turn(final Page to) {
        page = to;
        at = 0;
    }

    /* The two boxes over the one of the line chosen, with those lines in the right one. */
    private TextScreen frame(final Setup setup, final List<Line> lines, final int chosen) {
        final Glass g = GLASS.get();
        final HouseMachine m = new HouseMachine(setup);
        final TextScreen s = new TextScreen(COLUMNS, ROWS, g.ink(), g.ground());
        s.fill(0, 0, COLUMNS, 1, g.ground(), g.ink());
        s.put(1, 0, cut(words(HouseTexts.EFI_MAKER.with(m.name())), 50), g.ground());
        s.put(54, 0, words(HouseTexts.EFI_MANAGER), g.ground());
        box(s, 1, BOX_ROW, BOX_W, BOX_H, words(HouseTexts.EFI_OVERVIEW));
        overview(s, m, setup);
        box(s, RIGHT, BOX_ROW, BOX_W, BOX_H, words(page.title));
        final int from = Math.clamp(chosen - MOST_LINES + 1, 0, Math.max(0, lines.size() - MOST_LINES));
        for (int i = 0; i < Math.min(MOST_LINES, lines.size() - from); i++) {
            final Line line = lines.get(from + i);
            final boolean on = from + i == chosen;
            if (on) {
                s.fill(RIGHT + 1, LINES_ROW + i, BOX_W - 2, 1, g.ground(), g.ink());
            }
            s.put(RIGHT + 3, LINES_ROW + i, cut(line.name(), BOX_W - 5), on ? g.ground()
                    : line.quiet() ? g.dim() : g.ink());
        }
        if (!lines.isEmpty()) {
            final Line on = lines.get(Math.clamp(chosen, 0, lines.size() - 1));
            box(s, 1, ABOUT_ROW, 82, ABOUT_H, cut(on.name(), 70));
            about(s, m, on);
        }
        return s;
    }

    private static void box(final TextScreen s, final int column, final int row, final int width, final int height,
                            final String title) {
        final Glass g = GLASS.get();
        s.box(column, row, width, height, g.line(), g.ground(), false);
        s.put(column + 2, row, " " + title + " ", g.bright());
    }

    private static void overview(final TextScreen s, final HouseMachine m, final Setup setup) {
        final FirmwareStatePayload.Machine of = m.machine();
        final FirmwareStatePayload.Thermal thermal = setup.state() == null ? null : setup.state().thermal();
        final List<Fact> facts = new ArrayList<>();
        facts.add(new Fact(HouseTexts.EFI_MODEL, m.name()));
        facts.add(new Fact(HouseTexts.EFI_BOARD, m.board()));
        facts.add(new Fact(HouseTexts.EFI_SERIAL, "USE" + m.hex().toUpperCase(Locale.ROOT)));
        facts.add(new Fact(HouseTexts.EFI_FIRMWARE, FIRMWARE));
        facts.add(new Fact(HouseTexts.EFI_PROCESSOR, m.processors()));
        facts.add(new Fact(HouseTexts.EFI_CLOCK, SetupPaint.gigahertz(of.cpuMhz(), 2) + " GHz"));
        facts.add(new Fact(HouseTexts.EFI_MEMORY, words(HouseTexts.EFI_MODULES.with(of.ramMb(), of.ramModules()))));
        if (thermal != null) {
            facts.add(new Fact(HouseTexts.EFI_FANS, words(HouseTexts.EFI_TURNING.with(thermal.fans(),
                    thermal.fanSeats(), thermal.celsius()))));
        }
        facts.add(new Fact(HouseTexts.EFI_CONSOLE, words(HouseTexts.EFI_VIDEO)));
        for (int i = 0; i < facts.size(); i++) {
            s.put(3, LINES_ROW + i, words(facts.get(i).name()), GLASS.get().dim());
            s.put(VALUE_X, LINES_ROW + i, cut(facts.get(i).value(), BOX_W - VALUE_X), GLASS.get().ink());
        }
    }

    private static void about(final TextScreen s, final HouseMachine m, final Line on) {
        final Glass g = GLASS.get();
        final FirmwareStatePayload.Entry e = on.device();
        if (e == null) {
            s.put(3, 18, cut(on.about(), 78), g.ink());
            return;
        }
        fact(s, 18, HouseTexts.EFI_PATH, path(m, e));
        fact(s, 19, HouseTexts.EFI_DEVICE, HouseMachine.device(e) + (e.size().isEmpty() ? "" : ", " + e.size()));
        fact(s, 20, HouseTexts.EFI_HOLDS, HouseMachine.holds(e));
        if (!on.about().isEmpty()) {
            reason(s, on.about(), g.dim());
        }
    }

    /* Why a device does not start, whole: on two rows when one is too short for it. */
    private static void reason(final TextScreen s, final String why, final int color) {
        final int breakAt = why.length() <= REASON_W ? why.length() : why.lastIndexOf(' ', REASON_W);
        s.put(3, 21, why.substring(0, breakAt), color);
        s.put(3, 22, cut(why.substring(breakAt).strip(), REASON_W), color);
    }

    private static void fact(final TextScreen s, final int row, final TextKey name, final String value) {
        s.put(3, row, words(name), GLASS.get().dim());
        s.put(VALUE_X, row, cut(value, 66), GLASS.get().ink());
    }

    private void keys(final TextScreen s, final List<Hint> hints, final Setup setup) {
        final List<Hint> all = new ArrayList<>(hints);
        if (page != Page.ORDER) {
            all.add(new Hint(null, HouseTexts.EFI_TO_ORDER));
        } else {
            all.add(new Hint(null, HouseTexts.EFI_ERASE));
        }
        if (array(setup) && page != Page.STORAGE) {
            all.add(new Hint(null, HouseTexts.EFI_TO_STORAGE));
        }
        int x = 2;
        for (final Hint hint : all) {
            final String key = hint.key() == null ? letterOf(hint.does()) : words(hint.key());
            s.put(x, KEYS_ROW, key, GLASS.get().bright());
            x += key.length() + 2;
            s.put(x, KEYS_ROW, words(hint.does()), GLASS.get().dim());
            x += words(hint.does()).length() + 5;
        }
    }

    /* The letters are the ones that work, whatever the language the rest is read in. */
    private static String letterOf(final TextKey does) {
        return does == HouseTexts.EFI_TO_ORDER ? "B" : does == HouseTexts.EFI_ERASE ? "F" : "S";
    }

    private List<Line> lines(final Setup setup) {
        return switch (page) {
            case MENU -> menu(setup);
            case ORDER -> order(setup);
            case STORAGE -> storage(setup);
        };
    }

    /* The line of the first medium the machine can start from, which is the one it was told to. */
    private int mediumAt(final Setup setup) {
        final List<Line> lines = menu(setup);
        for (int i = 0; i < lines.size(); i++) {
            final FirmwareStatePayload.Entry e = lines.get(i).device();
            if (e != null && e.bootable() && e.kind() == FirmwareStatePayload.KIND_MEDIA) {
                return i;
            }
        }
        return 0;
    }

    private List<Line> menu(final Setup setup) {
        final List<Line> out = new ArrayList<>();
        for (final FirmwareStatePayload.Entry e : new HouseMachine(setup).devices()) {
            final String why = setup.refusal(e);
            out.add(new Line(HouseMachine.holds(e), why, e, !e.bootable(), () -> {
                if (why.isEmpty()) {
                    setup.startNow(e, false);
                } else {
                    notice = Text.literal(why);
                }
            }));
        }
        out.add(new Line(words(HouseTexts.EFI_ORDER), "", null, true, () -> turn(Page.ORDER)));
        if (array(setup)) {
            out.add(new Line(words(HouseTexts.EFI_STORAGE), "", null, true, () -> turn(Page.STORAGE)));
        }
        out.add(new Line(words(HouseTexts.EFI_RESTART), words(HouseTexts.EFI_RESTART_ABOUT), null, true,
                () -> setup.act(FirmwareActionPayload.ACTION_RESET, 0L)));
        out.add(new Line(words(HouseTexts.EFI_OFF), words(HouseTexts.EFI_OFF_ABOUT), null, true, setup::switchOff));
        return out;
    }

    private List<Line> order(final Setup setup) {
        final HouseMachine m = new HouseMachine(setup);
        final List<Line> out = new ArrayList<>();
        final boolean on = m.house().autoBoot();
        out.add(new Line(words(HouseTexts.EFI_BY_ITSELF.with(words(on ? HouseTexts.EFI_YES : HouseTexts.EFI_NO))),
                words(HouseTexts.EFI_AUTO_ABOUT), null, false, () -> setup.autoBoot(!on)));
        int place = 1;
        for (final FirmwareStatePayload.Entry e : m.devices()) {
            if (e.kind() == FirmwareStatePayload.KIND_DISK) {
                out.add(new Line(place++ + ". " + HouseMachine.holds(e), words(HouseTexts.EFI_FIRST_ABOUT), e,
                        !e.bootable(), () -> {
                            setup.act(FirmwareActionPayload.ACTION_SET_BOOT, e.ref());
                            at = 1;
                        }));
            }
        }
        return out;
    }

    private List<Line> storage(final Setup setup) {
        final List<Line> out = new ArrayList<>();
        for (final RaidMode mode : RaidMode.values()) {
            final boolean usable = setup.usable(mode);
            out.add(new Line((mode == setup.currentRaid() ? "* " : "  ") + mode.serializedName(),
                    words(HouseTexts.EFI_ARRAY_ABOUT), null, !usable, () -> {
                        if (!usable) {
                            notice = HouseTexts.ARRAY_NEEDS.with(mode.serializedName(), mode.minDrives(),
                                    setup.state() == null ? 0 : setup.state().raid().drives());
                        } else if (setup.array(mode)) {
                            notice = HouseTexts.ARRAY_SET.with(mode.serializedName());
                        } else if (setup.raidArmed()) {
                            notice = HouseTexts.ARRAY_AGAIN.text();
                        }
                    }));
        }
        return out;
    }

    private void erase(final Setup setup, final FirmwareStatePayload.Entry disk) {
        if (erasing == null || erasing.ref() != disk.ref()) {
            erasing = disk;
            notice = HouseTexts.FORMAT_AGAIN.with(disk.device());
            return;
        }
        erasing = null;
        setup.act(FirmwareActionPayload.ACTION_FORMAT, disk.ref());
        notice = HouseTexts.FORMATTED.with(disk.device());
    }

    @Override
    public void told(final Setup setup) {
        if (setup.house().failed() && notice == null) {
            final String complaint = new HouseMachine(setup).complaint();
            notice = complaint.isEmpty() ? HouseTexts.NOTHING_TO_START.text() : Text.literal(complaint);
        }
    }

    private int from() {
        return Math.max(0, at - MOST_LINES + 1);
    }

    private static boolean array(final Setup setup) {
        return setup.state() != null && setup.state().raid().present();
    }

    private static String path(final HouseMachine m, final FirmwareStatePayload.Entry e) {
        return switch (e.kind()) {
            case FirmwareStatePayload.KIND_DISK -> "Acpi(PKD0002,100)/Pci(1|0)/Scsi(Pun" + e.ref() + ",Lun0)/HD(Part"
                    + Math.max(1, e.partition()) + ")";
            case FirmwareStatePayload.KIND_MEDIA -> "Acpi(PKD0002,0)/Pci(2|0)/Ata(Primary,"
                    + Math.max(0, m.drives().indexOf(e)) + ")";
            default -> "Acpi(PKD0002,0)/Pci(3|0)/Mac(00306E" + m.hex().toUpperCase(Locale.ROOT) + ")";
        };
    }

    /** What the right box lists. */
    private enum Page {
        MENU(HouseTexts.EFI_BOOT_MENU),
        ORDER(HouseTexts.EFI_ORDER),
        STORAGE(HouseTexts.EFI_STORAGE);

        private final TextKey title;

        Page(final TextKey title) {
            this.title = title;
        }
    }

    /**
     * A line of the right box.
     *
     * @param about  what the box under it says of it; empty when its device says enough
     * @param device the device it is about, or null
     * @param quiet  whether it is written as one that matters less
     */
    private record Line(String name, String about, @Nullable FirmwareStatePayload.Entry device, boolean quiet,
                        Runnable enter) {
    }

    /** A key along the foot and what it does; a null one is the letter that does it. */
    private record Hint(@Nullable TextKey key, TextKey does) {
    }

    private record Fact(TextKey name, String value) {
    }

    /**
     * The glass's colours: its deep blue, the grey it writes in, what stands out, what matters less, the countdown, the
     * boxes' lines and the part of the bar still to come.
     */
    private record Glass(int ground, int ink, int bright, int dim, int hot, int line, int rest) {
    }
}
