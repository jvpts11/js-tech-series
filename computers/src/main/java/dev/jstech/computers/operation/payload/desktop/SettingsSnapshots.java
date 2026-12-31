/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.blockentity.SpeakerBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.item.HardwareTooltip;
import dev.jstech.computers.machine.BlazarSites;
import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.monitor.VideoMemory;
import dev.jstech.computers.neural.ServedModel;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.machine.MachineLabels;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.MachineSwap;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.Loaded;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Everything the Settings, System Monitor and Task Manager windows read off a machine at once: the knobs a player
 * can turn, and what the machine is built of and holding right now.
 */
public final class SettingsSnapshots {

    /* The Teracoin miner on the graphics card: how busy it keeps the Compute engine, and the memory it holds. */
    private static final int MINING_COMPUTE_PERCENT = 97;
    private static final int WHOLE_PERCENT = 100;
    private static final long MINER_VRAM_KB = 2_150_000L;
    private static final String MINER_NAME = "Teracoin Miner";

    private SettingsSnapshots() {
    }

    /**
     * The whole snapshot of that machine: the server's answer to a window, and a manual picture's for the example
     * machine it draws, whose windows are filled as a machine's would be.
     */
    public static SettingsSnapshotPayload of(final IOsHost computer, final IHostAddress pos) {
        final ComputerConsoleState console = computer.console();
        final ComputerSettings st = console.settings();
        final ItemStack sysDisk = computer.systemDisk();
        final int netshare = DriveVolumes.publicPermille(sysDisk);
        final int cpuCount = computer.installedCpus();
        final Text cpuLabel = (cpuCount == 1 ? SettingsSnapshotPayload.ONE_CPU : SettingsSnapshotPayload.CPUS)
                .with(cpuCount);
        final String osLabel = MachineLabels.osLabelOf(computer.installedOsId());
        final OsDef os = computer.installedOs();
        final String platform = os == null ? "-" : os.platform().label();
        final List<String> installed = new ArrayList<>(console.installed());
        // A player's package is installed here like any program: its row takes it off, or updates it.
        for (final ComputerConsoleState.Community theirs : console.community()) {
            installed.add(theirs.name());
        }
        final List<SettingsSnapshotPayload.DiskUse> disks = new ArrayList<>();
        for (final ItemStack stack : computer.diskStacks()) {
            final DiskSpec disk = HardwareRegistry.disk(stack);
            if (disk != null) {
                disks.add(new SettingsSnapshotPayload.DiskUse(GameText.of(stack.getHoverName()),
                        disk.capacityMb(), usedMb(stack), stack == sysDisk));
            }
        }
        // The memory ledger: what the system, its desktop, its services and its windows hold right now.
        final RamLedger ledger = computer.ramLedger();
        // And how much of each is in swap, and how fast that leaves it running (computers/docs/design/hardware.md).
        final Map<RamLedger.Entry, RamLedger.Swapped> inSwap = new HashMap<>();
        for (final RamLedger.Swapped swapped : ledger.swapped()) {
            inSwap.put(swapped.entry(), swapped);
        }
        /*
         * What each holds of the processors about the last second: a program what its instructions spent, and the
         * system what is left of the machine's load, the work it does itself (crafts, Operations, moving the network's
         * items), as a real system's own process shows its kernel's work.
         */
        final MachinePrograms programs = computer.programs();
        final double machineLoad = computer instanceof AbstractComputerBlockEntity machine ? machine.shownLoad() : 0.0;
        double programsLoad = 0.0;
        for (final RamLedger.Entry entry : ledger.entries()) {
            if (entry.kind() == RamLedger.Kind.PROCESS && programs != null) {
                programsLoad += programs.cpuShare(entry.id());
            }
        }
        final double systemLoad = Math.max(0.0, machineLoad - programsLoad);
        boolean systemShown = false;
        final List<SettingsSnapshotPayload.RamUse> ramUses = new ArrayList<>();
        for (final RamLedger.Entry entry : ledger.entries()) {
            final RamLedger.Swapped swapped = inSwap.get(entry);
            double share = 0.0;
            if (entry.kind() == RamLedger.Kind.PROCESS && programs != null) {
                share = programs.cpuShare(entry.id());
            } else if (entry.kind() == RamLedger.Kind.SYSTEM && !systemShown) {
                share = systemLoad;
                systemShown = true;
            }
            ramUses.add(new SettingsSnapshotPayload.RamUse(entry.name(), entry.mb(), entry.heldBytes(),
                    entry.kind().serializedName(), entry.id(), swapped == null ? 0 : swapped.inSwapMb(),
                    swapped == null ? 100 : swapped.speedPercent(), (int) Math.round(share * 100.0),
                    siteOf(programs, entry)));
        }
        final List<SettingsSnapshotPayload.ShareRow> shares = new ArrayList<>();
        for (final ComputerSettings.Share share : st.shares()) {
            shares.add(new SettingsSnapshotPayload.ShareRow(share.name(), share.path(), share.writable()));
        }
        return new SettingsSnapshotPayload(pos, console.desktop().wallpaper(), console.computerName(),
                st.accent(), st.clock12h(), DesktopListings.scaleOf(computer, st), st.brightness(),
                String.valueOf(st.defaultSaveDrive()), st.removableAutoOpen(), st.themePreset(),
                st.taskbarCentered(), st.darkMode(),
                netshare, cpuLabel, computer.maxCpuMhz(), isaOf(computer),
                computer.ramTotalMb(), computer.totalVramMb(),
                osLabel, platform, installed, disks, ledger.usedMb(), ramUses, shares, st.remoteAllowed(),
                soundOf(computer, st), gpuOf(computer),
                MachineEffects.of(computer, st), MachineEffects.indexOf(computer), swapOf(computer, ledger),
                ramKindOf(computer), ramUses.size(), ProcessTable.altivec(computer));
    }

