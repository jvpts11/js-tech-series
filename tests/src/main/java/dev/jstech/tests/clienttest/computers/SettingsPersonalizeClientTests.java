/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.SettingsApp;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Frames 11's Personalize: a wallpaper picked beside the preview, the page of every wallpaper opened from its row, and
 * all of the system's own on it.
 */
public final class SettingsPersonalizeClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    private static final int SCROLL_NOTCHES = 40;
    private static final String SETTINGS = "Settings";
    /* The first and the last of the wallpapers Frames offers, which are its own and none of another house's. */
    private static final String FIRST = "wallpaper.0";
    private static final String LAST = "wallpaper.9";

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation FRAMES_11 =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_11");

    private SettingsPersonalizeClientTests() {
    }

    @ClientTest(timeoutTicks = 2400)
    public static void personalize_hangsAWallpaperAndShowsThemAll(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(FRAMES_11);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> DesktopScreen.requestOpen(SETTINGS))
                .thenWaitUntil(() -> settings(ctx) != null && settings(ctx).known() != null
                        && settings(ctx).at("wallpaper.1")[0] > 0, SCREEN_WAIT, "Settings to open on Personalize")
                .thenScreenshot(2, "personalize")
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).at("wallpaper.1")))
                .thenWaitUntilServer(level -> !wallpaper(ctx, level).isEmpty(), SCREEN_WAIT,
                        "a wallpaper picked beside the preview to be kept by the machine", level -> "none is")
                .then(SETTLE, () -> ctx.clickDesktop(settings(ctx).at("part.background")))
                .thenWaitUntil(() -> settings(ctx).at("wallpaper.6")[0] > 0, SCREEN_WAIT,
                        "its row to open the page of every wallpaper")
                .then(SETTLE, () -> pointAtDesktop(ctx, settings(ctx).at("wallpaper.6")))
                .then(SETTLE, () -> {
                    for (int i = 0; i < SCROLL_NOTCHES; i++) {
                        settings(ctx).mouseScrolled(-1.0);
                    }
                })
                .thenAssert(2, () -> settings(ctx).at(FIRST)[0] > 0 && settings(ctx).at(LAST)[0] > 0,
                        "the Frames' own fit the page whole, so the wheel leaves both its rows where they are")
                .thenScreenshot(2, "personalize-all");
    }

    /** The wallpaper the machine keeps; a missing machine fails the step. */
    private static String wallpaper(final ClientTestContext ctx, final ServerLevel level) {
        if (level.getBlockEntity(ctx.abs(COMPUTER)) instanceof CraftingComputerBlockEntity computer) {
            return computer.console().desktop().wallpaper();
        }
        throw new IllegalStateException("the computer is gone");
    }

    @Nullable
    private static SettingsApp settings(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(SETTINGS);
        return window != null && window.app() instanceof SettingsApp app ? app : null;
    }

    /** Moves the real pointer over a desktop-local point, the way {@link ClientTestContext#clickDesktop} clicks one. */
    private static void pointAtDesktop(final ClientTestContext ctx, final int[] point) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        final double scale = desktop.desktopScale();
        ctx.pointAt(desktop.desktopX() + point[0] * scale + 0.5, desktop.desktopY() + point[1] * scale + 0.5);
    }
}
