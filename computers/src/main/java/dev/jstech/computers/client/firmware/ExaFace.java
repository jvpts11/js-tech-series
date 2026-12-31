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
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import org.lwjgl.glfw.GLFW;

/**
 * The Exa's setup: titanium and cyan, few words, and the machine drawn as it is. It greets the player and asks what to
 * start; its tuning page is the processor's own curve of clock against voltage, with the settings a point on it.
 */
@PaletteHolder
final class ExaFace implements ISetupFace {

    private static final Palette<Titanium> TITANIUM = Palettes.declare(JsComputers.MODID, "firmware/exa",
            new Titanium(0xFF0D1724, 0xFF070B12, 0xFF111B28, 0xFF24384E, 0xFFEEF8FF, 0xFF7F97AD, 0xFF5EEAF4,
                    0xFFFFCF6A, 0xFF7CF0B0, 0xFF062026, 0xFF19303C, 0x105EEAF4, 0x1A5EEAF4));

    private static final String HOUSE = "JSC";
    private static final int W = SetupPaint.W;
    private static final int H = SetupPaint.H;
    /* The curve's box, and the voltages at its two sides, over the processor's own. */
    private static final int CURVE_X = 38;
    private static final int CURVE_Y = 48;
    private static final int CURVE_W = 202;
    private static final int CURVE_H = 88;
    private static final int LOW_VOLTS = -150;
    private static final int HIGH_VOLTS = 450;
    private static final int POINTS = 13;
    private static final int LINES = 5;
    /* A slider's track. */
    private static final int TRACK_X = 60;
    private static final int TRACK_W = 200;
    private static final List<SetupPage> PAGES = List.of(SetupPage.HOME, SetupPage.SYSTEM, SetupPage.TUNING,
            SetupPage.STORAGE);
    private static final List<TextKey> TABS = List.of(SetupTexts.TAB_START, SetupTexts.TAB_MACHINE,
            SetupTexts.TAB_TUNE, SetupTexts.TAB_STORAGE);

    @Override
    public void paint(final SetupCanvas c, final Setup setup) {
        final Titanium x = TITANIUM.get();
        c.down(0, 0, W, H, x.top(), x.low());
        for (int ring = 0; ring < 3; ring++) {
            c.ring(W - 60, H / 2f, 60 + ring * 22, 1, x.halo());
        }
        head(c, setup);
        switch (setup.page()) {
            case SYSTEM -> machine(c, setup);
            case TUNING -> tune(c, setup);
            case STORAGE -> {
                card(c, FirmwareLayout.EXA_PAGE, false);
                SetupPaint.storage(c, setup, new SetupPaint.StoragePage(22, 38, 340, 15, 1, x.dim(), x.text(),
                        x.dim(), x.gold(), x.chosen(), x.text()));
            }
            default -> start(c, setup);
        }
        foot(c, setup);
    }

    @Override
    public List<SetupPage> pages() {
        return PAGES;
    }

    @Override
    public Extra extra() {
        return Extra.BEST;
    }

    @Override
    public NetColours network() {
        final Titanium x = TITANIUM.get();
        return new NetColours(x.top(), x.card(), x.chosen(), x.accent(), x.onAccent(), x.text(), x.dim());
    }

    private static void head(final SetupCanvas c, final Setup setup) {
        final Titanium x = TITANIUM.get();
        c.text(HOUSE, 12, 9, x.accent());
        c.text(HOUSE, 13, 9, x.accent());
        c.text(SetupPaint.say(SetupTexts.FIRMWARE), 36, 9, 60, x.dim());
        int at = 110;
        for (int i = 0; i < TABS.size(); i++) {
            final SetupPage page = PAGES.get(i);
            final String name = SetupPaint.say(TABS.get(i));
            final int wide = c.width(name);
            final boolean on = page == setup.page();
            if (on) {
                c.fill(at - 7, 4, wide + 14, 17, x.chosen());
                c.fill(at - 7, 20, wide + 14, 1, x.accent());
            }
            c.text(name, at, 9, on ? x.text() : x.dim());
            c.answers(at - 7, 4, wide + 14, 17, () -> setup.open(page));
            at += wide + 18;
        }
    }

