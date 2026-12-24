/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.operation.payload.network.BrowsePayload;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The windows waiting for pages (computers/docs/design/internet.md): each browser or Postie window takes a number when
 * it opens, asks under it, and gets its pages by it, however many windows are open on however many computers.
 */
public final class BrowserWindows {

    private static final Map<Integer, Consumer<BrowsePayload>> OPEN = new HashMap<>();
    private static int next = 1;

    private BrowserWindows() {
    }

    /** A new window's number, and who takes the pages that come for it. */
    public static int open(final Consumer<BrowsePayload> taker) {
        final int window = next++;
        OPEN.put(window, taker);
        return window;
    }

    /**
     * A new number for the window that had {@code window}, to ask for its next page under: what still comes for a page
     * it asked for before is dropped, as it is no longer the one it waits for.
     */
    public static int renew(final int window) {
        final Consumer<BrowsePayload> taker = OPEN.remove(window);
        return taker == null ? window : open(taker);
    }

    /** The window closed: what still comes for it is dropped. */
    public static void close(final int window) {
        OPEN.remove(window);
    }

    /** A page came: to the window that asked, if it is still open. */
    public static void accept(final BrowsePayload page) {
        final Consumer<BrowsePayload> taker = OPEN.get(page.window());
        if (taker != null) {
            taker.accept(page);
        }
    }
}
