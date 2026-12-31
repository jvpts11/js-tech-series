/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * How a notebook spends its battery (computers/docs/design/power.md): what share of its clock it works at, and what
 * share of its parts' watts that takes. A processor held back draws less by more than it loses, and one let go draws
 * more by more than it gains, as real ones do; between the two it runs as it was made to.
 */
@TextHolder
public enum PowerMode {

    SAVER("saver", 0.6, 0.45, TextKey.of("jsc.power_mode.saver", "Saver")),
    BALANCED("balanced", 1.0, 1.0, TextKey.of("jsc.power_mode.balanced", "Balanced")),
    BEST("best", 1.1, 1.3, TextKey.of("jsc.power_mode.best", "Best"));

    private final String id;
    private final double clock;
    private final double watts;
    private final TextKey label;

    PowerMode(final String id, final double clock, final double watts, final TextKey label) {
        this.id = id;
        this.clock = clock;
        this.watts = watts;
        this.label = label;
    }

    /** The mode written as {@code word}, or null when none is. */
    @Nullable
    public static PowerMode of(final String word) {
        final String said = word.strip().toLowerCase(Locale.ROOT);
        for (final PowerMode mode : values()) {
            if (mode.id.equals(said)) {
                return mode;
            }
        }
        return null;
    }

    /** How it is written, in a setting and in a save. */
    public String id() {
        return this.id;
    }

    /** The share of its clock the machine works at. */
    public double clock() {
        return this.clock;
    }

    /** The share of its parts' watts it draws at the same load. */
    public double watts() {
        return this.watts;
    }

    /** What it is called. */
    public TextKey label() {
        return this.label;
    }
}
