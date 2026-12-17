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
import dev.jstech.computers.os.SolarixFamily;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * What a Solarix machine reads out on its way up and on its way down (computers/docs/design/operating-systems.md).
 *
 * <p>Its kernel names itself as SolOS with its release and patch level, the memory, the processor and each disk by
 * its controller, target and slice ({@code c0t0d0s0}), then mounts its root: UFS up to Solarix 9, a ZFS pool from
 * Solarix 10, which brought ZFS. Then the services come up, the line "The system is ready." and the console login.
 */
final class SolarixBootLines {

    private SolarixBootLines() {
    }

    /** What the kernel itself prints as it comes up, up to where it mounts its root. */
    static List<String> kernel(final IOsHost machine, final OsDef system) {
        final Era era = machine.installedEra() != null ? machine.installedEra() : HardwareEra.LEGACY;
        final String id = system.id().getPath();
        final List<String> out = new ArrayList<>();
        out.add(KernelNames.SOLARIX_KERNEL + " Release " + KernelNames.release(Platform.SOLARIX, id) + " Version "
                + KernelNames.version(Platform.SOLARIX, id) + " " + machine.processorBits() + "-bit");
        out.add(Branding.systemCopyright(system.displayName(), era) + "  All rights reserved.");
        out.add("cpu0: " + BootLines.cpuName(machine));
        final long ramKb = machine.ramTotalMb() * 1_024L;
        out.add("mem = " + ramKb + "K (0x" + Long.toHexString(ramKb * 1_024L) + ")");
        out.add("avail mem = " + ramKb * 1_024L * 94 / 100);
        int target = 0;
        for (int slot = 0; slot < machine.diskSlots(); slot++) {
            final ItemStack disk = machine.diskInSlot(slot);
            if (!DriveVolumes.isDisk(disk) || !(HardwareRegistry.disk(disk) instanceof DiskSpec spec)) {
                continue;
            }
            out.add("sd" + target + " at glm0: target " + target + " lun 0");
            out.add("sd" + target + " is /pci@1f,4000/scsi@3/sd@" + target + ",0  <" + disk.getHoverName().getString()
                    + " cyl " + spec.capacityMb() / 8 + " alt 2 hd 16 sec 128>");
            target++;
        }
        if (machine.networkAttached()) {
            out.add("hme0: Link up - 100 Mbps, full duplex");
        }
        out.add(zfsRoot(system) ? "root on rpool/ROOT/solarix fstype zfs"
                : "root on /pci@1f,4000/scsi@3/disk@0,0:a fstype ufs");
        return out;
    }

    /** The kernel naming the machine, then the services coming up and the console's login. */
    static BootSequence up(final IOsHost machine, final OsDef system) {
        // The kernel's and the services' lines are logs, which are data in every language.
        final BootSequence.Builder out = new BootSequence.Builder().title(Text.EMPTY).subtitle(Text.EMPTY);
        for (final String line : kernel(machine, system)) {
            out.line(Text.literal(line));
        }
        out.line(Text.literal("Hostname: " + Installers.hostName(machine)));
        if (zfsRoot(system)) {
            out.line(Text.literal("Reading ZFS config: done."));
            out.line(Text.literal("Mounting ZFS filesystems: (5/5)"));
        } else {
            out.line(Text.literal("The system is coming up.  Please wait."));
            out.line(Text.literal("checking ufs filesystems"));
            out.line(Text.literal("/dev/rdsk/c0t0d0s7: is clean."));
            out.line(Text.literal("starting rpc services: rpcbind done."));
        }
        if (machine.networkAttached()) {
            out.line(Text.literal("Setting netmask of hme0 to 255.255.255.0"));
        }
        out.line(Text.literal("syslog service starting."));
        if (!BootLines.desktopOf(machine).isEmpty()) {
            out.line(Text.literal("Starting desktop login on display :0..."));
        }
        out.line(Text.literal("The system is ready."));
        out.line(Text.EMPTY);
        out.line(Text.literal(Installers.hostName(machine) + " console login:"));
        return out.build();
    }

    /**
     * The machine stopping: the run level changed, the services stopped, the file systems synced, and the firmware's
     * own last word.
     *
     * @param restarting the machine is coming straight back up
     */
    static BootSequence down(final boolean restarting) {
        final BootSequence.Builder out = new BootSequence.Builder().title(Text.EMPTY).subtitle(Text.EMPTY);
        out.line(Text.literal("Changing to init state " + (restarting ? 6 : 0) + " - please wait"));
        out.line(Text.literal("Print services stopped."));
        out.line(Text.literal("syslogd: going down on signal 15"));
        out.line(Text.literal("The system is down."));
        out.line(Text.literal("syncing file systems... done"));
        out.line(Text.literal(restarting ? "rebooting..." : "Program terminated"));
        return out.build();
    }

    /* Whether this Solarix keeps its root on ZFS: Solarix 10 and after. */
    private static boolean zfsRoot(final OsDef system) {
        return SolarixFamily.zfsRoot(system.familyRank());
    }
}
