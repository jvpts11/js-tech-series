/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What a Sun Ray unit's waiting screen says. Kept apart from the screen so the language generator can read it on a
 * server too, where screens do not exist.
 */
@TextHolder
final class SunRayTexts {

    static final TextKey INSERT = TextKey.of("jsc.sun_ray.insert", "Insert your card");
    /* The status code the real units showed while they waited for a card. */
    static final TextKey STATUS = TextKey.of("jsc.sun_ray.status", "26 D");

    private SunRayTexts() {
    }
}
