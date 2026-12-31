/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import static dev.jstech.computers.client.FirmwareScreenTexts.CAPACITY_ITEMS;
import static dev.jstech.computers.client.FirmwareScreenTexts.DETECTING_DEVICES;
import static dev.jstech.computers.client.FirmwareScreenTexts.MOUNT_CONTROLLER;
import static dev.jstech.computers.client.FirmwareScreenTexts.NEEDS_DRIVES;
import static dev.jstech.computers.client.FirmwareScreenTexts.NONE;
import static dev.jstech.computers.client.FirmwareScreenTexts.NONE_INDEPENDENT;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_BOOTABLE;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_CONTROLLER;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAID0_STRENGTH;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAID1_STRENGTH;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAID5_STRENGTH;

import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.gui.layout.FirmwareLayout;
import dev.jstech.computers.hardware.LiquidNitrogen;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.util.FastColor;
import org.lwjgl.glfw.GLFW;

/** What more than one of the firmware faces paints or writes alike, each in its own colours. */
final class SetupPaint {

    static final int W = MonitorGlass.WIDTH;
    static final int H = MonitorGlass.HEIGHT;
    private static final int SECONDS_A_MINUTE = 60;
    /* The letters of the drives that are no disks, before the disks' own. */
    private static final String DRIVE_LETTERS = "AB";
    private static final String NET = "NET";
    private static final char FIRST_DISK = 'C';
    private static final int NOON = 12;
    private static final int EVENING = 18;
    private static final int MORNING = 5;
    /* Where a clock stands on its dial at the processor's own, and how much of its own fills the rest. */
    private static final double OWN_REACH = 0.62;
    private static final double REACH_OF_A_HALF = 0.5;
    /* A device's card. */
    private static final int CARD_W = 54;
    private static final int CARD_PITCH = 58;
    private static final int CARD_H = 66;
    private static final int MB_A_GB = 1_024;

    private SetupPaint() {
    }

    static String say(final TextKey key) {
        return GameText.resolve(key.text());
    }

    static String say(final Text text) {
        return GameText.resolve(text);
    }

    /** What the boot devices' page says with none to list. */
    static String nothing(final Setup setup) {
        return say(setup.state() == null ? DETECTING_DEVICES : NO_BOOTABLE);
    }

    /**
     * The letter a device goes by on the oldest machines: the drives A and B, the disks from C on, then the rest. The
     * network has none and goes by its name, as at a Sun's own prompt.
     */
    static String letter(final List<FirmwareStatePayload.Entry> rows, final int row) {
        if (rows.get(row).kind() == FirmwareStatePayload.KIND_NETWORK) {
            return NET;
        }
        int disks = 0;
        int drives = 0;
        for (int i = 0; i < row; i++) {
            if (rows.get(i).kind() == FirmwareStatePayload.KIND_DISK) {
                disks++;
            } else {
                drives++;
            }
        }
        if (rows.get(row).kind() == FirmwareStatePayload.KIND_DISK) {
            return String.valueOf((char) (FIRST_DISK + disks));
        }
        if (drives < DRIVE_LETTERS.length()) {
            return String.valueOf(DRIVE_LETTERS.charAt(drives));
        }
        final long all = rows.stream().filter(e -> e.kind() == FirmwareStatePayload.KIND_DISK).count();
        return String.valueOf((char) (FIRST_DISK + all + drives - DRIVE_LETTERS.length()));
    }

    /** The disk a system would be installed on. */
    static String target(final Setup setup) {
        return setup.state() == null ? "-" : say(SetupReadings.installTarget(setup.state()));
    }

    /** Makes the rectangle install a system. */
    static void installSpot(final SetupCanvas c, final Setup setup, final int x, final int y, final int w,
                            final int h) {
        c.answers(x, y, w, h, setup::install);
        c.installs(x, y, w, h);
    }

