/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.HttpRefusal;
import java.util.List;

/**
 * What came back of an HTTP request made for a window rather than a program (computers/docs/design/internet.md): a
 * browser's page or Postie's answer, or why none came.
 *
 * @param status  the server's status, 0 when nothing answered
 * @param headers the server's headers
 * @param body    what it sent
 * @param refusal why nothing answered, {@link HttpRefusal#NONE} when something did
 * @param error   the same in curl's words
 */
public record HttpAnswer(int status, List<String> headers, String body, HttpRefusal refusal, String error) {

    public HttpAnswer {
        headers = List.copyOf(headers);
        body = body == null ? "" : body;
        error = error == null ? "" : error;
    }

    /** No answer, for that reason. */
    public static HttpAnswer refused(final HttpRefusal refusal, final String error) {
        return new HttpAnswer(0, List.of(), "", refusal, error);
    }

    /** Whether a server answered. */
    public boolean answered() {
        return refusal == HttpRefusal.NONE;
    }

    /** Who is told what came back. */
    @FunctionalInterface
    public interface IReceiver {

        /** Takes what came back, on the server's thread. */
        void take(HttpAnswer answer);
    }
}
