/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.jetbrains.annotations.Nullable;

/**
 * How much more memory the same program holds on a machine of a later era: software grows with the machines it is
 * written for, and what was a light tool on a machine of one age is a heavy one on the next.
 *
 * <p>A program declares what it holds on a machine of the Legacy era. On every other era that doubles: a sixteenth on
 * the Vintage, then twice on the Transition, four times on the Standard, eight on the Advanced, sixteen on the Exa and
 * thirty-two on the Singularity (computers/docs/design/eras.md). Programs grow more slowly than the machines, whose
 * memory grows thirty-two times from the Legacy to the Standard alone, so a later machine holds more of them: a tool a
 * system ships holds 64 MB on Frames 10.
 */
public final class EraMemory {

    /** The era a program's declared memory is written for. */
    public static final Era DECLARED_FOR = HardwareEra.LEGACY;

    /** The factors are counted in sixteenths, which is how the Vintage's sixteenth stays a whole number. */
    private static final int SIXTEENTHS_PER_ONE = 16;
    private static final EraTable<Integer> SIXTEENTHS = EraTable.of(1)
            .from(HardwareEra.LEGACY, 16)
            .from(HardwareEra.TRANSITION, 32)
            .from(HardwareEra.STANDARD, 64)
            .from(HardwareEra.ADVANCED, 128)
            .from(HardwareEra.EXA, 256)
            .from(HardwareEra.SINGULARITY, 512);

    private EraMemory() {
    }

    /**
     * What a program declaring {@code legacyMb} holds on a machine of {@code era}, never less than a megabyte for one
     * that holds anything; a machine whose era is not known is taken for a Legacy one.
     */
    public static int scaled(final int legacyMb, @Nullable final Era era) {
        if (legacyMb <= 0) {
            return 0;
        }
        final long mb = (long) legacyMb * sixteenths(era == null ? DECLARED_FOR : era) / SIXTEENTHS_PER_ONE;
        return (int) Math.max(1L, Math.min(Integer.MAX_VALUE, mb));
    }

    /** How many times what it holds on a Legacy machine a program holds on a machine of {@code era}, in sixteenths. */
    public static int sixteenths(final Era era) {
        return SIXTEENTHS.get(era);
    }
}
