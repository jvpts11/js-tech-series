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
import java.util.Locale;
import org.lwjgl.glfw.GLFW;

/**
 * The Vintage's setup, after Award's of its years: words on a phosphor tube inside double lines, a menu of capitals in
 * two columns, and the keys named along the foot. It is drawn in greys, which the monitor's own tube lights in green,
 * amber or white.
 */
@PaletteHolder
final class VintageFace implements ISetupFace {

    private static final Palette<Tube> TUBE = Palettes.declare(JsComputers.MODID, "firmware/vintage",
            new Tube(0xFF121212, 0xFFFFFFFF, 0xFFD1D1D1, 0xFF7C7C7C));

    private static final String BOARD = "ROM ISA/PCI BIOS (2A69KJSC)";
    private static final String HOUSE = "AWARDO SOFTWARE, INC.";
    private static final int W = SetupPaint.W;
    private static final int H = SetupPaint.H;
    /* The room between the double lines, and where a line inside it starts and ends. */
    private static final int BODY_Y = FirmwareLayout.VINTAGE_PAGE.y();
    private static final int BODY_H = FirmwareLayout.VINTAGE_PAGE.h();
    private static final int LEFT = 24;
    private static final int RIGHT = W - 24;
    private static final int KEYS_Y = FirmwareLayout.VINTAGE_KEYS.y();
    private static final int VALUES = 130;
    /* The frequency page's rule, and the note beside it. */
    private static final int RULE = 238;
    private static final List<SetupPage> PAGES = List.of(SetupPage.HOME, SetupPage.SYSTEM, SetupPage.BOOT,
            SetupPage.TUNING, SetupPage.STORAGE, SetupPage.HEALTH);
    private static final List<List<Item>> MENU = List.of(
            List.of(new Item(SetupTexts.STANDARD_SETUP, SetupCommand.SYSTEM),
                    new Item(SetupTexts.BOOT_SEQUENCE, SetupCommand.BOOT),
                    new Item(SetupTexts.FREQUENCY_SETUP, SetupCommand.TUNING),
                    new Item(SetupTexts.STORAGE_SETUP, SetupCommand.STORAGE),
                    new Item(SetupTexts.HARDWARE_MONITOR, SetupCommand.HEALTH)),
            List.of(new Item(SetupTexts.LOAD_DEFAULTS, SetupCommand.DEFAULTS),
                    new Item(SetupTexts.INSTALL, SetupCommand.INSTALL),
                    new Item(SetupTexts.FORMAT, SetupCommand.FORMAT),
                    new Item(SetupTexts.SAVE_EXIT, SetupCommand.SAVE),
                    new Item(SetupTexts.EXIT_UNSAVED, SetupCommand.LEAVE)));

    @Override
    public void paint(final SetupCanvas c, final Setup setup) {
        final Tube t = TUBE.get();
        c.fill(0, 0, W, H, t.ground());
        c.textMid(BOARD, W / 2, 8, W, t.text());
        c.textMid(caps(SetupPaint.say(title(setup.page()))), W / 2, 18, W - 40, t.bright());
        c.textMid(HOUSE, W / 2, 28, W, t.text());
        frame(c, FirmwareLayout.VINTAGE_PAGE);
        switch (setup.page()) {
            case BOOT -> boot(c, setup);
            case TUNING -> tuning(c, setup);
            case STORAGE -> storage(c, setup);
            case SYSTEM -> lines(c, SetupReadings.system(setup.state()));
            case HEALTH -> lines(c, SetupReadings.health(setup.state()));
            default -> menu(c, setup);
        }
        foot(c, setup);
    }

    @Override
    public List<SetupPage> pages() {
        return PAGES;
    }

    @Override
    public List<List<Item>> menu() {
        return MENU;
    }

    @Override
    public boolean backHome() {
        return true;
    }

    @Override
    public boolean key(final int key, final Setup setup) {
        if (key == GLFW.GLFW_KEY_F7) {
            setup.run(SetupCommand.DEFAULTS);
            return true;
        }
        return false;
    }

