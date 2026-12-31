/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.autopilot;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The colours Autopilot has names for, each by where it lies on the wheel, or by how light it is without a hue. */
@TextHolder
enum NamedHue {

    RED(TextKey.of("jsc.autopilot.hue.red", "red")),
    ORANGE(TextKey.of("jsc.autopilot.hue.orange", "orange")),
    BROWN(TextKey.of("jsc.autopilot.hue.brown", "brown")),
    YELLOW(TextKey.of("jsc.autopilot.hue.yellow", "yellow")),
    GREEN(TextKey.of("jsc.autopilot.hue.green", "green")),
    CYAN(TextKey.of("jsc.autopilot.hue.cyan", "cyan")),
    BLUE(TextKey.of("jsc.autopilot.hue.blue", "blue")),
    VIOLET(TextKey.of("jsc.autopilot.hue.violet", "violet")),
    PINK(TextKey.of("jsc.autopilot.hue.pink", "pink")),
    WHITE(TextKey.of("jsc.autopilot.hue.white", "white")),
    GRAY(TextKey.of("jsc.autopilot.hue.grey", "grey")),
    BLACK(TextKey.of("jsc.autopilot.hue.black", "black"));

    private final TextKey said;

    /* How far apart its parts have to be, of the strongest, for a colour to be more than a grey. */
    private static final float GREY = 0.16F;

    NamedHue(final TextKey said) {
        this.said = said;
    }

    /** What the colour is called. */
    TextKey said() {
        return this.said;
    }

    static NamedHue of(final int argb) {
        final int red = argb >> 16 & 0xFF;
        final int green = argb >> 8 & 0xFF;
        final int blue = argb & 0xFF;
        final int most = Math.max(red, Math.max(green, blue));
        final int spread = most - Math.min(red, Math.min(green, blue));
        if (most < 40) {
            return BLACK;
        }
        if (spread < most * GREY) {
            return most > 215 ? WHITE : GRAY;
        }
        final float around = red == most ? (green - blue) / (float) spread
                : green == most ? 2 + (blue - red) / (float) spread : 4 + (red - green) / (float) spread;
        final float degrees = (around * 60 + 360) % 360;
        if (degrees < 15 || degrees >= 345) {
            return RED;
        }
        if (degrees < 45) {
            return most < 170 ? BROWN : ORANGE;
        }
        return degrees < 70 ? YELLOW : degrees < 165 ? GREEN : degrees < 195 ? CYAN : degrees < 255 ? BLUE
                : degrees < 295 ? VIOLET : PINK;
    }
}
