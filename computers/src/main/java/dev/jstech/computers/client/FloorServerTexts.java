/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the Floor Server's window says that the rack's window does not. */
@TextHolder
final class FloorServerTexts {

    static final TextKey OFFLINE = TextKey.of("jsc.floor_server.offline", "OFFLINE");
    static final TextKey ASSEMBLY = TextKey.of("jsc.floor_server.assembly", "ASSEMBLY");
    static final TextKey DRIVES = TextKey.of("jsc.floor_server.drives", "drives %s / %s");
    static final TextKey SERVER = TextKey.of("jsc.floor_server.server", "SERVER");

    private FloorServerTexts() {
    }
}
