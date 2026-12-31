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
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * The Hyperdome's boot console (computers/docs/design/operating-systems.md): the cells of its cabinet and what each
 * holds, a menu of commands of which only the capitals need typing, and the prompt under them. A second cell is one of
 * the machine's halves and shows once it has a processor and memory.
 */
@PaletteHolder
final class BootConsoleFace extends AbstractPromptFace {

    private Menu menu = Menu.MAIN;

    private static final Palette<Tube> TUBE = Palettes.declare(JsComputers.MODID, "firmware/boot_console",
            new Tube(0xFF000000, 0xFFD8D8D8, 0xFFFFFFFF, 0xFF8A8A8A, 0xFFF0D060, 0xFF7AD47A));

    private static final String VERSION = "46.27";
    /* The fewest letters a command goes by, as the console's own rule has it. */
    private static final int LEAST_LETTERS = 2;
    private static final String ON = "ON";
    private static final String OFF = "OFF";
    private static final int CELLS_ROW = 5;
    private static final int MENU_ROW = 10;
    private static final int COMMANDS_ROW = 14;
    private static final int PROMPT_ROW = 24;
    private static final int COMMAND_X = 5;
    private static final int DESCRIPTION_X = 39;
    private static final int RULE = 78;
    private static final int TICKS_A_SECOND = 20;
    /* A line every menu has. */
    private static final Command HELP = new Command("HElp [<command>]", HouseTexts.BCH_HELP, Does.HELP);

