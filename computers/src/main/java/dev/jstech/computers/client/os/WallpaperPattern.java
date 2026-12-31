/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * The patterns Frames 95 and Quince OS 9 lay over the whole desktop in place of a picture: a tile of sixteen texels a
 * side, repeated. They are picked in those systems' own windows, and offered among the wallpapers of no other.
 */
enum WallpaperPattern implements IWallpaper {
    BRICKS("bricks", false),
    BUTTONS("buttons", false),
    QUARRY("quarry", false),
    WEAVE("weave", false),
    AZUL_LIGHT("azul_light", true),
    BUBBLES_POPPY("bubbles_poppy", true),
    CANDY_BAR("candy_bar", true),
    FOUNDATION("foundation", true),
    QUARRY_STONE("quarry_stone", true),
    WAVES_SUNNY("waves_sunny", true);

    private final String id;
    /** Whether it is Quince's rather than Frames'. */
    private final boolean quince;

    private static final String PREFIX = "pattern_";
    private static final int TILE = 16;

    WallpaperPattern(final String name, final boolean quince) {
        this.id = PREFIX + name;
        this.quince = quince;
    }

    /** The patterns of Quince OS 9, or of Frames 95. */
    static List<WallpaperPattern> of(final boolean quince) {
        return Arrays.stream(values()).filter(one -> one.quince == quince).toList();
    }

    @Override
    public String id() {
        return this.id;
    }

    @Override
    public boolean offered() {
        return false;
    }

    @Override
    public ResourceLocation picture(final boolean dark) {
        return WallpaperShelf.picture(JsComputers.MODID, this.id, false);
    }

    @Override
    public void paint(final GuiGraphics g, final int w, final int h, final boolean dark) {
        // Past its own size a texture begins again, which is all a pattern is.
        g.blit(this.picture(false), 0, 0, w, h, 0.0F, 0.0F, w, h, TILE, TILE);
    }

    @Override
    public void swatch(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        g.blit(this.picture(false), x, y, w, h, 0.0F, 0.0F, w, h, TILE, TILE);
    }
}
