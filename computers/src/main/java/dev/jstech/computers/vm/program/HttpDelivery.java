/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.util.List;

/**
 * What came of handing a program an HTTP request (computers/docs/design/internet.md): handed to a route's handler,
 * which answers in its own time; answered at once by the server itself (a path it has no route for, a method a path
 * does not take, an OPTIONS it lists its methods for, plain HTTP sent to its HTTPS port); or not served at all.
 *
 * @param status  the status answered at once; {@link #HANDED} when a handler answers, {@link #NOT_SERVED} when the
 *                program serves no such port, {@link #WRONG_VERSION} when HTTPS was asked of a plain port
 * @param headers the headers answered at once
 * @param body    the body answered at once
 */
public record HttpDelivery(int status, List<String> headers, String body) {

    /** Handed to a handler, which answers with Respond. */
    public static final int HANDED = 0;
    /** The program serves no such port. */
    public static final int NOT_SERVED = -1;
    /** HTTPS was asked of a port that serves plain HTTP, so no secure connection could be made. */
    public static final int WRONG_VERSION = -2;
    /** A request handed to a handler. */
    public static final HttpDelivery TO_HANDLER = new HttpDelivery(HANDED, List.of(), "");

    public HttpDelivery {
        headers = headers == null ? List.of() : List.copyOf(headers);
        body = body == null ? "" : body;
    }

    /** Whether the server answered at once, with a status of its own. */
    public boolean answered() {
        return this.status > 0;
    }
}
