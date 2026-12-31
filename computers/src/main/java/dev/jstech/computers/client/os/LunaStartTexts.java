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

/** What Frames XP's Start menu and its Turn off computer window say. */
@TextHolder
final class LunaStartTexts {

    static final TextKey INTERNET = TextKey.of("jsc.start_xp.internet", "Internet");
    static final TextKey EMAIL = TextKey.of("jsc.start_xp.email", "E-mail");
    static final TextKey RECENT = TextKey.of("jsc.start_xp.my_recent_documents", "My Recent Documents");
    static final TextKey PICTURES = TextKey.of("jsc.start_xp.my_pictures", "My Pictures");
    static final TextKey MUSIC = TextKey.of("jsc.start_xp.my_music", "My Music");
    static final TextKey NETWORK_PLACES = TextKey.of("jsc.start_xp.my_network_places", "My Network Places");
    static final TextKey CONTROL_PANEL = TextKey.of("jsc.start_xp.control_panel", "Control Panel");
    static final TextKey CONNECT_TO = TextKey.of("jsc.start_xp.connect_to", "Connect To");
    static final TextKey PRINTERS = TextKey.of("jsc.start_xp.printers_and_faxes", "Printers and Faxes");
    static final TextKey SEARCH = TextKey.of("jsc.start_xp.search", "Search");
    static final TextKey RUN = TextKey.of("jsc.start_xp.run", "Run...");
    static final TextKey TURN_OFF_TITLE = TextKey.of("jsc.start_xp.turn_off_title", "Turn off computer");
    static final TextKey LOG_OFF_TITLE = TextKey.of("jsc.start_xp.log_off_title", "Log Off %s");
    static final TextKey STAND_BY = TextKey.of("jsc.start_xp.stand_by", "Stand By");
    static final TextKey TURN_OFF = TextKey.of("jsc.start_xp.turn_off", "Turn Off");
    static final TextKey RESTART = TextKey.of("jsc.start_xp.restart", "Restart");
    static final TextKey SWITCH_USER = TextKey.of("jsc.start_xp.switch_user", "Switch User");
    static final TextKey LOG_OFF = TextKey.of("jsc.start_xp.log_off", "Log Off");
    static final TextKey CANCEL = TextKey.of("jsc.start_xp.cancel", "Cancel");

    private LunaStartTexts() {
    }
}
