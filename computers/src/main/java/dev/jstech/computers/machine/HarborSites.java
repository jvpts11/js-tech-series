/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.vm.program.HttpDelivery;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What the network registry's own images answer on the ports their containers publish
 * (computers/docs/design/virtual-machines.md): the shop its stock, Beacon the machines it watches, the mirror its
 * packages and the cluster's agent its health, each read from the network as it is now. An image a player built
 * answers with its own program.
 */
public final class HarborSites {

    /* What each image answers a path with, by its name. */
    private static final Map<String, IPage> PAGES = Map.of("webshop", HarborSites::shop, "beacon",
            HarborSites::beacon, "mirror", HarborSites::mirror, "helmsman-agent", HarborSites::agent);
    private static final String HTML = "Content-Type: text/html";
    private static final String JSON = "Content-Type: application/json";
    private static final String PLAIN = "Content-Type: text/plain";
    /* The most items the shop's page lists. */
    private static final int MOST_ITEMS = 40;

    private HarborSites() {
    }

    /** Lets the containers answer, once, from the mod's constructor. */
    public static void listen() {
        BuiltInSites.register(HarborSites::answer);
    }

    @Nullable
    private static HttpDelivery answer(final ServerLevel level, final NetworkHosts.Host host, final int port,
                                       final String method, final String target, final List<String> headers,
                                       final String body) {
        final IOsHost machine = host.osHost().orElse(null);
        if (machine == null) {
            return null;
        }
        final String outside = port + ":";
        for (final Container container : Harbor.containers(machine)) {
            if (!container.running() || container.own() || !container.ports().startsWith(outside)) {
                continue;
            }
            final IPage page = PAGES.get(container.image().substring(0, container.image().indexOf(':')));
            final int question = target.indexOf('?');
            final String path = question < 0 ? target : target.substring(0, question);
            final HttpDelivery answered = page == null ? null : host.inShell(level, shell ->
                    page.answer(new Asked(level, machine.networkUuid(), shell, container.name()), path)).orElse(null);
            return answered != null ? answered : new HttpDelivery(404, List.of(HTML), page("404 Not Found",
                    "<p>" + escape(container.name()) + " has no " + escape(path) + ".</p>"));
        }
        return null;
    }

    @Nullable
    private static HttpDelivery shop(final Asked asked, final String path) {
        final List<ICliComputer.StoredItem> stock = asked.shell().query(null, "", MOST_ITEMS);
        if (path.equals("/stock")) {
            final StringBuilder json = new StringBuilder("{");
            for (final ICliComputer.StoredItem one : stock) {
                json.append(json.length() > 1 ? ", " : "").append('"').append(one.id()).append("\": ")
                        .append(one.quantity());
            }
            return new HttpDelivery(200, List.of(JSON), json.append('}').toString());
        }
        if (!path.equals("/")) {
            return null;
        }
        final StringBuilder rows = new StringBuilder("<table><tr><th>Item</th><th>In stock</th></tr>");
        for (final ICliComputer.StoredItem one : stock) {
            rows.append("<tr><td>").append(escape(one.name().english())).append("</td><td>").append(one.quantity())
                    .append("</td></tr>");
        }
        return new HttpDelivery(200, List.of(HTML), page(asked.container(), rows.append("</table>").toString()));
    }

    @Nullable
    private static HttpDelivery beacon(final Asked asked, final String path) {
        if (!path.equals("/") && !path.equals("/metrics")) {
            return null;
        }
        final StringBuilder out = new StringBuilder("# TYPE up gauge\n");
        for (final NetworkHosts.Host host : asked.network() == null ? List.<NetworkHosts.Host>of()
                : NetworkHosts.on(asked.level(), asked.network())) {
            out.append("up{machine=\"").append(host.hostname()).append("\"} ")
                    .append(host.osHost().filter(IOsHost::isRunning).isPresent() ? 1 : 0).append('\n');
        }
        return new HttpDelivery(200, List.of(PLAIN), out.toString());
    }

    @Nullable
    private static HttpDelivery mirror(final Asked asked, final String path) {
        if (!path.equals("/") && !path.equals("/packages")) {
            return null;
        }
        final StringBuilder out = new StringBuilder();
        for (final ICliComputer.PackageInfo one : asked.shell().packagesAvailable()) {
            out.append(one.name().toLowerCase(Locale.ROOT)).append('\n');
        }
        return new HttpDelivery(200, List.of(PLAIN), out.toString());
    }

    @Nullable
    private static HttpDelivery agent(final Asked asked, final String path) {
        return path.equals("/") || path.equals("/healthz") ? new HttpDelivery(200, List.of(PLAIN), "ok\n") : null;
    }

    private static String page(final String title, final String body) {
        return "<html><head><title>" + escape(title) + "</title></head><body><h1>" + escape(title) + "</h1>" + body
                + "</body></html>";
    }

    private static String escape(final String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** What an image answers a path with, or null for a path it does not have. */
    @FunctionalInterface
    private interface IPage {

        @Nullable
        HttpDelivery answer(Asked asked, String path);
    }

    /* Who is asked: the container, and its machine's shell and network. */
    private record Asked(ServerLevel level, @Nullable NetworkUuid network, ServerCliComputer shell,
                         String container) {
    }
}
