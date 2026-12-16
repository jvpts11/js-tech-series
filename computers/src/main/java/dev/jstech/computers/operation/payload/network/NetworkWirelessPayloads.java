/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.NetworkManagerApp;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.wireless.AccessPoints;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.computers.wireless.WirelessLink;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * The Network Manager's Wireless tab (computers/docs/design/wireless.md): the network's Wi-Fi, its name, its password
 * and whether it asks for it, set once for every access point of the network, and those access points. Only a
 * player at that Mainframe's own screens asks or sets it.
 */
public final class NetworkWirelessPayloads {

    private NetworkWirelessPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, NetworkWirelessPayload.Request.TYPE,
                NetworkWirelessPayload.Request.STREAM_CODEC,
                ComputerAccess.machine(NetworkWirelessPayload.Request::hostPos),
                NetworkWirelessPayloads::handleRequest);
        ComputerAccess.accept(registrar, NetworkWirelessPayload.Set.TYPE, NetworkWirelessPayload.Set.STREAM_CODEC,
                ComputerAccess.machine(NetworkWirelessPayload.Set::hostPos), NetworkWirelessPayloads::handleSet);
        registrar.playToClient(NetworkWirelessPayload.TYPE, NetworkWirelessPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> NetworkManagerApp.acceptWireless(payload)));
    }

    /** What the Wireless tab of the Network Manager on {@code mainframe} shows now; null when it is on no network. */
    @Nullable
    public static NetworkWirelessPayload collect(final ServerLevel level, final MainframeBlockEntity mainframe) {
        final NetworkUuid network = mainframe.networkUuid();
        if (network == null) {
            return null;
        }
        final NetworkWifi.Wifi wifi = NetworkWifi.of(level.getServer(), network);
        final Map<BlockPos, Integer> devices = devicesByPoint(level, network);
        final List<NetworkWirelessPayload.Point> points = new ArrayList<>();
        for (final AccessPointBlockEntity point : AccessPoints.on(level, network)) {
            points.add(new NetworkWirelessPayload.Point(AccessPointBlockEntity.hostname(point.nodeUuid()),
                    point.getBlockPos(), EraCodecs.placeOf(point.standard().era()), point.standard().reachBlocks(),
                    devices.getOrDefault(point.getBlockPos(), 0), point.isOn()));
        }
        return new NetworkWirelessPayload(mainframe.hostAddress(), wifi.name(), wifi.password(), wifi.asks(), points);
    }

    private static void handleRequest(final NetworkWirelessPayload.Request payload, final ServerPlayer player,
                                      final ServerLevel level) {
        tell(player, level, payload.hostPos());
    }

    private static void handleSet(final NetworkWirelessPayload.Set payload, final ServerPlayer player,
                                  final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof MainframeBlockEntity mainframe
                && mainframe.networkUuid() != null) {
            NetworkWifi.set(level.getServer(), mainframe.networkUuid(), payload.name(), payload.password(),
                    payload.asks());
        }
        tell(player, level, payload.hostPos());
    }

    private static void tell(final ServerPlayer player, final ServerLevel level, final IHostAddress host) {
        if (Hosts.at(level, host) instanceof MainframeBlockEntity mainframe) {
            final NetworkWirelessPayload payload = collect(level, mainframe);
            if (payload != null) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }

    /* How many devices are on the network through each access point: phones, tablets and computers with a card. */
    private static Map<BlockPos, Integer> devicesByPoint(final ServerLevel level, final NetworkUuid network) {
        final Map<BlockPos, Integer> out = new HashMap<>();
        for (final PortableLinks.Joined joined : PortableLinks.on(level, network)) {
            out.merge(joined.link().point(), 1, Integer::sum);
        }
        for (final NetworkSystem.PersonalComputerNode pc : NetworkSystem.get(level).personalComputersOf(network)) {
            if (Loaded.blockEntity(level, BlockPos.of(pc.pos())) instanceof AbstractComputerBlockEntity computer) {
                final WirelessLink link = computer.wirelessLink(level);
                if (link != null) {
                    out.merge(link.point(), 1, Integer::sum);
                }
            }
        }
        return out;
    }
}
