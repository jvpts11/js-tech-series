/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.resources.ResourceLocation;

/**
 * What a maker's firmware decides of a machine (computers/docs/design/operating-systems.md): whose it is, and, on a
 * Quince chip, which systems it starts.
 */
final class FirmwareRules {

    /* The Server edition is a line of its own, which no desktop system is newer than. */
    private static final ResourceLocation SERVER_EDITION =
            ResourceLocation.fromNamespaceAndPath("jsc", "quince_os_x_server");

    private FirmwareRules() {
    }

    /** Whose firmware {@code machine} carries; a PC's for one whose parts make no computer. */
    static FirmwareHouse houseOf(final IOsHost machine) {
        final ComputerBuild build = machine.currentBuild();
        return build == null ? FirmwareHouse.PC : FirmwareHouse.of(machine.quinceStart(),
                build.motherboard().formFactor(), machine.processorIsa(), machine.madeByImb(),
                build.motherboard().era());
    }

    /** Whether the firmware of {@code machine} starts {@code os}, as strictly as it is set to. */
    static boolean starts(final IOsHost machine, final OsDef os) {
        return machine.firmwareHouse() != FirmwareHouse.QUINCE_CHIP
                || machine.firmwareSettings().security().starts(os.platform() == Platform.QUINCE, newest(machine, os));
    }

    /* Whether Quince makes no newer system for this machine than {@code os}. */
    private static boolean newest(final IOsHost machine, final OsDef os) {
        if (SERVER_EDITION.equals(os.id())) {
            return true;
        }
        final Era said = machine.installedEra();
        final Era era = said == null ? HardwareEra.STANDARD : said;
        for (final OsDef other : OsRegistry.oses()) {
            if (other.platform() == Platform.QUINCE && other.familyRank() > os.familyRank()
                    && OsGating.canInstall(other.platform(), other.minEra(), era) && machine.runsSystem(other)) {
                return false;
            }
        }
        return true;
    }
}
