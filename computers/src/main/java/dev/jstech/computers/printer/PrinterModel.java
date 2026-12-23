/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.printer;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * The printer of each era. A printer is generic, it prints whatever a program sends it; what changes from one era to
 * the next is the machine: how it puts ink on paper (a dot matrix head, an inkjet's bands, a laser's toner), the sheet
 * it turns out (the fanfold with its tractor holes, or a plain sheet), and how long a page takes, which is the length
 * of the sound it makes while one comes out.
 *
 * <p>One another mod brings stands beside this mod's own, which are the constants here, under a name with its mod's id.
 * Pure (no Minecraft imports), so what each printer does can be tested without the game.
 */
@TextHolder
@ApiStatus.Experimental
public final class PrinterModel implements IStableName {

    private final String serializedName;
    private final Era era;
    private final Sheet sheet;
    private final Ink ink;
    private final int pageTicks;
    private final String queueName;
    private final String icon;
    private final TextKey displayName;

    /* Every one, by the name documents and queues keep it under; before the constants, which join it. */
    private static final Map<String, PrinterModel> BY_NAME = new LinkedHashMap<>();
    /* This mod's own, by era, which its printer blocks are. */
    private static final List<PrinterModel> OWN = new ArrayList<>();

    private static final TextKey FX_80 = TextKey.of("jsc.printer.model.epsilon_fx_80", "Epsilon FX-80");
    private static final TextKey DESKJOT = TextKey.of("jsc.printer.model.pakard_deskjot_940", "Pakard DeskJot 940");
    private static final TextKey FOTOSMART = TextKey.of("jsc.printer.model.pakard_fotosmart_c4280",
            "Pakard FotoSmart C4280");
    private static final TextKey LASERJOT = TextKey.of("jsc.printer.model.pakard_laserjot_1102",
            "Pakard LaserJot 1102");
    private static final TextKey ECOTONK = TextKey.of("jsc.printer.model.epsilon_ecotonk_et_2720",
            "Epsilon EcoTonk ET-2720");
    private static final TextKey ECOTONK_5880 = TextKey.of("jsc.printer.model.epsilon_ecotonk_et_5880",
            "Epsilon EcoTonk ET-5880");

    /** The dot matrix of the eighties, on its stand, the fanfold paper on the shelf under it. */
    public static final PrinterModel EPSILON_FX_80 = own(new PrinterModel("epsilon_fx_80", HardwareEra.VINTAGE,
            Sheet.FANFOLD, Ink.DOT_MATRIX, 144, "epsilon", "printer_dotmatrix", FX_80));
    /** The colour inkjet of the turn of the century. */
    public static final PrinterModel PAKARD_DESKJOT_940 = own(new PrinterModel("pakard_deskjot_940",
            HardwareEra.LEGACY, Sheet.PLAIN, Ink.INKJET_COARSE, 120, "deskjot", "printer_inkjet", DESKJOT));
    /** The all-in-one of the late two-thousands: a finer inkjet under a scanner lid. */
    public static final PrinterModel PAKARD_FOTOSMART_C4280 = own(new PrinterModel("pakard_fotosmart_c4280",
            HardwareEra.TRANSITION, Sheet.PLAIN, Ink.INKJET_FINE, 100, "fotosmart", "printer_aio", FOTOSMART));
    /** The small mono laser of the twenty-tens. */
    public static final PrinterModel PAKARD_LASERJOT_1102 = own(new PrinterModel("pakard_laserjot_1102",
            HardwareEra.STANDARD, Sheet.PLAIN, Ink.LASER, 70, "laserjot", "printer_laser", LASERJOT));
    /** The ink tank printer of today, its four inks in windows at its side. */
    public static final PrinterModel EPSILON_ECOTONK_ET_2720 = own(new PrinterModel("epsilon_ecotonk_et_2720",
            HardwareEra.ADVANCED, Sheet.PLAIN, Ink.CLEAN, 110, "ecotonk", "printer_inktank", ECOTONK));
    /** The office's ink tank printer that the Exa still buys, the same inks behind a darker front. */
    public static final PrinterModel EPSILON_ECOTONK_ET_5880 = own(new PrinterModel("epsilon_ecotonk_et_5880",
            HardwareEra.EXA, Sheet.PLAIN, Ink.CLEAN, 110, "ecotonk5880", "printer_inktank", ECOTONK_5880));

