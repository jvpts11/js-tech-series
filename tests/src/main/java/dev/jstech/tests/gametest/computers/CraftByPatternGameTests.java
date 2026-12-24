/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.TestRecipes;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * IQL's {@code CRAFT n PATTERN 'name'} (computers/docs/design/operations.md): an order for what the network's pattern
 * of that name makes, which is how one kind of an item is asked for when its id names several. The two patterns here
 * both make oak planks, one plain and one named, as an empty server and one given its firmware share an id.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CraftByPatternGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 14;
    private static final int ROWS = 64;

    private CraftByPatternGameTests() {
    }

    /**
     * Named by its pattern, the order is for that pattern's kind of the item, components and all, and not for the
     * plain kind the item's id names.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void craftByPattern_ordersThatPatternsKindOfTheItem(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final StorageKey fancy = StorageKey.of(fancyPlanks(1));
        final StorageKey plain = StorageKey.of(Items.OAK_PLANKS);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.cc().loadPattern(CraftFiles.oakPlanks().withName("planks", ""));
                    net.cc().loadPattern(TestRecipes.known(helper.getLevel(), fancyPattern("fancy_planks")));
                })
                .thenWaitUntil(() -> helper.assertTrue(net.mainframe().networkPatterns().size() >= 2,
                        "the network knows both recipes"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome said = run(helper, net, "CRAFT 4 PATTERN 'Fancy_Planks'");
                    helper.assertTrue(said.ok(), "a name is matched whatever its case; got " + said.message());
                    final List<StorageKey> ordered = net.mainframe().activeOperationRecords().stream()
                            .filter(record -> record.type() == OperationRecord.TYPE_CRAFT)
                            .map(OperationRecord::key).toList();
                    helper.assertTrue(ordered.contains(fancy), "the named kind is ordered; ordered " + ordered);
                    helper.assertFalse(ordered.contains(plain), "the plain kind is not; ordered " + ordered);
                })
                .thenSucceed();
    }

    /** A name no pattern has is refused, saying so, and nothing is ordered. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void craftByPattern_saysWhenNoPatternHasTheName(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> net.cc().loadPattern(CraftFiles.oakPlanks().withName("planks", "")))
                .thenWaitUntil(() -> helper.assertFalse(net.mainframe().networkPatterns().isEmpty(),
                        "the network knows the recipe"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome said = run(helper, net, "CRAFT 1 PATTERN 'nope'");
                    helper.assertTrue(!said.ok() && said.message().contains("no pattern of the network is named nope"),
                            "refused by name; got " + said.message());
                })
                .thenSucceed();
    }

    /** Patterns that make different things under one name are refused: which one is meant cannot be told. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void craftByPattern_refusesANameSharedByDifferentThings(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.cc().loadPattern(CraftFiles.oakPlanks().withName("same", ""));
                    net.cc().loadPattern(TestRecipes.known(helper.getLevel(), fancyPattern("same")));
                })
                .thenWaitUntil(() -> helper.assertTrue(net.mainframe().networkPatterns().size() >= 2,
                        "the network knows both recipes"))
                .thenExecute(() -> {
                    final IqlEngine.Outcome said = run(helper, net, "CRAFT 1 PATTERN 'same'");
                    helper.assertTrue(!said.ok() && said.message().contains("2 patterns that make different things"),
                            "refused for the shared name; got " + said.message());
                })
                .thenSucceed();
    }

    /*
     * Two birch logs in opposite corners to oak planks that carry a name: the same item as the plain ones, another kind
     * of it, by a recipe the test gives the game.
     */
    private static CraftingPattern fancyPattern(final String name) {
        final List<ItemStack> grid = new ArrayList<>(List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY));
        grid.set(0, new ItemStack(Items.BIRCH_LOG));
        grid.set(8, new ItemStack(Items.BIRCH_LOG));
        return new CraftingPattern(grid, fancyPlanks(4)).withName(name, "");
    }

    private static ItemStack fancyPlanks(final int count) {
        final ItemStack planks = new ItemStack(Items.OAK_PLANKS, count);
        planks.set(DataComponents.CUSTOM_NAME, Component.literal("Fancy Planks"));
        return planks;
    }

    private static IqlEngine.Outcome run(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                         final String statement) {
        final ServerCliComputer machine = new ServerCliComputer(net.mainframe(), helper.getLevel());
        return net.mainframe().networkOperations().query(IqlEngine.viewOf(machine), statement, ROWS);
    }
}
