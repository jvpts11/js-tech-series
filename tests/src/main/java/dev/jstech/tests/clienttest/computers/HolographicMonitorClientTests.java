/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The Holographic Monitor against a running computer: its picture floats over its plinth, one block wide, and using
 * the plinth while sneaking makes it a block wider.
 */
public final class HolographicMonitorClientTests {

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    /* The plinth against the computer's east face, its back to the computer, so its picture faces east. */
    private static final BlockPos PLINTH = COMPUTER.east();
    private static final BlockPos PLAYER = PLINTH.east(4);
    private static final int SETTLE = 6;
    private static final int LIT = 80;

    private HolographicMonitorClientTests() {
    }

    @ClientTest(timeoutTicks = 900)
    public static void holographicMonitor_projectsItsPictureAndWidensWhenSneakUsed(final ClientTestContext ctx) {
        ctx.thenGive(0).thenBuild(0, world -> {
            world.placeRunningPersonalComputer(COMPUTER);
            world.setBlock(PLINTH, ComputingModule.HOLOGRAPHIC_MONITOR.get().defaultBlockState()
                    .setValue(MonitorBlock.FACING, Direction.WEST));
        })
                .thenTeleport(SETTLE, PLAYER, Direction.WEST)
                .thenScreenshot(LIT, "holographic-one-block")
                .thenSneakClick(SETTLE, PLINTH, Direction.UP)
                .thenServer(SETTLE, level -> {
                    if (!(level.getBlockEntity(ctx.abs(PLINTH)) instanceof MonitorBlockEntity plinth)
                            || plinth.hologramWidth() != 2) {
                        throw new ClientTestFailure("sneaking and using the plinth widens the projection to two");
                    }
                })
                .thenScreenshot(SETTLE * 2, "holographic-two-blocks");
    }
}
