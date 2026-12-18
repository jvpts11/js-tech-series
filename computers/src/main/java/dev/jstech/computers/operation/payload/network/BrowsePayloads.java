/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.web.BrowserWindows;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.internet.HttpRefusal;
import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.machine.HttpAnswer;
import dev.jstech.computers.machine.IHttpRequester;
import dev.jstech.computers.machine.MachineServices;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.remote.ServerControllers;
import dev.jstech.computers.vm.program.HttpRoutes;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * A window's pages on the server (computers/docs/design/internet.md): a browser or Postie asks, the computer it runs
 * on makes the request through its own network, firewall and trust, the redirects are followed as a browser follows
 * them, and the answer goes back to the window that asked.
 */
public final class BrowsePayloads {

    /** The most redirects a page is followed through before the browser gives up on it. */
    public static final int MOST_REDIRECTS = 5;
    private static final Set<Integer> REDIRECTS = Set.of(301, 302, 303, 307, 308);
    private static final String GET = "GET";
    /** What every server's management controller calls itself. */
    public static final String CONTROLLER_TITLE = "Dwell RAC";

    private BrowsePayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, BrowsePayload.Fetch.TYPE, BrowsePayload.Fetch.STREAM_CODEC,
                ComputerAccess.machine(BrowsePayload.Fetch::hostPos), BrowsePayloads::fetch);
        registrar.playToClient(BrowsePayload.TYPE, BrowsePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> BrowserWindows.accept(payload)));
    }

    private static void fetch(final BrowsePayload.Fetch fetch, final ServerPlayer player, final ServerLevel level) {
        if (!(Hosts.at(level, fetch.hostPos()) instanceof IOsHost host)) {
            return;
        }
        // A server's management controller answers on its own, whether the server is on or not.
        final Optional<HttpUrl> url = HttpUrl.parse(fetch.url());
        if (url.isPresent() && host instanceof AbstractComputerBlockEntity from) {
            final Optional<ServerControllers.Found> controller = ServerControllers.find(level, from, url.get().host());
            if (controller.isPresent()) {
                final ServerControllers.State state = ServerControllers.stateOf(level, controller.get());
                PacketDistributor.sendToPlayer(player, pageOf(fetch, fetch.url(), new HttpAnswer(200,
                        List.of("Content-Type: text/html"), controllerPage(state), HttpRefusal.NONE, ""), 1));
                return;
            }
        }
        final MachineServices services = host.services();
        visit(services == null ? null : services.http(), level.getServer(), fetch,
                page -> PacketDistributor.sendToPlayer(player, page));
    }

    /**
     * Asks for the page {@code fetch} names through {@code http}, following its redirects, and hands what comes back
     * to {@code to}; with no {@code http} (the machine off, the portable on no network), at once that it is on none.
     */
    public static void visit(@Nullable final IHttpRequester http, final MinecraftServer server,
                             final BrowsePayload.Fetch fetch, final Consumer<BrowsePayload> to) {
        if (http == null) {
            to.accept(pageOf(fetch, fetch.url(), HttpAnswer.refused(HttpRefusal.NO_NETWORK, ""), 0));
            return;
        }
        new Visit(to, fetch, http, server, server.getTickCount()).go(fetch.method(), fetch.url(), fetch.body(), 0);
    }

    /*
     * A controller's page as plain HTML, for whatever reads it as a page; the browsers draw it as the controller's
     * own (computers/docs/design/programs.md).
     */
    private static String controllerPage(final ServerControllers.State state) {
        return "<html><head><title>" + CONTROLLER_TITLE + " - " + state.hostname() + "</title></head><body><h1>"
                + state.name() + " (" + state.hostname() + ")</h1><p>" + state.mgmt() + " " + state.address()
                + "</p><p>" + (state.running() ? "On: " + state.os() : state.powered() ? "Starting" : "Off")
                + "</p></body></html>";
    }

    /* What the window is sent for an answer to {@code url}. */
    private static BrowsePayload pageOf(final BrowsePayload.Fetch fetch, final String url, final HttpAnswer answer,
                                        final int took) {
        final boolean secure = answer.answered() && fetch.verify() && url.toLowerCase(Locale.ROOT)
                .startsWith("https://");
        return new BrowsePayload(fetch.hostPos(), fetch.window(), url, answer.status(), answer.headers(),
                answer.body(), answer.refusal().serializedName(), answer.error(), secure, took);
    }

    /* One page asked for: its request, and the next for each redirect, until an answer that is not one. */
    private record Visit(Consumer<BrowsePayload> to, BrowsePayload.Fetch fetch, IHttpRequester http,
                         MinecraftServer server, int started) {

        private void go(final String method, final String url, final String body, final int redirects) {
            http.requestFor(answer -> arrived(method, url, answer, redirects), method, url, body,
                    redirects == 0 ? fetch.headers() : List.of(), fetch.verify());
        }

        private void arrived(final String method, final String url, final HttpAnswer answer, final int redirects) {
            final String location = HttpRoutes.headerValue(answer.headers(), "Location");
            final Optional<HttpUrl> next = redirects < MOST_REDIRECTS && REDIRECTS.contains(answer.status())
                    && !location.isBlank() ? HttpUrl.parse(url).flatMap(at -> at.resolve(location))
                    : Optional.empty();
            if (next.isPresent()) {
                // a 303, and a 301 or 302 after a POST, are followed with a GET, as browsers do
                final boolean keep = answer.status() == 307 || answer.status() == 308 || GET.equals(method);
                go(keep ? method : GET, next.get().text(), keep ? fetch.body() : "", redirects + 1);
                return;
            }
            to.accept(pageOf(fetch, url, answer, server.getTickCount() - started));
        }
    }
}
