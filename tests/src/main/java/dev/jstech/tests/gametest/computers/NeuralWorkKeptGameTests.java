/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.neural.InferOperation;
import dev.jstech.computers.neural.LoadOperation;
import dev.jstech.computers.neural.ModelIcons;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.neural.TrainOperation;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What the network's AI keeps of the work it was given (computers/docs/design/ai.md): an INFER, a LOAD and a paused
 * TRAIN saved with their Mainframe come back where they were, a name shared by several generations of a model means the
 * newest of them, and a model deleted while its weights are being written is not written after all.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NeuralWorkKeptGameTests {

    private static final String ARENA = "empty";
    private static final int LONG = 2400;
    private static final int SAMPLES = 16;
    private static final int ASKED = 8;
    private static final String STONE = "minecraft:cobblestone";
    private static final String TILE = "#d6f2f2";
    private static final BlockPos STORAGE_RACK = new BlockPos(2, 2, 1);
    /* A model big enough that writing its weights takes some seconds on the computer's disk. */
    private static final long BIG = 500_000_000L;

    private NeuralWorkKeptGameTests() {
    }

    /** An INFER saved while it waits for room, having made some, comes back with what it made and its own number. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void infer_savedWithItsMainframeComesBackWithWhatItMade(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper);
        final InferOperation[] infer = new InferOperation[1];
        readyModel(helper, net)
                .thenExecute(() -> {
                    storageServer(helper).getServerStorage(0).insert(Items.STONE, Long.MAX_VALUE / 4);
                    final NeuralWork.Outcome started = NeuralWork.infer(net.mainframe(),
                            StorageKey.of(Items.COBBLESTONE), ASKED, null, storageServerName(helper, net), "IQL");
                    helper.assertTrue(started.operation() instanceof InferOperation,
                            "the INFER starts; said " + started.said().english());
                    infer[0] = (InferOperation) started.operation();
                })
                .thenWaitUntil(() -> helper.assertTrue(infer[0].isWaiting() && infer[0].made() > 0L,
                        "it waits for room once it has made some"))
                .thenExecute(() -> {
                    final HolderLookup.Provider registries = helper.getLevel().registryAccess();
                    final CompoundTag saved = infer[0].saveState(registries);
                    final InferOperation again = InferOperation.restore(saved, helper.getLevel(),
                            net.mainframe().networkUuid(), registries);
                    helper.assertTrue(again != null, "it reads again");
                    helper.assertTrue(again.operationId().equals(infer[0].operationId()), "it is the same Operation");
                    helper.assertTrue(again.made() == infer[0].made() && again.slop() == infer[0].slop(),
                            "with what it had made; got " + again.made() + " of " + infer[0].made());
                    helper.assertTrue(!again.isDone(), "and goes on");
                })
                .thenSucceed();
    }

    /** A LOAD saved halfway comes back as itself and puts the model on its machine in the end. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void load_savedHalfwayStillPutsTheModelOnItsMachine(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper);
        final LoadOperation[] again = new LoadOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> up(helper, net))
                .thenExecute(() -> AiFixtures.create(net.mainframe(), node(net), "stone", Architecture.MLP,
                        AiFixtures.SMALL, AiFixtures.SMALL_WINDOW, STONE))
                .thenWaitUntil(() -> helper.assertTrue(AiFixtures.made(helper.getLevel(),
                        net.mainframe().networkUuid(), "stone"), "the model is made"))
                .thenExecute(() -> {
                    final NeuralWork.Outcome started = NeuralWork.load(net.mainframe(), "stone", server(helper, net),
                            "IQL");
                    helper.assertTrue(started.operation() instanceof LoadOperation,
                            "the LOAD starts; said " + started.said().english());
                    final LoadOperation load = (LoadOperation) started.operation();
                    final CompoundTag saved = load.saveState(helper.getLevel().registryAccess());
                    // The world closes on it: what goes on is what was saved.
                    load.cancel();
                    again[0] = LoadOperation.restore(saved, helper.getLevel(), net.mainframe().networkUuid());
                    helper.assertTrue(again[0] != null && again[0].operationId().equals(load.operationId()),
                            "it reads again, the same Operation");
                })
                .thenWaitUntil(() -> {
                    if (!again[0].isDone()) {
                        again[0].tick(0L);
                    }
                    helper.assertTrue(again[0].isDone(), "it ends");
                })
                .thenExecute(() -> helper.assertTrue(loaded(helper, "stone"), "with the model on its machine"))
                .thenSucceed();
    }

    /** A TRAIN the player paused is still paused after its Mainframe was saved and loaded. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void train_savedPausedComesBackPaused(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper);
        written(helper, net)
                .thenExecute(() -> {
                    final TrainOperation training = AiFixtures.train(net.mainframe(), node(net), "stone", "");
                    helper.assertTrue(training.pause(true), "the training is paused");
                    final TrainOperation again = TrainOperation.restore(
                            training.saveState(helper.getLevel().registryAccess()), helper.getLevel(),
                            net.mainframe().networkUuid());
                    helper.assertTrue(again != null && again.paused(), "and comes back paused");
                    training.cancel();
                })
                .thenSucceed();
    }

    /** The name every generation of a model shares means the newest one, and a file's path means that file alone. */
    @GameTest(template = ARENA)
    public static void model_calledByItsNameIsItsNewestGeneration(final GameTestHelper helper) {
        final NeuralState state = NeuralState.of(helper.getLevel().getServer());
        final NetworkUuid network = new NetworkUuid(UUID.randomUUID());
        final NodeUuid via = new NodeUuid(UUID.randomUUID());
        final List<String> paths = List.of("models/gold.mdl", "models/gold-v10.mdl", "models/gold-v2.mdl");
        for (final String path : paths) {
            state.seeModel(network, via, path, weights("gold"));
        }
        helper.assertValueEqual(pathOf(state, network, "gold"), "models/gold-v10.mdl", "the model called gold");
        helper.assertValueEqual(pathOf(state, network, "models/gold.mdl"), "models/gold.mdl", "the first one's path");
        helper.assertValueEqual(pathOf(state, network, "gold-v2"), "models/gold-v2.mdl", "the second one's file");
        paths.forEach(path -> state.forgetModel(network, via, path));
        helper.assertTrue(state.models(network).isEmpty(), "all forgotten again");
        helper.succeed();
    }

    /** A model deleted while its weights are being written stops being written: it does not come back by itself. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void model_deletedWhileBeingMadeIsNotWritten(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper);
        helper.startSequence()
                .thenWaitUntil(() -> up(helper, net))
                .thenExecute(() -> {
                    AiFixtures.create(net.mainframe(), node(net), "big", Architecture.MLP, BIG,
                            AiFixtures.SMALL_WINDOW, STONE);
                    final NeuralState state = NeuralState.of(helper.getLevel().getServer());
                    helper.assertTrue(making(state, net), "its weights are being written");
                    state.creations().stream().filter(each -> each.model().name().equals("big")
                                    && each.network().equals(net.mainframe().networkUuid())).findFirst()
                            .ifPresent(each -> state.forgetModel(each.network(), each.via(), each.path()));
                    helper.assertTrue(!making(state, net), "and are no more once it is deleted");
                    helper.assertTrue(state.model(net.mainframe().networkUuid(), "big").isEmpty(),
                            "nor is it on the network's list");
                })
                .thenSucceed();
    }

    private static boolean making(final NeuralState state, final TestWorldBuilder.CraftingNetwork net) {
        return state.creations().stream().anyMatch(each -> each.model().name().equals("big")
                && each.network().equals(net.mainframe().networkUuid()));
    }

    /* A model of that name with its weights written. */
    private static ModelFile weights(final String name) {
        return ModelFile.create(UUID.randomUUID(), name, ModelIcons.ITEM + STONE, TILE, Architecture.MLP,
                AiFixtures.SMALL, AiFixtures.SMALL_WINDOW).writing(ModelFile.WRITTEN);
    }

    private static String pathOf(final NeuralState state, final NetworkUuid network, final String name) {
        final Optional<NeuralState.ModelEntry> found = state.model(network, name);
        return found.map(NeuralState.ModelEntry::path).orElse("none");
    }

    /* The network with an AI Rack: one Standard AI Server of eight K40s on its Power Shelf, running TensorStream. */
    private static TestWorldBuilder.CraftingNetwork network(final GameTestHelper helper) {
        return AiFixtures.build(TestWorldBuilder.forGameTest(helper), ComputingModule.AI_RACK.get(),
                ComputingModule.AI_SERVER.get(), 1, HardwareItems.GPU_TESSERA_K40.get(), 8, Programs.TENSORSTREAM,
                List.of(ComputingModule.AI_POWER_SHELF.get()));
    }

    /* A model and a dataset of cobblestone, both written. */
    private static GameTestSequence written(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        return helper.startSequence()
                .thenWaitUntil(() -> up(helper, net))
                .thenExecute(() -> {
                    net.seed(Items.COBBLESTONE, SAMPLES);
                    AiFixtures.sample(net.mainframe(), node(net), StorageKey.of(Items.COBBLESTONE), SAMPLES);
                    AiFixtures.create(net.mainframe(), node(net), "stone", Architecture.MLP, AiFixtures.SMALL,
                            AiFixtures.SMALL_WINDOW, STONE);
                })
                .thenWaitUntil(() -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = net.mainframe().networkUuid();
                    helper.assertTrue(AiFixtures.made(level, network, "stone")
                            && AiFixtures.dataset(level, network).isPresent(), "the model and the dataset are written");
                });
    }

    /* The same, the model trained on the dataset and loaded on the AI Server. */
    private static GameTestSequence readyModel(final GameTestHelper helper,
                                               final TestWorldBuilder.CraftingNetwork net) {
        final TrainOperation[] training = new TrainOperation[1];
        return written(helper, net)
                .thenExecute(() -> training[0] = AiFixtures.train(net.mainframe(), node(net), "stone", ""))
                .thenWaitUntil(() -> helper.assertTrue(training[0].isDone(), "the training ends, "
                        + training[0].permille() + " permille"))
                .thenExecute(() -> helper.assertTrue(NeuralWork.load(net.mainframe(), "stone", server(helper, net),
                        "IQL").ok(), "the LOAD starts"))
                .thenWaitUntil(() -> helper.assertTrue(loaded(helper, "stone"), "the model is loaded"));
    }

    private static void up(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        helper.assertTrue(AiFixtures.aiServersUp(helper.getLevel(), net.mainframe().networkUuid()) >= 1,
                "the AI Server is up with its framework");
    }

    private static boolean loaded(final GameTestHelper helper, final String name) {
        final ServerRackBlockEntity rack = rackAt(helper, AiFixtures.RACK);
        final NodeUuid node = rack.unitHost(AiFixtures.serverRows(rack).getFirst()).nodeUuid();
        return NeuralState.of(helper.getLevel().getServer()).loaded(node).stream()
                .anyMatch(each -> each.model().name().equals(name));
    }

    private static String server(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        final ServerRackBlockEntity rack = rackAt(helper, AiFixtures.RACK);
        return AiFixtures.machineAt(helper.getLevel(), net.mainframe().networkUuid(), rack,
                AiFixtures.serverRows(rack).getFirst());
    }

    private static String storageServerName(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        final NodeUuid node = storageServer(helper).unitHost(0).nodeUuid();
        return NetworkHosts.on(helper.getLevel(), net.mainframe().networkUuid()).stream()
                .filter(host -> host.node().equals(node)).map(NetworkHosts.Host::hostname).findFirst().orElse("");
    }

    private static ServerRackBlockEntity storageServer(final GameTestHelper helper) {
        return rackAt(helper, STORAGE_RACK);
    }

    private static ServerRackBlockEntity rackAt(final GameTestHelper helper, final BlockPos at) {
        if (helper.getBlockEntity(at) instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        throw new IllegalStateException("no rack at " + at);
    }

    private static NodeUuid node(final TestWorldBuilder.CraftingNetwork net) {
        return net.cc().nodeUuid();
    }
}
