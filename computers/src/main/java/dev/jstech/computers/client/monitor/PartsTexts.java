/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The names a Holographic Monitor floats over a machine's parts drawn out of their seats. */
@TextHolder
final class PartsTexts {

    static final TextKey BOARD = TextKey.of("jsc.hologram.parts.board", "Board");
    static final TextKey PROCESSORS = TextKey.of("jsc.hologram.parts.processors", "Processors");
    static final TextKey MEMORY = TextKey.of("jsc.hologram.parts.memory", "Memory");
    static final TextKey CARDS = TextKey.of("jsc.hologram.parts.cards", "Cards");
    static final TextKey DISKS = TextKey.of("jsc.hologram.parts.disks", "Disks");
    static final TextKey POWER = TextKey.of("jsc.hologram.parts.power", "Power supply");
    static final TextKey COUNTED = TextKey.of("jsc.hologram.parts.counted", "%s x%s");
    /** Over a machine the network cannot take apart: off, out of reach, or with nothing in it. */
    static final TextKey NOT_KNOWN = TextKey.of("jsc.hologram.parts.not_known", "Its parts are not known now");

    private PartsTexts() {
    }
}
