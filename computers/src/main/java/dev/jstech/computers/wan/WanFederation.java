/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The federations of one world as its WAN Gateway Computers say they stand: each gateway, every tick, publishes the
 * side of each of its links that federates two networks, and a side not said again since the tick before is gone. Never
 * saved: the gateways say it all again as soon as they run.
 */
public final class WanFederation {

    /* Each side published, by the world its gateway stands in, its gateway and port, with the tick it was said on. */
    private final Map<SideKey, Published> sides = new HashMap<>();
    /* This world, which a gateway of its own stands in. */
    private final ResourceKey<Level> here;
    /*
     * The graph of the sides standing, worked out when first asked for after they changed: a gateway saying again
     * the side it said the tick before changes nothing, so a world whose links hold keeps its graph and its searches.
     */
    @Nullable
    private FederationGraph graph;
    private long sweptAt = Long.MIN_VALUE;

    /* Per world, held only as long as the world itself. */
    private static final Map<ServerLevel, WanFederation> BY_LEVEL = new WeakHashMap<>();
    /* A side said this tick or the one before stands: the gateways tick in no set order. */
    private static final long STANDS_FOR = 1L;

    private WanFederation(final ResourceKey<Level> here) {
        this.here = here;
    }

    /** The federations of {@code level}. */
    public static WanFederation of(final ServerLevel level) {
        return BY_LEVEL.computeIfAbsent(level, key -> new WanFederation(key.dimension()));
    }

    /** {@code edge}, of a gateway of this world, stands this tick, {@code now}. */
    public void publish(final FederationEdge edge, final long now) {
        publish(edge, here, now);
    }

    /**
     * {@code edge}, of a gateway standing in {@code world}, stands this tick, {@code now}: a link between dimensions
     * publishes its far side here too, and a gateway there may stand where one of this world does.
     */
    public void publish(final FederationEdge edge, final ResourceKey<Level> world, final long now) {
        final Published before = sides.put(new SideKey(world, edge.gateway(), edge.port()), new Published(edge, now));
        if (before == null || !before.edge().equals(edge)) {
            graph = null;
        }
    }

    /** The side of the gateway of this world at {@code gateway} on port {@code port} is down. */
    public void withdraw(final long gateway, final int port) {
        withdraw(here, gateway, port);
    }

    /** The side of the gateway standing in {@code world} at {@code gateway} on port {@code port} is down. */
    public void withdraw(final ResourceKey<Level> world, final long gateway, final int port) {
        if (sides.remove(new SideKey(world, gateway, port)) != null) {
            graph = null;
        }
    }

    /** The federations standing at {@code now}. */
    public FederationGraph graph(final long now) {
        if (sweptAt != now) {
            sweptAt = now;
            if (sides.values().removeIf(side -> side.at() < now - STANDS_FOR)) {
                graph = null;
            }
        }
        if (graph == null) {
            final List<FederationEdge> standing = new ArrayList<>(sides.size());
            for (final Published side : sides.values()) {
                standing.add(side.edge());
            }
            graph = new FederationGraph(standing);
        }
        return graph;
    }

    /** The way from {@code from} to {@code to} at {@code now}, or empty when there is none it may take. */
    public Optional<FederationPath> path(final NetworkUuid from, final NetworkUuid to, final long now) {
        return graph(now).path(from, to);
    }

    /** Every network {@code from} reaches at {@code now}, the nearest first. */
    public List<FederationPath> reachable(final NetworkUuid from, final long now) {
        return graph(now).reachable(from);
    }

    /**
     * Every network {@code from} reaches at {@code now} that lets it do {@code right}, in the order of this network's
     * ports, port 1 first, and on one port the nearest first: the order in which its orders take and keep things.
     */
    public List<FederationPath> granting(final NetworkUuid from, final WanRight right, final long now) {
        final List<FederationPath> out = new ArrayList<>();
        for (final FederationPath path : inPortOrder(from, now)) {
            if (path.allows(right)) {
                out.add(path);
            }
        }
        return out;
    }

    /** Every network {@code from} reaches at {@code now}, in the order of its ports; on one port the nearest first. */
    public List<FederationPath> inPortOrder(final NetworkUuid from, final long now) {
        final List<FederationPath> out = new ArrayList<>(reachable(from, now));
        out.sort(Comparator.comparingInt((FederationPath path) -> path.out().getFirst().port())
                .thenComparingInt(FederationPath::hops));
        return out;
    }

    /**
     * What the network at the far end of {@code path} is called where a player sees it: by the name its players gave
     * it, or, for one they named nothing, by the gateway the line ends in.
     */
    public static String farNetworkName(final ServerLevel level, final FederationPath path) {
        return NetworkNames.of(level.getServer(), path.target()).orElseGet(() -> farName(level, path));
    }

    /**
     * The gateway the line of {@code path} ends in, by its name; empty while its chunk is not loaded. A call's far
     * end is a modem, so there it is the network's own name.
     */
    public static String farName(final ServerLevel level, final FederationPath path) {
        final FederationEdge last = path.out().getLast();
        if (last.byTelephone()) {
            // A call ends in a modem, not a gateway: the network is known by its own name.
            return NetworkNames.of(level.getServer(), path.target()).orElse("");
        }
        return farGatewayName(level, last);
    }

    /** The name of the gateway at the far end of {@code edge}, in whichever dimension its network stands. */
    public static String farGatewayName(final ServerLevel level, final FederationEdge edge) {
        return gatewayName(DataWires.homeOf(level, edge.to()), edge.farGateway());
    }

    /** The name of the WAN Gateway Computer at {@code pos}, or empty when none is loaded there. */
    public static String gatewayName(final ServerLevel level, final long pos) {
        return Loaded.blockEntity(level, BlockPos.of(pos)) instanceof WanGatewayBlockEntity gateway
                ? gateway.displayName() : "";
    }

    /* A gateway's port, and the world the gateway stands in. */
    private record SideKey(ResourceKey<Level> world, long gateway, int port) {
    }

    private record Published(FederationEdge edge, long at) {
    }
}
