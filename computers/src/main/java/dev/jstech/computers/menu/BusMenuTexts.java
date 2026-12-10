/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What a bus's window tells the player when it refuses a change. */
@TextHolder
final class BusMenuTexts {

    static final TextKey ONE_HOURS_WINDOW = TextKey.of("jsc.bus.one_hours_window",
            "A bus holds only one hours window. Remove it first to set another.");
    static final TextKey STOCK_NEEDS_ITEM = TextKey.of("jsc.bus.stock_needs_item",
            "Write the item to watch first: its id, or a tag after #. Click the field with the item to write its id.");
    static final TextKey STOCK_NO_SUCH_ITEM = TextKey.of("jsc.bus.stock_no_such_item",
            "There is no item or tag called %s to watch.");

    private BusMenuTexts() {
    }
}
