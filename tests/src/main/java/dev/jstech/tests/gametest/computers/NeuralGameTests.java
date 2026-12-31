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
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.TokensPerTick;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.MiningComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.neural.AiMachine;
import dev.jstech.computers.neural.InferOperation;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.neural.NeuralMachines;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralTexts;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.neural.SampleOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The AI's statements at an IQL prompt (computers/docs/design/ai.md): what the network lacks is refused with its
 * reason or waits for it, and a SAMPLE reads stored items away into a dataset on the asking computer's disk; and a
 * mining rig with a framework trains as any computer does, its cards slowed by their risers.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NeuralGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final int ROWS = 64;
    private static final int STOCK = 32;
    private static final int SAMPLED = 16;
    /* How long a queued INFER is watched to wait and make nothing. */
    private static final int WATCH = 40;
    private static final String DATASET = "datasets/stone.ds";
    private static final BlockPos RACK = new BlockPos(3, 2, 2);
    /* A mining rig over the network's computer, on a cable climbing from the network's; its cards, and their share. */
    private static final BlockPos RIG_CABLE = new BlockPos(4, 3, 2);
    private static final BlockPos RIG = new BlockPos(5, 3, 2);
    private static final int RIG_CARDS = 3;
    private static final int AN_EIGHTH = 125;

    private NeuralGameTests() {
    }

    /**
     * TRAIN and LOAD on a network with no models are refused, each saying what is missing; an INFER is queued all the
     * same, and waits for a model that knows its item, making nothing meanwhile.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void aiStatements_areRefusedOrWaitForWhatTheNetworkLacks(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final String[] answered = new String[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    refused(helper, mainframe, "TRAIN MODEL 'nothing' ON '" + DATASET + "'", "there is no such model");
                    refused(helper, mainframe, "LOAD MODEL 'nothing' ON srv-none", "there is no such model");
                    final IqlEngine.Outcome infer = query(mainframe, "INFER 4 diamond");
                    helper.assertTrue(infer.ok(), "an INFER is queued; said " + infer.message());
                    answered[0] = infer.message();
                })
                .thenExecuteAfter(WATCH, () -> {
                    helper.assertTrue(mainframe.liveOperations().stream().anyMatch(operation
                            -> operation instanceof InferOperation infer && infer.isWaiting()),
                            "it waits for a model that knows diamonds");
                    helper.assertTrue(NetworkStorage.of(helper.getLevel(), mainframe.networkUuid())
                            .count(Items.DIAMOND) == 0L, "and makes nothing meanwhile");
                    // The id in the answer is one the statements about an Operation take.
                    final String said = answered[0];
                    final String id = said.substring(said.lastIndexOf('(') + 1, said.lastIndexOf(')'));
                    final IqlEngine.Outcome gone = query(mainframe, "CANCEL OPERATION '" + id + "'");
                    helper.assertTrue(gone.ok(), "cancelled by the id it answered; said " + gone.message());
                })
                .thenSucceed();
    }

    /**
     * A SAMPLE typed at a computer's prompt takes the items it reads out of storage and writes as many samples into
     * its dataset, on that computer's disk.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void sample_readsStoredItemsAwayIntoADataset(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final MainframeBlockEntity mainframe = net.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.COBBLESTONE, STOCK);
                    final ICliComputer.StatementResult sampled = new ServerCliComputer(net.cc(), helper.getLevel())
                            .runStatement("SAMPLE " + SAMPLED + " cobblestone INTO '" + DATASET + "'", ROWS);
                    helper.assertTrue(sampled.ok(), "the SAMPLE starts; said " + sampled.said().english());
                })
                .thenWaitUntil(() -> {
                    final Optional<NeuralState.DatasetEntry> dataset = dataset(helper, mainframe);
                    helper.assertTrue(dataset.isPresent() && dataset.get().dataset().samples() == SAMPLED,
                            "the dataset holds " + SAMPLED + " samples: " + dataset + "; the Operations "
                                    + mainframe.recentOperations().stream().map(record -> record.query() + " "
                                    + record.status() + " " + record.cause()).toList());
                    helper.assertTrue(dataset.get().via().equals(net.cc().nodeUuid()),
                            "on the disk of the computer it was typed at, not the Mainframe's");
                })
                .thenExecute(() -> {
                    helper.assertTrue(mainframe.recentOperations().stream().anyMatch(record -> record.by().startsWith(
                            net.cc().hostname())), "and the log names that computer; it names " + mainframe
                            .recentOperations().stream().map(OperationRecord::by).toList());
                    final long left = NetworkStorage.of(helper.getLevel(), mainframe.networkUuid())
                            .count(Items.COBBLESTONE);
                    helper.assertTrue(left == STOCK - SAMPLED, "the sampled items were read away, " + left + " left");
                })
                .thenSucceed();
    }

    /**
     * A SAMPLE typed at the Mainframe's own console, on MC-NET, writes its dataset all the same: MC-NET keeps files
     * without folders, so the file lies on its flat disk by its name alone, and reads back by the path it was given.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void sample_atAnMcNetConsoleWritesTheDatasetOnItsFlatDisk(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerRackBlockEntity rack = (ServerRackBlockEntity) helper.getBlockEntity(RACK);
                    rack.getServerStorage(0).insert(Items.COBBLESTONE, STOCK);
                    final IqlEngine.Outcome sampled = query(mainframe, "SAMPLE " + SAMPLED + " cobblestone INTO '"
                            + DATASET + "'");
                    helper.assertTrue(sampled.ok(), "the SAMPLE starts; said " + sampled.message());
                })
                .thenWaitUntil(() -> {
                    final Optional<NeuralState.DatasetEntry> dataset = dataset(helper, mainframe);
                    helper.assertTrue(dataset.isPresent() && dataset.get().dataset().samples() == SAMPLED,
                            "the dataset holds " + SAMPLED + " samples: " + dataset + "; the Operations "
                                    + mainframe.recentOperations().stream().map(record -> record.query() + " "
                                    + record.status() + " " + record.cause()).toList());
                    helper.assertTrue(NeuralFiles.read(helper.getLevel(), mainframe.networkUuid(),
                            mainframe.nodeUuid(), DATASET).isPresent(), "and reads back by the path it was given");
                })
                .thenSucceed();
    }

    /**
     * A SAMPLE whose dataset cannot be written gives the items it read back to storage rather than lose them: its
     * computer is none on the network, so nothing can be written for it, and the cobblestone it read is all back.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void sample_givesTheItemsBackWhenItsDatasetCannotBeWritten(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerRackBlockEntity rack = (ServerRackBlockEntity) helper.getBlockEntity(RACK);
                    rack.getServerStorage(0).insert(Items.COBBLESTONE, STOCK);
                })
                .thenWaitUntil(() -> helper.assertTrue(stone(helper, mainframe) == STOCK, "the stone is stored"))
                .thenExecute(() -> {
                    final SampleOperation sample = SampleOperation.items(helper.getLevel(), mainframe.networkUuid(),
                            StorageKey.of(Items.COBBLESTONE), SAMPLED, null, "", NodeUuid.random(),
                            "datasets/lost.ds", "IQL");
                    for (int tick = 0; tick < WATCH && !sample.isDone(); tick++) {
                        sample.tick(SAMPLED);
                    }
                    helper.assertTrue(sample.isDone() && sample.toRecord().status() == OperationRecord.STATUS_FAILED,
                            "the SAMPLE fails, as its dataset cannot be written");
                    helper.assertTrue(sample.toRecord().cause().key().equals(NeuralTexts.NOT_WRITTEN_GIVEN_BACK.key()),
                            "saying the items went back; said " + sample.toRecord().cause());
                })
                .thenWaitUntil(() -> helper.assertTrue(stone(helper, mainframe) == STOCK,
                        "the stone it read is back in storage: " + stone(helper, mainframe)))
                .thenSucceed();
    }

    /**
     * A mining rig is a computer like any other: with an AI framework it trains for its network. Its cards stand on
     * risers of a single lane, though, which mining makes no matter of and training does: each gives an eighth of
     * what it would in a slot as wide as itself.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void miningRig_trainsWithEachCardAtAnEighth(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        world.setBlock(RIG_CABLE, ComputingModule.ETHERNET_CABLE);
        world.setBlock(RIG, ComputingModule.MINING_COMPUTER_TRANSITION.get());
        world.faceRearTowardCable(RIG);
        final MiningComputerBlockEntity rig = world.blockEntity(RIG, MiningComputerBlockEntity.class);
        final ItemStackHandler hardware = rig.getHardware();
        hardware.setStackInSlot(MiningComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_MNG_TRANSITION.get()));
        hardware.setStackInSlot(MiningComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_PENTIX_D_805.get()));
        hardware.setStackInSlot(MiningComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_DDR2_1024.get()));
        hardware.setStackInSlot(MiningComputerBlockEntity.PSU_SLOT, new ItemStack(HardwareItems.PSU_500B.get()));
        hardware.setStackInSlot(MiningComputerBlockEntity.DISK_SLOT,
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        for (int riser = 0; riser < RIG_CARDS; riser++) {
            rig.risers().setStackInSlot(riser, new ItemStack(HardwareItems.MINING_RISER_TRANSITION.get()));
            helper.assertTrue(rig.seat(riser, new ItemStack(HardwareItems.GPU_VERTEX_8800_GT.get())),
                    "a card stands on riser " + riser);
        }
        helper.assertTrue(rig.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian")),
                "Debian goes on the rig");
        rig.console().install(Programs.THEIA.toString());
        rig.console().install(Programs.OPENCOMPUTE.toString());
        rig.togglePower();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(rig.isRunning() && rig.networkUuid() != null
                        && rig.networkUuid().equals(net.mainframe().networkUuid()), "the rig is up on the network"))
                .thenExecute(() -> {
                    final AiMachine machine = NeuralMachines.at(helper.getLevel(), rig.networkUuid(), rig.nodeUuid())
                            .orElseThrow(() -> new IllegalStateException("the network does not count the rig"))
                            .machine();
                    final GpuSpec card = rig.currentBuild().graphics().getFirst().card();
                    final long each = TokensPerTick.cardAiPower(card.power(), AN_EIGHTH, card.matrixFactor());
                    helper.assertTrue(each > 0L && machine.trainCards() == RIG_CARDS * each,
                            RIG_CARDS + " cards at an eighth, " + each + " each; got " + machine);
                    helper.assertTrue(machine.running() && machine.framework() && !machine.aiServer()
                            && machine.trainTokens() > 0L, "and it trains; got " + machine);
                    helper.assertTrue(NeuralWork.fastestTrainer(helper.getLevel(), rig.networkUuid())
                            .filter(found -> found.machine().node().equals(rig.nodeUuid())).isPresent(),
                            "a TRAIN that names no machine goes to it, the only one with a framework");
                })
                .thenSucceed();
    }

    private static long stone(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return NetworkStorage.of(helper.getLevel(), mainframe.networkUuid()).count(Items.COBBLESTONE);
    }

    private static Optional<NeuralState.DatasetEntry> dataset(final GameTestHelper helper,
                                                              final MainframeBlockEntity mainframe) {
        return NeuralState.of(helper.getLevel().getServer()).datasets(mainframe.networkUuid()).stream()
                .filter(entry -> entry.path().endsWith("stone.ds")).findFirst();
    }

    private static IqlEngine.Outcome query(final MainframeBlockEntity mainframe, final String statement) {
        if (!(mainframe.getLevel() instanceof ServerLevel level)) {
            throw new IllegalStateException("the Mainframe is not in a server's world");
        }
        return mainframe.networkOperations().query(IqlEngine.viewOf(new ServerCliComputer(mainframe, level)),
                statement, ROWS);
    }

    private static void refused(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                final String statement, final String why) {
        final IqlEngine.Outcome outcome = query(mainframe, statement);
        helper.assertFalse(outcome.ok(), statement + " is refused, " + why + "; said " + outcome.message());
    }

    /** A running Mainframe, a cable and a rack with one server running Debian, the rack behind the cable. */
    private static MainframeBlockEntity storageNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe =
                TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        TestWorldBuilder.forGameTest(helper).placeSeededRack(RACK, Direction.EAST)
                .unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
        return mainframe;
    }
}
