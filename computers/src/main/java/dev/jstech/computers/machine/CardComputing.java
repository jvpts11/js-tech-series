/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.jetbrains.annotations.Nullable;

/**
 * What a machine's graphics card is worth to the programs that compute on it (computers/docs/design/sigma.md). Cards
 * draw from the first, but only from the Transition on do their cores run a program's own lines. A card has thousands
 * of cores, each far simpler than a processor's, so it is worth several times its machine's processors to work that
 * is the same over many cells, and nothing at all to the rest.
 */
public final class CardComputing {

    /* How many of a card's cores do the work of one of a processor's: a first estimate, to tune in play. */
    private static final long CORES_FOR_ONE = 32L;

    private CardComputing() {
    }

    /** The card a machine's programs compute on, the one worth most to them; null where none of its cards can. */
    @Nullable
    public static GpuSpec cardOf(@Nullable final ComputerBuild build) {
        GpuSpec best = null;
        if (build != null) {
            for (final GpuSpec card : build.gpus()) {
                if (computes(card) && (best == null || megahertz(card) > megahertz(best))) {
                    best = card;
                }
            }
        }
        return best;
    }

    /** Whether a card's cores run a program's own lines. */
    public static boolean computes(final GpuSpec card) {
        return HardwareEra.seriesIndex(card.era()) >= HardwareEra.seriesIndex(HardwareEra.TRANSITION);
    }

    /**
     * What the card is worth in a tick, in instructions, for a machine whose heat leaves it {@code clock} of its
     * pace; 0 for a machine with none that computes.
     */
    public static int worth(@Nullable final ComputerBuild build, final double clock) {
        final GpuSpec card = cardOf(build);
        return card == null ? 0 : MachinePrograms.creditsFor((long) (megahertz(card) * clock / CORES_FOR_ONE));
    }

    private static long megahertz(final GpuSpec card) {
        return (long) card.cores() * card.clockMhz();
    }
}
