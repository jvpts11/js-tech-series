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
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Legacy's setup, after the Phoenix-Award of its years: yellow on blue inside pale lines, a red bar on the chosen
 * line, what it is for along the foot of the menu, and the item's help beside every page.
 */
@PaletteHolder
final class LegacyFace implements ISetupFace {

    private static final Palette<Blue> BLUE = Palettes.declare(JsComputers.MODID, "firmware/legacy",
            new Blue(0xFF0000A4, 0xFFC8D0FF, 0xFFFFF36A, 0xFFFFFFFF, 0xFF6FE0FF, 0xFFB0121C, 0xFF9AA6E8));

    private static final String HOUSE = "Phoenyx - AwardoBIOS CMOS Setup Utility";
    private static final String BOARD = "JSC 478P4 Pro";
    private static final int W = SetupPaint.W;
    private static final int H = SetupPaint.H;
    /* Where a page's own half ends and its help begins. */
    private static final int HELP = FirmwareLayout.LEGACY_HELP.x();
    private static final int VALUES = HELP - 8;
    private static final int STEP = 13;
    private static final List<SetupPage> PAGES = List.of(SetupPage.HOME, SetupPage.SYSTEM, SetupPage.BOOT,
            SetupPage.STORAGE, SetupPage.CARDS, SetupPage.HEALTH, SetupPage.TUNING);
    private static final List<List<Item>> MENU = List.of(
            List.of(new Item(SetupTexts.STANDARD_FEATURES, SetupCommand.SYSTEM),
                    new Item(SetupTexts.BOOT_DEVICES, SetupCommand.BOOT),
                    new Item(SetupTexts.INSTALL, SetupCommand.INSTALL),
                    new Item(SetupTexts.INTEGRATED_STORAGE, SetupCommand.STORAGE),
                    new Item(SetupTexts.CARDS, SetupCommand.CARDS),
                    new Item(SetupTexts.PC_HEALTH, SetupCommand.HEALTH)),
            List.of(new Item(SetupTexts.FREQUENCY_CONTROL, SetupCommand.TUNING),
                    new Item(SetupTexts.OPTIMIZED_DEFAULTS, SetupCommand.DEFAULTS),
                    new Item(SetupTexts.FORMAT, SetupCommand.FORMAT),
                    new Item(SetupTexts.NETWORK_BOOT, SetupCommand.NETWORK),
                    new Item(SetupTexts.SAVE_EXIT, SetupCommand.SAVE),
                    new Item(SetupTexts.EXIT_UNSAVED, SetupCommand.LEAVE)));

