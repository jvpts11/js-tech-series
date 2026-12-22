/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.internet.CertificateBook;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkCertificates;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.PortRoutes;
import dev.jstech.computers.machine.BuiltInSites;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.vm.program.HttpDelivery;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * OpenSouk on the servers that run it (computers/docs/design/teracoin.md, "OpenSouk"): the marketplace is a service
 * of the server, set up and started as any other, and its site answers the server's web ports while no program of the
 * server holds them. It is reached by the server's name, through its network's DNS and across federations, as every
 * site; a browser that reaches it draws the site's pages, and the page's buttons go to the server that answered.
 */
public final class SoukService {

    /** The header OpenSouk's answers carry, which tells a browser to draw its pages. */
    public static final String HEADER = "X-OpenSouk";
    /** The web ports the site answers on. */
    public static final int HTTP = 80;
    public static final int HTTPS = 443;
    private static final SecureRandom RANDOM = new SecureRandom();

    private SoukService() {
    }

    /** Lets OpenSouk answer the web ports of the servers that run it, once, from the mod's constructor. */
    public static void listen() {
        BuiltInSites.register(SoukService::answer);
    }

    /** The site the server {@code host} keeps, when it is a server running OpenSouk, up. */
    public static Optional<Site> on(final ServerLevel level, final NetworkHosts.Host host) {
        if (host.guest() != null || !(host.block() instanceof IServerHost holder)) {
            return Optional.empty();
        }
        return of(level, holder, host.slot());
    }

    /** The site of the server in place {@code slot} of {@code holder}, when it runs OpenSouk, up. */
    public static Optional<Site> of(final ServerLevel level, final IServerHost holder, final int slot) {
        if (!holder.serviceUp(slot, Programs.OPENSOUK) || !holder.unitRunning(slot)) {
            return Optional.empty();
        }
        final IOsHost unit = holder.unitHost(slot);
        final NodeUuid node = unit == null ? null : unit.nodeUuid();
        final NetworkUuid network = unit == null ? null : unit.networkUuid();
        if (node == null || network == null) {
            return Optional.empty();
        }
        return Optional.of(new Site(level, holder, slot, node.value().toString(), network, node));
    }

    /**
     * The site a browser on {@code machine}, the block {@code block}, reaches at {@code urlHost}: the way its HTTP
     * would go there, through both ends' firewalls, landing on a server that runs OpenSouk.
     */
    public static Optional<Site> reached(final ServerLevel level, final IOsHost machine, final BlockEntity block,
                                         final String urlHost, final boolean secure) {
        final NetworkUuid network = machine.networkUuid();
        final NodeUuid node = machine.nodeUuid();
        if (network == null || node == null) {
            return Optional.empty();
        }
        final Optional<NetworkHosts.Host> self = HostIndex.nodeOf(level, network, node);
        if (self.isEmpty()) {
            return Optional.empty();
        }
        final boolean wireless = block instanceof AbstractComputerBlockEntity computer
                && computer.wirelessLink(level) != null;
        final PortRoutes.Found found = PortRoutes.route(level, network, self.get(), wireless, urlHost,
                secure ? HTTPS : HTTP, PortProtocol.TCP);
        return found.route() == null ? Optional.empty() : on(level, found.route().host());
    }

    /** The site of the server whose node is {@code id}, in whichever world it is, when it runs OpenSouk, up. */
    public static Optional<Site> byId(final MinecraftServer server, final String id) {
        final NodeUuid node;
        try {
            node = new NodeUuid(UUID.fromString(id));
        } catch (final IllegalArgumentException notANode) {
            return Optional.empty();
        }
        for (final ServerLevel level : server.getAllLevels()) {
            final NetworkSystem.ServerLocation where = NetworkSystem.get(level).locationOf(node).orElse(null);
            if (where != null) {
                return Loaded.blockEntity(level, BlockPos.of(where.rackPos())) instanceof IServerHost holder
                        ? of(level, holder, where.slot()) : Optional.empty();
            }
        }
        return Optional.empty();
    }

    /**
     * The site's state, with its escrow address made the first time: the address buyers pay and the site pays out
     * from, its key the site's alone.
     */
    public static SoukSite state(final MinecraftServer server, final Site site) {
        final SoukSite state = SoukState.of(server).site(site.id());
        if (state.escrow().isEmpty()) {
            final TeracoinState chain = TeracoinState.of(server);
            // It pays out every day from one address nobody can change, so it signs with ML-DSA from the start.
            final TeracoinChain.Keys keys = chain.chain().createWallet(RANDOM, true);
            chain.setDirty();
            state.useEscrow(keys.address(), keys.key());
        }
        SoukState.of(server).noteChanges();
        return state;
    }

    /**
     * The network whose authority vouches for {@code name} on the site's server, as a browser checking it reads it:
     * the site's network by the name its players gave it, or empty when its certificate is not valid for the name.
     */
    public static String certificate(final MinecraftServer server, final Site site, final String name) {
        if (NetworkCertificates.check(server, site.network(), name) != CertificateBook.Verdict.VALID) {
            return "";
        }
        return NetworkNames.of(server, site.network()).orElse(site.network().asString());
    }

    /*
     * What the site answers on its web ports: its page as plain HTML for whatever reads it as text, curl or a
     * program, with the header that has a browser draw it as OpenSouk.
     */
    @Nullable
    private static HttpDelivery answer(final ServerLevel level, final NetworkHosts.Host host, final int port,
                                       final String method, final String target, final List<String> headers,
                                       final String body) {
        if (port != HTTP && port != HTTPS) {
            return null;
        }
        final Optional<Site> site = on(level, host);
        if (site.isEmpty()) {
            return null;
        }
        final SoukSite state = state(level.getServer(), site.get());
        final SoukPath path = SoukPath.of(target);
        final StringBuilder html = new StringBuilder("<html><head><title>")
                .append(escape(SoukPages.title(path, state))).append("</title></head><body><h1>OpenSouk</h1><p>")
                .append(state.accounts().size()).append(" sellers, ").append(state.openListings())
                .append(" listings</p><ul>");
        for (final SoukSite.Listing listing : state.browse(path.page().kind(), path.query())) {
            html.append("<li>").append(escape(listing.title())).append(", ").append(Trc.format(listing.price()))
                    .append(" TRC, ").append(escape(listing.seller())).append("</li>");
        }
        html.append("</ul></body></html>");
        return new HttpDelivery(path.page() == SoukPath.Page.MISSING ? 404 : 200,
                List.of("Content-Type: text/html", HEADER + ": " + site.get().id()), html.toString());
    }

    private static String escape(final String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /**
     * A server running OpenSouk: its world, the block holding it and its place there, its site's id (the server's
     * node), its network and its node.
     */
    public record Site(ServerLevel level, IServerHost holder, int slot, String id, NetworkUuid network,
                       NodeUuid node) {

        /** The server as a machine of its own. */
        public IOsHost machine() {
            return holder.unitHost(slot);
        }

        /** What the server goes by on its network. */
        public String hostname() {
            return holder.asUnit(slot, holder::hostname);
        }

        /** The server's address on its network. */
        public String address() {
            return HostIndex.nodeOf(level, network, node).map(found -> found.address(level, network).ipv4()
                    .toString()).orElse("");
        }
    }
}
