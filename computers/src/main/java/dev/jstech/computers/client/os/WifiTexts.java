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

/** What each system's Wi-Fi picker says (computers/docs/design/wireless.md), in the words the real one used. */
@TextHolder
final class WifiTexts {

    static final TextKey SECURED = TextKey.of("jsc.wifi.secured", "Secured");
    static final TextKey OPEN = TextKey.of("jsc.wifi.open", "Open");
    static final TextKey CONNECTED = TextKey.of("jsc.wifi.connected", "Connected");
    static final TextKey CONNECT = TextKey.of("jsc.wifi.connect", "Connect");
    static final TextKey CANCEL = TextKey.of("jsc.wifi.cancel", "Cancel");
    static final TextKey OK = TextKey.of("jsc.wifi.ok", "OK");
    static final TextKey JOIN = TextKey.of("jsc.wifi.join", "Join");
    static final TextKey NEXT = TextKey.of("jsc.wifi.next", "Next");
    static final TextKey DONE = TextKey.of("jsc.wifi.done", "Done");
    static final TextKey AUTOMATICALLY = TextKey.of("jsc.wifi.automatically", "Connect automatically");
    static final TextKey SHOW_PASSWORD = TextKey.of("jsc.wifi.show_password", "Show password");
    static final TextKey REMEMBER = TextKey.of("jsc.wifi.remember", "Remember this network");
    static final TextKey WRONG = TextKey.of("jsc.wifi.wrong", "The password is not right.");
    static final TextKey NONE_IN_REACH = TextKey.of("jsc.wifi.none_in_reach", "No Wi-Fi networks in reach");
    static final TextKey RADIO_OFF = TextKey.of("jsc.wifi.radio_off", "Wi-Fi is off");
    static final TextKey PASSWORD_LABEL = TextKey.of("jsc.wifi.password_label", "Password:");
    static final TextKey PASSWORD = TextKey.of("jsc.wifi.password", "Password");
    static final TextKey SECURITY = TextKey.of("jsc.wifi.security", "Wi-Fi security:");
    static final TextKey WPA_PERSONAL = TextKey.of("jsc.wifi.wpa_personal", "WPA & WPA2 Personal");

    static final TextKey XP_TITLE = TextKey.of("jsc.wifi.xp.title", "Wireless Network Connection");
    static final TextKey XP_TASKS = TextKey.of("jsc.wifi.xp.tasks", "Network Tasks");
    static final TextKey XP_REFRESH = TextKey.of("jsc.wifi.xp.refresh", "Refresh network list");
    static final TextKey XP_SET_UP = TextKey.of("jsc.wifi.xp.set_up", "Set up a wireless network");
    static final TextKey XP_RELATED = TextKey.of("jsc.wifi.xp.related", "Related Tasks");
    static final TextKey XP_ADVANCED = TextKey.of("jsc.wifi.xp.advanced", "Change advanced settings");
    static final TextKey XP_CHOOSE = TextKey.of("jsc.wifi.xp.choose", "Choose a wireless network");
    static final TextKey XP_CLICK = TextKey.of("jsc.wifi.xp.click",
            "Click a network below to connect to it, or to see more about it.");
    static final TextKey XP_SECURED = TextKey.of("jsc.wifi.xp.secured", "Security-enabled wireless network (WPA)");
    static final TextKey XP_OPEN = TextKey.of("jsc.wifi.xp.open", "Unsecured wireless network");
    static final TextKey XP_NEEDS_KEY = TextKey.of("jsc.wifi.xp.needs_key",
            "This network needs a network key. To connect to it, click Connect.");
    static final TextKey XP_KEY_SAID = TextKey.of("jsc.wifi.xp.key_said", "The network \"%s\" needs a network key"
            + " (also called a WEP key or WPA key). A network key keeps strangers off it.");
    static final TextKey XP_KEY_TYPE = TextKey.of("jsc.wifi.xp.key_type", "Type the key, and then click Connect.");
    static final TextKey XP_NETWORK_KEY = TextKey.of("jsc.wifi.xp.network_key", "Network key:");
    static final TextKey XP_CONFIRM_KEY = TextKey.of("jsc.wifi.xp.confirm_key", "Confirm network key:");
    static final TextKey XP_KEYS_DIFFER = TextKey.of("jsc.wifi.xp.keys_differ", "The network keys do not match.");

