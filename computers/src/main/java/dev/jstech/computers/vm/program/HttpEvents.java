/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Turns the HTTP requests that arrive at a program's served ports into calls of its routes' handlers
 * (computers/docs/design/internet.md). A path with no route is answered 404 and a method a path does not take 405, by
 * the server itself as a web framework answers them; a HEAD takes the GET route's handler; an OPTIONS with no route is
 * answered with the methods the path takes; and plain HTTP sent to an HTTPS port is answered 400, as a web server says
 * so.
 */
final class HttpEvents {

    private final ProgramEvents events;
    private final ProgramHttp http;
    private final Heap heap;
    private final ProgramIdentity identity;

    private static final String HEAD = "HEAD";
    private static final String GET = "GET";
    private static final String OPTIONS = "OPTIONS";
    private static final String TEXT_PLAIN = "Content-Type: text/plain";

    HttpEvents(final Process process, final ProgramEvents events) {
        this.events = events;
        this.http = process.http();
        this.heap = process.heap0();
        this.identity = process.identity();
    }

    /** Hands the request to its route's handler, or answers it at once; see {@link HttpDelivery}. */
    HttpDelivery deliver(final int port, final long id, final String method, final String target,
                         final List<String> headers, final String body, final String remote, final boolean secure) {
        final ProgramHttp.Server server = this.http.server(port);
        final HttpDelivery refused = refusal(server, secure);
        if (refused != null) {
            return refused;
        }
        final String path = HttpRoutes.pathOf(target);
        final Choice choice = choose(server, method, HttpRoutes.segments(path));
        if (choice.route() == null) {
            return unrouted(method, choice.allowed());
        }
        final long bytes = HttpObjects.REQUEST_BYTES + Heap.sizeOfText(target) + Heap.sizeOfText(body)
                + Heap.sizeOfText(remote) + texts(headers);
        final boolean queued = this.events.offer(choice.route().handler(), bytes, () -> List.of(HttpObjects.request(
                this.heap, id, method, path, HttpRoutes.queryOf(target), headers, body, remote, choice.params())));
        return queued ? HttpDelivery.TO_HANDLER : new HttpDelivery(503, List.of(TEXT_PLAIN),
                "503 Service Unavailable");
    }

    /*
     * Why the request is answered before any route is looked at, or null when it goes on: nothing serves the port, the
     * program has stopped, or the request is HTTPS to plain HTTP or the other way round.
     */
    private HttpDelivery refusal(final ProgramHttp.Server server, final boolean secure) {
        if (this.identity.over() || server == null) {
            return new HttpDelivery(HttpDelivery.NOT_SERVED, List.of(), "");
        }
        if (secure && !server.secure()) {
            return new HttpDelivery(HttpDelivery.WRONG_VERSION, List.of(), "");
        }
        if (!secure && server.secure()) {
            return new HttpDelivery(400, List.of(TEXT_PLAIN),
                    "400 Bad Request: The plain HTTP request was sent to HTTPS port");
        }
        return null;
    }

    /*
     * The route that takes the request, with the parameters its path gives, and every method the path's routes take.
     * A HEAD falls back on the GET route, but a route set for HEAD itself comes before it.
     */
    private static Choice choose(final ProgramHttp.Server server, final String method, final List<String> path) {
        final Set<String> allowed = new LinkedHashSet<>();
        ProgramHttp.Route chosen = null;
        Map<String, String> params = Map.of();
        for (final ProgramHttp.Route route : server.routes()) {
            final Map<String, String> matched = HttpRoutes.match(route.segments(), path);
            if (matched == null) {
                continue;
            }
            allowed.add(route.method());
            final boolean takes = route.method().equals(method) || HEAD.equals(method) && GET.equals(route.method());
            if (takes && (chosen == null || route.method().equals(method))) {
                chosen = route;
                params = matched;
            }
        }
        return new Choice(chosen, params, allowed);
    }

    /* What a request no route takes is answered: nothing at that path, or the methods that path takes. */
    private static HttpDelivery unrouted(final String method, final Set<String> allowed) {
        if (allowed.isEmpty()) {
            return new HttpDelivery(404, List.of(TEXT_PLAIN), "404 Not Found");
        }
        final String allow = "Allow: " + String.join(", ", allowed);
        if (OPTIONS.equals(method)) {
            return new HttpDelivery(204, List.of(allow), "");
        }
        return new HttpDelivery(405, List.of(allow, TEXT_PLAIN), "405 Method Not Allowed");
    }

    private static long texts(final List<String> texts) {
        long bytes = 0L;
        for (final String text : texts) {
            bytes += Heap.sizeOfText(text);
        }
        return bytes;
    }

    /* The route a request goes to, null for none; the parameters its path gives; every method the path takes. */
    private record Choice(ProgramHttp.Route route, Map<String, String> params, Set<String> allowed) {
    }
}
