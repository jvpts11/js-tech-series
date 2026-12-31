/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.os.PanelStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * A wallpaper a desktop can hang: one of this mod's own ({@link WallpaperStyle}) or one another mod brought
 * ({@link WallpaperShelf}).
 *
 * <p>Each is a picture made at the size of the monitor's glass so it is drawn 1:1, and the thumbnail a player picks
 * from is the same picture drawn small. For monitors joined into a wide screen there is the same picture painted on to
 * both its sides, the middle of it unchanged, of which as much is hung as that glass is wide.
 */
public interface IWallpaper {

    /** The size the pictures are made at, which is the monitor's glass. */
    int PICTURE_W = MonitorGlass.WIDTH;
    int PICTURE_H = MonitorGlass.HEIGHT;
    /** How wide the ones for a wide screen are, which is the widest glass there is. */
    int WIDE_W = MonitorGlass.WIDEST;
    /** How much wider than its shape a picture is still drawn whole: a glass a pixel off is no wide screen. */
    int SLACK = 4;

    /** The id a machine keeps this choice under, which never changes. */
    String id();

    /** Whether a player may pick it, or it is one desktop's own and never offered. */
    boolean offered();

    /** Whether it is offered on that desktop; one another mod brought is offered on every one. */
    default boolean offered(final PanelStyle desktop) {
        return this.offered();
    }

    /** The picture to hang: the dark one on a dark desktop when it has one, its own otherwise. */
    ResourceLocation picture(boolean dark);

    /** Fills the glass {@code (0,0)-(w,h)} with it, its dark picture on a desktop set to its dark theme. */
    default void paint(final GuiGraphics g, final int w, final int h, final boolean dark) {
        final ResourceLocation picture = picture(dark);
        if (!isWide(w, h)) {
            g.blit(picture, 0, 0, w, h, 0.0F, 0.0F, PICTURE_W, PICTURE_H, PICTURE_W, PICTURE_H);
            return;
        }
        final ResourceLocation wide = WallpaperShelf.wide(picture);
        if (wide != null) {
            final int from = wideShown(w, h);
            g.blit(wide, 0, 0, w, h, (WIDE_W - from) / 2.0F, 0.0F, from, PICTURE_H, WIDE_W, PICTURE_H);
            return;
        }
        // One nobody painted on to its sides covers the glass, its top and foot left out rather than stretched.
        final int from = Math.max(1, Math.min(PICTURE_H, Math.round((float) PICTURE_W * h / w)));
        g.blit(picture, 0, 0, w, h, 0.0F, (PICTURE_H - from) / 2.0F, PICTURE_W, from, PICTURE_W, PICTURE_H);
    }

    /** Whether a desktop of that size is on a wide screen, for which the usual picture is too narrow. */
    static boolean isWide(final int w, final int h) {
        return (long) w * PICTURE_H > (long) h * (PICTURE_W + SLACK);
    }

    /** How much of a wide picture's width a desktop of that size shows, out of its middle. */
    static int wideShown(final int w, final int h) {
        return Math.max(PICTURE_W, Math.min(WIDE_W, Math.round((float) PICTURE_H * w / Math.max(1, h))));
    }

    /** A thumbnail of it at {@code (x, y)}: the same picture, drawn small. */
    default void swatch(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        g.blit(picture(false), x, y, w, h, 0.0F, 0.0F, PICTURE_W, PICTURE_H, PICTURE_W, PICTURE_H);
    }
}
