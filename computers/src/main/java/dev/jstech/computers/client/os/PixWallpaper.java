/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.MachineAt;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestWallpaperImagePayload;
import dev.jstech.computers.os.fs.PixImage;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A picture a player drew, hanging on the desktop of the machine it was drawn on.
 *
 * <p>Held for as long as it stays chosen and asked for once, because a wallpaper is drawn every frame and reading a
 * file that often would be absurd. Each machine's picture is held apart: the desktop a player has open and the
 * monitors showing other machines in the world draw at once, and with one picture between them they took it from each
 * other every frame and the wallpaper blinked. A picture that cannot be found leaves the desktop with the plain
 * wallpaper rather than with nothing.
 */
public final class PixWallpaper {

    /** What a wallpaper choice looks like when it names a picture rather than one of the built-in styles. */
    public static final String PREFIX = PixImage.AS_WALLPAPER;
    /* The most pictures asked for before every one is forgotten and asked for again: a few desktops' worth. */
    private static final int MOST = 32;
    private static final String KEY_JOIN = "|";
    /* Each machine's picture, by machine and path (keyOf); and every one asked for, held or not yet answered. */
    private static final Map<String, PixImage> PICTURES = new HashMap<>();
    private static final Set<String> ASKED = new HashSet<>();

    private PixWallpaper() {
    }

    /** The path inside a wallpaper choice, or empty when the choice is not a picture. */
    public static String pathOf(final String choice) {
        return choice != null && choice.startsWith(PREFIX) ? choice.substring(PREFIX.length()) : "";
    }

    /** A choice that names {@code path} as the wallpaper. */
    public static String choiceFor(final String path) {
        return PREFIX + path;
    }

    /**
     * Says which picture the desktop wants, asking the machine for it when it is a new one.
     *
     * <p>Called from the draw, so it has to do nothing at all in the ordinary case, which is the same
     * picture as last frame.
     */
    public static void want(@Nullable final IHostAddress host, final String choice) {
        final String path = pathOf(choice);
        if (path.isEmpty() || host == null) {
            return;
        }
        final String key = keyOf(host, path);
        if (ASKED.contains(key)) {
            return;
        }
        if (ASKED.size() >= MOST) {
            clear();
        }
        ASKED.add(key);
        PacketDistributor.sendToServer(new RequestWallpaperImagePayload(host, path));
    }

    /** Takes the picture the machine at {@code host} sent back, when its desktop asked for that path. */
    public static void accept(final IHostAddress host, final String path, final String content) {
        final String key = keyOf(host, path);
        if (!ASKED.contains(key)) {
            return;
        }
        final PixImage image = content.isEmpty() ? null : PixImage.decode(content);
        if (image == null) {
            PICTURES.remove(key);
        } else {
            PICTURES.put(key, image);
        }
    }

    /** The picture {@code choice} names on {@code host}'s desktop, or null while it is not here or names none. */
    @Nullable
    static PixImage held(@Nullable final IHostAddress host, final String choice) {
        final String path = pathOf(choice);
        return path.isEmpty() || host == null ? null : PICTURES.get(keyOf(host, path));
    }

    /** Forgets what is held, for a desktop being left. */
    public static void clear() {
        ASKED.clear();
        PICTURES.clear();
    }

    /**
     * Draws the picture {@code choice} names on {@code host}'s desktop across the glass, or answers false when there
     * is none to draw.
     *
     * <p>Scaled up by whole pixels and centred, never stretched by a fraction: a drawing made pixel by
     * pixel looks wrong the moment its pixels stop being square.
     */
    public static boolean paint(final GuiGraphics g, @Nullable final IHostAddress host, final String choice,
                                final int width, final int height) {
        final String path = pathOf(choice);
        final PixImage image = path.isEmpty() || host == null ? null : PICTURES.get(keyOf(host, path));
        if (image == null) {
            return false;
        }
        final int scale = Math.max(1, Math.min(width / image.width(), height / image.height()));
        final int drawnW = image.width() * scale;
        final int drawnH = image.height() * scale;
        final int ox = (width - drawnW) / 2;
        final int oy = (height - drawnH) / 2;
        // Whatever the picture does not cover stays the colour of its own first pixel, so nothing shows through.
        g.fill(0, 0, width, height, backdrop(image));
        /*
         * One run of colour at a time rather than one pixel at a time. This is drawn behind the whole
         * desktop in every frame, so a rectangle per pixel would be sixteen thousand of them per frame for
         * a picture nobody is even looking at closely.
         */
        for (int y = 0; y < image.height(); y++) {
            final int sy = oy + y * scale;
            int runStart = -1;
            int runColour = 0;
            for (int x = 0; x <= image.width(); x++) {
                final int index = x < image.width() ? image.get(x, y) : 0;
                final int colour = x < image.width() && !PixImage.isTransparent(index)
                        ? PixImage.colourOf(index) : 0;
                if (colour == runColour) {
                    continue;
                }
                if (runStart >= 0 && runColour != 0) {
                    g.fill(ox + runStart * scale, sy, ox + x * scale, sy + scale, runColour);
                }
                runStart = x;
                runColour = colour;
            }
        }
        return true;
    }

    /* A machine's picture's key: where the machine is, which of a rack's servers it is, then the path. */
    private static String keyOf(final IHostAddress host, final String path) {
        return host.asText() + KEY_JOIN + MachineAt.of(host) + KEY_JOIN + path;
    }

    /** The colour the wall around the picture is painted, taken from the picture's own corner. */
    private static int backdrop(final PixImage image) {
        final int corner = image.get(0, 0);
        return PixImage.isTransparent(corner) ? WallpaperPalette.get().pictureBackdrop() : PixImage.colourOf(corner);
    }
}
