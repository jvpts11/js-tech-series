/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.PortRoutes;
import dev.jstech.computers.machine.BuiltInSites;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.vm.program.HttpDelivery;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * KnotHub on the servers that run it: a service of the server whose site answers the server's web ports while no
 * program of the server holds them. A remote is an address of it, reached as any site is, by the server's name, through
 * its network's DNS and across federations; a browser that reaches it draws its pages.
 */
public final class KnotService {

    /** The header KnotHub's answers carry, which tells a browser to draw its pages. */
    public static final String HEADER = "X-KnotHub";
    private static final int HTTP = 80;
    private static final int HTTPS = 443;

    private KnotService() {
    }

    /** Lets KnotHub answer the web ports of the servers that run it, once, from the mod's constructor. */
    public static void listen() {
        BuiltInSites.register(KnotService::answer);
    }

    /** A server running KnotHub: the block holding it and its place there, and its network. */
    public record Site(ServerLevel level, IServerHost holder, int slot, NetworkUuid network) {

        /** What it keeps. */
        public KnotHub hub() {
            return this.holder.knotAt(this.slot);
        }

        /** Writes down what changed, on the server that keeps it. */
        public void changed() {
            this.holder.flushServices(this.slot);
        }

        /** What the server goes by on its network. */
        public String hostname() {
            return this.holder.asUnit(this.slot, this.holder::hostname);
        }

        /** The server as a machine of its own. */
        public IOsHost machine() {
            return this.holder.unitHost(this.slot);
        }
    }

    /** What asking for a remote's address came to: the hub and the repository's path there, or why not. */
    public record Reached(@Nullable Site site, KnotPath path, @Nullable Lost why) {
    }

    /** Why a remote was not reached. */
    public enum Lost {
        BAD_ADDRESS,
        NO_HUB,
        NO_REPOSITORY
    }

    /** The hub of the server in place {@code slot} of {@code holder}, when it runs one, up. */
    public static Optional<Site> of(final ServerLevel level, final IServerHost holder, final int slot) {
        if (!holder.serviceUp(slot, Programs.KNOT_HUB) || !holder.unitRunning(slot) || holder.knotAt(slot) == null) {
            return Optional.empty();
        }
        final IOsHost unit = holder.unitHost(slot);
        final NetworkUuid network = unit == null ? null : unit.networkUuid();
        return network == null ? Optional.empty() : Optional.of(new Site(level, holder, slot, network));
    }

    /**
     * The hub {@code machine} reaches at {@code urlHost}: the way its HTTP would go there, through both ends'
     * firewalls, landing on a server that runs one.
     */
    public static Optional<Site> reached(final ServerLevel level, final IOsHost machine, final String urlHost,
                                         final int port) {
        final NetworkUuid network = machine.networkUuid();
        final NodeUuid node = machine.nodeUuid();
        if (network == null || node == null) {
            return Optional.empty();
        }
        final Optional<NetworkHosts.Host> self = HostIndex.nodeOf(level, network, node);
        if (self.isEmpty()) {
            return Optional.empty();
        }
        final boolean wireless = machine instanceof BlockEntity block
                && block instanceof AbstractComputerBlockEntity computer && computer.wirelessLink(level) != null;
        final PortRoutes.Found found = PortRoutes.route(level, network, self.get(), wireless, urlHost, port,
                PortProtocol.TCP);
        return found.route() == null ? Optional.empty() : on(level, found.route().host());
    }

    /** The repository a remote's address says, as {@code machine} reaches it. */
    public static Reached remote(final ServerLevel level, final IOsHost machine, final String address) {
        final Optional<HttpUrl> url = HttpUrl.parse(address);
        final KnotPath path = url.map(one -> KnotPath.of(one.target())).orElse(KnotPath.of("/"));
        if (url.isEmpty() || path.repo().isEmpty()) {
            return new Reached(null, path, Lost.BAD_ADDRESS);
        }
        final Optional<Site> site = reached(level, machine, url.get().host(), url.get().port());
        return site.isEmpty() ? new Reached(null, path, Lost.NO_HUB) : new Reached(site.get(), path, null);
    }

    /**
     * The hub nearest a network: its own first, then the nearest across a federation, whose port says whether this
     * network may look at it and send to it.
     */
    @Nullable
    public static Near nearest(final ServerLevel level, @Nullable final NetworkUuid network) {
        if (network == null) {
            return null;
        }
        final Near own = near(level, network, "", true, true);
        if (own != null) {
            return own;
        }
        for (final FederationPath path : WanFederation.of(level).reachable(network, level.getGameTime())) {
            final Near far = near(level, path.target(), WanFederation.farNetworkName(level, path),
                    path.allows(WanRight.SEE), path.allows(WanRight.SEND));
            if (far != null) {
                return far;
            }
        }
        return null;
    }

    /** What the port of the network a hub is on lets another do there. */
    public record Rights(boolean see, boolean send) {
    }

    /** What {@code to} lets {@code from} do: anything within one network, what its port says across a federation. */
    public static Rights rights(final ServerLevel level, @Nullable final NetworkUuid from, final NetworkUuid to) {
        if (to.equals(from)) {
            return new Rights(true, true);
        }
        if (from != null) {
            for (final FederationPath path : WanFederation.of(level).reachable(from, level.getGameTime())) {
                if (path.target().equals(to)) {
                    return new Rights(path.allows(WanRight.SEE), path.allows(WanRight.SEND));
                }
            }
        }
        return new Rights(false, false);
    }

    /** A hub found by its network: that network's name (empty for one's own), and what its port lets through. */
    public record Near(Site site, String network, boolean see, boolean send) {
    }

    @Nullable
    private static Near near(final ServerLevel level, final NetworkUuid network, final String name, final boolean see,
                             final boolean send) {
        final ServerServices.Host host = ServerServices.find(level, network, Programs.KNOT_HUB);
        return host == null ? null : of(level, host.holder(), host.slot())
                .map(site -> new Near(site, name, see, send)).orElse(null);
    }

    private static Optional<Site> on(final ServerLevel level, final NetworkHosts.Host host) {
        return host.guest() != null || !(host.block() instanceof IServerHost holder) ? Optional.empty()
                : of(level, holder, host.slot());
    }

    /*
     * What the hub answers on its web ports: its open repositories as the small pages of a phone, for whatever draws no
     * site, with the header that has a computer's browser draw it as KnotHub.
     */
    @Nullable
    private static HttpDelivery answer(final ServerLevel level, final NetworkHosts.Host host, final int port,
                                       final String method, final String target, final List<String> headers,
                                       final String body) {
        final Optional<Site> site = port == HTTP || port == HTTPS ? on(level, host) : Optional.empty();
        if (site.isEmpty()) {
            return null;
        }
        final KnotPath path = KnotPath.of(target);
        final KnotHub hub = site.get().hub();
        final KnotHub.Repo repo = path.repo().isEmpty() ? null : hub.repo(path.owner(), path.repo());
        // Who asks is not said by HTTP alone, so what is not open to anybody is not there.
        final boolean missing = path.page() == KnotPath.Page.MISSING || !path.repo().isEmpty()
                && (repo == null || !repo.open());
        return new HttpDelivery(missing ? 404 : 200, List.of("Content-Type: text/html", HEADER + ": 1"),
                KnotPages.html(path, hub, repo != null && repo.open() ? repo : null));
    }
}