    /** The processor by model. */
    static String processor(final Setup setup) {
        return setup.state() == null || setup.state().machine().cpuName().isEmpty() ? say(NONE)
                : say(setup.state().machine().cpuName());
    }

    static String ratio(final double ratio) {
        return ratio == Math.rint(ratio) ? Integer.toString((int) ratio)
                : String.format(Locale.ROOT, "%.1f", ratio);
    }

    /** The clock the settings come to, in megahertz. */
    static int megahertz(final FirmwareStatePayload.Tuning tuning, final Overclock draft) {
        return (int) Math.round(tuning.stockMhz() * (100 + draft.clock()) / 100.0);
    }

    /** The clock the settings come to, with how far it is from the processor's own: "450 MHz (+50%)". */
    static String clock(final FirmwareStatePayload.Tuning tuning, final Overclock draft) {
        final String mhz = megahertz(tuning, draft) + " MHz";
        return draft.clock() == 0 ? mhz : mhz + " (" + signed(draft.clock()) + "%)";
    }

    /** A clock in gigahertz, to as many places. */
    static String gigahertz(final int mhz, final int places) {
        return String.format(Locale.ROOT, "%." + places + "f", mhz / 1_000.0);
    }

    /** The voltage the settings come to, with how far it is from the processor's own. */
    static String volts(final Overclock draft) {
        final String volts = coreVolts(draft) + " V";
        return draft.millivolts() == 0 ? volts : volts + " (" + (draft.millivolts() > 0 ? "+" : "-")
                + String.format(Locale.ROOT, "%.3f", Math.abs(draft.millivolts()) / 1_000.0) + ")";
    }

    static String coreVolts(final Overclock draft) {
        return String.format(Locale.ROOT, "%.3f", (Overclock.STOCK_MILLIVOLTS + draft.millivolts()) / 1_000.0);
    }

    static String signed(final int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }

    static String celsius(final Setup setup) {
        return setup.state() == null || setup.state().thermal() == null ? "-"
                : setup.state().thermal().celsius() + " °C";
    }

    /** What is left in a nitrogen pot and how long it lasts at the settings' heat. */
    static String nitrogen(final FirmwareStatePayload.Tuning tuning, final Overclock draft) {
        return tuning.nitrogen() <= 0 ? say(SetupTexts.EMPTY) : say(SetupTexts.POT_HOLDS.with(tuning.nitrogen(),
                Math.max(1, LiquidNitrogen.lasts(tuning.nitrogen(), tuning.machineWatts(draft)) / SECONDS_A_MINUTE)));
    }

    /** Makes a value answer: the left of it a step less, the right of it a step more. */
    static void halves(final SetupCanvas c, final Setup setup, final Setup.TuningLine line, final int x, final int y,
                       final int w, final int h) {
        c.answers(x, y, w / 2, h, () -> setup.change(line, -1));
        c.answers(x + w / 2, y, w - w / 2, h, () -> setup.change(line, 1));
    }

