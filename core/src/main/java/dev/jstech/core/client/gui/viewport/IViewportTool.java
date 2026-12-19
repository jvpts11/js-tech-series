/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import dev.jstech.core.gui.viewport.CellHit;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

/**
 * What a program does with the presses on its 3D view: a drawing program places and picks blocks with them. Each is
 * told the cell under the pointer, met on a face, or the floor there; a press the tool does not take turns the view.
 */
@ApiStatus.Experimental
public interface IViewportTool {

    /** A button pressed over the view; true when the tool takes it, so the view does not turn. */
    boolean pressed(Optional<CellHit> hit, int button);

    /** The pointer dragged while a press the tool took is held. */
    default void dragged(final Optional<CellHit> hit, final int button) {
        // Most tools act on the press alone.
    }

    /** The button of a press the tool took let go. */
    default void released(final Optional<CellHit> hit, final int button) {
        // Most tools act on the press alone.
    }

    /**
     * A click the tool left to the view, let go where it was pressed without dragging: a drawing program places or
     * erases a block on it, while a drag of the same button turns or pans the view.
     */
    default void clicked(final Optional<CellHit> hit, final int button) {
        // A tool that takes its presses whole needs no clicks.
    }

    /** The cell under the pointer, each frame the view is drawn. */
    default void hovered(final Optional<CellHit> hit) {
        // Most tools need only the presses.
    }
}
