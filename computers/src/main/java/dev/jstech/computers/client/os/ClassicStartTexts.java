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

/** What Frames 95's Start menu says. */
@TextHolder
final class ClassicStartTexts {

    static final TextKey PROGRAMS = TextKey.of("jsc.start_95.programs", "Programs");
    static final TextKey DOCUMENTS = TextKey.of("jsc.start_95.documents", "Documents");
    static final TextKey SETTINGS = TextKey.of("jsc.start_95.settings", "Settings");
    static final TextKey FIND = TextKey.of("jsc.start_95.find", "Find");
    static final TextKey FILES_OR_FOLDERS = TextKey.of("jsc.start_95.files_or_folders", "Files or Folders...");
    static final TextKey HELP = TextKey.of("jsc.start_95.help", "Help");
    static final TextKey SHUT_DOWN = TextKey.of("jsc.start_95.shut_down", "Shut Down...");
    static final TextKey EMPTY = TextKey.of("jsc.start_95.empty", "(Empty)");

    private ClassicStartTexts() {
    }
}