    /** The world's time of day, as the machine's clock says it. */
    static String time() {
        final Minecraft game = Minecraft.getInstance();
        final long now = game.level == null ? 0 : game.level.getDayTime();
        return String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(now), GameCalendar.minuteOf(now));
    }

    /** The world's day, counted from its first. */
    static long day() {
        final Minecraft game = Minecraft.getInstance();
        return game.level == null ? 1 : GameCalendar.day(game.level.getDayTime());
    }

    /** What the newest firmware greets the player with, by the time of day in the world. */
    static TextKey greeting() {
        final Minecraft game = Minecraft.getInstance();
        final int hour = game.level == null ? NOON : GameCalendar.hourOf(game.level.getDayTime());
        return hour >= EVENING || hour < MORNING ? SetupTexts.GOOD_EVENING
                : hour >= NOON ? SetupTexts.GOOD_AFTERNOON : SetupTexts.GOOD_MORNING;
    }

    /** The storage controller's page: its drives and its array, and what each mode would give, to choose from. */
    static void storage(final SetupCanvas c, final Setup setup, final StoragePage page) {
        final FirmwareStatePayload state = setup.state();
        int y = page.y();
        if (state == null || !state.raid().present()) {
            y = c.wrapped(state == null ? nothing(setup) : say(NO_CONTROLLER), page.x(), y, page.w(), 1, page.step(),
                    page.value(), page.size());
            if (state != null) {
                c.wrapped(say(MOUNT_CONTROLLER), page.x(), y, page.w(), 3, page.step(), page.dim(), page.size());
            }
            return;
        }
        final int values = page.x() + page.w() / 3;
        for (final SetupReadings.Line line : SetupReadings.controller(state)) {
            c.text(line.name(), page.x(), y, page.w() / 3 - 6, page.name());
            c.text(line.value(), values, y, page.w() * 2 / 3, line.tone() == SetupReadings.Tone.WARNS ? page.warns()
                    : page.value());
            y += page.step();
        }
        y += 4;
        int at = 0;
        // The machine sends what each mode would hold in the order the modes are declared, which is the order here.
        for (final RaidMode mode : RaidMode.values()) {
            final boolean usable = setup.usable(mode);
            final boolean on = mode == setup.raid();
            final long holds = at < state.raid().capacities().size() ? state.raid().capacities().get(at) : 0L;
            at++;
            if (on) {
                c.fill(page.x() - 4, y - 2, page.w() + 4, page.step() - 1, page.bar());
            }
            final int ink = on ? page.onBar() : usable ? page.value() : page.dim();
            c.text((mode == setup.currentRaid() ? "* " : "  ") + (mode == RaidMode.NONE ? say(NONE_INDEPENDENT)
                    : mode.name()), page.x(), y, page.w() / 3 + 10, ink);
            final String strength = switch (mode) {
                case NONE -> "";
                case RAID0 -> ", " + say(RAID0_STRENGTH);
                case RAID1 -> ", " + say(RAID1_STRENGTH);
                case RAID5 -> ", " + say(RAID5_STRENGTH);
            };
            c.text(usable ? say(CAPACITY_ITEMS.with(holds)) + strength : say(NEEDS_DRIVES.with(mode.minDrives())),
                    values + 14, y, page.w() * 2 / 3 - 18, on ? page.onBar() : page.dim());
            c.answers(page.x() - 4, y - 2, page.w() + 4, page.step(), () -> setup.clicked(mode));
            y += page.step();
        }
        c.wrapped(say(SetupTexts.RAID_HELP), page.x(), y + 4, page.w(), 3, page.step(), page.dim(), page.size());
    }

    /** The memory in the machine: "16 GB, 2 of 4". */
    static String memory(final FirmwareStatePayload.Machine machine) {
        return size(machine.ramMb()) + ", " + slots(machine);
    }

    /** How many of the memory's slots are taken, or that it is soldered on a board with none. */
    static String slots(final FirmwareStatePayload.Machine machine) {
        return machine.ramSlots() == 0 ? say(SetupTexts.SOLDERED)
                : say(SetupTexts.SLOTS.with(machine.ramModules(), machine.ramSlots()));
    }

    /** An amount of memory in the largest unit it is a whole number of. */
    static String size(final int megabytes) {
        return megabytes >= MB_A_GB && megabytes % MB_A_GB == 0 ? megabytes / MB_A_GB + " GB" : megabytes + " MB";
    }

    /** Where a clock stands on a dial: the processor's own a little past the middle, half as much again at its end. */
    static double reach(final int mhz, final int own) {
        final double over = own <= 0 ? 0 : (mhz - own) / (double) own;
        return over >= 0 ? Math.min(1, OWN_REACH + over / REACH_OF_A_HALF * (1 - OWN_REACH))
                : Math.max(0, OWN_REACH * (1 + over));
    }

    static List<SetupReadings.Line> joined(final List<SetupReadings.Line> first,
                                           final List<SetupReadings.Line> second) {
        final List<SetupReadings.Line> out = new ArrayList<>(first);
        out.addAll(second);
        return out;
    }

    /** The fastest clock that holds at that voltage, as warm as the processor is now, in hundredths over its own. */
    static int holds(final Setup setup, final FirmwareStatePayload.Tuning tuning, final int millivolts) {
        return new Overclock(0, millivolts).holds(setup.made(tuning), tuning.cheapest(),
                setup.celsius());
    }

    /** The settings that hold a clock on the least voltage. */
    static Overclock needs(final Setup setup, final FirmwareStatePayload.Tuning tuning, final int clock) {
        for (int millivolts = 0; millivolts < Overclock.MOST_VOLTS; millivolts += Overclock.VOLT_STEP) {
            if (holds(setup, tuning, millivolts) >= clock) {
                return new Overclock(clock, millivolts);
            }
        }
        return new Overclock(clock, Overclock.MOST_VOLTS);
    }

    /** The fastest clock at that voltage whose heat the cooler takes away, in hundredths over the processor's own. */
    static double cooled(final FirmwareStatePayload.Tuning tuning, final int millivolts) {
        final int own = Math.max(1, new Overclock(0, millivolts).watts(tuning.stockWatts()));
        return tuning.coolerWatts() * 100.0 / own - 100;
    }

    /** The rows that are disks, or the rows that are not. */
    static List<Integer> places(final List<FirmwareStatePayload.Entry> rows, final boolean disks) {
        final List<Integer> out = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).kind() == FirmwareStatePayload.KIND_DISK == disks) {
                out.add(i);
            }
        }
        return out;
    }

    /** Which of {@code places} is shown first where {@code shown} fit, so the chosen one is among them. */
    static int turned(final List<Integer> places, final int chosen, final int shown) {
        final int at = Math.max(0, places.indexOf(chosen));
        return Math.max(0, Math.min(at - shown + 1, places.size() - shown));
    }

    /** What the machine starts from as a row of cards, as many as fit, each marked with its place in the order. */
    static void devices(final SetupCanvas c, final Setup setup, final FirmwareLayout.Area area,
                        final DeviceColours in) {
        final int x = area.x();
        final int y = area.y();
        final int shown = (area.w() + CARD_PITCH - CARD_W) / CARD_PITCH;
        final List<FirmwareStatePayload.Entry> rows = setup.rows();
        if (rows.isEmpty()) {
            c.text(nothing(setup), x, y + 8, area.w(), in.dim());
            return;
        }
        final int from = Math.max(0, Math.min(setup.selected() - shown + 1, rows.size() - shown));
        for (int i = from; i < Math.min(rows.size(), from + shown); i++) {
            final FirmwareStatePayload.Entry e = rows.get(i);
            final int row = i;
            final int at = x + (i - from) * CARD_PITCH;
            final boolean on = i == setup.selected();
            final int ink = e.bootable() ? in.text() : in.dim();
            c.box(at, y, CARD_W, CARD_H, on ? in.lit() : in.card(), on ? in.accent() : in.edge());
            SetupReadings.picture(e).draw(c.graphics(), at + 17, y + 8, 2, ink, in.inside());
            c.smallMid(say(e.label()), at + CARD_W / 2, y + 36, CARD_W - 4, ink);
            c.smallMid(SetupReadings.where(setup.state(), e), at + CARD_W / 2, y + 45, CARD_W - 4, in.dim());
            if (e.bootable()) {
                c.fill(at + 1, y + 55, CARD_W - 2, 10, in.accent());
                c.smallMid(say(place(i)), at + CARD_W / 2, y + 57, CARD_W - 4, in.onAccent());
            }
            c.device(at, y, CARD_W, CARD_H, i, () -> setup.clicked(row));
        }
    }

    /** What the machine starts from as a list, for the pages with room for its names. */
    static void list(final SetupCanvas c, final Setup setup, final int x, final int y, final int w, final int shown,
                     final DeviceColours in, final int chosen) {
        final List<FirmwareStatePayload.Entry> rows = setup.rows();
        if (rows.isEmpty()) {
            c.text(nothing(setup), x + 8, y + 8, w - 16, in.dim());
            return;
        }
        final int from = Math.max(0, Math.min(setup.selected() - shown + 1, rows.size() - shown));
        for (int i = from; i < Math.min(rows.size(), from + shown); i++) {
            final FirmwareStatePayload.Entry e = rows.get(i);
            final int row = i;
            final int at = y + (i - from) * 20;
            final boolean on = i == setup.selected();
            final int ink = e.bootable() ? in.text() : in.dim();
            c.box(x, at, w, 18, on ? chosen : in.card(), on ? in.accent() : in.edge());
            SetupReadings.picture(e).draw(c.graphics(), x + 6, at + 4, 1, ink, in.inside());
            c.text(e.bootable() ? say(place(i)) : "", x + 22, at + 5, 26, in.accent());
            c.text(say(e.label()), x + 50, at + 5, w / 2 - 56, ink);
            c.textRight(SetupReadings.where(setup.state(), e), x + w - 8, at + 5, w / 2 - 10, in.dim());
            c.device(x, at, w, 18, i, () -> setup.clicked(row));
        }
    }

    /** A place in the order the machine starts from: 1st, 2nd, 3rd... */
    static Text place(final int row) {
        return switch (row) {
            case 0 -> SetupTexts.FIRST.text();
            case 1 -> SetupTexts.SECOND.text();
            case 2 -> SetupTexts.THIRD.text();
            default -> SetupTexts.NTH.with(row + 1);
        };
    }

    /** The keys along a graphic firmware's foot, each answering a click as the key does. */
    static void keys(final SetupCanvas c, final Setup setup, final int y, final int pitch, final List<Hint> hints,
                     final int key, final int does) {
        for (int i = 0; i < hints.size(); i++) {
            final Hint hint = hints.get(i);
            final int x = 10 + i * pitch;
            final int wide = c.text(hint.key(), x, y, key);
            c.text(say(hint.does()), x + wide + 5, y, pitch - wide - 9, does);
            c.answers(x - 2, y - 3, pitch - 4, 13, () -> setup.key(hint.code()));
            if (hint.code() == GLFW.GLFW_KEY_I && c.installSpot() == null) {
                c.installs(x - 2, y - 3, pitch - 4, 13);
            }
        }
    }

    /** The boot devices' colours: a card and its edge, a name, a quiet word, the accent and what is on it. */
    record DeviceColours(int card, int edge, int text, int dim, int accent, int onAccent) {

        /* How much of the accent the chosen card takes, and what a picture's lines enclose. */
        private static final float CHOSEN = 0.16f;
        private static final float ENCLOSED = 0.5f;

        /** The chosen device's card. */
        int lit() {
            return FastColor.ARGB32.lerp(CHOSEN, this.card, this.accent);
        }

        /** What a device's picture has between its lines. */
        int inside() {
            return enclosed(this.card, this.accent);
        }

        /** The same, for a firmware that draws its devices its own way. */
        static int enclosed(final int card, final int accent) {
            return FastColor.ARGB32.lerp(ENCLOSED, card, accent);
        }
    }

    /** A key named along a firmware's foot: the key, what it does, and the code pressing it there sends. */
    record Hint(String key, TextKey does, int code) {
    }

    /**
     * Where the storage page goes and what it is painted in: a line's name and what it says, what is off, what is
     * wrong, and the bar on the chosen mode with what is written on it. {@code size} is its long texts' size.
     */
    record StoragePage(int x, int y, int w, int step, float size, int name, int value, int dim, int warns, int bar,
                       int onBar) {
    }
}
