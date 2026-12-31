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
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The operator's console the first of IMB's Mainframes are loaded from (computers/docs/design/operating-systems.md):
 * the panel of a green terminal, with the machine's own state, the address of the device to load from, how it is loaded
 * and which system of its disk, the devices that answered, and the function keys that do each thing.
 */
@PaletteHolder
final class OperatorConsoleFace extends AbstractTextFace {

    private Field field = Field.ADDRESS;
    private final StringBuilder address = new StringBuilder();
    private final StringBuilder parameter = new StringBuilder();
    private boolean clear;
    /* Which device of the list the arrows are on, and whether the address was filled in from the machine's own. */
    private int at;
    private boolean filled;
    @Nullable
    private Text line;
    private boolean bad;
    @Nullable
    private FirmwareStatePayload.Entry erasing;
    private boolean toldFailure;
    private long quietUntil;

    private static final Palette<Tube> TUBE = Palettes.declare(JsComputers.MODID, "firmware/operator_console",
            new Tube(0xFF020A04, 0xFF4AE86A, 0xFFE8FFE8, 0xFF5AB8FF, 0xFFFF6A5A, 0xFF1A6A2A, 0xFF2A8A3E));

    /* Where the devices are on the machine's channels: its disks, the drives a medium goes in, and the line out. */
    private static final int DISKS_AT = 0x190;
    private static final int DRIVES_AT = 0x0C0;
    private static final int LINE_AT = 0x580;
    private static final int LONGEST_ADDRESS = 4;
    private static final int LONGEST_PARAMETER = 8;
    private static final int MOST_LISTED = 6;
    private static final int LIST_ROW = 22;
    private static final int LABEL_X = 4;
    private static final int VALUE_X = 20;
    private static final int STATE_X = 44;
    private static final int FIELD_X = 26;
    private static final int ABOUT_X = 40;
    private static final int KB = 1_024;
    private static final int TICKS_A_SECOND = 20;
    private static final long STARTING_MS = 800L;
    private static final List<Key> KEYS = List.of(new Key("PF1", HouseTexts.OC_HELP, 2, GLFW.GLFW_KEY_F1),
            new Key("PF3", HouseTexts.OC_EXIT, 13, GLFW.GLFW_KEY_F3),
            new Key("PF5", HouseTexts.OC_LOAD, 24, GLFW.GLFW_KEY_F5),
            new Key("PF6", HouseTexts.OC_KEEP, 35, GLFW.GLFW_KEY_F6),
            new Key("PF9", HouseTexts.OC_RESTART, 46, GLFW.GLFW_KEY_F9),
            new Key("PF10", HouseTexts.OC_ERASE, 59, GLFW.GLFW_KEY_F10),
            new Key("PF12", HouseTexts.OC_CANCEL, 71, GLFW.GLFW_KEY_F12));

    @Override
    TextScreen screen(final Setup setup) {
        final TextScreen s = panel(setup, words(HouseTexts.OC_STOPPED), words(HouseTexts.OC_CLEARED), true);
        final Tube t = TUBE.get();
        final HouseMachine m = new HouseMachine(setup);
        fields(s, m);
        devices(s, m);
        for (final Key key : KEYS) {
            s.put(key.column(), 29, key.name(), t.key());
            s.put(key.column() + key.name().length() + 1, 29, words(key.does()), t.ink());
        }
        s.put(2, 31, cut(line == null ? words(HouseTexts.OC_ENTER) : words(line).toUpperCase(Locale.ROOT), 77),
                bad ? t.bad() : t.bright());
        if (blink()) {
            s.put(80, 31, "█", t.ink());
        }
        return s;
    }

    @Override
    TextScreen testing(final Setup setup, final int elapsed, final int total) {
        final boolean done = elapsed * 2 >= total;
        final TextScreen s = panel(setup, words(HouseTexts.OC_TESTING),
                words(done ? HouseTexts.OC_CLEARED : HouseTexts.OC_CLEARING), !done);
        final HouseMachine m = new HouseMachine(setup);
        fields(s, m);
        devices(s, m);
        final FirmwareStatePayload.Entry first = m.first();
        if (first != null) {
            s.put(2, 31, cut(words(HouseTexts.OC_LOADS_IN.with(addressOf(m, first),
                    Math.max(1, (total - elapsed + TICKS_A_SECOND - 1) / TICKS_A_SECOND))), 80), TUBE.get().bright());
        }
        return s;
    }

