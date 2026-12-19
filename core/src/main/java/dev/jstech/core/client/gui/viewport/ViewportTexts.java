/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import dev.jstech.core.gui.viewport.Orbit3D;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import org.jetbrains.annotations.ApiStatus;

/** The words a 3D view's helpers say: the faces of the cube of named views and the compass under it. */
@TextHolder
@ApiStatus.Experimental
public final class ViewportTexts {

    public static final TextKey FRONT = TextKey.of("gui.jscore.viewport.front", "FRONT");
    public static final TextKey BACK = TextKey.of("gui.jscore.viewport.back", "BACK");
    public static final TextKey LEFT = TextKey.of("gui.jscore.viewport.left", "LEFT");
    public static final TextKey RIGHT = TextKey.of("gui.jscore.viewport.right", "RIGHT");
    public static final TextKey TOP = TextKey.of("gui.jscore.viewport.top", "TOP");
    public static final TextKey BOTTOM = TextKey.of("gui.jscore.viewport.bottom", "BOTTOM");
    public static final TextKey NORTH = TextKey.of("gui.jscore.viewport.north", "N");
    public static final TextKey SOUTH = TextKey.of("gui.jscore.viewport.south", "S");
    public static final TextKey EAST = TextKey.of("gui.jscore.viewport.east", "E");
    public static final TextKey WEST = TextKey.of("gui.jscore.viewport.west", "W");

    private ViewportTexts() {
    }

    /** The name a view cube shows for the side the camera stands nearest. */
    public static TextKey sideOf(final Orbit3D.Preset side) {
        return switch (side) {
            case FRONT, ISOMETRIC -> FRONT;
            case BACK -> BACK;
            case LEFT -> LEFT;
            case RIGHT -> RIGHT;
            case TOP -> TOP;
            case BOTTOM -> BOTTOM;
        };
    }
}
