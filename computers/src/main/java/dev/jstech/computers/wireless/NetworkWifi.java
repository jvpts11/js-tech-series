/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wireless;

import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Each network's Wi-Fi, as its Network Manager sets it (computers/docs/design/wireless.md): the name every access
 * point of the network carries, the password, and whether it asks for it. A device picks a Wi-Fi by its name in its
 * own settings, as at home, giving the password once, and joins it by itself from then on. A network never set is an
 * open Wi-Fi named after the network.
 */
public final class NetworkWifi extends SavedData {

    private final Map<NetworkUuid, Wifi> settings = new HashMap<>();

    /** The longest a Wi-Fi's name and its password run. */
    public static final int MOST_NAME = 32;
    public static final int MOST_PASSWORD = 32;
    private static final String DATA_NAME = "jsc_network_wifi";
    private static final String NETWORKS = "Networks";
    private static final String NETWORK = "Network";
    private static final String NAME = "Name";
    private static final String PASSWORD = "Password";
    private static final String ASKS = "Asks";

    public NetworkWifi() {
    }

    /**
     * One network's Wi-Fi.
     *
     * @param name     what it is called on every device in reach
     * @param password what joining it takes, when it asks
     * @param asks     whether it asks for the password; an open Wi-Fi lets anyone in reach join
     */
    public record Wifi(String name, String password, boolean asks) {

        /** Whether {@code given} lets a device join it: any password for an open one, its own otherwise. */
        public boolean lets(final String given) {
            return !asks || password.equals(given);
        }
    }

    /** The server's settings. */
    public static NetworkWifi get(final MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(NetworkWifi::new, NetworkWifi::load), DATA_NAME);
    }

    /** The Wi-Fi of {@code network}: as its Network Manager set it, or open and named after the network. */
    public static Wifi of(final MinecraftServer server, final NetworkUuid network) {
        final Wifi set = get(server).settings.get(network);
        if (set != null) {
            return set;
        }
        final String called = NetworkNames.of(server, network).orElse("");
        return new Wifi(clip((called.isEmpty() ? "Wi-Fi " + ShortId.of(network.asString()) : called + " Wi-Fi"),
                MOST_NAME), "", false);
    }

    /** Sets the Wi-Fi of {@code network}; a blank name keeps the one it had. */
    public static Wifi set(final MinecraftServer server, final NetworkUuid network, final String name,
                           final String password, final boolean asks) {
        final Wifi was = of(server, network);
        final String kept = clip(name.strip(), MOST_NAME);
        final Wifi now = new Wifi(kept.isEmpty() ? was.name() : kept, clip(password, MOST_PASSWORD),
                asks && !password.isEmpty());
        final NetworkWifi store = get(server);
        store.settings.put(network, now);
        store.setDirty();
        return now;
    }

    /** Lets {@code network}'s Wi-Fi go, as a network that is gone leaves nothing behind. */
    public static void forget(final MinecraftServer server, final NetworkUuid network) {
        final NetworkWifi store = get(server);
        if (store.settings.remove(network) != null) {
            store.setDirty();
        }
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final ListTag list = new ListTag();
        settings.forEach((network, wifi) -> {
            final CompoundTag entry = new CompoundTag();
            entry.putString(NETWORK, network.asString());
            entry.putString(NAME, wifi.name());
            entry.putString(PASSWORD, wifi.password());
            entry.putBoolean(ASKS, wifi.asks());
            list.add(entry);
        });
        tag.put(NETWORKS, list);
        return tag;
    }

    private static NetworkWifi load(final CompoundTag tag, final HolderLookup.Provider registries) {
        final NetworkWifi out = new NetworkWifi();
        for (final Tag element : tag.getList(NETWORKS, Tag.TAG_COMPOUND)) {
            final CompoundTag entry = (CompoundTag) element;
            NetworkUuid.parse(entry.getString(NETWORK)).ifPresent(network -> out.settings.put(network,
                    new Wifi(entry.getString(NAME), entry.getString(PASSWORD), entry.getBoolean(ASKS))));
        }
        return out;
    }

    private static String clip(final String text, final int most) {
        return text.length() <= most ? text : text.substring(0, most);
    }
}
