/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.StorageNetworkFixture.port;
import static dev.jstech.tests.testkit.computers.StorageNetworkFixture.storageNetwork;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.NetworkIndex;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.tests.JsTests;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Synthetic items (computers/docs/design/ai.md): what a model makes is the same item as any other, nothing marked on
 * it, so it stacks with a mined one wherever it goes; the network counts in its stores how many were made by models,
 * and the count leaves with the items.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SyntheticGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final int MADE = 8;
    private static final int TAKEN = 3;

    private SyntheticGameTests() {
    }

    /**
     * Diamonds a model made go into storage counted synthetic; three taken out into a chest that holds a mined diamond
     * stack with it, the same item with the same components, and the store's count drops by the three that left.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void generatedItems_stackWithMinedOnesAndTakeTheirCountAway(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final ItemStackHandler chest = new ItemStackHandler(1);
        chest.setStackInSlot(0, new ItemStack(Items.DIAMOND));
        final StorageKey diamond = StorageKey.of(Items.DIAMOND);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final NetworkStorage storage = NetworkStorage.of(helper.getLevel(), mainframe.networkUuid());
                    final long stored = SyntheticFlow.generating(() -> storage.insert(diamond, MADE));
                    helper.assertTrue(stored == MADE, "the generated diamonds go into storage, " + stored);
                })
                .thenExecuteAfter(2, () -> helper.assertTrue(synthetic(helper, mainframe, diamond) == MADE,
                        "the store counts the " + MADE + " as synthetic, " + synthetic(helper, mainframe, diamond)))
                .thenExecute(() -> {
                    final long moved = NetworkStorage.of(helper.getLevel(), mainframe.networkUuid())
                            .select(diamond, TAKEN, port(chest));
                    helper.assertTrue(moved == TAKEN, "three leave for the chest, " + moved);
                })
                .thenExecuteAfter(2, () -> {
                    final ItemStack held = chest.getStackInSlot(0);
                    helper.assertTrue(held.getCount() == 1 + TAKEN, "they stack with the mined diamond, " + held);
                    helper.assertTrue(ItemStack.isSameItemSameComponents(held, new ItemStack(Items.DIAMOND)),
                            "the same item, nothing marked on it: " + held.getComponents());
                    helper.assertTrue(synthetic(helper, mainframe, diamond) == MADE - TAKEN,
                            "the count left with them, " + synthetic(helper, mainframe, diamond));
                })
                .thenSucceed();
    }

    /* How many of {@code key} the network's stores count as made by models. */
    private static long synthetic(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                  final StorageKey key) {
        long total = 0L;
        for (final ServerNode server : NetworkSystem.get(helper.getLevel()).serversOf(mainframe.networkUuid())) {
            final ServerStore store = NetworkIndex.storeOf(helper.getLevel(), server.nodeUuid());
            if (store != null) {
                total += store.synthetic().getOrDefault(key, 0L);
            }
        }
        return total;
    }
}