    /* What a program's row carries of the Blazar site it serves, opened in the task managers; none for the rest. */
    private static SettingsSnapshotPayload.SiteUse siteOf(@Nullable final MachinePrograms programs,
                                                          final RamLedger.Entry entry) {
        final BlazarSites.Weight site = entry.kind() == RamLedger.Kind.PROCESS && programs != null
                ? BlazarSites.weight(programs, entry.id()) : null;
        return site == null ? SettingsSnapshotPayload.SiteUse.NONE : new SettingsSnapshotPayload.SiteUse(
                site.baseMb(), site.pagesMb(), site.pages(), site.sessionsMb(), site.sessions(),
                (int) Math.round(site.sessionMb() * 10.0), site.capacity(), site.limitMb());
    }

    /* The kind of the machine's memory as its modules' sheets name it ("DDR3"); empty for one with no build. */
    private static Text ramKindOf(final IOsHost computer) {
        // Asked of whatever the machine is built from: a server in a rack has modules as a desk computer has.
        final ComputerBuild build = computer.currentBuild();
        return build != null && !build.rams().isEmpty() ? build.rams().getFirst().generation().label() : Text.EMPTY;
    }

    /* The swap behind the machine's memory: how big, how full, and where, by the system's own name for it. */
    private static SettingsSnapshotPayload.Swap swapOf(final IOsHost computer, final RamLedger ledger) {
        final MachineSwap.Swap swap = MachineSwap.of(computer);
        if (swap.sizeMb() <= 0 || computer.installedOs() == null) {
            return SettingsSnapshotPayload.Swap.NONE;
        }
        final String where = swap.pageFile() != null ? swap.pageFile()
                : MachineSwap.deviceName(computer.installedOs().platform(), swap.areas().getFirst(),
                DiskTools.linuxDisks(computer));
        return new SettingsSnapshotPayload.Swap(swap.sizeMb(), ledger.swapUsedMb(), where, swap.speedPercent());
    }

