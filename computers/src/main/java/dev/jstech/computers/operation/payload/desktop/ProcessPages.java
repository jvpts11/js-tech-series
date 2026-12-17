/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.computers.registry.HardwareRegistry;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

/**
 * A page of a machine's processes for its task manager, with the machine's totals: worked out when asked, which is
 * when a task manager is open.
 */
final class ProcessPages {

    /* The kind of disk each tier of storage is, by what pegs it. */
    private static final Map<StorageTier, ProcessFigures.DiskKind> KINDS = new EnumMap<>(Map.of(StorageTier.HDD,
            ProcessFigures.DiskKind.HDD, StorageTier.SSD, ProcessFigures.DiskKind.SSD, StorageTier.NVME,
            ProcessFigures.DiskKind.NVME));
    private static final int PERMILLE = 1_000;

    private ProcessPages() {
    }

    /** The page of {@code machine}'s processes from {@code offset}, asking about {@code askPid} when it is not 0. */
    static ProcessTablePayload page(final IOsHost machine, final IHostAddress at, final long now, final int offset,
                                    final int askPid) {
        final List<LiveProcess> all = ProcessTable.of(machine, now);
        final int from = Math.max(0, Math.min(offset, all.size()));
        final List<LiveProcess> rows = all.subList(from, Math.min(all.size(), from + ProcessTablePayload.PAGE));
        return new ProcessTablePayload(at, from, all.size(), totals(machine, all), askPid, new ArrayList<>(rows));
    }

    /* The machine's totals: the processes' shares, its memory, its system disk's busyness, its traffic. */
    private static ProcessTablePayload.Totals totals(final IOsHost machine, final List<LiveProcess> all) {
        int cpu = 0;
        int net = 0;
        int gpu = 0;
        final List<Integer> disk = new ArrayList<>();
        for (final LiveProcess process : all) {
            cpu += process.cpuPermille();
            net += process.netKbps();
            gpu += process.gpuPermille();
            disk.add(process.diskKbps());
        }
        final int totalMb = Math.max(1, machine.ramLedger().promisableMb());
        final int mem = (int) Math.min(PERMILLE, (long) machine.ramLedger().usedMb() * PERMILLE / totalMb);
        final ProcessFigures.DiskKind kind = kindOf(machine.systemDisk());
        final int busy = ProcessFigures.diskBusy(kind, disk);
        return new ProcessTablePayload.Totals(Math.min(PERMILLE, cpu), mem, busy, net, Math.min(PERMILLE, gpu),
                ProcessFigures.responseHundredthsMs(kind, busy));
    }

    private static ProcessFigures.DiskKind kindOf(final ItemStack disk) {
        final DiskSpec spec = disk == null ? null : HardwareRegistry.disk(disk);
        return spec == null ? ProcessFigures.DiskKind.SSD : KINDS.getOrDefault(spec.tier(),
                ProcessFigures.DiskKind.SSD);
    }
}
