/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.hardware.WifiCardSpec;
import dev.jstech.computers.program.cli.ICliWifi;
import dev.jstech.computers.wireless.KnownWifi;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.computers.wireless.WifiJoin;
import dev.jstech.computers.wireless.WpaPsk;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * A computer's Wi-Fi card on the server, for its commands (computers/docs/design/wireless.md): what is in reach,
 * joining a network by its name (with its password, or with the WPA key a configuration holds), the radio, and the
 * networks it remembers. Machines with no card, or that are not computers, have none of it.
 */
final class ServerCliWifi {

    /* The channels 2.4 GHz Wi-Fi keeps apart, which an access point takes one of. */
    private static final int[] CHANNELS = {1, 6, 11};

    private ServerCliWifi() {
    }

    static boolean card(final BlockEntity host) {
        return cardOf(host) != null;
    }

    static String standard(final BlockEntity host) {
        final WifiCardSpec card = cardOf(host);
        return card == null ? "" : card.standard().cardName();
    }

    static List<ICliWifi.Wifi> inReach(final BlockEntity host, final ServerLevel level) {
        if (!(host instanceof AbstractComputerBlockEntity computer)) {
            return List.of();
        }
        final List<ICliWifi.Wifi> out = new ArrayList<>();
        for (final WifiInReach network : computer.wifiInReach(level)) {
            out.add(new ICliWifi.Wifi(network.name(), network.secured(), network.signal(), network.known(),
                    network.connected(), bssid(network.network()), channel(network.network())));
        }
        return out;
    }

    static WifiJoin join(final BlockEntity host, final ServerLevel level, final String name, final String password) {
        final NetworkUuid network = named(host, level, name);
        if (network == null || !(host instanceof AbstractComputerBlockEntity computer)) {
            return WifiJoin.OUT_OF_REACH;
        }
        return computer.joinWifi(level, network, password, true);
    }

    /**
     * Joins the network called {@code name} with the key a configuration holds: an open network with any, a secured
     * one only when {@code psk} is the key its own password makes, as WPA checks it.
     */
    static WifiJoin joinByKey(final BlockEntity host, final ServerLevel level, final String name, final String psk) {
        final NetworkUuid network = named(host, level, name);
        if (network == null || !(host instanceof AbstractComputerBlockEntity computer)) {
            return WifiJoin.OUT_OF_REACH;
        }
        final NetworkWifi.Wifi wifi = NetworkWifi.of(level.getServer(), network);
        if (wifi.asks() && !WpaPsk.matches(psk, wifi.password(), name)) {
            return WifiJoin.REFUSED;
        }
        return computer.joinWifi(level, network, wifi.asks() ? wifi.password() : "", true);
    }

    static boolean radio(final BlockEntity host) {
        return host instanceof AbstractComputerBlockEntity computer && computer.wifiCard() != null
                && computer.wifiRadio();
    }

    static void setRadio(final BlockEntity host, final boolean on) {
        if (host instanceof AbstractComputerBlockEntity computer && computer.wifiCard() != null) {
            computer.setWifiRadio(on);
        }
    }

    @Nullable
    static ICliWifi.Wifi on(final BlockEntity host, final ServerLevel level) {
        for (final ICliWifi.Wifi network : inReach(host, level)) {
            if (network.connected()) {
                return network;
            }
        }
        return null;
    }

    static List<String> remembered(final BlockEntity host, final ServerLevel level) {
        if (!(host instanceof AbstractComputerBlockEntity computer)) {
            return List.of();
        }
        final List<String> out = new ArrayList<>();
        for (final KnownWifi known : computer.knownWifi()) {
            NetworkUuid.parse(known.network()).ifPresent(id -> out.add(NetworkWifi.of(level.getServer(), id).name()));
        }
        return out;
    }

    @Nullable
    private static WifiCardSpec cardOf(final BlockEntity host) {
        return host instanceof AbstractComputerBlockEntity computer ? computer.wifiCard() : null;
    }

    /* The network in reach called {@code name}, the strongest of that name; null for none. */
    @Nullable
    private static NetworkUuid named(final BlockEntity host, final ServerLevel level, final String name) {
        if (!(host instanceof AbstractComputerBlockEntity computer)) {
            return null;
        }
        for (final WifiInReach network : computer.wifiInReach(level)) {
            if (network.name().equals(name)) {
                return NetworkUuid.parse(network.network()).orElse(null);
            }
        }
        return null;
    }

    /* An access point's hardware address, made from its network's id: a locally administered one, as a 02 says. */
    private static String bssid(final String network) {
        final int hash = network.hashCode();
        return String.format(Locale.ROOT, "02:1a:%02x:%02x:%02x:%02x", hash >>> 24 & 0xFF, hash >>> 16 & 0xFF,
                hash >>> 8 & 0xFF, hash & 0xFF);
    }

    private static int channel(final String network) {
        return CHANNELS[Math.floorMod(network.hashCode(), CHANNELS.length)];
    }
}
