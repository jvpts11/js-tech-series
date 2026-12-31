/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.core.jstechseries.tier.Era;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Hangs a desktop's wallpaper: the one the player chose, or the one the desktop ships with. Which pictures there
 * are, and which desktop ships which, is {@link WallpaperShelf}'s table and {@link DesktopLook}'s.
 */
final class WallpaperPainter {

    /* The systems that hang a picture of their own on whatever desktop they come up at. */
    private static final Map<String, WallpaperStyle> SYSTEM_PICTURES = Map.of("jsc:cachyos", WallpaperStyle.CACHYOS,
            "jsc:frames_server_2003", WallpaperStyle.SERVER_2003, "jsc:frames_server_2008",
            WallpaperStyle.SERVER_2008);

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
    static IWallpaper styleFor(final ResourceLocation desktopId, final Platform platform, final String choice) {
        return styleFor(desktopId, platform, choice, null, null);
    }

    /**
     * The same on hardware of {@code era}, where a desktop that wore an earlier face hangs that face's picture, for
     * the system {@code osId}, which hangs its own picture on its desktop where it has one (CachyOS on Plasma).
     */
    static IWallpaper styleFor(final ResourceLocation desktopId, final Platform platform, final String choice,
                                   @Nullable final Era era, @Nullable final ResourceLocation osId) {
        final IWallpaper chosen = WallpaperShelf.byId(choice);
        if (chosen != null) {
            return chosen;
        }
        final WallpaperStyle systems = osId == null ? null : SYSTEM_PICTURES.get(osId.toString());
        return systems != null ? systems : DesktopLook.of(desktopId).wallpaperOn(platform, era);
    }

    /**
     * The wallpaper {@code desktop} hangs with the player's {@code choice}: the chosen one, or its own; the theme's on
     * GNOME, KDE Plasma and Cinnamon from the Standard on.
     */
    static IWallpaper of(final DesktopState desktop, final String choice) {
        final DesktopPrefs prefs = desktop.prefs();
        final IWallpaper chosen = WallpaperShelf.byId(choice);
        final UnixInk unix = prefs.skin().unixInk();
        return chosen == null && unix != null ? UnixWalls.of(unix, prefs.lookEra())
                : styleFor(desktop.desktopId(), desktop.platform(), choice, prefs.lookEra(), desktop.osId());
    }

    /**
     * Whether the wallpaper {@code desktop} hangs is light where its icons stand. False for what is no picture of this
     * table: CDE's backdrops, a player's own desktop or drawing, and a system whose wallpapers are gone.
     */
    static boolean lightBehindIcons(final DesktopState desktop) {
        final DesktopPrefs prefs = desktop.prefs();
        if (desktop.panelStyle() == PanelStyle.CDE || desktop.player() != null
                || desktop.lacks(SystemTree.Role.WALLPAPER) || prefs.wallpaper().startsWith(PixWallpaper.PREFIX)) {
            return false;
        }
        // Droidix keeps its icons down the right side of the screen.
        return WallpaperTone.light(of(desktop, prefs.wallpaper()).picture(hangsDark(desktop)),
                desktop.panelStyle() == PanelStyle.DROIDIX);
    }

    /**
     * Whether the desktop hangs the dark picture of its wallpaper: Frames 10 and 11 set to their dark theme, and
     * Droidix while it is dark.
     */
    static boolean hangsDark(final DesktopState desktop) {
        if (desktop.panelStyle() == PanelStyle.DROIDIX) {
            return desktop.prefs().droidixDark();
        }
        return desktop.prefs().darkMode() && (desktop.panelStyle() == PanelStyle.FRAMES_11
                || desktop.panelStyle() == PanelStyle.FRAMES_10);
    }
}
