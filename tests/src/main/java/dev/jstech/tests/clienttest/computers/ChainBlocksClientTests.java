/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.List;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Every block the chain's machines are built of, before they form: each has its picture, and all are seen in steps. */
public final class ChainBlocksClientTests {

    private static final int SETTLE = 10;
    private static final int COLUMNS = 14;
    private static final int ROWS = 4;
    private static final BlockPos FIRST = new BlockPos(1, 2, 6);
    private static final BlockPos IN_FRONT = new BlockPos(8, 5, 0);

    private ChainBlocksClientTests() {
    }

    @ClientTest(timeoutTicks = 600)
    public static void everyBlock_hasItsPicture(final ClientTestContext ctx) {
        final List<BlockEntry<? extends Block>> blocks = List.copyOf(ChainMachineBlocks.all().values());
        ctx.thenGive(0).thenAssert(0, () -> {
            final ModelManager models = ctx.mc().getModelManager();
            final BakedModel missing = models.getMissingModel();
            return blocks.stream().flatMap(entry -> entry.get().getStateDefinition().getPossibleStates().stream())
                    .noneMatch(state -> models.getModel(BlockModelShaper.stateToModelLocation(state)) == missing);
        }, "every block of the machines has a model in every state");
        final int each = COLUMNS * ROWS;
        for (int wall = 0; wall * each < blocks.size(); wall++) {
            final List<BlockEntry<? extends Block>> shown = blocks.subList(wall * each,
                    Math.min(blocks.size(), (wall + 1) * each));
            ctx.thenBuild(0, world -> {
                for (int n = 0; n < shown.size(); n++) {
                    final int row = ROWS - 1 - n / COLUMNS;
                    final BlockState state = shown.get(n).get().defaultBlockState();
                    // Seen from the north, the first of a row is on the left, to the east.
                    world.setBlock(FIRST.offset(COLUMNS - 1 - n % COLUMNS, row, row), state);
                }
            })
                    .thenTeleport(SETTLE, IN_FRONT, Direction.SOUTH)
                    .then(SETTLE, () -> ctx.lookAt(Vec3.atCenterOf(ctx.abs(FIRST.offset(COLUMNS / 2, 1, 1)))))
                    .thenScreenshot(SETTLE, "blocks-" + (wall + 1));
        }
    }
}
