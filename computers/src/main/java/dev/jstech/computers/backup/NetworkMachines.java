/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.backup;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.cluster.ClusterBook;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.rack.SeatedComputers;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.persistence.Identity;
import dev.jstech.core.persistence.IdentityLedger;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The computers of one network a Backup Service backs up and restores: the Mainframe, every personal computer, every
 * server in its rack and every node of a supercomputer, each machine by its node on the network, its name, and the
 * machine itself.
 */
public final class NetworkMachines {

    private NetworkMachines() {
    }

    /** Every computer of {@code network} that is in a loaded part of the world, the Mainframe first. */
    public static List<Machine> of(final ServerLevel level, final NetworkUuid network) {
        final List<Machine> out = new ArrayList<>();
        final NetworkSystem system = NetworkSystem.get(level);
        system.mainframePositionOf(network).ifPresent(pos -> {
            if (Loaded.blockEntity(level, BlockPos.of(pos)) instanceof MainframeBlockEntity mainframe) {
                add(out, mainframe);
            }
        });
        for (final NetworkSystem.PersonalComputerNode pc : system.personalComputersOf(network)) {
            if (Loaded.blockEntity(level, BlockPos.of(pc.pos())) instanceof PersonalComputerBlockEntity computer) {
                add(out, computer);
            }
        }
        for (final SeatedComputers.Seat seat : SeatedComputers.on(system, network)) {
            final IServerHost holder = seat.host(level);
            if (holder != null) {
                add(out, holder.unitHost(seat.slot()));
            }
        }
        return out;
    }

    /** The computer of {@code network} with the node {@code node}, or null when none is loaded. */
    @Nullable
    public static Machine find(final ServerLevel level, final NetworkUuid network, final NodeUuid node) {
        for (final Machine machine : of(level, network)) {
            if (machine.node().equals(node)) {
                return machine;
            }
        }
        return null;
    }

    /**
     * The computer of {@code network} that a job or a backup wrote down as {@code node}: the one with that node or,
     * when the machine with it is nowhere on this network, the server here that had it until it was told from a copy.
     * Null when neither is there, and while nothing says which it is: writing over the wrong machine is worse than
     * writing over none.
     */
    @Nullable
    public static Machine writtenAs(final ServerLevel level, final NetworkUuid network, final NodeUuid node) {
        final Machine there = find(level, network, node);
        if (there != null || mayBeHere(level, network, node)) {
            return there;
        }
        Machine renewed = null;
        for (final Machine machine : of(level, network)) {
            if (ClusterBook.hadBeen(level.getServer(), machine.node(), node)) {
                if (renewed != null) {
                    return null;
                }
                renewed = machine;
            }
        }
        return renewed;
    }

    /* Whether the machine with {@code node} is on {@code network} though not found now, or cannot be asked. */
    private static boolean mayBeHere(final ServerLevel level, final NetworkUuid network, final NodeUuid node) {
        final IdentityLedger.Holder holder = IdentityLedger.get(level.getServer())
                .holderOf(new Identity(MachineIdentities.NODE, node.value()));
        if (holder == null) {
            return false;
        }
        final ServerLevel where = level.getServer().getLevel(holder.block().dimension());
        return where == null || !Loaded.at(where, holder.block().pos())
                || Loaded.blockEntity(where, holder.block().pos()) instanceof IOsHost host
                && network.equals(host.networkUuid());
    }

    private static void add(final List<Machine> out, final IOsHost host) {
        final NodeUuid node = host.nodeUuid();
        if (node != null) {
            out.add(new Machine(node, NetworkEvents.machineName(host.customName(), host.machine(), node), host));
        }
    }

    /**
     * One computer of the network.
     *
     * @param node its node on the network
     * @param name what it is called, its own name or else its kind and short id
     * @param host the machine itself
     */
    public record Machine(NodeUuid node, String name, IOsHost host) {
    }
}
