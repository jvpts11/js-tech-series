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
import dev.jstech.computers.hardware.LiquidNitrogen;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import org.lwjgl.glfw.GLFW;

/**
 * The Advanced's setup, a gamer's board: black, one fierce red, everything cut on the slant. Its EZ Mode is the machine
 * on two dials with what it starts from under them, and its OC Explorer shows live what a clock asks of the chip.
 */
@PaletteHolder
final class AdvancedFace implements ISetupFace {

    private static final Palette<Gamer> GAMER = Palettes.declare(JsComputers.MODID, "firmware/advanced",
            new Gamer(0xFF121217, 0xFF060608, 0xFF131318, 0xFF2A2A33, 0xFFF4F4F6, 0xFF8D8D99, 0xFFFF3B4E, 0xFFFFB020,
                    0xFF5FE07A, 0xFF0C0C10, 0xFF24242C, 0xFF5EC8FF, 0xFF4A1E26, 0x0EFF3B4E, 0x28FF3B4E));

    private static final String HOUSE = "JSC";
    private static final String PRODUCT = "KLICK BIOS X";
    private static final int W = SetupPaint.W;
    private static final int H = SetupPaint.H;
    /* How far a thermometer's arc goes, in °C, and how cold nitrogen boils. */
    private static final int HOTTEST = 100;
    private static final int BOILS = -196;
    /* How many points the curve of what a clock asks has, and how far past the processor's own clock it goes. */
    private static final int POINTS = 12;
    private static final int LEAST_SPAN = 30;
    private static final List<SetupPage> PAGES = List.of(SetupPage.HOME, SetupPage.TUNING, SetupPage.STORAGE,
            SetupPage.SYSTEM, SetupPage.BOOT);

    @Override
    public void paint(final SetupCanvas c, final Setup setup) {
        final Gamer v = GAMER.get();
        c.down(0, 0, W, H, v.top(), v.low());
        for (int i = 0; i < 7; i++) {
            c.slant(236 + i * 20, 0, 6, H, v.streak());
        }
        c.fill(0, 238, W, 18, v.head());
        head(c, setup);
        switch (setup.page()) {
            case TUNING -> tuning(c, setup);
            case STORAGE -> {
                c.box(FirmwareLayout.ADVANCED_PAGE, v.card(), v.edge());
                SetupPaint.storage(c, setup, new SetupPaint.StoragePage(16, 40, W - 32, 15, 1, v.dim(), v.text(),
                        v.dim(), v.gold(), v.chosen(), v.text()));
            }
            case SYSTEM -> system(c, setup);
            case BOOT -> boot(c, setup);
            default -> easy(c, setup);
        }
        foot(c, setup);
    }

    @Override
    public List<SetupPage> pages() {
        return PAGES;
    }

    @Override
    public Extra extra() {
        return Extra.KEEP;
    }

    @Override
    public boolean keepsProfile() {
        return true;
    }

