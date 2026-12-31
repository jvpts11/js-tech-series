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
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.neural.LoadOperation;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralTexts;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.neural.TrainOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What the AI answers to what is asked of it (computers/docs/design/ai.md): a LOAD that reads at the pace of the drive
 * the model is on and is not started twice, an INFER, a SAMPLE and a new model refused at once with why, a training
 * that says its model is still served as it was, and a model copied by hand found on the disks.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class AiAsksAnsweredGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final int LONG = 2400;
    private static final int SAMPLES = 16;
    private static final String STONE = "minecraft:cobblestone";
    private static final String TILE = "#d6f2f2";
    private static final String BY = "IQL";
    /* A model of 16 GB: some eight minutes to read at a hard disk's pace as weights are written, seconds on NVMe. */
    private static final long HEAVY = 8_000_000_000L;
    private static final long SECONDS_ON_NVME = 200L;

    private AiAsksAnsweredGameTests() {
    }

    /**
     * An AI Server's drives are all in its front bays: a model on one loads at that drive's pace, an NVMe drive's
     * here, and a second LOAD of it there is told how far the first is rather than started beside it.
     */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void load_readsAtThePaceOfTheFrontDriveTheModelIsOnAndOnlyOnce(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = rackNetwork(helper);
        helper.startSequence()
                .thenWaitUntil(() -> up(helper, net))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = net.mainframe().networkUuid();
                    final ServerRackBlockEntity rack = rack(helper);
                    final int row = AiFixtures.serverRows(rack).getFirst();
                    final NodeUuid server = rack.unitHost(row).nodeUuid();
                    final String on = AiFixtures.machineAt(level, network, rack, row);
                    put(helper, network, server, "models/heavy.mdl", ModelFile.create(UUID.randomUUID(), "heavy",
                            "item:" + STONE, TILE, Architecture.MLP, HEAVY, AiFixtures.SMALL_WINDOW)
                            .writing(ModelFile.WRITTEN));
                    helper.assertValueEqual(NeuralFiles.tierOf(level, network, server, "models/heavy.mdl"),
                            StorageTier.NVME, "the drive the model is on");
                    final NeuralWork.Outcome first = NeuralWork.load(net.mainframe(), "heavy", on, BY);
                    helper.assertTrue(first.ok() && first.operation() instanceof LoadOperation,
                            "the LOAD starts; said " + first.said().english());
                    final LoadOperation load = (LoadOperation) first.operation();
                    helper.assertTrue(load.ticksLeft() < SECONDS_ON_NVME, "it reads in seconds, not minutes; takes "
                            + load.ticksLeft() + " ticks");
                    final OperationRecord row1 = load.toRecord();
                    helper.assertTrue(row1.query().contains("LOAD MODEL 'heavy'") && row1.asked().equals("heavy"),
                            "its row names the model; got " + row1.query() + " and " + row1.asked());
                    final NeuralWork.Outcome second = NeuralWork.load(net.mainframe(), "heavy", on, BY);
                    helper.assertTrue(!second.ok() && second.said().english().contains("loading on"),
                            "a second one is told how far the first is; said " + second.said().english());
                    load.cancel();
                })
                .thenSucceed();
    }

    /** A training of a model a machine holds says the machine still serves it as it was, until it is loaded again. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void train_ofALoadedModelSaysToLoadItAgain(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = rackNetwork(helper);
        final TrainOperation[] training = new TrainOperation[1];
        helper.startSequence()
                .thenWaitUntil(() -> up(helper, net))
                .thenExecute(() -> {
                    net.seed(Items.COBBLESTONE, SAMPLES);
                    AiFixtures.sample(net.mainframe(), net.cc().nodeUuid(), StorageKey.of(Items.COBBLESTONE),
                            SAMPLES);
                    AiFixtures.create(net.mainframe(), net.cc().nodeUuid(), "stone", Architecture.MLP,
                            AiFixtures.SMALL, AiFixtures.SMALL_WINDOW, STONE);
                })
                .thenWaitUntil(() -> helper.assertTrue(AiFixtures.made(helper.getLevel(),
                        net.mainframe().networkUuid(), "stone") && AiFixtures.dataset(helper.getLevel(),
                        net.mainframe().networkUuid()).isPresent(), "the model and the dataset are written"))
                .thenExecute(() -> {
                    final NetworkUuid network = net.mainframe().networkUuid();
                    final ModelFile model = NeuralState.of(helper.getLevel().getServer()).model(network, "stone")
                            .orElseThrow().model();
                    final ServerRackBlockEntity rack = rack(helper);
                    AiFixtures.load(helper.getLevel(), network, rack.unitHost(AiFixtures.serverRows(rack).getFirst())
                            .nodeUuid(), model, new Offload(model.bytes(), 0L));
                    training[0] = AiFixtures.train(net.mainframe(), net.cc().nodeUuid(), "stone", "");
                })
                .thenWaitUntil(() -> helper.assertTrue(training[0].isDone(), "the training ends"))
                .thenExecute(() -> {
                    final OperationRecord record = training[0].toRecord();
                    helper.assertValueEqual(record.cause().key(), NeuralTexts.SERVES_AS_LOADED.key(),
                            "what it says as it ends");
                    helper.assertTrue(record.key().equals(StorageKey.of(Items.COBBLESTONE))
                            && record.moved() == record.requested() && record.requested() == SAMPLES,
                            "its row is of the item it taught, sample by sample; got " + record);
                })
                .thenSucceed();
    }

    /** An INFER with a model that never learned the item is refused, saying so, rather than left waiting for ever. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void infer_withAModelThatDoesNotKnowTheItemIsRefused(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    put(helper, net.mainframe().networkUuid(), net.cc().nodeUuid(), "models/stone.mdl",
                            stoneModel("stone"));
                    final NeuralWork.Outcome diamonds = NeuralWork.infer(net.mainframe(),
                            StorageKey.of(Items.DIAMOND), 5L, "stone", "", BY);
                    helper.assertTrue(!diamonds.ok() && diamonds.said().english().contains("does not know"),
                            "it only knows cobblestone; said " + diamonds.said().english());
                    final NeuralWork.Outcome stones = NeuralWork.infer(net.mainframe(),
                            StorageKey.of(Items.COBBLESTONE), 5L, "stone", "", BY);
                    helper.assertTrue(stones.ok(), "which it takes; said " + stones.said().english());
                    stones.operation().cancel();
                })
                .thenSucceed();
    }

    /** A SAMPLE of an item the network holds none of, and one of a stock it never had, are refused at once. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void sample_ofWhatTheNetworkNeverHadIsRefusedAtOnce(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final NodeUuid via = net.cc().nodeUuid();
                    final StorageKey emerald = StorageKey.of(Items.EMERALD);
                    helper.assertTrue(!NeuralWork.sample(net.mainframe(), emerald, 8L, "", via, "e.ds", BY).ok(),
                            "there is no emerald to read");
                    helper.assertTrue(!NeuralWork.sampleStock(net.mainframe(), emerald, via, "e.ds", BY).ok(),
                            "nor a stock of them to learn");
                    net.seed(Items.EMERALD, 8);
                    final NeuralWork.Outcome stock = NeuralWork.sampleStock(net.mainframe(), emerald, via, "e.ds",
                            BY);
                    helper.assertTrue(stock.ok() && stock.said().english().contains("days of the stock"),
                            "with some there is one, counted in days; said " + stock.said().english());
                    stock.operation().cancel();
                })
                .thenSucceed();
    }

    /**
     * A new model is never written over a file that is there, and says a name that is free; a second fine-tuning of the
     * same model makes the generation after the first, and leaves the first alone.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void create_neverWipesAFileThatIsThere(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final NetworkUuid network = net.mainframe().networkUuid();
                    final NodeUuid via = net.cc().nodeUuid();
                    put(helper, network, via, "models/new-model.mdl", stoneModel("stone"));
                    final NeuralWork.Outcome over = NeuralWork.create(net.mainframe(), via, "models/new-model", "x",
                            "item:" + STONE, TILE, Architecture.MLP, AiFixtures.SMALL, AiFixtures.SMALL_WINDOW);
                    helper.assertTrue(!over.ok() && over.said().english().contains("new-model-2"),
                            "it is refused with a free name; said " + over.said().english());
                    final NeuralState state = NeuralState.of(helper.getLevel().getServer());
                    final NeuralState.ModelEntry first = state.model(network, "models/new-model.mdl").orElseThrow();
                    helper.assertTrue(first.model().trained(), "the trained model is as it was");
                    helper.assertTrue(NeuralWork.fineTune(net.mainframe(), first).ok()
                            && NeuralWork.fineTune(net.mainframe(), first).ok(), "it is fine-tuned twice");
                    helper.assertTrue(state.model(network, "models/new-model-v2.mdl").isPresent()
                            && state.model(network, "models/new-model-v3.mdl").isPresent(),
                            "each fine-tuning made a file of its own: " + state.models(network).stream()
                                    .map(NeuralState.ModelEntry::path).toList());
                })
                .thenSucceed();
    }

    /** A model copied onto a disk by hand is on no list until the disks are looked over, and then once. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void lookOverDisks_listsAModelCopiedByHandOnce(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = net.mainframe().networkUuid();
                    final NodeUuid via = net.cc().nodeUuid();
                    final NeuralState state = NeuralState.of(level.getServer());
                    helper.assertTrue(NeuralFiles.write(level, network, via, "kept/deep/down/here/copied.mdl",
                            stoneModel("copied").write()), "the file is on the disk");
                    helper.assertTrue(state.models(network).isEmpty(), "and nobody has seen it");
                    put(helper, network, via, "models/listed.mdl", stoneModel("listed"));
                    NeuralWork.lookOverDisks(level, network);
                    NeuralWork.lookOverDisks(level, network);
                    final List<String> names = state.models(network).stream().map(entry -> entry.model().name())
                            .sorted().toList();
                    helper.assertTrue(names.equals(List.of("copied", "listed")), "each is listed once: " + names);
                })
                .thenSucceed();
    }

    /**
     * A model the Mainframe makes in a folder another computer shares lands on that computer's disk, and one it makes
     * in a folder of its own is kept without it, as MC-NET keeps no folders: the look over the disks meets both files
     * by another path than the list has them by, and lists neither twice.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void lookOverDisks_knowsAModelByWhereItsPathLeads(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = net.mainframe().networkUuid();
                    final NodeUuid mainframe = net.mainframe().nodeUuid();
                    net.cc().console().setChosenHostname("lab");
                    final ServerCliComputer lab = new ServerCliComputer(net.cc(), level);
                    helper.assertTrue(lab.makeDir("C:\\shared").ok() && lab.setConfig("share", "C:\\shared write").ok(),
                            "the computer shares a folder");
                    put(helper, network, mainframe, "\\\\lab\\shared\\far.mdl", stoneModel("far"));
                    put(helper, network, mainframe, "models/near.mdl", stoneModel("near"));
                    helper.assertTrue(lab.readFile("C:\\shared\\far.mdl").ok(), "the first is on the computer's disk");
                    final Optional<NeuralFiles.Place> far = NeuralFiles.placeOf(level, network, mainframe,
                            "\\\\lab\\shared\\far.mdl");
                    helper.assertTrue(far.isPresent() && far.get().node().equals(net.cc().nodeUuid()),
                            "which is where its path leads; got " + far);
                    NeuralWork.lookOverDisks(level, network);
                    final List<String> paths = NeuralState.of(level.getServer()).models(network).stream()
                            .map(NeuralState.ModelEntry::path).sorted().toList();
                    helper.assertTrue(paths.size() == 2, "each is listed once: " + paths);
                })
                .thenSucceed();
    }

    /**
     * An AI Server whose cards draw more than its own supply gives is read as its rack runs it: on the Power Shelf's
     * supply where one is mounted, and as it stands without one.
     */
    @GameTest(template = ARENA)
    public static void builtIn_anAiServerOnThePowerShelfIsPowered(final GameTestHelper helper) {
        final ItemStack server = ServerStacks.aiServerWithCards(ComputingModule.AI_SERVER.get(),
                HardwareItems.GPU_TESSERA_K40.get(), 8);
        final ComputerBuild alone = AbstractServerHostBlockEntity.builtIn(server, false);
        final ComputerBuild fed = AbstractServerHostBlockEntity.builtIn(server, true);
        helper.assertTrue(alone != null && !alone.isPowered(), "on its own supply it cannot run eight cards");
        helper.assertTrue(fed != null && fed.isPowered(), "on the Power Shelf's it can");
        helper.assertTrue(AbstractServerHostBlockEntity.bayWatts(fed, true) > 0.0
                && AbstractServerHostBlockEntity.bayWatts(alone, true) == 0.0, "and draws from the line only there");
        helper.succeed();
    }

    /* The network with an AI Rack: one Standard AI Server of eight K40s on its Power Shelf, running TensorStream. */
    private static TestWorldBuilder.CraftingNetwork rackNetwork(final GameTestHelper helper) {
        return AiFixtures.build(TestWorldBuilder.forGameTest(helper), ComputingModule.AI_RACK.get(),
                ComputingModule.AI_SERVER.get(), 1, HardwareItems.GPU_TESSERA_K40.get(), 8, Programs.TENSORSTREAM,
                List.of(ComputingModule.AI_POWER_SHELF.get()));
    }

    /* A trained model that knows cobblestone. */
    private static ModelFile stoneModel(final String name) {
        return AiFixtures.trained(name, Architecture.MLP, AiFixtures.SMALL, DatasetFile.ofItems(STONE, 1_024L, 0L,
                ""));
    }

    /* Puts {@code model} on the disk of {@code via} and in the network's catalogue. */
    private static void put(final GameTestHelper helper, final NetworkUuid network, final NodeUuid via,
                            final String path, final ModelFile model) {
        helper.assertTrue(NeuralFiles.write(helper.getLevel(), network, via, path, model.write()),
                path + " is on the disk");
        NeuralState.of(helper.getLevel().getServer()).seeModel(network, via, path, model);
    }

    private static void up(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        helper.assertTrue(AiFixtures.aiServersUp(helper.getLevel(), net.mainframe().networkUuid()) >= 1,
                "the AI Server is up with its framework");
    }

    private static ServerRackBlockEntity rack(final GameTestHelper helper) {
        if (helper.getBlockEntity(AiFixtures.RACK) instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        throw new IllegalStateException("no AI Rack at " + AiFixtures.RACK);
    }
}
