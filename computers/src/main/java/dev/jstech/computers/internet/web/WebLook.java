/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;

/** How much of a page's look a browser knows, which grew with the years (computers/docs/design/internet.md). */
public enum WebLook implements IStableId {
    /** Nothing: what asks for a page only to read what it says, as Postie does. */
    NONE(0),
    /** Where things stand, how big they are, and pictures, but no colour: the first browsers. */
    WORDS(1),
    /** The old tags' colours, coloured tables and a repeated ground too, and no style. */
    COLOURS(2),
    /** All of it. */
    STYLES(3);

    private static final StableIds<WebLook> IDS = StableIds.of(WebLook.class);

    private final int id;

    WebLook(final int id) {
        this.id = id;
    }

    /** The one of that id; {@link #NONE} for an id nobody has. */
    public static WebLook byId(final int id) {
        return IDS.byId(id, NONE);
    }

    @Override
    public int id() {
        return id;
    }
}
