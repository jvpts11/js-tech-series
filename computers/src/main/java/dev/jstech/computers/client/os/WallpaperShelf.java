/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.PanelStyle;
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

    /* Where every wallpaper's picture is, in its mod's namespace. */
    private static final String FOLDER = "textures/gui/wallpaper/";
    private static final Map<String, IWallpaper> BY_ID = new LinkedHashMap<>();

    static {
        for (final WallpaperStyle style : WallpaperStyle.values()) {
            BY_ID.put(style.id(), style);
        }
        for (final WallpaperPattern pattern : WallpaperPattern.values()) {
            BY_ID.put(pattern.id(), pattern);
        }
    }

    private WallpaperShelf() {
    }

    /**
     * Adds another mod's wallpaper: the picture at {@code textures/gui/wallpaper/<path>.png} of its namespace, and
     * {@code <path>_dark.png} beside it for a desktop set to its dark theme, when there is one; and the same names in
     * {@code wide/} for monitors joined into a wide screen, when there are.
     */
    public static void register(final ResourceLocation id) {
        BY_ID.putIfAbsent(id.toString(), new Brought(id));
    }

    /** The wallpaper a machine keeps under that id, or null for none, which means the desktop's own. */
    @Nullable
    static IWallpaper byId(@Nullable final String id) {
        return id == null ? null : BY_ID.get(id);
    }

    /**
     * The wallpapers a player may pick on that desktop, in the order they are offered: those its system comes with,
     * those other mods brought, and the one that hangs there now, {@code chosen}, wherever it is from.
     */
    static List<IWallpaper> offered(final PanelStyle desktop, final String chosen) {
        final List<IWallpaper> out = new ArrayList<>();
        for (final IWallpaper each : BY_ID.values()) {
            if (each.offered(desktop) || each.offered() && each.id().equals(chosen)) {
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

    /**
     * The same picture painted on to both sides, for a wide screen: the file of its name in {@code wide/} beside it;
     * null when nobody painted one.
     */
    @Nullable
    static ResourceLocation wide(final ResourceLocation picture) {
        final ResourceLocation wide = picture.withPath(path -> path.replace(FOLDER, FOLDER + "wide/"));
        return SkinSprites.exists(wide) ? wide : null;
    }

    private static ResourceLocation texture(final String namespace, final String name) {
        return ResourceLocation.fromNamespaceAndPath(namespace, FOLDER + name + ".png");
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
