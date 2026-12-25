/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.audio.SystemSound;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.os.install.SetupJob;
import dev.jstech.computers.os.media.IDriveFront;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.program.ComputerConsoleState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/**
 * What a machine does with the drives of a front of its, a small computer's own or a Mainframe's I/O Module: which of
 * them it is working now, and the sound its system makes as a device comes or goes.
 */
public final class FrontMachine {

    private FrontMachine() {
    }

    /**
     * Which bays' parts {@code machine} is working now, one bit a bay: a drive whose disc it installs from, a hot-swap
     * bay whose disk it runs on.
     */
    public static int working(final AbstractComputerBlockEntity machine, final IDriveFront front) {
        int bits = 0;
        for (int bay = 0; bay < IDriveFront.BAYS; bay++) {
            final boolean works = front.kind(bay) == BayDriveSpec.Kind.HOT_SWAP
                    ? worksDisk(machine, front.held(bay)) : readsFrom(machine, front, bay);
            bits |= works ? 1 << bay : 0;
        }
        return bits;
    }

    /** A device plugged in or pulled out, which the machine's system says with its own sound when it is up. */
    public static void deviceMoved(final AbstractComputerBlockEntity machine, final ServerLevel level,
                                   final boolean in) {
        if (machine.isRunning() && machine.bootedDesktopId() != null) {
            machine.systemSound(level, in ? SystemSound.DEVICE_CONNECT : SystemSound.DEVICE_DISCONNECT);
        }
    }

    /* Whether the machine is working this very disk: its disk lamp is lit, and its system runs from it. */
    private static boolean worksDisk(final AbstractComputerBlockEntity machine, final ItemStack disk) {
        return !disk.isEmpty() && machine.diskBusy() && machine.systemDisk() == disk;
    }

    /*
     * Whether the machine is installing something from the disc in the drive in this bay: a system, whose copy names
     * this very drive, or a program, whose setup is for the one this disc carries. Switched off halfway it reads
     * nothing, though its install waits for it: its disc can be taken out.
     */
    private static boolean readsFrom(final AbstractComputerBlockEntity machine, final IDriveFront front,
                                     final int bay) {
        final ItemStack disc = front.readable(bay);
        if (!(disc.getItem() instanceof MediaItem) || !machine.isRunning()) {
            return false;
        }
        final OsInstallJob job = machine.installing();
        if (job != null && job.reads(front.volume(bay))) {
            return true;
        }
        final ComputerConsoleState console = machine.console();
        final SetupJob setup = console == null ? null : console.setup();
        final ResourceLocation program = MediaItem.payload(disc);
        return setup != null && !setup.removing() && program != null && program.toString().equals(setup.programId());
    }
}
