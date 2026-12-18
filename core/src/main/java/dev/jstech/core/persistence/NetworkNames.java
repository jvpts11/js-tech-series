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
import org.jetbrains.annotations.ApiStatus;

/**
 * The names players give their data networks, kept with the world as a state of the whole server, by each network's
 * id: read wherever the network is seen from, as a federated network sees another's, whether its machines are loaded
 * or not. A network with no name is known by its id alone.
 *
 * <p>Names are unique on the server: two names that read the same once their case, accents, spaces and signs are set
 * aside ({@link NetworkNameKey}) are one name, and the second network asking for it is refused. That lets the key be
 * the network's own domain, the server being its only registry (computers/docs/design/internet.md).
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

    /**
     * What naming a network came to: the name it holds now, and, when the name asked was refused, the network that
     * already holds it.
     */
    @ApiStatus.Experimental
    public record Naming(String name, Optional<NetworkUuid> takenBy) {

        /** Whether the name asked was refused, held by another network. */
        public boolean refused() {
            return takenBy.isPresent();
        }
    }

    /** The name of {@code network}, if it has one. */
    public static Optional<String> of(final MinecraftServer server, final NetworkUuid network) {
        return Optional.ofNullable(NAMES.get(server).get(network));
    }

    /**
     * Names {@code network} {@code name}, trimmed and cut to {@link #MOST} characters; a blank name takes its name
     * away. A name another network holds, as {@link NetworkNameKey} reads names, is refused and the network keeps the
     * one it had.
     */
    @ApiStatus.Experimental
    public static Naming name(final MinecraftServer server, final NetworkUuid network, final String name) {
        final String kept = clean(name);
        final Optional<NetworkUuid> holder = holder(server, kept).filter(other -> !other.equals(network));
        if (holder.isPresent()) {
            return new Naming(of(server, network).orElse(""), holder);
        }
        NAMES.update(server, names -> {
            final Map<NetworkUuid, String> out = new LinkedHashMap<>(names);
            if (kept.isEmpty()) {
                out.remove(network);
            } else {
                out.put(network, kept);
            }
            return Map.copyOf(out);
        });
        return new Naming(kept, Optional.empty());
    }

    /** The network holding {@code name}, as {@link NetworkNameKey} reads names, if one does. */
    @ApiStatus.Experimental
    public static Optional<NetworkUuid> holder(final MinecraftServer server, final String name) {
        final String wanted = NetworkNameKey.of(name);
        if (wanted.isEmpty()) {
            return Optional.empty();
        }
        for (final Map.Entry<NetworkUuid, String> entry : NAMES.get(server).entrySet()) {
            if (NetworkNameKey.of(entry.getValue()).equals(wanted)) {
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }

    /** Lets {@code network}'s name go, free for any other network: what a network that is gone leaves. */
    @ApiStatus.Experimental
    public static void forget(final MinecraftServer server, final NetworkUuid network) {
        if (NAMES.get(server).containsKey(network)) {
            NAMES.update(server, names -> {
                final Map<NetworkUuid, String> out = new LinkedHashMap<>(names);
                out.remove(network);
                return Map.copyOf(out);
            });
        }
    }

    /** {@code name} as a network keeps it: trimmed, with no control characters, and no longer than {@link #MOST}. */
    public static String clean(final String name) {
        final String plain = name.replaceAll("\\p{Cntrl}", "").strip();
        return plain.length() <= MOST ? plain : plain.substring(0, MOST).strip();
    }

}
