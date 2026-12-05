/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.cable;

import dev.jstech.core.connect.RelativeFace;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What a cable's item says of how far the cable reaches, read from the cable itself. */
@TextHolder
public final class CableTexts {

    /** How many cables one run of it may be: past that the run carries nothing. */
    public static final TextKey REACH = TextKey.of("jscore.cable.reach", "Reaches %s cables in one run");
    /** A cable with no limit on the length of a run. */
    public static final TextKey ANY_LENGTH = TextKey.of("jscore.cable.any_length", "Reaches any length");
    /** A cable laid against a side of a block that takes that cable only on another of its sides. */
    public static final TextKey WRONG_SIDE = TextKey.of("jscore.cable.wrong_side",
            "%s does not take this cable on this side. Lay it against its %s.");
    /* The block's own sides, as a cable laid on the wrong one is told where to go. */
    public static final TextKey FRONT = TextKey.of("jscore.cable.side.front", "front");
    public static final TextKey BACK = TextKey.of("jscore.cable.side.back", "back");
    public static final TextKey LEFT = TextKey.of("jscore.cable.side.left", "left side");
    public static final TextKey RIGHT = TextKey.of("jscore.cable.side.right", "right side");
    public static final TextKey TOP = TextKey.of("jscore.cable.side.top", "top");
    public static final TextKey BOTTOM = TextKey.of("jscore.cable.side.bottom", "bottom");

    private CableTexts() {
    }

    /** What a cable laid on the wrong side is told to call that side of the block. */
    public static TextKey sideName(final RelativeFace face) {
        return switch (face) {
            case FRONT -> FRONT;
            case BACK -> BACK;
            case LEFT -> LEFT;
            case RIGHT -> RIGHT;
            case TOP -> TOP;
            case BOTTOM -> BOTTOM;
        };
    }
}