    @Override
    public NetColours network() {
        // The Vintage's boards start nothing from the network, so its list is never drawn; these only fill the place.
        final Tube t = TUBE.get();
        return new NetColours(t.ground(), t.ground(), t.dim(), t.bright(), t.ground(), t.text(), t.dim());
    }

    private static TextKey title(final SetupPage page) {
        return switch (page) {
            case BOOT -> SetupTexts.BOOT_SEQUENCE;
            case TUNING -> SetupTexts.FREQUENCY_SETUP;
            case STORAGE -> SetupTexts.STORAGE_SETUP;
            case SYSTEM -> SetupTexts.STANDARD_SETUP;
            case HEALTH -> SetupTexts.HARDWARE_MONITOR;
            default -> SetupTexts.SETUP_UTILITY;
        };
    }

    private static void menu(final SetupCanvas c, final Setup setup) {
        final Tube t = TUBE.get();
        c.fill(W / 2, BODY_Y + 3, 1, BODY_H - 6, t.dim());
        int line = 0;
        for (int column = 0; column < MENU.size(); column++) {
            final int x = column == 0 ? LEFT : W / 2 + 12;
            final int room = W / 2 - 40;
            for (int row = 0; row < MENU.get(column).size(); row++) {
                final int y = 56 + row * 22;
                final int at = line++;
                final boolean on = at == setup.menuLine();
                final SetupCommand command = MENU.get(column).get(row).command();
                if (on) {
                    c.fill(x - 6, y - 2, room + 14, 11, t.text());
                }
                c.text(caps(SetupPaint.say(MENU.get(column).get(row).name())), x, y, room, on ? t.ground()
                        : t.bright());
                c.answers(x - 6, y - 5, room + 14, 18, () -> {
                    setup.pickMenu(at);
                    setup.run(command);
                });
                if (command == SetupCommand.INSTALL) {
                    c.installs(x, y - 5, room, 18);
                }
            }
        }
    }

    private static void boot(final SetupCanvas c, final Setup setup) {
        final Tube t = TUBE.get();
        c.text(caps(SetupPaint.say(SetupTexts.DEVICE)), LEFT, 52, 54, t.text());
        c.text(caps(SetupPaint.say(SetupTexts.WHAT_IS_ON_IT)), 84, 52, 200, t.text());
        c.textRight(caps(SetupPaint.say(SetupTexts.SIZE)), RIGHT - 28, 52, 70, t.text());
        c.fill(20, 63, W - 40, 1, t.dim());
        final List<FirmwareStatePayload.Entry> rows = setup.rows();
        if (rows.isEmpty()) {
            c.text(SetupPaint.nothing(setup), LEFT, 70, W - 60, t.dim());
        }
        final StringBuilder order = new StringBuilder();
        for (int i = 0; i < Math.min(rows.size(), 8); i++) {
            final FirmwareStatePayload.Entry e = rows.get(i);
            final int row = i;
            final int y = 70 + i * 13;
            final boolean on = i == setup.selected();
            if (on) {
                c.fill(18, y - 2, W - 36, 12, t.text());
            }
            final int ink = on ? t.ground() : e.bootable() ? t.bright() : t.dim();
            final String letter = SetupPaint.letter(rows, i);
            c.text(letter + ":", LEFT, y, ink);
            c.text(SetupPaint.say(e.label()), 84, y, 196, ink);
            c.textRight(e.size().isEmpty() ? SetupPaint.say(e.device()) : e.size(), RIGHT - 28, y, 76, ink);
            if (i == 0) {
                c.textRight(SetupPaint.say(SetupTexts.FIRST), RIGHT + 2, y, 26, ink);
            }
            c.device(18, y - 3, W - 36, 13, i, () -> setup.clicked(row));
            if (e.bootable()) {
                order.append(order.isEmpty() ? "" : ", ").append(letter);
            }
        }
        c.text(SetupPaint.say(SetupTexts.BOOT_SEQUENCE), LEFT, 182, 104, t.text());
        c.text(": " + (order.isEmpty() ? "-" : order), VALUES, 182, 220, t.bright());
        c.text(SetupPaint.say(SetupTexts.INSTALL_GOES_TO), LEFT, 195, 104, t.text());
        c.text(": " + SetupPaint.target(setup), VALUES, 195, 220, t.bright());
        SetupPaint.installSpot(c, setup, 18, 192, W - 36, 13);
    }

