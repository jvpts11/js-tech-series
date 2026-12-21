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
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.neural.AiSlop;
import dev.jstech.computers.neural.InferOperation;
import dev.jstech.computers.neural.LoadOperation;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.neural.TrainOperation;
import dev.jstech.computers.operation.NetworkIndex;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The AI's Operations on a network with an AI Rack (computers/docs/design/ai.md): a new model's weights written over
 * the time its disk takes, LOAD and UNLOAD, an INFER that makes what it is asked and AI Slop for its misses, and an
 * INFER into a full server that waits for room.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class AiOperationsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final int LONG = 2400;
    private static final int SAMPLES = 16;
    private static final int ASKED = 8;
    private static final String STONE = "minecraft:cobblestone";
    private static final BlockPos STORAGE_RACK = new BlockPos(2, 2, 1);
    /* A model big enough that writing its weights takes some seconds on the computer's disk. */
    private static final long BIG = 500_000_000L;

    private AiOperationsGameTests() {
    }

    /** A new model refuses a TRAIN while its weights are being written, and takes one once they are. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void model_refusesTrainingUntilItsWeightsAreWritten(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper);
        helper.startSequence()
                .thenWaitUntil(() -> up(helper, net))
                .thenExecute(() -> {
                    seedAndSample(helper, net);
                    AiFixtures.create(net.mainframe(), node(net), "big", Architecture.MLP, BIG,
                            AiFixtures.SMALL_WINDOW, STONE);
                    helper.assertTrue(!AiFixtures.made(helper.getLevel(), net.mainframe().networkUuid(), "big"),
                            "its weights are still being written");
                })
                .thenWaitUntil(() -> helper.assertTrue(AiFixtures.dataset(helper.getLevel(),
                        net.mainframe().networkUuid()).isPresent(), "the dataset is written"))
                .thenExecute(() -> helper.assertTrue(!NeuralWork.train(net.mainframe(), "big", AiFixtures.DATASET,
                        node(net), "", 1_000_000L, "IQL").ok(), "a model still being made is refused a TRAIN"))
                .thenWaitUntil(() -> helper.assertTrue(AiFixtures.made(helper.getLevel(),
                        net.mainframe().networkUuid(), "big"), "the weights are written in the end"))
                .thenExecute(() -> {
                    final TrainOperation training = AiFixtures.train(net.mainframe(), node(net), "big", "");
                    training.cancel();
                })
                .thenSucceed();
    }

    /** LOAD puts a model in an AI Server's memory, and UNLOAD takes it out again at once. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void load_putsTheModelOnTheMachineAndUnloadTakesItOff(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper);
        final String[] machine = new String[1];
        helper.startSequence()
                .thenWaitUntil(() -> up(helper, net))
                .thenExecute(() -> AiFixtures.create(net.mainframe(), node(net), "stone", Architecture.MLP,
                        AiFixtures.SMALL, AiFixtures.SMALL_WINDOW, STONE))
                .thenWaitUntil(() -> helper.assertTrue(AiFixtures.made(helper.getLevel(),
                        net.mainframe().networkUuid(), "stone"), "the model is made"))
                .thenExecute(() -> {
                    machine[0] = server(helper, net);
                    final NeuralWork.Outcome load = NeuralWork.load(net.mainframe(), "stone", machine[0], "IQL");
                    helper.assertTrue(load.ok() && load.operation() instanceof LoadOperation,
                            "the LOAD starts; said " + load.said().english());
                })
                .thenWaitUntil(() -> helper.assertTrue(loaded(helper, net, "stone"), "the model is loaded"))
                .thenExecute(() -> {
                    helper.assertTrue(NeuralWork.unload(net.mainframe(), "stone", machine[0]).ok(), "UNLOAD runs");
                    helper.assertTrue(!loaded(helper, net, "stone"), "and the model is out at once");
                    helper.assertTrue(!NeuralWork.unload(net.mainframe(), "stone", machine[0]).ok(),
                            "a second UNLOAD finds nothing to take out");
                })
                .thenSucceed();
    }

    /**
     * A model trained on cobblestone and loaded makes the cobblestone an INFER asks for, synthetic in storage, and
     * AI Slop for each it gets wrong.
     */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void infer_makesWhatItIsAskedAndSlopForWhatItMisses(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper);
        final InferOperation[] infer = new InferOperation[1];
        readyModel(helper, net)
                .thenExecute(() -> infer[0] = infer(helper, net, ""))
                .thenWaitUntil(() -> helper.assertTrue(infer[0].isDone(), "the INFER ends; made "
                        + infer[0].made()))
                .thenExecute(() -> {
                    final NetworkStorage storage = NetworkStorage.of(helper.getLevel(), net.mainframe().networkUuid());
                    helper.assertTrue(infer[0].made() == ASKED && storage.count(Items.COBBLESTONE) == ASKED,
                            "it made the eight asked: " + storage.count(Items.COBBLESTONE));
                    helper.assertTrue(synthetic(helper, net, StorageKey.of(Items.COBBLESTONE)) == ASKED,
                            "all of them synthetic");
                    helper.assertTrue(storage.count(AiSlop.ITEM.get()) == infer[0].slop(),
                            "and an AI Slop for each miss: " + infer[0].slop());
                })
                .thenSucceed();
    }

    /** A model learns each sample of a dataset once: another TRAIN on the dataset it learned whole is refused. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void train_onADatasetTheModelLearnedWholeIsRefused(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper);
        readyModel(helper, net)
                .thenExecute(() -> {
                    final NeuralWork.Outcome again = NeuralWork.train(net.mainframe(), "stone", AiFixtures.DATASET,
                            node(net), "", 1_000_000L, "IQL");
                    helper.assertTrue(!again.ok() && again.said().english().contains("learned all of"),
                            "the same dataset again teaches nothing; said " + again.said().english());
                })
                .thenSucceed();
    }

    /** An INFER into a server with no room waits, saying the storage is full, and goes on once there is room. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void infer_intoAFullServerWaitsForRoom(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper);
        final InferOperation[] infer = new InferOperation[1];
        final long[] filled = new long[1];
        readyModel(helper, net)
                .thenExecute(() -> {
                    filled[0] = storageServer(helper).getServerStorage(0).insert(Items.STONE, Long.MAX_VALUE / 4);
                    infer[0] = infer(helper, net, storageServerName(helper, net));
                })
                .thenWaitUntil(() -> helper.assertTrue(infer[0].isWaiting() && infer[0].made() > 0L,
                        "the INFER waits for room once it has made some"))
                .thenExecute(() -> storageServer(helper).getServerStorage(0).extract(Items.STONE, filled[0]))
                .thenWaitUntil(() -> helper.assertTrue(infer[0].isDone() && infer[0].made() == ASKED,
                        "with room it ends, the eight made"))
                .thenSucceed();
    }

    /* The network with an AI Rack: one Standard AI Server of eight K40s on its Power Shelf, running TensorStream. */
    private static TestWorldBuilder.CraftingNetwork network(final GameTestHelper helper) {
        return AiFixtures.build(TestWorldBuilder.forGameTest(helper), ComputingModule.AI_RACK.get(),
                ComputingModule.AI_SERVER.get(), 1, HardwareItems.GPU_TESSERA_K40.get(), 8, Programs.TENSORSTREAM,
                List.of(ComputingModule.AI_POWER_SHELF.get()));
    }

    /* A model that knows cobblestone, trained on mined cobblestone and loaded on the AI Server. */
    private static GameTestSequence readyModel(final GameTestHelper helper,
                                               final TestWorldBuilder.CraftingNetwork net) {
        final TrainOperation[] training = new TrainOperation[1];
        return helper.startSequence()
                .thenWaitUntil(() -> up(helper, net))
                .thenExecute(() -> {
                    seedAndSample(helper, net);
                    AiFixtures.create(net.mainframe(), node(net), "stone", Architecture.MLP, AiFixtures.SMALL,
                            AiFixtures.SMALL_WINDOW, STONE);
                })
                .thenWaitUntil(() -> helper.assertTrue(AiFixtures.made(helper.getLevel(),
                        net.mainframe().networkUuid(), "stone") && AiFixtures.dataset(helper.getLevel(),
                        net.mainframe().networkUuid()).isPresent(), "the model and the dataset are written"))
                .thenExecute(() -> training[0] = AiFixtures.train(net.mainframe(), node(net), "stone", ""))
                .thenWaitUntil(() -> helper.assertTrue(training[0].isDone(), "the training ends, "
                        + training[0].permille() + " permille"))
                .thenExecute(() -> helper.assertTrue(NeuralWork.load(net.mainframe(), "stone", server(helper, net),
                        "IQL").ok(), "the LOAD starts"))
                .thenWaitUntil(() -> helper.assertTrue(loaded(helper, net, "stone"), "the model is loaded"));
    }

    /* Puts the samples' cobblestone in storage and samples it all into the dataset. */
    private static void seedAndSample(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        net.seed(Items.COBBLESTONE, SAMPLES);
        AiFixtures.sample(net.mainframe(), node(net), StorageKey.of(Items.COBBLESTONE), SAMPLES);
    }

    private static InferOperation infer(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                        final String into) {
        final NeuralWork.Outcome started = NeuralWork.infer(net.mainframe(), StorageKey.of(Items.COBBLESTONE),
                ASKED, null, into, "IQL");
        helper.assertTrue(started.ok() && started.operation() instanceof InferOperation,
                "the INFER starts; said " + started.said().english());
        return (InferOperation) started.operation();
    }

    private static void up(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        helper.assertTrue(AiFixtures.aiServersUp(helper.getLevel(), net.mainframe().networkUuid()) >= 1,
                "the AI Server is up with its framework");
    }

    private static boolean loaded(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                  final String name) {
        final ServerRackBlockEntity rack = aiRack(helper);
        final NodeUuid node = rack.unitHost(AiFixtures.serverRows(rack).getFirst()).nodeUuid();
        return NeuralState.of(helper.getLevel().getServer()).loaded(node).stream()
                .anyMatch(each -> each.model().name().equals(name));
    }

    private static String server(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        final ServerRackBlockEntity rack = aiRack(helper);
        return AiFixtures.machineAt(helper.getLevel(), net.mainframe().networkUuid(), rack,
                AiFixtures.serverRows(rack).getFirst());
    }

    private static long synthetic(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                  final StorageKey key) {
        long total = 0L;
        for (final NetworkHosts.Host host : NetworkHosts.on(helper.getLevel(), net.mainframe().networkUuid())) {
            final ServerStore store = NetworkIndex.storeOf(helper.getLevel(), host.node());
            if (store != null) {
                total += store.synthetic().getOrDefault(key, 0L);
            }
        }
        return total;
    }

    private static String storageServerName(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        final NodeUuid node = storageServer(helper).unitHost(0).nodeUuid();
        return NetworkHosts.on(helper.getLevel(), net.mainframe().networkUuid()).stream()
                .filter(host -> host.node().equals(node)).map(NetworkHosts.Host::hostname).findFirst().orElse("");
    }

    private static ServerRackBlockEntity storageServer(final GameTestHelper helper) {
        if (helper.getBlockEntity(STORAGE_RACK) instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        throw new IllegalStateException("no storage rack at " + STORAGE_RACK);
    }

    private static ServerRackBlockEntity aiRack(final GameTestHelper helper) {
        if (helper.getBlockEntity(AiFixtures.RACK) instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        throw new IllegalStateException("no AI Rack at " + AiFixtures.RACK);
    }

    private static NodeUuid node(final TestWorldBuilder.CraftingNetwork net) {
        return net.cc().nodeUuid();
    }
}
