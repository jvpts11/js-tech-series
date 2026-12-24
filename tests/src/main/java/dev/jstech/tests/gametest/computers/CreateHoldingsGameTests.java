/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.create.CreateComputers;
import dev.jstech.computers.integration.create.LogisticsUplinkBlockEntity;
import dev.jstech.computers.integration.create.StationMonitorBlockEntity;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.StorageNetworkFixture;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What of Create's J's Computers' blocks hold is never lost with them or in them (computers/docs/CREATE.md): a package
 * opened into a Logistics Uplink whose network has no room for all of it is not taken, and a train a Station Monitor
 * keeps at its platform is let go as the monitor breaks. The first plays wherever the uplink is there, the second only
 * with Create at work; Create's classes are reached only from the nested class.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CreateHoldingsGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos LINE = new BlockPos(2, 2, 3);
    private static final BlockPos UPLINK = new BlockPos(2, 2, 4);
    private static final BlockPos MONITOR = new BlockPos(8, 2, 7);
    private static final int STACK = 64;

    private CreateHoldingsGameTests() {
    }

    /** With room for one stack, a package of two is refused whole, where each stack asked about alone passed. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void uplink_takesAPackageOnlyWithRoomForAllOfIt(final GameTestHelper helper) {
        // Without Create there is no uplink; the run with every mod plays this.
        if (IntegrationBlocks.LOGISTICS_UPLINK == null) {
            helper.succeed();
            return;
        }
        final MainframeBlockEntity mainframe = StorageNetworkFixture.storageNetwork(helper);
        TestCables.lay(helper, LINE, ComputingModule.HBW_CABLE);
        helper.setBlock(UPLINK, IntegrationBlocks.LOGISTICS_UPLINK.get().defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.SOUTH));
        final StorageKey cobble = StorageKey.of(Items.COBBLESTONE);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null
                        && !uplink(helper).networkName().isEmpty()
                        && storage(helper, mainframe).roomFor(cobble) > STACK, "the uplink is on the network"))
                .thenExecute(() -> {
                    final NetworkStorage storage = storage(helper, mainframe);
                    storage.insert(StorageKey.of(Items.STICK), storage.roomFor(cobble) - STACK);
                    helper.assertTrue(storage.roomFor(cobble) == STACK, "room for one stack is left; "
                            + storage.roomFor(cobble));
                    final LogisticsUplinkBlockEntity uplink = uplink(helper);
                    helper.assertFalse(uplink.unpack(List.of(new ItemStack(Items.COBBLESTONE, STACK),
                            new ItemStack(Items.DIRT, STACK)), true), "a package of two stacks is not taken");
                    final List<ItemStack> one = List.of(new ItemStack(Items.COBBLESTONE, STACK));
                    helper.assertTrue(uplink.unpack(one, true) && uplink.unpack(one, false), "one of one stack is");
                    helper.assertTrue(storage.count(cobble) == STACK, "and all of it is in the network; "
                            + storage.count(cobble));
                })
                .thenSucceed();
    }

    /** Create saves the pause with the train: a monitor gone without letting go would leave it there for good. */
    @GameTest(template = ARENA)
    public static void stationMonitor_letsGoOfItsTrainAsItBreaks(final GameTestHelper helper) {
        if (!CreateComputers.on()) {
            helper.succeed();
            return;
        }
        helper.setBlock(MONITOR, IntegrationBlocks.STATION_MONITOR.get().defaultBlockState());
        final UUID train = UUID.randomUUID();
        WithCreate.standHeld(train);
        try {
            if (!(helper.getBlockEntity(MONITOR) instanceof StationMonitorBlockEntity monitor)) {
                throw new IllegalStateException("no Station Monitor at " + MONITOR);
            }
            final HolderLookup.Provider registries = helper.getLevel().registryAccess();
            final CompoundTag saved = monitor.saveWithoutMetadata(registries);
            saved.put("PausedTrains", UUIDUtil.CODEC.listOf().encodeStart(NbtOps.INSTANCE, List.of(train))
                    .getOrThrow());
            monitor.loadCustomOnly(saved, registries);
            helper.destroyBlock(MONITOR);
            helper.assertFalse(WithCreate.held(train), "the train it kept goes on");
        } finally {
            WithCreate.takeAway(train);
        }
        helper.succeed();
    }

    private static LogisticsUplinkBlockEntity uplink(final GameTestHelper helper) {
        if (helper.getBlockEntity(UPLINK) instanceof LogisticsUplinkBlockEntity uplink) {
            return uplink;
        }
        throw new IllegalStateException("no Logistics Uplink at " + UPLINK);
    }

    private static NetworkStorage storage(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return NetworkStorage.of(helper.getLevel(), mainframe.networkUuid());
    }

    /* Create's side: a train of no carriages on no track, its schedule paused, for as long as one test's tick. */
    private static final class WithCreate {

        private WithCreate() {
        }

        static void standHeld(final UUID id) {
            final Train train = new Train(id, UUID.randomUUID(), null, List.of(), List.of(), false, 0);
            train.runtime.paused = true;
            Create.RAILWAYS.trains.put(id, train);
        }

        static boolean held(final UUID id) {
            return Create.RAILWAYS.trains.get(id).runtime.paused;
        }

        static void takeAway(final UUID id) {
            Create.RAILWAYS.trains.remove(id);
        }
    }
}
