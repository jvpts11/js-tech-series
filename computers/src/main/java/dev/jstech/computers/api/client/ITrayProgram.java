/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.host.IHostAddress;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/** A picture a program keeps in the tray of a desktop's panel while it has something to show there. */
@ApiStatus.Experimental
public interface ITrayProgram {

    /** The program it is of, whose window a click on it opens. */
    ResourceLocation program();

    /** Whether it stands in the tray of the desktop of {@code computer} now; asked every frame. */
    boolean shown(IHostAddress computer);

    /** How wide it is, 16 pixels at most. */
    default int width() {
        return 11;
    }

    /**
     * Draws it, {@link #width} wide and 11 tall, with its top left at {@code (x, y)}.
     *
     * @param ink the colour the panel writes in, for a picture that takes the panel's tone
     */
    void draw(GuiGraphics graphics, IHostAddress computer, int x, int y, int ink);

    /** The lines shown while the pointer rests on it. */
    default List<Component> tip(final IHostAddress computer) {
        return List.of();
    }
}
