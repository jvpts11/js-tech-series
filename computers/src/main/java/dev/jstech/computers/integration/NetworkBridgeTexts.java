/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * The words of the ME and Refined Computational Interfaces: what the other mod's terminals call our network's storage,
 * and why a craft asked of the other mod's network did not come. Kept apart from the adapters, which name the other
 * mod's classes, so they are read without it.
 */
@TextHolder
public final class NetworkBridgeTexts {

    /** Our network's storage, as AE2's terminals name it. */
    public static final TextKey OUR_STORAGE = TextKey.of("jsc.me_interface.storage", "J's Computers network");
    /** AE2, as an order's rows name where something came from. */
    public static final TextKey AE2 = TextKey.of("jsc.me_interface.supply", "AE2");
    public static final TextKey AE2_MISSING = TextKey.of("jsc.me_interface.missing",
            "AE2 cannot make %s now: it lacks %s");
    public static final TextKey AE2_REFUSED = TextKey.of("jsc.me_interface.refused", "AE2 took no crafting job for %s");
    public static final TextKey AE2_CANCELLED = TextKey.of("jsc.me_interface.cancelled",
            "AE2's crafting job for %s ended");
    /** Refined Storage, as an order's rows name where something came from. */
    public static final TextKey REFINED = TextKey.of("jsc.refined_interface.supply", "Refined Storage");
    public static final TextKey REFINED_CANNOT = TextKey.of("jsc.refined_interface.cannot",
            "Refined Storage cannot make %s now");
    public static final TextKey REFINED_ENDED = TextKey.of("jsc.refined_interface.ended",
            "Refined Storage's crafting task for %s ended short");
    public static final TextKey REFINED_NO_ROOM = TextKey.of("jsc.refined_interface.no_room",
            "Refined Storage has no room of its own for %s, so its crafting task could not finish: given up");
    public static final TextKey REFINED_GONE = TextKey.of("jsc.refined_interface.gone",
            "The Refined Computational Interface is gone or unloaded: what is made of %s stays in Refined Storage");

    private NetworkBridgeTexts() {
    }
}
