/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.web;

import java.util.List;
import java.util.Objects;

/**
 * What a browser, or anything else that speaks HTTP, asked of a site.
 *
 * @param method  {@code GET}, {@code POST} and the rest, in capitals
 * @param path    what was asked for, with its query: {@code /status?unit=3}
 * @param headers the headers sent, a line to each: {@code Accept: text/html}
 * @param body    what was sent with it, empty for nothing
 * @param port    the port it came to, 80 or 443 for a browser given no other
 */
public record WebQuestion(String method, String path, List<String> headers, String body, int port) {

    public WebQuestion {
        Objects.requireNonNull(method, "method");
        Objects.requireNonNull(path, "path");
        headers = List.copyOf(headers);
        Objects.requireNonNull(body, "body");
    }
}
