/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.glasses;

import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the augmented reality glasses write over the world, kept apart from what draws it so a server can read it. */
@TextHolder
final class GlassesTexts {

    /* What they are linked through, and how full they are. */
    static final TextKey LINKED = TextKey.of("jsc.glasses.linked", "AR  %s  %s%%");
    static final TextKey UNLINKED = TextKey.of("jsc.glasses.unlinked", "AR  No network  %s%%");
    static final TextKey EVENT_LOG = TextKey.of("jsc.glasses.event_log", "EVENT LOG");
    static final TextKey CELSIUS = TextKey.of("jsc.glasses.celsius", "%s C");
    static final TextKey KILOWATTS = TextKey.of("jsc.glasses.kilowatts", "%s kW");
    static final TextKey WATTS = TextKey.of("jsc.glasses.watts", "%s W");
    static final TextKey STORED = TextKey.of("jsc.glasses.stored", "%s of %s");
    static final TextKey AWAY = TextKey.of("jsc.glasses.away", "%s  %s m");
    static final TextKey ON_NETWORK = TextKey.of("jsc.glasses.on_network", "Network %s");
    /* Over the desktop in the air, the computer's name. */
    static final TextKey REMOTE_CONTROL = TextKey.of("jsc.glasses.remote_control", "Remote Control: %s");

    /* The kinds of line, as short as beside a cable they have to be. */
    private static final TextKey ACCESS = TextKey.of("jsc.glasses.line.access", "Access line");
    private static final TextKey BACKBONE = TextKey.of("jsc.glasses.line.backbone", "Backbone line");
    private static final TextKey DISTANCE = TextKey.of("jsc.glasses.line.long_distance", "Long distance line");
    private static final TextKey COMPUTE = TextKey.of("jsc.glasses.line.hpc", "HPC line");
    private static final TextKey CRAFTING = TextKey.of("jsc.glasses.line.crafting", "Crafting line");

    private GlassesTexts() {
    }

    /** What a cable of {@code line} is called beside it. */
    static TextKey nameOf(final DataLine line) {
        return switch (line) {
            case ACCESS -> ACCESS;
            case BACKBONE -> BACKBONE;
            case LONG_DISTANCE -> DISTANCE;
            case HPC -> COMPUTE;
            case CRAFTING -> CRAFTING;
        };
    }
}
