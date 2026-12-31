/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.CascadeLayout;
import net.minecraft.client.gui.GuiGraphics;

/** How a system draws the panels of its Start menu's folders. */
interface IStartCascadeLook {

    /** How large its entries' words are, against the desktop's own. */
    float scale();

    /** A panel's ground, its border and its shadow. */
    void panel(GuiGraphics g, CascadeLayout.Panel panel);

    /** The ground of an entry in {@code cell}: lit under the cursor, or marked as new. */
    void row(GuiGraphics g, int[] cell, boolean lit, boolean fresh);

    /** The rule between two groups of entries. */
    void rule(GuiGraphics g, int[] cell);

    /** What an entry's words and its folder's arrow are written in. */
    int ink(boolean lit);
}
