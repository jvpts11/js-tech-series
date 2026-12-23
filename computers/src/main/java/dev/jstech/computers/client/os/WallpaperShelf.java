/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Every wallpaper there is, by the id a machine keeps its choice under: this mod's own first, in the order of
 * {@link WallpaperStyle}, then those other mods brought, in the order they came.
 */
public final class WallpaperShelf {

    private static final Map<String, IWallpaper> BY_ID = new LinkedHashMap<>();

    static {
        for (final WallpaperStyle style : WallpaperStyle.values()) {
            BY_ID.put(style.id(), style);
        }
    }

    private WallpaperShelf() {
    }

    /**
     * Adds another mod's wallpaper: the picture at {@code textures/gui/wallpaper/<path>.png} of its namespace, and
     * {@code <path>_dark.png} beside it for a desktop set to its dark theme, when there is one.
     */
    public static void register(final ResourceLocation id) {
        BY_ID.putIfAbsent(id.toString(), new Brought(id));
    }

    /** The wallpaper a machine keeps under that id, or null for none, which means the desktop's own. */
    @Nullable
    static IWallpaper byId(@Nullable final String id) {
        return id == null ? null : BY_ID.get(id);
    }

    /** The wallpapers a player may pick, in the order they are offered. */
    static List<IWallpaper> offered() {
        final List<IWallpaper> out = new ArrayList<>();
        for (final IWallpaper each : BY_ID.values()) {
            if (each.offered()) {
                out.add(each);
            }
        }
        return out;
    }

    /** A thumbnail of the wallpaper under that id at {@code (x, y)}; none is the desktop's own, drawn plain. */
    static void swatch(final GuiGraphics g, final int x, final int y, final int w, final int h,
                       @Nullable final String id) {
        final IWallpaper wallpaper = byId(id);
        if (wallpaper == null) {
            g.fill(x, y, x + w, y + h, WallpaperPalette.get().defaultSwatch());
        } else {
            wallpaper.swatch(g, x, y, w, h);
        }
    }

    /** The picture under {@code name} of a namespace, the dark one on a dark desktop where there is one. */
    static ResourceLocation picture(final String namespace, final String name, final boolean dark) {
        if (dark) {
            final ResourceLocation night = texture(namespace, name + "_dark");
            if (SkinSprites.exists(night)) {
                return night;
            }
        }
        return texture(namespace, name);
    }

    private static ResourceLocation texture(final String namespace, final String name) {
        return ResourceLocation.fromNamespaceAndPath(namespace, "textures/gui/wallpaper/" + name + ".png");
    }

    /* One another mod brought. */
    private record Brought(ResourceLocation key) implements IWallpaper {

        @Override
        public String id() {
            return key.toString();
        }

        @Override
        public boolean offered() {
            return true;
        }

        @Override
        public ResourceLocation picture(final boolean dark) {
            return WallpaperShelf.picture(key.getNamespace(), key.getPath(), dark);
        }
    }
}
