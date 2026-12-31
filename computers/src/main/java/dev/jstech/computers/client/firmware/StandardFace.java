/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.FirmwareLayout;
import dev.jstech.computers.hardware.BusClock;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import org.lwjgl.glfw.GLFW;

/**
 * The Standard's setup, after the first graphic firmwares: an EZ Mode that shows the whole machine on one panel, with
 * what it starts from as pictures to put in order, and an Advanced Mode of tabs behind it.
 */
@PaletteHolder
final class StandardFace implements ISetupFace {

    private static final Palette<Steel> STEEL = Palettes.declare(JsComputers.MODID, "firmware/standard",
            new Steel(0xFF0C1118, 0xFF1B2836, 0xFF1A222C, 0xFF2C3A49, 0xFFEAF2FA, 0xFF8497AA, 0xFF38C2E8, 0xFFE8C25A,
                    0xFF5FE07A, 0xFF0B1016, 0xFF233446, 0xFF131B25, 0xFF1D2C3A, 0xFFEF6A5A));

    private static final String HOUSE = "MF";
    private static final String PRODUCT = "UEFI BIOS Utility";
    private static final int W = SetupPaint.W;
    private static final int H = SetupPaint.H;
    /* How hot a meter is full at, in °C. */
    private static final int FULL_AT = 90;
    /* A quiet processor's clock and voltage, under its own. */
    private static final Overclock QUIET = new Overclock(-20, -100);
    private static final List<SetupPage> PAGES = List.of(SetupPage.HOME, SetupPage.SYSTEM, SetupPage.TUNING,
            SetupPage.STORAGE, SetupPage.HEALTH, SetupPage.BOOT, SetupPage.EXIT);

    @Override
    public void paint(final SetupCanvas c, final Setup setup) {
        final Steel u = STEEL.get();
        c.down(0, 0, W, H, u.top(), u.low());
        final boolean easy = setup.page() == SetupPage.HOME;
        c.down(0, 0, W, 20, u.head(), u.headLow());
        c.fill(0, 20, W, 1, u.accent());
        c.text(HOUSE, 8, 6, u.accent());
        c.text(HOUSE, 9, 6, u.accent());
        final int at = 26 + c.text(PRODUCT, 26, 6, u.text()) + 5;
        c.text("- " + SetupPaint.say(easy ? SetupTexts.EZ_MODE : SetupTexts.ADVANCED_MODE), at, 6, 120, u.gold());
        c.textRight(SetupPaint.say(SetupTexts.DAY_AND_TIME.with(SetupPaint.day(), SetupPaint.time())), W - 8, 6, 110,
                u.dim());
        if (easy) {
            easy(c, setup);
        } else {
            tabs(c, setup);
            switch (setup.page()) {
                case TUNING -> tuning(c, setup);
                case STORAGE -> SetupPaint.storage(c, setup, new SetupPaint.StoragePage(14, 48, W - 28, 15, 1,
                        u.dim(), u.text(), u.dim(), u.warns(), u.chosen(), u.text()));
                case HEALTH -> lines(c, SetupReadings.health(setup.state()));
                case BOOT -> boot(c, setup);
                case EXIT -> exit(c, setup);
                default -> system(c, setup);
            }
        }
        foot(c, setup, easy);
    }

    @Override
    public List<SetupPage> pages() {
        return PAGES;
    }

    @Override
    public Extra extra() {
        return Extra.UNDO;
    }