    /* What to start: the disks as large cards, the drives and the network as small ones, the machine along the foot. */
    private static void start(final SetupCanvas c, final Setup setup) {
        final Titanium x = TITANIUM.get();
        final FirmwareStatePayload state = setup.state();
        c.text(SetupPaint.say(SetupPaint.greeting()) + " " + SetupPaint.say(SetupTexts.START_WHAT), 12, 30, 360,
                x.text());
        final List<FirmwareStatePayload.Entry> rows = setup.rows();
        if (state == null || rows.isEmpty()) {
            c.text(SetupPaint.nothing(setup), 12, 48, 360, x.dim());
            return;
        }
        final List<Integer> disks = SetupPaint.places(rows, true);
        final List<Integer> others = SetupPaint.places(rows, false);
        final int firstDisk = SetupPaint.turned(disks, setup.selected(), 3);
        for (int i = 0; i < Math.min(3, disks.size() - firstDisk); i++) {
            disk(c, setup, disks.get(firstDisk + i), 12 + i * 122);
        }
        final int firstOther = SetupPaint.turned(others, setup.selected(), 2);
        for (int i = 0; i < Math.min(2, others.size() - firstOther); i++) {
            other(c, setup, others.get(firstOther + i), 12 + i * 183);
        }
        card(c, FirmwareLayout.EXA_MACHINE, false);
        c.small(SetupPaint.say(SetupTexts.THIS_MACHINE), 20, 174, 120, x.dim());
        final FirmwareStatePayload.Machine machine = state.machine();
        final String[] values = {SetupPaint.gigahertz(machine.cpuMhz(), 2) + " GHz", SetupPaint.size(machine.ramMb()),
            machine.gpuMb() > 0 ? SetupPaint.size(machine.gpuMb()) : "-", SetupPaint.celsius(setup)};
        final String[] names = {SetupPaint.processor(setup), SetupPaint.say(machine.ramSlots() == 0
                ? SetupTexts.MEMORY_SOLDERED.text() : SetupTexts.MEMORY_IN.with(machine.ramModules(),
                machine.ramSlots())), machine.gpuName().isEmpty() ? "-"
                : SetupPaint.say(machine.gpuName()), SetupPaint.say(SetupTexts.CORE)};
        for (int i = 0; i < values.length; i++) {
            c.sized(c.cut(values[i], 64), 20 + i * 89, 186, i == values.length - 1 ? x.ok() : x.accent(), 1.25f);
            c.small(names[i], 20 + i * 89, 202, 84, x.text());
        }
        final boolean worn = SetupReadings.health(state).stream().anyMatch(l -> l.tone() == SetupReadings.Tone.WARNS);
        c.small(SetupPaint.say(worn ? SetupTexts.LOOK_AT_IT : SetupTexts.ALL_IS_WELL), 20, 214, 340,
                worn ? x.gold() : x.ok());
    }

    private static void disk(final SetupCanvas c, final Setup setup, final int row, final int at) {
        final Titanium x = TITANIUM.get();
        final FirmwareStatePayload.Entry e = setup.rows().get(row);
        final boolean on = row == setup.selected();
        card(c, new FirmwareLayout.Area(at, FirmwareLayout.EXA_DISKS.y(), 116, FirmwareLayout.EXA_DISKS.h()), on);
        DevicePicture.DISK.draw(c.graphics(), at + 10, 54, 2.4f, e.bootable() ? x.text() : x.dim(),
                SetupPaint.DeviceColours.enclosed(x.card(), x.accent()));
        c.text(SetupPaint.say(e.label()), at + 40, 58, 72, e.bootable() ? x.text() : x.dim());
        c.small(SetupReadings.where(setup.state(), e), at + 40, 69, 72, x.dim());
        if (row == 0) {
            c.small(SetupPaint.say(SetupTexts.STARTS_FIRST), at + 40, 78, 72, x.accent());
        }
        c.text(SetupPaint.say(e.bootable() ? on ? SetupTexts.ENTER_STARTS : SetupTexts.START
                : SetupTexts.NOTHING_ON_IT), at + 10, 104, 100, on ? x.accent() : x.dim());
        c.device(at, 44, 116, 78, row, () -> setup.clicked(row));
    }

