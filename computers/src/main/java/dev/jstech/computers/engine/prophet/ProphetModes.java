/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;

/**
 * How a pluggable catalogue is open, told from the mode SHOW PDBS answers for it. A mode reaches a studio as a word to
 * be read in the player's language, so what it means is told by which word it is and never by how it reads.
 *
 * <p>Pure: no part of the game.
 */
public final class ProphetModes {

    private ProphetModes() {
    }

    /** Whether {@code mode} is that of a catalogue open for everything. */
    public static boolean readWrite(final Text mode) {
        return is(mode, ProphetDbTexts.MODE_READ_WRITE);
    }

    /** Whether {@code mode} is that of a catalogue open to be read and nothing more. */
    public static boolean readOnly(final Text mode) {
        return is(mode, ProphetDbTexts.MODE_READ_ONLY);
    }

    // By the key alone: a word that came over the network left its English behind.
    private static boolean is(final Text mode, final TextKey word) {
        return mode instanceof Text.Translated said && said.key().key().equals(word.key());
    }
}
