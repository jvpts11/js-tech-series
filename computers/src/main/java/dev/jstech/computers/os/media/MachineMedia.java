/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.media;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.CaseFront;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.fs.SystemTree;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Every drive a machine reads removable media in, in the one order the machine letters and lists them: the drives on
 * its own front first, each bay's optical drive and then each port holding a stick, and then the readers linked to it
 * by cable in the order of their positions, each Dock Station's docked disks right after its own port, top tray first.
 * A reader or a bay's drive is a drive whether or not anything is in it; a dock's tray or a port is one only while it
 * holds something.
 *
 * <p>This is the one place that looks for a machine's media. The drive letters, This PC, the explorers, the firmware,
 * the installers, the Crafting Manager, the Pattern Studio and the live media all ask it, so they agree on what a
 * machine has and in what order. Like the drives themselves, the answer is good for one operation: a disc can be
 * swapped or a cable cut between any two.
 */
public final class MachineMedia {

    private final List<IMediaDrive> drives;
    private final boolean complete;

    private MachineMedia(final List<IMediaDrive> drives, final boolean complete) {
        this.drives = drives;
        this.complete = complete;
    }

    /** The drives that machine has as they are now. */
    public static MachineMedia of(final IOsHost machine, final Level level) {
        final List<Long> endpoints = new ArrayList<>(machine.enabledEndpoints());
        Collections.sort(endpoints);
        final List<IMediaDrive> drives = new ArrayList<>();
        if (machine instanceof AbstractSmallComputerBlockEntity computer) {
            front(computer, drives);
        }
        if (machine instanceof AbstractModularCabinetBlockEntity cabinet) {
            for (final IoModuleBlockEntity module : cabinet.modules().of(IoModuleBlockEntity.class)) {
                modules(module, drives);
            }
        }
        boolean complete = true;
        for (final long endpoint : endpoints) {
            final BlockPos pos = BlockPos.of(endpoint);
            if (!level.isLoaded(pos)) {
                complete = false;
                continue;
            }
            if (!(level.getBlockEntity(pos) instanceof MediaReaderBlockEntity reader)) {
                continue;
            }
            drives.add(new IMediaDrive.Reader(reader));
            if (reader instanceof DockStationBlockEntity dock) {
                for (int bay = 0; bay < DockStationBlockEntity.BAYS; bay++) {
                    if (!dock.disk(bay).isEmpty()) {
                        drives.add(new IMediaDrive.Docked(dock, bay));
                    }
                }
            }
        }
        // Without its driver a kind of drive is not there for the system: the USB ones, or the optical ones.
        final boolean usb = !machine.lacks(SystemTree.Role.USB);
        final boolean optical = !machine.lacks(SystemTree.Role.CDROM);
        if (!usb || !optical) {
            drives.removeIf(drive -> !usb && usbDrive(drive.type()) || !optical && opticalDrive(drive.type()));
        }
        return new MachineMedia(List.copyOf(drives), complete);
    }

    /* Whether a drive of {@code type} is reached over USB, which the USB driver gives the system. */
    private static boolean usbDrive(final MediaDriveType type) {
        return type == MediaDriveType.DOCK_STATION || type == MediaDriveType.USB_PORT;
    }

    /* Whether a drive of {@code type} reads discs, which the optical drive's driver gives the system. */
    private static boolean opticalDrive(final MediaDriveType type) {
        return type == MediaDriveType.CD_DRIVE || type == MediaDriveType.DVD_DRIVE
                || type == MediaDriveType.BLU_RAY_DRIVE;
    }

    /** Every drive, in the machine's order. */
    public List<IMediaDrive> drives() {
        return drives;
    }

    /**
     * Whether every device linked to the machine could be looked at. One in a part of the world that is not loaded is
     * not seen at all, so a medium missing from these drives may still be in it.
     */
    public boolean complete() {
        return complete;
    }

    /** The drive at that volume, or null when the machine has none there. */
    @Nullable
    public IMediaDrive find(final MediaVolume volume) {
        for (final IMediaDrive drive : drives) {
            if (drive.volume().equals(volume)) {
                return drive;
            }
        }
        return null;
    }

    /** The first drive holding a medium of that kind that names what it installs, or null when none does. */
    @Nullable
    public IMediaDrive installing(final MediaKind kind) {
        for (final IMediaDrive drive : drives) {
            if (drive.installs(kind)) {
                return drive;
            }
        }
        return null;
    }

    /*
     * The drives on the computer's own front, before any on a cable, as a machine finds what is built into it first:
     * the optical drive in each bay, empty or not, top bay first, then each port while a stick is in it.
     */
    private static void front(final AbstractSmallComputerBlockEntity computer, final List<IMediaDrive> drives) {
        final CaseFront front = computer.front();
        for (int bay = 0; bay < front.bays(); bay++) {
            final BayDriveSpec.Kind kind = front.kind(bay);
            if (kind != null && kind.reads() != null) {
                drives.add(new IMediaDrive.OnFront(computer, bay));
            }
        }
        for (int port = 0; port < front.ports(); port++) {
            if (!front.stick(port).isEmpty()) {
                drives.add(new IMediaDrive.OnFront(computer, CaseFront.portSlot(port)));
            }
        }
    }

    /* A Mainframe's I/O Module, after its own front would be: its optical drives, then each port with a stick in it. */
    private static void modules(final IoModuleBlockEntity module, final List<IMediaDrive> drives) {
        for (int bay = 0; bay < IoModuleBlockEntity.BAYS; bay++) {
            final BayDriveSpec.Kind kind = module.kind(bay);
            if (kind != null && kind.reads() != null) {
                drives.add(new IMediaDrive.OnModule(module, bay));
            }
        }
        for (int port = 0; port < module.ports(); port++) {
            if (!module.stick(port).isEmpty()) {
                drives.add(new IMediaDrive.OnModule(module, IDriveFront.portSlot(port)));
            }
        }
    }
}
