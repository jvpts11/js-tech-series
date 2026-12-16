/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import dev.jstech.core.menu.CoreMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Keeps the cursor where it was when the server puts one Core window in place of another.
 *
 * <p>The server puts a new window in front of a player by closing the open one first. The game closes the screen and
 * takes the mouse back for the world, which puts the cursor in the middle of the window, then frees it again for the
 * screen that comes next, still in the middle. A player at a screen that moves on by itself (a system coming up after
 * its start, a restart, the next page of an installer) had the cursor pulled from under the hand every time. So when a
 * Core window closes and another opens within a few ticks, the cursor goes back to where it was.
 */
public final class MenuSwapCursor {

    /** How soon after a Core window closes the next one counts as taking its place, in client ticks. */
    private static final int SWAP_TICKS = 4;

    /* Where the cursor was when the last Core window closed, and when; null when there is nothing to give back. */
    @Nullable
    private static Closed closed;

    private MenuSwapCursor() {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor on a player's game. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Closing.class, MenuSwapCursor::onClosing);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post.class, MenuSwapCursor::onInit);
    }

    public static void onClosing(final ScreenEvent.Closing event) {
        if (!isCoreWindow(event.getScreen())) {
            return;
        }
        /*
         * Read from the window rather than from the game's mouse handler: the handler only learns where the cursor
         * is when the window is told it moved, and the window itself always knows.
         */
        final Minecraft minecraft = Minecraft.getInstance();
        final double[] x = new double[1];
        final double[] y = new double[1];
        GLFW.glfwGetCursorPos(minecraft.getWindow().getWindow(), x, y);
        closed = new Closed(x[0], y[0], minecraft.gui.getGuiTicks());
    }

    public static void onInit(final ScreenEvent.Init.Post event) {
        final Closed last = closed;
        final Minecraft minecraft = Minecraft.getInstance();
        /*
         * A screen built offscreen posts the same event (a monitor's picture in the world, a screen held on a touch
         * monitor's glass): it opens in front of nobody, so it neither frees the mouse nor takes the cursor kept for
         * the window that does come up next.
         */
        if (last == null || event.getScreen() != minecraft.screen) {
            return;
        }
        closed = null;
        if (isCoreWindow(event.getScreen()) && minecraft.gui.getGuiTicks() - last.tick() <= SWAP_TICKS) {
            InputConstants.grabOrReleaseMouse(minecraft.getWindow().getWindow(), GLFW.GLFW_CURSOR_NORMAL,
                    last.x(), last.y());
        }
    }

    private static boolean isCoreWindow(final Screen screen) {
        return screen instanceof MenuAccess<?> access && access.getMenu() instanceof CoreMenu;
    }

    private record Closed(double x, double y, int tick) {
    }
}
