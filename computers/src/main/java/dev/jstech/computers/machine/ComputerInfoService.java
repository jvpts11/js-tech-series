/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.MachineMemory;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.boot.BootController;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliFiles;
import dev.jstech.computers.registry.HardwareRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A machine as what runs on it can read it: what it is called, what it is built from, what it runs and what it holds.
 *
 * <p>Everything is a picture taken when it is asked for, not a live view, so whoever asks holds what it was told and
 * asks again when it wants to know again.
 */
public final class ComputerInfoService {

    /** A machine's processors taken as one: every core, the fastest clock among them, and the era of the first. */
    public record Cpu(int mhz, int cores, String era, String isa) {
    }

    /** The system a machine has installed, with empty text for each part when it has none. */
    public record Os(String id, String name) {
    }

    /** One of a machine's drives, measured in megabytes. */
    public record Disk(String mount, long usedMb, long capacityMb) {
    }

    /** One of the programs a machine is running, as its Task Manager lists it. */
    public record Running(int id, String name, String state, long heldBytes) {
    }

    /** The graphics card programs compute on: its name, its cores, and the way in its maker gives. */
    public record Card(String name, int cores, String api) {

        static final Card NONE = new Card("", 0, "");
    }

    private final IOsHost machine;
    /** The same machine as a block: a computer, or the rack of a server, which answers for that server. */
    private final BlockEntity block;

    /* Envya's cards are reached its own way, everybody else's by the one the other houses agreed on. */
    private static final String ENVYA = "Envya ";
    private static final String ESPRESSO = "Espresso 14.2";
    private static final String OPEN_COMPUTE = "OpenCompute 3.0";
    /** The machine's drives as its shell sees them, which is how they are measured. */
    private final ICliFiles drives;

    ComputerInfoService(final BlockEntity block, final IOsHost machine, final ICliFiles drives) {
        this.machine = machine;
        this.block = block;
        this.drives = drives;
    }

    /** What the machine is called: the name its owner gave it, or what kind of machine it is. */
    public String name() {
        final String given = this.machine.customName();
        return given.isEmpty() ? this.block.getBlockState().getBlock().getName().getString() : given;
    }

    /** The processors the machine is built with; nothing counted when it has no build. */
    public Cpu cpu() {
        final ComputerBuild build = this.machine.currentBuild();
        int cores = 0;
        int mhz = 0;
        String era = "";
        String isa = "";
        if (build != null && !build.cpus().isEmpty()) {
            for (final CpuSpec one : build.cpus()) {
                cores += one.cores();
                mhz = Math.max(mhz, one.freqMhz());
            }
            era = build.cpus().getFirst().era().path();
            // The id rather than the name, so a program comparing it against a listing's .arch compares like to like.
            isa = build.cpus().getFirst().isa().id();
        }
        return new Cpu(mhz, cores, era, isa);
    }

    /**
     * The card its programs compute on, {@link Card#NONE} for a machine with none that does: what it is called, how
     * many cores it has, and what its maker calls the way a program reaches them.
     */
    public Card card() {
        final GpuSpec card = CardComputing.cardOf(this.machine.currentBuild());
        if (card == null) {
            return Card.NONE;
        }
        for (final ItemStack stack : this.machine.hardwareStacks()) {
            if (card.equals(HardwareRegistry.gpu(stack))) {
                final String name = stack.getItem().getDefaultInstance().getHoverName().getString();
                return new Card(name, card.cores(), name.startsWith(ENVYA) ? ESPRESSO : OPEN_COMPUTE);
            }
        }
        return new Card("", card.cores(), OPEN_COMPUTE);
    }

    /** The system the machine has installed. */
    public Os os() {
        final OsDef installed = this.machine.installedOs();
        return installed == null ? new Os("", "") : new Os(installed.id().toString(), installed.displayName());
    }

    /** How much memory the machine has in all. */
    public int ramMb() {
        return MachineMemory.totalMb(this.machine);
    }

    /** How much of the machine's memory nothing holds. */
    public int freeRamMb() {
        return this.machine.ramLedger().freeMb();
    }

    /** Whether the machine is switched on. */
    public boolean online() {
        return this.machine.isRunning();
    }

    /** Whether the machine has somewhere to put a window: a system that boots to a desktop. */
    public boolean hasDesktop() {
        return BootController.targetForComputer(this.block) == BootController.BootTarget.FULL_DESKTOP;
    }

    /** Whether the machine boots to its terminal alone, which is where it draws a program's windows, in text. */
    public boolean textMode() {
        return BootController.targetForComputer(this.block) == BootController.BootTarget.TERMINAL_ONLY;
    }

    /** The machine's drives, each measured the way the shell measures it. */
    public List<Disk> disks() {
        final List<Disk> all = new ArrayList<>();
        for (final ICliComputer.MountInfo mount : this.drives.mounts()) {
            // In megabytes, as the drive's file system counts them, not in the items its weight is kept in.
            all.add(new Disk(String.valueOf(mount.drive()), Math.max(0L, mount.capacityMb() - mount.freeMb()),
                    mount.capacityMb()));
        }
        return all;
    }

    /** The programs installed on the machine. */
    public List<String> programs() {
        final ComputerConsoleState console = this.machine.console();
        return console == null ? List.of() : List.copyOf(console.installed());
    }

    /** The programs the machine is running. */
    public List<Running> running() {
        final MachinePrograms programs = this.machine.programs();
        if (programs == null) {
            return List.of();
        }
        final List<Running> all = new ArrayList<>();
        for (final ProgramView one : programs.view()) {
            all.add(new Running(one.id(), one.name(), one.state(), one.heldBytes()));
        }
        return all;
    }
}
