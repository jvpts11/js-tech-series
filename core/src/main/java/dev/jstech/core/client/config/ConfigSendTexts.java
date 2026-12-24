/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.config;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the settings screen says of changes on their way to a server. Kept apart from the screen, which exists only on
 * a client, because every class that declares sentences is read on the server as well.
 */
@TextHolder
final class ConfigSendTexts {

    /** Said when a changed setting is larger than one message to the server may be. */
    static final TextKey TOO_LARGE = TextKey.of("jscore.config_screen.too_large_to_send",
            "A setting is too large to send: shorten it or undo it");

    private ConfigSendTexts() {
    }
}
