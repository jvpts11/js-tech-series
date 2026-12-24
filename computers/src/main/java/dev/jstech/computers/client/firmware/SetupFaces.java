/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.function.Supplier;

/** Which face each age's firmware setup wears, a later age than the last named wearing the last. */
public final class SetupFaces {

    private static final EraTable<Supplier<ISetupFace>> FACES = EraTable.<Supplier<ISetupFace>>of(VintageFace::new)
            .from(HardwareEra.LEGACY, LegacyFace::new)
            .from(HardwareEra.TRANSITION, TransitionFace::new)
            .from(HardwareEra.STANDARD, StandardFace::new)
            .from(HardwareEra.ADVANCED, AdvancedFace::new)
            .from(HardwareEra.EXA, ExaFace::new);

    private SetupFaces() {
    }

    /** The face of the firmware on a board of {@code era}. */
    public static ISetupFace of(final Era era) {
        return FACES.get(era).get();
    }
}
