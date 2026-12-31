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
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Transition's setup, after AMI's of its years: grey under a blue band of tabs, a white bar on the chosen line,
 * and beside every page what the line is for and the keys, one under another.
 */
@PaletteHolder
final class TransitionFace implements ISetupFace {

    private static final Palette<Grey> GREY = Palettes.declare(JsComputers.MODID, "firmware/transition",
            new Grey(0xFFB8BCC4, 0xFF3C62B8, 0xFF1C3F94, 0xFF16245C, 0xFFFFFFFF, 0xFF5A6FAE, 0xFF5D6472, 0xFF0A5A8A,
                    0xFF9A1414));

    private static final String HEAD = "BIOS SETUP UTILITY";
    private static final String HOUSE = "v02.61 (C) 2008, American Megabytes, Inc.";
    private static final int W = SetupPaint.W;
    private static final int H = SetupPaint.H;
    private static final int HELP = FirmwareLayout.TRANSITION_HELP.x();
    private static final int HELP_X = 263;
    private static final int VALUES = 250;
    private static final int LEFT = 14;
    private static final List<SetupPage> PAGES = List.of(SetupPage.BOOT, SetupPage.EXIT, SetupPage.SYSTEM,
            SetupPage.TUNING, SetupPage.STORAGE, SetupPage.HEALTH);
    /* The tabs as they stand along the band, which is not the order the setup opens in. */
    private static final List<SetupPage> TABS = List.of(SetupPage.SYSTEM, SetupPage.TUNING, SetupPage.STORAGE,
            SetupPage.BOOT, SetupPage.HEALTH, SetupPage.EXIT);

    @Override
    public void paint(final SetupCanvas c, final Setup setup) {
        final Grey m = GREY.get();
        c.fill(0, 0, W, H, m.ground());
        c.fill(0, 0, W, 13, m.head());
        c.textMid(HEAD, W / 2, 3, W, m.white());
        tabs(c, setup);
        c.line(4, 30, W - 8, 212, m.line());
        c.fill(HELP, 30, 1, 212, m.line());
        final Text help = switch (setup.page()) {
            case SYSTEM -> {
                heading(c, SetupTexts.SYSTEM_OVERVIEW);
                lines(c, SetupReadings.system(setup.state()), 55);
                yield SetupTexts.SYSTEM_ABOUT.text();
            }
            case HEALTH -> {
                heading(c, SetupTexts.HARDWARE_MONITOR);
                lines(c, SetupReadings.health(setup.state()), 55);
                yield SetupTexts.HEALTH_ABOUT.text();
            }
            case STORAGE -> {
                heading(c, SetupTexts.INTEGRATED_STORAGE);
                SetupPaint.storage(c, setup, new SetupPaint.StoragePage(LEFT, 55, 234, 14, 1, m.ink(), m.value(),
                        m.dim(), m.warns(), m.white(), m.ink()));
                yield SetupTexts.STORAGE_ABOUT.text();
            }
            case TUNING -> tuning(c, setup);
            case EXIT -> exit(c, setup);
            default -> boot(c, setup);
        };
        c.wrapped(SetupPaint.say(help), HELP_X, 38, 114, 11, 11, m.ink(), 1);
        keys(c, setup);
        final String warning = setup.warning();
        if (c.width(warning) > W - 8) {
            // The band at the foot grows a line for what does not go in one, so a refusal is read whole.
            c.fill(0, 236, W, 20, m.head());
            c.wrapped(warning, 4, 238, W - 8, 2, 9, m.white(), 1);
            return;
        }
        c.fill(0, 246, W, 10, m.head());
        c.textMid(warning.isEmpty() ? HOUSE : warning, W / 2, 247, W - 8, m.white());
    }

    @Override
    public List<SetupPage> pages() {
        return PAGES;
    }

