/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.peripheral;

import dev.jstech.core.connect.Connection;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.resources.ResourceLocation;

/**
 * The peripheral line: the short cables between a machine and its own screens, speakers and devices, one cable for
 * each era (serial and parallel on the Vintage, then USB with the video cable of its day). Each era's cable is a
 * generation of the line, so a port takes its own era's cable and every earlier one, as a newer machine still takes an
 * older plug. A device asks for the newest generation, which takes every era's cable, so an old drive or screen still
 * works on a newer machine with that machine's own cable.
 *
 * <p>How far a run reaches grows with the era: eight cables on the Vintage, then twelve, fourteen, sixteen and twenty.
 * The numbers are first estimates.
 */
@TextHolder
public final class PeripheralLine {

    /** What the line is for, in the sentence a cable of it says on its tooltip. */
    public static final TextKey JOB = TextKey.of("jscore.cable.line.peripheral",
            "Peripheral line: joins a computer to its own screens, speakers and devices");
    /* How many cables a run of each era's cable reaches. */
    private static final EraTable<Integer> RANGE = EraTable.ofFive(8, 12, 14, 16, 20).from(HardwareEra.EXA, 24);

    private PeripheralLine() {
    }

    /** The line's id, as cables and ports name it. */
    public static ResourceLocation id() {
        return Ids.LINE;
    }

    /**
     * What the peripheral cable of {@code era} offers the face it touches, and what a port of that era takes: its
     * generation is its era's place among the series' seven, or that of the series' era an add-on's era comes after.
     */
    public static Connection of(final Era era) {
        return new Connection(id(), HardwareEra.seriesLevel(era));
    }

    /** Whether {@code line} is the peripheral line. */
    public static boolean is(final ResourceLocation line) {
        return id().equals(line);
    }

    /** How many cables a run of the peripheral cable of {@code era} reaches. */
    public static int range(final Era era) {
        return RANGE.get(era);
    }

    /* The id, made the first time it is asked for: the line's reaches are read where the game's types are not. */
    private static final class Ids {
        private static final ResourceLocation LINE = ResourceLocation.fromNamespaceAndPath("jscore", "peripheral");
    }}