    @Override
    public boolean key(final int key, final Setup setup) {
        switch (key) {
            case GLFW.GLFW_KEY_F5 -> setup.run(SetupCommand.DEFAULTS);
            case GLFW.GLFW_KEY_F7 -> setup.open(setup.page() == SetupPage.HOME ? SetupPage.SYSTEM : SetupPage.HOME);
            case GLFW.GLFW_KEY_F8 -> setup.open(SetupPage.BOOT);
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public NetColours network() {
        final Steel u = STEEL.get();
        return new NetColours(u.top(), u.card(), u.chosen(), u.accent(), u.well(), u.text(), u.dim());
    }

    private static void easy(final SetupCanvas c, final Setup setup) {
        final Steel u = STEEL.get();
        final FirmwareStatePayload state = setup.state();
        if (state == null) {
            c.text(SetupPaint.nothing(setup), 10, 32, 300, u.dim());
            return;
        }
        final FirmwareStatePayload.Machine machine = state.machine();
        c.text(SetupPaint.say(machine.name()), 10, 27, W - 20, u.text());
        c.small(SetupPaint.processor(setup) + "   " + machine.cpuMhz() + " MHz   " + SetupPaint.memory(machine)
                + "   " + SetupPaint.say(machine.boardName()), 10, 38, W - 20, u.dim());
        temperatures(c, setup);
        fans(c, state);
        performance(c, setup);
        c.text(SetupPaint.say(SetupTexts.BOOT_PRIORITY), 10, 119, u.text());
        c.small(SetupPaint.say(SetupTexts.DRAG_HINT), 18 + c.width(SetupPaint.say(SetupTexts.BOOT_PRIORITY)), 120,
                200, u.dim());
        SetupPaint.devices(c, setup, FirmwareLayout.STANDARD_DEVICES, devices(u));
        overclock(c, setup);
        button(c, 10, 204, 98, SetupTexts.START, true, setup::start);
        button(c, 114, 204, 98, SetupTexts.INSTALL, false, setup::install);
        c.installs(114, 204, 98, 16);
        button(c, 218, 204, 98, SetupTexts.FORMAT, false, setup::format);
    }

    private static void temperatures(final SetupCanvas c, final Setup setup) {
        final Steel u = STEEL.get();
        card(c, FirmwareLayout.STANDARD_WARMTH, SetupTexts.TEMPERATURE);
        final FirmwareStatePayload.Thermal thermal = setup.state().thermal();
        if (thermal == null) {
            c.text("-", 14, 66, u.dim());
            return;
        }
        final int[] warm = {thermal.celsius(), SetupReadings.board(thermal)};
        final TextKey[] what = {SetupTexts.CPU, SetupTexts.BOARD};
        for (int i = 0; i < warm.length; i++) {
            final int y = 66 + i * 21;
            c.text(SetupPaint.say(what[i]), 14, y, 64, u.text());
            c.textRight(warm[i] + " °C", 118, y, 40, u.accent());
            c.fill(14, y + 10, 104, 4, u.well());
            c.across(14, y + 10, 104 * Math.clamp(warm[i], 0, FULL_AT) / FULL_AT, 4, u.accent(),
                    warm[i] > FULL_AT - 10 ? u.warns() : u.ok());
        }
    }

    private static void fans(final SetupCanvas c, final FirmwareStatePayload state) {
        final Steel u = STEEL.get();
        card(c, FirmwareLayout.STANDARD_FANS, SetupTexts.FANS);
        if (state.thermal() == null) {
            c.text("-", 134, 65, u.dim());
            return;
        }
        final List<SetupReadings.Line> fans = SetupReadings.fans(state.thermal());
        for (int i = 0; i < Math.min(fans.size(), 3); i++) {
            c.text(fans.get(i).name(), 134, 65 + i * 14, 48, u.text());
            c.textRight(fans.get(i).value(), 238, 65 + i * 14, 54, u.accent());
        }
    }

    /* The clock on a dial, and three ways to run: quietly, as it was sold, and as fast as the board finds safe. */
    private static void performance(final SetupCanvas c, final Setup setup) {
        final Steel u = STEEL.get();
        card(c, FirmwareLayout.STANDARD_CLOCK, SetupTexts.PERFORMANCE);
        final FirmwareStatePayload.Tuning tuning = setup.tuning();
        final int own = tuning == null ? setup.state().machine().cpuMhz() : tuning.stockMhz();
        final Overclock draft = setup.draft();
        final int now = tuning == null ? own : SetupPaint.megahertz(tuning, draft);
        c.dial(282, 88, 19, 3, SetupPaint.reach(now, own), u.accent(), u.gold(), u.well());
        c.textMid(SetupPaint.gigahertz(now, 1), 282, 82, 30, u.text());
        c.smallMid("GHz", 282, 92, 30, u.dim());
        if (tuning == null) {
            return;
        }
        final Overclock[] ways = {QUIET, Overclock.STOCK, setup.best(tuning)};
        final TextKey[] names = {SetupTexts.QUIET, SetupTexts.NORMAL, SetupTexts.FASTER};
        for (int i = 0; i < ways.length; i++) {
            final Overclock way = ways[i];
            final boolean on = draft.equals(way);
            c.box(310, 64 + i * 15, 60, 12, on ? u.accent() : u.well(), u.edge());
            c.textMid(SetupPaint.say(names[i]), 340, 66 + i * 15, 56, on ? u.well() : u.dim());
            c.answers(310, 64 + i * 15, 60, 12, () -> setup.draft(way));
        }
    }

    private static void overclock(final SetupCanvas c, final Setup setup) {
        final Steel u = STEEL.get();
        final Overclock draft = setup.draft();
        c.box(FirmwareLayout.STANDARD_OVERCLOCK, u.chosen(), u.edge());
        c.textMid(SetupPaint.say(SetupTexts.OVERCLOCK), 340, 137, 68, u.gold());
        c.textMid(draft.stock() ? SetupPaint.say(SetupTexts.OFF) : SetupPaint.signed(draft.clock()) + "%", 340, 150, 68,
                draft.stock() ? u.dim() : u.text());
        if (setup.changed()) {
            c.smallMid(SetupPaint.say(SetupTexts.NOT_SAVED), 340, 163, 68, u.gold());
        }
        c.box(312, 177, 56, 14, u.gold(), u.gold());
        c.textMid(SetupPaint.say(SetupTexts.SET_IT), 340, 180, 52, u.well());
        c.answers(FirmwareLayout.STANDARD_OVERCLOCK, () -> setup.open(SetupPage.TUNING));
    }

    private static void tabs(final SetupCanvas c, final Setup setup) {
        final Steel u = STEEL.get();
        c.fill(0, 21, W, 15, u.top());
        final List<TextKey> names = List.of(SetupTexts.TAB_MAIN, SetupTexts.TAB_TWEAKER, SetupTexts.TAB_STORAGE,
                SetupTexts.TAB_MONITOR, SetupTexts.TAB_BOOT, SetupTexts.TAB_EXIT);
        int x = 10;
        for (int i = 0; i < names.size(); i++) {
            final SetupPage page = PAGES.get(i + 1);
            final String name = SetupPaint.say(names.get(i));
            final int wide = c.width(name);
            final boolean on = setup.page() == page;
            if (on) {
                c.fill(x - 5, 21, wide + 10, 15, u.chosen());
                c.fill(x - 5, 34, wide + 10, 2, u.accent());
            }
            c.text(name, x, 25, on ? u.text() : u.dim());
            c.answers(x - 5, 21, wide + 10, 15, () -> setup.open(page));
            x += wide + 18;
        }
    }

    private static void tuning(final SetupCanvas c, final Setup setup) {
        final Steel u = STEEL.get();
        final FirmwareStatePayload.Tuning tuning = setup.tuning();
        if (tuning == null) {
            c.wrapped(SetupPaint.say(SetupTexts.FIXED), 14, 48, W - 28, 3, 12, u.text(), 1);
            return;
        }
        final BusClock bus = BusClock.of(tuning.stockMhz(), setup.era());
        final Overclock draft = setup.draft();
        c.text(SetupPaint.say(SetupTexts.TARGET_SPEED) + "  " + SetupPaint.megahertz(tuning, draft) + " MHz", 10, 42,
                246, u.text());
        fact(c, 56, SetupTexts.OVERCLOCK_TUNER, SetupPaint.say(draft.stock() ? SetupTexts.AUTO : SetupTexts.MANUAL));
        value(c, setup, 75, Setup.TuningLine.CLOCK, tuning.unlocked() ? SetupTexts.CORE_RATIO
                : SetupTexts.BASE_CLOCK, tuning.unlocked() ? SetupPaint.ratio(bus.ratioAt(draft.clock()))
                : bus.busAt(draft.clock()) + " MHz");
        value(c, setup, 94, Setup.TuningLine.VOLTAGE, SetupTexts.CORE_VOLTAGE, SetupPaint.coreVolts(draft) + " V");
        fact(c, 113, SetupTexts.VOLTAGE_OFFSET, SetupPaint.signed(draft.millivolts()) + " mV");
        if (tuning.nitrogen() >= 0) {
            fact(c, 132, SetupTexts.NITROGEN_POT, SetupPaint.nitrogen(tuning, draft));
        } else {
            fact(c, 132, SetupTexts.CPU_COOLER, tuning.cooler().isEmpty() ? "-" : SetupPaint.say(tuning.cooler()));
        }
        c.box(FirmwareLayout.STANDARD_NOTE, u.card(), u.edge());
        c.wrapped(SetupPaint.say(tuning.unlocked() ? SetupTexts.RATIO_HELP : SetupTexts.BASE_CLOCK_HELP), 12, 160, 242,
                4, 9, u.dim(), SetupCanvas.SMALL);
        monitor(c, setup, tuning);
        action(c, setup, 10, Setup.TuningLine.SAVE, SetupTexts.SAVE_RESTART);
        action(c, setup, 114, Setup.TuningLine.DEFAULTS, SetupTexts.LOAD_DEFAULTS);
        action(c, setup, 218, Setup.TuningLine.EXTRA, SetupTexts.UNDO);
    }

    private static void monitor(final SetupCanvas c, final Setup setup, final FirmwareStatePayload.Tuning tuning) {
        final Steel u = STEEL.get();
        final Overclock draft = setup.draft();
        final int watts = draft.watts(tuning.stockWatts());
        card(c, FirmwareLayout.STANDARD_MONITOR, SetupTexts.HARDWARE_MONITOR);
        final TextKey[] names = {SetupTexts.FREQUENCY, SetupTexts.OVER_ITS_OWN, SetupTexts.CORE_VOLTAGE,
            SetupTexts.TEMPERATURE, SetupTexts.POWER, SetupTexts.COOLER_TAKES};
        final String[] values = {SetupPaint.megahertz(tuning, draft) + " MHz", SetupPaint.signed(draft.clock()) + "%",
            SetupPaint.coreVolts(draft) + " V", SetupPaint.celsius(setup), watts + " W",
            tuning.coolerWatts() == 0 ? "-" : tuning.coolerWatts() + " W"};
        final int[] inks = {u.accent(), draft.clock() == 0 ? u.text() : u.gold(), u.text(), u.text(), u.text(),
            tuning.coolerWatts() > 0 && watts > tuning.coolerWatts() ? u.warns() : u.ok()};
        for (int i = 0; i < names.length; i++) {
            c.small(SetupPaint.say(names[i]), 270, 58 + i * 23, 100, u.dim());
            c.text(values[i], 270, 66 + i * 23, 100, inks[i]);
        }
    }

    private static void system(final SetupCanvas c, final Setup setup) {
        final List<SetupReadings.Line> lines = SetupReadings.system(setup.state());
        lines(c, setup.state() == null ? lines : SetupPaint.joined(lines, SetupReadings.cards(setup.state(), false)));
    }

    private static void lines(final SetupCanvas c, final List<SetupReadings.Line> lines) {
        final Steel u = STEEL.get();
        c.box(6, 42, W - 12, 158, u.card(), u.edge());
        for (int i = 0; i < Math.min(lines.size(), 12); i++) {
            final SetupReadings.Line line = lines.get(i);
            c.text(line.name(), 14, 48 + i * 12, 118, u.dim());
            c.text(line.value(), 138, 48 + i * 12, W - 154, line.tone() == SetupReadings.Tone.WARNS ? u.warns()
                    : line.tone() == SetupReadings.Tone.QUIET ? u.dim() : u.text());
        }
    }

    private static void boot(final SetupCanvas c, final Setup setup) {
        final Steel u = STEEL.get();
        SetupPaint.list(c, setup, 6, 42, W - 12, 8, devices(u), u.chosen());
        button(c, 10, 208, 98, SetupTexts.START, true, setup::start);
        button(c, 114, 208, 98, SetupTexts.INSTALL, false, setup::install);
        c.installs(114, 208, 98, 16);
        button(c, 218, 208, 98, SetupTexts.FORMAT, false, setup::format);
    }

    private static void exit(final SetupCanvas c, final Setup setup) {
        final Steel u = STEEL.get();
        for (int i = 0; i < Setup.WAYS_OUT.size(); i++) {
            final SetupCommand way = Setup.WAYS_OUT.get(i);
            final int y = 48 + i * 20;
            final boolean on = i == setup.exitLine();
            c.box(10, y, 200, 16, on ? u.chosen() : u.card(), on ? u.accent() : u.edge());
            c.text(SetupPaint.say(TransitionFace.wayOut(way)), 18, y + 4, 184, u.text());
            c.answers(10, y, 200, 16, () -> setup.run(way));
        }
    }

    private static void fact(final SetupCanvas c, final int y, final TextKey name, final String value) {
        c.text(SetupPaint.say(name), 14, y + 3, 120, STEEL.get().dim());
        c.textRight(value, 252, y + 3, 116, STEEL.get().dim());
    }

    private static void value(final SetupCanvas c, final Setup setup, final int y, final Setup.TuningLine line,
                              final TextKey name, final String value) {
        final Steel u = STEEL.get();
        final boolean on = setup.onTuningLine(line);
        if (on) {
            c.fill(6, y - 2, 252, 17, u.chosen());
            c.fill(6, y - 2, 2, 17, u.accent());
        }
        c.text(SetupPaint.say(name), 14, y + 3, 140, u.text());
        c.box(160, y, 92, 13, u.well(), on ? u.accent() : u.edge());
        c.text("-", 164, y + 3, u.accent());
        c.textMid(value, 206, y + 3, 70, u.text());
        c.text("+", 243, y + 3, u.accent());
        SetupPaint.halves(c, setup, line, 160, y, 92, 13);
    }

    private static void action(final SetupCanvas c, final Setup setup, final int x, final Setup.TuningLine line,
                               final TextKey name) {
        button(c, x, 208, 98, name, setup.onTuningLine(line) || line == Setup.TuningLine.SAVE && setup.changed(),
                () -> setup.press(line));
    }

    private static void button(final SetupCanvas c, final int x, final int y, final int w, final TextKey name,
                               final boolean lit, final Runnable pressed) {
        final Steel u = STEEL.get();
        final boolean over = c.over(x, y, w, 16);
        c.box(x, y, w, 16, lit ? u.accent() : over ? u.chosen() : u.card(), lit || over ? u.accent() : u.edge());
        c.textMid(SetupPaint.say(name), x + w / 2, y + 4, w - 6, lit ? u.well() : u.text());
        c.answers(x, y, w, 16, pressed);
    }

    private static void card(final SetupCanvas c, final FirmwareLayout.Area at, final TextKey name) {
        c.box(at, STEEL.get().card(), STEEL.get().edge());
        c.text(SetupPaint.say(name), at.x() + 6, at.y() + 5, at.w() - 12, STEEL.get().dim());
    }

    private static SetupPaint.DeviceColours devices(final Steel u) {
        return new SetupPaint.DeviceColours(u.card(), u.edge(), u.text(), u.dim(), u.accent(), u.well());
    }

    private static void foot(final SetupCanvas c, final Setup setup, final boolean easy) {
        final Steel u = STEEL.get();
        c.fill(0, 238, W, 18, u.well());
        final String warning = setup.warning();
        if (!warning.isEmpty()) {
            c.footer(warning, 10, 243, W - 20, u.gold());
            return;
        }
        SetupPaint.keys(c, setup, 243, 94, List.of(
                new SetupPaint.Hint("F5", SetupTexts.DEFAULTS, GLFW.GLFW_KEY_F5),
                new SetupPaint.Hint("F7", easy ? SetupTexts.ADVANCED : SetupTexts.EZ_MODE, GLFW.GLFW_KEY_F7),
                setup.page() == SetupPage.TUNING ? new SetupPaint.Hint("+ -", SetupTexts.CHANGE, GLFW.GLFW_KEY_EQUAL)
                        : new SetupPaint.Hint("F8", SetupTexts.BOOT_MENU, GLFW.GLFW_KEY_F8),
                new SetupPaint.Hint("F10", SetupTexts.SAVE_EXIT_SHORT, GLFW.GLFW_KEY_F10)),
                u.accent(), u.dim());
    }

    /**
     * The graphic setup's colours: the glass from its top to its foot, a card and its edge, the text, the quiet text,
     * the accent, what stands out, what is fine, the wells and what is written on the accent, the head from top to
     * foot, the chosen line, and what is wrong.
     */
    private record Steel(int top, int low, int card, int edge, int text, int dim, int accent, int gold, int ok,
                         int well, int head, int headLow, int chosen, int warns) {
    }
}