    @Override
    int ground() {
        return TUBE.get().ground();
    }

    @Override
    void places(final SetupCanvas c, final Setup setup) {
        for (final Key key : KEYS) {
            answers(c, key.column(), 29, key.name().length() + 1 + words(key.does()).length(), 1,
                    () -> pressed(key.key(), setup));
        }
        final HouseMachine m = new HouseMachine(setup);
        final int from = from(m);
        for (int i = 0; i < Math.min(MOST_LISTED, m.devices().size() - from); i++) {
            final int row = from + i;
            answers(c, LABEL_X, LIST_ROW + i, 76, 1, () -> pick(m, row));
        }
        answers(c, FIELD_X, 13, 10, 1, () -> field = Field.ADDRESS);
        answers(c, FIELD_X, 15, 10, 1, () -> {
            field = Field.TYPE;
            clear = !clear;
        });
        answers(c, FIELD_X, 17, 10, 1, () -> field = Field.PARAMETER);
        answers(c, FIELD_X, 19, 10, 1, () -> {
            field = Field.AUTOMATIC;
            setup.autoBoot(!setup.house().autoBoot());
        });
    }

    @Override
    public boolean typed(final char letter, final Setup setup) {
        final char c = Character.toUpperCase(letter);
        switch (field) {
            case ADDRESS -> {
                if (Character.digit(c, 16) >= 0) {
                    if (address.length() >= LONGEST_ADDRESS) {
                        address.setLength(0);
                    }
                    address.append(c);
                    erasing = null;
                }
            }
            case PARAMETER -> {
                if (Character.isDigit(c) && parameter.length() < LONGEST_PARAMETER) {
                    parameter.append(c);
                }
            }
            // The first letter of a word is enough, whatever the language it is read in; Space goes to the other.
            case TYPE -> {
                if (c == ' ' || starts(clear ? HouseTexts.OC_NORMAL : HouseTexts.OC_CLEAR, c)) {
                    clear = !clear;
                }
            }
            case AUTOMATIC -> {
                final boolean on = setup.house().autoBoot();
                if (c == ' ' || starts(on ? HouseTexts.OC_NO : HouseTexts.OC_YES, c)) {
                    setup.autoBoot(!on);
                }
            }
        }
        return true;
    }

    @Override
    void pressed(final int key, final Setup setup) {
        final HouseMachine m = new HouseMachine(setup);
        if (key != GLFW.GLFW_KEY_F10) {
            erasing = null;
        }
        switch (key) {
            case GLFW.GLFW_KEY_TAB -> field = field.next();
            case GLFW.GLFW_KEY_UP -> pick(m, at - 1);
            case GLFW.GLFW_KEY_DOWN -> pick(m, at + 1);
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> {
                if (field == Field.TYPE || field == Field.AUTOMATIC) {
                    typed(' ', setup);
                }
            }
            case GLFW.GLFW_KEY_BACKSPACE -> {
                final StringBuilder of = field == Field.PARAMETER ? parameter : address;
                if ((field == Field.PARAMETER || field == Field.ADDRESS) && !of.isEmpty()) {
                    of.setLength(of.length() - 1);
                }
            }
            case GLFW.GLFW_KEY_F1 -> tell(HouseTexts.OC_ABOUT.text(), false);
            case GLFW.GLFW_KEY_F3 -> setup.escape();
            case GLFW.GLFW_KEY_F5, GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> load(setup, m);
            case GLFW.GLFW_KEY_F6 -> keep(setup, m);
            case GLFW.GLFW_KEY_F9 -> setup.act(FirmwareActionPayload.ACTION_RESET, 0L);
            case GLFW.GLFW_KEY_F10 -> erase(setup, m);
            case GLFW.GLFW_KEY_F12 -> {
                filled = false;
                parameter.setLength(0);
                clear = false;
                line = null;
                bad = false;
                fill(m);
            }
            default -> {
            }
        }
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.one("field", () -> field, to -> field = to == null ? Field.ADDRESS : to, Field.values())
                .text("address", address::toString, to -> {
                    address.setLength(0);
                    address.append(to, 0, Math.min(to.length(), LONGEST_ADDRESS));
                    filled = true;
                })
                .text("parameter", parameter::toString, to -> {
                    parameter.setLength(0);
                    parameter.append(to, 0, Math.min(to.length(), LONGEST_PARAMETER));
                })
                .on("clear", () -> clear, to -> clear = to)
                .number("at", () -> at, to -> at = Math.max(0, to))
                .coded("line", TextCodecs.CODEC, () -> line, to -> line = to)
                .on("bad", () -> bad, to -> bad = to);
    }

