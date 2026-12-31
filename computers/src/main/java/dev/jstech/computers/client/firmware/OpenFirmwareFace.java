/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.firmware.FirmwareListingPayload;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * Open Firmware, the Legacy Quinces' (computers/docs/design/quince.md): white, its banner, and a prompt whose words
 * start the machine, keep its settings and list a disk's folders, a device being named with a colon after it.
 */
@PaletteHolder
final class OpenFirmwareFace extends AbstractPromptFace {

    private static final Palette<Page> PAGE = Palettes.declare(JsComputers.MODID, "firmware/open_firmware",
            new Page(0xFFFFFFFF, 0xFF101010, 0xFF8A8A8A, 0xFF1F3FA8));

    /** The words that go on booting and that switch the machine off, which its banner names. */
    static final String BOOT_WORD = "q-boot";
    static final String OFF_WORD = "shut-down";
    /* What the word to go on booting was before it was made shorter, which still does it. */
    private static final String OLD_BOOT_WORD = "quince-boot";
    private static final String PROMPT = "0 > ";
    private static final String OK = " ok";
    private static final String DISK = "hd";
    private static final String DRIVE = "cd";
    private static final String NET = "enet";
    /* What stands for the system on a disk: the file its firmware starts, whatever it is called. */
    private static final String SYSTEM_FILE = ",\\\\:tbxi";
    private static final int VALUE_X = 26;
    private static final int DEFAULT_X = 54;
    private static final int SIZE_END = 12;
    private static final int CHANGED_X = 15;
    private static final int NAME_X = 36;

    @Override
    TextScreen testing(final Setup setup, final int elapsed, final int total) {
        // Its self-test is a picture, the Happy Quince, which the machine draws itself.
        return screen(setup);
    }

    @Override
    int ground() {
        return PAGE.get().ground();
    }

    @Override
    int ink() {
        return PAGE.get().ink();
    }

    @Override
    int typedInk() {
        return PAGE.get().ink();
    }

    @Override
    int dimInk() {
        return PAGE.get().dim();
    }

    @Override
    String prompt() {
        return PROMPT;
    }

    @Override
    List<List<Piece>> head(final Setup setup) {
        final HouseMachine m = new HouseMachine(setup);
        final List<List<Piece>> out = new ArrayList<>();
        for (final String line : List.of(words(HouseTexts.OF_BANNER.with(m.name())), words(HouseTexts.OF_COPYRIGHT),
                words(HouseTexts.OF_RIGHTS), "",
                words(HouseTexts.OF_WELCOME.with(SetupPaint.day(), SetupPaint.time())), "",
                words(HouseTexts.OF_TO_BOOT.with(BOOT_WORD)), words(HouseTexts.OF_TO_SHUT_DOWN.with(OFF_WORD)))) {
            out.add(List.of(new Piece(0, cut(line, COLUMNS), ink())));
        }
        out.add(List.of(new Piece(0, words(HouseTexts.OF_OTHERS), dimInk())));
        out.add(List.of(new Piece(0, OK, ink())));
        return out;
    }

    @Override
    void failed(final Setup setup) {
        final String complaint = new HouseMachine(setup).complaint();
        say(HouseTexts.OF_CANT_LOAD.text());
        if (!complaint.isEmpty()) {
            say(complaint);
        }
        say(OK);
    }

    @Override
    void run(final String line, final Setup setup) {
        final String[] words = line.split("\\s+");
        final String word = words[0].toLowerCase(Locale.ROOT);
        final String rest = words.length > 1 ? words[1] : "";
        final HouseMachine m = new HouseMachine(setup);
        if (!"format".equals(word)) {
            keepDisks();
        }
        switch (word) {
            case BOOT_WORD, OLD_BOOT_WORD -> {
                goOn(setup);
                return;
            }
            case OFF_WORD -> {
                setup.switchOff();
                return;
            }
            case "help" -> say(HouseTexts.OF_OTHERS.text());
            case "printenv" -> printenv(m, rest);
            case "setenv" -> setenv(setup, m, rest, words.length > 2 ? words[2] : "");
            case "set-defaults" -> {
                setup.autoBoot(true);
                setup.act(FirmwareActionPayload.ACTION_SET_BOOT, -1L);
            }
            case "devalias" -> m.devices().forEach(e -> sayAt(new Piece(0, alias(m, e), ink()),
                    new Piece(VALUE_X, cut(HouseMachine.holds(e), DEFAULT_X - VALUE_X - 1), ink()),
                    new Piece(DEFAULT_X, cut(HouseMachine.device(e), COLUMNS - DEFAULT_X), dimInk())));
            case "dir" -> {
                if (dir(setup, m, rest)) {
                    // Its lines, and the word that ends them, come with the machine's answer.
                    return;
                }
            }
            case "boot" -> {
                if (rest.isEmpty()) {
                    goOn(setup);
                    return;
                }
                final FirmwareStatePayload.Entry e = device(m, rest);
                if (e == null) {
                    say(HouseTexts.OF_CANT_OPEN.with(rest));
                } else if (start(setup, e, alias(m, e))) {
                    return;
                }
            }
            case "format" -> {
                final FirmwareStatePayload.Entry disk = device(m, rest.isEmpty() ? DISK + ":" : rest);
                if (disk == null || disk.kind() != FirmwareStatePayload.KIND_DISK) {
                    say(HouseTexts.OF_CANT_OPEN.with(rest));
                } else {
                    erase(setup, disk, alias(m, disk));
                }
            }
            case "reset-all" -> setup.act(FirmwareActionPayload.ACTION_RESET, 0L);
            default -> say(HouseTexts.OF_UNKNOWN.with(words[0]));
        }
        say(OK);
    }

