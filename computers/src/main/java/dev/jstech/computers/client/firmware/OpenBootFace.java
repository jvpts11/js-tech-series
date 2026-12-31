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
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * Sun's OpenBoot (computers/docs/design/operating-systems.md): the white screen, the machine's banner beside the
 * maker's mark, and the {@code ok} prompt, whose words start the machine, read what is on its buses, keep its settings
 * and set a server's array.
 */
@PaletteHolder
final class OpenBootFace extends AbstractPromptFace {

    private static final Palette<Paper> PAPER = Palettes.declare(JsComputers.MODID, "firmware/openboot",
            new Paper(0xFFFFFFFF, 0xFF101010, 0xFF8A8A8A, 0xFF1F3FA8, 0xFF5A3FA0));

    private static final String OK = "ok ";
    private static final String VERSION = "3.31";
    /* Where the disks and the network hang: on the PCI bus of the 64-bit machines, on the SBus of those before. */
    private static final String PCI_DISK = "/pci@1f,4000/scsi@3/disk@%d,0:a";
    private static final String SBUS_DISK = "/iommu/sbus/espdma@f,400000/esp@f,800000/sd@%d,0:a";
    private static final String PCI_NETWORK = "/pci@1f,4000/network@1,1";
    private static final String SBUS_NETWORK = "/iommu/sbus/ledma@f,400010/le@f,c00000";
    private static final int WIDE = 64;
    private static final int BANNER_X = 15;
    private static final int VALUE_X = 24;
    private static final int DEFAULT_X = 55;
    private static final int KIND_X = 24;
    private static final int DEVICE_X = 34;
    private static final int SIZE_X = 74;
    /* Where the drives answer, after the disks a machine of theirs could hold. */
    private static final int FIRST_DRIVE = 6;
    private static final String DISK = "disk";
    private static final String DRIVE = "cdrom";
    private static final String NET = "net";
    private static final List<TextKey> HELP = List.of(HouseTexts.OB_HELP_BOOT, HouseTexts.OB_HELP_PROBE,
            HouseTexts.OB_HELP_ENV, HouseTexts.OB_HELP_FORMAT, HouseTexts.OB_HELP_RAID, HouseTexts.OB_HELP_RESET);
    /* The maker's mark, an eight-pointed sun, a cell to a character, and how large a cell is on the glass. */
    private static final String[] MARK = {"...#..#..#...", ".#..#.#.#..#.", "..#..###..#..", "....#####....",
        "##.#######.##", "...#######...", "##.#######.##", "....#####....", "..#..###..#..", ".#..#.#.#..#.",
        "...#..#..#..."};
    private static final int MARK_X = 12;
    private static final int MARK_Y = 12;
    private static final int MARK_W = 4;
    private static final int MARK_H = 3;

    @Override
    public void paint(final SetupCanvas c, final Setup setup) {
        super.paint(c, setup);
        mark(c, gone(setup));
    }

    @Override
    public void paintStart(final SetupCanvas c, final Setup setup, final int elapsed, final int total) {
        super.paintStart(c, setup, elapsed, total);
        mark(c, 0);
    }

    @Override
    TextScreen testing(final Setup setup, final int elapsed, final int total) {
        final Paper p = PAPER.get();
        final TextScreen s = new TextScreen(COLUMNS, ROWS, p.ink(), p.ground());
        final List<List<Piece>> head = head(setup);
        for (int i = 0; i < head.size(); i++) {
            for (final Piece piece : head.get(i)) {
                s.put(piece.column(), i, piece.text(), piece.ink());
            }
        }
        final HouseMachine m = new HouseMachine(setup);
        final int row = head.size();
        final int memory = m.machine().ramMb();
        // The memory is counted through the first two thirds, and then the machine says what it starts.
        final int counted = total <= 0 ? memory : (int) Math.min(memory, memory * 3L * elapsed / (2L * total));
        s.put(0, row, words(HouseTexts.OB_TESTING.with(counted)), p.ink());
        final FirmwareStatePayload.Entry first = m.first();
        if (counted >= memory && first != null) {
            s.put(0, row + 2, cut(words(HouseTexts.OB_BOOT_DEVICE.with(path(m, first), "")), COLUMNS), p.ink());
        }
        s.put(0, ROWS - 1, words(HouseTexts.OB_STOP), p.dim());
        return s;
    }

    @Override
    int ground() {
        return PAPER.get().ground();
    }

    @Override
    int ink() {
        return PAPER.get().ink();
    }

    @Override
    int typedInk() {
        return PAPER.get().ink();
    }

    @Override
    int dimInk() {
        return PAPER.get().dim();
    }

    @Override
    String prompt() {
        return OK;
    }