    @Override
    public void paint(final SetupCanvas c, final Setup setup) {
        final Blue b = BLUE.get();
        c.fill(0, 0, W, H, b.ground());
        c.textMid(HOUSE, W / 2, 5, W, b.white());
        if (setup.page() == SetupPage.HOME) {
            c.textMid(BOARD, W / 2, 16, W, b.text());
            menu(c, setup);
        } else {
            c.textMid(SetupPaint.say(title(setup.page())), W / 2, 16, W - 20, b.text());
            page(c, setup);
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
        switch (key) {
            case GLFW.GLFW_KEY_F6, GLFW.GLFW_KEY_F7 -> setup.run(SetupCommand.DEFAULTS);
            case GLFW.GLFW_KEY_F9 -> setup.open(SetupPage.HOME);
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

    private static TextKey title(final SetupPage page) {
        return switch (page) {
            case SYSTEM -> SetupTexts.STANDARD_FEATURES;
            case STORAGE -> SetupTexts.INTEGRATED_STORAGE;
            case CARDS -> SetupTexts.CARDS;
            case HEALTH -> SetupTexts.PC_HEALTH;
            case TUNING -> SetupTexts.FREQUENCY_CONTROL;
            default -> SetupTexts.BOOT_DEVICES;
        };
    }

    private static void menu(final SetupCanvas c, final Setup setup) {
        final Blue b = BLUE.get();
        c.line(4, 28, W - 8, 150, b.line());
        c.line(6, 30, W - 12, 146, b.line());
        c.fill(W / 2, 31, 1, 144, b.line());
        int line = 0;
        Item chosen = MENU.getFirst().getFirst();
        for (int column = 0; column < MENU.size(); column++) {
            final int x = column == 0 ? 16 : W / 2 + 10;
            for (int row = 0; row < MENU.get(column).size(); row++) {
                final Item item = MENU.get(column).get(row);
                final int y = 40 + row * 21;
                final int at = line++;
                final boolean on = at == setup.menuLine();
                if (on) {
                    chosen = item;
                    c.fill(x - 4, y - 2, 172, 12, b.bar());
                }
                if (opens(item.command())) {
                    arrow(c, x, y, b.text());
                }
                c.text(SetupPaint.say(item.name()), x + 9, y, 156, on ? b.white() : b.text());
                c.answers(x - 4, y - 5, 172, 18, () -> {
                    setup.pickMenu(at);
                    setup.run(item.command());
                });
                if (item.command() == SetupCommand.INSTALL) {
                    c.installs(x - 4, y - 5, 172, 18);
                }
            }
        }
        c.line(4, 182, W - 8, 46, b.line());
        c.textMid(SetupPaint.say(chosen.name()), W / 2, 190, W - 24, b.white());
        final String about = SetupPaint.say(about(chosen.command()));
        c.wrapped(about, W / 2 - Math.min(W - 30, c.width(about)) / 2, 206, W - 28, 2, 10, b.help(), 1);
    }

    /* A page: what it lists on the left, the help of what is chosen on the right. */
    private static void page(final SetupCanvas c, final Setup setup) {
        final Blue b = BLUE.get();
        c.line(4, 28, W - 8, 200, b.line());
        c.fill(HELP, 28, 1, 200, b.line());
        c.fill(4, 42, W - 8, 1, b.line());
        c.textMid(SetupPaint.say(SetupTexts.ITEM_HELP), 321, 32, 110, b.white());
        final Text help = switch (setup.page()) {
            case SYSTEM -> {
                lines(c, SetupReadings.system(setup.state()));
                yield SetupTexts.SYSTEM_ABOUT.text();
            }
            case CARDS -> {
                lines(c, SetupReadings.cards(setup.state(), true));
                yield SetupTexts.CARDS_ABOUT.text();
            }
            case HEALTH -> {
                lines(c, SetupReadings.health(setup.state()));
                yield SetupTexts.HEALTH_ABOUT.text();
            }
            case STORAGE -> {
                SetupPaint.storage(c, setup, new SetupPaint.StoragePage(12, 49, HELP - 20, STEP, 1, b.text(),
                        b.white(), b.dim(), b.help(), b.bar(), b.white()));
                yield SetupTexts.STORAGE_ABOUT.text();
            }
            case TUNING -> {
                tuning(c, setup);
                yield SetupTexts.TUNING_HELP.text();
            }
            default -> boot(c, setup);
        };
        c.text(SetupPaint.say(SetupTexts.MENU_LEVEL), 270, 50, 104, b.white());
        c.wrapped(SetupPaint.say(help), 270, 70, 106, 14, 11, b.help(), 1);
    }

    private static Text boot(final SetupCanvas c, final Setup setup) {
        final Blue b = BLUE.get();
        final FirmwareStatePayload state = setup.state();
        final List<FirmwareStatePayload.Entry> rows = setup.rows();
        if (rows.isEmpty()) {
            c.text(SetupPaint.nothing(setup), 12, 50, HELP - 20, b.dim());
        }
        final int listed = Math.min(rows.size(), 10);
        for (int i = 0; i < listed; i++) {
            final FirmwareStatePayload.Entry e = rows.get(i);
            final int row = i;
            final int y = 50 + i * 14;
            final boolean on = i == setup.selected();
            if (on) {
                c.fill(8, y - 2, HELP - 12, 12, b.bar());
            }
            final int ink = on ? b.white() : e.bootable() ? b.text() : b.dim();
            c.text((i + 1) + ".", 12, y, ink);
            final String where = c.cut(SetupReadings.where(state, e), 104);
            c.text(SetupPaint.say(e.label()), 26, y, VALUES - 34 - c.width(where), ink);
            c.textRight(where, VALUES, y, 104, ink);
            c.device(8, y - 3, HELP - 12, 14, i, () -> setup.clicked(row));
        }
        final int under = Math.max(126, 50 + listed * 14 + 4);
        c.fill(8, under, HELP - 12, 1, b.line());
        c.text(SetupPaint.say(SetupTexts.INSTALL_ONTO), 12, under + 7, 100, b.text());
        c.textRight("[" + c.cut(SetupPaint.target(setup), 128) + "]", VALUES, under + 7, 142, b.text());
        SetupPaint.installSpot(c, setup, 8, under + 4, HELP - 12, 13);
        final FirmwareStatePayload.Entry chosen = setup.chosen();
        return chosen != null && chosen.kind() == FirmwareStatePayload.KIND_NETWORK
                ? SetupTexts.NETWORK_ABOUT.text() : SetupTexts.BOOT_HELP.text();
    }

    private static void tuning(final SetupCanvas c, final Setup setup) {
        final Blue b = BLUE.get();
        final FirmwareStatePayload.Tuning tuning = setup.tuning();
        if (tuning == null) {
            c.wrapped(SetupPaint.say(SetupTexts.FIXED), 12, 49, HELP - 24, 3, 12, b.text(), 1);
            return;
        }
        final BusClock bus = BusClock.of(tuning.stockMhz(), setup.era());
        final Overclock draft = setup.draft();
        fact(c, 0, SetupTexts.CPU.text(), SetupPaint.processor(setup));
        fact(c, 1, SetupTexts.CPU_CLOCK_RATIO.text(), SetupPaint.ratio(bus.ratio()) + "X, "
                + SetupPaint.say(tuning.unlocked() ? SetupTexts.UNLOCKED : SetupTexts.LOCKED));
        value(c, setup, 2, Setup.TuningLine.CLOCK, SetupTexts.HOST_CLOCK, bus.busAt(draft.clock()) + " MHz");
        fact(c, 3, SetupTexts.RESULTING_CLOCK.text(), SetupPaint.clock(tuning, draft));
        value(c, setup, 4, Setup.TuningLine.VOLTAGE, SetupTexts.CPU_VCORE, SetupPaint.volts(draft));
        fact(c, 6, SetupTexts.CPU_POWER.text(), draft.watts(tuning.stockWatts()) + " W");
        int at = 7;
        if (setup.state().thermal() != null) {
            fact(c, at++, SetupTexts.CPU_TEMPERATURE.text(), SetupPaint.celsius(setup));
            final SetupReadings.Line fan = SetupReadings.fans(setup.state().thermal()).getFirst();
            fact(c, at++, SetupTexts.CPU_FAN.text(), fan.value());
        }
        if (tuning.nitrogen() >= 0) {
            fact(c, at, SetupTexts.NITROGEN_POT.text(), SetupPaint.nitrogen(tuning, draft));
        }
        button(c, setup, 11, Setup.TuningLine.SAVE, SetupTexts.SAVE_RESTART);
        button(c, setup, 12, Setup.TuningLine.DEFAULTS, SetupTexts.OPTIMIZED_DEFAULTS);
    }

    private static void lines(final SetupCanvas c, final List<SetupReadings.Line> lines) {
        final Blue b = BLUE.get();
        for (int i = 0; i < Math.min(lines.size(), 13); i++) {
            final SetupReadings.Line line = lines.get(i);
            c.text(line.name(), 12, 49 + i * STEP, 98, b.text());
            c.textRight(line.value(), VALUES, 49 + i * STEP, 138, line.tone() == SetupReadings.Tone.WARNS ? b.help()
                    : line.tone() == SetupReadings.Tone.QUIET ? b.dim() : b.white());
        }
    }

    /* Something the page only says, in the quiet colour. */
    private static void fact(final SetupCanvas c, final int row, final Text name, final String value) {
        c.text(SetupPaint.say(name), 12, 49 + row * STEP, 112, BLUE.get().dim());
        c.textRight(value, VALUES, 49 + row * STEP, 126, BLUE.get().dim());
    }

    private static void value(final SetupCanvas c, final Setup setup, final int row, final Setup.TuningLine line,
                              final TextKey name, final String value) {
        final Blue b = BLUE.get();
        final int y = 49 + row * STEP;
        final boolean on = setup.onTuningLine(line);
        final String shown = "[" + value + "]";
        final int wide = c.width(shown);
        c.text(SetupPaint.say(name), 12, y, HELP - 24 - wide, b.text());
        if (on) {
            c.fill(VALUES - wide - 2, y - 2, wide + 4, 12, b.bar());
        }
        c.text(shown, VALUES - wide, y, on ? b.white() : b.text());
        SetupPaint.halves(c, setup, line, VALUES - wide - 2, y - 2, wide + 4, 12);
    }

    private static void button(final SetupCanvas c, final Setup setup, final int row, final Setup.TuningLine line,
                               final TextKey name) {
        final Blue b = BLUE.get();
        final int y = 49 + row * STEP;
        final boolean on = setup.onTuningLine(line);
        if (on) {
            c.fill(8, y - 2, HELP - 12, 12, b.bar());
        }
        arrow(c, 12, y, b.text());
        c.text(SetupPaint.say(name), 21, y, HELP - 32, on ? b.white() : b.text());
        c.answers(8, y - 2, HELP - 12, 13, () -> setup.press(line));
    }

    private static void foot(final SetupCanvas c, final Setup setup) {
        final Blue b = BLUE.get();
        c.fill(4, 232, W - 8, 1, b.line());
        final String warning = setup.warning();
        if (!warning.isEmpty()) {
            c.wrapped(warning, 12, 237, W - 24, 2, 10, b.text(), 1);
            return;
        }
        final List<List<SetupPaint.Hint>> rows = new ArrayList<>();
        final SetupPaint.Hint save = new SetupPaint.Hint("F10", SetupTexts.SAVE_EXIT, GLFW.GLFW_KEY_F10);
        switch (setup.page()) {
            case HOME -> {
                rows.add(List.of(new SetupPaint.Hint("Esc", SetupTexts.QUIT, GLFW.GLFW_KEY_ESCAPE),
                        new SetupPaint.Hint("^ v < >", SetupTexts.SELECT_ITEM, GLFW.GLFW_KEY_DOWN)));
                rows.add(List.of(save, new SetupPaint.Hint("Enter", SetupTexts.OPEN_IT, GLFW.GLFW_KEY_ENTER)));
            }
            case BOOT -> {
                rows.add(List.of(new SetupPaint.Hint("Enter", SetupTexts.START_IT, GLFW.GLFW_KEY_ENTER),
                        new SetupPaint.Hint("+/-", SetupTexts.PUT_FIRST, GLFW.GLFW_KEY_EQUAL),
                        new SetupPaint.Hint("I", SetupTexts.INSTALL, GLFW.GLFW_KEY_I)));
                rows.add(List.of(new SetupPaint.Hint("F", SetupTexts.FORMAT_TWICE, GLFW.GLFW_KEY_F),
                        new SetupPaint.Hint("Esc", SetupTexts.BACK, GLFW.GLFW_KEY_ESCAPE)));
            }
            case TUNING -> {
                rows.add(List.of(new SetupPaint.Hint("PU/PD/+/-", SetupTexts.CHANGE_VALUE, GLFW.GLFW_KEY_EQUAL),
                        save, new SetupPaint.Hint("Esc", SetupTexts.BACK, GLFW.GLFW_KEY_ESCAPE)));
                rows.add(List.of(new SetupPaint.Hint("F7", SetupTexts.OPTIMIZED_DEFAULTS, GLFW.GLFW_KEY_F7)));
            }
            default -> {
                rows.add(List.of(new SetupPaint.Hint("Tab", SetupTexts.NEXT_PAGE, GLFW.GLFW_KEY_TAB),
                        new SetupPaint.Hint("F9", SetupTexts.MAIN_MENU, GLFW.GLFW_KEY_F9)));
                rows.add(List.of(new SetupPaint.Hint("Esc", SetupTexts.BACK, GLFW.GLFW_KEY_ESCAPE)));
            }
        }
        for (int row = 0; row < rows.size(); row++) {
            hints(c, setup, rows.get(row), 236 + row * 10);
        }
    }

    /* A row of keys about the middle, "Esc : Quit", each answering a click as the key does. */
    private static void hints(final SetupCanvas c, final Setup setup, final List<SetupPaint.Hint> hints,
                              final int y) {
        int wide = (hints.size() - 1) * 14;
        for (final SetupPaint.Hint hint : hints) {
            wide += c.width(hint.key() + " : " + SetupPaint.say(hint.does()));
        }
        int x = Math.max(6, (W - wide) / 2);
        for (final SetupPaint.Hint hint : hints) {
            final String shown = hint.key() + " : " + SetupPaint.say(hint.does());
            final int took = c.text(shown, x, y, W - 6 - x, BLUE.get().white());
            c.answers(x - 2, y - 1, took + 4, 10, () -> setup.key(hint.code()));
            x += took + 14;
        }
    }

    private static boolean opens(final SetupCommand command) {
        return switch (command) {
            case DEFAULTS, FORMAT, SAVE, LEAVE -> false;
            default -> true;
        };
    }

    /* What the menu says of the chosen line, along its foot. */
    private static TextKey about(final SetupCommand command) {
        return switch (command) {
            case BOOT -> SetupTexts.BOOT_ABOUT;
            case TUNING -> SetupTexts.TUNING_ABOUT;
            case STORAGE -> SetupTexts.STORAGE_ABOUT;
            case SYSTEM -> SetupTexts.SYSTEM_ABOUT;
            case CARDS -> SetupTexts.CARDS_ABOUT;
            case HEALTH -> SetupTexts.HEALTH_ABOUT;
            case DEFAULTS -> SetupTexts.DEFAULTS_ABOUT;
            case INSTALL -> SetupTexts.INSTALL_ABOUT;
            case FORMAT -> SetupTexts.FORMAT_ABOUT;
            case NETWORK -> SetupTexts.NETWORK_ABOUT;
            case SAVE -> SetupTexts.SAVE_ABOUT;
            case LEAVE -> SetupTexts.LEAVE_ABOUT;
        };
    }

    private static void arrow(final SetupCanvas c, final int x, final int y, final int color) {
        for (int i = 0; i < 4; i++) {
            c.fill(x + i, y + i, 1, 7 - 2 * i, color);
        }
    }

    /**
     * The blue setup's colours: the ground, its lines, a word, a word on the bar, the help, the bar, and what is only
     * said.
     */
    private record Blue(int ground, int line, int text, int white, int help, int bar, int dim) {
    }
}
