/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.player.PlayerDesktop;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * How a desktop environment looks, found by its id: the skin its windows are drawn in, the one it wore on the
 * machines of an earlier age if it wore another, the colours of its chrome, and the wallpaper it ships with.
 *
 * <p>What a desktop does, where its panel sits and how its launcher opens, is its panel style, which the desktop
 * declares with everything else it is. This is the part that is only seen, so it lives on the client. A desktop
 * another mod brings says how it looks in a few colours, from which {@link BroughtLooks} makes one of these.
 *
 * @param skin           the skin its windows are drawn in
 * @param periodSkin     the skin it wore on Legacy-era hardware, or null when it looked the same or never ran there
 * @param transitionSkin the skin it wore on Transition-era hardware, or null when it looked as it does today
 * @param theme          the colours of its panel, launcher and windows
 * @param wallpaper      the wallpaper it ships with
 * @param freeBsdWallpaper the wallpaper it hangs when it comes from FreeBSD instead, or null when this desktop
 *                         hangs the same one everywhere (a Frames edition, which is never on FreeBSD; CDE, which
 *                         hangs no picture at all)
 * @param earlyWallpaper   the wallpaper it shipped with on hardware up to the Transition, when it wore another face
 *                         there and a picture with it (Quince OS X's Pulp), or null when the picture never changed
 * @param later            the faces it went on to on newer hardware than the ones above are for, oldest first; empty
 *                         for a desktop that has kept its face since (every one but ChromoOS's)
 */
public record DesktopLook(OsSkin skin, @Nullable OsSkin periodSkin, @Nullable OsSkin transitionSkin,
                          DesktopTheme theme, IWallpaper wallpaper, @Nullable IWallpaper freeBsdWallpaper,
                          @Nullable IWallpaper earlyWallpaper, List<Later> later) {

    /** What a desktop nobody registered a look for is drawn as: the first Frames edition, the plainest. */
    private static final DesktopLook FALLBACK =
            new DesktopLook(OsSkin.FRAMES_95, null, DesktopTheme.WIN95, WallpaperStyle.TEAL);

    private static final Map<ResourceLocation, DesktopLook> BY_DESKTOP = new HashMap<>();

    /*
     * The families that hang their own picture on every desktop that hangs one: OpenBSD its one sea, Solarix Sun's
     * blue up to the Transition and Prophet's red after.
     */
    private static final Map<Platform, Function<Era, WallpaperStyle>> FAMILY_PICTURES = Map.of(
            Platform.OPENBSD, era -> WallpaperStyle.OPENBSD_SEA,
            Platform.SOLARIX, era -> era == null || era.isAtMost(HardwareEra.TRANSITION) ? WallpaperStyle.SOLARIX_SUN
                    : WallpaperStyle.SOLARIX_PROPHET);

    static {
        register("frames_95", FALLBACK);
        register("frames_xp", new DesktopLook(OsSkin.FRAMES_XP, null, DesktopTheme.XP, WallpaperStyle.BLISS));
        register("frames_7", new DesktopLook(OsSkin.FRAMES_7, null, DesktopTheme.SEVEN, WallpaperStyle.HARMONY));
        register("frames_10", new DesktopLook(OsSkin.FRAMES_10, null, DesktopTheme.TEN, WallpaperStyle.HERO));
        register("frames_11", new DesktopLook(OsSkin.FRAMES_11, null, DesktopTheme.WIN11, WallpaperStyle.BLOOM));
        // Frames 12's windows are in the manner of its Autopilot's pane, under the Exa's own picture.
        register("frames_12", new DesktopLook(OsSkin.FRAMES_12, null, DesktopTheme.WIN11, WallpaperStyle.EXA));
        /*
         * Of the Unix desktops only KDE and GNOME wore other faces on older hardware, because only those two
         * install there at all: Cinnamon is a later desktop that needs a Standard machine. On the Legacy they are
         * KDE 2 and GNOME 1, on the Transition KDE 4 and GNOME 2. Each also carries FreeBSD's own wallpaper for
         * it, which a machine installed on FreeBSD hangs instead of the Linux one; the era never changes it.
         */
        register("kde_plasma", new DesktopLook(OsSkin.KDE_PLASMA, OsSkin.KDE_PLASMA_LEGACY,
                OsSkin.KDE_PLASMA_TRANSITION, DesktopTheme.KDE, WallpaperStyle.BREEZE, WallpaperStyle.FREEBSD_PLASMA,
                null, List.of(new Later(HardwareEra.ADVANCED, OsSkin.KDE_PLASMA_ADVANCED, WallpaperStyle.BREEZE),
                new Later(HardwareEra.EXA, OsSkin.KDE_PLASMA_EXA, WallpaperStyle.PLASMA_EXA))));
        register("gnome", new DesktopLook(OsSkin.GNOME, OsSkin.GNOME_LEGACY, OsSkin.GNOME_TRANSITION,
                DesktopTheme.GNOME, WallpaperStyle.ADWAITA, WallpaperStyle.FREEBSD_GNOME, null,
                List.of(new Later(HardwareEra.ADVANCED, OsSkin.GNOME_ADVANCED, WallpaperStyle.ADWAITA),
                new Later(HardwareEra.EXA, OsSkin.GNOME_EXA, WallpaperStyle.GNOME_EXA))));
        register("cinnamon", new DesktopLook(OsSkin.CINNAMON, null, null, DesktopTheme.CINNAMON,
                WallpaperStyle.MINT_Y, WallpaperStyle.FREEBSD_CINNAMON, null, List.of(
                new Later(HardwareEra.EXA, OsSkin.CINNAMON_EXA, WallpaperStyle.CINNAMON_EXA))));
        register("cde", new DesktopLook(OsSkin.CDE, null, DesktopTheme.CDE_DEFAULT, WallpaperStyle.MOTIF));
        register("droidix", new DesktopLook(OsSkin.DROIDIX, null, DesktopTheme.GNOME, WallpaperStyle.DROIDIX));
        // ChromoOS wears one face an age, each with its own hills: the Standard's, the Advanced's and the Exa's.
        register("chromo_os", new DesktopLook(OsSkin.CHROMO_STANDARD, null, null, DesktopTheme.CHROMO,
                WallpaperStyle.CHROMO_STANDARD, null, null, List.of(
                new Later(HardwareEra.ADVANCED, OsSkin.CHROMO_ADVANCED, WallpaperStyle.CHROMO_ADVANCED),
                new Later(HardwareEra.EXA, OsSkin.CHROMO_EXA, WallpaperStyle.CHROMO_EXA))));
        register("openwindows", new DesktopLook(OsSkin.OPEN_LOOK, null, DesktopTheme.CDE_DEFAULT,
                WallpaperStyle.OPEN_LOOK));
        register("ctwm", new DesktopLook(OsSkin.CTWM, null, DesktopTheme.CDE_DEFAULT, WallpaperStyle.NETBSD));
        /*
         * Quince's: each of its classic systems has the one face, and Quince OS X and its Server wear Pulp on the
         * Legacy and the Transition and the flat face from the Standard on, each with the picture it came with.
         */
        register("quince_system", new DesktopLook(OsSkin.QUINCE_ONE_BIT, null, DesktopTheme.QUINCE_CLASSIC,
                WallpaperStyle.QUINCE_CHECKER));
        register("quince_os_9", new DesktopLook(OsSkin.QUINCE_PLATINUM, null, DesktopTheme.QUINCE_CLASSIC,
                WallpaperStyle.QUINCE_BLUE));
        final DesktopLook osX = new DesktopLook(OsSkin.QUINCE_FLAT, OsSkin.QUINCE_PULP, OsSkin.QUINCE_PULP,
                DesktopTheme.QUINCE_X, WallpaperStyle.QUINCE_RIDGE, null, WallpaperStyle.QUINCE_PULP);
        register("quince_os_x", osX);
        register("quince_os_x_server", osX);
        register("quinceos", new DesktopLook(OsSkin.QUINCE_OS, null, DesktopTheme.QUINCE_X,
                WallpaperStyle.QUINCE_HILLS));
        register("quinceos_30", new DesktopLook(OsSkin.QUINCE_GLASS, null, DesktopTheme.QUINCE_X,
                WallpaperStyle.QUINCE_GLASS));
    }

    public DesktopLook {
        later = List.copyOf(later);
    }

    /** The same look, with no newer face than the one it has (every desktop but ChromoOS's). */
    public DesktopLook(final OsSkin skin, @Nullable final OsSkin periodSkin, @Nullable final OsSkin transitionSkin,
                       final DesktopTheme theme, final IWallpaper wallpaper,
                       @Nullable final IWallpaper freeBsdWallpaper, @Nullable final IWallpaper earlyWallpaper) {
        this(skin, periodSkin, transitionSkin, theme, wallpaper, freeBsdWallpaper, earlyWallpaper, List.of());
    }

    /** The same look, with no FreeBSD wallpaper of its own and no Transition face (a Frames edition, or CDE). */
    public DesktopLook(final OsSkin skin, @Nullable final OsSkin periodSkin, final DesktopTheme theme,
                       final IWallpaper wallpaper) {
        this(skin, periodSkin, null, theme, wallpaper, null, null);
    }

    /** The look of the desktop under that id, or the plainest one when none was registered for it. */
    public static DesktopLook of(@Nullable final ResourceLocation desktopId) {
        final DesktopLook registered = desktopId == null ? null : BY_DESKTOP.get(desktopId);
        if (registered != null) {
            return registered;
        }
        final DesktopLook brought = desktopId == null ? null : BroughtLooks.of(desktopId);
        if (brought != null) {
            return brought;
        }
        // A player's desktop is made while the game runs, so its look is made from what it declared.
        final PlayerDesktop player = PlayerSystems.knownDesktop(desktopId);
        return player == null ? FALLBACK : PlayerLooks.of(player);
    }

    /**
     * The skin for hardware of {@code era}. The Frames editions already are their era (95 is Legacy, 7 is
     * Transition, 11 is Advanced), so only a desktop that outlived its first faces has others to wear: its period
     * one up to the Legacy, its Transition one there, and today's from the Standard on, but for a desktop whose face
     * changed again after it.
     */
    public OsSkin skinOn(@Nullable final Era era) {
        if (era == null) {
            return this.skin;
        }
        final Later newer = this.laterOn(era);
        if (newer != null) {
            return newer.skin();
        }
        if (this.periodSkin != null && era.isAtMost(HardwareEra.LEGACY)) {
            return this.periodSkin;
        }
        return this.transitionSkin != null && era == HardwareEra.TRANSITION ? this.transitionSkin : this.skin;
    }

    /**
     * The wallpaper this desktop ships with on {@code platform}: its FreeBSD one there when it has one, its
     * usual one everywhere else. The wallpaper comes with the system, not with the desktop alone.
     */
    public IWallpaper wallpaperOn(final Platform platform) {
        return wallpaperOn(platform, null);
    }

    /**
     * The same, on hardware of {@code era}: the system's own picture where its family hangs one on every desktop
     * that hangs a picture at all (computers/docs/design/operating-systems.md), the earlier picture where this desktop
     * shipped one up to that era, else its FreeBSD one there and its usual one everywhere else.
     */
    public IWallpaper wallpaperOn(final Platform platform, @Nullable final Era era) {
        final Function<Era, WallpaperStyle> family = FAMILY_PICTURES.get(platform);
        if (family != null && this.wallpaper != WallpaperStyle.MOTIF && this.wallpaper != WallpaperStyle.OPEN_LOOK) {
            return family.apply(era);
        }
        final Later newer = era == null ? null : this.laterOn(era);
        if (newer != null) {
            return newer.wallpaper();
        }
        if (this.earlyWallpaper != null && era != null && era.isAtMost(HardwareEra.TRANSITION)) {
            return this.earlyWallpaper;
        }
        return platform == Platform.FREEBSD && this.freeBsdWallpaper != null ? this.freeBsdWallpaper : this.wallpaper;
    }

    /* The newest face it went on to that hardware of {@code era} reaches, or null when it reaches none. */
    @Nullable
    private Later laterOn(final Era era) {
        Later reached = null;
        for (final Later one : this.later) {
            if (era.isAtLeast(one.from())) {
                reached = one;
            }
        }
        return reached;
    }

    private static void register(final String path, final DesktopLook look) {
        BY_DESKTOP.put(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path), look);
    }

    /**
     * A face a desktop went on to.
     *
     * @param from      the first era it wears it on
     * @param skin      the skin its windows are drawn in from there
     * @param wallpaper the wallpaper it ships with from there
     */
    public record Later(Era from, OsSkin skin, IWallpaper wallpaper) {
    }
}
