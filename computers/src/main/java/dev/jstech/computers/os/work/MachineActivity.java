/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.work;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.operation.NetworkIndex;
import dev.jstech.computers.operation.NetworkPulse;
import dev.jstech.computers.operation.payload.desktop.DesktopListings;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.GraphicsPrograms;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramLoading;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.util.ShortId;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What a machine is doing about the last second, for its system monitors: what its {@link MachineMeter} counted of its
 * files, programs and videos, and what the network's Operations took out of its disks and put into them, which its
 * Mainframe counts. Whoever moves something for a machine says so here.
 */
public final class MachineActivity {

    /** What an item takes on a disk and on a line, in kilobytes. */
    public static final long KB_PER_ITEM = 4L * 1_024L;
    private static final long KB_PER_MB = 1_024L;
    private static final int TICKS_PER_SECOND = 20;
    private static final int WHOLE = 1_000;
    private static final long MILLIS_PER_SECOND = 1_000L;

    private MachineActivity() {
    }

    /**
     * What a machine moved in a second, in kilobytes.
     *
     * @param read         what its disks read
     * @param written      what they wrote
     * @param sent         what went out on its line
     * @param received     what came in
     * @param copied       what was copied to its graphics card
     * @param decoded      the video its card decoded
     * @param storedShare  how much of what its disks can give the network they gave it, in thousandths
     */
    public record Moved(long read, long written, long sent, long received, long copied, long decoded,
                        int storedShare) {

        /** A machine that moved nothing. */
        public static final Moved NOTHING = new Moved(0L, 0L, 0L, 0L, 0L, 0L, 0);
    }

    /** {@code megabytes} of that work were done on {@code machine} just now. */
    public static void did(@Nullable final IOsHost machine, final MachineMeter.Work work, final double megabytes) {
        over(machine, work, megabytes, 1);
    }

    /** {@code megabytes} of that work are done on {@code machine} evenly over {@code seconds} from now. */
    public static void over(@Nullable final IOsHost machine, final MachineMeter.Work work, final double megabytes,
                            final int seconds) {
        final ServerLevel level = levelOf(machine);
        if (level != null && machine.console() != null && megabytes > 0.0) {
            machine.console().meter().spread(work, (long) Math.ceil(megabytes * KB_PER_MB), seconds,
                    level.getGameTime());
        }
    }

    /**
     * The program {@code id} was started on {@code machine}: its weight is read off the system's disk for as long as it
     * takes to come up, and one that draws has its pictures copied to the graphics card.
     */
    public static void started(@Nullable final IOsHost machine, final ResourceLocation id) {
        final ProgramSpec program = OsRegistry.getProgram(id);
        if (machine == null || program == null || machine.console() == null) {
            return;
        }
        final Era era = eraOf(machine);
        final int weight = program.ramMbOn(era, machine.console().builtFromSource(id.toString()));
        final double rate = DesktopListings.loadRate(machine, machine.systemDisk());
        over(machine, MachineMeter.Work.DISK_READ, weight,
                (int) Math.ceilDiv(ProgramLoading.startMillis(weight, rate), MILLIS_PER_SECOND));
        if (GraphicsPrograms.isGraphicalProgram(id)) {
            did(machine, MachineMeter.Work.COPIED, (double) VramLedger.windowKb(era, false) / KB_PER_MB);
        }
    }

    /** What {@code machine} moved in the last whole second. */
    public static Moved lastSecond(final IOsHost machine) {
        final ServerLevel level = levelOf(machine);
        if (level == null || machine.console() == null) {
            return Moved.NOTHING;
        }
        final long now = level.getGameTime();
        final MachineMeter meter = machine.console().meter();
        long in = 0L;
        long out = 0L;
        int share = 0;
        final MainframeBlockEntity mainframe = machine.networkUuid() == null || machine.nodeUuid() == null ? null
                : NetworkLookup.resolveMainframe(level, machine.networkUuid());
        final NetworkPulse.Machine kept = mainframe == null ? null
                : mainframe.pulse().machine(ShortId.of(machine.nodeUuid().asString())).orElse(null);
        if (kept != null && kept.trafficNow() > 0) {
            in = kept.intoNow() * KB_PER_ITEM * TICKS_PER_SECOND;
            out = (kept.trafficNow() - kept.intoNow()) * KB_PER_ITEM * TICKS_PER_SECOND;
            final long most = NetworkIndex.serverThroughputCap(level, machine.nodeUuid());
            share = most <= 0L ? 0 : (int) Math.min(WHOLE, (long) kept.trafficNow() * WHOLE / most);
        }
        return new Moved(meter.lastSecond(MachineMeter.Work.DISK_READ, now) + out,
                meter.lastSecond(MachineMeter.Work.DISK_WRITE, now) + in,
                meter.lastSecond(MachineMeter.Work.SENT, now) + out,
                meter.lastSecond(MachineMeter.Work.RECEIVED, now) + in,
                meter.lastSecond(MachineMeter.Work.COPIED, now), meter.lastSecond(MachineMeter.Work.DECODED, now),
                share);
    }

    /**
     * What the graphics of a machine built as {@code build} can do, in items a tick: its best card's power, or its
     * processor's own graphics', each of whose units is counted as a card's core; 0 for a machine with neither.
     */
    public static long graphicsPower(@Nullable final ComputerBuild build) {
        if (build == null) {
            return 0L;
        }
        long most = 0L;
        for (final GpuSpec gpu : build.gpus()) {
            most = Math.max(most, gpu.power());
        }
        if (most > 0L) {
            return most;
        }
        for (final CpuSpec cpu : build.cpus()) {
            if (cpu.hasIntegratedGraphics()) {
                most = Math.max(most, Math.max(1L, (long) cpu.design().graphics().units()
                        * cpu.design().graphics().mhz() / WHOLE));
            }
        }
        return most;
    }

    /** What work of {@code permille} of its era's middle card takes of {@code machine}'s own, in thousandths. */
    public static int onItsCard(final IOsHost machine, final int permille) {
        return GraphicsLoad.onCard(permille, eraOf(machine), graphicsPower(machine.currentBuild()));
    }

    private static Era eraOf(final IOsHost machine) {
        return machine.displayEra() == null ? HardwareEra.STANDARD : machine.displayEra();
    }

    /* The level a machine runs in, or null for one in no server's level: a preview, or one drawn in a manual. */
    @Nullable
    private static ServerLevel levelOf(@Nullable final IOsHost machine) {
        return machine != null && machine.block() != null && machine.block().getLevel() instanceof ServerLevel level
                ? level : null;
    }
}
