/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.guide;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.HouseParts;
import dev.jstech.computers.QuinceItems;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.FirmwareHouseState;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.computers.os.InstallMode;
import dev.jstech.computers.os.StartupSecurity;
import dev.jstech.computers.os.media.MediaDriveType;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

/** The example machines a manual pictures the makers' own firmwares with, each a machine of its maker's. */
final class HouseFirmwareExamples {

    /* What a supply of a Mainframe gives and what an example draws of it, in watts. */
    private static final int SUPPLY = 12_000;
    private static final int DRAWN = 7_300;

    private HouseFirmwareExamples() {
    }

    /** The house an entry names, or null when it names none. */
    @Nullable
    static FirmwareHouse named(final String name) {
        for (final FirmwareHouse house : FirmwareHouse.values()) {
            if (house.hasSetup() && house.name().toLowerCase(Locale.ROOT).equals(name)) {
                return house;
            }
        }
        return null;
    }

    /** What is typed at a prompt for its picture; empty at a firmware that is no prompt. */
    static List<String> typedAt(final FirmwareHouse house) {
        return switch (house) {
            case OPENBOOT -> List.of("probe-scsi", "devalias");
            case PAKARD_CONSOLE -> List.of("sea");
            case QUINCE_OPEN_FIRMWARE -> List.of("printenv");
            default -> List.of();
        };
    }

    static Era eraOf(final FirmwareHouse house) {
        return example(house).era();
    }

