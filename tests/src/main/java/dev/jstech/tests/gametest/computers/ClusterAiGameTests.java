/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The AI on the Exa's pooled hardware (computers/docs/design/ai.md): an Accelerator Pool behind a CXL Switch lends its
 * idle cards to a server that serves models, so its INFERs run on them, and takes them back once it serves none.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ClusterAiGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos CABLE = new BlockPos(2, 2, 2);
    private static final BlockPos RACK = new BlockPos(3, 2, 2);
    /* The pool lends once a second; two and a tick leave it room to have looked. */
    private static final int LENDS = 2 * 20 + 2;
    private static final int SERVER_ROW = 0;
    private static final int SWITCH_ROW = 2;
    private static final int POOL_ROW = 3;
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");

    private ClusterAiGameTests() {
    }

    /**
     * A server with a model loaded borrows the Accelerator Pool's idle card through the CXL Switch, to serve its INFERs
     * faster; with the model unloaded it serves nothing and gives the card back.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void acceleratorPool_lendsItsCardsToAServerThatServesModels(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe =
                TestWorldBuilder.forGameTest(helper).placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE, ComputingModule.HBW_CABLE);
        final ServerRackBlockEntity rack = pooledRack(helper);
        final ModelFile model = AiFixtures.trained("pooled", Architecture.MLP, 1_000_000L,
                DatasetFile.ofItems("minecraft:cobblestone", 1_024L, 0L, ""));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(rack.unitHost(SERVER_ROW).isRunning()
                        && rack.unitHost(SERVER_ROW).nodeUuid() != null && mainframe.networkUuid() != null,
                        "the server is up on the network"))
                .thenExecuteAfter(LENDS, () -> {
                    helper.assertTrue(rack.cxlPooledCards(SERVER_ROW).isEmpty(),
                            "a server serving nothing borrows no card; got " + rack.cxlPooledCards(SERVER_ROW));
                    AiFixtures.load(helper.getLevel(), mainframe.networkUuid(), rack.unitHost(SERVER_ROW).nodeUuid(),
                            model, Offload.NONE);
                })
                .thenExecuteAfter(LENDS, () -> {
                    helper.assertTrue(rack.cxlPooledCards(SERVER_ROW).size() == 1,
                            "serving a model it borrows the pool's card; got " + rack.cxlPooledCards(SERVER_ROW));
                    NeuralState.of(helper.getLevel().getServer()).unload(rack.unitHost(SERVER_ROW).nodeUuid(),
                            model.id());
                })
                .thenExecuteAfter(LENDS, () -> helper.assertTrue(rack.cxlPooledCards(SERVER_ROW).isEmpty(),
                        "serving none again, it gives the card back; got " + rack.cxlPooledCards(SERVER_ROW)))
                .thenSucceed();
    }

    /*
     * An Exa Server Rack behind the cable with a server running Debian, the CXL Switch, and an Accelerator Pool with
     * one card in its sleds.
     */
    private static ServerRackBlockEntity pooledRack(final GameTestHelper helper) {
        final BlockState state = ComputingModule.EXA_SERVER_RACK.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);
        helper.setBlock(RACK, state);
        state.getBlock().setPlacedBy(helper.getLevel(), helper.absolutePos(RACK), state, null, ItemStack.EMPTY);
        if (!(helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no rack at " + RACK);
        }
        rack.getServers().setStackInSlot(SERVER_ROW, ServerStacks.defaultServer());
        if (!rack.insertDrive(SERVER_ROW, new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)))) {
            throw new IllegalStateException("the server took no drive");
        }
        rack.getServers().setStackInSlot(SWITCH_ROW, new ItemStack(ComputingModule.CXL_SWITCH.get()));
        rack.getServers().setStackInSlot(POOL_ROW, new ItemStack(ComputingModule.ACCELERATOR_POOL.get()));
        rack.getFrontSlots().insertItem(rack.frontSlotsOf(RackLayout.SlotRole.CARD).getFirst(),
                new ItemStack(HardwareItems.GPU_TESSERA_H100.get()), false);
        if (!rack.unitHost(SERVER_ROW).installOs(DEBIAN)) {
            throw new IllegalStateException("Debian did not go on the server");
        }
        return rack;
    }
}
