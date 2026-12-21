/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.neural.NeuralForecasts;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.PlanCoach;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Forecasting with the AI (computers/docs/design/ai.md): a forecasting model loaded beside the Predictive Cache makes
 * its server's reads quicker still, an item's stock is read ahead only by a loaded model that knows it, and the Plan
 * Coach costs plans only with a model trained on the network's timed plans.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ForecastingGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 8;
    private static final int STOCK = 40;
    private static final int DAYS = 3;
    private static final String STONE = "minecraft:cobblestone";
    private static final String DATABASE = "shop";
    private static final long PARAMETERS = 1_000_000L;
    /* What the cache alone takes off a read, and what it takes with a forecasting model beside it. */
    private static final int CACHE_KEEPS = 85;
    private static final int FORECAST_KEEPS = 80;

    private ForecastingGameTests() {
    }

    /**
     * The Predictive Cache takes 15% off its server's reads; with a trained forecasting model loaded on that server it
     * gets more of what will be asked for right and takes a fifth off.
     */
    @GameTest(template = ARENA)
    public static void predictiveCache_withAForecasterLoadedTakesAFifthOffItsReads(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        final int[] drive = new int[1];
        final ModelFile[] forecaster = new ModelFile[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> NetworkFixtures.seededRack(helper).getServerStorage(0)
                        .insert(Items.COBBLESTONE, STOCK))
                .thenExecuteAfter(2, () -> {
                    drive[0] = latency(mainframe);
                    final ServerRackBlockEntity rack = NetworkFixtures.seededRack(helper);
                    rack.consoleOf(0).install(Programs.PREDICTIVE_CACHE.toString());
                    mainframe.networkIndex().rebuild(helper.getLevel(), mainframe.networkUuid());
                })
                .thenExecuteAfter(2, () -> {
                    final int cached = latency(mainframe);
                    helper.assertTrue(cached == Math.max(1, drive[0] * CACHE_KEEPS / 100),
                            "the cache alone takes 15% off: " + drive[0] + " ticks become " + cached);
                    forecaster[0] = stockModel(Architecture.LSTM);
                    AiFixtures.load(helper.getLevel(), mainframe.networkUuid(), server(helper), forecaster[0],
                            Offload.NONE);
                    mainframe.networkIndex().rebuild(helper.getLevel(), mainframe.networkUuid());
                })
                .thenExecuteAfter(2, () -> {
                    final int forecast = latency(mainframe);
                    final int expected = Math.max(1, drive[0] * FORECAST_KEEPS / 100);
                    NeuralState.of(helper.getLevel().getServer()).unload(server(helper), forecaster[0].id());
                    helper.assertTrue(forecast == expected, "with a forecaster the cache takes a fifth off: "
                            + drive[0] + " ticks become " + expected + "; got " + forecast);
                })
                .thenSucceed();
    }

    /**
     * An item's stock is read ahead only by a loaded forecasting model that knows the item: none without one, none for
     * an item it never learned, and none again once it is unloaded.
     */
    @GameTest(template = ARENA)
    public static void forecast_readsAheadOnlyWithALoadedModelThatKnowsTheItem(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> NetworkFixtures.seededRack(helper).getServerStorage(0)
                        .insert(Items.COBBLESTONE, STOCK))
                .thenExecuteAfter(2, () -> {
                    helper.assertTrue(ahead(helper, mainframe, StorageKey.of(Items.COBBLESTONE)).isEmpty(),
                            "with no model, no forecast");
                    final ModelFile forecaster = stockModel(Architecture.RNN);
                    AiFixtures.load(helper.getLevel(), mainframe.networkUuid(), server(helper), forecaster,
                            Offload.NONE);
                    helper.assertTrue(ahead(helper, mainframe, StorageKey.of(Items.COBBLESTONE)).isPresent(),
                            "a loaded forecaster that knows cobblestone reads its stock ahead");
                    helper.assertTrue(ahead(helper, mainframe, StorageKey.of(Items.DIAMOND)).isEmpty(),
                            "but not diamonds, which it never learned");
                    NeuralState.of(helper.getLevel().getServer()).unload(server(helper), forecaster.id());
                    helper.assertTrue(ahead(helper, mainframe, StorageKey.of(Items.COBBLESTONE)).isEmpty(),
                            "unloaded, it tells nothing again");
                })
                .thenSucceed();
    }

    /**
     * The Plan Coach costs plans only with a model loaded that learned the network's timed plans of a database; with
     * none, the planner keeps its own rules.
     */
    @GameTest(template = ARENA)
    public static void planCoach_costsPlansOnlyWithAModelTrainedOnTheTimedPlans(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final DatasetFile plans = DatasetFile.ofPlans(DATABASE, 500L);
                    NeuralState.of(helper.getLevel().getServer()).seeDataset(mainframe.networkUuid(),
                            mainframe.nodeUuid(), "datasets/plans.ds", plans);
                    helper.assertTrue(coach(helper, mainframe).isEmpty(), "with no model, no coach");
                    final ModelFile coach = AiFixtures.trained("coach", Architecture.MLP, PARAMETERS, plans);
                    AiFixtures.load(helper.getLevel(), mainframe.networkUuid(), server(helper), coach, Offload.NONE);
                    helper.assertTrue(coach(helper, mainframe).isPresent(),
                            "a loaded model that learned the shop's plans coaches the planner");
                    NeuralState.of(helper.getLevel().getServer()).unload(server(helper), coach.id());
                    NeuralState.of(helper.getLevel().getServer()).forgetDataset(mainframe.networkUuid(),
                            mainframe.nodeUuid(), "datasets/plans.ds");
                })
                .thenSucceed();
    }

    /* A forecasting model of {@code architecture} trained on a month of cobblestone's stock. */
    private static ModelFile stockModel(final Architecture architecture) {
        return AiFixtures.trained("stock-" + architecture.serializedName(), architecture, PARAMETERS,
                DatasetFile.ofStock(STONE, List.of(40L, 38L, 36L, 35L, 33L, 30L, 28L)));
    }

    private static OptionalLong ahead(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                      final StorageKey key) {
        return NeuralForecasts.ahead(helper.getLevel(), mainframe, key, DAYS);
    }

    private static Optional<PlanCoach> coach(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return PlanCoach.of(helper.getLevel(), mainframe, Map.of(), (key, nested) -> key);
    }

    private static int latency(final MainframeBlockEntity mainframe) {
        return mainframe.networkIndex().locations(StorageKey.of(Items.COBBLESTONE)).getFirst().latencyTicks();
    }

    private static NodeUuid server(final GameTestHelper helper) {
        return NetworkFixtures.seededRack(helper).unitHost(0).nodeUuid();
    }
}
