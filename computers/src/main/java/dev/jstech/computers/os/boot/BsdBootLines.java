/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.computers.os.Branding;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What a FreeBSD machine reads out on its way up and on its way down.
 *
 * <p>It reads nothing like a Linux, and that is the point of giving it lines of its own. Its kernel stamps no
 * times and marks nothing: it names the machine plainly, a line to a part, and its disks are {@code ada0} and
 * not {@code sda}. Then the startup scripts say "Starting" and the name of each thing, with a full stop and no
 * word on how it went, because on this system a service that did not start says so and one that did says no
 * more. It stops the same way in reverse, and ends on the sentence that system has always ended on.
 *
 * <p>Every line is about this machine: the processor it has, the memory, the disks that are in it, a network
 * only when a cable reaches one, the Mirror only when one answers, a display manager only when a desktop is
 * installed.
 */
final class BsdBootLines {

    private BsdBootLines() {
    }

    /** What the kernel itself prints as it comes up: itself, the processor, the memory, each disk, and its root. */
    static List<String> kernel(final IOsHost machine, final OsDef system) {
        final Era era = machine.installedEra() != null ? machine.installedEra() : HardwareEra.STANDARD;
        final String arch = KernelNames.architecture(Platform.FREEBSD, machine.processorBits());
        final List<String> out = new ArrayList<>();
        out.add(Branding.systemCopyright(system.displayName(), era));
        out.add("FreeBSD " + KernelNames.FREEBSD_RELEASE + " GENERIC " + arch);
        out.add("CPU: " + BootLines.cpuName(machine));
        out.add("real memory  = " + machine.ramTotalMb() + " MB");
        int drive = 0;
        for (int slot = 0; slot < machine.diskSlots(); slot++) {
            final ItemStack disk = machine.diskInSlot(slot);
            if (DriveVolumes.isDisk(disk)) {
                out.add(Installers.adaLabel(drive++) + ": <" + disk.getHoverName().getString() + ">");
            }
        }
        // The root is the pool's dataset on a ZFS install, as Auto (ZFS) makes it, and the partition on UFS.
        out.add(DiskPartitions.fileSystemOf(machine.systemDisk()) == FileSystemType.ZFS
                ? "Trying to mount root from zfs:zroot/ROOT/default []..."
                : "Trying to mount root from ufs:/dev/ada0p2 [rw]...");
        return out;
    }

    /** The kernel naming the machine, then the startup scripts bringing the system up. */
    static BootSequence up(final IOsHost machine, final OsDef system, @Nullable final ServerLevel level) {
        // The loader's, the kernel's and the startup scripts' lines are logs, which are data in every language.
        final BootSequence.Builder out = new BootSequence.Builder()
                .title(Text.literal("Loading kernel..."))
                .subtitle(Text.literal("Booting..."));
        for (final String line : kernel(machine, system)) {
            out.line(Text.literal(line));
        }
        out.line(Text.literal("Setting hostname: " + Installers.hostName(machine) + "."));
        if (machine.networkAttached()) {
            out.line(Text.literal("Starting Network: lo0 em0."));
        }
        final String mirror = level == null ? "" : Installers.mirrorHost(machine, level);
        if (!mirror.isEmpty()) {
            out.line(Text.literal("pkg: repository Mirror found on " + mirror + "."));
        }
        out.line(Text.literal("Starting devd."));
        out.line(Text.literal("Starting syslogd."));
        if (machine.console() != null && machine.console().settings().cronEnabled()) {
            out.line(Text.literal("Starting cron."));
        }
        if (machine.console() != null && machine.console().settings().remoteAllowed()) {
            out.line(Text.literal("Starting sshd."));
        }
        final String desktop = BootLines.desktopOf(machine);
        if (!desktop.isEmpty()) {
            out.line(Text.literal("Starting " + desktop + " display manager."));
        }
        return out.build();
    }

    /**
     * The same machine stopping: the desktop, the network, the scripts, then the disks, and the last sentence.
     *
     * @param restarting the machine is coming straight back up, which this system says in one word
     */
    static BootSequence down(final IOsHost machine, final boolean restarting) {
        final BootSequence.Builder out = new BootSequence.Builder().title(Text.EMPTY).subtitle(Text.EMPTY);
        final String desktop = BootLines.desktopOf(machine);
        if (!desktop.isEmpty()) {
            out.line(Text.literal("Stopping " + desktop + " display manager."));
        }
        if (machine.console() != null && machine.console().settings().cronEnabled()) {
            out.line(Text.literal("Stopping cron."));
        }
        if (machine.console() != null && machine.console().settings().remoteAllowed()) {
            out.line(Text.literal("Stopping sshd."));
        }
        out.line(Text.literal("Stopping syslogd."));
        out.line(Text.literal("Stopping devd."));
        if (machine.networkAttached()) {
            out.line(Text.literal("Stopping Network: em0."));
        }
        out.line(Text.literal("Writing entropy file: ."));
        out.line(Text.literal("Terminated"));
        out.line(Text.literal("Syncing disks, vnodes remaining... 0 0 done"));
        out.line(Text.literal("All buffers synced."));
        out.line(Text.literal(restarting ? "Rebooting..." : "The operating system has halted."));
        return out.build();
    }
}
