/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.SettingsApp;
import dev.jstech.computers.internet.NameConflicts;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

/**
 * A hostname set that another computer of the network holds: the desktop says a duplicate name exists, naming the
 * other computer with its address and name, and offers Rename..., which opens the window that renames this one.
 */
public final class NameConflictClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;
    private static final String TAKEN = "srv-web";

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos OTHER = new BlockPos(4, 2, 3);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);

    private static final ResourceLocation FRAMES_10 =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_10");

    private NameConflictClientTests() {
    }

    @ClientTest(timeoutTicks = 2000)
    public static void duplicateHostname_isNoticedWithTheOtherComputerAndARename(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.buildCraftingNetwork().cc().installOs(FRAMES_10);
                    world.placeMonitor(MONITOR, Direction.EAST);
                    // The other computer beside the network's cable, its back turned to it.
                    world.placeRunningPersonalComputer(OTHER).setCustomName("Web server");
                    world.faceRearTowardCable(OTHER);
                })
                .thenWaitUntilServer(level -> computer(ctx, level, COMPUTER).networkUuid() != null
                                && computer(ctx, level, OTHER).networkUuid() != null, SCREEN_WAIT,
                        "both computers on the network", level -> "not both on it yet")
                .thenServer(0, level -> computer(ctx, level, OTHER).console().setChosenHostname(TAKEN))
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenServer(SETTLE * 4, level -> {
                    final AbstractComputerBlockEntity mine = computer(ctx, level, COMPUTER);
                    mine.console().setChosenHostname(TAKEN);
                    ctx.assertTrue(NetworkDns.duplicates(level, mine.networkUuid()).contains(TAKEN),
                            "the network sees the name twice; got " + NetworkDns.duplicates(level,
                                    mine.networkUuid()));
                    ctx.assertTrue(!mine.consoleViewers(level).isEmpty(),
                            "the player at the monitor is one of the computer's viewers");
                    NameConflicts.tell(level, mine.networkUuid(), TAKEN);
                })
                .thenWaitUntil(() -> desktop(ctx).balloonTitle().contains("duplicate name"), SCREEN_WAIT,
                        "the desktop to say a duplicate name exists")
                .then(0, () -> {
                    final String body = desktop(ctx).balloonBody();
                    ctx.assertTrue(body.contains(TAKEN) && body.contains("Web server") && body.contains("10."),
                            "the notice names the other computer, its address and its name; got " + body);
                    ctx.assertTrue(desktop(ctx).balloonButtonCenter(0)[0] > 0,
                            "the notice offers Rename... beside Later");
                })
                .thenScreenshot(2, "duplicate-name")
                .then(SETTLE, () -> ctx.clickDesktop(desktop(ctx).balloonButtonCenter(0)))
                // A Frames renames from Settings' System page, where Rename... opens the dialog straight away.
                .thenWaitUntil(() -> desktop(ctx).windowFor("Settings") != null
                                && desktop(ctx).windowFor("Settings").app() instanceof SettingsApp settings
                                && settings.renaming(), SCREEN_WAIT, "Rename... to open Rename this computer")
                .thenScreenshot(2, "renames-here");
    }

    private static DesktopScreen desktop(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        if (desktop == null) {
            throw new ClientTestFailure("the desktop is not up");
        }
        return desktop;
    }

    /* The computer the test placed at {@code at}; a missing one fails the step instead of letting it pass. */
    private static AbstractComputerBlockEntity computer(final ClientTestContext ctx, final ServerLevel level,
                                                        final BlockPos at) {
        if (level.getBlockEntity(ctx.abs(at)) instanceof AbstractComputerBlockEntity computer) {
            return computer;
        }
        throw new ClientTestFailure("no computer where the test placed one, at " + at);
    }
}
