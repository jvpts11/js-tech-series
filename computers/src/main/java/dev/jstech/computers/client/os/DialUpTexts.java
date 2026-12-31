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

/** The words of Dial-Up Networking, its folder and its dialogs, as Frames 95 printed them. */
@TextHolder
final class DialUpTexts {

    static final TextKey TITLE = TextKey.of("jsc.dialup.title", "Dial-Up Networking");
    static final TextKey FILE = TextKey.of("jsc.dialup.file", "File");
    static final TextKey EDIT = TextKey.of("jsc.dialup.edit", "Edit");
    static final TextKey VIEW = TextKey.of("jsc.dialup.view", "View");
    static final TextKey CONNECTIONS = TextKey.of("jsc.dialup.connections", "Connections");
    static final TextKey HELP = TextKey.of("jsc.dialup.help", "Help");
    static final TextKey MAKE_NEW = TextKey.of("jsc.dialup.make_new", "Make New Connection");
    static final TextKey CONNECT = TextKey.of("jsc.dialup.connect", "Connect");
    static final TextKey DELETE = TextKey.of("jsc.dialup.delete", "Delete");
    static final TextKey CLOSE = TextKey.of("jsc.dialup.close", "Close");
    static final TextKey REFRESH = TextKey.of("jsc.dialup.refresh", "Refresh");
    static final TextKey SERVER_ITEM = TextKey.of("jsc.dialup.server_item", "Dial-Up Server...");
    static final TextKey SELECTED = TextKey.of("jsc.dialup.selected", "%s object(s) selected");
    static final TextKey OBJECTS = TextKey.of("jsc.dialup.objects", "%s object(s)");
    static final TextKey MODEM = TextKey.of("jsc.dialup.modem", "Modem: %s (%s)");
    static final TextKey ANSWERING = TextKey.of("jsc.dialup.answering", "Modem: %s (%s), answering");
    static final TextKey NO_MODEM = TextKey.of("jsc.dialup.no_modem_status", "No modem is installed");
    // Connect To.
    static final TextKey CONNECT_TO = TextKey.of("jsc.dialup.connect_to", "Connect To");
    static final TextKey USER_NAME = TextKey.of("jsc.dialup.user_name", "User name:");
    static final TextKey PASSWORD = TextKey.of("jsc.dialup.password", "Password:");
    static final TextKey SAVE_PASSWORD = TextKey.of("jsc.dialup.save_password", "Save password");
    static final TextKey PHONE_NUMBER = TextKey.of("jsc.dialup.phone_number", "Phone number:");
    static final TextKey DIALING_FROM = TextKey.of("jsc.dialup.dialing_from", "Dialing from:");
    static final TextKey DEFAULT_LOCATION = TextKey.of("jsc.dialup.default_location", "Default");
    static final TextKey DIAL_PROPERTIES = TextKey.of("jsc.dialup.dial_properties", "Dial Properties");
    static final TextKey CANCEL = TextKey.of("jsc.dialup.cancel", "Cancel");
    // Connecting to, Connected to.
    static final TextKey CONNECTING_TO = TextKey.of("jsc.dialup.connecting_to", "Connecting to %s");
    static final TextKey CONNECTED_TO = TextKey.of("jsc.dialup.connected_to", "Connected to %s");
    static final TextKey DIALING = TextKey.of("jsc.dialup.dialing", "Status: Dialing...");
    static final TextKey VERIFYING = TextKey.of("jsc.dialup.verifying",
            "Status: Verifying user name and password...");
    static final TextKey VERIFYING_CALLER = TextKey.of("jsc.dialup.verifying_caller",
            "Verifying user name and password...");
    static final TextKey CONNECTED_AT = TextKey.of("jsc.dialup.connected_at", "Connected at %s bps");
    static final TextKey DURATION = TextKey.of("jsc.dialup.duration", "Duration:  %s");
    static final TextKey LAG = TextKey.of("jsc.dialup.lag", "Lag a call: %s ms");
    static final TextKey OK = TextKey.of("jsc.dialup.ok", "OK");
    static final TextKey DISCONNECT = TextKey.of("jsc.dialup.disconnect", "Disconnect");
    // Dial-Up Server.
    static final TextKey SERVER_TITLE = TextKey.of("jsc.dialup.server_title", "Dial-Up Server");
    static final TextKey ANSWERS_AT = TextKey.of("jsc.dialup.answers_at", "This modem answers at %s");
    static final TextKey NO_NUMBER = TextKey.of("jsc.dialup.no_number", "This modem has no number yet");
    static final TextKey NO_ACCESS = TextKey.of("jsc.dialup.no_access", "No caller access");
    static final TextKey ALLOW_ACCESS = TextKey.of("jsc.dialup.allow_access", "Allow caller access");
    static final TextKey CHANGE_PASSWORD = TextKey.of("jsc.dialup.change_password", "Change Password...");
    static final TextKey MAY_DO = TextKey.of("jsc.dialup.may_do", "What a caller's network may do here:");
    static final TextKey SEE = TextKey.of("jsc.dialup.see", "See our items");
    static final TextKey TAKE = TextKey.of("jsc.dialup.take", "Take items");
    static final TextKey SEND = TextKey.of("jsc.dialup.send", "Send items");
    static final TextKey CRAFT = TextKey.of("jsc.dialup.craft", "Craft here");
    static final TextKey CALL = TextKey.of("jsc.dialup.call", "Call our servers");
    static final TextKey RELAY = TextKey.of("jsc.dialup.relay", "Relay for other networks");
    static final TextKey STATUS = TextKey.of("jsc.dialup.status", "Status:");
    static final TextKey IDLE = TextKey.of("jsc.dialup.idle", "Idle");
    static final TextKey CALLER = TextKey.of("jsc.dialup.caller", "Caller: %s (%s)");
    static final TextKey CONNECTED_FOR = TextKey.of("jsc.dialup.connected_for", "Connected at %s bps for %s");
    static final TextKey DISCONNECT_USER = TextKey.of("jsc.dialup.disconnect_user", "Disconnect User");
    static final TextKey APPLY = TextKey.of("jsc.dialup.apply", "Apply");
    // Change Password.
    static final TextKey PASSWORD_TITLE = TextKey.of("jsc.dialup.password_title", "Dial-Up Networking Password");
    static final TextKey NEW_PASSWORD = TextKey.of("jsc.dialup.new_password", "New password:");
    static final TextKey CONFIRM = TextKey.of("jsc.dialup.confirm", "Confirm password:");
    static final TextKey NO_MATCH = TextKey.of("jsc.dialup.no_match",
            "The passwords you typed do not match. Type the new password in both boxes.");

    private DialUpTexts() {
    }
}
