/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.client.os.SiteSetupApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.ReadySiteSetup;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.sigma.blazar.ReadySite;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * A ready-made website's Setup on the server (computers/docs/design/internet.md): the address the site would answer
 * at, and putting it there.
 */
public final class SiteSetupPayloads {

    private SiteSetupPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, SiteSetupPayload.AddressRequest.TYPE,
                SiteSetupPayload.AddressRequest.STREAM_CODEC,
                ComputerAccess.machine(SiteSetupPayload.AddressRequest::hostPos), SiteSetupPayloads::address);
        ComputerAccess.accept(registrar, SiteSetupPayload.TYPE, SiteSetupPayload.STREAM_CODEC,
                ComputerAccess.machine(SiteSetupPayload::hostPos), SiteSetupPayloads::install);
        registrar.playToClient(SiteSetupPayload.Address.TYPE, SiteSetupPayload.Address.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> SiteSetupApp.acceptAddress(payload)));
        registrar.playToClient(SiteSetupPayload.Result.TYPE, SiteSetupPayload.Result.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> SiteSetupApp.acceptResult(payload)));
    }

    private static void address(final SiteSetupPayload.AddressRequest payload, final ServerPlayer player,
                                final ServerLevel level) {
        hostOf(level, payload.hostPos()).ifPresent(server -> PacketDistributor.sendToPlayer(player,
                new SiteSetupPayload.Address(payload.hostPos(), ReadySiteSetup.address(level, server))));
    }

    private static void install(final SiteSetupPayload payload, final ServerPlayer player, final ServerLevel level) {
        final Optional<ReadySite> site = ReadySite.ofProgram(payload.site().replace('-', '_'));
        final Optional<NetworkHosts.Host> server = hostOf(level, payload.hostPos());
        if (site.isEmpty() || server.isEmpty()) {
            // The wizard waits for an answer with every button off: it is told why nothing was put here.
            PacketDistributor.sendToPlayer(player, new SiteSetupPayload.Result(payload.hostPos(), false, "",
                    List.of((site.isEmpty() ? SiteSetupNotes.NO_SITE : SiteSetupNotes.NO_NETWORK).text())));
            return;
        }
        final ReadySiteSetup.Done done = ReadySiteSetup.install(level, server.get(), new ReadySiteSetup.Request(
                site.get(), payload.shownAs(), payload.port(), payload.folder(), payload.service(), payload.sample()));
        PacketDistributor.sendToPlayer(player, new SiteSetupPayload.Result(payload.hostPos(), done.ok(),
                done.address(), done.lines()));
    }

    /* The computer of the network whose window asked: a machine, or the server its rack's monitor shows. */
    private static Optional<NetworkHosts.Host> hostOf(final ServerLevel level, final IHostAddress address) {
        return Hosts.at(level, address) instanceof IOsHost machine && machine.networkUuid() != null
                && machine.nodeUuid() != null
                ? HostIndex.nodeOf(level, machine.networkUuid(), machine.nodeUuid()) : Optional.empty();
    }
}
