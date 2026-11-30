/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.operation.payload.portable.PortableWifiPayload;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.wireless.AccessPoints;
import dev.jstech.computers.wireless.KnownWifi;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A device's Wi-Fi (computers/docs/design/wireless.md), as a phone's is: the networks in reach, each by the name its
 * Network Manager gave it, with a lock where it asks for a password; a device joins one its player picks, giving the
 * password once, and from then on joins it by itself whenever it is in reach, until the network's password changes.
 */
public final class PortableWifi {

    /* What each player's game was last told of each device's Wi-Fi, so it is told again only when that changes. */
    private static final Map<ServerPlayer, Map<UUID, PortableWifiPayload>> TOLD = new WeakHashMap<>();

    private PortableWifi() {
    }

    /**
     * The access point the device in {@code stack} joins at {@code pos}: the nearest of a Wi-Fi it knows, with the
     * password that still opens it; null when it knows none in reach.
     */
    @Nullable
    public static AccessPointBlockEntity knownInReach(final ServerLevel level, final BlockPos pos,
                                                      final ItemStack stack) {
        final List<KnownWifi> known = stack.getOrDefault(ComputingComponents.KNOWN_WIFI.get(), List.of());
        if (known.isEmpty()) {
            return null;
        }
        for (final AccessPointBlockEntity point : AccessPoints.reaching(level, pos)) {
            if (knows(level.getServer(), known, point.serving())) {
                return point;
            }
        }
        return null;
    }

    /** Tells the player's game the Wi-Fi networks in reach of the device, when that changed or {@code always}. */
    static void tell(final ServerPlayer player, final ServerLevel level, final ItemStack stack, final UUID device,
                     final boolean always) {
        send(player, new PortableWifiPayload(device, inReach(level, player.blockPosition(), stack), ""), always);
    }

    /**
     * Joins the device to the Wi-Fi of {@code network}, in reach, with {@code password}: remembered with the
     * password, so the device joins it by itself from then on. A password that does not open it is said so; a known
     * network is joined with the password the device keeps when none is given.
     */
    static void join(final ServerPlayer player, final ServerLevel level, final ItemStack stack,
                     final PortableModel model, final UUID device, final String network, final String password) {
        final NetworkUuid wanted = NetworkUuid.parse(network).orElse(null);
        if (wanted == null || AccessPoints.reaching(level, player.blockPosition()).stream()
                .noneMatch(point -> wanted.equals(point.serving()))) {
            return;
        }
        final MinecraftServer server = level.getServer();
        final List<KnownWifi> known = new ArrayList<>(stack.getOrDefault(ComputingComponents.KNOWN_WIFI.get(),
                List.of()));
        final String given = password.isEmpty() ? keptPassword(known, network) : password;
        if (!NetworkWifi.of(server, wanted).lets(given)) {
            send(player, new PortableWifiPayload(device, inReach(level, player.blockPosition(), stack), network),
                    true);
            return;
        }
        // The one picked last comes first: it is the one joined when several known ones are in reach.
        known.removeIf(one -> one.network().equals(network));
        known.addFirst(new KnownWifi(network, given));
        while (known.size() > KnownWifi.MOST) {
            known.removeLast();
        }
        stack.set(ComputingComponents.KNOWN_WIFI.get(), List.copyOf(known));
        Portables.join(level, player, stack, model, device, level.getGameTime());
        tell(player, level, stack, device, true);
    }

    /* Every Wi-Fi network in reach of {@code pos}, once each, the strongest first. */
    private static List<PortableWifiPayload.Network> inReach(final ServerLevel level, final BlockPos pos,
                                                            final ItemStack stack) {
        final MinecraftServer server = level.getServer();
        final List<KnownWifi> known = stack.getOrDefault(ComputingComponents.KNOWN_WIFI.get(), List.of());
        final PortableLink link = stack.get(ComputingComponents.PORTABLE_LINK.get());
        final Map<NetworkUuid, PortableWifiPayload.Network> out = new LinkedHashMap<>();
        for (final AccessPointBlockEntity point : AccessPoints.reaching(level, pos)) {
            final NetworkUuid network = point.serving();
            if (network == null || out.containsKey(network)) {
                continue;
            }
            final NetworkWifi.Wifi wifi = NetworkWifi.of(server, network);
            final boolean connected = link != null && link.network().equals(ShortId.of(network.asString()));
            out.put(network, new PortableWifiPayload.Network(network.asString(), wifi.name(), wifi.asks(),
                    point.signalPercent(pos), knows(server, known, network), connected));
        }
        return List.copyOf(out.values());
    }

    /* Whether the device knows the Wi-Fi of {@code network} with a password that still opens it. */
    private static boolean knows(final MinecraftServer server, final List<KnownWifi> known,
                                 @Nullable final NetworkUuid network) {
        if (network == null) {
            return false;
        }
        final String id = network.asString();
        for (final KnownWifi one : known) {
            if (one.network().equals(id)) {
                return NetworkWifi.of(server, network).lets(one.password());
            }
        }
        return false;
    }

    /* The password the device keeps for {@code network}; empty for none. */
    private static String keptPassword(final List<KnownWifi> known, final String network) {
        for (final KnownWifi one : known) {
            if (one.network().equals(network)) {
                return one.password();
            }
        }
        return "";
    }

    private static void send(final ServerPlayer player, final PortableWifiPayload payload, final boolean always) {
        final Map<UUID, PortableWifiPayload> told = TOLD.computeIfAbsent(player, any -> new HashMap<>());
        if (!always && payload.equals(told.get(payload.device()))) {
            return;
        }
        told.put(payload.device(), payload);
        PacketDistributor.sendToPlayer(player, payload);
    }
}
