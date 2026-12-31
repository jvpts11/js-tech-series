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

/** The Editor window's own title, apart from what {@link EditorTexts} covers. */
@TextHolder
final class EditorAppTexts {

    /** The page's name and the editor's, or on CDE the other way about. */
    static final TextKey TITLE = TextKey.of("jsc.editor_app.title", "%s - %s");
    /** What the Frames up to 10 call a page nobody has saved yet. */
    static final TextKey UNTITLED = TextKey.of("jsc.editor_app.untitled", "Untitled");

    private EditorAppTexts() {
    }
}
