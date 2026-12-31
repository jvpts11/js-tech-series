/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.client;

import dev.jstech.computers.client.os.BroughtLooks;
import dev.jstech.computers.client.os.WallpaperShelf;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/**
 * How the desktops a mod brings look, and the wallpapers it brings, registered from client setup.
 *
 * <p>A desktop goes in through the register event, on both sides, with the panel style that says what it does. What
 * is only seen goes in here: the frames its windows wear and six colours, of which every other shade is worked out.
 * One that says nothing here is drawn in the plainest look there is.
 */
@ApiStatus.Experimental
public final class DesktopLooks {

    private DesktopLooks() {
    }

    /** The frames a window can wear, by the desktops they were drawn for. */
    public enum Frames {
        /** Raised grey edges, as Frames 95 drew them. */
        BEVEL,
        /** Rounded and glossy, as Frames XP drew them. */
        LUNA,
        /** Glass, as Frames 7 drew them. */
        AERO,
        /** Thin and square, as Frames 10 drew them. */
        METRO,
        /** Flat, as Frames 11 and today's Linux desktops draw them. */
        FLAT,
        /** KDE 2's. */
        KDE2,
        /** GNOME 1's. */
        GNOME1,
        /** KDE 4's. */
        OXYGEN,
        /** GNOME 2's. */
        CLEARLOOKS,
        /** Quince OS 9's. */
        PLATINUM
    }

    /**
     * A desktop's own colours, each opaque ARGB. Declare them as a palette of your mod's, so a resource pack can
     * change them, and hand the palette over.
     *
     * @param desktop the ground behind everything, where no picture hangs
     * @param panel   its panel, and the band of a window's title
     * @param text    what the panel and the menu are written in
     * @param accent  rims, rules and marks
     * @param window  the ground inside its windows
     * @param title   what a window's title is written in
     */
    public record Colours(int desktop, int panel, int text, int accent, int window, int title) {
    }

    /**
     * Says how the desktop registered under {@code desktop} looks.
     *
     * @param colours   its colours, asked for each time a frame is drawn, as a palette hands them
     * @param wallpaper the wallpaper it hangs until its player picks one, a wallpaper of this class's
     *                  {@link #wallpaper}
     */
    public static void register(final ResourceLocation desktop, final Frames frames, final Supplier<Colours> colours,
                                final ResourceLocation wallpaper) {
        BroughtLooks.register(Objects.requireNonNull(desktop, "desktop"), Objects.requireNonNull(frames, "frames"),
                Objects.requireNonNull(colours, "colours"), Objects.requireNonNull(wallpaper, "wallpaper"));
    }

    /**
     * Adds a wallpaper, which every desktop then offers in its settings: the picture at
     * {@code textures/gui/wallpaper/<path>.png} of the id's namespace, 384 by 256, and one at {@code <path>_dark.png}
     * beside it for a desktop set to its dark theme, when there is one.
     *
     * <p>On monitors joined into a wide screen it hangs the picture of the same name in {@code wide/} beside them, 596
     * by 256 with the usual picture as its middle; without one, the usual picture covers the glass and loses some of
     * its top and foot.
     */
    public static void wallpaper(final ResourceLocation id) {
        WallpaperShelf.register(Objects.requireNonNull(id, "id"));
    }
}