    @Override
    public boolean key(final int key, final Setup setup) {
        switch (key) {
            case GLFW.GLFW_KEY_F6 -> setup.run(SetupCommand.DEFAULTS);
            case GLFW.GLFW_KEY_F7 -> setup.open(setup.page() == SetupPage.HOME ? SetupPage.TUNING : SetupPage.HOME);
            // The key its start names; F11, which the real one has, is the game's own for the whole screen.
            case GLFW.GLFW_KEY_F12, GLFW.GLFW_KEY_F11 -> setup.open(SetupPage.BOOT);
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public NetColours network() {
        final Gamer v = GAMER.get();
        return new NetColours(v.top(), v.card(), v.chosen(), v.accent(), v.text(), v.text(), v.dim());
    }

    private static void head(final SetupCanvas c, final Setup setup) {
        final Gamer v = GAMER.get();
        final boolean easy = setup.page() == SetupPage.HOME;
        c.fill(0, 0, W, 24, v.head());
        c.slant(-6, 0, 64, 24, v.accent());
        c.text(HOUSE, 10, 8, v.text());
        c.text(HOUSE, 11, 8, v.text());
        c.text(PRODUCT, 80, 8, v.text());
        final TextKey name = switch (setup.page()) {
            case TUNING -> SetupTexts.OC_EXPLORER;
            case STORAGE -> SetupTexts.TAB_STORAGE;
            case SYSTEM -> SetupTexts.TAB_HARDWARE;
            case BOOT -> SetupTexts.BOOT_PRIORITY;
            default -> SetupTexts.EZ_MODE;
        };
        // Past the EZ Mode the page's name turns to the next one with a click, as Tab does.
        c.text(SetupPaint.say(name) + (easy ? "" : "  >"), 162, 8, 104, v.accent());
        c.answers(158, 4, 108, 16, () -> setup.next(1));
        tab(c, 272, 34, SetupTexts.EZ, easy, () -> setup.open(SetupPage.HOME));
        tab(c, 310, 66, SetupTexts.ADVANCED, !easy, () -> setup.open(easy ? SetupPage.TUNING : setup.page()));
        c.fill(0, 24, W, 1, v.accent());
    }

    private static void tab(final SetupCanvas c, final int x, final int w, final TextKey name, final boolean on,
                            final Runnable pressed) {
        final Gamer v = GAMER.get();
        c.box(x, 5, w, 14, on ? v.accent() : v.card(), on ? v.accent() : v.edge());
        c.textMid(SetupPaint.say(name), x + w / 2, 8, w - 4, on ? v.text() : v.dim());
        c.answers(x, 5, w, 14, pressed);
    }

    private static void easy(final SetupCanvas c, final Setup setup) {
        final Gamer v = GAMER.get();
        final FirmwareStatePayload state = setup.state();
        if (state == null) {
            c.text(SetupPaint.nothing(setup), 10, 34, 300, v.dim());
            return;
        }
        final FirmwareStatePayload.Machine machine = state.machine();
        final FirmwareStatePayload.Tuning tuning = setup.tuning();
        final int own = tuning == null ? machine.cpuMhz() : tuning.stockMhz();
        final int now = tuning == null ? own : SetupPaint.megahertz(tuning, setup.draft());
        final BusClock bus = BusClock.of(Math.max(1, now), setup.era());
        gauge(c, FirmwareLayout.ADVANCED_CLOCK, SetupTexts.CPU_SPEED, SetupPaint.gigahertz(now, 2), "GHz",
                SetupPaint.reach(now, own), bus.bus() + ".0 x " + SetupPaint.ratio(bus.ratio()));
        final int gigabytes = machine.ramMb() / 1024;
        gauge(c, FirmwareLayout.ADVANCED_MEMORY, SetupTexts.MEMORY, gigabytes > 0 ? Integer.toString(gigabytes)
                : Integer.toString(machine.ramMb()), gigabytes > 0 ? "GB" : "MB",
                machine.ramSlots() == 0 ? 1.0 : machine.ramModules() / (double) machine.ramSlots(),
                SetupPaint.slots(machine));
        c.box(FirmwareLayout.ADVANCED_FACTS, v.card(), v.edge());
        final String[] values = {SetupPaint.processor(setup), SetupPaint.memory(machine),
            SetupPaint.say(machine.boardName()), machine.gpuName().isEmpty() ? "-" : SetupPaint.say(machine.gpuName()),
            SetupPaint.celsius(setup), tuning == null ? "-" : setup.draft().watts(tuning.stockWatts()) + " W"};
        final TextKey[] names = {SetupTexts.CPU, SetupTexts.MEMORY, SetupTexts.BOARD, SetupTexts.GRAPHICS,
            SetupTexts.CORE_TEMPERATURE, SetupTexts.CPU_POWER};
        for (int i = 0; i < names.length; i++) {
            c.small(SetupPaint.say(names[i]), 202, 37 + i * 12, 46, v.dim());
            c.small(values[i], 250, 37 + i * 12, 122, v.text());
        }
        c.text(SetupPaint.say(SetupTexts.BOOT_PRIORITY), 10, 115, 226, v.text());
        SetupPaint.devices(c, setup, FirmwareLayout.ADVANCED_DEVICES, devices(v));
        boost(c, setup);
        c.box(FirmwareLayout.ADVANCED_EXPLORER, v.chosen(), v.accent());
        c.sized("OC", 334, 138, v.text(), 2);
        c.textMid(SetupPaint.say(SetupTexts.EXPLORER), 345, 162, 58, v.text());
        c.smallMid(setup.draft().stock() ? SetupPaint.say(SetupTexts.OFF) : SetupPaint.signed(setup.draft().clock())
                + "%", 345, 176, 58, v.accent());
        c.answers(FirmwareLayout.ADVANCED_EXPLORER, () -> setup.open(SetupPage.TUNING));
        button(c, 10, 200, 86, SetupTexts.START, true, setup::start);
        button(c, 102, 200, 86, SetupTexts.INSTALL, false, setup::install);
        c.installs(102, 200, 86, 18);
        button(c, 194, 200, 86, SetupTexts.FORMAT_SHORT, false, setup::format);
        button(c, 286, 200, 86, SetupTexts.TAB_STORAGE, false, () -> setup.open(SetupPage.STORAGE));
    }

    private static void gauge(final SetupCanvas c, final FirmwareLayout.Area at, final TextKey name, final String value,
                              final String unit, final double part, final String under) {
        final Gamer v = GAMER.get();
        final int x = at.x();
        c.box(at, v.card(), v.edge());
        c.textMid(SetupPaint.say(name), x + 45, 35, 84, v.dim());
        c.dial(x + 45, 74, 26, 3, part, v.accent(), v.gold(), v.well());
        c.textMid(value, x + 45, 68, 44, v.text());
        c.smallMid(unit, x + 45, 79, 40, v.dim());
        c.smallMid(under, x + 45, 100, 84, v.dim());
    }

    /* The switch that lets the board push the processor by itself, and by how much it would. */
    private static void boost(final SetupCanvas c, final Setup setup) {
        final Gamer v = GAMER.get();
        c.box(FirmwareLayout.ADVANCED_BOOST, v.card(), v.edge());
        c.smallMid(SetupPaint.say(SetupTexts.GAME_BOOST), 277, 132, 58, v.dim());
        final FirmwareStatePayload.Tuning tuning = setup.tuning();
        if (tuning == null) {
            c.textMid("-", 277, 156, 50, v.dim());
            return;
        }
        final Overclock best = setup.best(tuning);
        final boolean on = !best.stock() && setup.draft().equals(best);
        c.fill(262, 146, 30, 12, on ? v.accent() : v.well());
        c.fill(on ? 278 : 264, 148, 12, 8, on ? v.text() : v.dim());
        c.textMid(SetupPaint.say(on ? SetupTexts.ON : SetupTexts.OFF), 277, 166, 58, v.text());
        c.smallMid(SetupPaint.say(SetupTexts.BY_ITSELF.with(SetupPaint.signed(best.clock()))), 277, 178, 58, v.dim());
        c.answers(FirmwareLayout.ADVANCED_BOOST, () -> setup.draft(on ? Overclock.STOCK : best));
    }

    private static void tuning(final SetupCanvas c, final Setup setup) {
        final Gamer v = GAMER.get();
        final FirmwareStatePayload.Tuning tuning = setup.tuning();
        if (tuning == null) {
            c.wrapped(SetupPaint.say(SetupTexts.FIXED), 14, 40, W - 28, 3, 12, v.text(), 1);
            return;
        }
        final Overclock draft = setup.draft();
        final BusClock bus = BusClock.of(tuning.stockMhz(), setup.era());
        c.box(FirmwareLayout.ADVANCED_TUNING, v.card(), v.edge());
        c.text(SetupPaint.say(SetupTexts.CPU), 14, 36, 90, v.accent());
        c.smallRight(SetupPaint.say(tuning.unlocked() ? SetupTexts.UNLOCKED : SetupTexts.LOCKED), 234, 36, 100,
                tuning.unlocked() ? v.ok() : v.dim());
        value(c, setup, 50, Setup.TuningLine.CLOCK, tuning.unlocked() ? SetupTexts.CPU_RATIO : SetupTexts.BASE_CLOCK,
                tuning.unlocked() ? "x " + SetupPaint.ratio(bus.ratioAt(draft.clock())) : bus.busAt(draft.clock())
                        + " MHz", SetupPaint.say(SetupTexts.OWN_RATIO.with(SetupPaint.ratio(bus.ratio()))));
        fact(c, 70, SetupTexts.CPU_CLOCK, SetupPaint.megahertz(tuning, draft) + " MHz", v.gold(),
                SetupPaint.signed(draft.clock()) + "%");
        value(c, setup, 90, Setup.TuningLine.VOLTAGE, SetupTexts.CPU_VOLTAGE, SetupPaint.coreVolts(draft) + " V",
                SetupPaint.signed(draft.millivolts()) + " mV");
        value(c, setup, 110, Setup.TuningLine.PROFILE, SetupTexts.PROFILE, SetupPaint.say(profile(tuning, draft)),
                tuning.kept().stock() ? "" : SetupPaint.signed(tuning.kept().clock()) + "%");
        fact(c, 130, SetupTexts.CPU_COOLER, tuning.cooler().isEmpty() ? "-" : SetupPaint.say(tuning.cooler()), v.text(),
                tuning.nitrogen() >= 0 ? SetupPaint.nitrogen(tuning, draft)
                        : tuning.coolerWatts() == 0 ? "" : tuning.coolerWatts() + " W");
        live(c, setup, tuning);
        asks(c, setup, tuning);
        c.box(FirmwareLayout.ADVANCED_VERDICT, v.card(), v.edge());
        c.wrapped(SetupPaint.say(verdict(setup.verdict(tuning))), 252, 161, 118, 4, 9,
                setup.verdict(tuning) == Overclock.Verdict.HOLDS ? v.dim() : v.gold(), SetupCanvas.SMALL);
        action(c, setup, 10, Setup.TuningLine.SAVE, SetupTexts.SAVE_RESTART);
        action(c, setup, 134, Setup.TuningLine.DEFAULTS, SetupTexts.DEFAULTS);
        action(c, setup, 258, Setup.TuningLine.EXTRA, SetupTexts.KEEP_PROFILE);
    }

    private static TextKey profile(final FirmwareStatePayload.Tuning tuning, final Overclock draft) {
        return draft.stock() ? SetupTexts.PROFILE_OWN : draft.equals(tuning.kept()) ? SetupTexts.PROFILE_ONE
                : SetupTexts.PROFILE_NONE;
    }

    /** What the settings would do, said to the player. */
    static TextKey verdict(final Overclock.Verdict verdict) {
        return switch (verdict) {
            case HOLDS -> SetupTexts.HOLDS_HELP;
            case SHAKES -> SetupTexts.SHAKES_HELP;
            case DEAD -> SetupTexts.DEAD_HELP;
        };
    }

    private static void live(final SetupCanvas c, final Setup setup, final FirmwareStatePayload.Tuning tuning) {
        final Gamer v = GAMER.get();
        final Overclock draft = setup.draft();
        final int now = SetupPaint.megahertz(tuning, draft);
        final int celsius = setup.celsius();
        final int watts = draft.watts(tuning.stockWatts());
        c.box(FirmwareLayout.ADVANCED_LIVE, v.card(), v.edge());
        c.text(SetupPaint.say(SetupTexts.LIVE), 252, 36, 110, v.accent());
        c.dial(280, 76, 24, 3, SetupPaint.reach(now, tuning.stockMhz()), v.cold(), v.accent(), v.well());
        c.textMid(SetupPaint.gigahertz(now, 2), 280, 70, 42, v.text());
        c.smallMid("GHz", 280, 81, 40, v.dim());
        c.dial(342, 76, 24, 3, Math.clamp((celsius - BOILS) / (double) (HOTTEST - BOILS), 0, 1), v.cold(),
                celsius > 0 ? v.accent() : v.cold(), v.well());
        c.textMid(Integer.toString(celsius), 342, 70, 42, celsius < 0 ? v.cold() : v.text());
        c.smallMid("°C", 342, 81, 40, v.dim());
        pair(c, 110, SetupTexts.POWER, watts + " W");
        pair(c, 123, SetupTexts.CPU_VCORE, SetupPaint.coreVolts(draft) + " V");
        if (tuning.nitrogen() > 0) {
            pair(c, 136, SetupTexts.BOILING_OFF, String.format(Locale.ROOT, "%.1f mB/s",
                    LiquidNitrogen.boiled(tuning.machineWatts(draft))));
        } else {
            pair(c, 136, SetupTexts.COOLING_LEFT, tuning.coolerWatts() == 0 ? "-" : tuning.coolerWatts() - watts
                    + " W");
        }
    }

    private static void pair(final SetupCanvas c, final int y, final TextKey name, final String value) {
        c.text(SetupPaint.say(name), 254, y, 66, GAMER.get().dim());
        c.textRight(value, 370, y, 56, GAMER.get().text());
    }

    /* The watts each clock comes to with the voltage it needs to hold, and where the settings are on them. */
    private static void asks(final SetupCanvas c, final Setup setup, final FirmwareStatePayload.Tuning tuning) {
        final Gamer v = GAMER.get();
        c.box(FirmwareLayout.ADVANCED_ASKS, v.card(), v.edge());
        c.small(SetupPaint.say(SetupTexts.WHAT_IT_ASKS), 14, 160, 220, v.dim());
        final int span = Math.max(LEAST_SPAN, setup.draft().clock() + 6);
        final double[] points = new double[POINTS];
        double most = 1;
        for (int i = 0; i < POINTS; i++) {
            final int clock = span * i / (POINTS - 1);
            points[i] = SetupPaint.needs(setup, tuning, clock).watts(tuning.stockWatts());
            most = Math.max(most, points[i]);
        }
        for (int i = 0; i < POINTS; i++) {
            points[i] /= most * 1.05;
        }
        c.curve(14, 168, 220, 28, points, v.accent(), v.wash());
        final int here = 14 + 220 * Math.clamp(setup.draft().clock(), 0, span) / span;
        c.fill(here, 168, 1, 28, v.gold());
        final String said = SetupPaint.say(SetupTexts.YOU_ARE_HERE);
        final int wide = c.smallWidth(said);
        c.small(said, here + 4 + wide > 234 ? here - 4 - wide : here + 4, 169, 90, v.gold());
    }

    private static void system(final SetupCanvas c, final Setup setup) {
        final Gamer v = GAMER.get();
        c.box(FirmwareLayout.ADVANCED_PAGE, v.card(), v.edge());
        final List<SetupReadings.Line> lines = setup.state() == null ? SetupReadings.system(null)
                : SetupPaint.joined(SetupPaint.joined(SetupReadings.system(setup.state()),
                        SetupReadings.cards(setup.state(), false)), SetupReadings.health(setup.state()));
        // More than one column holds: the rest goes down the second.
        for (int i = 0; i < Math.min(lines.size(), 24); i++) {
            final SetupReadings.Line line = lines.get(i);
            final int x = i < 12 ? 16 : 200;
            final int y = 38 + i % 12 * 16;
            c.small(line.name(), x, y, 170, v.dim());
            c.small(line.value(), x, y + 7, 172, line.tone() == SetupReadings.Tone.WARNS ? v.gold() : v.text());
        }
    }

    private static void boot(final SetupCanvas c, final Setup setup) {
        final Gamer v = GAMER.get();
        SetupPaint.list(c, setup, 8, 31, W - 16, 8, devices(v), v.chosen());
        button(c, 10, 208, 86, SetupTexts.START, true, setup::start);
        button(c, 102, 208, 86, SetupTexts.INSTALL, false, setup::install);
        c.installs(102, 208, 86, 18);
        button(c, 194, 208, 86, SetupTexts.FORMAT_SHORT, false, setup::format);
    }

    private static void value(final SetupCanvas c, final Setup setup, final int y, final Setup.TuningLine line,
                              final TextKey name, final String value, final String beside) {
        final Gamer v = GAMER.get();
        final boolean on = setup.onTuningLine(line);
        if (on) {
            c.slant(9, y - 2, 222, 17, v.chosen());
        }
        c.text(SetupPaint.say(name), 16, y + 2, 92, v.text());
        c.box(112, y - 1, 66, 14, v.low(), on ? v.accent() : v.edge());
        c.text("<", 116, y + 2, v.accent());
        c.textMid(value, 145, y + 2, 46, v.text());
        c.text(">", 170, y + 2, v.accent());
        c.smallRight(beside, 234, y + 3, 52, line == Setup.TuningLine.PROFILE ? v.dim() : v.gold());
        SetupPaint.halves(c, setup, line, 112, y - 1, 66, 14);
    }

    private static void fact(final SetupCanvas c, final int y, final TextKey name, final String value, final int color,
                             final String beside) {
        c.text(SetupPaint.say(name), 16, y + 2, 92, GAMER.get().dim());
        c.textMid(value, 145, y + 2, 72, color);
        c.smallRight(beside, 234, y + 3, 52, color);
    }

    private static void action(final SetupCanvas c, final Setup setup, final int x, final Setup.TuningLine line,
                               final TextKey name) {
        button(c, x, 208, 118, name, setup.onTuningLine(line) || line == Setup.TuningLine.SAVE && setup.changed(),
                () -> setup.press(line));
    }

    private static void button(final SetupCanvas c, final int x, final int y, final int w, final TextKey name,
                               final boolean lit, final Runnable pressed) {
        final Gamer v = GAMER.get();
        final boolean over = c.over(x, y, w, 18);
        c.box(x, y, w, 18, lit ? v.accent() : over ? v.chosen() : v.card(), lit || over ? v.accent() : v.edge());
        c.textMid(SetupPaint.say(name), x + w / 2, y + 5, w - 6, v.text());
        c.answers(x, y, w, 18, pressed);
    }

    private static SetupPaint.DeviceColours devices(final Gamer v) {
        return new SetupPaint.DeviceColours(v.card(), v.edge(), v.text(), v.dim(), v.accent(), v.low());
    }

    private static void foot(final SetupCanvas c, final Setup setup) {
        final Gamer v = GAMER.get();
        final String warning = setup.warning();
        if (!warning.isEmpty()) {
            c.footer(warning, 10, 243, W - 20, v.gold());
            return;
        }
        SetupPaint.keys(c, setup, 243, 94, List.of(
                new SetupPaint.Hint("F6", SetupTexts.DEFAULTS, GLFW.GLFW_KEY_F6),
                new SetupPaint.Hint("F7", SetupTexts.MODE, GLFW.GLFW_KEY_F7),
                setup.page() == SetupPage.TUNING ? new SetupPaint.Hint("+ -", SetupTexts.CHANGE, GLFW.GLFW_KEY_EQUAL)
                        : new SetupPaint.Hint("F12", SetupTexts.BOOT_MENU, GLFW.GLFW_KEY_F12),
                new SetupPaint.Hint("F10", SetupTexts.SAVE_EXIT_SHORT, GLFW.GLFW_KEY_F10)),
                v.accent(), v.dim());
    }

    /**
     * The gamers' setup's colours: the glass from its top to its foot, a card and its edge, the text, the quiet text,
     * the fierce colour, what stands out, what is fine, the head and the foot, a gauge's unlit part, the cold, the
     * chosen line, the streaks behind it all, and the wash under a curve.
     */
    private record Gamer(int top, int low, int card, int edge, int text, int dim, int accent, int gold, int ok,
                         int head, int well, int cold, int chosen, int streak, int wash) {
    }
}