    static FirmwareStatePayload stateOf(final FirmwareHouse house) {
        final Example of = example(house);
        final CpuSpec cpu = HardwareRegistry.cpu(new ItemStack(of.cpu().get()));
        final Text processor = FirmwareStatePayload.Machine.several(of.processors(), text(of.cpu()));
        final FirmwareStatePayload.Machine machine = new FirmwareStatePayload.Machine(text(of.computer()), processor,
                cpu == null ? 0 : cpu.cores() * of.processors(), cpu == null ? 0 : cpu.freqMhz(),
                cpu == null ? "" : cpu.isa().name(), cpu == null ? 0 : cpu.isa().bits(), "", text(of.board()),
                of.ramMb(), of.modules(), of.modules(), Text.EMPTY, Text.EMPTY, 1, 1, of.era().text(), 0);
        final int half = of.processors() / 2;
        final List<FirmwareHouseState.Part> parts = house == FirmwareHouse.PAKARD_CONSOLE
                ? List.of(new FirmwareHouseState.Part(half, half, of.ramMb() / 2, of.modules() / 2),
                        new FirmwareHouseState.Part(half, half, of.ramMb() / 2, of.modules() / 2))
                : List.of(new FirmwareHouseState.Part(of.processors(), of.processors(), of.ramMb(), of.modules()));
        return new FirmwareStatePayload(IHostAddress.NOWHERE, EraCodecs.placeOf(of.era()), machine, 0, -1,
                of.entries(), FirmwareStatePayload.RaidInfo.ABSENT,
                new FirmwareStatePayload.Psu(Text.EMPTY, new PsuSpec(SUPPLY, 90, false, 120, 1), PsuCondition.NEW),
                new FirmwareStatePayload.Thermal(46, 3, 3, 0),
                new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_NETWORK, 0L, "", Text.literal("Mirror"),
                        Text.literal("Ethernet"), "", Text.EMPTY, true, -1), null,
                new FirmwareHouseState(house, true, StartupSecurity.FULL, house.name(), false, Text.EMPTY, parts, 3,
                        DRAWN));
    }

    private static Example example(final FirmwareHouse house) {
        return switch (house) {
            case OPENBOOT -> new Example(ComputingModule.SUN_ENTERPRISE_450, HouseParts.CPU_SUN_ULTRASPARK_II_400, 4,
                    HouseParts.SUN_BOARD_PCI, 2_048, 4, HardwareEra.LEGACY, List.of(
                            disk(0, "Solarix 9", HardwareItems.DISK_LINK_IDE_40G),
                            disk(1, "Solarix 9", HardwareItems.DISK_LINK_IDE_40G), disc("Solarix 9")));
            case PAKARD_CONSOLE -> new Example(ComputingModule.HYPERDOME_MAINFRAME,
                    HouseParts.CPU_INTEGRA_ITANIC_2_900, 4, HouseParts.PAKARD_BOARD_SX1000_CELL, 8_192, 8,
                    HardwareEra.LEGACY, List.of(disk(0, "PK-UX 11i", HardwareItems.DISK_LINK_IDE_40G),
                            disk(1, "PK-UX 11i", HardwareItems.DISK_LINK_IDE_40G)));
            case PAKARD_EFI -> new Example(ComputingModule.PAKARD_ZX6000, HouseParts.CPU_INTEGRA_ITANIC_2_1500, 2,
                    HouseParts.PAKARD_BOARD_ZX1, 12_288, 12, HardwareEra.TRANSITION, List.of(
                            disk(0, "PK-UX 11i", drive(StorageTier.HDD, DiskSize.GB_500)),
                            disk(1, "Frames XP 64-Bit", drive(StorageTier.HDD, DiskSize.GB_500)), disc("PK-UX 11i")));
            case IMB_CONSOLE -> new Example(ComputingModule.VINTAGE_MAINFRAME,
                    HardwareItems.CPU_INTEGRA_PENTIX_PRO_200, 4, HardwareItems.MOTHERBOARD_BABYAT_VINTAGE, 64, 4,
                    HardwareEra.VINTAGE, List.of(disk(0, "Debian", HardwareItems.DISK_TRENCH_200M),
                            disk(1, "Slackware", HardwareItems.DISK_TRENCH_200M), disc("Debian")));
            case IMB_HMC -> new Example(ComputingModule.EXA_MAINFRAME, HardwareItems.CPU_VELOCION_AWAYKEN_7_9800X3D, 4,
                    HardwareItems.MOTHERBOARD_ATX_ADVANCED_AM5, 2_097_152, 16, HardwareEra.EXA, List.of(
                            disk(0, "Debian 12", drive(StorageTier.NVME, DiskSize.TB_64)),
                            disk(1, "Solarix 11", drive(StorageTier.NVME, DiskSize.TB_8))));
            case QUINCE_OPEN_FIRMWARE -> new Example(ComputingModule.RUSSET_POWER_G4,
                    QuinceItems.CPU_G4, 1, QuinceItems.BOARD_POWER_G4, 512, 2, HardwareEra.LEGACY,
                    List.of(disk(0, "Quince OS X", HardwareItems.DISK_LINK_IDE_40G), disc("Quince OS X")));
            case QUINCE_CHIP -> new Example(ComputingModule.RUSSET_STUDIO, QuinceItems.CPU_Q1, 1,
                    QuinceItems.BOARD_RUSSET_STUDIO, 65_536, 1, HardwareEra.ADVANCED,
                    List.of(disk(0, "quinceOS", drive(StorageTier.NVME, DiskSize.TB_2))));
            default -> new Example(ComputingModule.QRUSSET_WHITE, HardwareItems.CPU_INTEGRA_CENTRO_2_QUAD_Q6600, 1,
                    QuinceItems.BOARD_QRUSSET_WHITE, 4_096, 2, HardwareEra.TRANSITION, List.of(
                            disk(0, "Quince OS X", drive(StorageTier.HDD, DiskSize.GB_500)),
                            disk(1, "Frames 7", drive(StorageTier.HDD, DiskSize.GB_500)), disc("Quince OS X")));
        };
    }

    private static Supplier<? extends ItemLike> drive(final StorageTier tier, final DiskSize size) {
        return () -> ComputingModule.disk(tier, size);
    }

    private static FirmwareStatePayload.Entry disk(final int slot, final String system,
                                                   final Supplier<? extends ItemLike> device) {
        final DiskSpec spec = HardwareRegistry.disk(new ItemStack(device.get()));
        return new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_DISK, slot, "", Text.literal(system),
                text(device), spec == null ? "" : DiskSpec.sizeLabel(spec.capacityMb()), Text.EMPTY, true, -1);
    }

    private static FirmwareStatePayload.Entry disc(final String system) {
        return new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_MEDIA, 1L, "", Text.literal(system),
                MediaDriveType.CD_DRIVE.driveName(), "", Text.EMPTY, true, InstallMode.GUIDED.id());
    }

    /* A part named as its tooltip names it, in the reader's language. */
    private static Text text(final Supplier<? extends ItemLike> item) {
        return Text.literal(new ItemStack(item.get()).getHoverName().getString());
    }

    /** An example machine: its computer, its processors, its board, its memory and modules, and what it starts from. */
    private record Example(Supplier<? extends ItemLike> computer, Supplier<? extends ItemLike> cpu, int processors,
                           Supplier<? extends ItemLike> board, int ramMb, int modules, Era era,
                           List<FirmwareStatePayload.Entry> entries) {
    }
}
