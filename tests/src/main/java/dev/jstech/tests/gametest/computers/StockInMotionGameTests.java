/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.block.part.AbstractBusPart;
import dev.jstech.computers.block.part.ComputingParts;
import dev.jstech.computers.block.part.ImportBusPart;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.WorkbenchBlockEntity;
import dev.jstech.computers.chain.ChainBenches;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.menu.WorkbenchMenu;
import dev.jstech.computers.operation.DataHandoff;
import dev.jstech.computers.operation.InTransit;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.multipart.PartType;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.StorageNetworkFixture;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What is moved between a network and the blocks and hands round it, when the other end is not what it seemed: a chest
 * broken while a send is on its way, a furnace that lets go of its result alone, a bucket there is room for only part
 * of, and a bench whose part is half taken out of it. Nothing of it is lost, and nothing is made of nothing.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class StockInMotionGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 8;
    /* The cable of both storage networks, with nothing over it nor to its south. */
    private static final BlockPos CABLE = new BlockPos(2, 2, 2);
    private static final BlockPos BENCH = new BlockPos(3, 2, 3);
    /* More than a hard drive takes to find what is asked of it, so a send on its way has arrived, or never will. */
    private static final int ARRIVED = 30;
    private static final long STOCK = 640L;
    private static final long BUCKET = 1_000L;
    private static final int SMELTED = 10;
    private static final int VINTAGE = 0;
    private static final StorageKey IRON = StorageKey.of(Items.IRON_INGOT);

    private StockInMotionGameTests() {
    }

    /** A chest broken while a send is on its way to it takes no more of it: the rest stays in the network. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void export_toAChestBrokenMeanwhile_staysInTheNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = StorageNetworkFixture.storageNetwork(helper);
        final StorageKey cobblestone = StorageKey.of(Items.COBBLESTONE);
        final long[] delivered = new long[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertValueEqual(StorageNetworkFixture.rack(helper).getServerStorage(0)
                            .insert(cobblestone, STOCK), STOCK, "the cobblestone the server takes");
                    container(helper, CABLE.south(), Blocks.BARREL);
                    mount(helper, Direction.SOUTH, ComputingParts.EXPORT.get())
                            .setFilter(new ItemStack(Items.COBBLESTONE));
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.activeOperationRecords().stream()
                        .anyMatch(each -> each.type() == OperationRecord.TYPE_DELETE), "a send is on its way"))
                .thenExecute(() -> {
                    if (helper.getBlockEntity(CABLE.south()) instanceof Container barrel) {
                        delivered[0] = barrel.countItem(Items.COBBLESTONE);
                    }
                    helper.setBlock(CABLE.south(), Blocks.AIR);
                })
                .thenExecuteAfter(ARRIVED, () -> helper.assertValueEqual(stored(helper, mainframe, cobblestone)
                        + delivered[0], STOCK, "the network's cobblestone with what the chest had been given"))
                .thenSucceed();
    }

    /**
     * A MOVE from a furnace takes what it made and leaves its fuel and what it is to smelt; what a full network has no
     * room for then is owed to it, since a furnace takes nothing back into its output.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void moveFromAFurnace_takesItsResultAloneAndLosesNone(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = StorageNetworkFixture.storageNetwork(helper);
        final Container furnace = furnace(helper);
        final ImportBusPart bus = mount(helper, Direction.UP, ComputingParts.IMPORT.get());
        bus.setName("oven");
        // On redstone, with no signal, it brings in nothing by itself.
        bus.toggleMode();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerStore server = StorageNetworkFixture.rack(helper).getServerStorage(0);
                    server.insert(Items.COBBLESTONE, server.free());
                    helper.assertValueEqual(server.free(), 0L, "the room left in the network");
                    final IqlEngine.Outcome moved = NetworkFixtures.runIql(mainframe,
                            new ServerCliComputer(mainframe, helper.getLevel()), "MOVE * FROM oven TO items");
                    helper.assertTrue(moved.ok(), "the MOVE runs; said " + moved.message());
                })
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(furnace.countItem(Items.IRON_INGOT) == 0
                            && furnace.countItem(Items.COAL) == SMELTED && furnace.countItem(Items.DIRT) == SMELTED,
                            "it gives its iron, and keeps its fuel and its input");
                    final long owed = InTransit.of(helper.getLevel().getServer()).owedTo(mainframe.networkUuid())
                            .getOrDefault(IRON, 0L);
                    helper.assertValueEqual(owed + stored(helper, mainframe, IRON), (long) SMELTED,
                            "the iron in the network and owed to it together");
                })
                .thenSucceed();
    }

    /** A bucket the network had room for only part of comes back empty, and the rest of its water is not lost. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void bucket_storedInPart_losesNoneOfItsWater(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        final Player player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "bucket"));
        final StorageKey water = liquid(Fluids.WATER);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    player.getInventory().setItem(0, new ItemStack(Items.WATER_BUCKET));
                    helper.assertValueEqual(DataHandoff.intoNetwork(mainframe, helper.getLevel(),
                            mainframe.networkUuid(), player, DataHandoff.inventory(player, 0), 1, true, "test",
                            () -> { }), DataHandoff.Outcome.DEPOSITED, "what is done with the bucket's water");
                    // Before it is written, something else takes the room but for less than half a bucket.
                    final ServerStore server = NetworkFixtures.seededRack(helper).getServerStorage(0);
                    server.insert(liquid(Fluids.LAVA), 600L);
                    server.insert(Items.COBBLESTONE, server.freeWeight() / StorageKey.MB_EQ_PER_ITEM);
                    helper.assertValueEqual(server.freeWeight(), BUCKET - 600L, "the room left for the water");
                })
                .thenWaitUntil(() -> helper.assertTrue(player.getInventory().getItem(0).is(Items.BUCKET),
                        "the bucket comes back empty; got " + player.getInventory().getItem(0)))
                .thenExecute(() -> {
                    final long owed = InTransit.of(helper.getLevel().getServer()).owedTo(mainframe.networkUuid())
                            .getOrDefault(water, 0L);
                    helper.assertValueEqual(owed + stored(helper, mainframe, water), BUCKET,
                            "the water in the network and owed to it together");
                })
                .thenSucceed();
    }

    /**
     * A furnace lent to the network lends its result and not its fuel, which it never lets go of; and what comes in
     * goes past it, however high its priority, when it is nothing the furnace would take.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void lentFurnace_countsItsResultAndTakesNothingItRefuses(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        final Container furnace = furnace(helper);
        mount(helper, Direction.UP, ComputingParts.EXTERNAL.get()).setPriority(5, "");
        final StorageKey emerald = StorageKey.of(Items.EMERALD);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(stored(helper, mainframe, IRON) == SMELTED,
                        "the network has the furnace's iron; it has " + stored(helper, mainframe, IRON)))
                .thenExecute(() -> {
                    helper.assertValueEqual(stored(helper, mainframe, StorageKey.of(Items.COAL)), 0L,
                            "the coal the network counts as its own");
                    helper.assertTrue(mainframe.submitNetworkInsert(emerald, 10L, "test") != null,
                            "the emeralds are sent in");
                })
                .thenWaitUntil(() -> helper.assertTrue(stored(helper, mainframe, emerald) == 10L,
                        "the emeralds are stored; " + stored(helper, mainframe, emerald) + " are"))
                .thenExecute(() -> helper.assertTrue(furnace.countItem(Items.EMERALD) == 0
                        && furnace.countItem(Items.COAL) == SMELTED, "and the furnace holds what it held"))
                .thenSucceed();
    }

    /** With only part of an ingredient taken off the bench, the rest makes nothing, and none of it is lost. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void bench_withPartOfAnIngredientTakenOut_makesNothingOfTheRest(final GameTestHelper helper) {
        helper.setBlock(BENCH, ChainBenches.VINTAGE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        final WorkbenchBlockEntity bench = TestWorldBuilder.forGameTest(helper).blockEntity(BENCH,
                WorkbenchBlockEntity.class);
        final ItemStack chips = new ItemStack(ChainParts.MEMORY_CHIPS.get(VINTAGE).get(), 2);
        final int most = chips.getMaxStackSize();
        bench.trays().insertItem(0, chips.copy(), false);
        bench.trays().insertItem(7, new ItemStack(ChainParts.ETCHED_BOARDS.get(VINTAGE).get()), false);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(bench.progress() > 0.0, "a part of two chips is under way"))
                .thenExecute(() -> {
                    final Player player = FakePlayerFactory.get(helper.getLevel(),
                            new GameProfile(UUID.randomUUID(), "bench"));
                    // Room for one chip more and for nothing else.
                    for (int slot = 0; slot < player.getInventory().items.size(); slot++) {
                        player.getInventory().setItem(slot, new ItemStack(Items.DIRT, 64));
                    }
                    player.getInventory().setItem(0, chips.copyWithCount(most - 1));
                    new WorkbenchMenu(0, player.getInventory(), bench).quickMoveStack(player, 0);
                    helper.assertTrue(player.getInventory().countItem(chips.getItem()) == most
                            && bench.trays().getStackInSlot(0).getCount() == 1, "one chip goes and one stays");
                })
                .thenExecuteAfter(2, () -> helper.assertTrue(bench.partUnderWay().isEmpty()
                        && bench.output().getStackInSlot(0).isEmpty(), "nothing is made of one chip; under way "
                        + bench.partUnderWay() + ", made " + bench.output().getStackInSlot(0)))
                .thenSucceed();
    }

    /*
     * A furnace over the cable, whose bottom face gives its result and keeps its fuel. What lies in its input smelts
     * into nothing, so it never burns any of the fuel.
     */
    private static Container furnace(final GameTestHelper helper) {
        final Container furnace = container(helper, CABLE.above(), Blocks.FURNACE);
        furnace.setItem(0, new ItemStack(Items.DIRT, SMELTED));
        furnace.setItem(1, new ItemStack(Items.COAL, SMELTED));
        furnace.setItem(2, new ItemStack(Items.IRON_INGOT, SMELTED));
        return furnace;
    }

    private static Container container(final GameTestHelper helper, final BlockPos at, final Block block) {
        helper.setBlock(at, block);
        if (!(helper.getBlockEntity(at) instanceof Container container)) {
            throw new IllegalStateException("nothing that holds items at " + at.toShortString());
        }
        return container;
    }

    private static <T extends AbstractBusPart> T mount(final GameTestHelper helper, final Direction face,
                                                       final PartType<T> type) {
        final T bus = type.create();
        TestCables.cable(helper, CABLE).addPart(face, bus);
        return bus;
    }

    private static StorageKey liquid(final Fluid fluid) {
        return StorageKey.of(new FluidStack(fluid, 1));
    }

    private static long stored(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                               final StorageKey key) {
        return mainframe.networkUuid() == null ? 0L
                : NetworkStorage.of(helper.getLevel(), mainframe.networkUuid()).count(key);
    }
}
