/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.neural.ServedModel;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.computers.os.work.MachineActivity;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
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
    private static final long BITS_PER_BYTE = 8L;
    /* The engine every process that does not draw works on. */
    private static final String COMPUTE = "Compute";
    /* How many windows' pictures a card takes in a second, and the video it decodes: first estimates. */
    private static final long WINDOWS_COPIED_A_SECOND = 8L;
    private static final long DECODED_KB_A_SECOND = 8L * 1_024L;

    private ProcessPages() {
    }

    /** The page of {@code machine}'s processes from {@code offset}, asking about {@code askPid} when it is not 0. */
    static ProcessTablePayload page(final IOsHost machine, final IHostAddress at, final long now, final int offset,
                                    final int askPid) {
        final List<LiveProcess> all = ProcessTable.withPrograms(machine, now);
        final int from = Math.max(0, Math.min(offset, all.size()));
        final List<LiveProcess> rows = all.subList(from, Math.min(all.size(), from + ProcessTablePayload.PAGE));
        return new ProcessTablePayload(at, from, all.size(), totals(machine, all), processors(machine, now), askPid,
                new ArrayList<>(rows));
    }

    /* Its processors, each performance core of two threads counted twice, and how long the machine has been up. */
    private static ProcessTablePayload.Processors processors(final IOsHost machine, final long now) {
        final ComputerBuild build = machine.currentBuild();
        int cores = 0;
        int threads = 0;
        int tops = 0;
        if (build != null) {
            for (final CpuSpec cpu : build.cpus()) {
                tops += cpu.npuTops();
                // The efficiency cores stand beside the ones the chip counts, a thread to each.
                final int beside = cpu.design().efficiencyCores();
                cores += cpu.cores() + beside;
                threads += cpu.cores() * (cpu.design().smt() ? 2 : 1) + beside;
            }
        }
        // The neural processor answers along with the cards, whichever of them holds the model.
        final int npu = tops == 0 ? 0 : ServedModel.on(machine).stream().mapToInt(ServedModel::loadPercent).max()
                .orElse(0);
        return new ProcessTablePayload.Processors(WelcomePayloads.cpuText(machine),
                Math.max(1, machine.installedCpus()),
                Math.max(machine.cpuCores(), cores), Math.max(machine.cpuCores(), threads), machine.upTicks(now),
                tops, npu);
    }

    /* The machine's totals: the processes' shares, its memory, its system disk's busyness, its traffic. */
    private static ProcessTablePayload.Totals totals(final IOsHost machine, final List<LiveProcess> all) {
        int cpu = 0;
        long net = 0L;
        long disk = 0L;
        int drawing = 0;
        int compute = 0;
        for (final LiveProcess process : all) {
            cpu += process.cpuPermille();
            net += process.netKbps();
            disk += process.diskKbps();
            if (COMPUTE.equals(process.engine())) {
                compute += process.gpuPermille();
            } else {
                drawing += process.gpuPermille();
            }
        }
        final MachineActivity.Moved moved = MachineActivity.lastSecond(machine);
        final int totalMb = Math.max(1, machine.ramLedger().promisableMb());
        final int mem = (int) Math.min(PERMILLE, (long) machine.ramLedger().usedMb() * PERMILLE / totalMb);
        final ProcessFigures.DiskKind kind = kindOf(machine.systemDisk());
        final int busy = Math.max(moved.storedShare(),
                ProcessFigures.diskBusy(kind, List.of(whole(disk))));
        final Era era = machine.displayEra() == null ? HardwareEra.STANDARD : machine.displayEra();
        final ProcessTablePayload.Engines engines = new ProcessTablePayload.Engines(Math.min(PERMILLE, drawing),
                Math.min(PERMILLE, compute),
                shareOf(moved.copied(), VramLedger.windowKb(era, false) * WINDOWS_COPIED_A_SECOND),
                shareOf(moved.decoded(), DECODED_KB_A_SECOND));
        // The chip is as busy as the busiest of its engines, as each works beside the others.
        final int gpu = Math.max(Math.max(engines.drawing(), engines.compute()),
                Math.max(engines.copy(), engines.decode()));
        return new ProcessTablePayload.Totals(Math.min(PERMILLE, cpu), mem, busy, whole(net), gpu,
                ProcessFigures.responseHundredthsMs(kind, busy), traffic(moved, disk, net), engines);
    }

    /*
     * What the machine moved each way: what was counted as it was done, and what its processes move of their own, which
     * is mostly read and mostly comes in.
     */
    private static ProcessTablePayload.Traffic traffic(final MachineActivity.Moved moved, final long disk,
                                                       final long net) {
        final long ownDisk = Math.max(0L, disk - moved.read() - moved.written());
        final long ownLine = Math.max(0L, net - (moved.sent() + moved.received()) * BITS_PER_BYTE);
        return new ProcessTablePayload.Traffic(whole(moved.read() + ownDisk - ownDisk / 3L),
                whole(moved.written() + ownDisk / 3L), whole(moved.sent() * BITS_PER_BYTE + ownLine / 4L),
                whole(moved.received() * BITS_PER_BYTE + ownLine - ownLine / 4L), moved.storedShare());
    }

    private static int shareOf(final long done, final long most) {
        return done <= 0L || most <= 0L ? 0 : (int) Math.clamp(done * PERMILLE / most, 1L, (long) PERMILLE);
    }

    private static int whole(final long amount) {
        return (int) Math.clamp(amount, 0L, (long) Integer.MAX_VALUE);
    }

    private static ProcessFigures.DiskKind kindOf(final ItemStack disk) {
        final DiskSpec spec = disk == null ? null : HardwareRegistry.disk(disk);
        return spec == null ? ProcessFigures.DiskKind.SSD : KINDS.getOrDefault(spec.tier(),
                ProcessFigures.DiskKind.SSD);
    }
}
