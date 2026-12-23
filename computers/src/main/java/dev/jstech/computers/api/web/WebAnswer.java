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
 * What a site answers.
 *
 * @param status  the HTTP status: 200 for a page, 404 for one there is none of
 * @param headers the headers sent back, a line to each
 * @param body    the page, or whatever was asked for
 */
public record WebAnswer(int status, List<String> headers, String body) {

    private static final int OK = 200;
    private static final int MISSING = 404;

    public WebAnswer {
        if (status < 100 || status > 599) {
            throw new IllegalArgumentException("not an HTTP status: " + status);
        }
        headers = List.copyOf(headers);
        Objects.requireNonNull(body, "body");
    }

    /** A page, in the HTML the computers' browsers read. */
    public static WebAnswer page(final String html) {
        return new WebAnswer(OK, List.of("Content-Type: text/html"), html);
    }

    /** Data, for a program that asks for it. */
    public static WebAnswer json(final String json) {
        return new WebAnswer(OK, List.of("Content-Type: application/json"), json);
    }

    /** No such page. */
    public static WebAnswer missing() {
        return new WebAnswer(MISSING, List.of("Content-Type: text/html"),
                "<html><head><title>404 Not Found</title></head><body><h1>404 Not Found</h1></body></html>");
    }
}
