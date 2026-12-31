/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.ApiStatus;

/** The little picture before an entry of a {@link ContextMenu}, drawn by the skins whose menus show them. */
@FunctionalInterface
@ApiStatus.Experimental
public interface IMenuPicture {

    /** Draws it in a square of {@code side}, its corner at that place, which need not be whole. */
    void draw(GuiGraphics g, float x, float y, float side);
}
