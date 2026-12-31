/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.firmware;

import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.MainframeLayout;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareHouseState;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.StartupSecurity;
import dev.jstech.computers.os.boot.SystemIntegrity;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The server's half of the firmwares no PC ever had (computers/docs/design/operating-systems.md): what each reads of
 * its machine, and what a player at one asks of it. A machine standing at such a firmware has started nothing; told
 * what to start, it goes on from there, as the end of its self-test would.
 */
final class FirmwareHouses {

    private FirmwareHouses() {
    }

    /** What the firmware of {@code machine} reads of it besides what any does. */
    static FirmwareHouseState stateOf(final IOsHost machine) {
        final FirmwareHouse house = machine.firmwareHouse();
        if (!house.own()) {
            return FirmwareHouseState.NONE;
        }
        final boolean failed = machine.haltedAtPost() && !machine.atFirmware();
        final Text complaint = failed ? SystemIntegrity.check(machine).complaint() : Text.EMPTY;
        return new FirmwareHouseState(house, machine.firmwareSettings().autoBoot(),
                machine.firmwareSettings().security(), Installers.hostName(machine), failed, complaint,
                partsOf(machine), machine.diskSlots(),
                machine instanceof AbstractComputerBlockEntity own ? own.partsWatts() : 0, starting(machine));
    }

    /* What the machine was told to start instead of the system it has: the medium chosen at its setup, by name. */
    private static Text starting(final IOsHost machine) {
        final LiveInstallState live = machine.console() == null ? null : machine.console().liveInstall();
        if (machine.installer() != null) {
            return FirmwareTexts.INSTALLER.with(machine.installer().systemName());
        }
        if (live != null) {
            return FirmwareTexts.LIVE.with(live.distro().shown());
        }
        return machine.liveSession() && machine.installedOs() != null
                ? FirmwareTexts.LIVE.with(machine.installedOs().displayName()) : Text.EMPTY;
    }

    /**
     * Does what a player asked of a maker's firmware.
     *
     * @return whether it was one of those, and so is done
     */
    static boolean handle(final FirmwareActionPayload payload, final ServerPlayer player, final ServerLevel level,
                          final IOsHost machine) {
        final FirmwareHouse house = machine.firmwareHouse();
        if (!house.hasSetup()) {
            return false;
        }
        switch (payload.action()) {
            case FirmwareActionPayload.ACTION_START_NOW -> start(payload, player, level, machine, false);
            case FirmwareActionPayload.ACTION_CLEAR_START -> start(payload, player, level, machine, true);
            case FirmwareActionPayload.ACTION_GO_ON -> {
                machine.setPendingInstallSlot(IOsHost.NO_PENDING_INSTALL);
                machine.standAtFirmware();
                machine.bootPastFirmware();
            }
            case FirmwareActionPayload.ACTION_RESET -> {
                machine.setNeedsPost(true);
                MonitorBlock.openPost(player, level, payload.monitorPos(), payload.hostPos());
            }
            case FirmwareActionPayload.ACTION_AUTO_BOOT -> {
                machine.setFirmwareSettings(machine.firmwareSettings().withAutoBoot(payload.ref() != 0L));
                tell(player, level, payload, machine);
            }
            case FirmwareActionPayload.ACTION_SECURITY -> {
                if (house == FirmwareHouse.QUINCE_CHIP) {
                    machine.setFirmwareSettings(machine.firmwareSettings()
                            .withSecurity(StartupSecurity.byId((int) payload.ref())));
                }
                tell(player, level, payload, machine);
            }
            case FirmwareActionPayload.ACTION_LIST -> PacketDistributor.sendToPlayer(player,
                    new FirmwareListingPayload(payload.hostPos(),
                            listing(machine.diskInSlot((int) payload.ref()), payload.osId())));
            default -> {
                return false;
            }
        }
        return true;
    }

