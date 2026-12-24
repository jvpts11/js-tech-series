/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import java.util.Map;

/**
 * The matrix factor of a graphics or compute chip, what its AI power is its power times
 * (computers/docs/design/ai.md): it goes by chip, not by design, as the GTX 1650 is a Turing with no tensor cores.
 * 0 for the designs with no general compute, where the AI stays on the processor; 1 for compute on the shaders; 3 for
 * the consumer matrix units; 5 for the GV100's first tensor cores; 12 for the datacenter tensor cores at full rate. A
 * chip of a later design says its own, as its card declares it.
 */
public final class MatrixFactors {

    /* What each design's chips give unless their chip says otherwise. */
    private static final Map<Microarchitecture, Integer> BY_DESIGN = Map.ofEntries(
            Map.entry(Microarchitectures.TESLA, 1), Map.entry(Microarchitectures.TERASCALE, 1),
            Map.entry(Microarchitectures.TERASCALE_2, 1), Map.entry(Microarchitectures.FERMI, 1),
            Map.entry(Microarchitectures.KEPLER, 1), Map.entry(Microarchitectures.GCN, 1),
            Map.entry(Microarchitectures.MAXWELL, 1), Map.entry(Microarchitectures.PASCAL, 1),
            Map.entry(Microarchitectures.RDNA, 1), Map.entry(Microarchitectures.RDNA_2, 1),
            Map.entry(Microarchitectures.TURING, 3), Map.entry(Microarchitectures.AMPERE, 3),
            Map.entry(Microarchitectures.ADA, 3), Map.entry(Microarchitectures.BLACKWELL, 3),
            Map.entry(Microarchitectures.RDNA_3, 3), Map.entry(Microarchitectures.RDNA_4, 3),
            Map.entry(Microarchitectures.ALCHEMIST, 3), Map.entry(Microarchitectures.BATTLEMAGE, 3),
            Map.entry(Microarchitectures.VOLTA, 5), Map.entry(Microarchitectures.HOPPER, 12));
    /* The chips that differ from their design: the Turings with no tensor cores, the datacenter chips. */
    private static final Map<String, Integer> BY_CHIP = Map.of("TU117", 1, "TU116", 1, "GV100", 5, "GA100", 12,
            "GH100", 12);

    private MatrixFactors() {
    }

    /** The factor of {@code chip} of {@code design}; 0 for a design of no general compute or one not known here. */
    public static int of(final Microarchitecture design, final String chip) {
        final Integer own = BY_CHIP.get(chip);
        return own != null ? own : BY_DESIGN.getOrDefault(design, 0);
    }
}
