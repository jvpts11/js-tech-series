/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.PortableItems;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.NetworkManagerApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.wireless.AccessPoints;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.computers.wireless.WirelessLink;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Comparator;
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

    /* The battery of a computer, which has none. */
    private static final int MAINS = -1;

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
        final List<NetworkWirelessPayload.Device> devices = devices(level, network);
        final Map<String, Integer> onEach = new HashMap<>();
        devices.forEach(device -> onEach.merge(device.point(), 1, Integer::sum));
        final List<NetworkWirelessPayload.Point> points = new ArrayList<>();
        for (final AccessPointBlockEntity point : AccessPoints.on(level, network)) {
            final String name = AccessPointBlockEntity.hostname(point.nodeUuid());
            points.add(new NetworkWirelessPayload.Point(name, point.getBlockPos(),
                    EraCodecs.placeOf(point.standard().era()), point.standard().reachBlocks(),
                    onEach.getOrDefault(name, 0), point.isOn()));
        }
        return new NetworkWirelessPayload(mainframe.hostAddress(), wifi.name(), wifi.password(), wifi.asks(), points,
                devices);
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

    /* What is on the network through its access points: phones, tablets and computers with a card, the nearest first. */
    private static List<NetworkWirelessPayload.Device> devices(final ServerLevel level, final NetworkUuid network) {
        final List<NetworkWirelessPayload.Device> out = new ArrayList<>();
        for (final PortableLinks.Joined joined : PortableLinks.on(level, network)) {
            out.add(device(level, joined.holder() + " ("
                            + PortableItems.item(joined.model()).getDescription().getString() + ")",
                    NetworkPayloads.kindOf(joined.model()), joined.model().era().id(), joined.link(),
                    joined.at(), joined.battery()));
        }
        for (final NetworkSystem.PersonalComputerNode pc : NetworkSystem.get(level).personalComputersOf(network)) {
            if (Loaded.blockEntity(level, BlockPos.of(pc.pos())) instanceof AbstractComputerBlockEntity computer) {
                final WirelessLink link = computer.wirelessLink(level);
                if (link != null) {
                    out.add(device(level, NetworkLookup.nameOf(computer), NetworkNodeInfo.KIND_PC,
                            computer.displayEra().id(), link, computer.getBlockPos(), MAINS));
                }
            }
        }
        out.sort(Comparator.comparing(NetworkWirelessPayload.Device::point)
                .thenComparingInt(NetworkWirelessPayload.Device::blocks));
        return out;
    }

    /* How far it is is measured where both stand in the world: a carousel's or a ship's blocks are kept far from it. */
    private static NetworkWirelessPayload.Device device(final ServerLevel level, final String name, final int kind,
                                                        final String era, final WirelessLink link,
                                                        final BlockPos at, final int battery) {
        final double blocks = AccessPointBlockEntity.inWorld(level, at)
                .distanceTo(AccessPointBlockEntity.inWorld(level, link.point()));
        return new NetworkWirelessPayload.Device(name, kind, era, AccessPointBlockEntity.hostname(link.pointNode()),
                (int) Math.round(blocks), (int) link.speed().itemsPerTick(), battery);
    }
}