    @Override
    public boolean key(final int key, final Setup setup) {
        switch (key) {
            case GLFW.GLFW_KEY_F9 -> setup.run(SetupCommand.DEFAULTS);
            case GLFW.GLFW_KEY_TAB -> turn(setup, 1);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_LEFT -> {
                // Left and right change the value on the tuning page, as they do on the others from page to page.
                if (setup.page() == SetupPage.TUNING) {
                    return false;
                }
                turn(setup, key == GLFW.GLFW_KEY_RIGHT ? 1 : -1);
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /** The card's own agent paints the network's list on these boards, over the whole glass. */
    @Override
    public @Nullable NetColours network() {
        return null;
    }

    private static void turn(final Setup setup, final int way) {
        setup.open(TABS.get(Math.floorMod(TABS.indexOf(setup.page()) + way, TABS.size())));
    }

    private static TextKey name(final SetupPage page) {
        return switch (page) {
            case SYSTEM -> SetupTexts.TAB_MAIN;
            case TUNING -> SetupTexts.TAB_TWEAKER;
            case STORAGE -> SetupTexts.TAB_STORAGE;
            case HEALTH -> SetupTexts.TAB_HARDWARE;
            case EXIT -> SetupTexts.TAB_EXIT;
            default -> SetupTexts.TAB_BOOT;
        };
    }

    private static void tabs(final SetupCanvas c, final Setup setup) {
        final Grey m = GREY.get();
        c.fill(0, 13, W, 13, m.band());
        int x = 10;
        for (final SetupPage page : TABS) {
            final boolean on = page == setup.page();
            final String name = SetupPaint.say(name(page));
            final int wide = c.width(name) + 10;
            if (on) {
                c.fill(x, 14, wide, 12, m.ground());
            }
            c.text(name, x + 5, 16, on ? m.ink() : m.white());
            c.answers(x, 13, wide, 13, () -> setup.open(page));
            x += wide + 6;
        }
    }

    private static void heading(final SetupCanvas c, final TextKey text) {
        c.text(SetupPaint.say(text), 12, 37, 238, GREY.get().value());
        c.fill(10, 48, 240, 1, GREY.get().line());
    }

    private static Text boot(final SetupCanvas c, final Setup setup) {
        final Grey m = GREY.get();
        heading(c, SetupTexts.BOOT_PRIORITY_LONG);
        final List<FirmwareStatePayload.Entry> rows = setup.rows();
        if (rows.isEmpty()) {
            c.text(SetupPaint.nothing(setup), LEFT, 54, 230, m.dim());
        }
        // Five fit above the lines at the foot; a longer list turns with the choice.
        final int from = Math.max(0, Math.min(setup.selected() - 2, rows.size() - 5));
        for (int i = from; i < Math.min(rows.size(), from + 5); i++) {
            final FirmwareStatePayload.Entry e = rows.get(i);
            final int row = i;
            final int y = 54 + (i - from) * 22;
            if (i == setup.selected()) {
                c.fill(8, y - 3, 244, 21, m.white());
            }
            c.text(SetupPaint.say(e.bootable() ? SetupTexts.DEVICE_NUMBER.with(SetupPaint.place(i))
                    : SetupTexts.NOT_STARTED.text()), LEFT, y, 106, e.bootable() ? m.ink() : m.dim());
            c.textRight(SetupPaint.say(e.label()), VALUES, y, 126, e.bootable() ? m.value() : m.dim());
            c.smallRight(SetupReadings.where(setup.state(), e), VALUES, y + 10, 200, m.dim());
            c.device(8, y - 3, 244, 21, i, () -> setup.clicked(row));
        }
        final String install = SetupPaint.say(SetupTexts.INSTALL);
        action(c, 170, install, SetupPaint.target(setup), setup::install);
        c.installs(8, 167, 244, 13);
        action(c, 184, SetupPaint.say(SetupTexts.PUT_THIS_FIRST), "+", () -> setup.putFirst(setup.selected()));
        action(c, 198, SetupPaint.say(SetupTexts.FORMAT), "F", setup::format);
        final FirmwareStatePayload.Entry chosen = setup.chosen();
        return chosen != null && chosen.kind() == FirmwareStatePayload.KIND_NETWORK
                ? SetupTexts.NETWORK_ABOUT.text() : SetupTexts.BOOT_HELP.text();
    }

    private static void action(final SetupCanvas c, final int y, final String name, final String value,
                               final Runnable pressed) {
        final Grey m = GREY.get();
        final boolean over = c.over(8, y - 3, 244, 13);
        if (over) {
            c.fill(8, y - 3, 244, 13, m.white());
        }
        for (int i = 0; i < 4; i++) {
            c.fill(12 + i, y + i, 1, 7 - 2 * i, m.ink());
        }
        c.text(name, 20, y, 120, m.ink());
        c.textRight(value, VALUES, y, 106, m.value());
        c.answers(8, y - 3, 244, 13, pressed);
    }

    private static Text tuning(final SetupCanvas c, final Setup setup) {
        final Grey m = GREY.get();
        heading(c, SetupTexts.SYSTEM_PERFORMANCE);
        final FirmwareStatePayload.Tuning tuning = setup.tuning();
        if (tuning == null) {
            c.wrapped(SetupPaint.say(SetupTexts.FIXED), LEFT, 55, 230, 3, 12, m.ink(), 1);
            return SetupTexts.TUNING_ABOUT.text();
        }
        final BusClock bus = BusClock.of(tuning.stockMhz(), setup.era());
        final Overclock draft = setup.draft();
        fact(c, 55, SetupTexts.OVERCLOCK_TUNER, "[" + SetupPaint.say(draft.stock() ? SetupTexts.AUTO
                : SetupTexts.MANUAL) + "]", m.value());
        fact(c, 70, SetupTexts.CPU_RATIO, "[" + SetupPaint.ratio(bus.ratio()) + "]", m.value());
        value(c, setup, 85, Setup.TuningLine.CLOCK, SetupTexts.FSB_FREQUENCY, Integer.toString(bus.busAt(
                draft.clock())));
        fact(c, 100, SetupTexts.TARGET_SPEED, SetupPaint.clock(tuning, draft), m.ink());
        value(c, setup, 123, Setup.TuningLine.VOLTAGE, SetupTexts.CPU_VOLTAGE, SetupPaint.coreVolts(draft) + " V");
        fact(c, 145, SetupTexts.CPU_POWER, draft.watts(tuning.stockWatts()) + " W", m.ink());
        fact(c, 160, SetupTexts.CPU_TEMPERATURE, SetupPaint.celsius(setup), m.ink());
        if (tuning.nitrogen() >= 0) {
            fact(c, 175, SetupTexts.NITROGEN_POT, SetupPaint.nitrogen(tuning, draft), m.ink());
        } else if (!tuning.cooler().isEmpty()) {
            fact(c, 175, SetupTexts.CPU_COOLER, SetupPaint.say(tuning.cooler()), m.ink());
        }
        button(c, setup, 200, Setup.TuningLine.SAVE, SetupTexts.SAVE_RESTART);
        button(c, setup, 215, Setup.TuningLine.DEFAULTS, SetupTexts.LOAD_DEFAULTS);
        return setup.onTuningLine(Setup.TuningLine.CLOCK) ? SetupTexts.BUS_HELP.with(
                bus.busAt(Overclock.LEAST_CLOCK), bus.bus(), bus.busAt(tuning.unlocked() ? Overclock.MOST_UNLOCKED
                        : Overclock.MOST_LOCKED)) : SetupTexts.TUNING_HELP.text();
    }

    private static Text exit(final SetupCanvas c, final Setup setup) {
        final Grey m = GREY.get();
        heading(c, SetupTexts.WAYS_OUT);
        for (int i = 0; i < Setup.WAYS_OUT.size(); i++) {
            final SetupCommand way = Setup.WAYS_OUT.get(i);
            final int y = 57 + i * 16;
            if (i == setup.exitLine()) {
                c.fill(8, y - 3, 244, 13, m.white());
            }
            c.text(SetupPaint.say(wayOut(way)), LEFT, y, 230, m.ink());
            c.answers(8, y - 3, 244, 15, () -> setup.run(way));
        }
        return switch (Setup.WAYS_OUT.get(setup.exitLine())) {
            case SAVE -> SetupTexts.SAVE_ABOUT.text();
            case LEAVE -> SetupTexts.LEAVE_ABOUT.text();
            default -> SetupTexts.DEFAULTS_ABOUT.text();
        };
    }

    /** What a way out of a setup is called. */
    static TextKey wayOut(final SetupCommand way) {
        return switch (way) {
            case SAVE -> SetupTexts.SAVE_EXIT;
            case LEAVE -> SetupTexts.EXIT_UNSAVED;
            default -> SetupTexts.LOAD_DEFAULTS;
        };
    }

    private static void lines(final SetupCanvas c, final List<SetupReadings.Line> lines, final int from) {
        final Grey m = GREY.get();
        for (int i = 0; i < Math.min(lines.size(), 12); i++) {
            final SetupReadings.Line line = lines.get(i);
            c.text(line.name(), LEFT, from + i * 15, 96, m.ink());
            c.textRight(line.value(), VALUES, from + i * 15, 138, line.tone() == SetupReadings.Tone.WARNS ? m.warns()
                    : line.tone() == SetupReadings.Tone.QUIET ? m.dim() : m.value());
        }
    }

    private static void fact(final SetupCanvas c, final int y, final TextKey name, final String value,
                             final int color) {
        c.text(SetupPaint.say(name), LEFT, y, 118, GREY.get().dim());
        c.textRight(value, VALUES, y, 116, color);
    }

    private static void value(final SetupCanvas c, final Setup setup, final int y, final Setup.TuningLine line,
                              final TextKey name, final String value) {
        final Grey m = GREY.get();
        if (setup.onTuningLine(line)) {
            c.fill(8, y - 2, 244, 12, m.white());
        }
        c.text(SetupPaint.say(name), LEFT, y, 140, m.ink());
        c.textRight("[" + value + "]", VALUES, y, 90, m.value());
        SetupPaint.halves(c, setup, line, VALUES - 76, y - 2, 78, 12);
    }

    private static void button(final SetupCanvas c, final Setup setup, final int y, final Setup.TuningLine line,
                               final TextKey name) {
        if (setup.onTuningLine(line)) {
            c.fill(8, y - 3, 244, 13, GREY.get().white());
        }
        action(c, y, SetupPaint.say(name), line == Setup.TuningLine.SAVE ? "F10" : "F9", () -> setup.press(line));
    }

    private static void keys(final SetupCanvas c, final Setup setup) {
        final Grey m = GREY.get();
        final List<SetupPaint.Hint> hints = List.of(
                new SetupPaint.Hint("Tab", SetupTexts.SELECT_SCREEN, GLFW.GLFW_KEY_TAB),
                new SetupPaint.Hint("^ v", SetupTexts.SELECT_ITEM, GLFW.GLFW_KEY_DOWN),
                new SetupPaint.Hint("+-", setup.page() == SetupPage.TUNING ? SetupTexts.CHANGE_VALUE
                        : SetupTexts.PUT_FIRST, GLFW.GLFW_KEY_EQUAL),
                new SetupPaint.Hint("Ent", setup.onDevices() ? SetupTexts.START_IT : SetupTexts.OPEN_IT,
                        GLFW.GLFW_KEY_ENTER),
                new SetupPaint.Hint("F10", SetupTexts.SAVE_EXIT, GLFW.GLFW_KEY_F10),
                new SetupPaint.Hint("ESC", SetupTexts.QUIT, GLFW.GLFW_KEY_ESCAPE));
        for (int i = 0; i < hints.size(); i++) {
            final SetupPaint.Hint hint = hints.get(i);
            final int y = 168 + i * 12;
            c.text(hint.key(), HELP_X, y, m.ink());
            c.text(SetupPaint.say(hint.does()), HELP_X + 27, y, 88, m.ink());
            c.answers(HELP_X - 2, y - 2, 116, 12, () -> setup.key(hint.code()));
        }
    }

    /**
     * The grey setup's colours: the ground, the head and the foot, the band of tabs, a word, what is written on blue
     * and the chosen line's bar, the lines, what is only said, a value, and what is wrong.
     */
    private record Grey(int ground, int head, int band, int ink, int white, int line, int dim, int value, int warns) {
    }
}
