/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.rack.SeatedComputers;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Finds the Mainframe of a network and the names shown for the network, its servers and its computers.
 */
public final class NetworkLookup {

    private NetworkLookup() {
    }

    /** The network as a window names it: by the name it was given, else by the short of its id. */
    public static String networkLabel(final ServerLevel level, final NetworkUuid net) {
        return NetworkNames.of(level.getServer(), net).orElseGet(() -> "jsc-net-" + ShortId.of(net.asString()));
    }

    public static MainframeBlockEntity resolveMainframe(final ServerLevel level, final NetworkUuid network) {
        final Optional<Long> pos = NetworkSystem.get(level).mainframePositionOf(network);
        if (pos.isEmpty()) {
            return null;
        }
        return Loaded.blockEntity(level, BlockPos.of(pos.get())) instanceof MainframeBlockEntity mf
                ? mf : null;
    }

    /**
     * The Mainframe whose network the computer at {@code host} shows: itself when it is one, whose Network Manager
     * asks, or its network's when it runs Droidix, whose Network does; null for any other.
     */
    @Nullable
    static MainframeBlockEntity shownBy(final ServerLevel level, final IHostAddress host) {
        final BlockEntity at = Hosts.at(level, host);
        if (at instanceof MainframeBlockEntity mf) {
            return mf;
        }
        final OsDef system = at instanceof IOsHost machine ? machine.installedOs() : null;
        return system != null && system.platform() == Platform.DROIDIX
                && at instanceof IComputerTerminalHost terminal && terminal.networkUuid() != null
                ? resolveMainframe(level, terminal.networkUuid()) : null;
    }

    public static String pcLabel(final PersonalComputerBlockEntity pc, final NodeUuid node) {
        final String name = nameOf(pc);
        return name.isEmpty() ? "PC-" + ShortId.of(node.asString()) : name;
    }

    /**
     * What a player called a computer: its name, else the hostname set in its system, which is a name they gave it too;
     * empty when it has neither, never the automatic hostname, which only repeats its id.
     */
    public static String nameOf(final IOsHost computer) {
        if (!computer.customName().isEmpty()) {
            return computer.customName();
        }
        final ComputerConsoleState console = computer.console();
        return console == null ? "" : console.chosenHostname();
    }

    /** The name shown for a server, or for a supercomputer's node: the one a player gave it, else its short id. */
    public static String serverLabel(final ServerLevel level, final NodeUuid node) {
        final String fallback = "SRV-" + ShortId.of(node.asString());
        return SeatedComputers.find(NetworkSystem.get(level), node)
                .map(seat -> stackOf(level, seat))
                .map(ServerItem::customName)
                .filter(name -> !name.isEmpty())
                .orElse(fallback);
    }

    /* The machine seated at {@code seat}, empty when its cabinet is not loaded. */
    private static ItemStack stackOf(final ServerLevel level, final SeatedComputers.Seat seat) {
        final IServerHost host = seat.host(level);
        return host == null ? ItemStack.EMPTY : host.getServers().getStackInSlot(seat.slot());
    }
}
