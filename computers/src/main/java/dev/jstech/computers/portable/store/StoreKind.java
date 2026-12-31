/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.store;

import dev.jstech.core.text.TextKey;

/** The kinds of app the mobile systems' stores sort theirs into, in the order their categories list them. */
public enum StoreKind {

    TOOLS(StoreTexts.TOOLS),
    MONEY(StoreTexts.MONEY),
    TALK(StoreTexts.TALK),
    MUSIC(StoreTexts.MUSIC),
    PICTURES(StoreTexts.PICTURES),
    INTERNET(StoreTexts.INTERNET),
    /** What players say is a game; none of the systems' own is. */
    GAMES(StoreTexts.GAMES);

    private final TextKey word;

    StoreKind(final TextKey word) {
        this.word = word;
    }

    /** What the stores call it. */
    public TextKey word() {
        return word;
    }
}
