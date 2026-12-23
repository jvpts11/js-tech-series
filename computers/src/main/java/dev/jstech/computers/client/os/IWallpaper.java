/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * A wallpaper a desktop can hang: one of this mod's own ({@link WallpaperStyle}) or one another mod brought
 * ({@link WallpaperShelf}).
 *
 * <p>Each is a picture made at the size of the monitor's glass so it is drawn 1:1, and the thumbnail a player picks
 * from is the same picture drawn small.
 */
public interface IWallpaper {

    /** The size the pictures are made at, which is the monitor's glass. */
    int PICTURE_W = 384;
    int PICTURE_H = 256;

    /** The id a machine keeps this choice under, which never changes. */
    String id();

    /** Whether a player may pick it, or it is one desktop's own and never offered. */
    boolean offered();

    /** The picture to hang: the dark one on a dark desktop when it has one, its own otherwise. */
    ResourceLocation picture(boolean dark);

    /** Fills the glass {@code (0,0)-(w,h)} with it, its dark picture on a desktop set to its dark theme. */
    default void paint(final GuiGraphics g, final int w, final int h, final boolean dark) {
        g.blit(picture(dark), 0, 0, w, h, 0.0F, 0.0F, PICTURE_W, PICTURE_H, PICTURE_W, PICTURE_H);
    }

    /** A thumbnail of it at {@code (x, y)}: the same picture, drawn small. */
    default void swatch(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        g.blit(picture(false), x, y, w, h, 0.0F, 0.0F, PICTURE_W, PICTURE_H, PICTURE_W, PICTURE_H);
    }
}
