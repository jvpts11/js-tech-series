/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;

/**
 * What a program is handed of HTTP (computers/docs/design/internet.md): the {@code HttpServer} of a port it serves, an
 * {@code HttpRequest} a client sent it, which its handler answers, and the {@code HttpResponse} to a call it made. A
 * request is known by the id the machine gave it; the rest of what each says is kept in the object itself, so it is the
 * program's to read, and is saved with it.
 */
@TextHolder
final class HttpObjects {

    /** Why a call had no answer within its time. */
    static final TextKey TIMED_OUT = TextKey.of("jsc.vm.http.timed_out",
            "Operation timed out after %s milliseconds with 0 bytes received");
    /** Why a machine on no network has no answer. */
    static final TextKey NO_NETWORK = TextKey.of("jsc.vm.http.no_network",
            "Could not resolve host: this computer is on no network");
    static final String HTTP = "Http";
    static final String SERVER = "HttpServer";
    static final String REQUEST = "HttpRequest";
    static final String RESPONSE = "HttpResponse";
    static final String PORT = "Port";
    static final String SECURE = "Secure";
    static final String ID = "Id";
    static final String METHOD = "Method";
    static final String PATH = "Path";
    static final String QUERY = "Query";
    static final String BODY = "Body";
    static final String REMOTE = "Remote";
    static final String HEADERS = "Headers";
    static final String STATUS = "Status";
    static final String OK = "Ok";
    static final String ERROR = "Error";
    /** The route's parameters a request was matched with, which Param reads. */
    static final String PARAMS = "Params";
    /** The headers the handler set for its answer, which Respond sends. */
    static final String REPLY_HEADERS = "ReplyHeaders";
    /** Whether the request was answered, so it is answered once. */
    static final String ANSWERED = "Answered";
    /** What a server weighs: the header and its two values. */
    static final long SERVER_BYTES = Heap.HEADER + 2L * Heap.REFERENCE;
    /** What a request weighs aside from its texts: the header and its ten values. */
    static final long REQUEST_BYTES = Heap.HEADER + 10L * Heap.REFERENCE;
    /** What a response weighs aside from its texts: the header and its five values. */
    static final long RESPONSE_BYTES = Heap.HEADER + 5L * Heap.REFERENCE;

    private HttpObjects() {
    }

    /** The server of {@code port}, as the program holds it. */
    static Values.Obj server(final Heap heap, final int port, final boolean secure, final int line) {
        final Values.Obj made = new Values.Obj(SERVER);
        made.set(PORT, port);
        made.set(SECURE, secure);
        heap.allocate(made, SERVER_BYTES, line);
        return made;
    }

    /** A request a client sent, with the route's parameters it matched. */
    static Values.Obj request(final Heap heap, final long id, final String method, final String path,
                              final String query, final List<String> headers, final String body, final String remote,
                              final Map<String, String> params) {
        final Values.Obj made = new Values.Obj(REQUEST);
        made.set(ID, id);
        made.set(METHOD, heap.text(method, 0));
        made.set(PATH, heap.text(path, 0));
        made.set(QUERY, heap.text(query, 0));
        made.set(BODY, heap.text(body, 0));
        made.set(REMOTE, heap.text(remote, 0));
        made.set(HEADERS, strings(heap, headers));
        final Values.MapValue given = new Values.MapValue();
        params.forEach((name, value) -> given.entries().put(heap.text(name, 0), heap.text(value, 0)));
        made.set(PARAMS, heap.allocate(given, given.bytes(), 0));
        made.set(REPLY_HEADERS, strings(heap, List.of()));
        made.set(ANSWERED, false);
        heap.allocate(made, REQUEST_BYTES, 0);
        return made;
    }

    /** The answer to a call, or why there was none. */
    static Values.Obj response(final Heap heap, final ProgramHttp.Reply reply, final int line) {
        final Values.Obj made = new Values.Obj(RESPONSE);
        made.set(STATUS, reply.status());
        made.set(BODY, heap.text(reply.body(), line));
        made.set(HEADERS, strings(heap, reply.headers()));
        made.set(OK, reply.error().isEmpty() && reply.status() >= 200 && reply.status() < 300);
        made.set(ERROR, heap.text(reply.error(), line));
        heap.allocate(made, RESPONSE_BYTES, line);
        return made;
    }

    /** The id the machine knows {@code request} by. */
    static long id(final Values.Obj request) {
        return request.get(ID) instanceof Number number ? number.longValue() : 0L;
    }

    /** The texts of a list of them the program holds; empty when it holds none. */
    static List<String> texts(final Object list) {
        if (!(list instanceof Values.ListValue values)) {
            return List.of();
        }
        return values.items().stream().map(String::valueOf).toList();
    }

    private static Values.ListValue strings(final Heap heap, final List<String> values) {
        final Values.ListValue made = new Values.ListValue();
        for (final String value : values) {
            made.items().add(heap.text(value, 0));
        }
        heap.allocate(made, made.bytes(), 0);
        return made;
    }
}
