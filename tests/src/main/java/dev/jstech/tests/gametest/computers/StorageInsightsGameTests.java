/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.StorageInsightsPayload;
import dev.jstech.computers.operation.payload.network.NetworkPayloads;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.StorageNetworkFixture;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What the Storage Insights is sent (computers/docs/design/programs.md): the biggest types for its chart, and every
 * type the network holds for a search, which has to find the ones past the chart too.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class StorageInsightsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;

    private StorageInsightsGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void storageInsights_searchIsGivenWhatLiesPastTheChart(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = StorageNetworkFixture.storageNetwork(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null, "on its network"))
                .thenExecuteAfter(SETTLE, () -> {
                    final NetworkStorage storage = NetworkStorage.of(helper.getLevel(), mainframe.networkUuid());
                    final List<Item> many = List.of(Items.COBBLESTONE, Items.STONE, Items.DIRT, Items.SAND,
                            Items.GRAVEL, Items.CLAY, Items.OAK_LOG, Items.BIRCH_LOG, Items.SPRUCE_LOG, Items.COAL,
                            Items.IRON_INGOT, Items.GOLD_INGOT, Items.COPPER_INGOT, Items.REDSTONE, Items.QUARTZ,
                            Items.GLASS, Items.BRICK, Items.STICK);
                    for (int i = 0; i < many.size(); i++) {
                        storage.insert(StorageKey.of(many.get(i)), 100L - i);
                    }
                    storage.insert(StorageKey.of(Items.DIAMOND), 1L);
                })
                .thenWaitUntil(() -> helper.assertTrue(all(helper, mainframe).typeCount() >= 19, "stored"))
                .thenExecute(() -> {
                    final StorageInsightsPayload chart = NetworkPayloads.storageInsights(helper.getLevel(),
                            mainframe.hostAddress(), mainframe.networkUuid(), false);
                    helper.assertTrue(chart.topItems().size() == StorageInsightsPayload.MAX_TOP
                            && !holds(chart, Items.DIAMOND) && !chart.everything(),
                            "the chart is sent the biggest types only, and says it is not all of them");
                    final StorageInsightsPayload search = all(helper, mainframe);
                    helper.assertTrue(holds(search, Items.DIAMOND) && search.everything(),
                            "a search is sent every type, the one diamond with them; got " + search.topItems().size()
                                    + " of " + search.typeCount());
                    helper.assertTrue(search.totalItems() == chart.totalItems(), "and the totals are the same");
                })
                .thenSucceed();
    }

    private static StorageInsightsPayload all(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return NetworkPayloads.storageInsights(helper.getLevel(), mainframe.hostAddress(), mainframe.networkUuid(),
                true);
    }

    private static boolean holds(final StorageInsightsPayload sent, final Item item) {
        final StorageKey key = StorageKey.of(item);
        return sent.topItems().stream().anyMatch(entry -> entry.key().equals(key));
    }
}
