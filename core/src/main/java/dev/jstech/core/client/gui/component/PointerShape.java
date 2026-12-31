/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import org.jetbrains.annotations.ApiStatus;

/**
 * The shape the pointer takes over what is under it, as a desktop's pointer does: the arrow over most things, the
 * I-beam over text that can be typed into, the pointing hand over a link, the open hand over what can be dragged
 * about and the closed one while it is, and the double arrow over an edge or a corner a window is given another size
 * by: from side to side, up and down, and from its top left to its bottom right or from its top right to its bottom
 * left.
 *
 * <p>What is under the pointer asks for its shape while it draws, as immediate-mode toolkits do: whatever draws
 * hovered asks, the last to ask wins, and a screen that draws its own pointer reads it after everything is drawn and
 * draws the shape its system has for it, or its arrow when it has none. A screen starts each frame with
 * {@link #begin()}, and a dialog over everything starts it again, since nothing under a dialog is reached.
 */
public enum PointerShape {
    ARROW, TEXT, LINK, GRAB, GRABBING,
    @ApiStatus.Experimental
    SIZE_ACROSS,
    @ApiStatus.Experimental
    SIZE_UPRIGHT,
    @ApiStatus.Experimental
    SIZE_FALLING,
    @ApiStatus.Experimental
    SIZE_RISING;

    /* The shape asked for this frame; the client draws on one thread. */
    private static PointerShape asked = ARROW;

    /** Starts a frame, or a layer over what was drawn before it: nothing has asked for a shape yet. */
    public static void begin() {
        asked = ARROW;
    }

    /** What is under the pointer asks for {@code shape}. */
    public static void ask(final PointerShape shape) {
        asked = shape;
    }

    /** The shape asked for since the frame began; the arrow when nothing asked. */
    public static PointerShape asked() {
        return asked;
    }
}
