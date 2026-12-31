/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** How somebody on the Messenger shows themselves to the others. */
@TextHolder
public enum Mood {

    FREE("free", TextKey.of("jsc.messenger.mood.free", "Available")),
    BUSY("busy", TextKey.of("jsc.messenger.mood.busy", "Busy")),
    AWAY("away", TextKey.of("jsc.messenger.mood.away", "Away")),
    /** Not here: signed in nowhere, or signed in and asking not to be seen. */
    OFF("off", TextKey.of("jsc.messenger.mood.off", "Not here"));

    private final String id;
    private final TextKey label;

    Mood(final String id, final TextKey label) {
        this.id = id;
        this.label = label;
    }

    /** What it is saved and sent as. */
    public String id() {
        return id;
    }

    public TextKey label() {
        return label;
    }

    /** The mood saved as {@code id}; available for anything else. */
    public static Mood byId(final String id) {
        for (final Mood mood : values()) {
            if (mood.id.equals(id)) {
                return mood;
            }
        }
        return FREE;
    }
}
