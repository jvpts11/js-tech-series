/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.wireless.AccessPoints;
import dev.jstech.computers.wireless.KnownWifi;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.computers.wireless.WifiJoin;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * A device's Wi-Fi in a test: a device joins only the Wi-Fi it was joined to before, as a phone does, so a test about
 * what a joined device does has its player pick, once, every Wi-Fi in reach, with the password it asks.
 */
public final class TestWifi {

    private TestWifi() {
    }

    /** The device in {@code player}'s hands, or inventory, is joined once to every Wi-Fi in reach of them. */
    public static void pickInReach(final ServerPlayer player, final ItemStack device) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        final List<KnownWifi> known = new ArrayList<>(device.getOrDefault(ComputingComponents.KNOWN_WIFI.get(),
                List.of()));
        for (final AccessPointBlockEntity point : AccessPoints.reaching(level, player.blockPosition())) {
            final NetworkUuid network = point.serving();
            if (network != null && known.stream().noneMatch(one -> one.network().equals(network.asString()))) {
                known.add(new KnownWifi(network.asString(), NetworkWifi.of(level.getServer(), network).password()));
            }
        }
        device.set(ComputingComponents.KNOWN_WIFI.get(), List.copyOf(known));
    }

    /**
     * A computer with a Wi-Fi card is joined once to the strongest Wi-Fi in reach, with the password it asks, as its
     * player would pick it in its system; whether it now knows one, which it does not until an access point in reach
     * gives its network.
     */
    public static boolean pickInReach(final ServerLevel level, final AbstractComputerBlockEntity computer) {
        if (!computer.knownWifi().isEmpty()) {
            return true;
        }
        for (final WifiInReach network : computer.wifiInReach(level)) {
            final NetworkUuid id = NetworkUuid.parse(network.network()).orElse(null);
            if (id != null && computer.joinWifi(level, id, NetworkWifi.of(level.getServer(), id).password(), true)
                    == WifiJoin.JOINED) {
                return true;
            }
        }
        return false;
    }

    /**
     * Every portable {@code player} carries is joined once to every Wi-Fi in reach of them; whether each now knows one,
     * which it does not until an access point in reach gives its network.
     */
    public static boolean pickInReachForAll(final ServerPlayer player) {
        boolean all = true;
        for (final ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof PortableItem) {
                pickInReach(player, stack);
                all &= !stack.getOrDefault(ComputingComponents.KNOWN_WIFI.get(), List.of()).isEmpty();
            }
        }
        return all;
    }
}
