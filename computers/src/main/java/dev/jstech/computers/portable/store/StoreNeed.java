/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.store;

import dev.jstech.core.text.TextKey;

/** What an app needs of the portable it is on, which its page in the store says and Droidix asks for since 2014. */
public enum StoreNeed {

    WIFI(StoreTexts.NEEDS_WIFI, StoreTexts.NEEDS_WIFI_NAME, StoreTexts.NEEDS_WIFI_WHY),
    PLACE(StoreTexts.NEEDS_PLACE, StoreTexts.NEEDS_PLACE_NAME, StoreTexts.NEEDS_PLACE_WHY),
    CAMERA(StoreTexts.NEEDS_CAMERA, StoreTexts.NEEDS_CAMERA_NAME, StoreTexts.NEEDS_CAMERA_WHY);

    private final TextKey word;
    private final TextKey asked;
    private final TextKey why;

    StoreNeed(final TextKey word, final TextKey asked, final TextKey why) {
        this.word = word;
        this.asked = asked;
        this.why = why;
    }

    /** What the app's page says it needs, in a word. */
    public TextKey word() {
        return word;
    }

    /** What is asked for, as the question before it is installed names it. */
    public TextKey asked() {
        return asked;
    }

    /** What it is asked for. */
    public TextKey why() {
        return why;
    }
}
