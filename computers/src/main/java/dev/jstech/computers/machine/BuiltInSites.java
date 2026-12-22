/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.vm.program.HttpDelivery;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The websites a server's own software answers, not a program of the player's: a service that keeps a site of its
 * own, as OpenSouk does (computers/docs/design/teracoin.md). A request that reaches such a server on a port no program
 * of it holds is answered by the service, after the way's ticks, as any other answer.
 */
public final class BuiltInSites {

    private static final List<ISite> SITES = new CopyOnWriteArrayList<>();

    private BuiltInSites() {
    }

    /** Adds a service's site, once, from the mod's constructor. */
    public static void register(final ISite site) {
        SITES.add(site);
    }

    /** What the first service of {@code host} that keeps a site answers, or null when none does. */
    @Nullable
    static HttpDelivery answer(final ServerLevel level, final NetworkHosts.Host host, final int port,
                               final String method, final String target, final List<String> headers,
                               final String body) {
        for (final ISite site : SITES) {
            final HttpDelivery answered = site.answer(level, host, port, method, target, headers, body);
            if (answered != null) {
                return answered;
            }
        }
        return null;
    }

    /** A service's site: what it answers to a request reaching {@code host}, or null when it keeps none there. */
    @FunctionalInterface
    public interface ISite {

        @Nullable
        HttpDelivery answer(ServerLevel level, NetworkHosts.Host host, int port, String method, String target,
                            List<String> headers, String body);
    }
}
