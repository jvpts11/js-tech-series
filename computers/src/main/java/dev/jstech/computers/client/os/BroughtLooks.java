/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.api.client.DesktopLooks;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The looks of the desktops other mods bring (computers/docs/design/api.md), each made from the few colours it says,
 * as the look of a desktop a player wrote is.
 */
public final class BroughtLooks {

    private static final Map<ResourceLocation, Said> SAID = new HashMap<>();
    private static final Map<ResourceLocation, Made> MADE = new HashMap<>();

    private BroughtLooks() {
    }

    /** Says how the desktop under {@code desktop} looks. */
    public static void register(final ResourceLocation desktop, final DesktopLooks.Frames frames,
                                final Supplier<DesktopLooks.Colours> colours, final ResourceLocation wallpaper) {
        SAID.put(desktop, new Said(frames, colours, wallpaper));
    }

    /** The look of that desktop, or null when no mod said one; made again when a resource pack recolours it. */
    @Nullable
    static DesktopLook of(final ResourceLocation desktop) {
        final Said said = SAID.get(desktop);
        if (said == null) {
            return null;
        }
        final DesktopLooks.Colours now = said.colours().get();
        final Made made = MADE.get(desktop);
        if (made != null && made.colours().equals(now)) {
            return made.look();
        }
        final IWallpaper wallpaper = WallpaperShelf.byId(said.wallpaper().toString());
        final DesktopLook look = PlayerLooks.lookOf(said.frames().name().toLowerCase(Locale.ROOT),
                PlayerLooks.colours(now.desktop(), now.panel(), now.text(), now.accent(), now.window(), now.title()),
                wallpaper == null ? WallpaperStyle.TEAL : wallpaper);
        MADE.put(desktop, new Made(now, look));
        return look;
    }

    /* What a mod said of its desktop. */
    private record Said(DesktopLooks.Frames frames, Supplier<DesktopLooks.Colours> colours,
                        ResourceLocation wallpaper) {
    }

    /* A look as made, with the colours it was made in. */
    private record Made(DesktopLooks.Colours colours, DesktopLook look) {
    }
}
