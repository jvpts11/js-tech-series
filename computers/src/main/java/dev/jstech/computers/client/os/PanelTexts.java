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

/** The words a desktop's panel says on its own: its tray's tip, the list of a program's windows, its Start. */
@TextHolder
final class PanelTexts {

    static final TextKey NETWORK_CONNECTED = TextKey.of("jsc.panel.network_connected", "Network connected");
    static final TextKey NO_NETWORK = TextKey.of("jsc.panel.no_network", "No network");
    // What the meter counts against is the machine's RAM and the swap behind it, so it says both.
    static final TextKey RAM = TextKey.of("jsc.panel.ram", "RAM and swap %s");
    static final TextKey CLOSE_ALL = TextKey.of("jsc.panel.close_all", "Close all");
    // The Start button's word: capitalised on the grey panel, in lower case on the green pill.
    static final TextKey START = TextKey.of("jsc.panel.start", "Start");
    static final TextKey XP_START = TextKey.of("jsc.panel.xp_start", "start");
    // What the Linux panels call their launcher: KDE's, the others', and GNOME's corner.
    static final TextKey APPS = TextKey.of("jsc.panel.apps", "Apps");
    static final TextKey MENU = TextKey.of("jsc.panel.menu", "Menu");
    static final TextKey ACTIVITIES = TextKey.of("jsc.panel.activities", "Activities");
    // The day Frames 7 and 10 write under the time on their clock.
    static final TextKey DAY = TextKey.of("jsc.panel.day", "Day %s");

    private PanelTexts() {
    }
}
