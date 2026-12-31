/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.function.Supplier;

/**
 * Which face a firmware setup wears: its maker's own, on the machines that never had a PC's, or its age's, a later age
 * than the last named wearing the last.
 */
public final class SetupFaces {

    private static final EraTable<Supplier<ISetupFace>> FACES = EraTable.<Supplier<ISetupFace>>of(VintageFace::new)
            .from(HardwareEra.LEGACY, LegacyFace::new)
            .from(HardwareEra.TRANSITION, TransitionFace::new)
            .from(HardwareEra.STANDARD, StandardFace::new)
            .from(HardwareEra.ADVANCED, AdvancedFace::new)
            .from(HardwareEra.EXA, ExaFace::new);

    private SetupFaces() {
    }

    /** The face of the firmware on a PC's board of {@code era}. */
    public static ISetupFace of(final Era era) {
        return FACES.get(era).get();
    }

    /** The face of the firmware of {@code house}, on a board of {@code era}. */
    public static ISetupFace of(final FirmwareHouse house, final Era era) {
        return switch (house) {
            // The Russet 128K has no setup to show, and never opens one.
            case PC, QUINCE_ROM -> of(era);
            case OPENBOOT -> new OpenBootFace();
            case PAKARD_CONSOLE -> new BootConsoleFace();
            case PAKARD_EFI -> new BootManagerFace();
            case IMB_CONSOLE -> new OperatorConsoleFace();
            case IMB_HMC -> new ManagementConsoleFace();
            case QUINCE_OPEN_FIRMWARE -> new OpenFirmwareFace();
            case QUINCE_EFI -> new StartupManagerFace();
            case QUINCE_CHIP -> new StartupSecurityFace();
        };
    }
}
