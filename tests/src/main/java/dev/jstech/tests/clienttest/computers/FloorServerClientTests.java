/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.client.FloorServerScreen;
import dev.jstech.computers.client.ServerAssemblyScreen;
import dev.jstech.computers.menu.FloorServerMenu;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Floor Server as a player meets it: lying on the floor with its top cover off and its parts in view, its window
 * opened from it, and its server's assembly opened from the window's button while the server is switched off.
 */
public final class FloorServerClientTests {

    private static final BlockPos FLOOR = new BlockPos(3, 2, 6);
    private static final int SETTLE = 6;
    private static final int SCREEN_WAIT = 60;

    private FloorServerClientTests() {
    }

    @ClientTest(timeoutTicks = 900)
    public static void floorServer_liesOpenAndOpensItsWindowAndItsServersAssembly(final ClientTestContext ctx) {
        ctx.thenGive(0).thenServer(0, level -> {
            final BlockPos origin = ctx.origin().offset(FLOOR);
            final Block block = ComputingModule.FLOOR_SERVER.get();
            final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
                    Direction.SOUTH);
            level.setBlock(origin, state, Block.UPDATE_ALL);
            block.setPlacedBy(level, origin, state, null, ItemStack.EMPTY);
            if (!(level.getBlockEntity(origin) instanceof FloorServerBlockEntity)) {
                throw new ClientTestFailure("no Floor Server at " + origin);
            }
        })
                .thenTeleport(SETTLE, FLOOR.south(3), Direction.NORTH)
                .thenScreenshot(SETTLE * 2, "floor-server")
                .thenRightClick(SETTLE, FLOOR)
                .thenAwaitScreen(FloorServerScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE, "floor-server-window")
                // Its server comes switched on, and its assembly opens only switched off.
                .then(0, () -> press(ctx, FloorServerMenu.POWER))
                .thenWaitUntil(() -> ctx.mc().screen instanceof FloorServerScreen screen
                        && !screen.getMenu().powerOn(), SCREEN_WAIT, "the window's power switch to switch it off")
                .then(SETTLE, () -> press(ctx, FloorServerMenu.ASSEMBLY))
                .thenAwaitScreen(ServerAssemblyScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE, "floor-server-assembly")
                .then(0, () -> ctx.mc().setScreen(null));
    }

    /* A button of the Floor Server's window, pressed as its click sends it. */
    private static void press(final ClientTestContext ctx, final int button) {
        if (!(ctx.mc().screen instanceof FloorServerScreen screen)) {
            throw new ClientTestFailure("the Floor Server's window closed");
        }
        ctx.mc().gameMode.handleInventoryButtonClick(screen.getMenu().containerId, button);
    }
}
