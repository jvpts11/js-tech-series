/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.computers.host.IHostAddress;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.Rect2i;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

/**
 * A picture of the desktop in front of the player, for a program that was asked to look at it: the frame the player
 * sees, cut to the monitor's glass and brought down to the size asked, off the game's thread.
 */
public final class DesktopPhoto {

    /* The picture wanted once the frame is drawn, one at a time. */
    @Nullable
    private static Wanted wanted;

    private DesktopPhoto() {
    }

    /** Hands the game's bus the end of a frame, once, as the game starts. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Post.class, event -> shoot());
    }

    /** Takes one of the desktop of {@code computer}, up to {@code widest} pixels across; answers whether it will. */
    public static boolean take(final IHostAddress computer, final int widest, final Consumer<byte[]> taken) {
        final DesktopState desktop = DesktopScreen.current();
        if (wanted != null || desktop == null || !desktop.host().equals(computer)) {
            return false;
        }
        wanted = new Wanted(computer, Math.max(1, widest), taken);
        return true;
    }

    private static void shoot() {
        final Wanted shot = wanted;
        if (shot == null) {
            return;
        }
        wanted = null;
        final DesktopState desktop = DesktopScreen.current();
        if (desktop == null || !desktop.host().equals(shot.computer())) {
            // The player left in the same frame: there is no desktop to picture, and whoever asked is told so.
            shot.taken().accept(new byte[0]);
            return;
        }
        final DesktopViewport view = desktop.view();
        final Rect2i glass = desktop.onScreen(0, 0, view.width(), view.height());
        final Minecraft game = Minecraft.getInstance();
        final double scale = game.getWindow().getGuiScale();
        final NativeImage frame = Screenshot.takeScreenshot(game.getMainRenderTarget());
        CompletableFuture.supplyAsync(() -> picture(frame, glass, scale, shot.widest()), Util.backgroundExecutor())
                .thenAcceptAsync(shot.taken(), game);
    }

    /* The frame cut to the glass and brought down to {@code widest} across, as a PNG; empty when it cannot be. */
    private static byte[] picture(final NativeImage frame, final Rect2i glass, final double scale, final int widest) {
        try (frame) {
            final int x = Math.clamp((int) (glass.getX() * scale), 0, frame.getWidth() - 1);
            final int y = Math.clamp((int) (glass.getY() * scale), 0, frame.getHeight() - 1);
            final int w = Math.clamp((int) (glass.getWidth() * scale), 1, frame.getWidth() - x);
            final int h = Math.clamp((int) (glass.getHeight() * scale), 1, frame.getHeight() - y);
            final int outW = Math.min(w, widest);
            final int outH = Math.max(1, (int) Math.round((double) h * outW / w));
            try (NativeImage out = new NativeImage(outW, outH, false)) {
                frame.resizeSubRectTo(x, y, w, h, out);
                return out.asByteArray();
            }
        } catch (final IOException unwritable) {
            return new byte[0];
        }
    }

    /* A picture asked for: of which computer, how wide at most, and who takes it. */
    private record Wanted(IHostAddress computer, int widest, Consumer<byte[]> taken) {
    }
}
