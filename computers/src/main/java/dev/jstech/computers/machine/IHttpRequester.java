/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import java.util.List;

/**
 * What a browser asks its pages through (computers/docs/design/internet.md): a computer's own HTTP, or a portable's on
 * the network it joined.
 */
@FunctionalInterface
public interface IHttpRequester {

    /**
     * Sends {@code method} of {@code url}, whose {@code receiver} is told what comes back, once, whatever happens;
     * over HTTPS the certificate is checked unless {@code verify} is false.
     */
    void requestFor(HttpAnswer.IReceiver receiver, String method, String url, String body, List<String> headers,
                    boolean verify);
}