    @Override
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.one("menu", () -> menu, to -> menu = to == null ? Menu.MAIN : to, Menu.values());
    }

    @Override
    TextScreen testing(final Setup setup, final int elapsed, final int total) {
        final Tube t = TUBE.get();
        final TextScreen s = new TextScreen(COLUMNS, ROWS, t.ink(), t.ground());
        top(s, setup);
        final int percent = total <= 0 ? 100 : Math.min(100, elapsed * 100 / total);
        s.put(0, MENU_ROW, words(HouseTexts.BCH_TESTING.with(percent)), t.ink());
        final HouseMachine m = new HouseMachine(setup);
        final FirmwareStatePayload.Entry first = m.first();
        if (first != null) {
            s.put(0, MENU_ROW + 2, words(HouseTexts.BCH_PRIMARY.with(path(m, first))), t.ink());
        }
        s.put(0, MENU_ROW + 4, words(HouseTexts.BCH_DISCONTINUE.of(
                Math.max(1, (total - elapsed + TICKS_A_SECOND - 1) / TICKS_A_SECOND))), t.bright());
        return s;
    }

    @Override
    int fixedRows() {
        return PROMPT_ROW;
    }

    @Override
    void fixed(final TextScreen s, final Setup setup) {
        final Tube t = TUBE.get();
        top(s, setup);
        final String title = "---- " + words(menu.title) + " ";
        s.put(0, MENU_ROW, title + "-".repeat(Math.max(0, RULE - title.length())), t.bright());
        final String command = words(HouseTexts.BCH_COMMAND);
        final String description = words(HouseTexts.BCH_DESCRIPTION);
        s.put(COMMAND_X, MENU_ROW + 2, command, t.dim());
        s.put(DESCRIPTION_X, MENU_ROW + 2, description, t.dim());
        s.put(COMMAND_X, MENU_ROW + 3, "-".repeat(command.length()), t.dim());
        s.put(DESCRIPTION_X, MENU_ROW + 3, "-".repeat(description.length()), t.dim());
        for (int i = 0; i < menu.commands.size(); i++) {
            final Command c = menu.commands.get(i);
            s.put(COMMAND_X, COMMANDS_ROW + i, c.written(), t.ink());
            s.put(COMMAND_X, COMMANDS_ROW + i, c.written().substring(0, c.needed()), t.bright());
            s.put(DESCRIPTION_X, COMMANDS_ROW + i, words(c.about()), t.dim());
        }
    }

    @Override
    int ground() {
        return TUBE.get().ground();
    }

    @Override
    int ink() {
        return TUBE.get().ink();
    }

    @Override
    int typedInk() {
        return TUBE.get().typed();
    }

    @Override
    int dimInk() {
        return TUBE.get().dim();
    }

    @Override
    String prompt() {
        return words(HouseTexts.BCH_ENTER.with(words(menu.title)));
    }

    @Override
    List<List<Piece>> head(final Setup setup) {
        return List.of(List.of(new Piece(0, "----", TUBE.get().bright())));
    }

    @Override
    void failed(final Setup setup) {
        final String complaint = new HouseMachine(setup).complaint();
        say(HouseTexts.BCH_NOT_BOOTABLE.text());
        if (!complaint.isEmpty()) {
            say(complaint);
        }
    }

    @Override
    void run(final String line, final Setup setup) {
        final String[] words = line.split("\\s+");
        final Command command = menu.command(words[0]);
        final String rest = words.length > 1 ? words[1] : "";
        final HouseMachine m = new HouseMachine(setup);
        if (command == null) {
            keepDisks();
            say(HouseTexts.BCH_UNKNOWN.with(words[0]));
            return;
        }
        if (command.does() != Does.FORMAT) {
            keepDisks();
        }
        switch (command.does()) {
            case BOOT -> boot(setup, m, rest);
            case PATH -> path(setup, m, words);
            case SEARCH -> search(m);
            case CONFIGURATION -> menu = Menu.CONFIGURATION;
            case INFORMATION -> menu = Menu.INFORMATION;
            case SERVICE -> menu = Menu.SERVICE;
            case MAIN -> menu = Menu.MAIN;
            case HELP -> help(rest);
            case REBOOT -> setup.act(FirmwareActionPayload.ACTION_RESET, 0L);
            case OFF -> setup.switchOff();
            case AUTO -> auto(setup, m, rest);
            case TIME -> say(HouseTexts.BCH_CLOCK.with(SetupPaint.day(), SetupPaint.time()));
            case CELLS -> cells(m);
            case PROCESSORS -> say(HouseTexts.BCH_CPUS_ARE.with(m.processors(), m.machine().cpuMhz(),
                    m.machine().cores()));
            case FANS -> {
                final FirmwareStatePayload.Thermal thermal = setup.state() == null ? null : setup.state().thermal();
                if (thermal != null) {
                    say(HouseTexts.BCH_FANS_ARE.with(thermal.fans(), thermal.fanSeats(), thermal.celsius()));
                }
            }
            case FORMAT -> {
                final FirmwareStatePayload.Entry disk = device(m, rest);
                if (disk == null || disk.kind() != FirmwareStatePayload.KIND_DISK) {
                    say(HouseTexts.NO_SUCH_DEVICE.with(rest));
                } else {
                    erase(setup, disk, path(m, disk));
                }
            }
        }
    }

    /* What one command does, or how any of them is typed: the menu itself is always on the glass. */
    private void help(final String of) {
        final Command asked = of.isEmpty() ? null : menu.command(of);
        if (asked != null) {
            say(HouseTexts.BCH_HELP_ONE.with(asked.written(), asked.about().text()));
        } else {
            say(of.isEmpty() ? HouseTexts.BCH_HELP_HOW.text() : HouseTexts.BCH_UNKNOWN.with(of));
        }
    }

    private void boot(final Setup setup, final HouseMachine m, final String named) {
        final FirmwareStatePayload.Entry e = named.isEmpty() ? m.first() : device(m, named);
        if (e == null) {
            say(named.isEmpty() ? HouseTexts.BCH_NOT_BOOTABLE.text() : HouseTexts.NO_SUCH_DEVICE.with(named));
        } else if (start(setup, e, path(m, e))) {
            say(HouseTexts.BCH_BOOTING.with(path(m, e)));
        }
    }

    /* Reads the primary path out, or sets it: "pa pri p1", or "pa p1" for short. */
    private void path(final Setup setup, final HouseMachine m, final String[] words) {
        final String named = words.length > 1 ? words[words.length - 1] : "";
        if (named.isEmpty() || primary(named)) {
            final FirmwareStatePayload.Entry first = m.first();
            say(HouseTexts.BCH_PRIMARY.with(first == null ? "" : path(m, first)));
            return;
        }
        final FirmwareStatePayload.Entry e = device(m, named);
        if (e == null) {
            say(HouseTexts.NO_SUCH_DEVICE.with(named));
        } else if (e.kind() != FirmwareStatePayload.KIND_DISK) {
            say(HouseTexts.ONLY_DISKS_FIRST.text());
        } else {
            setup.act(FirmwareActionPayload.ACTION_SET_BOOT, e.ref());
            say(HouseTexts.BCH_PRIMARY.with(path(m, e)));
        }
    }

    private void search(final HouseMachine m) {
        sayAt(new Piece(3, words(HouseTexts.BCH_PATH_NUMBER), dimInk()),
                new Piece(30, words(HouseTexts.BCH_DEVICE_TYPE), dimInk()));
        final List<FirmwareStatePayload.Entry> all = m.devices();
        for (int i = 0; i < all.size(); i++) {
            final FirmwareStatePayload.Entry e = all.get(i);
            sayAt(new Piece(3, "P" + i, ink()), new Piece(10, path(m, e), ink()),
                    new Piece(30, words(e.kind() == FirmwareStatePayload.KIND_NETWORK ? HouseTexts.BCH_LAN
                            : HouseTexts.BCH_RANDOM), ink()),
                    new Piece(54, cut(HouseMachine.holds(e), COLUMNS - 54), ink()));
        }
    }

    private void auto(final Setup setup, final HouseMachine m, final String value) {
        final boolean on = value.isEmpty() ? m.house().autoBoot() : ON.equalsIgnoreCase(value);
        if (!value.isEmpty()) {
            setup.autoBoot(on);
        }
        say(HouseTexts.BCH_AUTO_IS.with(on ? ON : OFF));
    }

    private void cells(final HouseMachine m) {
        final List<FirmwareHouseState.Part> parts = m.house().parts();
        for (int i = 0; i < parts.size(); i++) {
            final FirmwareHouseState.Part part = parts.get(i);
            say(HouseTexts.BCH_CELL_IS.with(i, part.processors(), part.sockets(),
                    HouseMachine.amount(part.memoryMb()), part.modules()));
        }
    }

    private void top(final TextScreen s, final Setup setup) {
        final Tube t = TUBE.get();
        s.put(0, 0, words(HouseTexts.BCH_VERSION.with(VERSION)), t.dim());
        s.put(3, 2, words(HouseTexts.BCH_RIGHTS), t.dim());
        s.put(2, 4, words(HouseTexts.BCH_CABINET), t.dim());
        s.put(13, 4, words(HouseTexts.BCH_PROCESSORS), t.dim());
        s.put(26, 4, words(HouseTexts.BCH_MEMORY), t.dim());
        s.put(38, 4, words(HouseTexts.BCH_CHASSIS), t.dim());
        s.put(53, 4, words(HouseTexts.BCH_STATE), t.dim());
        final List<FirmwareHouseState.Part> parts = setup.house().parts();
        boolean core = false;
        for (int i = 0; i < parts.size(); i++) {
            final FirmwareHouseState.Part part = parts.get(i);
            final boolean runs = part.runs();
            final int row = CELLS_ROW + i;
            s.put(2, row, words(HouseTexts.BCH_CELL.with(i)), runs ? t.bright() : t.dim());
            s.put(13, row, words(HouseTexts.BCH_OF.with(part.processors(), part.sockets())), runs ? t.ink() : t.dim());
            if (runs) {
                s.put(26, row, HouseMachine.amount(part.memoryMb()), t.ink());
            }
            if (runs && !core) {
                s.put(38, row, words(HouseTexts.BCH_BAY), t.ink());
            }
            // The first that runs is the machine, and the other waits to take its work over.
            s.put(53, row, words(!runs ? HouseTexts.BCH_CELL_EMPTY : core ? HouseTexts.BCH_STANDBY
                    : HouseTexts.BCH_CORE), runs ? t.active() : t.dim());
            core |= runs;
        }
    }

    /* The device a path names: the number the search gave it, its place on the buses, or the primary one. */
    @Nullable
    private static FirmwareStatePayload.Entry device(final HouseMachine m, final String named) {
        final List<FirmwareStatePayload.Entry> all = m.devices();
        if (primary(named)) {
            return m.first();
        }
        for (int i = 0; i < all.size(); i++) {
            if (("P" + i).equalsIgnoreCase(named) || path(m, all.get(i)).equals(named)) {
                return all.get(i);
            }
        }
        return null;
    }

    private static boolean primary(final String named) {
        return "pri".equalsIgnoreCase(named) || "primary".equalsIgnoreCase(named);
    }

    private static String path(final HouseMachine m, final FirmwareStatePayload.Entry e) {
        return switch (e.kind()) {
            case FirmwareStatePayload.KIND_DISK -> "0/0/1/1." + e.ref();
            case FirmwareStatePayload.KIND_MEDIA -> "0/0/2/0." + Math.max(0, m.drives().indexOf(e));
            default -> "0/0/0/0";
        };
    }

    /** What a command is for. */
    private enum Does {
        BOOT, PATH, SEARCH, CONFIGURATION, INFORMATION, SERVICE, MAIN, REBOOT, OFF, AUTO, TIME, CELLS, PROCESSORS,
        FANS, FORMAT, HELP
    }

    /**
     * A line of a menu.
     *
     * @param written as it stands there, what has to be typed of it in capitals
     */
    private record Command(String written, TextKey about, Does does) {

        /** How many of its letters are enough. */
        int needed() {
            int n = 0;
            while (n < written.length() && (Character.isUpperCase(written.charAt(n)))) {
                n++;
            }
            return n;
        }

        /* The command itself, without what may follow it. */
        String word() {
            return written.split(" ")[0].toUpperCase(Locale.ROOT);
        }

        boolean meant(final String typed) {
            return typed.length() >= needed() && word().startsWith(typed.toUpperCase(Locale.ROOT));
        }
    }

    /** The menus, each with its commands. */
    private enum Menu {
        MAIN(HouseTexts.BCH_MAIN, List.of(
                new Command("BOot [PRI|<path>]", HouseTexts.BCH_BOOT, Does.BOOT),
                new Command("PAth [PRI] [<path>]", HouseTexts.BCH_PATH, Does.PATH),
                new Command("SEArch", HouseTexts.BCH_SEARCH, Does.SEARCH),
                new Command("COnfiguration menu", HouseTexts.BCH_MENU_CONFIGURATION, Does.CONFIGURATION),
                new Command("INformation menu", HouseTexts.BCH_MENU_INFORMATION, Does.INFORMATION),
                new Command("SERvice menu", HouseTexts.BCH_MENU_SERVICE, Does.SERVICE), HELP,
                new Command("REBOOT", HouseTexts.BCH_REBOOT, Does.REBOOT),
                new Command("OFF", HouseTexts.BCH_OFF, Does.OFF))),
        CONFIGURATION(HouseTexts.BCH_CONFIGURATION, List.of(
                new Command("AUto [ON|OFF]", HouseTexts.BCH_AUTO, Does.AUTO),
                new Command("PAth [PRI] [<path>]", HouseTexts.BCH_PATH, Does.PATH),
                new Command("TIme", HouseTexts.BCH_TIME, Does.TIME), HELP,
                new Command("MAin", HouseTexts.BCH_BACK, Does.MAIN))),
        INFORMATION(HouseTexts.BCH_INFORMATION, List.of(
                new Command("CEll", HouseTexts.BCH_CELLS, Does.CELLS),
                new Command("PROCessors", HouseTexts.BCH_CPUS, Does.PROCESSORS),
                new Command("FAns", HouseTexts.BCH_FANS, Does.FANS), HELP,
                new Command("MAin", HouseTexts.BCH_BACK, Does.MAIN))),
        SERVICE(HouseTexts.BCH_SERVICE, List.of(
                new Command("SEArch", HouseTexts.BCH_SEARCH, Does.SEARCH),
                new Command("FOrmat <path>", HouseTexts.BCH_FORMAT, Does.FORMAT), HELP,
                new Command("MAin", HouseTexts.BCH_BACK, Does.MAIN)));

        private final TextKey title;
        private final List<Command> commands;

        Menu(final TextKey title, final List<Command> commands) {
            this.title = title;
            this.commands = commands;
        }

        /* The command {@code typed} means: by the letters in capitals, or by fewer when only one begins with them. */
        @Nullable
        private Command command(final String typed) {
            for (final Command c : commands) {
                if (c.meant(typed)) {
                    return c;
                }
            }
            final List<Command> begun = commands.stream().filter(c -> typed.length() >= LEAST_LETTERS
                    && c.word().startsWith(typed.toUpperCase(Locale.ROOT))).toList();
            return begun.size() == 1 ? begun.getFirst() : null;
        }
    }

    /**
     * The console's colours: its black, its ink, what stands out and what matters less, what the player typed, and a
     * cell that is active.
     */
    private record Tube(int ground, int ink, int bright, int dim, int typed, int active) {
    }
}
