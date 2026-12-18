/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;

/**
 * The calls of HTTP that are the process's own (computers/docs/design/internet.md): serving a port and setting its
 * routes, reading a request a handler was handed and setting its answer's headers, and the calls a client makes, which
 * wait in their thread for the answer the machine hands back. Serving and routing cost nothing, as listening on a port
 * does; a call costs what handing a request to the network costs.
 */
@TextHolder
final class HttpProcessCalls {

    private static final String INT = "int";
    private static final String STRING = "string";
    private static final String HANDLER = "Action<HttpRequest>";
    private static final TextKey TAKEN = TextKey.of("jsc.vm.http.taken",
            "port %s is already open on this machine for another program");
    private static final TextKey NOT_SERVED = TextKey.of("jsc.vm.http.not_served",
            "this server no longer serves port %s");
    private static final TextKey BAD_METHOD = TextKey.of("jsc.vm.http.bad_method",
            "%s is no HTTP method: GET, POST, PUT, PATCH, DELETE, HEAD or OPTIONS");
    private static final TextKey BAD_PATH = TextKey.of("jsc.vm.http.bad_path", "a route's path starts with /: %s");

    private HttpProcessCalls() {
    }

    static void bind(final Map<MemberId, ProcessCalls.Binding> bindings) {
        ProcessCalls.bind(bindings, HttpObjects.HTTP, "Serve", null, (process, target, arguments, line) ->
                serve(process, arguments, false, line), INT);
        ProcessCalls.bind(bindings, HttpObjects.HTTP, "ServeSecure", null, (process, target, arguments, line) ->
                serve(process, arguments, true, line), INT);
        for (final String method : List.of("Get", "Post", "Put", "Patch", "Delete", "Head", "Options")) {
            ProcessCalls.bind(bindings, HttpObjects.SERVER, method, null, (process, target, arguments, line) ->
                    route(process, (Values.Obj) target, HttpRoutes.method(method), arguments[0], arguments[1], line),
                    STRING, HANDLER);
        }
        ProcessCalls.bind(bindings, HttpObjects.SERVER, "Route", null, (process, target, arguments, line) ->
                route(process, (Values.Obj) target, HttpRoutes.method(String.valueOf(arguments[0])), arguments[1],
                        arguments[2], line), STRING, STRING, HANDLER);
        ProcessCalls.bind(bindings, HttpObjects.SERVER, "Stop", null, (process, target, arguments, line) -> {
            process.stopHttp(port((Values.Obj) target));
            return null;
        });
        ProcessCalls.bind(bindings, HttpObjects.REQUEST, "Param", null, (process, target, arguments, line) ->
                process.heap0().text(((Values.Obj) target).get(HttpObjects.PARAMS) instanceof Values.MapValue params
                        && params.entries().get(String.valueOf(arguments[0])) instanceof String value ? value : "",
                        line), STRING);
        ProcessCalls.bind(bindings, HttpObjects.REQUEST, "QueryValue", null, (process, target, arguments, line) ->
                process.heap0().text(HttpRoutes.queryValue(String.valueOf(((Values.Obj) target)
                        .get(HttpObjects.QUERY)), String.valueOf(arguments[0])), line), STRING);
        ProcessCalls.bind(bindings, HttpObjects.REQUEST, "HeaderValue", null, HttpProcessCalls::headerValue, STRING);
        ProcessCalls.bind(bindings, HttpObjects.REQUEST, "SetHeader", null, (process, target, arguments, line) -> {
            if (((Values.Obj) target).get(HttpObjects.REPLY_HEADERS) instanceof Values.ListValue headers) {
                final String name = String.valueOf(arguments[0]).strip();
                headers.items().removeIf(h -> String.valueOf(h).regionMatches(true, 0, name + ":", 0,
                        name.length() + 1));
                headers.items().add(process.heap0().text(name + ": " + arguments[1], line));
            }
            return null;
        }, STRING, STRING);
        ProcessCalls.bind(bindings, HttpObjects.RESPONSE, "HeaderValue", null, HttpProcessCalls::headerValue, STRING);
        call(bindings, "Get", STRING);
        call(bindings, "Post", STRING, STRING);
        call(bindings, "Put", STRING, STRING);
        call(bindings, "Patch", STRING, STRING);
        call(bindings, "Delete", STRING);
        call(bindings, "Head", STRING);
        call(bindings, "Options", STRING);
        ProcessCalls.bind(bindings, HttpObjects.HTTP, "Send",
                (process, frame, count, line) -> process.httpWaits(frame, null, count, line),
                (process, target, arguments, line) -> process.httpAnswer(line),
                STRING, STRING, STRING, "List<string>", "bool");
    }

    /* A client's call named for its method, which waits for its answer. */
    private static void call(final Map<MemberId, ProcessCalls.Binding> bindings, final String name,
                             final String... parameters) {
        final String method = HttpRoutes.method(name);
        ProcessCalls.bind(bindings, HttpObjects.HTTP, name,
                (process, frame, count, line) -> process.httpWaits(frame, method, count, line),
                (process, target, arguments, line) -> process.httpAnswer(line), parameters);
    }

    /* Serves the port the call names, or stops the program when another of the machine has it. */
    private static Object serve(final Process process, final Object[] arguments, final boolean secure,
                                final int line) {
        final int port = PortNumbers.checked(Numbers.toInt(arguments[0]), line);
        if (!process.serveHttp(port, secure)) {
            throw new Halt(Halt.Reason.REFUSED, line, TAKEN.with(port), Halt.Thrown.IO);
        }
        return HttpObjects.server(process.heap0(), port, secure, line);
    }

    /* Sets who answers a method on a path of the server's port. */
    private static Object route(final Process process, final Values.Obj server, final String method,
                                final Object path, final Object handler, final int line) {
        if (!HttpRoutes.METHODS.contains(method)) {
            throw new Halt(Halt.Reason.OUT_OF_RANGE, line, BAD_METHOD.with(method));
        }
        final String pattern = String.valueOf(path);
        if (!pattern.startsWith("/")) {
            throw new Halt(Halt.Reason.OUT_OF_RANGE, line, BAD_PATH.with(pattern));
        }
        final int port = port(server);
        if (!(handler instanceof Values.DelegateValue delegate)
                || !process.http().route(port, method, pattern, delegate)) {
            throw new Halt(Halt.Reason.USE_AFTER_DISPOSE, line, NOT_SERVED.with(port));
        }
        return null;
    }

    /* A request's or a response's header by its name, as both read it; empty when it has none. */
    private static Object headerValue(final Process process, final Object target, final Object[] arguments,
                                      final int line) {
        return process.heap0().text(HttpRoutes.headerValue(HttpObjects.texts(((Values.Obj) target)
                .get(HttpObjects.HEADERS)), String.valueOf(arguments[0])), line);
    }

    private static int port(final Values.Obj server) {
        return server.get(HttpObjects.PORT) instanceof Number number ? number.intValue() : 0;
    }
}