    @Override
    public void told(final Setup setup) {
        fill(new HouseMachine(setup));
        if (!setup.house().failed()) {
            toldFailure = false;
        } else if (!toldFailure && System.currentTimeMillis() >= quietUntil) {
            toldFailure = true;
            final String complaint = new HouseMachine(setup).complaint();
            tell(complaint.isEmpty() ? HouseTexts.OC_FAILED.text() : HouseTexts.OC_FAILED_FOR.with(complaint), true);
        }
    }

    private void load(final Setup setup, final HouseMachine m) {
        final FirmwareStatePayload.Entry e = named(m);
        if (e == null) {
            tell(HouseTexts.OC_NO_DEVICE.with(address), true);
            return;
        }
        final String why = setup.refusal(e);
        if (!why.isEmpty()) {
            tell(HouseTexts.OC_NOT_LOADABLE.with(address, why), true);
            return;
        }
        toldFailure = false;
        quietUntil = System.currentTimeMillis() + STARTING_MS;
        line = null;
        bad = false;
        setup.startNow(e, clear);
    }

    private void keep(final Setup setup, final HouseMachine m) {
        final FirmwareStatePayload.Entry e = named(m);
        if (e == null) {
            tell(HouseTexts.OC_NO_DEVICE.with(address), true);
        } else if (e.kind() != FirmwareStatePayload.KIND_DISK) {
            tell(HouseTexts.OC_KEPT_ONLY_DISK.text(), true);
        } else {
            setup.act(FirmwareActionPayload.ACTION_SET_BOOT, e.ref());
            tell(HouseTexts.OC_KEPT.with(addressOf(m, e)), false);
        }
    }

    private void erase(final Setup setup, final HouseMachine m) {
        final FirmwareStatePayload.Entry e = named(m);
        if (e == null || e.kind() != FirmwareStatePayload.KIND_DISK) {
            tell(HouseTexts.OC_NO_DEVICE.with(address), true);
        } else if (erasing == null || erasing.ref() != e.ref()) {
            erasing = e;
            tell(HouseTexts.OC_ERASE_AGAIN.with(address), true);
        } else {
            erasing = null;
            setup.act(FirmwareActionPayload.ACTION_FORMAT, e.ref());
            tell(HouseTexts.OC_ERASED.with(address), false);
        }
    }

    private void tell(final Text said, final boolean wrong) {
        line = said;
        bad = wrong;
    }

    /* Puts the arrows on a device of the list, and its address in the field. */
    private void pick(final HouseMachine m, final int row) {
        final List<FirmwareStatePayload.Entry> all = m.devices();
        if (all.isEmpty()) {
            return;
        }
        at = Math.clamp(row, 0, all.size() - 1);
        address.setLength(0);
        address.append(addressOf(m, all.get(at)));
        parameter.setLength(0);
        final int system = systemsBefore(all, at);
        if (system > 0) {
            parameter.append(system + 1);
        }
        erasing = null;
    }

    /* The first time the machine says what it holds, the address is the one it loads from by itself. */
    private void fill(final HouseMachine m) {
        final FirmwareStatePayload.Entry first = m.first();
        if (!filled && first != null) {
            filled = true;
            pick(m, Math.max(0, m.devices().indexOf(first)));
        }
    }

