/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.persistence;

import com.mojang.serialization.Codec;
import dev.jstech.core.JsCore;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/**
 * The names players give their data networks, kept with the world as a state of the whole server, by each network's
 * id: read wherever the network is seen from, as a federated network sees another's, whether its machines are loaded
 * or not. A network with no name is known by its id alone.
 */
public final class NetworkNames {

    /** The longest name a network takes, in characters. */
    public static final int MOST = 32;

    private static final Codec<Map<NetworkUuid, String>> CODEC = Codec.unboundedMap(
            UUIDUtil.STRING_CODEC.xmap(NetworkUuid::new, NetworkUuid::value), Codec.STRING);
    /** The names, by network. */
    public static final ServerState<Map<NetworkUuid, String>> NAMES = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "network_names"), CODEC,
                    Map.<NetworkUuid, String>of())
            .fileName("jstech_network_names")
            .server();

    private NetworkNames() {
    }

    /** The name of {@code network}, if it has one. */
    public static Optional<String> of(final MinecraftServer server, final NetworkUuid network) {
        return Optional.ofNullable(NAMES.get(server).get(network));
    }

    /**
     * Names {@code network} {@code name}, trimmed and cut to {@link #MOST} characters; a blank name takes its name
     * away. Says the name it took, empty when it has none now.
     */
    public static String set(final MinecraftServer server, final NetworkUuid network, final String name) {
        final String kept = clean(name);
        NAMES.update(server, names -> {
            final Map<NetworkUuid, String> out = new LinkedHashMap<>(names);
            if (kept.isEmpty()) {
                out.remove(network);
            } else {
                out.put(network, kept);
            }
            return Map.copyOf(out);
        });
        return kept;
    }

    /** {@code name} as a network keeps it: trimmed, with no control characters, and no longer than {@link #MOST}. */
    public static String clean(final String name) {
        final String plain = name.replaceAll("\\p{Cntrl}", "").strip();
        return plain.length() <= MOST ? plain : plain.substring(0, MOST).strip();
    }
}
