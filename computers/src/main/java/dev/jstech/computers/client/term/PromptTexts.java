/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.term;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What a prompt says on its own account, whichever terminal it is at. Kept apart from what draws it, so the language
 * generator can read it on a server too, where screens do not exist.
 */
@TextHolder
final class PromptTexts {

    /** Under the choices Tab goes round, when there are more than fit. */
    static final TextKey AND_MORE = TextKey.of("jsc.prompt.and_more", "and %s more");

    private PromptTexts() {
    }
}
