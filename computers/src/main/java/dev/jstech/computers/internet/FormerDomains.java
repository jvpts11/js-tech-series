/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import com.mojang.serialization.Codec;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/**
 * The domains a network had by the names it went by before (computers/docs/design/internet.md). A network's own domain
 * is its name, so renaming it gives it another; the ones it had go on answering for it, and a site, a program or a
 * favourite that points at one still finds it, until another network takes that name.
 */
public final class FormerDomains {

    /** The most former domains kept of one network, the oldest going first. */
    public static final int MOST = 8;
    /** Every network's former domains, the newest last. */
    public static final ServerState<Map<NetworkUuid, List<String>>> FORMER = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "former_domains"),
                    Codec.unboundedMap(UUIDUtil.STRING_CODEC.xmap(NetworkUuid::new, NetworkUuid::value),
                            Codec.STRING.listOf()), Map.<NetworkUuid, List<String>>of())
            .fileName("jsc_former_domains")
            .server();

    private FormerDomains() {
    }

    /** The domains {@code network} had before its own of now. */
    public static List<String> of(final MinecraftServer server, final NetworkUuid network) {
        return FORMER.get(server).getOrDefault(network, List.of());
    }

    /** Names {@code network} {@code name} as {@link NetworkNames#name} does, keeping the domain it had until now. */
    public static NetworkNames.Naming rename(final MinecraftServer server, final NetworkUuid network,
                                             final String name) {
        final String before = NetworkDns.zone(server, network);
        final NetworkNames.Naming naming = NetworkNames.name(server, network, name);
        final String after = NetworkDns.zone(server, network);
        if (!after.equals(before)) {
            keep(server, network, before, after);
        }
        return naming;
    }

    private static void keep(final MinecraftServer server, final NetworkUuid network, final String before,
                             final String after) {
        final List<String> had = new ArrayList<>(of(server, network));
        // A name gone back to is the network's own again, and no former one.
        had.remove(before);
        had.remove(after);
        had.add(before);
        while (had.size() > MOST) {
            had.removeFirst();
        }
        FORMER.update(server, all -> {
            final Map<NetworkUuid, List<String>> out = new LinkedHashMap<>(all);
            out.put(network, List.copyOf(had));
            return Map.copyOf(out);
        });
    }
}