    private static void other(final SetupCanvas c, final Setup setup, final int row, final int at) {
        final Titanium x = TITANIUM.get();
        final FirmwareStatePayload.Entry e = setup.rows().get(row);
        card(c, new FirmwareLayout.Area(at, FirmwareLayout.EXA_DRIVES.y(), 177, FirmwareLayout.EXA_DRIVES.h()),
                row == setup.selected());
        SetupReadings.picture(e).draw(c.graphics(), at + 8, 134, 2, e.bootable() ? x.text() : x.dim(),
                SetupPaint.DeviceColours.enclosed(x.card(), x.accent()));
        c.text(SetupPaint.say(e.label()), at + 36, 134, 136, e.bootable() ? x.text() : x.dim());
        c.small(SetupPaint.say(e.device()), at + 36, 146, 136, x.dim());
        c.device(at, 128, 177, 32, row, () -> setup.clicked(row));
        if (e.kind() == FirmwareStatePayload.KIND_MEDIA && e.bootable()) {
            final String install = SetupPaint.say(SetupTexts.INSTALL_SHORT);
            final int wide = c.smallWidth(install) + 8;
            c.box(at + 173 - wide, 144, wide, 12, x.chosen(), x.accent());
            c.small(install, at + 177 - wide, 147, wide, x.accent());
            c.answers(at + 173 - wide, 144, wide, 12, () -> {
                setup.select(row);
                setup.install();
            });
            c.installs(at + 173 - wide, 144, wide, 12);
        }
    }

    private static void machine(final SetupCanvas c, final Setup setup) {
        card(c, FirmwareLayout.EXA_LEFT, false);
        card(c, FirmwareLayout.EXA_RIGHT, false);
        final List<SetupReadings.Line> left = SetupReadings.system(setup.state());
        final List<SetupReadings.Line> right = setup.state() == null ? List.of()
                : SetupPaint.joined(SetupReadings.cards(setup.state(), false), SetupReadings.health(setup.state()));
        column(c, left, 20);
        column(c, right, 203);
    }

    private static void column(final SetupCanvas c, final List<SetupReadings.Line> lines, final int at) {
        final Titanium x = TITANIUM.get();
        for (int i = 0; i < Math.min(lines.size(), 11); i++) {
            final SetupReadings.Line line = lines.get(i);
            c.small(line.name(), at, 34 + i * 17, 160, x.dim());
            c.text(line.value(), at, 40 + i * 17, 162, line.tone() == SetupReadings.Tone.WARNS ? x.gold() : x.text());
        }
    }

    private static void tune(final SetupCanvas c, final Setup setup) {
        final Titanium x = TITANIUM.get();
        final FirmwareStatePayload.Tuning tuning = setup.tuning();
        if (tuning == null) {
            c.wrapped(SetupPaint.say(SetupTexts.FIXED), 12, 34, W - 24, 3, 12, x.text(), 1);
            return;
        }
        curve(c, setup, tuning);
        final Overclock draft = setup.draft();
        final int watts = draft.watts(tuning.stockWatts());
        card(c, FirmwareLayout.EXA_FIGURES, false);
        c.small(SetupPaint.say(SetupTexts.OVER_ITS_OWN), 262, 34, 104, x.dim());
        c.sized(SetupPaint.signed(draft.clock()) + "%", 262, 44, x.accent(), 2);
        final TextKey[] names = {SetupTexts.CLOCK, SetupTexts.VOLTAGE, SetupTexts.POWER, SetupTexts.TEMPERATURE,
            tuning.nitrogen() >= 0 ? SetupTexts.NITROGEN_POT : SetupTexts.COOLING_LEFT};
        final String[] values = {SetupPaint.megahertz(tuning, draft) + " MHz", SetupPaint.coreVolts(draft) + " V",
            watts + " W", SetupPaint.celsius(setup), tuning.nitrogen() >= 0 ? tuning.nitrogen() + " mB"
                : tuning.coolerWatts() == 0 ? "-" : tuning.coolerWatts() - watts + " W"};
        for (int i = 0; i < names.length; i++) {
            c.small(SetupPaint.say(names[i]), 262, 68 + i * 17, 52, x.dim());
            c.textRight(values[i], 364, 67 + i * 17, 52, i == 4 && tuning.nitrogen() < 0 && tuning.coolerWatts() > 0
                    && watts > tuning.coolerWatts() ? x.gold() : x.text());
        }
        card(c, FirmwareLayout.EXA_SLIDERS, false);
        slider(c, setup, 170, Setup.TuningLine.CLOCK, draft.clock(), Overclock.LEAST_CLOCK, tuning.unlocked()
                ? Overclock.MOST_UNLOCKED : Overclock.MOST_LOCKED, SetupPaint.signed(draft.clock()) + "%");
        slider(c, setup, 183, Setup.TuningLine.VOLTAGE, draft.millivolts(), Overclock.LEAST_VOLTS, Overclock.MOST_VOLTS,
                SetupPaint.signed(draft.millivolts()) + " mV");
        button(c, setup, 12, Setup.TuningLine.SAVE, SetupTexts.SAVE_RESTART);
        button(c, setup, 134, Setup.TuningLine.DEFAULTS, SetupTexts.ITS_OWN);
        button(c, setup, 256, Setup.TuningLine.EXTRA, SetupTexts.FIND_BEST);
    }

