/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.MachineSwap;
import dev.jstech.core.jstechseries.network.ConnectivityIndex;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.SubframeNode;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;

/**
 * The index of a network weighed against the memory its frames lend it (computers/docs/design/databases.md), measured
 * now and then by its Mainframe: what it needs, what fits, the pace the Operations keep with the rest on disk, and how
 * the parts lie among the frames with the hop to each.
 */
public final class IndexMemory {

    private IndexMemory() {
    }

    /** {@code mainframe}'s network's index, measured now. */
    public static State measure(final MainframeBlockEntity mainframe, final ServerLevel level) {
        final NetworkUuid network = mainframe.networkUuid();
        if (network == null) {
            return State.EMPTY;
        }
        long rowBytes = 0L;
        for (final Database database : DatabaseStore.of(level.getServer()).on(network.value())) {
            rowBytes += database.rowBytes();
        }
        final long needed = IndexWeight.neededBytes(mainframe.networkIndex().catalogRows(), rowBytes);
        final List<Part> parts = new ArrayList<>();
        parts.add(new Part(mainframe.nodeUuid(), IndexWeight.frameBytes(mainframe.ramBuffer(),
                mainframe.indexMemoryItems()), 0));
        final NetworkSystem system = NetworkSystem.get(level);
        final ConnectivityIndex cables = system.connectivity();
        for (final SubframeNode subframe : mainframe.networkSubframes()) {
            if (!mainframe.takesWork(subframe)) {
                continue;
            }
            final Optional<NetworkHosts.Host> host = HostIndex.nodeOf(level, network, subframe.nodeUuid());
            if (host.isEmpty() || !(host.get().block() instanceof MainframeBlockEntity frame)) {
                continue;
            }
            final long throughput = cables.slowestBetween(cables.bridgedBy(mainframe.getBlockPos().asLong()),
                    cables.bridgedBy(frame.getBlockPos().asLong())).map(DataLink::throughput).orElse(Long.MAX_VALUE);
            parts.add(new Part(subframe.nodeUuid(), IndexWeight.frameBytes(frame.ramBuffer(),
                    frame.indexMemoryItems()), IndexWeight.hopTicks(throughput)));
        }
        long capacity = 0L;
        for (final Part part : parts) {
            capacity += part.bytes();
        }
        final MachineSwap.Swap swap = MachineSwap.of(mainframe);
        final int diskPercent = swap.areas().isEmpty() ? MachineSwap.speedPercentOn(null) : swap.speedPercent();
        return new State(needed, capacity, IndexWeight.pace(needed, capacity, diskPercent / 100.0), parts);
    }

    /**
     * The index as last measured.
     *
     * @param neededBytes   what it needs
     * @param capacityBytes what its frames' memory holds of it
     * @param pace          the pace the Operations keep, 1 while it fits
     * @param parts         how it lies among the frames, the orchestrator's first
     */
    public record State(long neededBytes, long capacityBytes, double pace, List<Part> parts) {

        /** A network with nothing measured yet: an empty index, at full pace. */
        public static final State EMPTY = new State(0L, 0L, 1.0, List.of());

        public State {
            parts = List.copyOf(parts);
        }

        /** What of it lies in memory. */
        public long inMemoryBytes() {
            return Math.min(neededBytes, capacityBytes);
        }

        /** What of it lies on disk, for want of memory. */
        public long onDiskBytes() {
            return Math.max(0L, neededBytes - capacityBytes);
        }

        /** Each part's weight, for the index to split its kinds by. */
        public long[] weights() {
            final long[] out = new long[parts.size()];
            for (int i = 0; i < out.length; i++) {
                out[i] = parts.get(i).bytes();
            }
            return out;
        }

        /** Each part's hop, in ticks. */
        public int[] hops() {
            final int[] out = new int[parts.size()];
            for (int i = 0; i < out.length; i++) {
                out[i] = parts.get(i).hopTicks();
            }
            return out;
        }
    }

    /**
     * A frame's part of the index.
     *
     * @param frame    the frame's node
     * @param bytes    the memory it lends the index
     * @param hopTicks what an Operation on a kind in its part pays to reach it, in ticks
     */
    public record Part(NodeUuid frame, long bytes, int hopTicks) {
    }
}
