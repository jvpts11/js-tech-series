/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.supercomputer;

import dev.jstech.computers.blockentity.ClusterManagementComputerBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.CpuDesign;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.PhiCoprocessorSpec;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.Eras;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jetbrains.annotations.Nullable;

/**
 * A network's supercomputers as the programs that use them see them: found by the name they go by, and measured.
 * A node is ready for work when it is assembled, its bay is switched on and it has a system: those are the nodes a
 * job runs on, all of them, however many coprocessor slots the interface rates for crafts.
 */
public final class Supercomputers {

    private Supercomputers() {
    }

    /** The supercomputers on {@code network} that are loaded, in the order the network registered them. */
    public static List<HbwInterfaceBlockEntity> on(final ServerLevel level, @Nullable final NetworkUuid network) {
        final List<HbwInterfaceBlockEntity> hubs = new ArrayList<>();
        if (network == null) {
            return hubs;
        }
        for (final NetworkSystem.SupercomputerNode node : NetworkSystem.get(level).supercomputersOf(network)) {
            if (Loaded.blockEntity(level, BlockPos.of(node.pos())) instanceof HbwInterfaceBlockEntity hub) {
                hubs.add(hub);
            }
        }
        return hubs;
    }

    /** The name {@code hub} goes by on {@code network}: the player's, or its number (SC-1, SC-2 ...). */
    public static String name(final ServerLevel level, final HbwInterfaceBlockEntity hub) {
        final int index = on(level, hub.networkUuid()).indexOf(hub);
        return ClusterManagementComputerBlockEntity.supercomputerName(hub, Math.max(0, index));
    }

    /** The supercomputer on {@code network} that goes by {@code name}, case left aside, if any. */
    public static Optional<HbwInterfaceBlockEntity> named(final ServerLevel level, @Nullable final NetworkUuid network,
                                                          final String name) {
        final List<HbwInterfaceBlockEntity> hubs = on(level, network);
        for (int i = 0; i < hubs.size(); i++) {
            final String called = ClusterManagementComputerBlockEntity.supercomputerName(hubs.get(i), i);
            if (called.toLowerCase(Locale.ROOT).equals(name.trim().toLowerCase(Locale.ROOT))) {
                return Optional.of(hubs.get(i));
            }
        }
        return Optional.empty();
    }

    /**
     * What {@code hub} is made of now: its nodes, those ready for work, their cores, cards and peak, each peak at the
     * share of its clock its cabinet's heat leaves it, so an uncooled supercomputer works slower and, tripped, not at
     * all (computers/docs/design/temperature.md).
     */
    public static Figures figures(final ServerLevel level, final HbwInterfaceBlockEntity hub) {
        final List<Node> ready = new ArrayList<>();
        for (final HbwInterfaceBlockEntity.NodeRef ref : hub.clusterNodes()) {
            if (!(Loaded.blockEntity(level, ref.rack()) instanceof ServerRackBlockEntity rack)) {
                continue;
            }
            final ItemStack server = rack.getServers().getStackInSlot(ref.row());
            final IOsHost host = rack.unitHost(ref.row());
            if (ServerItem.build(server) == null || !rack.bayPowerOn(ref.row()) || host.installedOsId() == null) {
                continue;
            }
            ready.add(measure(ref, server, rack.heatClock()));
        }
        return new Figures(hub.clusterNodes().size(), List.copyOf(ready));
    }

