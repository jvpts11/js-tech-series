/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.SiteSetupApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.machine.ReadySiteSetup;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.sigma.blazar.ReadySite;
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
        if (Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity server) {
            PacketDistributor.sendToPlayer(player, new SiteSetupPayload.Address(payload.hostPos(),
                    ReadySiteSetup.address(level, server)));
        }
    }

    private static void install(final SiteSetupPayload payload, final ServerPlayer player, final ServerLevel level) {
        final Optional<ReadySite> site = ReadySite.ofProgram(payload.site().replace('-', '_'));
        if (site.isEmpty() || !(Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity server)) {
            return;
        }
        final ReadySiteSetup.Done done = ReadySiteSetup.install(level, server, new ReadySiteSetup.Request(site.get(),
                payload.shownAs(), payload.port(), payload.folder(), payload.service(), payload.sample()));
        PacketDistributor.sendToPlayer(player, new SiteSetupPayload.Result(payload.hostPos(), done.ok(),
                done.address(), done.lines()));
    }
}
