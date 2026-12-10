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

    /** Draws a screen built as a face into the room from {@code x}, {@code y}: its glass scaled to fill it. */
    static void drawScreen(final GuiGraphics graphics, final int x, final int y, final int width, final int height,
                           final AbstractComputerScreen<?> screen) {
        intoGlass(graphics, x, y, width, height, () -> {
            // The screen lays itself out round the glass, as on a game window; the glass falls on the picture.
            graphics.pose().translate(-MonitorGlass.BESIDE / 2.0F, -MonitorGlass.ABOVE_AND_BELOW / 2.0F, 0.0F);
            screen.paintFace(graphics, 0.0F);
        });
    }

    /**
     * Runs {@code paint}, which draws a monitor's glass from the origin at its own size, scaled to fit the room from
     * {@code x}, {@code y} whole and centred in it, nothing drawn past it.
     */
    static void intoGlass(final GuiGraphics graphics, final int x, final int y, final int width, final int height,
                          final Runnable paint) {
        final float scale = Math.min(width / (float) MonitorGlass.WIDTH, height / (float) MonitorGlass.HEIGHT);
        final int shownWidth = Math.round(MonitorGlass.WIDTH * scale);
        final int shownHeight = Math.round(MonitorGlass.HEIGHT * scale);
        final int left = x + (width - shownWidth) / 2;
        final int top = y + (height - shownHeight) / 2;
        Draw.pushScissor(graphics, left, top, left + shownWidth, top + shownHeight);
        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        paint.run();
        graphics.pose().popPose();
        Draw.popScissor(graphics);
    }
}
