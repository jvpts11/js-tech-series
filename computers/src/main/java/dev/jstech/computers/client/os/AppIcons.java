/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A program's pictures inside its window (textures/gui/app/&lt;program&gt;/&lt;thing&gt;), each looked up once for the
 * desktop's look rather than on every frame that draws it: a window is handed its skin on every frame.
 */
final class AppIcons {

    private final String program;
    private final Map<String, ResourceLocation> found = new HashMap<>();
    @Nullable
    private String look;

    AppIcons(final String program) {
        this.program = program;
    }

    /** The picture {@code thing} in the look {@code skin}, the nearest there is. */
    ResourceLocation get(final String thing, final String skin) {
        if (!Objects.equals(skin, look)) {
            found.clear();
            look = skin;
        }
        return found.computeIfAbsent(thing, t -> SkinSprites.app(program, t, skin));
    }

    /** Draws the picture {@code thing}, authored {@code size} square, at its size from x, y. */
    void draw(final GuiGraphics g, final String thing, final String skin, final int x, final int y, final int size) {
        SkinSprites.draw(g, get(thing, skin), x, y, size, size, size);
    }
}
