/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.block.part.AbstractBusPart;
import dev.jstech.computers.block.part.ComputingParts;
import dev.jstech.computers.block.part.ImportBusPart;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.core.multipart.PartType;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * An INSERT and a MOVE by the name of a bus: a name nothing has is refused rather than passed over, the WHERE, the
 * ORDER BY and the LIMIT pick among what the bus reaches, and a MOVE goes from one bus through the network to another.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class IqlBusMoveGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 14;
    /* The one cable of the storage network, with room over it and to its south. */
    private static final BlockPos CABLE = new BlockPos(2, 2, 2);
    private static final BlockPos CHEST = CABLE.above();
    private static final BlockPos OUTBOX = CABLE.south();

    private IqlBusMoveGameTests() {
    }

    /** A bus's name written wrong takes nothing from anywhere, the computer's own storage included. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void unknownBus_isRefusedAndNothingMoves(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        final Container chest = chest(helper, CHEST);
        chest.setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        importer(helper, "in");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    refused(helper, mainframe, "INSERT cobblestone FROM inn", "no bus named 'inn'");
                    refused(helper, mainframe, "MOVE * FROM inn TO items", "'inn'");
                    refused(helper, mainframe, "MOVE * FROM in TO nowhere", "'nowhere'");
                    helper.assertTrue(chest.countItem(Items.COBBLESTONE) == 64, "the chest holds what it held");
                    helper.assertFalse(query(helper, mainframe, "INSERT * FROM local").message().contains("no bus"),
                            "the computer's own storage has a name of its own");
                    ok(helper, mainframe, "INSERT cobblestone FROM in");
                })
                .thenWaitUntil(() -> held(helper, mainframe, Items.COBBLESTONE, 64L))
                .thenSucceed();
    }

    /** What follows a MOVE from a bus picks among the kinds the bus reaches. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void moveFromABus_takesWhatItsClausesPick(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        final Container chest = chest(helper, CHEST);
        chest.setItem(0, new ItemStack(Items.COBBLESTONE, 40));
        chest.setItem(1, new ItemStack(Items.DIRT, 10));
        chest.setItem(2, new ItemStack(Items.SAND, 30));
        chest.setItem(3, new ItemStack(Items.GRAVEL, 20));
        importer(helper, "in");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> ok(helper, mainframe, "MOVE * FROM in TO items WHERE qty < 15"))
                .thenWaitUntil(() -> held(helper, mainframe, Items.DIRT, 10L))
                .thenExecute(() -> {
                    helper.assertTrue(chest.countItem(Items.COBBLESTONE) == 40 && chest.countItem(Items.SAND) == 30
                            && chest.countItem(Items.GRAVEL) == 20, "only what the WHERE keeps leaves the chest");
                    ok(helper, mainframe, "MOVE 5 * FROM in TO items ORDER BY qty DESC LIMIT 2");
                })
                .thenWaitUntil(() -> {
                    held(helper, mainframe, Items.COBBLESTONE, 5L);
                    held(helper, mainframe, Items.SAND, 5L);
                })
                .thenExecute(() -> helper.assertTrue(chest.countItem(Items.GRAVEL) == 20,
                        "the third by quantity is past the LIMIT"))
                .thenSucceed();
    }

    /** From one bus to another: the items come in through the first and go out through the second, and none is lost. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void moveFromABusToAnother_goesThroughTheNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        final Container chest = chest(helper, CHEST);
        chest.setItem(0, new ItemStack(Items.COBBLESTONE, 40));
        final Container outbox = chest(helper, OUTBOX);
        importer(helper, "in");
        mount(helper, Direction.SOUTH, ComputingParts.EXPORT.get()).setName("out");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> ok(helper, mainframe, "MOVE 24 cobblestone FROM in TO out"))
                .thenWaitUntil(() -> helper.assertTrue(outbox.countItem(Items.COBBLESTONE) == 24,
                        "it comes out at the other bus; got " + outbox.countItem(Items.COBBLESTONE)))
                .thenExecute(() -> {
                    helper.assertTrue(chest.countItem(Items.COBBLESTONE) == 16, "the rest stays in the chest");
                    held(helper, mainframe, Items.COBBLESTONE, 0L);
                })
                .thenSucceed();
    }

    /* An Import Bus on the chest over the cable that brings in nothing by itself: on redstone, with no signal. */
    private static void importer(final GameTestHelper helper, final String name) {
        final ImportBusPart bus = mount(helper, Direction.UP, ComputingParts.IMPORT.get());
        bus.setName(name);
        bus.toggleMode();
    }

    private static <T extends AbstractBusPart> T mount(final GameTestHelper helper, final Direction face,
                                                       final PartType<T> type) {
        final T bus = type.create();
        TestCables.cable(helper, CABLE).addPart(face, bus);
        return bus;
    }

    private static Container chest(final GameTestHelper helper, final BlockPos at) {
        helper.setBlock(at, Blocks.BARREL);
        if (helper.getBlockEntity(at) instanceof Container container) {
            return container;
        }
        throw new IllegalStateException("no barrel at " + at.toShortString());
    }

    private static IqlEngine.Outcome query(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                           final String statement) {
        return NetworkFixtures.runIql(mainframe, new ServerCliComputer(mainframe, helper.getLevel()), statement);
    }

    private static void ok(final GameTestHelper helper, final MainframeBlockEntity mainframe, final String statement) {
        final IqlEngine.Outcome outcome = query(helper, mainframe, statement);
        helper.assertTrue(outcome.ok(), statement + " runs; said " + outcome.message());
    }

    private static void refused(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                final String statement, final String why) {
        final IqlEngine.Outcome outcome = query(helper, mainframe, statement);
        helper.assertTrue(!outcome.ok() && outcome.message().contains(why),
                statement + " is refused with " + why + "; said " + outcome.message());
    }

    private static void held(final GameTestHelper helper, final MainframeBlockEntity mainframe, final Item item,
                             final long wanted) {
        final long held = NetworkStorage.of(helper.getLevel(), mainframe.networkUuid()).count(item);
        helper.assertValueEqual(held, wanted, "how much " + item + " the network holds");
    }
}