    /**
     * The machine's graphics: its first card (or the graphics on its processor's die), what its video memory goes to,
     * and how busy it is with what the windows open on the machine draw and with its miner and its models.
     */
    static SettingsSnapshotPayload.Gpu gpuOf(final IOsHost computer) {
        if (computer.block() == null || !(computer.block().getLevel() instanceof ServerLevel level)
                || computer.currentBuild() == null) {
            return SettingsSnapshotPayload.Gpu.NONE;
        }
        final ComputerBuild build = computer.currentBuild();
        final VideoMemory.State state = VideoMemory.of(level, computer);
        final VramLedger ledger = state.ledger();
        Text card = Text.EMPTY;
        int cores = 0;
        int mhz = 0;
        String slot = "";
        if (!build.gpus().isEmpty()) {
            final GpuSpec gpu = build.gpus().getFirst();
            cores = gpu.cores();
            mhz = gpu.clockMhz();
            slot = build.motherboard().pcieGeneration().slotName().english();
            for (final ItemStack stack : computer.hardwareStacks()) {
                if (HardwareRegistry.gpu(stack) != null) {
                    card = GameText.of(stack.getHoverName());
                    break;
                }
            }
        } else if (state.shared()) {
            for (final CpuSpec cpu : build.cpus()) {
                if (cpu.hasIntegratedGraphics()) {
                    card = Text.literal(cpu.design().graphics().model());
                    cores = cpu.design().graphics().units();
                    mhz = cpu.design().graphics().mhz();
                    break;
                }
            }
        }
        final List<SettingsSnapshotPayload.VramRow> usedBy = new ArrayList<>();
        for (final VramLedger.Entry entry : ledger.entries()) {
            final boolean monitor = entry.kind() == VramLedger.Kind.MONITOR;
            usedBy.add(new SettingsSnapshotPayload.VramRow(monitor ? monitorName(level, entry.name())
                    : windowName(entry.name()), entry.kb(), monitor));
        }
        final int drawing = Math.min(WHOLE_PERCENT, Math.ceilDiv(ProcessTable.drawingAsked(computer), 10));
        // Mining runs on the card's Compute engine and fills it, which the drawing alone never showed.
        final boolean mining = computer.console() != null && computer.console().miner().running(level.getGameTime());
        int compute = mining ? MINING_COMPUTE_PERCENT : 0;
        if (mining) {
            usedBy.add(new SettingsSnapshotPayload.VramRow(Text.literal(MINER_NAME), MINER_VRAM_KB, false));
        }
        // A model's weights and each conversation with it hold the card's memory, and answering is Compute's work.
        long models = 0L;
        for (final ServedModel model : ServedModel.on(computer)) {
            final Text name = Text.literal(model.name());
            usedBy.add(0, new SettingsSnapshotPayload.VramRow(name, SettingsSnapshotsTexts.WEIGHTS.text(),
                    model.weightsKb(), false, true));
            int at = 1;
            for (final ServedModel.Talk talk : model.talks()) {
                if (talk.kb() > 0L) {
                    usedBy.add(at++, new SettingsSnapshotPayload.VramRow(name, SettingsSnapshotsTexts.CONVERSATION
                            .with(talk.title()), talk.kb(), false, true));
                    models += talk.kb();
                }
            }
            if (model.windowKb() > 0L) {
                usedBy.add(at, new SettingsSnapshotPayload.VramRow(name, SettingsSnapshotsTexts.WINDOW.text(),
                        model.windowKb(), false, true));
            }
            models += model.weightsKb() + model.windowKb();
            compute = Math.max(compute, model.loadPercent());
        }
        return new SettingsSnapshotPayload.Gpu(card, cores, mhz, slot, ledger.totalKb(),
                ledger.usedKb(VramLedger.Kind.MONITOR), ledger.usedKb(VramLedger.Kind.WINDOW) + models
                        + (mining ? MINER_VRAM_KB : 0L), state.shared(), Math.max(drawing, compute), usedBy,
                drawing, compute);
    }

    /* A monitor holding video memory, by its name, and its size when it is a big screen. */
    private static Text monitorName(final ServerLevel level, final String entry) {
        final BlockPos at = BlockPos.of(Long.parseLong(entry.substring(entry.indexOf(':') + 1)));
        final Text name = GameText.of(level.getBlockState(at).getBlock().getName());
        if (Loaded.blockEntity(level, at) instanceof MonitorBlockEntity monitor && monitor.panel() != null) {
            return SettingsSnapshotsTexts.BIG_SCREEN.with(name, monitor.panel().width(), monitor.panel().height());
        }
        return name;
    }

    /* A graphics window holding video memory, by the name of its program. */
    private static Text windowName(final String key) {
        final ProgramSpec spec = WindowKeys.program(key);
        return spec == null ? Text.literal(key) : spec.name().text();
    }

    /** The system's sound: its settings, and what plays it on a machine that has sound hardware of its own. */
    static SettingsSnapshotPayload.Sound soundOf(final IOsHost computer, final ComputerSettings st) {
        if (!(computer instanceof AbstractComputerBlockEntity machine)) {
            return new SettingsSnapshotPayload.Sound(st.volume(), st.muted(), st.soundOutput().id(), Text.EMPTY,
                    false, List.of());
        }
        final List<SettingsSnapshotPayload.SpeakerRow> speakers = new ArrayList<>();
        for (final SpeakerBlockEntity speaker : machine.linkedSpeakers()) {
            speakers.add(new SettingsSnapshotPayload.SpeakerRow(speaker.name(),
                    machine.speakerSide(speaker.getBlockPos())));
        }
        return new SettingsSnapshotPayload.Sound(st.volume(), st.muted(), st.soundOutput().id(),
                machine.soundHardwareLabel(), machine.playsRecordings(), speakers);
    }

    /**
     * How many megabytes of a disk are taken: what is stored on it, its files, and the room a system on it keeps
     * for itself. Megabytes follow the disk's own era, since what an item costs there is what its usage is worth.
     */
    static long usedMb(final ItemStack stack) {
        final DiskSpec disk = HardwareRegistry.disk(stack);
        if (disk == null) {
            return 0L;
        }
        return DiskShares.of(stack).usedMb(EraStorage.mbPerItem(disk.era()));
    }

    /** How the machine's instruction set reads on a screen, or empty when it has no processor to read it from. */
    private static Text isaOf(final IOsHost computer) {
        /*
         * Asked of whatever the machine is built from, a server in a rack as much as a desk computer: read off the
         * block alone, a server's About said nothing of its processor.
         */
        final ComputerBuild build = computer.currentBuild();
        return build == null || build.cpus().isEmpty() ? Text.EMPTY : HardwareTooltip.isa(build.cpus().getFirst());
    }
}