    private static void tuning(final SetupCanvas c, final Setup setup) {
        final Tube t = TUBE.get();
        final FirmwareStatePayload.Tuning tuning = setup.tuning();
        if (tuning == null) {
            c.wrapped(SetupPaint.say(SetupTexts.FIXED), LEFT, 54, W - 60, 3, 12, t.text(), 1);
            return;
        }
        c.fill(RULE, BODY_Y + 3, 1, BODY_H - 6, t.dim());
        final BusClock bus = BusClock.of(tuning.stockMhz(), setup.era());
        final Overclock draft = setup.draft();
        pair(c, 54, SetupPaint.say(SetupTexts.CPU_TYPE), SetupPaint.processor(setup));
        change(c, setup, 69, Setup.TuningLine.CLOCK, SetupPaint.say(SetupTexts.EXTERNAL_BUS),
                bus.busAt(draft.clock()) + " MHz");
        pair(c, 84, SetupPaint.say(SetupTexts.CLOCK_RATIO), SetupPaint.ratio(bus.ratio()) + " X");
        pair(c, 99, SetupPaint.say(SetupTexts.CPU_SPEED), SetupPaint.clock(tuning, draft));
        change(c, setup, 114, Setup.TuningLine.VOLTAGE, SetupPaint.say(SetupTexts.CPU_VOLTAGE),
                SetupPaint.volts(draft));
        pair(c, 134, SetupPaint.say(SetupTexts.CPU_TEMPERATURE), SetupPaint.celsius(setup));
        pair(c, 147, SetupPaint.say(SetupTexts.CPU_POWER), draft.watts(tuning.stockWatts()) + " W");
        if (tuning.nitrogen() >= 0) {
            pair(c, 160, SetupPaint.say(SetupTexts.NITROGEN_POT), SetupPaint.nitrogen(tuning, draft));
        }
        button(c, setup, 178, Setup.TuningLine.SAVE, SetupTexts.SAVE_RESTART);
        button(c, setup, 192, Setup.TuningLine.DEFAULTS, SetupTexts.LOAD_DEFAULTS);
        c.wrapped(SetupPaint.say(SetupTexts.TUNING_HELP), RULE + 8, 54, W - RULE - 28, 12, 12, t.text(), 1);
    }

    private static void storage(final SetupCanvas c, final Setup setup) {
        final Tube t = TUBE.get();
        SetupPaint.storage(c, setup, new SetupPaint.StoragePage(LEFT, 54, W - 48, 13, 1, t.text(), t.bright(),
                t.dim(), t.bright(), t.text(), t.ground()));
    }

    private static void lines(final SetupCanvas c, final List<SetupReadings.Line> lines) {
        for (int i = 0; i < Math.min(lines.size(), 12); i++) {
            final SetupReadings.Line line = lines.get(i);
            final Tube t = TUBE.get();
            c.text(line.name(), LEFT, 54 + i * 13, 112, t.text());
            c.text(": " + line.value(), 140, 54 + i * 13, W - 168, line.tone() == SetupReadings.Tone.QUIET ? t.dim()
                    : t.bright());
        }
    }

    private static void pair(final SetupCanvas c, final int y, final String name, final String value) {
        c.text(name, LEFT, y, 98, TUBE.get().text());
        c.text(value, 126, y, RULE - 130, TUBE.get().bright());
    }

    /* A line whose value is changed: its value on a bar when the player is on it, a click on either half of it. */
    private static void change(final SetupCanvas c, final Setup setup, final int y, final Setup.TuningLine line,
                               final String name, final String value) {
        final Tube t = TUBE.get();
        final boolean on = setup.onTuningLine(line);
        c.text(name, LEFT, y, 98, t.text());
        if (on) {
            c.fill(122, y - 2, RULE - 128, 12, t.text());
        }
        c.text(value, 126, y, RULE - 134, on ? t.ground() : t.bright());
        SetupPaint.halves(c, setup, line, 122, y - 2, RULE - 128, 12);
    }

