/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.BorderLinkApp;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * BorderLink's interdimensional port (computers/docs/design/internet.md), drawn by its own window on a Frames XP
 * desktop as its examples show it: the link up to a network in the Nether, down while the far gateway's chunk is not
 * loaded, and a dial refused to the Moon. Each shot for the side-by-side with its mock.
 */
public final class BorderLinkClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    private static final int PAGE_WAIT = 30;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_xp");
    private static final String KEY = "jsc:borderlink_examples";

    private BorderLinkClientTests() {
    }

    @ClientTest(timeoutTicks = 2400)
    public static void interdimensionalPort_showsItsLinkUpDownAndRefused(final ClientTestContext ctx) {
        final BorderLinkApp[] app = new BorderLinkApp[1];
        ctx.thenBuild(0, world -> {
                    world.placeRunningPersonalComputer(COMPUTER, FRAMES_XP);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> {
                    app[0] = new BorderLinkApp(IHostAddress.of(ctx.origin().offset(COMPUTER)), FRAMES_XP);
                    app[0].showExample("ici_up");
                    ActiveDesktop.openApp(KEY, app[0]);
                })
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).windowFor(KEY) != null, SCREEN_WAIT,
                        "BorderLink's window to open")
                .thenScreenshot(PAGE_WAIT, "borderlink-ici-up")
                .then(SETTLE, () -> app[0].showExample("ici_down"))
                .thenScreenshot(PAGE_WAIT, "borderlink-ici-down")
                .then(SETTLE, () -> app[0].showExample("ici_refused"))
                .thenScreenshot(PAGE_WAIT, "borderlink-ici-refused")
                .thenAssert(0, () -> app[0].linkFieldPoint() != null && app[0].linkButtonPoint() != null,
                        "the interdimensional port shows its address field and its Link button");
    }
}
