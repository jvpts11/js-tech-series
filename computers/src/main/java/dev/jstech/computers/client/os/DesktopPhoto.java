/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.computers.api.client.WindowPicture;
import dev.jstech.computers.host.IHostAddress;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.Rect2i;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

/**
 * A picture of the desktop in front of the player, for a program that was asked to look at it: what the monitor's
 * glass shows and nothing else, brought down to the size asked, off the game's thread. The picture leaves the game with
 * whoever asked for it, so it is only taken while the desktop is the screen in front, with no other over it, and as
 * soon as the desktop is drawn, before a message in the corner or anything another mod draws over screens.
 */
public final class DesktopPhoto {

    /* The picture wanted once the desktop is drawn, one at a time. */
    @Nullable
    private static Wanted wanted;
    @Nullable
    private static Raised raised;

    private DesktopPhoto() {
    }

    /** Hands the game's bus the drawing of a screen and the end of a frame, once, as the game starts. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, ScreenEvent.Render.Pre.class, event -> {
            if (wanted != null && event.getScreen() == Minecraft.getInstance().screen) {
                raise();
            }
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, ScreenEvent.Render.Post.class, event -> {
            if (wanted != null && event.getScreen() == Minecraft.getInstance().screen) {
                // What the desktop drew is still in the game's buffers: it goes to the frame first.
                event.getGuiGraphics().flush();
                shoot();
            }
        });
        // Nothing drew the desktop this frame, so there is no picture of it, and whoever asked is told so.
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Post.class, event -> giveUp());
    }

    /** Takes one of the desktop of {@code computer}, up to {@code widest} pixels across; answers whether it will. */
    public static boolean take(final IHostAddress computer, final int widest, final Consumer<byte[]> taken) {
        if (wanted != null || inFront(computer) == null) {
            return false;
        }
        wanted = new Wanted(computer, "", Math.max(1, widest), seen -> taken.accept(seen.png()));
        return true;
    }

    /** What the windows open on the desktop of {@code computer} are called, the one in front first. */
    public static List<String> windows(final IHostAddress computer) {
        final DesktopState desktop = inFront(computer);
        return desktop == null ? List.of() : desktop.wm().all().reversed().stream()
                .filter(each -> !desktop.wm().away(each)).map(desktop::titleOf).toList();
    }

    /**
     * Takes one of the window called {@code title} alone, brought over the others for the one frame it takes; answers
     * whether it will, which it does not when no window on show is called so.
     */
    public static boolean take(final IHostAddress computer, final String title, final int widest,
                               final Consumer<WindowPicture> taken) {
        final DesktopState desktop = inFront(computer);
        if (wanted != null || desktop == null || named(desktop, title) == null) {
            return false;
        }
        wanted = new Wanted(computer, title, Math.max(1, widest), taken);
        return true;
    }

    /* The desktop of {@code computer} while it is the screen the player has in front, with nothing over it. */
    @Nullable
    private static DesktopState inFront(final IHostAddress computer) {
        final DesktopState desktop = DesktopScreen.current();
        return Minecraft.getInstance().screen instanceof DesktopScreen && desktop != null
                && desktop.host().equals(computer) ? desktop : null;
    }

    /* The window on show called that, whatever its case: by its whole title first, then by words of it. */
    @Nullable
    private static DesktopWindow named(final DesktopState desktop, final String title) {
        final String words = title.strip().toLowerCase(Locale.ROOT);
        final List<DesktopWindow> all = desktop.wm().all().reversed().stream()
                .filter(each -> !desktop.wm().away(each)).toList();
        return all.stream().filter(each -> desktop.titleOf(each).strip().toLowerCase(Locale.ROOT).equals(words))
                .findFirst().or(() -> words.isEmpty() ? Optional.empty() : all.stream().filter(each ->
                        desktop.titleOf(each).toLowerCase(Locale.ROOT).contains(words)).findFirst()).orElse(null);
    }

    /* Brings the window whose picture is wanted over the others, before the frame it is taken of is drawn. */
    private static void raise() {
        final Wanted shot = wanted;
        final DesktopState desktop = shot == null || shot.window().isEmpty() ? null : inFront(shot.computer());
        final DesktopWindow window = desktop == null ? null : named(desktop, shot.window());
        if (window == null) {
            return;
        }
        final List<DesktopWindow> stood = List.copyOf(desktop.wm().all());
        final List<DesktopWindow> owners = stood.stream().filter(each -> each.owner() == null).toList();
        final DesktopWindow whole = window.owner() == null ? window : window.owner();
        final List<DesktopWindow> over = new ArrayList<>(owners);
        over.remove(whole);
        over.add(whole);
        desktop.wm().restack(over);
        raised = new Raised(desktop, window, owners);
    }

    private static void shoot() {
        final Wanted shot = wanted;
        final Raised above = raised;
        raised = null;
        final DesktopState desktop = shot == null ? null : inFront(shot.computer());
        if (above != null) {
            above.desktop().wm().restack(above.stood());
        }
        if (desktop == null || !shot.window().isEmpty() && above == null) {
            return;
        }
        wanted = null;
        final DesktopViewport view = desktop.view();
        final DesktopWindow window = above == null ? null : above.window();
        final Rect2i glass = window == null ? desktop.onScreen(0, 0, view.width(), view.height())
                : desktop.onScreen(window.x(), window.y(), window.width(), window.height());
        final String title = window == null ? "" : desktop.titleOf(window);
        final int wide = window == null ? view.width() : window.width();
        final int tall = window == null ? view.height() : window.height();
        final List<String> words = window != null && window.app() instanceof SigmaWindowApp program
                ? program.words() : List.of();
        final Minecraft game = Minecraft.getInstance();
        final double scale = game.getWindow().getGuiScale();
        final NativeImage frame = Screenshot.takeScreenshot(game.getMainRenderTarget());
        CompletableFuture.supplyAsync(() -> new WindowPicture(title, wide, tall, words, picture(frame, glass, scale,
                shot.widest())), Util.backgroundExecutor()).thenAcceptAsync(shot.taken(), game);
    }

    private static void giveUp() {
        final Wanted shot = wanted;
        if (raised != null) {
            raised.desktop().wm().restack(raised.stood());
            raised = null;
        }
        if (shot != null) {
            wanted = null;
            shot.taken().accept(new WindowPicture("", 0, 0, List.of(), new byte[0]));
        }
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

    /* A picture asked for: of which computer, of which window or empty for all of it, how wide, and who takes it. */
    private record Wanted(IHostAddress computer, String window, int widest, Consumer<WindowPicture> taken) {
    }

    /* The window over the others for a frame, and how those that belong to nobody stood before. */
    private record Raised(DesktopState desktop, DesktopWindow window, List<DesktopWindow> stood) {
    }
}
