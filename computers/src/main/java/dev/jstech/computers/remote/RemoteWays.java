/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.wan.FederationEdge;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.core.jstechseries.network.ConnectivityIndex;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The line a remote session runs over, read off the cables between the two computers
 * (computers/docs/design/programs.md): the worst stretch of the way decides the picture. Asked once, as a session
 * starts.
 */
final class RemoteWays {

    private RemoteWays() {
    }

    /**
     * The line between {@code near}, on {@code network}, and {@code far}, on {@code farNetwork}: on one network the
     * worst of the cables between them, across a federation the WAN, or the telephone when any line of it is one.
     */
    static RemoteLine between(final ServerLevel level, final NetworkHosts.Host near, final NetworkUuid network,
                               final NetworkHosts.Host far, final NetworkUuid farNetwork) {
        if (network.equals(farNetwork)) {
            return within(level, near.block(), far.block());
        }
        RemoteLine worst = RemoteLine.WAN;
        final Optional<FederationPath> path = WanFederation.of(level).path(network, farNetwork, level.getGameTime());
        if (path.isEmpty()) {
            return worst;
        }
        for (final FederationEdge side : path.get().out()) {
            worst = worst.orWorse(RemoteLine.of(side.line()));
        }
        // The cables from each computer to its own network's end of the line count too.
        final BlockEntity out = Loaded.blockEntity(level, BlockPos.of(path.get().out().getFirst().gateway()));
        final BlockEntity in = Loaded.blockEntity(level, BlockPos.of(path.get().out().getLast().farGateway()));
        if (out != null) {
            worst = worst.orWorse(within(level, near.block(), out));
        }
        return in == null ? worst : worst.orWorse(within(level, in, far.block()));
    }

    /*
     * The worst line between two machines of one network: the slowest cable of the best way between them, and the
     * cable each is plugged into, since an old fibre carries less than a new Ethernet cable and a computer on Ethernet
     * is on Ethernet whatever lies past its router. A machine on Wi-Fi is no better off than one on Ethernet.
     */
    private static RemoteLine within(final ServerLevel level, final BlockEntity a, final BlockEntity b) {
        if (a == b) {
            return RemoteLine.FIBRE;
        }
        final ConnectivityIndex index = NetworkSystem.get(level).connectivity();
        final Set<Long> from = cablesOf(level, index, a);
        final Set<Long> to = cablesOf(level, index, b);
        final RemoteLine cabled = index.slowestBetween(from, to).map(RemoteLine::of).orElse(RemoteLine.FIBRE)
                .orWorse(plug(index, from)).orWorse(plug(index, to));
        return onWifi(level, a) || onWifi(level, b) ? cabled.orWorse(RemoteLine.ETHERNET) : cabled;
    }

    /* The cables {@code machine} is on the network by: a computer's own, or those its cabinet touches. */
    private static Set<Long> cablesOf(final ServerLevel level, final ConnectivityIndex index,
                                      final BlockEntity machine) {
        return machine instanceof AbstractComputerBlockEntity computer ? computer.networkCables(level)
                : index.bridgedBy(machine.getBlockPos().asLong());
    }

    /*
     * The line a machine is plugged into: the best of its cables, as a Mainframe has several. A machine with none of
     * its own, as a cabinet reached through its fabric, makes the way no worse.
     */
    private static RemoteLine plug(final ConnectivityIndex index, final Set<Long> cables) {
        RemoteLine best = null;
        for (final long cable : cables) {
            final RemoteLine line = index.linkOf(cable).map(RemoteLine::of).orElse(null);
            if (line != null && (best == null || line.orWorse(best) == best)) {
                best = line;
            }
        }
        return best == null ? RemoteLine.FIBRE : best;
    }

    private static boolean onWifi(final ServerLevel level, final BlockEntity machine) {
        return machine instanceof AbstractComputerBlockEntity computer && computer.wirelessLink(level) != null;
    }
}
