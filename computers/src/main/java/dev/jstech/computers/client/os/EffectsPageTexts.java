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

/** The note a machine whose graphics cannot run the effects shows over them. */
@TextHolder
final class EffectsPageTexts {

    static final TextKey BASIC_NOTE = TextKey.of("jsc.settings.effects.basic_note",
            "The graphics are too weak for these effects, so all are off. A stronger card brings back what is "
                    + "chosen here.");

    private EffectsPageTexts() {
    }
}
