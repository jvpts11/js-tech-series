/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.operation.payload.DesktopBalloonPayload;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Two computers of one network with one hostname are DNS's real conflict (computers/docs/design/internet.md): the
 * desktop of each says so when a hostname is set that another computer holds, naming the other one, and offers to
 * rename this one.
 */
@TextHolder
public final class NameConflicts {

    private static final TextKey FROM = TextKey.of("jsc.name_conflict.from", "Network");
    private static final TextKey TITLE = TextKey.of("jsc.name_conflict.title",
            "A duplicate name exists on the network");
    private static final TextKey BODY = TextKey.of("jsc.name_conflict.body",
            "Another computer here is already %s (%s, %s). Anything sent to %s may reach either;"
                    + " rename this computer.");
    private static final TextKey BODY_UNNAMED = TextKey.of("jsc.name_conflict.body_unnamed",
            "Another computer here is already %s (%s). Anything sent to %s may reach either; rename this computer.");
    private static final TextKey RENAME = TextKey.of("jsc.name_conflict.rename", "Rename...");

    private NameConflicts() {
    }

    /** Tells the desktops of every computer of {@code network} holding {@code hostname}, if more than one does. */
    public static void tell(final ServerLevel level, final NetworkUuid network, final String hostname) {
        final List<NetworkHosts.Host> holders = holders(level, network, hostname);
        if (holders.size() < 2) {
            return;
        }
        // Each holder with a desktop of its own is told; a server in a cabinet has its prompt, where hostname says it.
        for (final NetworkHosts.Host holder : holders) {
            final NetworkHosts.Host other = holders.get(holders.getFirst() == holder ? 1 : 0);
            holder.machine().ifPresent(machine -> {
                final DesktopBalloonPayload notice = notice(level, network, machine, other, hostname);
                for (final ServerPlayer viewer : machine.consoleViewers(level)) {
                    PacketDistributor.sendToPlayer(viewer, notice);
                }
            });
        }
    }

    /**
     * Tells {@code viewer}, whose desktop on {@code machine} has just opened, that another computer has its name, for
     * as long as one does: the notice at the moment of the change reaches only whoever was looking then.
     */
    public static void greet(final ServerLevel level, final AbstractComputerBlockEntity machine,
                             final ServerPlayer viewer) {
        final NetworkUuid network = machine.networkUuid();
        if (network == null || !(machine instanceof IComputerTerminalHost named)) {
            return;
        }
        final String hostname = named.hostname();
        other(level, network, machine.nodeUuid(), hostname).ifPresent(other ->
                PacketDistributor.sendToPlayer(viewer, notice(level, network, machine, other, hostname)));
    }

    /**
     * What a prompt says of the name {@code hostname} of the computer {@code node} when another one of {@code network}
     * has it too, a server in a cabinet as any other; empty when none does.
     */
    public static Text said(final ServerLevel level, final NetworkUuid network, @Nullable final NodeUuid node,
                            final String hostname) {
        return other(level, network, node, hostname).map(other -> body(level, network, other, hostname))
                .orElse(Text.EMPTY);
    }

    /* Another computer of {@code network} than {@code node} that is called {@code hostname}, if one is. */
    private static Optional<NetworkHosts.Host> other(final ServerLevel level, final NetworkUuid network,
                                                     @Nullable final NodeUuid node, final String hostname) {
        return holders(level, network, hostname).stream()
                .filter(host -> host.node() == null || !host.node().equals(node)).findFirst();
    }

    /* The computers of {@code network} called {@code hostname}, read only when more than one is. */
    private static List<NetworkHosts.Host> holders(final ServerLevel level, final NetworkUuid network,
                                                   final String hostname) {
        if (!HostIndex.of(level, network).shared().contains(hostname)) {
            return List.of();
        }
        final List<NetworkHosts.Host> holders = new ArrayList<>();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            if (hostname.equals(host.hostname())) {
                holders.add(host);
            }
        }
        return holders;
    }

    /* The notice for the desktop of {@code machine}, naming {@code other}. */
    private static DesktopBalloonPayload notice(final ServerLevel level, final NetworkUuid network,
                                                final AbstractComputerBlockEntity machine,
                                                final NetworkHosts.Host other, final String hostname) {
        return DesktopBalloonPayload.offer(machine.hostAddress(), FROM.text(), TITLE.text(),
                body(level, network, other, hostname), DesktopBalloonPayload.RENAME_COMPUTER, RENAME.text());
    }

    /* The words naming the other computer: its hostname, its address and, when it was given one, its name. */
    private static Text body(final ServerLevel level, final NetworkUuid network, final NetworkHosts.Host other,
                             final String hostname) {
        final String address = other.address(level, network).ipv4().toString();
        final String described = other.description();
        return described == null || described.isBlank() ? BODY_UNNAMED.with(hostname, address, hostname)
                : BODY.with(hostname, address, described, hostname);
    }
}
