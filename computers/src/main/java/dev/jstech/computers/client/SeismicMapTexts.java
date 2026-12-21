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
 * The words a Seismic Map reads with (computers/docs/design/servers-and-racks.md), kept apart from its screen, which
 * exists only on a client, so a server reads them too.
 */
@TextHolder
public final class SeismicMapTexts {

    static final TextKey SHOWS = TextKey.of("jsc.seismic_map.shows", "%s at %s %s %s");
    static final TextKey AND_NEAR = TextKey.of("jsc.seismic_map.and_near", "%s; %s near");
    static final TextKey NO_ORE = TextKey.of("jsc.seismic_map.no_ore", "no ore in this band");

    private SeismicMapTexts() {
    }
}
