/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wireless;

import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Wi-Fi a phone, a tablet or a computer with a Wi-Fi card sees and joins (computers/docs/design/wireless.md): the
 * networks in reach, each by the name its Network Manager gave it; a device joins only one it was picked for, giving
 * the password once, and from then on joins it by itself whenever it is in reach, until the network's password
 * changes. What it remembers is a list of {@link KnownWifi}, the one picked last first.
 */
public final class WifiReach {

    private WifiReach() {
    }

    /**
     * The access point a device remembering {@code known} joins at {@code pos}: the nearest of a Wi-Fi it knows, with
     * the password that still opens it; null when it knows none in reach.
     */
    @Nullable
    public static AccessPointBlockEntity knownInReach(final ServerLevel level, final BlockPos pos,
                                                      final List<KnownWifi> known) {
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

    /**
     * Every Wi-Fi network in reach of {@code pos}, once each, the strongest first, with whether the device remembering
     * {@code known} knows it and whether it is on it now ({@code connected}).
     */
    public static List<WifiInReach> inReach(final ServerLevel level, final BlockPos pos, final List<KnownWifi> known,
                                            final Predicate<NetworkUuid> connected) {
        final MinecraftServer server = level.getServer();
        final Map<NetworkUuid, WifiInReach> out = new LinkedHashMap<>();
        for (final AccessPointBlockEntity point : AccessPoints.reaching(level, pos)) {
            final NetworkUuid network = point.serving();
            if (network == null || out.containsKey(network)) {
                continue;
            }
            final NetworkWifi.Wifi wifi = NetworkWifi.of(server, network);
            out.put(network, new WifiInReach(network.asString(), wifi.name(), wifi.asks(), point.signalPercent(pos),
                    knows(server, known, network), connected.test(network)));
        }
        return List.copyOf(out.values());
    }

    /** Whether the Wi-Fi of {@code network} has an access point reaching {@code pos}. */
    public static boolean reachable(final ServerLevel level, final BlockPos pos, final NetworkUuid network) {
        for (final AccessPointBlockEntity point : AccessPoints.reaching(level, pos)) {
            if (network.equals(point.serving())) {
                return true;
            }
        }
        return false;
    }

    /** Whether {@code known} holds the Wi-Fi of {@code network} with a password that still opens it. */
    public static boolean knows(final MinecraftServer server, final List<KnownWifi> known,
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

    /** The password {@code known} keeps for {@code network}; empty for none. */
    public static String keptPassword(final List<KnownWifi> known, final String network) {
        for (final KnownWifi one : known) {
            if (one.network().equals(network)) {
                return one.password();
            }
        }
        return "";
    }

    /**
     * The password that joins {@code network} for a device remembering {@code known} when it is given {@code given}:
     * the one given, or the one kept when none is; null when that does not open it.
     */
    @Nullable
    public static String opening(final MinecraftServer server, final List<KnownWifi> known, final NetworkUuid network,
                                 final String given) {
        final String password = given.isEmpty() ? keptPassword(known, network.asString()) : given;
        return NetworkWifi.of(server, network).lets(password) ? password : null;
    }

    /** {@code known} with {@code network} remembered first, with its password, and no more than it keeps. */
    public static List<KnownWifi> remembered(final List<KnownWifi> known, final String network,
                                             final String password) {
        final List<KnownWifi> out = new ArrayList<>(known);
        // The one picked last comes first: it is the one joined when several known ones are in reach.
        out.removeIf(one -> one.network().equals(network));
        out.addFirst(new KnownWifi(network, password));
        while (out.size() > KnownWifi.MOST) {
            out.removeLast();
        }
        return List.copyOf(out);
    }
}