    /*
     * Goes on from the firmware into the system on one of the disks. The order the machine keeps is left as it is,
     * but on a server in a rack, which starts from no other disk than the first of its order.
     */
    private static void start(final FirmwareActionPayload payload, final ServerPlayer player, final ServerLevel level,
                              final IOsHost machine, final boolean clear) {
        final int slot = (int) payload.ref();
        if (OsDisks.systemsOn(machine.diskInSlot(slot)).ids().isEmpty()) {
            tell(player, level, payload, machine);
            return;
        }
        if (clear) {
            machine.setNeedsPost(true);
        }
        machine.setPendingInstallSlot(IOsHost.NO_PENDING_INSTALL);
        if (machine instanceof AbstractComputerBlockEntity own) {
            own.setBootOnce(slot, Math.max(0, payload.target()), ResourceLocation.tryParse(payload.osId()));
        } else {
            machine.setBootDiskSlot(slot);
        }
        if (!clear) {
            machine.standAtFirmware();
        }
        machine.bootPastFirmware();
        if (clear) {
            MonitorBlock.openPost(player, level, payload.monitorPos(), payload.hostPos());
        }
    }

    private static void tell(final ServerPlayer player, final ServerLevel level, final FirmwareActionPayload payload,
                             final IOsHost machine) {
        PacketDistributor.sendToPlayer(player,
                FirmwarePayloads.buildFirmwareState(level, machine, payload.hostPos()));
    }

    /* The halves of a Hyperdome, the second only once it can run something; one part for any other machine. */
    private static List<FirmwareHouseState.Part> partsOf(final IOsHost machine) {
        final ComputerBuild build = machine.currentBuild();
        if (build == null) {
            return List.of();
        }
        if (machine instanceof MainframeBlockEntity mainframe && mainframe.partitioned()) {
            return List.of(half(mainframe, 0), half(mainframe, 1));
        }
        return List.of(new FirmwareHouseState.Part(build.cpus().size(), Math.max(build.cpus().size(),
                build.motherboard().cpuSlots()), machine.ramTotalMb(), build.rams().size()));
    }

    private static FirmwareHouseState.Part half(final MainframeBlockEntity mainframe, final int which) {
        final AssemblyGeometry geo = MainframeLayout.geometry();
        final List<Integer> sockets = MainframeLayout.partitionSeats(geo, AssemblyGeometry.SeatKind.CPU, which);
        int processors = 0;
        for (final int seat : sockets) {
            processors += mainframe.getHardware().getStackInSlot(MainframeBlockEntity.CPU_SLOTS_START + seat)
                    .isEmpty() ? 0 : 1;
        }
        long memory = 0L;
        int modules = 0;
        for (final int seat : MainframeLayout.partitionSeats(geo, AssemblyGeometry.SeatKind.RAM, which)) {
            final RamSpec ram = HardwareRegistry.ram(mainframe.getHardware()
                    .getStackInSlot(MainframeBlockEntity.RAM_SLOTS_START + seat));
            if (ram != null) {
                memory += ram.bufferItems() * RamLedger.MB_PER_BUFFER_ITEM;
                modules++;
            }
        }
        return new FirmwareHouseState.Part(processors, sockets.size(), (int) Math.min(Integer.MAX_VALUE, memory),
                modules);
    }

    /* What a folder of a disk holds, its folders first, each named without its path. */
    private static List<FirmwareListingPayload.Line> listing(final ItemStack disk, final String folder) {
        if (disk.isEmpty()) {
            return List.of();
        }
        final List<FirmwareListingPayload.Line> out = new ArrayList<>();
        for (final String dir : DiskFilesystem.listDirs(disk, folder, FilesystemKind.HIERARCHICAL)) {
            out.add(new FirmwareListingPayload.Line(nameOf(dir), true, 0L, 0L));
        }
        for (final DiskFilesystem.FileEntry file : DiskFilesystem.list(disk, folder, FilesystemKind.HIERARCHICAL)) {
            out.add(new FirmwareListingPayload.Line(nameOf(file.path()), false, file.weight(), file.modified()));
        }
        return out;
    }

    private static String nameOf(final String path) {
        return path.substring(path.lastIndexOf('/') + 1);
    }
}
