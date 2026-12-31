/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.operation.payload.neural.CardReports;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.LinuxDisks;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** What nixos-generate-config finds a machine to be made of. */
public final class NixHardware {

    private static final String FAT = "vfat";

    private NixHardware() {
    }

    /** The machine as it runs, with the file systems it is on. */
    public static NixWriter.Hardware of(final IOsHost host) {
        final List<NixWriter.Mounted> mounts = new ArrayList<>();
        for (final DiskReport.Disk disk : DiskTools.report(host, null).disks()) {
            for (final DiskReport.Part part : disk.parts()) {
                final String device = "/dev/" + LinuxDisks.partition(disk.linux(), part.number());
                if (part.mounted() && part.system().startsWith("NixOS")) {
                    mounts.addFirst(new NixWriter.Mounted("/", device, part.fs()));
                } else if (part.role() == PartitionRole.EFI && mounts.stream().noneMatch(one -> one.type().equals(FAT))) {
                    mounts.add(new NixWriter.Mounted("/boot", device, FAT));
                }
            }
        }
        return with(host, mounts);
    }

    /** The same machine, with those file systems, as one being installed has them. */
    public static NixWriter.Hardware with(final IOsHost host, final List<NixWriter.Mounted> mounts) {
        final Set<String> early = new LinkedHashSet<>();
        for (final DiskReport.Disk disk : DiskTools.report(host, null).disks()) {
            early.addAll(disk.linux().startsWith("nvme") ? List.of("nvme") : List.of("ahci", "sd_mod"));
        }
        final Era era = host.installedEra() == null ? HardwareEra.STANDARD : host.installedEra();
        early.add(era.isAtLeast(HardwareEra.STANDARD) ? "xhci_pci" : "ehci_pci");
        final List<String> modules = new ArrayList<>();
        if (era.isAtLeast(HardwareEra.STANDARD)) {
            modules.add("kvm");
        }
        if (CardReports.hasCard(host)) {
            modules.add("envya");
        }
        return new NixWriter.Hardware(List.copyOf(early), modules, KernelNames.architecture(Platform.LINUX,
                host.processorBits(), host.processorIsa()) + "-linux", mounts);
    }
}
