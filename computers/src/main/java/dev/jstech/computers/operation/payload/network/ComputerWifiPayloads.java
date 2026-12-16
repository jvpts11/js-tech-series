/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.wireless.WifiJoin;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * A computer's Wi-Fi picker (computers/docs/design/wireless.md): what its Wi-Fi card has in reach, and joining one of
 * those networks, asked by the player at that computer's own screen.
 */
public final class ComputerWifiPayloads {

    private ComputerWifiPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, ComputerWifiPayload.Request.TYPE, ComputerWifiPayload.Request.STREAM_CODEC,
                ComputerAccess.machine(ComputerWifiPayload.Request::hostPos),
                (payload, player, level) -> tell(player, level, payload.hostPos(), ""));
        ComputerAccess.accept(registrar, ComputerWifiPayload.Join.TYPE, ComputerWifiPayload.Join.STREAM_CODEC,
                ComputerAccess.machine(ComputerWifiPayload.Join::hostPos), ComputerWifiPayloads::handleJoin);
        ComputerAccess.accept(registrar, ComputerWifiPayload.Radio.TYPE, ComputerWifiPayload.Radio.STREAM_CODEC,
                ComputerAccess.machine(ComputerWifiPayload.Radio::hostPos), ComputerWifiPayloads::handleRadio);
        registrar.playToClient(ComputerWifiPayload.TYPE, ComputerWifiPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ActiveDesktop.acceptWifi(payload)));
    }

    private static void handleJoin(final ComputerWifiPayload.Join payload, final ServerPlayer player,
                                   final ServerLevel level) {
        final NetworkUuid network = NetworkUuid.parse(payload.network()).orElse(null);
        if (network == null || !(Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity c)) {
            return;
        }
        final WifiJoin joined = c.joinWifi(level, network, payload.password(), payload.remember());
        tell(player, level, payload.hostPos(), joined == WifiJoin.REFUSED ? payload.network() : "");
    }

    private static void handleRadio(final ComputerWifiPayload.Radio payload, final ServerPlayer player,
                                    final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity computer) {
            computer.setWifiRadio(payload.on());
        }
        tell(player, level, payload.hostPos(), "");
    }

    /* Tells the player what the computer at {@code host} has in reach, and the network {@code refused} turned down. */
    private static void tell(final ServerPlayer player, final ServerLevel level, final IHostAddress host,
                             final String refused) {
        if (Hosts.at(level, host) instanceof AbstractComputerBlockEntity computer) {
            PacketDistributor.sendToPlayer(player, new ComputerWifiPayload(host, computer.wifiInReach(level),
                    refused));
        }
    }
}