    /* The fastest clock that holds at each voltage, the fastest one the cooler keeps up with, and the settings. */
    private static void curve(final SetupCanvas c, final Setup setup, final FirmwareStatePayload.Tuning tuning) {
        final Titanium x = TITANIUM.get();
        card(c, FirmwareLayout.EXA_CURVE, false);
        c.small(SetupPaint.say(SetupTexts.CLOCK_AGAINST_VOLTAGE), 20, 34, 220, x.dim());
        final double[] holds = new double[POINTS];
        final double[] cooled = new double[POINTS];
        final Overclock draft = setup.draft();
        int least = Math.min(0, draft.clock());
        int most = Math.max(0, draft.clock());
        for (int i = 0; i < POINTS; i++) {
            final int millivolts = LOW_VOLTS + (HIGH_VOLTS - LOW_VOLTS) * i / (POINTS - 1);
            holds[i] = SetupPaint.holds(setup, tuning, millivolts);
            cooled[i] = SetupPaint.cooled(tuning, millivolts);
            least = (int) Math.min(least, holds[i]);
            most = (int) Math.max(most, holds[i]);
        }
        final int span = Math.max(1, most - least);
        for (int i = 0; i < POINTS; i++) {
            holds[i] = (holds[i] - least) / span;
            cooled[i] = (cooled[i] - least) / span;
        }
        for (int i = 0; i < LINES; i++) {
            final int y = CURVE_Y + i * CURVE_H / (LINES - 1);
            final int clock = most - span * i / (LINES - 1);
            c.fill(CURVE_X, y, CURVE_W, 1, x.edge());
            c.small(SetupPaint.gigahertz((int) (tuning.stockMhz() * (100L + clock) / 100), 1), 18, y - 3, 18, x.dim());
            final int volts = LOW_VOLTS + (HIGH_VOLTS - LOW_VOLTS) * i / (LINES - 1);
            c.small(SetupPaint.gigahertz(Overclock.STOCK_MILLIVOLTS + volts, 2) + (i == LINES - 1 ? " V" : ""),
                    CURVE_X - 4 + i * (CURVE_W - 16) / (LINES - 1), 143, 32, x.dim());
        }
        if (tuning.coolerWatts() > 0) {
            c.curve(CURVE_X, CURVE_Y, CURVE_W, CURVE_H, cooled, x.dim(), 0);
        }
        c.curve(CURVE_X, CURVE_Y, CURVE_W, CURVE_H, holds, x.accent(), x.wash());
        final int px = CURVE_X + CURVE_W * Math.clamp(draft.millivolts() - LOW_VOLTS, 0, HIGH_VOLTS - LOW_VOLTS)
                / (HIGH_VOLTS - LOW_VOLTS);
        final int py = CURVE_Y + CURVE_H - CURVE_H * (draft.clock() - least) / span;
        c.line(px - 4, py - 4, 9, 9, x.accent());
        c.fill(px - 2, py - 2, 5, 5, x.text());
        final Overclock.Verdict verdict = setup.verdict(tuning);
        final String said = SetupPaint.say(SetupTexts.CLOCK_AT.with(SetupPaint.gigahertz(SetupPaint.megahertz(tuning,
                draft), 2), SetupPaint.coreVolts(draft)));
        final int beside = px + 10 + c.smallWidth(said) > CURVE_X + CURVE_W ? px - 8 - c.smallWidth(said) : px + 10;
        final int under = Math.clamp(py - 3, CURVE_Y, CURVE_Y + CURVE_H - 16);
        c.small(said, beside, under, 130, x.text());
        c.small(SetupPaint.say(switch (verdict) {
            case HOLDS -> SetupTexts.IT_HOLDS;
            case SHAKES -> SetupTexts.IT_SHAKES;
            case DEAD -> SetupTexts.IT_IS_DEAD;
        }), beside, under + 9, 130, verdict == Overclock.Verdict.HOLDS ? x.ok() : x.gold());
    }

