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
import dev.jstech.computers.wireless.KnownWifi;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.computers.wireless.WifiReach;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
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
        return WifiReach.knownInReach(level, pos, known(stack));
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
        if (wanted == null || !WifiReach.reachable(level, player.blockPosition(), wanted)) {
            return;
        }
        final List<KnownWifi> known = known(stack);
        final String opening = WifiReach.opening(level.getServer(), known, wanted, password);
        if (opening == null) {
            send(player, new PortableWifiPayload(device, inReach(level, player.blockPosition(), stack), network),
                    true);
            return;
        }
        stack.set(ComputingComponents.KNOWN_WIFI.get(), WifiReach.remembered(known, network, opening));
        Portables.join(level, player, stack, model, device, level.getGameTime());
        tell(player, level, stack, device, true);
    }

    /* Every Wi-Fi network in reach of {@code pos}, once each, the strongest first. */
    private static List<WifiInReach> inReach(final ServerLevel level, final BlockPos pos, final ItemStack stack) {
        // Asked of the links, not of the item, which only has the name the network is shown by.
        final UUID device = Portables.id(stack);
        final PortableLinks.Joined joined = device == null ? null : PortableLinks.of(level, device);
        return WifiReach.inReach(level, pos, known(stack),
                network -> joined != null && network.equals(joined.network()));
    }

    private static List<KnownWifi> known(final ItemStack stack) {
        return stack.getOrDefault(ComputingComponents.KNOWN_WIFI.get(), List.of());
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
