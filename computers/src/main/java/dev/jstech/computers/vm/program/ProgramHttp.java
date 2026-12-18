/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A program's HTTP (computers/docs/design/internet.md): the ports it serves, each with its routes, and the calls its
 * threads wait on, each with the answer once it arrives.
 *
 * <p>The ports it serves and their routes come back with it from a save, as the ports it listens on do. A call it was
 * waiting on does not: the request went with the world, and the thread that waited is told it timed out.
 */
final class ProgramHttp {

    /** The ports the program serves, by their number. */
    private final Map<Integer, Server> servers = new LinkedHashMap<>();
    /** The request each thread waits on the answer to, by the thread's number. */
    private final Map<Integer, Long> waiting = new LinkedHashMap<>();
    /** The answers that arrived and are not read yet, by their request. */
    private final Map<Long, Reply> replies = new LinkedHashMap<>();

    /** The key a save writes a route under, its parts apart: port, secure, method, path. */
    static final char KEY_PART = '\u001f';

    /** A port the program serves: whether it is HTTPS, and its routes in the order they were set. */
    static final class Server {

        private final boolean secure;
        private final List<Route> routes = new ArrayList<>();

        Server(final boolean secure) {
            this.secure = secure;
        }

        /** Whether it serves HTTPS. */
        boolean secure() {
            return this.secure;
        }

        /** Its routes, in the order they were set. */
        List<Route> routes() {
            return List.copyOf(this.routes);
        }
    }

    /**
     * A route: the method it answers, its path with its {@code {name}} parameters, who answers, and the path's
     * segments, broken once when it is set rather than on every request it is matched against.
     */
    record Route(String method, String pattern, Values.DelegateValue handler, List<String> segments) {

        Route {
            segments = List.copyOf(segments);
        }

        Route(final String method, final String pattern, final Values.DelegateValue handler) {
            this(method, pattern, handler, HttpRoutes.segments(pattern));
        }
    }

    /** An answer to a call: its status, body and headers; or, with no status, why there was none. */
    record Reply(int status, String body, List<String> headers, String error) {

        Reply {
            headers = headers == null ? List.of() : List.copyOf(headers);
            body = body == null ? "" : body;
            error = error == null ? "" : error;
        }
    }

    /** Begins serving {@code port}, over HTTPS or not, with no routes yet; one served already starts over. */
    void serve(final int port, final boolean secure) {
        this.servers.put(port, new Server(secure));
    }

    /** Stops serving {@code port}. */
    void stop(final int port) {
        this.servers.remove(port);
    }

    /** The port {@code port} as the program serves it, or null when it does not. */
    Server server(final int port) {
        return this.servers.get(port);
    }

    /** Whether the program serves {@code port}. */
    boolean serves(final int port) {
        return this.servers.containsKey(port);
    }

    /** The ports the program serves. */
    List<Integer> ports() {
        return List.copyOf(this.servers.keySet());
    }

    /** Sets who answers {@code method} on {@code pattern} of {@code port}, instead of who did; false if not served. */
    boolean route(final int port, final String method, final String pattern, final Values.DelegateValue handler) {
        final Server server = this.servers.get(port);
        if (server == null) {
            return false;
        }
        server.routes.removeIf(r -> r.method().equals(method) && r.pattern().equals(pattern));
        server.routes.add(new Route(method, pattern, handler));
        return true;
    }

    /** Notes that thread {@code thread} waits for the answer to {@code request}. */
    void waitFor(final int thread, final long request) {
        this.waiting.put(thread, request);
    }

    /** The request thread {@code thread} waits on, or null for none. */
    Long waitingOn(final int thread) {
        return this.waiting.get(thread);
    }

    /** Keeps the answer to {@code request}, when a thread waits on it; false when nobody does. */
    boolean reply(final long request, final Reply reply) {
        if (!this.waiting.containsValue(request)) {
            return false;
        }
        this.replies.put(request, reply);
        return true;
    }

    /** Whether the answer to {@code request} has arrived. */
    boolean replied(final long request) {
        return this.replies.containsKey(request);
    }

    /** Takes the answer thread {@code thread} waited on, forgetting the wait; null when none arrived. */
    Reply take(final int thread) {
        final Long request = this.waiting.remove(thread);
        return request == null ? null : this.replies.remove(request);
    }

    /** Whether the program waits on anything of HTTP: a port it serves, or an answer. */
    boolean any() {
        return !this.servers.isEmpty() || !this.waiting.isEmpty();
    }

    /** Every route of every port, as a save writes them: one entry for a port that has none, with no handler. */
    Map<String, Values.DelegateValue> saved() {
        final Map<String, Values.DelegateValue> out = new LinkedHashMap<>();
        this.servers.forEach((port, server) -> {
            final String head = port + String.valueOf(KEY_PART) + (server.secure ? '1' : '0') + KEY_PART;
            if (server.routes.isEmpty()) {
                out.put(head + KEY_PART, null);
            }
            for (final Route route : server.routes) {
                out.put(head + route.method() + KEY_PART + route.pattern(), route.handler());
            }
        });
        return out;
    }

    /** Puts back the ports served and their routes a save wrote; the program waits on no answer. */
    void restore(final Map<String, Values.DelegateValue> saved) {
        this.servers.clear();
        this.waiting.clear();
        this.replies.clear();
        saved.forEach((key, handler) -> {
            final String[] parts = key.split(String.valueOf(KEY_PART), -1);
            if (parts.length != 4 || parts[0].isEmpty() || !parts[0].chars().allMatch(Character::isDigit)
                    || parts[0].length() > 5) {
                return;
            }
            final int port = Integer.parseInt(parts[0]);
            final Server server = this.servers.computeIfAbsent(port, p -> new Server("1".equals(parts[1])));
            if (handler != null && !parts[2].isEmpty()) {
                server.routes.add(new Route(parts[2], parts[3], handler));
            }
        });
    }
}
