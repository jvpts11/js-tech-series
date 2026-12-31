/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the firmware of Quince's machines says on the glass (computers/docs/design/quince.md): Open Firmware's page,
 * the Sad Quince's words and the start-up choosers'.
 *
 * <p>Kept apart from the screen that draws it, since the language generator loads every class that declares sentences,
 * on a server as well, where screens do not exist.
 */
@TextHolder
public final class QuinceFirmwareTexts {

    /** Open Firmware's word along the foot of the Sad Quince. */
    static final TextKey OF_FAULT = TextKey.of("jsc.quince.of.fault",
            "Open Firmware: hardware fault on the logic board");
    /** The words of the later firmwares' Sad Quince: EFI's and the Quince chip's. */
    static final TextKey SAD_EFI = TextKey.of("jsc.quince.sad.efi", "Your Quince has a hardware problem.");
    static final TextKey SAD_CHIP = TextKey.of("jsc.quince.sad.chip", "Your Quince needs to be revived.");
    /** The Startup Options: the line over the volumes, the gear's name and the button under the one picked. */
    static final TextKey LOADING_OPTIONS = TextKey.of("jsc.quince.options.loading", "Loading startup options...");
    static final TextKey OPTIONS = TextKey.of("jsc.quince.options.options", "Options");
    static final TextKey CONTINUE = TextKey.of("jsc.quince.options.continue", "Continue");

    private QuinceFirmwareTexts() {
    }

    static String of(final TextKey key) {
        return GameText.resolve(key.text());
    }
}
