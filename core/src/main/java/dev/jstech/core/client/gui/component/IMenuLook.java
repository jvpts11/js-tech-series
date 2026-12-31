/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.ApiStatus;

/**
 * How a skin draws its menus where it draws them in a way of its own: how tall each entry is, how wide a menu of them,
 * and what is painted. The {@link ContextMenu} keeps what a menu does, opening, walking, taking a click, whatever the
 * look is.
 */
@ApiStatus.Experimental
public interface IMenuLook {

    /** The entries in the order this look has them: as they come, unless it says otherwise. */
    default List<ContextMenu.Item> arranged(final List<ContextMenu.Item> items) {
        return items;
    }

    /** How many of the first entries stand beside one another in a row at the menu's head; none by default. */
    default int strip(final List<ContextMenu.Item> items) {
        return 0;
    }

    /**
     * Whether a menu of those shows pictures before its words: where some entry has one, and none is ticked, for ticks
     * and pictures want the same room and a menu of ticks is one of choices, not of things.
     */
    default boolean pictured(final List<ContextMenu.Item> items) {
        return items.stream().anyMatch(item -> item.picture() != null)
                && items.stream().noneMatch(ContextMenu.Item::takesTick);
    }

    /** The room over the first entry and under the last. */
    int inset();

    /** How tall that entry is; {@code pictured} where some entry of its menu has a picture. */
    int rowHeight(ContextMenu.Item item, boolean pictured);

    /** How wide a menu of those is, {@code least} at the narrowest. */
    int width(Font font, List<ContextMenu.Item> items, int least);

    /** What lies under the entries. */
    void ground(GuiGraphics g, Font font, int x, int y, int w, int h);

    /** One entry, a line among them; {@code lit} where the mouse or the keyboard is on it. */
    void row(GuiGraphics g, Font font, ContextMenu.Item item, int x, int y, int w, int h, boolean lit, Room room);

    /** What a menu keeps room for before the words of its entries, so they all begin in one column. */
    record Room(boolean pictures, boolean ticks) {
    }
}
