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

/** What the Network Manager's Wireless tab says. */
@TextHolder
final class NetworkWirelessTexts {

    static final TextKey TAB = TextKey.of("jsc.network_wireless.tab", "Wireless");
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
    static final TextKey POINTS_HEADING = TextKey.of("jsc.network_wireless.points", "Access points - %s");
    /** The network's line over the tab, which counts its access points rather than its nodes. */
    static final TextKey NETWORK_LINE = TextKey.of("jsc.network_wireless.network_line",
            "Network %s   -   %s access point(s)");
    static final TextKey NAMED_LINE = TextKey.of("jsc.network_wireless.named_line",
            "   -   network %s   -   %s access point(s)");
    static final TextKey POINT_COLUMN = TextKey.of("jsc.network_wireless.column.point", "Access point");
    static final TextKey WHERE_COLUMN = TextKey.of("jsc.network_wireless.column.where", "Where");
    static final TextKey ERA_COLUMN = TextKey.of("jsc.network_wireless.column.era", "Era");
    static final TextKey REACH_COLUMN = TextKey.of("jsc.network_wireless.column.reach", "Reach");
    static final TextKey DEVICES_COLUMN = TextKey.of("jsc.network_wireless.column.devices", "Devices");
    static final TextKey STATE_COLUMN = TextKey.of("jsc.network_wireless.column.state", "State");
    static final TextKey WHERE = TextKey.of("jsc.network_wireless.where", "%s, %s, %s");
    static final TextKey REACH = TextKey.of("jsc.network_wireless.reach", "%s m");
    static final TextKey ON = TextKey.of("jsc.network_wireless.on", "on");
    static final TextKey OFF = TextKey.of("jsc.network_wireless.off", "off");
    static final TextKey NO_POINTS = TextKey.of("jsc.network_wireless.no_points",
            "No access point is on this network.");
    static final TextKey NOTE = TextKey.of("jsc.network_wireless.note",
            "Every access point carries this Wi-Fi as far as its reach. A phone or a laptop picks it by name in its "
                    + "Wi-Fi settings, as at home.");

    private NetworkWirelessTexts() {
    }
}