    /* The device at the address typed; of a disk with several systems, the one the parameter counts to. */
    @Nullable
    private FirmwareStatePayload.Entry named(final HouseMachine m) {
        final int wanted = parameter.isEmpty() ? 0 : Math.max(0, Integer.parseInt(parameter.toString()) - 1);
        final String typed = "0".repeat(LONGEST_ADDRESS - address.length()) + address;
        FirmwareStatePayload.Entry held = null;
        int met = 0;
        for (final FirmwareStatePayload.Entry e : m.devices()) {
            if (addressOf(m, e).equals(typed) && met++ <= wanted) {
                held = e;
            }
        }
        return held;
    }

    private static boolean starts(final TextKey word, final char letter) {
        return words(word).toUpperCase(Locale.ROOT).indexOf(letter) == 0;
    }

    private static int systemsBefore(final List<FirmwareStatePayload.Entry> all, final int row) {
        int n = 0;
        for (int i = 0; i < row; i++) {
            if (all.get(i).kind() == all.get(row).kind() && all.get(i).ref() == all.get(row).ref()
                    && all.get(i).kind() == FirmwareStatePayload.KIND_DISK) {
                n++;
            }
        }
        return n;
    }

    /* Everything that never changes on the panel, and the machine's own state. */
    private static TextScreen panel(final Setup setup, final String processor, final String storage,
                                    final boolean stopped) {
        final Tube t = TUBE.get();
        final HouseMachine m = new HouseMachine(setup);
        final TextScreen s = new TextScreen(COLUMNS, ROWS, t.ink(), t.ground());
        s.put(2, 0, cut(m.name().toUpperCase(Locale.ROOT), 26), t.key());
        s.put(30, 0, words(HouseTexts.OC_TITLE), t.bright());
        s.put(68, 0, words(HouseTexts.OC_DAY.with(SetupPaint.day())), t.key());
        final String rule = "─".repeat(80);
        s.put(2, 2, rule, t.rule());
        final StringBuilder processors = new StringBuilder();
        final int count = m.house().parts().isEmpty() ? 0 : m.house().parts().getFirst().processors();
        for (int i = 0; i < count; i++) {
            processors.append(i == 0 ? "" : "  ").append("CP").append(i);
        }
        final StringBuilder channels = new StringBuilder();
        final int answered = m.devices().size();
        for (int i = 0; i < Math.min(answered, 10); i++) {
            channels.append(i == 0 ? "" : " ").append(i);
        }
        state(s, 4, HouseTexts.OC_PROCESSOR, processors.toString(), processor, stopped ? t.bad() : t.ink());
        state(s, 5, HouseTexts.OC_STORAGE, (long) m.machine().ramMb() * KB + "K", storage, t.ink());
        state(s, 6, HouseTexts.OC_CHANNELS, channels.toString(),
                GameText.resolve(HouseTexts.OC_ON_LINE.with(answered)), t.ink());
        state(s, 7, HouseTexts.OC_POWER, words(HouseTexts.OC_WATTS.with(m.house().watts())),
                words(HouseTexts.OC_COMPLETE), t.ink());
        s.put(LABEL_X, 10, words(HouseTexts.OC_LOAD), t.bright());
        s.put(LABEL_X, 11, "─".repeat(20), t.rule());
        s.put(2, 28, rule, t.rule());
        return s;
    }

    private static void state(final TextScreen s, final int row, final TextKey name, final String value,
                              final String state, final int ink) {
        s.put(LABEL_X, row, words(name), TUBE.get().ink());
        s.put(VALUE_X, row, cut(value, STATE_X - VALUE_X - 1), TUBE.get().bright());
        s.put(STATE_X, row, state, ink);
    }

    private void fields(final TextScreen s, final HouseMachine m) {
        entry(s, 13, HouseTexts.OC_ADDRESS, address.toString(), '_', HouseTexts.OC_ADDRESS_ABOUT,
                field == Field.ADDRESS);
        entry(s, 15, HouseTexts.OC_TYPE, words(clear ? HouseTexts.OC_CLEAR : HouseTexts.OC_NORMAL), '_',
                HouseTexts.OC_TYPE_ABOUT, field == Field.TYPE);
        entry(s, 17, HouseTexts.OC_PARAMETER, parameter.toString(), '.', HouseTexts.OC_PARAMETER_ABOUT,
                field == Field.PARAMETER);
        entry(s, 19, HouseTexts.OC_AUTOMATIC, words(m.house().autoBoot() ? HouseTexts.OC_YES : HouseTexts.OC_NO), '_',
                HouseTexts.OC_AUTOMATIC_ABOUT, field == Field.AUTOMATIC);
    }