    /* One node's cores, cards and peak, read off the hardware written into its server, the peak at {@code clock}. */
    private static Node measure(final HbwInterfaceBlockEntity.NodeRef ref, final ItemStack server,
                                final double clock) {
        final ItemContainerContents parts = ServerItem.hardware(server);
        double peak = 0.0;
        int cores = 0;
        int cards = 0;
        int watts = 0;
        Era era = null;
        final int cpuEnd = Math.min(parts.getSlots(), ServerHardwareHandler.CPU_START + ServerHardwareHandler.CPU);
        for (int slot = ServerHardwareHandler.CPU_START; slot < cpuEnd; slot++) {
            final CpuSpec cpu = HardwareRegistry.cpu(parts.getStackInSlot(slot));
            if (cpu != null) {
                cores += cpu.cores() + cpu.design().efficiencyCores();
                watts += cpu.tdpWatts();
                peak += cpuPeak(cpu);
                era = newer(era, cpu.era());
            }
        }
        final int gpuEnd = Math.min(parts.getSlots(), ServerHardwareHandler.GPU_START + ServerHardwareHandler.GPU);
        for (int slot = ServerHardwareHandler.GPU_START; slot < gpuEnd; slot++) {
            final GpuSpec gpu = HardwareRegistry.gpu(parts.getStackInSlot(slot));
            if (gpu != null) {
                cards++;
                watts += gpu.tdpWatts();
                peak += Flops.shaders(Flops.work(gpu.arch().unitsOf(gpu.cores()), gpu.clockMhz(),
                        gpu.arch().efficiencyMilli()));
            }
        }
        final PhiCoprocessorSpec phi = HbwInterfaceBlockEntity.installedPhi(server);
        if (phi != null) {
            watts += phi.tdpWatts();
            // A Phi names no design: its cores count at an unnamed processor's worth, as one does.
            peak += Flops.cores(Flops.work(phi.cores(), phi.mhz(), Flops.UNNAMED_EFFICIENCY));
        }
        return new Node(ref, cores, cards, phi == null ? 0 : 1, peak * clock, watts, Optional.ofNullable(era));
    }

    /** A processor's peak: its cores and its efficiency cores, each at its clock and its design's efficiency. */
    public static double cpuPeak(final CpuSpec cpu) {
        final CpuDesign design = cpu.design();
        return Flops.cores(Flops.work(cpu.cores(), cpu.freqMhz(), design.arch().efficiencyMilli())
                + Flops.work(design.efficiencyCores(), design.efficiencyMhz(),
                design.efficiencyArch().efficiencyMilli()));
    }

    /** What the processors {@code cpus} of a machine reach together running LINPACK, as the machine works alone. */
    public static double aloneRmax(final List<CpuSpec> cpus) {
        double peak = 0.0;
        for (final CpuSpec cpu : cpus) {
            peak += cpuPeak(cpu);
        }
        return Flops.rmax(peak);
    }

    /* The later of two eras in the series' order, an addon's era in its place there; {@code known} may be null. */
    private static Era newer(@Nullable final Era known, final Era other) {
        return known == null || Eras.position(other) > Eras.position(known) ? other : known;
    }

    /**
     * A node ready for work: where it sits, its cores, its graphics cards, its Phi coprocessors, its peak in operations
     * a second, what its parts draw at full load, and the era of its newest processor.
     */
    public record Node(HbwInterfaceBlockEntity.NodeRef ref, int cores, int cards, int phis, double rpeak, int watts,
                       Optional<Era> era) {
    }

    /** A supercomputer measured: how many nodes it has, and the ones ready for work. */
    public record Figures(int nodes, List<Node> ready) {

        public int readyNodes() {
            return ready.size();
        }

        public int cores() {
            return ready.stream().mapToInt(Node::cores).sum();
        }

        public int cards() {
            return ready.stream().mapToInt(Node::cards).sum();
        }

        /** The peak of the ready nodes together. */
        public double rpeak() {
            return ready.stream().mapToDouble(Node::rpeak).sum();
        }

        /** What they reach together running LINPACK. */
        public double rmax() {
            return Flops.rmax(rpeak());
        }

        /** What the ready nodes draw together at full load. */
        public int watts() {
            return ready.stream().mapToInt(Node::watts).sum();
        }

        /** The era of the newest processor among the ready nodes, if any is ready. */
        public Optional<Era> era() {
            Era newest = null;
            for (final Node node : ready) {
                if (node.era().isPresent()) {
                    newest = newer(newest, node.era().get());
                }
            }
            return Optional.ofNullable(newest);
        }
    }
}
