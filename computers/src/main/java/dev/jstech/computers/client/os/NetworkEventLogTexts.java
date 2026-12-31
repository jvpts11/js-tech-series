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

/** What the Network Manager's Log says as it is saved to a file, and the periods it and the monitors go back over. */
@TextHolder
final class NetworkEventLogTexts {

    static final TextKey LAST_HOUR = TextKey.of("jsc.event_log.filter.last_hour", "Last hour");
    static final TextKey LAST_DAY = TextKey.of("jsc.event_log.filter.last_day", "Last day");
    static final TextKey LAST_WEEK = TextKey.of("jsc.event_log.filter.last_week", "Last 7 days");
    static final TextKey EXPORT_TITLE = TextKey.of("jsc.event_log.export.title", "Export the event log");
    static final TextKey EXPORTED = TextKey.of("jsc.event_log.exported", "Exported to %s");
    static final TextKey TEXT_FILES = TextKey.of("jsc.event_log.text_files", "Text files");

    private NetworkEventLogTexts() {
    }
}