    @Override
    List<List<Piece>> head(final Setup setup) {
        final HouseMachine m = new HouseMachine(setup);
        final int ink = ink();
        return List.of(List.of(),
                List.of(new Piece(BANNER_X, cut(words(HouseTexts.OB_BANNER.with(m.name(), m.processors())),
                        COLUMNS - BANNER_X), ink)),
                List.of(new Piece(BANNER_X, words(HouseTexts.OB_MEMORY.with(VERSION, m.machine().ramMb(),
                        m.serial())), ink)),
                List.of(new Piece(BANNER_X, words(HouseTexts.OB_ETHERNET.with(m.address(), m.hex())), ink)),
                List.of(), List.of());
    }

    @Override
    void failed(final Setup setup) {
        final String complaint = new HouseMachine(setup).complaint();
        say(HouseTexts.OB_CANT_OPEN.text());
        if (!complaint.isEmpty()) {
            say(complaint);
        }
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
            case "help" -> HELP.forEach(key -> say(key.text()));
            case "banner" -> head(setup).stream().filter(row -> !row.isEmpty())
                    .forEach(row -> sayAt(row.toArray(new Piece[0])));
            case "probe-scsi", "probe-scsi-all" -> probe(m);
            case "devalias", "show-disks" -> aliases(m);
            case "printenv" -> printenv(m, rest);
            case "setenv" -> setenv(setup, m, rest, words.length > 2 ? words[2] : "");
            case "set-defaults" -> {
                setup.autoBoot(true);
                setup.act(FirmwareActionPayload.ACTION_SET_BOOT, -1L);
            }
            case "boot" -> boot(setup, m, rest);
            case "go" -> boot(setup, m, "");
            case "format" -> {
                final FirmwareStatePayload.Entry disk = device(m, rest);
                if (disk == null || disk.kind() != FirmwareStatePayload.KIND_DISK) {
                    say(HouseTexts.NO_SUCH_DEVICE.with(rest.isEmpty() ? DISK : rest));
                } else {
                    erase(setup, disk, alias(m, disk));
                }
            }
            case "raid" -> array(setup, rest);
            case "reset-all", "reset" -> setup.act(FirmwareActionPayload.ACTION_RESET, 0L);
            case "power-off" -> setup.switchOff();
            default -> say(HouseTexts.OB_UNKNOWN.with(words[0]));
        }
    }

    private void boot(final Setup setup, final HouseMachine m, final String named) {
        final FirmwareStatePayload.Entry e = named.isEmpty() ? m.first() : device(m, named);
        if (e == null) {
            say(named.isEmpty() ? HouseTexts.OB_CANT_OPEN.text() : HouseTexts.NO_SUCH_DEVICE.with(named));
            return;
        }
        say(HouseTexts.OB_BOOT_DEVICE.with(path(m, e), ""));
        start(setup, e, alias(m, e));
    }

    /* What answers on the buses: the disks by their place, then the drives, with what each is. */
    private void probe(final HouseMachine m) {
        long last = -1L;
        for (final FirmwareStatePayload.Entry e : m.disks()) {
            if (e.ref() != last) {
                last = e.ref();
                target((int) e.ref(), words(HouseTexts.KIND_DISK), HouseMachine.device(e), e.size());
            }
        }
        int drive = driveTarget(m);
        for (final FirmwareStatePayload.Entry e : m.drives()) {
            target(drive++, words(HouseTexts.OB_READ_ONLY), HouseMachine.device(e), "");
        }
    }

    private void target(final int number, final String kind, final String model, final String size) {
        final int at = Math.max(DEVICE_X, KIND_X + kind.length() + 2);
        sayAt(new Piece(0, words(HouseTexts.OB_TARGET.with(number, kind)), ink()),
                new Piece(at, cut(model, SIZE_X - at - 1), ink()), new Piece(SIZE_X, size, ink()));
    }

    private void aliases(final HouseMachine m) {
        for (final FirmwareStatePayload.Entry e : m.devices()) {
            sayAt(new Piece(0, alias(m, e), ink()), new Piece(VALUE_X, cut(path(m, e), 36), ink()),
                    new Piece(VALUE_X + 38, cut(HouseMachine.holds(e), COLUMNS - VALUE_X - 38), dimInk()));
        }
    }

    private void printenv(final HouseMachine m, final String only) {
        final boolean all = only.isEmpty();
        if (all) {
            sayAt(new Piece(0, words(HouseTexts.VARIABLE), dimInk()),
                    new Piece(VALUE_X, words(HouseTexts.VALUE), dimInk()),
                    new Piece(DEFAULT_X, words(HouseTexts.DEFAULT_VALUE), dimInk()));
        }
        boolean known = false;
        for (final Variable v : variables(m)) {
            if (all || v.name().equals(only)) {
                known = true;
                sayAt(new Piece(0, v.name(), ink()), new Piece(VALUE_X, cut(v.value(), DEFAULT_X - VALUE_X - 1),
                                v.value().equals(v.usual()) ? ink() : PAPER.get().changed()),
                        new Piece(DEFAULT_X, v.usual(), dimInk()));
            }
        }
        if (!known) {
            say(HouseTexts.OB_UNKNOWN_OPTION.with(only));
        }
    }

    private static List<Variable> variables(final HouseMachine m) {
        final StringBuilder order = new StringBuilder();
        for (final FirmwareStatePayload.Entry e : m.devices()) {
            if (e.bootable() && e.kind() != FirmwareStatePayload.KIND_MEDIA) {
                order.append(order.isEmpty() ? "" : " ").append(alias(m, e));
            }
        }
        return List.of(new Variable("auto-boot?", String.valueOf(m.house().autoBoot()), "true"),
                new Variable("boot-device", order.toString(), "disk0"),
                new Variable("input-device", "keyboard", "keyboard"),
                new Variable("output-device", "screen", "screen"));
    }

    private void setenv(final Setup setup, final HouseMachine m, final String name, final String value) {
        switch (name) {
            case "auto-boot?" -> {
                final boolean on = Boolean.parseBoolean(value);
                setup.autoBoot(on);
                kept(name, String.valueOf(on));
            }
            case "boot-device" -> {
                final FirmwareStatePayload.Entry e = device(m, value);
                if (e == null) {
                    say(HouseTexts.NO_SUCH_DEVICE.with(value));
                } else if (e.kind() != FirmwareStatePayload.KIND_DISK) {
                    say(HouseTexts.ONLY_DISKS_FIRST.text());
                } else {
                    setup.act(FirmwareActionPayload.ACTION_SET_BOOT, e.ref());
                    kept(name, alias(m, e));
                }
            }
            default -> say(HouseTexts.OB_UNKNOWN_OPTION.with(name));
        }
    }

    private void kept(final String name, final String value) {
        sayAt(new Piece(0, name + " =", ink()), new Piece(VALUE_X, value, ink()));
    }

    /* The device a name stands for: disk and cdrom are the first of their kind, disk2 the one at that place. */
    @Nullable
    private static FirmwareStatePayload.Entry device(final HouseMachine m, final String named) {
        final String name = named.toLowerCase(Locale.ROOT);
        FirmwareStatePayload.Entry held = null;
        for (final FirmwareStatePayload.Entry e : m.devices()) {
            final String alias = alias(m, e);
            // Of a disk with several systems, or a name that says no number, the first that can be started is meant.
            final boolean same = name.equals(alias) || name.equals(DISK) && e.kind() == FirmwareStatePayload.KIND_DISK
                    || name.equals(DRIVE) && e.kind() == FirmwareStatePayload.KIND_MEDIA;
            if (same && (held == null || !held.bootable() && e.bootable())) {
                held = e;
            }
        }
        return held;
    }

    private static String alias(final HouseMachine m, final FirmwareStatePayload.Entry e) {
        return switch (e.kind()) {
            case FirmwareStatePayload.KIND_DISK -> DISK + e.ref() + (e.partition() > 1 ? ":" + e.partition() : "");
            case FirmwareStatePayload.KIND_MEDIA -> {
                final int at = m.drives().indexOf(e);
                yield at <= 0 ? DRIVE : DRIVE + at;
            }
            default -> NET;
        };
    }

    private static int driveTarget(final HouseMachine m) {
        return Math.max(FIRST_DRIVE, m.house().bays());
    }

    private static String path(final HouseMachine m, final FirmwareStatePayload.Entry e) {
        final boolean wide = m.machine().cpuBits() >= WIDE;
        if (e.kind() == FirmwareStatePayload.KIND_NETWORK) {
            return wide ? PCI_NETWORK : SBUS_NETWORK;
        }
        final int target = e.kind() == FirmwareStatePayload.KIND_DISK ? (int) e.ref()
                : driveTarget(m) + Math.max(0, m.drives().indexOf(e));
        return String.format(Locale.ROOT, wide ? PCI_DISK : SBUS_DISK, target);
    }

    /* The mark beside the banner, going off the top with it. */
    private static void mark(final SetupCanvas c, final int gone) {
        final int top = MARK_Y - gone * CELL_H;
        for (int row = 0; row < MARK.length; row++) {
            for (int col = 0; col < MARK[row].length(); col++) {
                if (MARK[row].charAt(col) == '#') {
                    c.fill(MARK_X + col * MARK_W, top + row * MARK_H, MARK_W, MARK_H, PAPER.get().mark());
                }
            }
        }
    }

    /** A setting: its name, what it is set to and what it comes set to. */
    private record Variable(String name, String value, String usual) {
    }

    /**
     * The console's colours: its white ground, its ink, what matters less, a setting that is not as it came, and the
     * maker's mark.
     */
    private record Paper(int ground, int ink, int dim, int changed, int mark) {
    }
}
