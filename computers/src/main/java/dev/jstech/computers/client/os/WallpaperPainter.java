/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.Platform;
import dev.jstech.core.jstechseries.tier.Era;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Hangs a desktop's wallpaper: the one the player chose, or the one the desktop ships with. Which pictures there
 * are, and which desktop ships which, is {@link WallpaperStyle}'s table and {@link DesktopLook}'s.
 */
final class WallpaperPainter {

    /* The systems that hang a picture of their own on whatever desktop they come up at. */
    private static final Map<String, WallpaperStyle> SYSTEM_PICTURES = Map.of("jsc:cachyos", WallpaperStyle.CACHYOS);

    private WallpaperPainter() {
    }

    /**
     * The style that hangs on {@code desktopId} running {@code platform} with the player's {@code choice}: the
     * chosen style when it names one, else whatever that desktop ships with there (FreeBSD's own picture for a
     * desktop installed on FreeBSD rather than the Linux one it hangs everywhere else). The one place this
     * choice is worked out, so what is painted and what a caller reads back as "the current wallpaper" can
     * never drift apart.
     *
     * @param desktopId the desktop drawn, whose look names the wallpaper it ships with
     * @param platform  the platform the desktop runs on, which the wallpaper it ships with follows
     * @param choice    the player's chosen style id, or empty for the desktop's own
     */
    static WallpaperStyle styleFor(final ResourceLocation desktopId, final Platform platform, final String choice) {
        return styleFor(desktopId, platform, choice, null, null);
    }

    /**
     * The same on hardware of {@code era}, where a desktop that wore an earlier face hangs that face's picture, for
     * the system {@code osId}, which hangs its own picture on its desktop where it has one (CachyOS on Plasma).
     */
    static WallpaperStyle styleFor(final ResourceLocation desktopId, final Platform platform, final String choice,
                                   @Nullable final Era era, @Nullable final ResourceLocation osId) {
        final WallpaperStyle chosen = WallpaperStyle.byId(choice);
        if (chosen != null) {
            return chosen;
        }
        final WallpaperStyle systems = osId == null ? null : SYSTEM_PICTURES.get(osId.toString());
        return systems != null ? systems : DesktopLook.of(desktopId).wallpaperOn(platform, era);
    }

    /**
     * Fills the desktop glass {@code (0,0)-(w,h)} with {@link #styleFor}'s wallpaper.
     *
     * @param g    the graphics context (pose already translated to the desktop origin)
     * @param dark whether the desktop is set to its dark theme
     */
    static void paint(final GuiGraphics g, final int w, final int h, final ResourceLocation desktopId,
                      final Platform platform, final String choice, final boolean dark, @Nullable final Era era,
                      @Nullable final ResourceLocation osId) {
        styleFor(desktopId, platform, choice, era, osId).paint(g, w, h, dark);
    }
}