    private static final TextKey A_LINE = TextKey.of("jsc.printer.pace.line", "a line at a time");
    private static final TextKey A_BAND = TextKey.of("jsc.printer.pace.band", "a band at a time");
    private static final TextKey A_PAGE = TextKey.of("jsc.printer.pace.page", "a page at a time");
    private static final TextKey MONO = TextKey.of("jsc.printer.mono", "Mono");
    private static final TextKey COLOR = TextKey.of("jsc.printer.color", "Color");
    private static final TextKey PRINTS_MONO = TextKey.of("jsc.printer.prints_mono", "Prints in black and white");
    private static final TextKey PRINTS_COLOR = TextKey.of("jsc.printer.prints_color", "Prints in color");

    private PrinterModel(final String serializedName, final Era era, final Sheet sheet, final Ink ink,
                         final int pageTicks, final String queueName, final String icon,
                         final TextKey displayName) {
        this.displayName = displayName;
        this.serializedName = serializedName;
        this.era = era;
        this.sheet = sheet;
        this.ink = ink;
        this.pageTicks = pageTicks;
        this.queueName = queueName;
        this.icon = icon;
    }

    /** The printer of {@code era}; an era after the Exa has the Exa's until it has its own. */
    public static PrinterModel of(final Era era) {
        PrinterModel found = EPSILON_FX_80;
        for (final PrinterModel model : OWN) {
            if (model.era.isAtMost(era)) {
                found = model;
            }
        }
        return found;
    }

    /** The printer a name stands for, or null for a name no printer declares. */
    @Nullable
    public static PrinterModel find(@Nullable final String name) {
        return name == null ? null : BY_NAME.get(name);
    }

    /** This mod's own printers, the oldest first. */
    public static List<PrinterModel> own() {
        return List.copyOf(OWN);
    }

    /**
     * A printer another mod brings, declared as its block is made.
     *
     * @throws IllegalStateException when one of the same name is declared already
     */
    public static PrinterModel brought(final String name, final Era era, final Sheet sheet, final Ink ink,
                                       final int pageTicks, final String queueName, final TextKey displayName) {
        return declare(new PrinterModel(name, era, sheet, ink, Math.max(1, pageTicks), queueName, of(era).icon,
                displayName));
    }

    @Override
    public String serializedName() {
        return serializedName;
    }

    public Era era() {
        return era;
    }

    /** The paper it turns out. */
    public Sheet sheet() {
        return sheet;
    }

    /** How it puts a picture on paper. */
    public Ink ink() {
        return ink;
    }

    /** Ticks one page takes to come out, the length of the sound the printer makes for it. */
    public int pageTicks() {
        return pageTicks;
    }

    /** The name its queue goes by in {@code lp} and {@code lpstat}: the request ids are this, a dash and a number. */
    public String queueName() {
        return queueName;
    }

    /** The device icon the systems show it with. */
    public String icon() {
        return icon;
    }

    /** The name it was sold under. */
    public TextKey displayName() {
        return displayName;
    }

    /** Whether it prints in color: the inkjets and the ink tank do; the dot matrix and the laser print in black. */
    public boolean color() {
        return ink != Ink.DOT_MATRIX && ink != Ink.LASER;
    }

    /** Mono or Color, the one word a print dialog has room for beside the printer's name. */
    public TextKey colorWord() {
        return color() ? COLOR : MONO;
    }

    /** Whether it prints in black and white or in color, as its tooltip says. */
    public TextKey printsIn() {
        return color() ? PRINTS_COLOR : PRINTS_MONO;
    }

    /** How the page comes out, as the printer's window says under the page count. */
    public TextKey pace() {
        return switch (ink) {
            case DOT_MATRIX -> A_LINE;
            case LASER -> A_PAGE;
            case INKJET_COARSE, INKJET_FINE, CLEAN -> A_BAND;
        };
    }

    private static PrinterModel own(final PrinterModel model) {
        OWN.add(model);
        return declare(model);
    }

    private static PrinterModel declare(final PrinterModel model) {
        if (BY_NAME.putIfAbsent(model.serializedName, model) != null) {
            throw new IllegalStateException("the printer " + model.serializedName + " is declared twice");
        }
        return model;
    }

    /** The paper a printer turns out. */
    public enum Sheet {
        /** Continuous paper with green bars and the tractor holes down both sides. */
        FANFOLD,
        /** A plain office sheet. */
        PLAIN
    }

    /** How a printer puts a picture on paper. */
    public enum Ink {
        /** Black dots from a nine-pin head, one pass of the head every eight rows. */
        DOT_MATRIX,
        /** Cyan, magenta, yellow and black dots, coarse, the head's passes showing as bands. */
        INKJET_COARSE,
        /** The same inks, finer, with no bands. */
        INKJET_FINE,
        /** Toner in a grey halftone. */
        LASER,
        /** The picture as it is. */
        CLEAN
    }
}