    /* A field: its name, the eight places it has, and what it is for; the one being filled in has its places lit. */
    private static void entry(final TextScreen s, final int row, final TextKey name, final String value,
                              final char blank, final TextKey about, final boolean on) {
        final Tube t = TUBE.get();
        s.put(LABEL_X, row, words(name), t.ink());
        final String places = value + String.valueOf(blank).repeat(Math.max(0, LONGEST_PARAMETER - value.length()));
        if (on) {
            s.put(FIELD_X, row, places, t.ground(), t.ink());
        } else {
            s.put(FIELD_X, row, places, t.bright());
        }
        s.put(ABOUT_X, row, words(about), t.dim());
    }

    private void devices(final TextScreen s, final HouseMachine m) {
        final Tube t = TUBE.get();
        final List<FirmwareStatePayload.Entry> all = m.devices();
        s.put(LABEL_X, 21, words(HouseTexts.OC_DEVICES), t.bright());
        final int from = from(m);
        for (int i = 0; i < Math.min(MOST_LISTED, all.size() - from); i++) {
            final FirmwareStatePayload.Entry e = all.get(from + i);
            final boolean on = from + i == at;
            s.put(LABEL_X - 2, LIST_ROW + i, on ? ">" : " ", t.bright());
            s.put(LABEL_X, LIST_ROW + i, addressOf(m, e), t.key());
            s.put(12, LIST_ROW + i, words(e.kind() == FirmwareStatePayload.KIND_DISK ? HouseTexts.OC_DISK
                    : e.kind() == FirmwareStatePayload.KIND_MEDIA ? HouseTexts.OC_DRIVE : HouseTexts.OC_LINE), t.ink());
            s.put(19, LIST_ROW + i, cut(HouseMachine.device(e).toUpperCase(Locale.ROOT), 26), t.ink());
            s.put(47, LIST_ROW + i, cut(HouseMachine.holds(e).toUpperCase(Locale.ROOT), COLUMNS - 48),
                    e.bootable() ? t.ink() : t.dim());
        }
        final int more = all.size() - from - MOST_LISTED;
        if (more > 0) {
            s.put(70, 21, words(HouseTexts.OC_MORE.with(more)), t.dim());
        }
    }

    /* The first device the list shows, so the one the arrows are on is always in it. */
    private int from(final HouseMachine m) {
        return Math.clamp(at - MOST_LISTED + 1, 0, Math.max(0, m.devices().size() - MOST_LISTED));
    }

    private static String addressOf(final HouseMachine m, final FirmwareStatePayload.Entry e) {
        final int where = switch (e.kind()) {
            case FirmwareStatePayload.KIND_DISK -> DISKS_AT + (int) e.ref();
            case FirmwareStatePayload.KIND_MEDIA -> DRIVES_AT + Math.max(0, m.drives().indexOf(e));
            default -> LINE_AT;
        };
        return String.format(Locale.ROOT, "%04X", where);
    }

    /** What the panel is filled in with, in the order Tab goes through it. */
    private enum Field {
        ADDRESS, TYPE, PARAMETER, AUTOMATIC;

        Field next() {
            return switch (this) {
                case ADDRESS -> TYPE;
                case TYPE -> PARAMETER;
                case PARAMETER -> AUTOMATIC;
                case AUTOMATIC -> ADDRESS;
            };
        }
    }

    /** One of the function keys along the foot. */
    private record Key(String name, TextKey does, int column, int key) {
    }

    /**
     * The tube's colours: its near black, its green, what stands out, the keys' and the addresses' blue, what is
     * wrong, the rules, and what matters less.
     */
    private record Tube(int ground, int ink, int bright, int key, int bad, int rule, int dim) {
    }
}
