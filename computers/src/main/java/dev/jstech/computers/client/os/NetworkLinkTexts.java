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

/** What the Network Manager says of the links its machines are on. */
@TextHolder
final class NetworkLinkTexts {

    static final TextKey SPEED = TextKey.of("jsc.network_links.speed", "%s · %s it/t");
    static final TextKey DOWN = TextKey.of("jsc.network_links.down", "%s · link down");
    static final TextKey PLACE = TextKey.of("jsc.network_links.place", "%s, %s, %s");
    static final TextKey BENDS = TextKey.of("jsc.network_links.bends",
            "%s, no link: its fibre bends at %s, and fibre only runs straight; an Optical Router there turns it.");
    static final TextKey TOO_LONG = TextKey.of("jsc.network_links.too_long",
            "%s, no link: a run of %s %s cables is longer than they reach (%s blocks).");
    static final TextKey RUN = TextKey.of("jsc.network_links.run", "Link up: a %s-block run of %s");
    static final TextKey RUN_THROUGH = TextKey.of("jsc.network_links.run_through",
            "Link up: a %s-block run of %s, through the Optical Router at %s");
    // A computer on Wi-Fi (computers/docs/design/wireless.md).
    static final TextKey WIFI = TextKey.of("jsc.network_links.wifi", "Wi-Fi");
    static final TextKey WIFI_EXPLAINED = TextKey.of("jsc.network_links.wifi_explained",
            "%s, Wi-Fi through %s: its card is %s (%s it/t), the access point %s (%s it/t); the older one sets the"
                    + " speed, as real Wi-Fi does.");
    static final TextKey PORTABLE_WIFI_EXPLAINED = TextKey.of("jsc.network_links.portable_wifi_explained",
            "%s, Wi-Fi through %s: it speaks %s (%s it/t), the access point %s (%s it/t); the older one sets the"
                    + " speed, as real Wi-Fi does.");

    private NetworkLinkTexts() {
    }
}
