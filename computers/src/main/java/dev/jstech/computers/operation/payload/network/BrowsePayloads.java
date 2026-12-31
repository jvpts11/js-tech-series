/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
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
        // A browser on a monitor in the world shows its page to whoever passes, so it may be asked for from there.
        ComputerAccess.accept(registrar, BrowsePayload.Fetch.TYPE, BrowsePayload.Fetch.STREAM_CODEC,
                ComputerAccess.machineOrFaceWhen(BrowsePayload.Fetch::hostPos, asked -> GET.equals(asked.method())),
                BrowsePayloads::fetch);
        registrar.playToClient(BrowsePayload.TYPE, BrowsePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> BrowserWindows.accept(payload)));
        registrar.playToClient(BrowsePicturePayload.TYPE, BrowsePicturePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> BrowserWindows.accept(payload)));
    }

    /** The window a page is fetched for: the page itself, and what it shows as that comes. */
    @FunctionalInterface
    public interface IWindow {

        /** The page came, or why it did not. */
        void page(BrowsePayload page);

        /** One of its pictures came. */
        default void picture(final BrowsePicturePayload picture) {
        }

        /** The window of {@code player}'s game. */
        static IWindow of(final ServerPlayer player) {
            return new IWindow() {
                @Override
                public void page(final BrowsePayload page) {
                    PacketDistributor.sendToPlayer(player, page);
                }

                @Override
                public void picture(final BrowsePicturePayload picture) {
                    PacketDistributor.sendToPlayer(player, picture);
                }
            };
        }
    }

    private static void fetch(final BrowsePayload.Fetch fetch, final ServerPlayer player, final ServerLevel level) {
        if (!(Hosts.at(level, fetch.hostPos()) instanceof IOsHost host)) {
            return;
        }
        // A server's management controller answers on its own, whether the server is on or not.
        final Optional<HttpUrl> url = HttpUrl.parse(fetch.url());
        if (url.isPresent()) {
            final Optional<ServerControllers.Found> controller = ServerControllers.find(level, host, url.get().host());
            if (controller.isPresent()) {
                final ServerControllers.State state = ServerControllers.stateOf(level, controller.get());
                PacketDistributor.sendToPlayer(player, pageOf(fetch, fetch.url(), new HttpAnswer(200,
                        List.of("Content-Type: text/html"), controllerPage(state), HttpRefusal.NONE, ""), 1));
                return;
            }
        }
        final MachineServices services = host.services();
        visit(services == null ? null : services.http(), level.getServer(), fetch, IWindow.of(player));
    }

    /**
     * Asks for the page {@code fetch} names through {@code http}, following its redirects, and hands what comes back
     * to {@code to}; with no {@code http} (the machine off, the portable on no network), at once that it is on none.
     */
    public static void visit(@Nullable final IHttpRequester http, final MinecraftServer server,
                             final BrowsePayload.Fetch fetch, final IWindow to) {
        if (http == null) {
            to.page(pageOf(fetch, fetch.url(), HttpAnswer.refused(HttpRefusal.NO_NETWORK, ""), 0));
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
                + "</p><p>" + standing(state) + "</p></body></html>";
    }

    /* How the server stands, in the page's words: on only once its system is up. */
    private static String standing(final ServerControllers.State state) {
        return switch (state.screen()) {
            case DARK -> "Off";
            case CLOSING -> "Closing down";
            case SELF_TEST, BOOT_MENU, STARTING -> "Starting";
            case NO_SYSTEM -> "On: no system";
            case UP -> "On: " + state.os();
            case SETUP -> "On: setup";
        };
    }

    /* What the window is sent for an answer to {@code url}. */
    private static BrowsePayload pageOf(final BrowsePayload.Fetch fetch, final String url, final HttpAnswer answer,
                                        final int took) {
        final boolean secure = answer.answered() && fetch.verify() && url.toLowerCase(Locale.ROOT)
                .startsWith("https://");
        return new BrowsePayload(fetch.hostPos(), fetch.window(), url, answer.status(), answer.headers(),
                answer.body(), answer.refusal().serializedName(), answer.error(), secure, took);
    }

    /* The host of {@code url} in small letters, or empty when it is none. */
    private static String hostOf(final String url) {
        return HttpUrl.parse(url).map(at -> at.host().toLowerCase(Locale.ROOT)).orElse("");
    }

    /*
     * One page asked for: its request, and the next for each redirect, until an answer that is not one. A cookie an
     * answer on the way sets is kept for its host, as a browser keeps it: it goes with the next request there, and to
     * the window with the page, without which a login that answers with a redirect would never be remembered.
     */
    private static final class Visit {

        private final PageExtras extras;
        private final BrowsePayload.Fetch fetch;
        private final IHttpRequester http;
        private final MinecraftServer server;
        private final int started;
        /* The Set-Cookie line each cookie last came in, by its host and its name. */
        private final Map<String, Map<String, String>> cookies = new HashMap<>();

        private static final String COOKIE = "cookie";
        private static final String SET_COOKIE = "set-cookie";

        private Visit(final IWindow to, final BrowsePayload.Fetch fetch, final IHttpRequester http,
                      final MinecraftServer server, final int started) {
            this.extras = new PageExtras(http, fetch, to);
            this.fetch = fetch;
            this.http = http;
            this.server = server;
            this.started = started;
        }

        private void go(final String method, final String url, final String body, final int redirects) {
            http.requestFor(answer -> arrived(method, url, answer, redirects), method, url, body,
                    redirects == 0 ? fetch.headers() : headersTo(url, !body.isEmpty()), fetch.verify());
        }

        /*
         * What goes with a request a redirect led to: what the window sent, but for what was the first host's alone or
         * described a body no longer sent, and the cookies that host has now.
         */
        private List<String> headersTo(final String url, final boolean sendsBody) {
            final String host = hostOf(url);
            final boolean home = host.equals(hostOf(fetch.url()));
            final Map<String, String> sent = new LinkedHashMap<>();
            final List<String> out = new ArrayList<>();
            for (final String header : fetch.headers()) {
                final String name = nameOf(header);
                if (name.equals(COOKIE)) {
                    if (home) {
                        for (final String pair : header.substring(header.indexOf(':') + 1).split(";")) {
                            sent.put(pair.split("=", 2)[0].strip(), pair.strip());
                        }
                    }
                } else if ((sendsBody || !name.startsWith("content-")) && (home || !name.equals("authorization"))
                        && !name.equals("host")) {
                    out.add(header);
                }
            }
            cookies.getOrDefault(host, Map.of()).forEach((name, line) -> sent.put(name, pairOf(line)));
            if (!sent.isEmpty()) {
                out.add("Cookie: " + String.join("; ", sent.values()));
            }
            return out;
        }

        /* The page as the window gets it, the cookies its host set on the way before the answer's own headers. */
        private HttpAnswer withCookies(final String url, final HttpAnswer answer) {
            final Map<String, String> lines = new LinkedHashMap<>(cookies.getOrDefault(hostOf(url), Map.of()));
            for (final String header : answer.headers()) {
                if (nameOf(header).equals(SET_COOKIE)) {
                    lines.remove(cookieOf(header));
                }
            }
            if (lines.isEmpty()) {
                return answer;
            }
            final List<String> headers = new ArrayList<>(lines.values());
            headers.addAll(answer.headers());
            return new HttpAnswer(answer.status(), headers, answer.body(), answer.refusal(), answer.error());
        }

        /* A header's name in small letters, or empty for a line that is none. */
        private static String nameOf(final String header) {
            final int colon = header.indexOf(':');
            return colon <= 0 ? "" : header.substring(0, colon).strip().toLowerCase(Locale.ROOT);
        }

        /* The {@code name=value} a Set-Cookie line sets. */
        private static String pairOf(final String line) {
            return line.substring(line.indexOf(':') + 1).split(";", 2)[0].strip();
        }

        /* The name of the cookie a Set-Cookie line sets. */
        private static String cookieOf(final String line) {
            return pairOf(line).split("=", 2)[0].strip();
        }

        private void arrived(final String method, final String url, final HttpAnswer answer, final int redirects) {
            final String location = HttpRoutes.headerValue(answer.headers(), "Location");
            final Optional<HttpUrl> next = redirects < MOST_REDIRECTS && REDIRECTS.contains(answer.status())
                    && !location.isBlank() ? HttpUrl.parse(url).flatMap(at -> at.resolve(location))
                    : Optional.empty();
            if (next.isPresent()) {
                for (final String header : answer.headers()) {
                    if (nameOf(header).equals(SET_COOKIE) && !cookieOf(header).isEmpty()) {
                        cookies.computeIfAbsent(hostOf(url), host -> new LinkedHashMap<>())
                                .put(cookieOf(header), header);
                    }
                }
                // a 303, and a 301 or 302 after a POST, are followed with a GET, as browsers do
                final boolean keep = answer.status() == 307 || answer.status() == 308 || GET.equals(method);
                go(keep ? method : GET, next.get().text(), keep ? fetch.body() : "", redirects + 1);
                return;
            }
            extras.complete(pageOf(fetch, url, withCookies(url, answer), server.getTickCount() - started));
        }
    }
}
