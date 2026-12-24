/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.language;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What every language says the same way, whichever compiler found it. */
@TextHolder
final class LanguageTexts {

    /** A compiler's line: the file, the line, the column, the code and the message. */
    static final TextKey COMPLAINT = TextKey.of("jsc.language.complaint", "%s(%s,%s): error %s: %s");
    /** The same line for what stops nothing. */
    static final TextKey WARNING = TextKey.of("jsc.language.warning", "%s(%s,%s): warning %s: %s");
    /** The last line of a compiler that gave up counting. */
    static final TextKey MORE = TextKey.of("jsc.language.more", "too many errors; the rest were not reported");

    private LanguageTexts() {
    }
}
