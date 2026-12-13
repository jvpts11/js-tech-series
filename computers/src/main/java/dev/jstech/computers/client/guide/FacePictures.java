/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.guide;

import dev.jstech.computers.client.AbstractComputerScreen;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.core.client.gui.component.Draw;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * Computers' screens as a manual pictures them: each the very screen a computer shows, built once for an example
 * machine and drawn small in the room the page keeps, its glass filling the picture. So a picture reads in the reader's
 * language and never falls behind the screen it shows. What draws them is kept by what it shows, and built anew when
 * the reader's language or the player changes, since each holds the player's inventory and through it their world.
 *
 * @param <T> what draws a picture: a session's screen, or a desktop
 */
final class FacePictures<T> {

    private final Map<String, T> built = new HashMap<>();
    private String builtIn = "";
    private WeakReference<Player> builtFor = new WeakReference<>(null);

    /* The most a picture enlarges the part of the glass it shows. */
    private static final float MOST_ZOOM = 4.0F;
    private static final float ALL = 100.0F;

    /**
     * What is kept under {@code key}, built by {@code make} the first time it is asked for; null while no player is in
     * a world, or when {@code make} builds nothing.
     */
    @Nullable
    T kept(final String key, final Supplier<T> make) {
        final Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return null;
        }
        final String language = minecraft.getLanguageManager().getSelected();
        if (!language.equals(this.builtIn) || this.builtFor.get() != minecraft.player) {
            this.built.clear();
            this.builtIn = language;
            this.builtFor = new WeakReference<>(minecraft.player);
        }
        T kept = this.built.get(key);
        if (kept == null) {
            kept = make.get();
            if (kept != null) {
                this.built.put(key, kept);
            }
        }
        return kept;
    }

    /**
     * How much a picture enlarges the glass it shows, from its data: {@code "zoom"} times, 1 (the whole glass) unless
     * the entry asks for more, and where the part shown sits: {@code "zoom_x"} across the glass from 0 at its left to
     * 100 at its right, {@code "zoom_y"} down it from 0 at its top to 100 at its foot. A console writes 80 letters
     * across its glass, too small to read in a page's column, so a picture of one shows the left of the glass larger,
     * where its lines begin; a picture of a desktop shows the corner its Wi-Fi list opens in.
     */
    static Zoom zoomOf(final CompoundTag data) {
        return new Zoom(data.contains("zoom") ? Math.clamp(data.getFloat("zoom"), 1.0F, MOST_ZOOM) : 1.0F,
                Math.clamp(data.getFloat("zoom_x"), 0.0F, ALL) / ALL, Math.clamp(data.getFloat("zoom_y"), 0.0F, ALL)
                / ALL);
    }

    /**
     * Draws a screen built as a face into the room from {@code x}, {@code y}: its glass scaled to fill it, or a part of
     * it larger, as {@code zoom} says.
     */
    static void drawScreen(final GuiGraphics graphics, final int x, final int y, final int width, final int height,
                           final Zoom zoom, final AbstractComputerScreen<?> screen) {
        intoGlass(graphics, x, y, width, height, zoom, () -> {
            // The screen lays itself out round the glass, as on a game window; the glass falls on the picture.
            graphics.pose().translate(-MonitorGlass.BESIDE / 2.0F, -MonitorGlass.ABOVE_AND_BELOW / 2.0F, 0.0F);
            screen.paintFace(graphics, 0.0F);
        });
    }

    /**
     * Runs {@code paint}, which draws a monitor's glass from the origin at its own size, scaled to fit the room from
     * {@code x}, {@code y} whole and centred in it, nothing drawn past it; at a {@code zoom} above 1 the room shows a
     * part of the glass that many times larger, where the zoom says, the rest of it cut off.
     */
    static void intoGlass(final GuiGraphics graphics, final int x, final int y, final int width, final int height,
                          final Zoom zoom, final Runnable paint) {
        final float scale = Math.min(width / (float) MonitorGlass.WIDTH, height / (float) MonitorGlass.HEIGHT);
        final int shownWidth = Math.round(MonitorGlass.WIDTH * scale);
        final int shownHeight = Math.round(MonitorGlass.HEIGHT * scale);
        final int left = x + (width - shownWidth) / 2;
        final int top = y + (height - shownHeight) / 2;
        Draw.pushScissor(graphics, left, top, left + shownWidth, top + shownHeight);
        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0.0F);
        graphics.pose().scale(scale * zoom.times(), scale * zoom.times(), 1.0F);
        final float cut = 1.0F - 1.0F / zoom.times();
        graphics.pose().translate(-MonitorGlass.WIDTH * cut * zoom.across(), -MonitorGlass.HEIGHT * cut * zoom.down(),
                0.0F);
        paint.run();
        graphics.pose().popPose();
        Draw.popScissor(graphics);
    }

    /**
     * How a picture enlarges its glass: {@code times} larger, the part shown {@code across} of the way from the glass's
     * left to its right and {@code down} of the way from its top to its foot, each 0 to 1.
     */
    record Zoom(float times, float across, float down) {
    }
}