    private static void slider(final SetupCanvas c, final Setup setup, final int y, final Setup.TuningLine line,
                               final int value, final int least, final int most, final String said) {
        final Titanium x = TITANIUM.get();
        final boolean on = setup.onTuningLine(line);
        c.text(SetupPaint.say(line == Setup.TuningLine.CLOCK ? SetupTexts.CLOCK : SetupTexts.VOLT), 20, y, 38,
                on ? x.text() : x.dim());
        final int at = TRACK_W * (value - least) / (most - least);
        c.fill(TRACK_X, y + 3, TRACK_W, 3, x.edge());
        c.fill(TRACK_X, y + 3, at, 3, x.accent());
        c.fill(TRACK_X + at - 2, y, 5, 9, on ? x.text() : x.dim());
        c.text(said, 268, y, 50, x.accent());
        if (on) {
            c.smallRight(SetupPaint.say(SetupTexts.ARROWS_MOVE), 366, y + 1, 48, x.dim());
        }
        c.answers(TRACK_X - 3, y - 2, TRACK_W + 6, 12, () -> {
            final double part = Math.clamp((c.pointerX() - TRACK_X) / TRACK_W, 0, 1);
            setup.slide(line, (int) Math.round(least + part * (most - least)));
        });
    }

    private static void button(final SetupCanvas c, final Setup setup, final int at, final Setup.TuningLine line,
                               final TextKey name) {
        final Titanium x = TITANIUM.get();
        final boolean lit = setup.onTuningLine(line) || line == Setup.TuningLine.SAVE && setup.changed();
        final boolean over = c.over(at, 206, 116, 18);
        c.box(at, 206, 116, 18, lit ? x.accent() : over ? x.chosen() : x.card(), lit || over ? x.accent() : x.edge());
        c.textMid(SetupPaint.say(name), at + 58, 211, 110, lit ? x.onAccent() : x.text());
        c.answers(at, 206, 116, 18, () -> setup.press(line));
    }

    /* A card with a bright mark at each corner, as if milled from the glass. */
    private static void card(final SetupCanvas c, final FirmwareLayout.Area at, final boolean chosen) {
        final Titanium x = TITANIUM.get();
        final int right = at.x() + at.w() - 4;
        final int foot = at.y() + at.h() - 1;
        c.box(at, chosen ? x.chosen() : x.card(), chosen ? x.accent() : x.edge());
        c.fill(at.x(), at.y(), 4, 1, x.accent());
        c.fill(right, at.y(), 4, 1, x.accent());
        c.fill(at.x(), foot, 4, 1, x.accent());
        c.fill(right, foot, 4, 1, x.accent());
    }

    private static void foot(final SetupCanvas c, final Setup setup) {
        final Titanium x = TITANIUM.get();
        final String warning = setup.warning();
        if (!warning.isEmpty()) {
            c.footer(warning, 12, 242, W - 24, x.gold());
            return;
        }
        final SetupPaint.Hint pages = new SetupPaint.Hint("Tab", SetupTexts.PAGES, GLFW.GLFW_KEY_TAB);
        final List<SetupPaint.Hint> hints = switch (setup.page()) {
            case HOME -> List.of(new SetupPaint.Hint("Enter", SetupTexts.START, GLFW.GLFW_KEY_ENTER), pages,
                    new SetupPaint.Hint("I", SetupTexts.INSTALL_SHORT, GLFW.GLFW_KEY_I),
                    new SetupPaint.Hint("F", SetupTexts.FORMAT_SHORT, GLFW.GLFW_KEY_F),
                    new SetupPaint.Hint("Esc", SetupTexts.LEAVE, GLFW.GLFW_KEY_ESCAPE));
            case TUNING -> List.of(new SetupPaint.Hint("< >", SetupTexts.CHANGE, GLFW.GLFW_KEY_RIGHT), pages,
                    new SetupPaint.Hint("Enter", SetupTexts.SAVE, GLFW.GLFW_KEY_ENTER),
                    new SetupPaint.Hint("Esc", SetupTexts.LEAVE, GLFW.GLFW_KEY_ESCAPE));
            default -> List.of(pages, new SetupPaint.Hint("Esc", SetupTexts.LEAVE, GLFW.GLFW_KEY_ESCAPE));
        };
        SetupPaint.keys(c, setup, 242, hints.size() > 4 ? 74 : 90, hints, x.accent(), x.dim());
    }

    /**
     * The newest setup's colours: the glass from its top to its foot, a card and its edge, the text, the quiet text,
     * the accent, what stands out, what is fine, what is written on the accent, the chosen card, the rings behind it
     * all, and the wash under the curve.
     */
    private record Titanium(int top, int low, int card, int edge, int text, int dim, int accent, int gold, int ok,
                            int onAccent, int chosen, int halo, int wash) {
    }
}
