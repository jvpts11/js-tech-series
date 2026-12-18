/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.gui.layout.BrowserLayout;

/** Each look's chrome (computers/docs/design/internet.md): a new one for each window, since some keep its look. */
final class BrowserChromes {

    private BrowserChromes() {
    }

    /** The chrome that draws {@code look}. */
    static IBrowserChrome of(final BrowserLayout.Look look) {
        return switch (look) {
            case MOSAIK -> new MosaikChrome();
            case NETSCOPE -> new NetscopeChrome();
            case EXPEDITION -> new ExpeditionChrome();
            case FIREFERRET_CLASSIC, FIREFERRET_GNOME, FIREFERRET -> new FireferretChrome(look);
            case CHROMO -> new ChromoChrome();
            case SAFARO, SAFARO_GLASS -> new SafaroChrome(look);
            case LEDGE, LEDGE_AUTOPILOT -> new LedgeChrome(look);
        };
    }
}
