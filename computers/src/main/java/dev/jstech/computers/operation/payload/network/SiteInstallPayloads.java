/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.VirtualStudioInstall;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.SiteInstaller;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Install as Service on the server (computers/docs/design/internet.md): the servers a site may go on, the running
 * Linux and Frames computers of the studio's computer's network, and the install itself.
 */
public final class SiteInstallPayloads {

    private SiteInstallPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, SiteInstallPayload.ServersRequest.TYPE,
                SiteInstallPayload.ServersRequest.STREAM_CODEC,
                ComputerAccess.machine(SiteInstallPayload.ServersRequest::hostPos), SiteInstallPayloads::servers);
        ComputerAccess.accept(registrar, SiteInstallPayload.TYPE, SiteInstallPayload.STREAM_CODEC,
                ComputerAccess.machine(SiteInstallPayload::hostPos), SiteInstallPayloads::install);
        registrar.playToClient(SiteInstallPayload.Servers.TYPE, SiteInstallPayload.Servers.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> VirtualStudioInstall.acceptServers(payload)));
        registrar.playToClient(SiteInstallPayload.Result.TYPE, SiteInstallPayload.Result.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> VirtualStudioInstall.acceptResult(payload)));
    }

    /** The running Linux and Frames computers of {@code dev}'s network, by their hostnames. */
    public static List<String> serversOf(final ServerLevel level, final AbstractComputerBlockEntity dev) {
        final NetworkUuid network = dev.networkUuid();
        final List<String> out = new ArrayList<>();
        if (network == null) {
            return out;
        }
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            final Optional<AbstractComputerBlockEntity> machine = host.machine();
            final OsDef system = machine.map(AbstractComputerBlockEntity::installedOs).orElse(null);
            if (host.running() && system != null
                    && (system.platform() == Platform.LINUX || system.platform() == Platform.FRAMES)) {
                out.add(host.hostname());
            }
        }
        return out;
    }

    private static void servers(final SiteInstallPayload.ServersRequest payload, final ServerPlayer player,
                                final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity dev) {
            PacketDistributor.sendToPlayer(player, new SiteInstallPayload.Servers(payload.hostPos(),
                    serversOf(level, dev)));
        }
    }

    private static void install(final SiteInstallPayload payload, final ServerPlayer player,
                                final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity dev)) {
            return;
        }
        final SiteInstaller.Installed done = SiteInstaller.install(level, dev, new SiteInstaller.Request(
                payload.built(), payload.server(), payload.name(), payload.shownAs(), payload.port(), payload.https(),
                payload.limitMb(), payload.start(), payload.restart()));
        PacketDistributor.sendToPlayer(player, new SiteInstallPayload.Result(payload.hostPos(), done.lines(),
                done.ok()));
    }
}
