/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.create.LogisticsUplinkBlockEntity;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

import static dev.jstech.tests.testkit.computers.WanFixtures.FAR_PORT;
import static dev.jstech.tests.testkit.computers.WanFixtures.farGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.farMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.farRack;
import static dev.jstech.tests.testkit.computers.WanFixtures.line;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearRack;

/**
 * A Logistics Uplink shows Create what the networks federated with its own let it see, and lets a Packager take of it
 * only what they let it take, across the line at once (computers/docs/CREATE.md): the near network of the WAN arena
 * with an uplink on its cable, the far one stocked, and the far port's rights turned on one after the other. No Create
 * is needed: the uplink's item face is what a Packager reads and takes from.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class UplinkFederationGameTests {

    private static final String ARENA = "wan";
    private static final StorageKey COBBLE = StorageKey.of(Items.COBBLESTONE);
    /* The uplink east of the cable between the near Mainframe and its rack, its item face east, its port behind. */
    private static final BlockPos UPLINK_CABLE = new BlockPos(8, 2, 2);
    private static final BlockPos UPLINK = new BlockPos(9, 2, 2);
    private static final int STOCK = 64;
    private static final int TAKEN = 32;

    private UplinkFederationGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void uplink_showsWhatAFederatedNetworkLetsBeSeenAndTakesOnlyWhatItLetsBeTaken(
            final GameTestHelper helper) {
        // Without Create there is no uplink; the run with every mod plays this.
        if (IntegrationBlocks.LOGISTICS_UPLINK == null) {
            helper.succeed();
            return;
        }
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        nearRack(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        final WanGatewayBlockEntity farGateway = farGateway(helper);
        final ServerRackBlockEntity rack = farRack(helper);
        line(helper);
        TestCables.lay(helper, UPLINK_CABLE, ComputingModule.HBW_CABLE);
        helper.setBlock(UPLINK, IntegrationBlocks.LOGISTICS_UPLINK.get().defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.EAST));
        final LogisticsUplinkBlockEntity uplink = (LogisticsUplinkBlockEntity) helper.getBlockEntity(UPLINK);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(federated(helper, near, far), "federated"))
                .thenExecute(() -> rack.getServerStorage(0).insert(Items.COBBLESTONE, STOCK))
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == STOCK, "stocked"))
                .thenWaitUntil(() -> helper.assertTrue(shown(uplink).getCount() == STOCK,
                        "a new far port lets it see: Create is shown the far network's " + STOCK + "; "
                                + shown(uplink)))
                .thenExecute(() -> {
                    helper.assertTrue(face(uplink).extractItem(slotOf(uplink), TAKEN, true).isEmpty(),
                            "but a Packager may take none where the far port lets nothing be taken");
                    farGateway.setPortSettings(FAR_PORT, farGateway.portSettings(FAR_PORT).with(WanRight.TAKE,
                            true));
                })
                .thenWaitUntil(() -> helper.assertTrue(face(uplink).extractItem(slotOf(uplink), TAKEN, true)
                        .getCount() == TAKEN, "once it lets them be taken, a Packager may take them"))
                .thenExecute(() -> {
                    final ItemStack got = face(uplink).extractItem(slotOf(uplink), TAKEN, false);
                    helper.assertTrue(got.is(Items.COBBLESTONE) && got.getCount() == TAKEN,
                            "and takes what it was told it may, at once: " + got);
                })
                .thenWaitUntil(() -> helper.assertTrue(far.networkIndex().available(COBBLE) == STOCK - TAKEN,
                        "taken from the far network"))
                .thenWaitUntil(() -> helper.assertTrue(near.recentOperations().stream().anyMatch(record ->
                        record.kind().equals(FederatedOperation.KIND) && record.moved() == TAKEN
                                && record.type() == OperationRecord.TYPE_SELECT),
                        "and the crossing is in the near network's log"))
                .thenSucceed();
    }

    private static IItemHandler face(final LogisticsUplinkBlockEntity uplink) {
        return uplink.inventory();
    }

    /* The slot its item face shows cobblestone in, or -1. */
    private static int slotOf(final LogisticsUplinkBlockEntity uplink) {
        final IItemHandler face = face(uplink);
        for (int slot = 0; slot < face.getSlots(); slot++) {
            if (face.getStackInSlot(slot).is(Items.COBBLESTONE)) {
                return slot;
            }
        }
        return -1;
    }

    /* What its item face shows of cobblestone; empty while it shows none. */
    private static ItemStack shown(final LogisticsUplinkBlockEntity uplink) {
        final int slot = slotOf(uplink);
        return slot < 0 ? ItemStack.EMPTY : face(uplink).getStackInSlot(slot);
    }

    /* Whether the near network and the far one are federated as the world's federations stand now. */
    private static boolean federated(final GameTestHelper helper, final MainframeBlockEntity from,
                                     final MainframeBlockEntity to) {
        final NetworkUuid a = from.networkUuid();
        final NetworkUuid b = to.networkUuid();
        return a != null && b != null && WanFederation.of(helper.getLevel())
                .path(a, b, helper.getLevel().getGameTime()).isPresent();
    }
}
