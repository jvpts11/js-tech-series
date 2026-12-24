/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * Why a ready-made website's Setup put nothing on its server. Kept apart from the handlers, which reach the client's
 * windows, so the language generator can read it on a server.
 */
@TextHolder
final class SiteSetupNotes {

    static final TextKey NO_NETWORK = TextKey.of("jsc.site_setup.stopped.no_network",
            "This server is on no network, so there is nowhere for the site to answer. Connect it and try again.");
    static final TextKey NO_SITE = TextKey.of("jsc.site_setup.stopped.no_site", "This Setup has no site to put here.");

    private SiteSetupNotes() {
    }
}
