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
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.nextgre.NextgreEngine;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a composed Operation holds is its own: a step that crafts spends what the step before it held, on a network
 * that has just enough and no other to bring more from; a chain nobody can carry out is refused before it starts; and
 * a craft is known by one id from the request to the end.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ComposedHoldsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 14;
    private static final StorageKey LOGS = StorageKey.of(Items.OAK_LOG);
    private static final StorageKey PLANKS = StorageKey.of(Items.OAK_PLANKS);
    /* Where the test network has its Mainframe. */
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);

    private ComposedHoldsGameTests() {
    }

    /** The three steps on a network with exactly what they take: held, crafted from what was held, held again. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void composed_craftSpendsWhatTheStepBeforeHeld(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = net.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.OAK_LOG, 2);
                    net.cc().loadPattern(CraftFiles.oakPlanks().withName("planks", ""));
                })
                .thenWaitUntil(() -> helper.assertTrue(!mainframe.networkPatterns().isEmpty()
                        && mainframe.networkIndex().available(LOGS) == 2L, "the network knows the recipe and the logs"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome said = iql(helper, mainframe,
                            "LOCK 2 oak_log THEN CRAFT 8 oak_planks THEN LOCK 8 oak_planks");
                    helper.assertTrue(said.ok(), "the composed Operation starts; got " + said.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(record(mainframe, OperationRecord.TYPE_COMPOSED) != null,
                        "it settles"))
                .thenExecute(() -> {
                    final OperationRecord row = record(mainframe, OperationRecord.TYPE_COMPOSED);
                    helper.assertTrue(row.status() == OperationRecord.STATUS_COMPLETED,
                            "every step goes through; ended " + OperationRecord.statusName(row.status()) + " "
                                    + row.failureText().map(text -> text.getString()).orElse(""));
                    helper.assertTrue(net.storage(helper.getLevel()).count(Items.OAK_PLANKS) == 8L,
                            "the planks are made of the logs the first step held; got "
                                    + net.storage(helper.getLevel()).count(Items.OAK_PLANKS));
                    helper.assertTrue(net.storage(helper.getLevel()).count(Items.OAK_LOG) == 0L, "and the logs spent");
                    helper.assertTrue(mainframe.networkIndex().handLocks().all().isEmpty(),
                            "nothing stays held once it ends");
                    OperationRecord.SubRow craft = null;
                    for (final OperationRecord.SubRow sub : row.subs()) {
                        if (sub.type() == OperationRecord.TYPE_CRAFT) {
                            craft = sub;
                        }
                    }
                    helper.assertTrue(craft != null && craft.moved() == 8L,
                            "the craft's row counts what it made; got " + (craft == null ? "none" : craft.moved()));
                    helper.assertFalse(craft.server().startsWith("CRAFT"), "and says its verb once; got "
                            + craft.server());
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().available(PLANKS) == 8L,
                        "the planks are free again once the index has read them"))
                .thenSucceed();
    }

    /** The same where the engine plans with a planner of its own, which reads the held logs as the chain's too. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void composed_onNextgreIqlPlansOnWhatTheStepBeforeHeld(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = net.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    mainframe.installEngine(NetworkEngines.NEXTGRE_IQL.program());
                    mainframe.activateEngine(NetworkEngines.NEXTGRE_IQL.program());
                    net.seed(Items.OAK_LOG, 2);
                    net.cc().loadPattern(CraftFiles.oakPlanks().withName("planks", ""));
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.runningEngine() instanceof NextgreEngine
                        && !mainframe.networkPatterns().isEmpty() && mainframe.networkIndex().available(LOGS) == 2L,
                        "NextgreIQL runs, and the network knows the recipe and the logs"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome said = iql(helper, mainframe, "LOCK 2 oak_log THEN CRAFT 8 oak_planks");
                    helper.assertTrue(said.ok(), "the composed Operation starts; got " + said.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(record(mainframe, OperationRecord.TYPE_COMPOSED) != null,
                        "it settles"))
                .thenExecute(() -> {
                    final OperationRecord row = record(mainframe, OperationRecord.TYPE_COMPOSED);
                    helper.assertTrue(row.status() == OperationRecord.STATUS_COMPLETED
                                    && net.storage(helper.getLevel()).count(Items.OAK_PLANKS) == 8L,
                            "the planks are made of the logs the first step held; ended "
                                    + OperationRecord.statusName(row.status()) + " "
                                    + row.failureText().map(text -> text.getString()).orElse(""));
                })
                .thenSucceed();
    }

    /** A step that cannot be made ends the chain there, with the step's own reason, and lets go of what was held. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void composed_aCraftShortOfItsIngredientsEndsTheChainThere(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = net.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.IRON_INGOT, 4);
                    net.cc().loadPattern(CraftFiles.oakPlanks().withName("planks", ""));
                })
                .thenWaitUntil(() -> helper.assertFalse(mainframe.networkPatterns().isEmpty(), "the recipe is known"))
                .thenExecute(() -> helper.assertTrue(iql(helper, mainframe,
                        "LOCK 4 iron_ingot THEN CRAFT 8 oak_planks THEN LOCK 8 oak_planks").ok(), "it starts"))
                .thenWaitUntil(() -> helper.assertTrue(record(mainframe, OperationRecord.TYPE_COMPOSED) != null,
                        "it settles"))
                .thenExecute(() -> {
                    final OperationRecord row = record(mainframe, OperationRecord.TYPE_COMPOSED);
                    helper.assertTrue(row.status() == OperationRecord.STATUS_FAILED,
                            "a craft with no logs fails the chain; ended " + OperationRecord.statusName(row.status()));
                    helper.assertTrue(row.subs().size() == 2, "and the step after it never starts; rows "
                            + row.subs().size());
                    helper.assertTrue(row.subs().getLast().state() == OperationRecord.SubRow.SUB_FAILED,
                            "the craft's row reads failed, not done");
                    helper.assertTrue(mainframe.networkIndex().handLocks().all().isEmpty(),
                            "what the first step held is let go");
                })
                .thenSucceed();
    }

    /** A chain that crafts what nothing makes, or leaves FETCH with no request, is refused with the reason. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void composed_refusesAtOnceWhatNobodyCanCarryOut(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = net.mainframe();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(net.rack().getServerStorage(0).keeps(), "the server is up"))
                .thenExecute(() -> net.seed(Items.COBBLESTONE, 8))
                .thenExecuteAfter(SETTLE, () -> {
                    final IqlEngine.Outcome craft = iql(helper, mainframe, "LOCK FETCH CRAFT 16 stone_bricks");
                    helper.assertTrue(!craft.ok() && craft.message().contains("nothing on this network makes"),
                            "a craft nothing makes is refused as CHECK CRAFT says it; got " + craft.message());
                    final IqlEngine.Outcome fetch = iql(helper, mainframe, "LOCK FETCH 300 cobblestone");
                    helper.assertTrue(!fetch.ok() && fetch.message().contains("FETCH brings"),
                            "a FETCH with no request after it is told what it goes in front of; got "
                                    + fetch.message());
                    helper.assertFalse(fetch.message().contains("unknown verb"), "and is not called unknown");
                    helper.assertTrue(mainframe.liveOperations().isEmpty(), "neither starts an Operation");
                    // A CRAFT in front makes only what is short: with enough in stock it needs no recipe.
                    final IqlEngine.Outcome stocked = iql(helper, mainframe,
                            "CRAFT SEND 4 cobblestone TO NETWORK 'Nowhere'");
                    helper.assertTrue(stocked.ok(), "one with nothing to make starts; got " + stocked.message());
                })
                .thenSucceed();
    }

    /** CHECK CRAFT reads an item's name as CRAFT does: the name the game shows names the item too. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void checkCraft_readsTheItemAsCraftDoes(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = net.mainframe();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(net.rack().getServerStorage(0).keeps(), "the server is up"))
                .thenExecute(() -> net.cc().loadPattern(CraftFiles.oakPlanks().withName("planks", "")))
                .thenWaitUntil(() -> helper.assertFalse(mainframe.networkPatterns().isEmpty(), "the recipe is known"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome bare = iql(helper, mainframe, "CHECK CRAFT 4 'Oak Planks'");
                    helper.assertTrue(bare.ok() && bare.message().contains("lacks"),
                            "with the recipe and no log it says what is lacking; got " + bare.message());
                    net.seed(Items.OAK_LOG, 1);
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().available(LOGS) == 1L,
                        "the network has the log"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome shown = iql(helper, mainframe, "CHECK CRAFT 4 'Oak Planks'");
                    helper.assertTrue(shown.ok() && shown.message().contains("can be made now"),
                            "by the name the game shows; got " + shown.message());
                    final IqlEngine.Outcome none = iql(helper, mainframe, "CHECK CRAFT 4 'No Such Thing'");
                    helper.assertTrue(!none.ok() && none.message().contains("no such item"),
                            "a name nothing goes by is still refused; got " + none.message());
                })
                .thenSucceed();
    }

    /** The id a CRAFT is given when asked for is the id it is made and logged under. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void craft_keepsTheIdItWasAskedUnder(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = net.mainframe();
        final AtomicReference<UUID> asked = new AtomicReference<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.OAK_LOG, 1);
                    net.cc().loadPattern(CraftFiles.oakPlanks().withName("planks", ""));
                })
                .thenWaitUntil(() -> helper.assertTrue(!mainframe.networkPatterns().isEmpty()
                        && mainframe.networkIndex().available(LOGS) == 1L, "the network knows the recipe and the log"))
                .thenExecute(() -> {
                    helper.assertTrue(iql(helper, mainframe, "CRAFT 4 oak_planks").ok(), "the craft is taken");
                    for (final INetworkOperation operation : mainframe.liveOperations()) {
                        if (operation.liveRecord().type() == OperationRecord.TYPE_CRAFT) {
                            asked.set(operation.operationId());
                        }
                    }
                    helper.assertTrue(asked.get() != null, "and is in flight under an id");
                    helper.assertTrue(mainframe.pauseOperation(asked.get(), true),
                            "which pauses it though its plan is not made yet");
                })
                .thenExecuteAfter(20, () -> {
                    final INetworkOperation live = mainframe.findOperation(asked.get());
                    helper.assertTrue(live != null && live.paused(), "the id still names it, paused, once planned");
                    helper.assertTrue(net.storage(helper.getLevel()).count(Items.OAK_PLANKS) == 0L,
                            "and paused it makes nothing");
                    helper.assertTrue(mainframe.pauseOperation(asked.get(), false), "resumed by the same id");
                })
                .thenWaitUntil(() -> helper.assertTrue(record(mainframe, OperationRecord.TYPE_CRAFT) != null,
                        "it settles"))
                .thenExecute(() -> {
                    final OperationRecord row = record(mainframe, OperationRecord.TYPE_CRAFT);
                    helper.assertTrue(row.id().equals(asked.get()), "the log keeps it under the id it was asked as");
                    helper.assertTrue(row.status() == OperationRecord.STATUS_COMPLETED && row.moved() == 4L,
                            "having made the planks; ended " + OperationRecord.statusName(row.status()));
                })
                .thenSucceed();
    }

    /** The world saved and loaded again, a craft goes on, and settles, under the id it was asked for with. */
    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void craft_keepsItsIdAcrossARestart(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        final AtomicReference<UUID> asked = new AtomicReference<>();
        final CompoundTag[] saved = new CompoundTag[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.OAK_LOG, 1);
                    net.cc().loadPattern(CraftFiles.oakPlanks().withName("planks", ""));
                })
                .thenWaitUntil(() -> helper.assertTrue(!net.mainframe().networkPatterns().isEmpty()
                        && net.mainframe().networkIndex().available(LOGS) == 1L, "the recipe and the log are known"))
                .thenExecute(() -> {
                    helper.assertTrue(iql(helper, net.mainframe(), "CRAFT 4 oak_planks").ok(), "the craft is taken");
                    for (final INetworkOperation operation : net.mainframe().liveOperations()) {
                        if (operation.liveRecord().type() == OperationRecord.TYPE_CRAFT) {
                            asked.set(operation.operationId());
                        }
                    }
                    helper.assertTrue(asked.get() != null && net.mainframe().pauseOperation(asked.get(), true),
                            "and paused, so that it is still to be made when the world is saved");
                    saved[0] = net.mainframe().saveWithoutMetadata(helper.getLevel().registryAccess());
                    world.setBlock(MAINFRAME, Blocks.AIR);
                })
                .thenExecuteAfter(SETTLE, () -> {
                    world.setBlock(MAINFRAME, ComputingModule.MAINFRAME.get());
                    loaded(world).loadWithComponents(saved[0], helper.getLevel().registryAccess());
                })
                .thenWaitUntil(() -> helper.assertTrue(loaded(world).findOperation(asked.get()) != null
                        && loaded(world).findOperation(asked.get()).paused(), "it is back, paused, under its id"))
                .thenExecute(() -> helper.assertTrue(loaded(world).pauseOperation(asked.get(), false), "resumed by it"))
                .thenWaitUntil(() -> helper.assertTrue(loaded(world).recentOperations().stream()
                                .anyMatch(row -> row.id().equals(asked.get()) && row.completed()),
                        "and written down under it once made; " + loaded(world).recentOperations()))
                .thenSucceed();
    }

    private static MainframeBlockEntity loaded(final TestWorldBuilder world) {
        return world.blockEntity(MAINFRAME, MainframeBlockEntity.class);
    }

    private static IqlEngine.Outcome iql(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                         final String statement) {
        return NetworkFixtures.runIql(mainframe, new ServerCliComputer(mainframe, helper.getLevel()), statement);
    }

    private static OperationRecord record(final MainframeBlockEntity mainframe, final byte type) {
        for (final OperationRecord row : mainframe.recentOperations()) {
            if (row.type() == type) {
                return row;
            }
        }
        return null;
    }
}