    static final TextKey SEVEN_CURRENTLY = TextKey.of("jsc.wifi.seven.currently", "Currently connected to:");
    static final TextKey SEVEN_NOT_CONNECTED = TextKey.of("jsc.wifi.seven.not_connected", "Not connected");
    static final TextKey SEVEN_AVAILABLE = TextKey.of("jsc.wifi.seven.available", "Connections are available");
    static final TextKey SEVEN_SECTION = TextKey.of("jsc.wifi.seven.section", "Wireless Network Connection");
    static final TextKey SEVEN_CENTER = TextKey.of("jsc.wifi.seven.center", "Open Network and Sharing Center");
    static final TextKey SEVEN_DIALOG = TextKey.of("jsc.wifi.seven.dialog", "Connect to a Network");
    static final TextKey SEVEN_TYPE_KEY = TextKey.of("jsc.wifi.seven.type_key", "Type the network security key");
    static final TextKey SEVEN_SECURITY_KEY = TextKey.of("jsc.wifi.seven.security_key", "Security key:");
    static final TextKey SEVEN_HIDE = TextKey.of("jsc.wifi.seven.hide", "Hide characters");

    static final TextKey TEN_ENTER_KEY = TextKey.of("jsc.wifi.ten.enter_key", "Enter the network security key");
    static final TextKey TEN_SETTINGS = TextKey.of("jsc.wifi.ten.settings", "Network & Internet settings");
    static final TextKey TEN_SETTINGS_SAID = TextKey.of("jsc.wifi.ten.settings_said",
            "Change settings, such as making a connection metered.");
    static final TextKey TEN_WIFI = TextKey.of("jsc.wifi.ten.wifi", "Wi-Fi");
    static final TextKey TEN_AIRPLANE = TextKey.of("jsc.wifi.ten.airplane", "Airplane mode");
    static final TextKey TEN_HOTSPOT = TextKey.of("jsc.wifi.ten.hotspot", "Mobile hotspot");
    static final TextKey ELEVEN_TITLE = TextKey.of("jsc.wifi.eleven.title", "Wi-Fi");
    static final TextKey ELEVEN_MORE = TextKey.of("jsc.wifi.eleven.more", "More Wi-Fi settings");

    static final TextKey GNOME2_HEADING = TextKey.of("jsc.wifi.gnome2.heading", "Wireless Networks");
    static final TextKey GNOME2_HIDDEN = TextKey.of("jsc.wifi.gnome2.hidden", "Connect to Hidden Wireless Network...");
    static final TextKey GNOME2_CREATE = TextKey.of("jsc.wifi.gnome2.create", "Create New Wireless Network...");
    static final TextKey GNOME2_VPN = TextKey.of("jsc.wifi.gnome2.vpn", "VPN Connections");
    static final TextKey GNOME2_DIALOG = TextKey.of("jsc.wifi.gnome2.dialog",
            "Wireless Network Authentication Required");
    static final TextKey GNOME2_HEAD = TextKey.of("jsc.wifi.gnome2.head",
            "Authentication required by wireless network");
    static final TextKey GNOME2_SAID = TextKey.of("jsc.wifi.gnome2.said",
            "Passwords or encryption keys are required to access the wireless network \"%s\".");
    static final TextKey GNOME3_NOT_CONNECTED = TextKey.of("jsc.wifi.gnome3.not_connected", "Wi-Fi Not Connected");
    static final TextKey GNOME3_OFF = TextKey.of("jsc.wifi.gnome3.off", "Wi-Fi Off");
    static final TextKey GNOME3_SELECT = TextKey.of("jsc.wifi.gnome3.select", "Select Network");
    static final TextKey GNOME3_TURN_OFF = TextKey.of("jsc.wifi.gnome3.turn_off", "Turn Off");
    static final TextKey GNOME3_TURN_ON = TextKey.of("jsc.wifi.gnome3.turn_on", "Turn On");
    static final TextKey GNOME3_SETTINGS = TextKey.of("jsc.wifi.gnome3.settings", "Wi-Fi Settings");
    static final TextKey GNOME3_TITLE = TextKey.of("jsc.wifi.gnome3.title", "Wi-Fi Networks");
    static final TextKey GNOME3_SELECT_A = TextKey.of("jsc.wifi.gnome3.select_a", "Select a network");
    static final TextKey GNOME3_AUTH = TextKey.of("jsc.wifi.gnome3.auth", "Authentication required by Wi-Fi network");
    static final TextKey GNOME3_SAID = TextKey.of("jsc.wifi.gnome3.said",
            "Passwords or encryption keys are required to access the Wi-Fi network \"%s\".");

