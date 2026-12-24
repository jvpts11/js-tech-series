/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.internet.HostIdentities;
import dev.jstech.computers.machine.ComputerEvents;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.registry.ComputingComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The console a computer keeps: its history, where its shell sits, what is installed on it and what is
 * building. It rides on the system disk rather than on the machine, so pulling the drive takes the
 * software with it and putting it in another computer brings it along; a machine with no system on any
 * disk keeps it itself.
 */
final class DiskConsole {

    private final AbstractComputerBlockEntity machine;
    private final ComputerConsoleState console = new ComputerConsoleState();
    /*
     * The disk stack the console was read from, or null when nothing has been read yet. Identity, not
     * equality: a different stack object means a different physical drive, while writing to the same drive
     * (installing a system, adding a program) keeps the same object and must NOT discard what is held in
     * memory, because doing that resurrected a cleared live-install session from the older disk copy.
     */
    @Nullable
    private ItemStack disk;
    /*
     * The partition of that disk that was open when the console was read: the system the console is. Opening another
     * partition changes the same stack in place, so the stack alone does not say the console is still this disk's.
     */
    private int openAtRead;

    /* What the console is under in the machine's own save, when no disk has it. */
    private static final String CONSOLE = "Console";

    DiskConsole(final AbstractComputerBlockEntity machine) {
        this.machine = machine;
        // A hostname, guest or zone changed is its network's to know, for the index of its computers.
        this.console.watchIdentity(() -> HostIdentities.changed(machine.networkUuid()));
        this.console.watchPrograms((program, installed) -> ComputerEvents.program(machine, program, installed));
    }

    /**
     * The console as it stands, read off the current system disk whenever the drive has changed, or the partition
     * open on it has: two systems on one disk each keep a console of their own.
     */
    ComputerConsoleState state() {
        final ItemStack current = this.machine.systemDisk();
        if (this.disk != current || openOf(current) != this.openAtRead) {
            readFrom(current);
        }
        return this.console;
    }

    /**
     * Writes the console back onto the disk it came from.
     *
     * <p>Back onto THAT drive, not onto whatever is the system disk now: if a drive has just been swapped,
     * this console belongs to the old one and must not be copied onto the new. Nor onto another partition of it
     * opened since: that console is the other system's, and writing this over it lost what that system had installed.
     * Whoever opens another partition writes this one back first.
     */
    void flush() {
        if (this.disk == null || this.disk.isEmpty() || openOf(this.disk) != this.openAtRead) {
            return;
        }
        final CompoundTag tag = new CompoundTag();
        this.console.save(tag);
        this.disk.set(ComputingComponents.DISK_CONSOLE.get(), tag);
    }

    /**
     * Writes the console down with the machine while no disk in it carries a system for it to ride on. A machine is at
     * its busiest then: a system being installed by hand onto a blank disk is all in its console until the restart that
     * ends it, and went with the world when it closed.
     */
    void saveWithoutDisk(final CompoundTag tag) {
        if (this.disk == null || !this.disk.isEmpty() || !this.machine.systemDisk().isEmpty()) {
            return;
        }
        final CompoundTag kept = new CompoundTag();
        this.console.save(kept);
        tag.put(CONSOLE, kept);
    }

    /**
     * Takes back the console written down with the machine: the one of a machine with no system on any disk, and the
     * one of a world saved before the software moved onto the disk, which lands there at the next flush.
     */
    void loadWithoutDisk(final CompoundTag tag) {
        if (!tag.contains(CONSOLE)) {
            return;
        }
        this.console.load(tag.getCompound(CONSOLE));
        this.disk = this.machine.systemDisk();
        this.openAtRead = openOf(this.disk);
    }

    /**
     * Reads the console off that disk, replacing whatever the previous drive left in memory. A disk with
     * nothing on it, fresh or freshly formatted, yields an empty console, which is what a clean install
     * must see.
     */
    private void readFrom(final ItemStack disk) {
        this.disk = disk; // set first: nothing below may recurse back into state()
        this.openAtRead = openOf(disk);
        this.console.clear();
        final CompoundTag saved = disk.isEmpty() ? null : disk.get(ComputingComponents.DISK_CONSOLE.get());
        if (saved != null) {
            this.console.load(saved);
        }
        /*
         * One name for the machine and its system. The machine's own wins, and a disk that comes from another
         * machine, or was sold with a system on it, names a machine that has none yet. Written onto the console
         * only: it reaches the disk with the next flush, as everything else on the console does.
         */
        final String machineName = this.machine.customName();
        if (!machineName.isEmpty()) {
            this.console.setComputerName(machineName);
        } else if (!this.console.computerName().isEmpty()) {
            this.machine.setCustomName(this.console.computerName());
        }
    }

    /* The partition open on {@code disk}: 0 for a disk no table was written on, which is one partition over it all. */
    private static int openOf(final ItemStack disk) {
        return disk.isEmpty() || !DiskPartitions.written(disk) ? 0 : DiskPartitions.table(disk).open();
    }
}
