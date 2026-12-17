/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.os.Branding;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.item.ItemStack;

/**
 * What a NetBSD machine reads out on its way up and on its way down (computers/docs/design/operating-systems.md).
 *
 * <p>Its kernel names itself, its build and the port it was built for (amd64, macppc, sparc64, evbarm and the rest:
 * the one system that runs on every instruction set of the mod), the memory, the processor and each disk, {@code wd} on
 * IDE and {@code sd} on SCSI and SATA, then its root on FFS. Then rc checks the root, starts the network and the
 * daemons switched on, prints the date and the console's login.
 */
final class NetBsdBootLines {

    private NetBsdBootLines() {
    }

    /** What the kernel itself prints as it comes up, up to where it mounts its root. */
    static List<String> kernel(final IOsHost machine, final OsDef system) {
        final Era era = machine.installedEra() != null ? machine.installedEra() : HardwareEra.LEGACY;
        final String port = KernelNames.architecture(Platform.NETBSD, machine.processorBits(), machine.processorIsa());
        final List<String> out = new ArrayList<>();
        out.add(Branding.systemCopyright(system.displayName(), era) + ".  All rights reserved.");
        out.add("NetBSD " + KernelNames.NETBSD_RELEASE + " (" + KernelNames.NETBSD_KERNEL_CONFIG + ") #0");
        out.add("        mkrepro@mkrepro.flagstaff.org:/usr/src/sys/arch/" + port + "/compile/GENERIC");
        out.add("total memory = " + machine.ramTotalMb() + " MB");
        out.add("avail memory = " + machine.ramTotalMb() * 95 / 100 + " MB");
        out.add("cpu0 at mainbus0: " + BootLines.cpuName(machine));
        int ide = 0;
        int scsi = 0;
        for (int slot = 0; slot < machine.diskSlots(); slot++) {
            final ItemStack disk = machine.diskInSlot(slot);
            if (!DriveVolumes.isDisk(disk) || !(HardwareRegistry.disk(disk) instanceof DiskSpec spec)) {
                continue;
            }
            final boolean onIde = Installers.ideDisk(spec.era());
            final String name = onIde ? "wd" + ide++ : "sd" + scsi++;
            out.add(name + " at " + (onIde ? "atabus0 drive " + (ide - 1) : "scsibus0 target " + (scsi - 1) + " lun 0")
                    + ": <" + disk.getHoverName().getString() + ">");
            out.add(name + ": " + spec.capacityMb() + " MB, " + spec.capacityMb() * 2_048L + " sectors");
        }
        if (machine.networkAttached()) {
            out.add("wm0 at pci0 dev 3 function 0: Ethernet address 52:54:00:12:34:56");
        }
        out.add("boot device: " + rootDisk(machine));
        out.add("root on " + rootDisk(machine) + "a dumps on " + rootDisk(machine) + "b");
        out.add("root file system type: ffs");
        return out;
    }

    /** The kernel naming the machine, then rc bringing the system up. */
    static BootSequence up(final IOsHost machine, final OsDef system) {
        final BootSequence.Builder out = new BootSequence.Builder().title(Text.EMPTY).subtitle(Text.EMPTY);
        for (final String line : kernel(machine, system)) {
            out.line(Text.literal(line));
        }
        final String root = rootDisk(machine);
        out.line(Text.literal("Starting root file system check:"));
        out.line(Text.literal("/dev/r" + root + "a: file system is clean; not checking"));
        out.line(Text.literal("Setting tty flags."));
        out.line(Text.literal("Setting sysctl variables:"));
        if (machine.networkAttached()) {
            out.line(Text.literal("Starting network."));
        }
        out.line(Text.literal("Hostname: " + Installers.hostName(machine)));
        out.line(Text.literal("Starting syslogd."));
        if (machine.console() != null && machine.console().settings().remoteAllowed()) {
            out.line(Text.literal("Starting sshd."));
        }
        if (machine.console() != null && machine.console().settings().cronEnabled()) {
            out.line(Text.literal("Starting cron."));
        }
        out.line(Text.literal(ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern(
                "EEE MMM d HH:mm:ss 'UTC' yyyy", Locale.ENGLISH))));
        out.line(Text.EMPTY);
        out.line(Text.literal("NetBSD/" + KernelNames.architecture(Platform.NETBSD, machine.processorBits(),
                machine.processorIsa()) + " (" + Installers.hostName(machine) + ") (" + KernelNames.terminal(
                Platform.NETBSD) + ")"));
        out.line(Text.EMPTY);
        out.line(Text.literal("login:"));
        return out.build();
    }

    /**
     * The machine stopping: the daemons, the disks synced, and the last line.
     *
     * @param restarting the machine is coming straight back up
     */
    static BootSequence down(final boolean restarting) {
        final BootSequence.Builder out = new BootSequence.Builder().title(Text.EMPTY).subtitle(Text.EMPTY);
        out.line(Text.literal("Stopping cron."));
        out.line(Text.literal("Stopping syslogd."));
        out.line(Text.literal("syncing disks... done"));
        if (restarting) {
            out.line(Text.literal("rebooting..."));
        } else {
            out.line(Text.literal("The operating system has halted."));
            out.line(Text.literal("Please press any key to reboot."));
        }
        return out.build();
    }

    /* The first disk the kernel finds, which holds the root: wd0 on IDE, sd0 on SCSI and SATA. */
    private static String rootDisk(final IOsHost machine) {
        for (int slot = 0; slot < machine.diskSlots(); slot++) {
            final ItemStack disk = machine.diskInSlot(slot);
            if (DriveVolumes.isDisk(disk) && HardwareRegistry.disk(disk) instanceof DiskSpec spec) {
                return Installers.ideDisk(spec.era()) ? "wd0" : "sd0";
            }
        }
        return "wd0";
    }
}