    static final TextKey KDE_INTERFACES = TextKey.of("jsc.wifi.kde.interfaces", "Interfaces");
    static final TextKey KDE_CONNECTIONS = TextKey.of("jsc.wifi.kde.connections", "Connections");
    static final TextKey KDE_WIRELESS = TextKey.of("jsc.wifi.kde.wireless", "Wireless (wlan0)");
    static final TextKey KDE_NOT_CONNECTED = TextKey.of("jsc.wifi.kde.not_connected", "Not connected");
    static final TextKey KDE_CONNECTED_TO = TextKey.of("jsc.wifi.kde.connected_to", "Connected to %s");
    static final TextKey KDE_ENABLE = TextKey.of("jsc.wifi.kde.enable", "Enable wireless");
    static final TextKey KDE_MANAGE = TextKey.of("jsc.wifi.kde.manage", "Manage Connections...");
    static final TextKey KDE_DIALOG = TextKey.of("jsc.wifi.kde.dialog", "Password dialog - %s");
    static final TextKey KDE_SECURITY = TextKey.of("jsc.wifi.kde.security", "Wireless security: WPA/WPA2 Personal");
    static final TextKey KDE_NEEDS = TextKey.of("jsc.wifi.kde.needs", "The network \"%s\" needs a password.");
    static final TextKey PLASMA_SEARCH = TextKey.of("jsc.wifi.plasma.search", "Search...");
    static final TextKey PLASMA_CONFIGURE = TextKey.of("jsc.wifi.plasma.configure",
            "Configure Network Connections...");
    static final TextKey CINNAMON_TITLE = TextKey.of("jsc.wifi.cinnamon.title", "Wi-Fi");
    static final TextKey CINNAMON_NETWORKS = TextKey.of("jsc.wifi.cinnamon.networks", "Wi-Fi Networks");
    static final TextKey CINNAMON_SETTINGS = TextKey.of("jsc.wifi.cinnamon.settings", "Network Settings");
    static final TextKey CINNAMON_CONNECTIONS = TextKey.of("jsc.wifi.cinnamon.connections", "Network Connections");
    static final TextKey CINNAMON_DIALOG = TextKey.of("jsc.wifi.cinnamon.dialog",
            "Wi-Fi Network Authentication Required");

    static final TextKey AIRPORT = TextKey.of("jsc.wifi.airport", "AirPort");
    static final TextKey AIRPORT_STATE_ON = TextKey.of("jsc.wifi.airport.state_on", "%s: On");
    static final TextKey AIRPORT_STATE_OFF = TextKey.of("jsc.wifi.airport.state_off", "%s: Off");
    static final TextKey AIRPORT_TURN_OFF = TextKey.of("jsc.wifi.airport.turn_off", "Turn %s Off");
    static final TextKey AIRPORT_TURN_ON = TextKey.of("jsc.wifi.airport.turn_on", "Turn %s On");
    static final TextKey AIRPORT_CHOOSE = TextKey.of("jsc.wifi.airport.choose", "Choose network:");
    static final TextKey AIRPORT_SIGNAL = TextKey.of("jsc.wifi.airport.signal", "Signal level:");
    static final TextKey AIRPORT_NONE = TextKey.of("jsc.wifi.airport.none", "(none)");
    static final TextKey AIRPORT_NEEDS = TextKey.of("jsc.wifi.airport.needs",
            "The network \"%s\" needs a password to join.");
    static final TextKey WIFI_WORD = TextKey.of("jsc.wifi.wifi_word", "Wi-Fi");
    static final TextKey OSX_JOIN_OTHER = TextKey.of("jsc.wifi.osx.join_other", "Join Other Network...");
    static final TextKey OSX_CREATE = TextKey.of("jsc.wifi.osx.create", "Create Network...");
    static final TextKey OSX_PREFERENCES = TextKey.of("jsc.wifi.osx.preferences", "Open Network Preferences...");
    static final TextKey OSX_REQUIRES = TextKey.of("jsc.wifi.osx.requires",
            "The %s network \"%s\" requires a WPA2 password.");
    static final TextKey QOS_OTHER_NETWORKS = TextKey.of("jsc.wifi.qos.other_networks", "Other Networks");
    static final TextKey QOS_OTHER = TextKey.of("jsc.wifi.qos.other", "Other...");
    static final TextKey QOS_SETTINGS = TextKey.of("jsc.wifi.qos.settings", "Wi-Fi Settings...");

    private WifiTexts() {
    }
}
