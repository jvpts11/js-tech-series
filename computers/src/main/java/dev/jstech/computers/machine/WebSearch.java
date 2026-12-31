/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.HttpHeaders;
import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.internet.MosaikPages;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.SearchPages;
import dev.jstech.computers.internet.web.HtmlReader;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.internet.web.WebPage;
import dev.jstech.computers.vm.program.HttpDelivery;
import dev.jstech.computers.vm.program.HttpRoutes;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;

/**
 * The sites every network finds with no machine of its own behind them (computers/docs/design/internet.md): Doodle, the
 * search engine, and the home of Mosaik, which lists what the network has. Asked for either, the front page of each site
 * of the network is asked for what it says, as a visitor would, and that is kept a while, so asking again bothers
 * nobody. A machine that takes one of the names for itself answers in its place.
 */
final class WebSearch {

    /** The most sites asked. */
    private static final int MOST_SITES = 64;
    /** For how long what a site said is taken as still so. */
    private static final int KEPT_TICKS = 1200;
    private static final int MOST_WORDS = 4000;
    private static final String GET = "GET";
    private static final String HTML = "Content-Type: text/html";
    private static final String ASKED = "q";
    private static final Map<NetworkUuid, Map<String, Kept>> KNOWN = new HashMap<>();

    private WebSearch() {
    }

    /** Asks for a page the way the caller's own requests go. */
    @FunctionalInterface
    interface IAsk {

        void get(String url, HttpAnswer.IReceiver receiver);
    }

    /** Whether a name nobody on the network answers to is one of these sites'. */
    static boolean named(final String host) {
        return SearchPages.HOST.equalsIgnoreCase(host) || MosaikPages.HOST.equalsIgnoreCase(host);
    }

    /** What is answered to {@code to}, handed to {@code out} once every site that had to be asked has answered. */
    static void answer(final ServerLevel level, final NetworkUuid network, final HttpUrl to, final IAsk ask,
                       final Consumer<HttpDelivery> out) {
        if (!needsSites(to)) {
            out.accept(page(to, List.of()));
            return;
        }
        final int now = level.getServer().getTickCount();
        final Map<String, Kept> known = KNOWN.computeIfAbsent(network, key -> new HashMap<>());
        final List<String> hosts = new ArrayList<>();
        final List<String> unknown = new ArrayList<>();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            if (hosts.size() >= MOST_SITES || host.hostname().isBlank() || !host.running()) {
                continue;
            }
            final HttpDelivery built = BuiltInSites.answer(level, host, HttpUrl.HTTP_PORT, GET, "/", List.of(), "");
            if (built != null) {
                known.put(host.hostname(), new Kept(read(host.hostname(), built.body()), now));
            } else if (!listens(host)) {
                continue;
            } else if (!known.containsKey(host.hostname()) || known.get(host.hostname()).at() + KEPT_TICKS < now) {
                unknown.add(host.hostname());
            }
            hosts.add(host.hostname());
        }
        final int[] left = {unknown.size()};
        if (left[0] == 0) {
            out.accept(page(to, sites(hosts, known)));
            return;
        }
        for (final String host : unknown) {
            ask.get("http://" + host + "/", answer -> {
                known.put(host, new Kept(read(host, answer.status() == 200 ? answer.body() : ""), now));
                left[0]--;
                if (left[0] == 0) {
                    out.accept(page(to, sites(hosts, known)));
                }
            });
        }
    }

    /** The page for a caller that cannot wait: what is known by now, a site not asked yet by its name. */
    static HttpDelivery atOnce(final ServerLevel level, final NetworkUuid network, final HttpUrl to,
                               final IAsk ask) {
        final HttpDelivery[] whole = new HttpDelivery[1];
        answer(level, network, to, ask, page -> whole[0] = page);
        if (whole[0] != null) {
            return whole[0];
        }
        return page(to, sites(HostIndex.hostsOf(level, network).stream().filter(WebSearch::listens)
                .map(NetworkHosts.Host::hostname).toList(), KNOWN.getOrDefault(network, Map.of())));
    }

    /** The world closed: nothing is known of its sites any more. */
    static void clear() {
        KNOWN.clear();
    }

    private static boolean needsSites(final HttpUrl to) {
        return MosaikPages.HOST.equalsIgnoreCase(to.host()) ? MosaikPages.listsSites(HttpRoutes.pathOf(to.target()))
                : !asked(to).isBlank();
    }

    private static String asked(final HttpUrl to) {
        return HttpRoutes.queryValue(HttpRoutes.queryOf(to.target()), ASKED);
    }

    private static boolean listens(final NetworkHosts.Host host) {
        final MachinePrograms programs = PortService.programsOf(host);
        return programs != null && programs.portTaken(HttpUrl.HTTP_PORT, false, 0);
    }

    private static List<SearchPages.Site> sites(final List<String> hosts, final Map<String, Kept> known) {
        return hosts.stream().map(host -> known.containsKey(host) ? known.get(host).site()
                : new SearchPages.Site(host, "", "")).toList();
    }

    private static HttpDelivery page(final HttpUrl to, final List<SearchPages.Site> sites) {
        final String body = MosaikPages.HOST.equalsIgnoreCase(to.host())
                ? MosaikPages.page(HttpRoutes.pathOf(to.target()), sites) : SearchPages.page(asked(to), sites);
        return new HttpDelivery(200, HttpHeaders.withLength(List.of(HTML), body), body);
    }

    /* What a front page says, its words in one line. */
    private static SearchPages.Site read(final String host, final String html) {
        if (html.isBlank()) {
            return new SearchPages.Site(host, "", "");
        }
        final WebPage page = HtmlReader.read(html);
        final StringBuilder words = new StringBuilder();
        for (final WebInline inline : page.inlines()) {
            if (inline instanceof WebInline.Span span && words.length() < MOST_WORDS) {
                words.append(span.text()).append(' ');
            }
        }
        return new SearchPages.Site(host, page.title(), words.toString().strip().replaceAll("\\s+", " "));
    }

    /* A site as it was when it was last asked, and when that was. */
    private record Kept(SearchPages.Site site, int at) {
    }
}
