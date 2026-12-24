/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.part.AbstractBusPart;
import dev.jstech.computers.block.part.ComputingParts;
import dev.jstech.computers.block.part.ExportBusPart;
import dev.jstech.computers.block.part.ImportBusPart;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.bus.BusActivity;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.multipart.PartType;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestClaims;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * How far a storage bus reaches: never into the block of somebody else's claim beyond its cable, freely inside one
 * claim; every worn or enchanted one of a listed item when it matches loosely; and through a list of kinds longer than
 * it goes through in one turn, to the one its chest still has room for.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class BusReachGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos CABLE = new BlockPos(2, 2, 2);
    private static final BlockPos CHEST = new BlockPos(2, 2, 3);
    private static final BlockPos RACK = new BlockPos(2, 2, 1);
    /* More kinds than a bus tries in one turn. */
    private static final int MANY_KINDS = 90;
    private static final int STACK = 64;

    private BusReachGameTests() {
    }

    /** The chest is on the last block of a claim, the bus outside it: nothing is taken, and the bus says why. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void import_leavesAloneTheChestOfAClaimItIsOutside(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final Container chest = barrel(helper);
        chest.setItem(0, new ItemStack(Items.COBBLESTONE, STACK));
        final AABB claim = claim(helper, new Vec3(2, 2, 3));
        final ImportBusPart bus = mount(helper, ComputingParts.IMPORT.get());
        helper.startSequence()
                .thenExecuteAfter(60, () -> {
                    helper.assertTrue(chest.countItem(Items.COBBLESTONE) == STACK, "nothing left the claimed chest");
                    helper.assertTrue(bus.activity().entries().stream().anyMatch(entry ->
                            entry.reason() == BusActivity.CLAIMED && entry.status() == BusActivity.LOCKED),
                            "and the bus says the claim keeps it out: " + bus.activity().entries());
                    TestClaims.unclaim(claim);
                })
                .thenWaitUntil(() -> helper.assertTrue(stock(helper, mainframe, Items.COBBLESTONE) == STACK,
                        "the claim gone, the bus takes what is there"))
                .thenSucceed();
    }

    /** Both in one claim, whoever mounted the bus: it works as ever. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void import_worksInsideOneClaim(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final Container chest = barrel(helper);
        chest.setItem(0, new ItemStack(Items.COBBLESTONE, STACK));
        final AABB claim = claim(helper, new Vec3(2, 2, 2));
        mount(helper, ComputingParts.IMPORT.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(stock(helper, mainframe, Items.COBBLESTONE) == STACK,
                        "the bus takes what the chest beside it in its own claim holds"))
                .thenExecute(() -> TestClaims.unclaim(claim))
                .thenSucceed();
    }

    /** A sword listed and matched loosely sends the worn one, the only one the network holds. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void export_matchingLooselySendsTheWornOne(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final Container chest = barrel(helper);
        final ItemStack worn = new ItemStack(Items.IRON_SWORD);
        worn.setDamageValue(30);
        final ExportBusPart bus = mount(helper, ComputingParts.ADVANCED_EXPORT.get());
        bus.setFilterSlot(0, new ItemStack(Items.IRON_SWORD), "");
        helper.startSequence()
                .thenExecuteAfter(4, () -> {
                    storage(helper, mainframe).insert(StorageKey.of(worn), 1L);
                    storage(helper, mainframe).insert(StorageKey.of(Items.COBBLESTONE), 8L);
                })
                .thenExecuteAfter(40, () -> {
                    helper.assertTrue(chest.countItem(Items.IRON_SWORD) == 0, "matched exactly, it is another sword");
                    bus.setFuzzy(true, "");
                })
                .thenWaitUntil(() -> helper.assertTrue(chest.countItem(Items.IRON_SWORD) == 1,
                        "matched loosely, it goes out"))
                .thenExecuteAfter(20, () -> helper.assertTrue(chest.countItem(Items.COBBLESTONE) == 0,
                        "and nothing the filter does not list goes with it"))
                .thenSucceed();
    }

    /** With every slot but one full, a bus that sends everything still comes to the one kind that fits. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void export_throughMoreKindsThanATurnFindsTheOneThatFits(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final Container chest = barrel(helper);
        for (int slot = 1; slot < chest.getContainerSize(); slot++) {
            chest.setItem(slot, new ItemStack(Items.BEDROCK, STACK));
        }
        chest.setItem(0, new ItemStack(Items.NETHER_STAR, STACK / 2));
        final ExportBusPart bus = mount(helper, ComputingParts.ADVANCED_EXPORT.get());
        final List<Item> kinds = BuiltInRegistries.ITEM.stream()
                .filter(item -> item != Items.AIR && item != Items.BEDROCK && item != Items.NETHER_STAR)
                .limit(MANY_KINDS).toList();
        helper.startSequence()
                .thenExecuteAfter(4, () -> {
                    kinds.forEach(kind -> storage(helper, mainframe).insert(StorageKey.of(kind), 1L));
                    storage(helper, mainframe).insert(StorageKey.of(Items.NETHER_STAR), 4L);
                    bus.setExclude(true, "");
                })
                .thenWaitUntil(() -> helper.assertTrue(chest.countItem(Items.NETHER_STAR) == STACK / 2 + 4,
                        "the four stars join the stack that has room"))
                .thenSucceed();
    }

    /* A running Mainframe with a cable beside it, where the bus goes, and a rack with a server on the cable. */
    private static MainframeBlockEntity network(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE, ComputingModule.HBW_CABLE);
        world.placeSeededRack(RACK);
        return mainframe;
    }

    private static Container barrel(final GameTestHelper helper) {
        helper.setBlock(CHEST, Blocks.BARREL);
        if (!(helper.getBlockEntity(CHEST) instanceof Container container)) {
            throw new IllegalStateException("no barrel at " + CHEST.toShortString());
        }
        return container;
    }

    /* Claims from {@code from} to the chest's far corner, let go of when the test's time is up whatever happens. */
    private static AABB claim(final GameTestHelper helper, final Vec3 from) {
        final AABB claim = new AABB(helper.absoluteVec(from), helper.absoluteVec(new Vec3(3, 3, 4)));
        TestClaims.claim(claim);
        helper.runAfterDelay(290, () -> TestClaims.unclaim(claim));
        return claim;
    }

    private static <T extends AbstractBusPart> T mount(final GameTestHelper helper, final PartType<T> type) {
        final T bus = type.create();
        TestCables.cable(helper, CABLE).addPart(Direction.SOUTH, bus);
        return bus;
    }

    private static NetworkStorage storage(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return NetworkStorage.of(helper.getLevel(), mainframe.networkUuid());
    }

    private static long stock(final GameTestHelper helper, final MainframeBlockEntity mainframe, final Item item) {
        return mainframe.networkUuid() == null ? 0L : storage(helper, mainframe).count(item);
    }
}