    private static void button(final SetupCanvas c, final Setup setup, final int y, final Setup.TuningLine line,
                               final TextKey name) {
        final Tube t = TUBE.get();
        final boolean on = setup.onTuningLine(line);
        if (on) {
            c.fill(LEFT - 4, y - 2, RULE - LEFT - 2, 12, t.text());
        }
        c.text(caps(SetupPaint.say(name)), LEFT, y, RULE - LEFT - 12, on ? t.ground() : t.bright());
        c.answers(LEFT - 4, y - 2, RULE - LEFT - 2, 12, () -> setup.press(line));
    }

    private static void foot(final SetupCanvas c, final Setup setup) {
        final Tube t = TUBE.get();
        frame(c, FirmwareLayout.VINTAGE_KEYS);
        final String warning = setup.warning();
        if (!warning.isEmpty()) {
            c.wrapped(warning, 22, KEYS_Y + 7, W - 44, 2, 11, t.bright(), 1);
            return;
        }
        final List<SetupPaint.Hint> hints = switch (setup.page()) {
            case BOOT -> List.of(new SetupPaint.Hint("ENTER", SetupTexts.START_IT, GLFW.GLFW_KEY_ENTER),
                    new SetupPaint.Hint("+ -", SetupTexts.PUT_FIRST, GLFW.GLFW_KEY_EQUAL),
                    new SetupPaint.Hint("I", SetupTexts.INSTALL, GLFW.GLFW_KEY_I),
                    new SetupPaint.Hint("F", SetupTexts.FORMAT_TWICE, GLFW.GLFW_KEY_F));
            case TUNING -> List.of(new SetupPaint.Hint("+ -", SetupTexts.CHANGE_VALUE, GLFW.GLFW_KEY_EQUAL),
                    new SetupPaint.Hint("F7", SetupTexts.LOAD_DEFAULTS, GLFW.GLFW_KEY_F7),
                    new SetupPaint.Hint("F10", SetupTexts.SAVE_RESTART, GLFW.GLFW_KEY_F10),
                    new SetupPaint.Hint("ESC", SetupTexts.BACK, GLFW.GLFW_KEY_ESCAPE));
            case HOME -> List.of(new SetupPaint.Hint("ESC", SetupTexts.QUIT, GLFW.GLFW_KEY_ESCAPE),
                    new SetupPaint.Hint("ARROWS", SetupTexts.SELECT_ITEM, GLFW.GLFW_KEY_DOWN),
                    new SetupPaint.Hint("F10", SetupTexts.SAVE_EXIT, GLFW.GLFW_KEY_F10),
                    new SetupPaint.Hint("ENTER", SetupTexts.OPEN_IT, GLFW.GLFW_KEY_ENTER));
            default -> List.of(new SetupPaint.Hint("ESC", SetupTexts.BACK, GLFW.GLFW_KEY_ESCAPE),
                    new SetupPaint.Hint("TAB", SetupTexts.NEXT_PAGE, GLFW.GLFW_KEY_TAB));
        };
        for (int i = 0; i < hints.size(); i++) {
            final SetupPaint.Hint hint = hints.get(i);
            final int x = 22 + i % 2 * 178;
            final int y = KEYS_Y + 7 + i / 2 * 11;
            final int wide = c.text(hint.key(), x, y, t.bright());
            c.text(": " + SetupPaint.say(hint.does()), x + wide + 2, y, 172 - wide, t.text());
            c.answers(x - 2, y - 2, 174, 11, () -> setup.key(hint.code()));
        }
    }

    private static void frame(final SetupCanvas c, final FirmwareLayout.Area at) {
        c.line(at.x(), at.y(), at.w(), at.h(), TUBE.get().dim());
        c.line(at.x() + 2, at.y() + 2, at.w() - 4, at.h() - 4, TUBE.get().dim());
    }

    private static String caps(final String text) {
        return text.toUpperCase(Locale.ROOT);
    }

    /** The tube's greys: the ground, a bright letter, a plain one, and the lines and what is off. */
    private record Tube(int ground, int bright, int text, int dim) {
    }
}
