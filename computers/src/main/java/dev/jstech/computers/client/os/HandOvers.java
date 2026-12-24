/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import org.jetbrains.annotations.Nullable;

/**
 * When a terminal may give its glass to a program: only as the answer to a line its own player typed in it, once for
 * each line. A machine that names a program with nothing typed (into a view drawn on a monitor's face in the world,
 * into a prompt that opened by itself) is not obeyed, because what runs on the glass acts for the player at it.
 */
public final class HandOvers {

    /* The last line this terminal's player sent, until something is made of it; null for none. */
    @Nullable
    private String line;

    /** That its player sent {@code typed} from this terminal: a line, or the answer to what a program asked. */
    public void typed(final String typed) {
        this.line = typed;
    }

    /** Whether something the player typed is still owed what it opens; what it opened is then no longer owed. */
    public boolean take() {
        final boolean owed = this.line != null;
        this.line = null;
        return owed;
    }

    /**
     * How {@code program}, which the machine says takes the glass, reads the keyboard, told the line it was opened by;
     * null when nobody typed anything here that could have opened it, or this game knows no such program.
     */
    @Nullable
    public TtyEditor.IKeys take(final String program) {
        final String opened = this.line;
        if (!take()) {
            return null;
        }
        final TtyEditor.IKeys keys = TtyEditors.flavourOf(program);
        if (keys != null) {
            keys.openedBy(opened);
        }
        return keys;
    }
}
