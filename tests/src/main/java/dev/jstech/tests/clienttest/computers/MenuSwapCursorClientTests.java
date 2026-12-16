/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.AbstractComputerScreen;
import dev.jstech.computers.client.SystemBootScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

/**
 * The cursor stays under the player's hand while the server moves a monitor on from one window to the next: a system
 * coming up after its start hands the screen to its desktop, and the desktop opens with the cursor where it was left.
 */
public final class MenuSwapCursorClientTests {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SETTLE = 4;
    private static final int BOOT_WAIT = 1_200;
    /** How far the cursor may stand from where it was put, in the window's pixels. */
    private static final double SLACK = 1.0;

    private static final BlockPos MACHINE = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private MenuSwapCursorClientTests() {
    }

    @ClientTest(timeoutTicks = 3600)
    public static void systemComingUp_leavesTheCursorWhereThePlayerHadIt(final ClientTestContext ctx) {
        /* A quarter of the way in from the left and a third down: well clear of the middle the game would use. */
        final double[] put = new double[2];
        final boolean[] focused = new boolean[1];
        final int[] settled = new int[1];
        ctx.thenBuild(0, world -> {
                    world.setBlock(MACHINE, ComputingModule.MAINFRAME.get());
                    final MainframeBlockEntity machine = world.blockEntity(MACHINE, MainframeBlockEntity.class);
                    TestWorldBuilder.installMainframeParts(machine, StorageTier.SSD, true);
                    machine.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_11"));
                    machine.setSystemWelcome(machine.systemWelcome().met());
                    machine.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(SystemBootScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> {
                    final long window = ctx.mc().getWindow().getWindow();
                    put[0] = Math.floor(ctx.mc().getWindow().getScreenWidth() / 4.0);
                    put[1] = Math.floor(ctx.mc().getWindow().getScreenHeight() / 3.0);
                    InputConstants.grabOrReleaseMouse(window, GLFW.GLFW_CURSOR_NORMAL, put[0], put[1]);
                    /*
                     * GLFW moves the cursor only for the window the system has brought forward, and says nothing
                     * when it has not. Someone working in another program keeps this window behind while the game
                     * still reads it as active, so the cursor is read back: a run where it never moved says nothing.
                     */
                    focused[0] = ctx.mc().isWindowActive() && standsAt(window, put);
                })
                /*
                 * The window has to hold the focus the whole way, so it is looked at on every tick until the check.
                 * Run beside other clients, one of theirs can take it in between and give it back, and the cursor a
                 * window gets back is not where this checks it was left, so a run that lost it says nothing here.
                 */
                .thenWaitUntil(() -> {
                    focused[0] &= ctx.mc().isWindowActive();
                    return ctx.mc().screen instanceof DesktopScreen;
                }, BOOT_WAIT, "the desktop to open")
                .thenWaitUntil(() -> {
                    focused[0] &= ctx.mc().isWindowActive();
                    return ++settled[0] > SETTLE;
                }, SETTLE * 4, "the desktop to settle")
                .then(0, () -> {
                    if (!focused[0] || !ctx.mc().isWindowActive()) {
                        // Said in the log, so a battery whose window was behind shows the check did not run.
                        LOGGER.warn("The cursor check was skipped: the game's window was not in front the whole way");
                        return;
                    }
                    final double[] x = new double[1];
                    final double[] y = new double[1];
                    GLFW.glfwGetCursorPos(ctx.mc().getWindow().getWindow(), x, y);
                    ctx.assertTrue(standsAt(ctx.mc().getWindow().getWindow(), put),
                            "the desktop opens with the cursor where the player left it, at " + put[0] + ", "
                                    + put[1] + ", but it is at " + x[0] + ", " + y[0]);
                });
    }

    /**
     * A monitor's face built in the world just after a window closed takes nothing from the player: the cursor stays
     * the world's. The glass builds its picture offscreen as a screen whenever the picture changes, and a machine
     * moving on (a setup restarting after its copy, a system coming up) changes it right as its window closes.
     */
    @ClientTest(timeoutTicks = 3600)
    public static void faceBuiltRightAfterAWindowCloses_leavesTheMouseToTheWorld(final ClientTestContext ctx) {
        final int[] mode = new int[1];
        ctx.thenBuild(0, world -> {
                    world.setBlock(MACHINE, ComputingModule.MAINFRAME.get());
                    final MainframeBlockEntity machine = world.blockEntity(MACHINE, MainframeBlockEntity.class);
                    TestWorldBuilder.installMainframeParts(machine, StorageTier.SSD, true);
                    machine.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_11"));
                    machine.setSystemWelcome(machine.systemWelcome().met());
                    machine.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(SystemBootScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> {
                    final SystemBootScreen open = ctx.screen(SystemBootScreen.class);
                    final long window = ctx.mc().getWindow().getWindow();
                    // The window closes as the server closes it, and the player is back in the world.
                    ctx.mc().player.closeContainer();
                    ctx.assertTrue(ctx.mc().screen == null, "the window closed");
                    final int before = GLFW.glfwGetInputMode(window, GLFW.GLFW_CURSOR);
                    GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_DISABLED);
                    try {
                        AbstractComputerScreen.face(() -> new SystemBootScreen(open.getMenu(),
                                ctx.mc().player.getInventory(), Component.empty()), 0, 0);
                        mode[0] = GLFW.glfwGetInputMode(window, GLFW.GLFW_CURSOR);
                    } finally {
                        GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, before);
                    }
                    ctx.assertTrue(mode[0] == GLFW.GLFW_CURSOR_DISABLED,
                            "a face built offscreen leaves the mouse to the world, but freed it: " + mode[0]);
                });
    }

    private static boolean standsAt(final long window, final double[] put) {
        final double[] x = new double[1];
        final double[] y = new double[1];
        GLFW.glfwGetCursorPos(window, x, y);
        return Math.abs(x[0] - put[0]) <= SLACK && Math.abs(y[0] - put[1]) <= SLACK;
    }
}
