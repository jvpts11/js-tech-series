/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.HouseBoards;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Set;

/**
 * Whose firmware a machine carries (computers/docs/design/operating-systems.md): a PC's, which its era decides
 * ({@link FirmwareKind}), or the one its maker wrote for it, which no PC ever had: Sun's OpenBoot, Pakard's boot console
 * on the Hyperdome and its EFI Boot Manager on every other Itanic, IMB's operator console and the Hardware Management
 * Console after it on the Mainframes, and Quince's own in each of its generations.
 *
 * <p>Free of Minecraft types, as the firmware kinds are.
 */
public enum FirmwareHouse implements IStableId {
    /** A PC's firmware, of its board's era. */
    PC(0, false, false),
    /** Sun's {@code ok} prompt. */
    OPENBOOT(1, true, true),
    /** The Hyperdome's boot console, a menu of commands over the list of its cells. */
    PAKARD_CONSOLE(2, true, true),
    /** The EFI Boot Manager of Pakard's other machines. */
    PAKARD_EFI(3, true, true),
    /** The operator's console the first of IMB's Mainframes are loaded from. */
    IMB_CONSOLE(4, true, true),
    /** The Hardware Management Console of IMB's later ones. */
    IMB_HMC(5, true, true),
    /** The Russet 128K's ROM, which has no setup at all: with nothing to start from it asks for a disk. */
    QUINCE_ROM(6, false, false),
    /** Open Firmware, the Legacy Quinces'. */
    QUINCE_OPEN_FIRMWARE(7, true, false),
    /** The Startup Manager of the Transition's and the Standard's. */
    QUINCE_EFI(8, true, false),
    /** The Quince chip's recovery, with how strictly it starts. */
    QUINCE_CHIP(9, true, false);

    private static final StableIds<FirmwareHouse> IDS = StableIds.of(FirmwareHouse.class);
    private static final Set<String> SPARC = Set.of(Isas.SPARC_V7.id(), Isas.SPARC_V8.id(), Isas.SPARC_V9.id());

    private final int id;
    private final boolean setup;
    private final boolean standsAtSetup;

    FirmwareHouse(final int id, final boolean setup, final boolean standsAtSetup) {
        this.id = id;
        this.setup = setup;
        this.standsAtSetup = standsAtSetup;
    }

    @Override
    public int id() {
        return id;
    }

    /** Whether it has a setup of its own, which a machine can also be told to stop at every time it starts. */
    public boolean hasSetup() {
        return setup;
    }

    /** Whether a machine that found nothing to start stands at its setup, rather than at a picture that says so. */
    public boolean standsAtSetup() {
        return standsAtSetup;
    }

    /** Whether the machine is not a PC, so its firmware is its maker's. */
    public boolean own() {
        return this != PC;
    }

    /**
     * Whose firmware a machine carries.
     *
     * @param quince how it starts when it is one of Quince's
     * @param board  the form of its board
     * @param isa    the id of its processor's instruction set
     * @param imb    whether its cabinet is one of the Mainframes IMB makes
     * @param era    its age
     */
    public static FirmwareHouse of(final QuinceStart quince, final FormFactor board, final String isa,
                                   final boolean imb, final Era era) {
        if (quince != QuinceStart.NONE) {
            return switch (quince) {
                case OPEN_FIRMWARE -> QUINCE_OPEN_FIRMWARE;
                case EFI -> QUINCE_EFI;
                case CHIP -> QUINCE_CHIP;
                default -> QUINCE_ROM;
            };
        }
        if (SPARC.contains(isa)) {
            return OPENBOOT;
        }
        if (Isas.IA_64.id().equals(isa)) {
            return board.equals(HouseBoards.PAKARD_HYPERDOME) || board.equals(HouseBoards.PAKARD_HYPERDOME_2)
                    ? PAKARD_CONSOLE : PAKARD_EFI;
        }
        if (imb) {
            return era.isAtMost(HardwareEra.TRANSITION) ? IMB_CONSOLE : IMB_HMC;
        }
        return PC;
    }

    /** The house that declares {@code id}; an id none declares reads as a PC's. */
    public static FirmwareHouse byId(final int id) {
        return IDS.byId(id, PC);
    }
}
