/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the Network Manager's Wireless page says of the network's Wi-Fi and how it is joined. */
@TextHolder
final class NetworkWirelessTexts {

    static final TextKey WIFI_HEADING = TextKey.of("jsc.network_wireless.wifi", "The network's Wi-Fi");
    static final TextKey NAME = TextKey.of("jsc.network_wireless.name", "Wi-Fi name");
    static final TextKey PASSWORD = TextKey.of("jsc.network_wireless.password", "Password");
    static final TextKey SHOW = TextKey.of("jsc.network_wireless.show", "Show");
    static final TextKey ASK = TextKey.of("jsc.network_wireless.ask", "Ask for the password");
    static final TextKey OPEN_NOTE = TextKey.of("jsc.network_wireless.open_note",
            "(off: an open Wi-Fi, anyone in reach joins)");
    static final TextKey NEEDS_PASSWORD = TextKey.of("jsc.network_wireless.needs_password",
            "Type a password for the Wi-Fi to ask for.");
    static final TextKey APPLY = TextKey.of("jsc.network_wireless.apply", "Apply");
    static final TextKey NO_POINTS = TextKey.of("jsc.network_wireless.no_points",
            "No access point is on this network.");

    private NetworkWirelessTexts() {
    }
}
