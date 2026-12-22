/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.ShellApp;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * fetch in NixOS's Terminal, as a player runs it: it takes the window and turns the system's logo beside the readout,
 * a picture at three moments of the turn, and a key gives the prompt back.
 */
public final class FetchClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 1_200;
    /* About a sixth of a turn between two pictures, at a full turn every five seconds. */
    private static final int A_SIXTH_OF_A_TURN = 17;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation NIXOS = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "nixos");
    private static final String TERMINAL = "jsc:command_prompt";

    private FetchClientTests() {
    }

    @ClientTest(timeoutTicks = 3600)
    public static void nixos_fetchTurnsTheLogoBesideTheReadoutUntilAKey(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.placeRunningPersonalComputer(COMPUTER, NIXOS);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(TERMINAL))
                .thenWaitUntil(() -> shell(ctx) != null, SCREEN_WAIT, "the terminal to open")
                .then(1, () -> ctx.screen(DesktopScreen.class).windowFor(TERMINAL).toggleMaximize())
                .then(SETTLE, () -> shell(ctx).typeLines(List.of("fetch")))
                .thenWaitUntil(() -> shell(ctx).editing(), SCREEN_WAIT, "fetch to take the window")
                // The advancements the build earned would stand over the readout in the pictures.
                .then(1, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE * 5, "fetch-nixos-1")
                .thenScreenshot(A_SIXTH_OF_A_TURN, "fetch-nixos-2")
                .thenScreenshot(A_SIXTH_OF_A_TURN, "fetch-nixos-3")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_Q))
                .thenWaitUntil(() -> !shell(ctx).editing(), SCREEN_WAIT, "a key to give the prompt back");
    }

    @Nullable
    private static ShellApp shell(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(TERMINAL);
        return window != null && window.app() instanceof ShellApp app ? app : null;
    }
}