    @Override
    public void listed(final List<FirmwareListingPayload.Line> files, final Setup setup) {
        if (files.isEmpty()) {
            say(HouseTexts.OF_NOTHING_THERE.text());
            say(OK);
            return;
        }
        sayAt(new Piece(2, words(HouseTexts.OF_SIZE), dimInk()), new Piece(NAME_X, words(HouseTexts.OF_FILE),
                dimInk()));
        sayAt(new Piece(2, words(HouseTexts.OF_BYTES), dimInk()),
                new Piece(CHANGED_X, words(HouseTexts.OF_CHANGED), dimInk()),
                new Piece(NAME_X, words(HouseTexts.OF_NAME), dimInk()));
        for (final FirmwareListingPayload.Line file : files) {
            final String size = file.folder() ? "" : String.valueOf(file.size());
            // A name's spaces are written as the firmware writes them, since a space ends a word at its prompt.
            sayAt(new Piece(Math.max(0, SIZE_END - size.length()), size, ink()),
                    new Piece(CHANGED_X, changed(file.changed()), ink()),
                    new Piece(NAME_X, cut(file.name().replace(" ", "%20") + (file.folder() ? "\\" : ""),
                            COLUMNS - NAME_X), ink()));
        }
        say(OK);
    }

    private static String changed(final long at) {
        return at <= 0L ? "" : words(HouseTexts.OF_DAY.with(GameCalendar.day(at), String.format(Locale.ROOT,
                "%02d:%02d", GameCalendar.hourOf(at), GameCalendar.minuteOf(at))));
    }

    /* Asks for the folder a word names, "hd:,\System Folder" being one of the first disk's; whether it was asked. */
    private boolean dir(final Setup setup, final HouseMachine m, final String named) {
        final FirmwareStatePayload.Entry disk = device(m, named.isEmpty() ? DISK + ":" : named);
        if (disk == null || disk.kind() != FirmwareStatePayload.KIND_DISK) {
            say(HouseTexts.OF_CANT_OPEN.with(named));
            return false;
        }
        final int from = named.indexOf('\\');
        String folder = from < 0 ? "" : named.substring(from + 1).replace('\\', '/').replace("%20", " ");
        while (folder.endsWith("/")) {
            folder = folder.substring(0, folder.length() - 1);
        }
        setup.list((int) disk.ref(), folder);
        return true;
    }

    private void printenv(final HouseMachine m, final String only) {
        sayAt(new Piece(0, words(HouseTexts.OF_PARTITION), dimInk()));
        final FirmwareStatePayload.Entry first = m.first();
        variable("auto-boot?", String.valueOf(m.house().autoBoot()), "true", only);
        variable("boot-device", (first == null ? DISK + ":" : alias(m, first)) + SYSTEM_FILE, DISK + ":" + SYSTEM_FILE,
                only);
        variable("output-device", "screen", "screen", only);
        variable("input-device", "keyboard", "keyboard", only);
    }

    private void variable(final String name, final String value, final String usual, final String only) {
        if (only.isEmpty() || only.equals(name)) {
            sayAt(new Piece(0, name, ink()), new Piece(VALUE_X, value, value.equals(usual) ? ink()
                    : PAGE.get().changed()), new Piece(DEFAULT_X, usual, dimInk()));
        }
    }

    private void setenv(final Setup setup, final HouseMachine m, final String name, final String value) {
        if ("auto-boot?".equals(name)) {
            setup.autoBoot(Boolean.parseBoolean(value));
            return;
        }
        if (!"boot-device".equals(name)) {
            say(HouseTexts.OF_UNKNOWN.with(name));
            return;
        }
        final FirmwareStatePayload.Entry e = device(m, value);
        if (e == null) {
            say(HouseTexts.OF_CANT_OPEN.with(value));
        } else if (e.kind() != FirmwareStatePayload.KIND_DISK) {
            say(HouseTexts.ONLY_DISKS_FIRST.text());
        } else {
            setup.act(FirmwareActionPayload.ACTION_SET_BOOT, e.ref());
        }
    }

    /* The device a word names, up to its colon: hd is the first disk, hd2 the one at that place, cd the disc. */
    @Nullable
    private static FirmwareStatePayload.Entry device(final HouseMachine m, final String word) {
        final int colon = word.indexOf(':');
        final String name = (colon < 0 ? word : word.substring(0, colon)).toLowerCase(Locale.ROOT) + ":";
        FirmwareStatePayload.Entry held = null;
        for (final FirmwareStatePayload.Entry e : m.devices()) {
            final boolean same = name.equals(alias(m, e))
                    || name.equals(DISK + ":") && e.kind() == FirmwareStatePayload.KIND_DISK
                    || name.equals(DRIVE + ":") && e.kind() == FirmwareStatePayload.KIND_MEDIA;
            if (same && (held == null || !held.bootable() && e.bootable())) {
                held = e;
            }
        }
        return held;
    }

    private static String alias(final HouseMachine m, final FirmwareStatePayload.Entry e) {
        return switch (e.kind()) {
            case FirmwareStatePayload.KIND_DISK -> DISK + (e.ref() == 0L ? "" : e.ref()) + ":";
            case FirmwareStatePayload.KIND_MEDIA -> {
                final int at = m.drives().indexOf(e);
                yield DRIVE + (at <= 0 ? "" : at) + ":";
            }
            default -> NET + ":";
        };
    }

    /** The page's colours: its white, its ink, what matters less, and a setting that is not as it came. */
    private record Page(int ground, int ink, int dim, int changed) {
    }
}
