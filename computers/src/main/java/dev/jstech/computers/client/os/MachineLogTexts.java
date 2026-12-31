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

/** What the windows that read a computer's journal say: the Frames' Event Viewer and Quince's Console. */
@TextHolder
final class MachineLogTexts {

    static final TextKey VIEWER = TextKey.of("jsc.event_viewer.title", "Event Viewer");
    static final TextKey LOCAL = TextKey.of("jsc.event_viewer.local", "Event Viewer (Local)");
    static final TextKey APPLICATION = TextKey.of("jsc.event_viewer.application", "Application");
    static final TextKey SECURITY = TextKey.of("jsc.event_viewer.security", "Security");
    static final TextKey SYSTEM = TextKey.of("jsc.event_viewer.system", "System");
    static final TextKey LEVEL = TextKey.of("jsc.event_viewer.level", "LEVEL");
    static final TextKey WHEN = TextKey.of("jsc.event_viewer.when", "DATE AND TIME");
    static final TextKey SOURCE = TextKey.of("jsc.event_viewer.source", "SOURCE");
    static final TextKey EVENT = TextKey.of("jsc.event_viewer.event", "ID");
    static final TextKey INFORMATION = TextKey.of("jsc.event_viewer.information", "Information");
    static final TextKey WARNING = TextKey.of("jsc.event_viewer.warning", "Warning");
    static final TextKey ERROR = TextKey.of("jsc.event_viewer.error", "Error");
    static final TextKey NONE = TextKey.of("jsc.event_viewer.none", "There are no events in this log.");
    static final TextKey PICK = TextKey.of("jsc.event_viewer.pick", "Pick an event to read it here.");
    static final TextKey REFRESH = TextKey.of("jsc.event_viewer.refresh", "Refresh");
    static final TextKey ERRORS_ONLY = TextKey.of("jsc.event_viewer.errors_only", "Show errors only");
    static final TextKey EVERYTHING = TextKey.of("jsc.event_viewer.everything", "Show every event");
    static final TextKey HELP = TextKey.of("jsc.event_viewer.help", "Help");
    static final TextKey LOG_NAME = TextKey.of("jsc.event_viewer.log_name", "Log Name: %s     Source: %s");
    static final TextKey EVENT_ID = TextKey.of("jsc.event_viewer.event_id", "Event ID: %s     Level: %s");
    static final TextKey LOGGED = TextKey.of("jsc.event_viewer.logged", "Logged: %s     Computer: %s");
    static final TextKey CONSOLE = TextKey.of("jsc.quince_console.title", "Console");
    static final TextKey ALL_MESSAGES = TextKey.of("jsc.quince_console.all_messages", "All Messages");
    static final TextKey PROBLEMS = TextKey.of("jsc.quince_console.problems", "Errors and Faults");
    static final TextKey THIS_START = TextKey.of("jsc.quince_console.this_start", "Since This Startup");
    static final TextKey FILTER = TextKey.of("jsc.quince_console.filter", "Filter");
    static final TextKey NO_MESSAGES = TextKey.of("jsc.quince_console.no_messages", "No messages");

    private MachineLogTexts() {
    }
}
