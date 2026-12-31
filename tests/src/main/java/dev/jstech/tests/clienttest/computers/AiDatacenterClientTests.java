/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.ai.TrainWork;
import dev.jstech.computers.ai.WeightWriting;
import dev.jstech.computers.api.ai.LanguageModels;
import dev.jstech.computers.api.ai.LoadedLanguageModel;
import dev.jstech.computers.api.ai.ModelConversation;
import dev.jstech.computers.api.network.Networks;
import dev.jstech.computers.block.ServerRackBlock;
import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.ServerRackScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.NeuralManagerApp;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.neural.AiMachine;
import dev.jstech.computers.neural.AiSettings;
import dev.jstech.computers.neural.ModelIcons;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.neural.NeuralMachines;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.neural.TrainOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.neural.MachineRow;
import dev.jstech.computers.operation.payload.neural.NeuralStatePayload;
import dev.jstech.computers.operation.payload.neural.NeuralStates;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.TestAddon;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * An AI datacenter (computers/docs/design/ai.md) built on a crafting network and trained on in the conditions a player
 * meets, with the Neural Manager open on the network's Frames 10 desktop following each and saying what needs a look:
 * two AI Racks, the Standard's with two AI Servers pooling their cards' video memory and the Advanced's with a
 * Cerebrum CS-3, a training going to the fastest of them; a pause that holds a training's place and a power cut that
 * sends it back to its last checkpoint; a hot rack without its CDU slowing, and cool again with one and water; a CS-3
 * idle without a CDU and lending its wafer with one; and a model trained on synthetic items collapsing.
 */
public final class AiDatacenterClientTests {

    private static final int SETTLE = 4;
    private static final int A_WHILE = 60;
    private static final int SCREEN_WAIT = 200;
    private static final int BOOT_WAIT = 600;
    private static final int WORK_WAIT = 2400;
    /* How long a paused training is watched to hold its place. */
    private static final int PAUSE_WATCH = 40;
    /* The Neural Manager's pages, as its sidebar orders them. */
    private static final int OVERVIEW = 0;
    private static final int MODELS = 1;
    private static final int TRAININGS = 3;
    private static final int SERVERS = 4;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos STORAGE_RACK = new BlockPos(2, 2, 1);
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    /* The HBW cable from the network's to the racks' rears, which both racks turn their backs on. */
    private static final List<BlockPos> CABLE = List.of(new BlockPos(2, 2, 3), new BlockPos(2, 2, 4));
    private static final BlockPos STANDARD_RACK = new BlockPos(1, 2, 4);
    private static final BlockPos ADVANCED_RACK = new BlockPos(3, 2, 4);
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");
    private static final ResourceLocation FRAMES_10 =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_10");
    private static final String COBBLESTONE = "minecraft:cobblestone";
    private static final String IRON = "minecraft:iron_ingot";
    private static final String DATASET = "datasets/train.ds";
    private static final String TILE = "#d6f2f2";
    private static final String BY = "Neural Manager";
    private static final int CARDS = 8;
    /* The least and the most samples a dataset is made of, whatever the machine's speed asks for. */
    private static final long FEW_SAMPLES = 4L;
    private static final long MOST_SAMPLES = 20_000L;
    /* A small generating model, which every machine trains, and its window. */
    private static final long SMALL = 100_000L;
    private static final long SMALL_WINDOW = 4_096L;
    /* A Standard-era model whose window takes an iron ingot's tokens. */
    private static final long IRON_MODEL = 20_000_000L;
    private static final long IRON_WINDOW = 262_144L;
    private static final long CHECKPOINT_TICKS = 100L;
    /* A checkpoint interval longer than any training here, so none stops the work. */
    private static final long NO_CHECKPOINT = 1_000_000L;
    private static final int WATER = 1_000;

    private AiDatacenterClientTests() {
    }

    /**
     * The datacenter: the Standard's rack with two AI Servers of eight cards each fed by its Power Shelf, its GPU
     * Interconnect Switch pooling their video memory, and its CDU; the Advanced's with an AI Server and a CS-3, and
     * its CDU; both watered. A model trained there goes to the fastest machine, the one driving the wafer, and the
     * Neural Manager shows the training, the model that comes of it, and every AI Server.
     */
    @ClientTest(timeoutTicks = 7000)
    public static void datacenter_trainsOnItsFastestMachineAndTheManagerFollowsIt(final ClientTestContext ctx) {
        final TrainOperation[] training = new TrainOperation[1];
        build(ctx, new RackPlan(STANDARD_RACK, Direction.WEST, ComputingModule.AI_RACK.get(),
                        ComputingModule.AI_SERVER.get(), 2, HardwareItems.GPU_TESSERA_K40.get(), CARDS,
                        Programs.TENSORSTREAM, List.of(ComputingModule.GPU_INTERCONNECT_SWITCH.get(),
                        ComputingModule.AI_POWER_SHELF.get(), ComputingModule.RACK_CDU.get()), true),
                new RackPlan(ADVANCED_RACK, Direction.EAST, ComputingModule.ADVANCED_AI_RACK.get(),
                        ComputingModule.ADVANCED_AI_SERVER.get(), 1, HardwareItems.GPU_TESSERA_H100.get(), 0,
                        Programs.TENSORSTREAM,
                        List.of(ComputingModule.CEREBRUM_CS3.get(), ComputingModule.ADVANCED_RACK_CDU.get()), true))
                .thenWaitUntilServer(level -> aiServersUp(ctx, level) >= 3, BOOT_WAIT,
                        "the three AI Servers to come up with their framework", level -> machines(ctx, level))
                .thenServer(SETTLE, level -> {
                    final ServerRackBlockEntity standard = rackAt(ctx, level, STANDARD_RACK);
                    final AiMachine first = AiMachine.of(standard.unitHost(0));
                    ctx.assertTrue(first != null && first.vramBytes() > (long) standard.unitHost(0).totalVramMb() << 20,
                            "the GPU Interconnect Switch pools the rack's video memory into each AI Server's");
                    create(ctx, level, "iron-forge", Architecture.GAN, IRON_MODEL, IRON_WINDOW, IRON);
                })
                .thenWaitUntilServer(level -> made(ctx, level, "iron-forge"), WORK_WAIT, "the model's weights",
                        level -> "not yet written")
                .thenServer(SETTLE, level -> sampleFor(ctx, level, IRON, IRON_MODEL, "", 300L, false))
                .thenWaitUntilServer(level -> dataset(ctx, level).isPresent(), WORK_WAIT, "the dataset",
                        level -> operations(ctx, level));
        openManager(ctx)
                .thenServer(SETTLE, level -> {
                    training[0] = train(ctx, level, "iron-forge", "", NO_CHECKPOINT);
                    final String fastest = machineAt(ctx, level, rackAt(ctx, level, ADVANCED_RACK), 0);
                    ctx.assertTrue(training[0].machineName().equals(fastest), "the training goes to the machine "
                            + "driving the CS-3, " + fastest + "; it went to " + training[0].machineName());
                })
                .then(SETTLE, () -> manager(ctx).showPage(TRAININGS))
                .thenWaitUntil(() -> !state(ctx).trainings().isEmpty(), SCREEN_WAIT,
                        "the Neural Manager to show the training")
                .thenScreenshot(SETTLE, "datacenter-training")
                .thenWaitUntilServer(level -> training[0].isDone(), WORK_WAIT, "the training to end",
                        level -> training[0].permille() + " permille, " + training[0].causeText().english())
                .thenServer(SETTLE, level -> {
                    final ModelFile model = model(ctx, level, "iron-forge");
                    ctx.assertTrue(knows(model, IRON) && !model.collapsed(),
                            "the model learned iron ingots from mined ones; knows " + model.known());
                })
                .then(SETTLE, () -> manager(ctx).showPage(MODELS))
                .thenWaitUntil(() -> state(ctx).models().stream().anyMatch(row -> !row.known().isEmpty()), SCREEN_WAIT,
                        "the Neural Manager to show what the model learned")
                .thenScreenshot(SETTLE, "datacenter-models")
                .then(SETTLE, () -> manager(ctx).showPage(SERVERS))
                .thenWaitUntil(() -> state(ctx).servers().stream().filter(NeuralStatePayload.ServerRow::aiServer)
                        .count() >= 3, SCREEN_WAIT, "the Neural Manager to list the three AI Servers")
                .thenScreenshot(SETTLE, "datacenter-servers");
    }

    /**
     * An Advanced AI Rack with two AI Servers, its Interconnect Switch, its Power Shelf and its CDU, watered: the
     * Neural Manager's Servers page heads the rack's machines with its strip, every card of eight on each machine, and
     * the rack's own screen opens on its bays in the AI Rack's look.
     */
    @ClientTest(timeoutTicks = 4000)
    public static void aiRack_drawsItsBaysAndTheManagerHeadsItsMachinesWithItsStrip(final ClientTestContext ctx) {
        build(ctx, new RackPlan(ADVANCED_RACK, Direction.EAST, ComputingModule.ADVANCED_AI_RACK.get(),
                ComputingModule.ADVANCED_AI_SERVER.get(), 2, HardwareItems.GPU_TESSERA_H100.get(), CARDS,
                Programs.TENSORSTREAM, List.of(ComputingModule.ADVANCED_GPU_INTERCONNECT_SWITCH.get(),
                        ComputingModule.ADVANCED_AI_POWER_SHELF.get(), ComputingModule.ADVANCED_RACK_CDU.get()), true))
                .thenWaitUntilServer(level -> aiServersUp(ctx, level) >= 2, BOOT_WAIT,
                        "the two AI Servers to come up with their framework", level -> machines(ctx, level));
        openManager(ctx)
                .then(SETTLE, () -> manager(ctx).showPage(SERVERS))
                .thenWaitUntil(() -> state(ctx).servers().stream().filter(row -> row.rack() == 1).count() >= 2,
                        SCREEN_WAIT, "the Neural Manager to list the rack's two AI Servers under it")
                .then(0, () -> {
                    final NeuralStatePayload.ServerRow row = state(ctx).servers().stream()
                            .filter(each -> each.rack() == 1).findFirst().orElseThrow();
                    ctx.assertTrue(row.shelf() > 0 && row.cooled() >= 0 && row.joined() == 2 * CARDS
                                    && row.cards().size() == CARDS,
                            "the strip has the shelf's units, the CDU and the switch joining both machines' cards, "
                                    + "and every card is listed; got shelf " + row.shelf() + ", cooled " + row.cooled()
                                    + ", joined " + row.joined() + ", cards " + row.cards().size());
                })
                .thenScreenshot(SETTLE, "ai-rack-servers")
                .thenServer(0, level -> fillCards(ctx, level))
                .then(SETTLE, () -> ctx.clickDesktop(manager(ctx).pointOf("server." + firstOfTheRack(ctx).name())))
                .thenWaitUntil(() -> firstOfTheRack(ctx).machine().held().stream()
                                .anyMatch(row -> row.kind() == MachineRow.HeldRow.LOADING && row.vram() > 0L), SCREEN_WAIT,
                        "the server's page to show the model being read")
                .thenServer(SETTLE, level -> talkTo(ctx, level))
                .thenScreenshot(A_WHILE, "ai-server-page")
                .then(SETTLE, () -> manager(ctx).showPage(MODELS))
                .then(SETTLE, () -> manager(ctx).openLoading())
                .thenWaitUntil(() -> manager(ctx).placesTold() == 2, SCREEN_WAIT,
                        "both servers to say what the model would take of them")
                .thenScreenshot(SETTLE, "ai-rack-load")
                .then(0, () -> ctx.player().closeContainer())
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenTeleport(SETTLE, ADVANCED_RACK.east(2), Direction.WEST)
                .thenRightClick(SETTLE, ADVANCED_RACK)
                .thenAwaitScreen(ServerRackScreen.class, SCREEN_WAIT)
                .thenAssert(SETTLE, () -> ctx.screen(ServerRackScreen.class).getMenu().rackType()
                        == RackChassis.RackType.AI, "the AI Rack's screen is its own")
                .thenScreenshot(0, "ai-rack-screen");
    }

    /**
     * A training paused holds its place; going on, it writes checkpoints; its AI Server's power cut, it goes back to
     * the last one and waits for the machine, the Neural Manager saying so, rather than being given up on; the power
     * back, it ends.
     */
    @ClientTest(timeoutTicks = 8000)
    public static void datacenter_pauseHoldsATrainingAndAPowerCutSendsItBackToItsCheckpoint(
            final ClientTestContext ctx) {
        final TrainOperation[] training = new TrainOperation[1];
        final long[] total = new long[1];
        final long[] held = new long[1];
        final long[] checkpoint = new long[1];
        build(ctx, new RackPlan(STANDARD_RACK, Direction.WEST, ComputingModule.AI_RACK.get(),
                ComputingModule.AI_SERVER.get(), 1, HardwareItems.GPU_TESSERA_K40.get(), 0, Programs.LANTERN,
                List.of(ComputingModule.AI_POWER_SHELF.get(), ComputingModule.RACK_CDU.get()), true))
                .thenWaitUntilServer(level -> aiServersUp(ctx, level) >= 1, BOOT_WAIT,
                        "the AI Server to come up with its framework", level -> machines(ctx, level))
                .thenServer(SETTLE, level -> create(ctx, level, "stone-forge", Architecture.MLP, SMALL, SMALL_WINDOW,
                        COBBLESTONE))
                .thenWaitUntilServer(level -> made(ctx, level, "stone-forge"), WORK_WAIT, "the model's weights",
                        level -> "not yet written")
                .thenServer(SETTLE, level -> sampleFor(ctx, level, COBBLESTONE, SMALL, "", 1_600L, false))
                .thenWaitUntilServer(level -> dataset(ctx, level).isPresent(), WORK_WAIT, "the dataset",
                        level -> operations(ctx, level));
        openManager(ctx)
                .thenServer(SETTLE, level -> {
                    training[0] = train(ctx, level, "stone-forge", "", CHECKPOINT_TICKS);
                    total[0] = training[0].workLeft();
                })
                .thenWaitUntilServer(level -> training[0].workLeft() < total[0], WORK_WAIT, "the training to start",
                        level -> training[0].causeText().english())
                .thenServer(0, level -> {
                    ctx.assertTrue(training[0].pause(true), "the training pauses");
                    held[0] = training[0].workLeft();
                })
                .then(SETTLE, () -> manager(ctx).showPage(TRAININGS))
                .thenWaitUntil(() -> state(ctx).trainings().stream().anyMatch(NeuralStatePayload.TrainingRow::paused),
                        SCREEN_WAIT, "the Neural Manager to show the training paused")
                .thenScreenshot(SETTLE, "datacenter-paused")
                .thenServer(PAUSE_WATCH, level -> {
                    ctx.assertTrue(training[0].workLeft() == held[0], "a paused training holds its place");
                    ctx.assertTrue(training[0].pause(false), "and goes on");
                })
                .thenServer(0, level -> checkpoint[0] = training[0].checkpointWork())
                // The power cut just after a new checkpoint, so no other is written before the cut is seen.
                .thenWaitUntilServer(level -> training[0].checkpointWork() > checkpoint[0]
                                && training[0].workLeft() < total[0] - training[0].checkpointWork(), WORK_WAIT,
                        "a new checkpoint, and work past it", level -> training[0].checkpointWork()
                                + " at the checkpoint, " + training[0].workLeft() + " of " + total[0] + " left")
                .thenServer(0, level -> {
                    checkpoint[0] = training[0].checkpointWork();
                    final ServerRackBlockEntity rack = rackAt(ctx, level, STANDARD_RACK);
                    // The bay's switch is the machine's power: thrown, it goes dark at once, with no shutdown.
                    ctx.assertTrue(rack.setBayPower(serverRows(rack).getFirst(), false),
                            "the AI Server's power is cut");
                })
                .thenWaitUntilServer(level -> training[0].waiting() && training[0].checkpointWork() == checkpoint[0]
                                && training[0].workLeft() == total[0] - checkpoint[0], SCREEN_WAIT,
                        "the training to go back to its checkpoint and wait",
                        level -> training[0].workLeft() + " left, " + (total[0] - checkpoint[0])
                                + " at the checkpoint; " + trainingState(ctx, level, training[0]))
                .then(SETTLE, () -> manager(ctx).showPage(OVERVIEW))
                .thenWaitUntil(() -> needs(ctx, NeuralStates.LOOK_WAITING), SCREEN_WAIT,
                        "the Neural Manager to say the training waits")
                .thenScreenshot(SETTLE, "datacenter-power-cut")
                .thenServer(SETTLE, level -> {
                    final ServerRackBlockEntity rack = rackAt(ctx, level, STANDARD_RACK);
                    ctx.assertTrue(rack.setBayPower(serverRows(rack).getFirst(), true), "the power comes back");
                })
                .thenWaitUntilServer(level -> training[0].isDone(), WORK_WAIT, "the training to end",
                        level -> training[0].permille() + " permille, " + training[0].causeText().english())
                .thenServer(SETTLE, level -> ctx.assertTrue(knows(model(ctx, level, "stone-forge"), COBBLESTONE),
                        "the model learned cobblestone all the same"));
    }

    /**
     * Two Advanced AI Servers of eight H100s each, on the rack's Power Shelf, training at once in a rack with no CDU
     * and no water, give it more heat than its air sheds: they run hot and slow, and the Neural Manager says the rack
     * wants its CDU. With one seated and water at the top they run faster again, and the note goes.
     */
    @ClientTest(timeoutTicks = 7000)
    public static void datacenter_aHotRackWithoutItsCduSlowsAndCoolsWithOne(final ClientTestContext ctx) {
        final List<TrainOperation> trainings = new ArrayList<>();
        final int[] hotClock = new int[1];
        build(ctx, new RackPlan(ADVANCED_RACK, Direction.EAST, ComputingModule.ADVANCED_AI_RACK.get(),
                ComputingModule.ADVANCED_AI_SERVER.get(), 2, HardwareItems.GPU_TESSERA_H100.get(), CARDS,
                Programs.TENSORSTREAM, List.of(ComputingModule.ADVANCED_AI_POWER_SHELF.get()), false))
                .thenWaitUntilServer(level -> aiServersUp(ctx, level) >= 2, BOOT_WAIT,
                        "the two AI Servers to come up with their framework", level -> machines(ctx, level))
                // Iron ingots, many tokens each, keep the fast cards at work while the rack heats and cools.
                .thenServer(SETTLE, level -> {
                    create(ctx, level, "heat-1", Architecture.GAN, IRON_MODEL, IRON_WINDOW, IRON);
                    create(ctx, level, "heat-2", Architecture.GAN, IRON_MODEL, IRON_WINDOW, IRON);
                })
                .thenWaitUntilServer(level -> made(ctx, level, "heat-1") && made(ctx, level, "heat-2"), WORK_WAIT,
                        "the models' weights", level -> "not yet written")
                .thenServer(SETTLE, level -> sampleFor(ctx, level, IRON, IRON_MODEL, "", 2_400L, false))
                .thenWaitUntilServer(level -> dataset(ctx, level).isPresent(), WORK_WAIT, "the dataset",
                        level -> operations(ctx, level));
        openManager(ctx)
                .thenServer(SETTLE, level -> {
                    final ServerRackBlockEntity rack = rackAt(ctx, level, ADVANCED_RACK);
                    final List<Integer> rows = serverRows(rack);
                    for (int i = 0; i < rows.size(); i++) {
                        trainings.add(train(ctx, level, "heat-" + (i + 1), machineAt(ctx, level, rack, rows.get(i)),
                                NO_CHECKPOINT));
                    }
                })
                .thenWaitUntilServer(level -> {
                    final ServerRackBlockEntity rack = rackAt(ctx, level, ADVANCED_RACK);
                    rack.settleHeat();
                    return rack.thermalThrottled();
                }, WORK_WAIT, "the rack to run hot and slow its servers", level -> heat(ctx, level))
                .thenServer(0, level -> hotClock[0] = rackAt(ctx, level, ADVANCED_RACK).thermal().clockPercent())
                .then(SETTLE, () -> manager(ctx).showPage(OVERVIEW))
                .thenWaitUntil(() -> needs(ctx, NeuralStates.LOOK_HOT), SCREEN_WAIT,
                        "the Neural Manager to say the rack runs hot and wants its CDU")
                .thenScreenshot(SETTLE, "datacenter-hot")
                .thenServer(SETTLE, level -> {
                    final ServerRackBlockEntity rack = rackAt(ctx, level, ADVANCED_RACK);
                    place(ctx, rack, new ItemStack(ComputingModule.ADVANCED_RACK_CDU.get()));
                    water(ctx, rack);
                })
                // The water takes away the heat over what the air sheds, so the servers run faster than they did.
                .thenWaitUntilServer(level -> {
                    final ServerRackBlockEntity rack = rackAt(ctx, level, ADVANCED_RACK);
                    water(ctx, rack);
                    rack.settleHeat();
                    ctx.assertTrue(trainings.stream().noneMatch(TrainOperation::isDone),
                            "the trainings still run while the rack cools: " + heat(ctx, level));
                    return rack.liquidCooledWatts() > 0 && rack.thermal().clockPercent() > hotClock[0];
                }, WORK_WAIT, "the rack to cool with its CDU and water", level -> heat(ctx, level)
                        + ", " + hotClock[0] + "% when hot")
                .thenWaitUntil(() -> !needs(ctx, NeuralStates.LOOK_HOT), SCREEN_WAIT,
                        "the Neural Manager to drop the note")
                .thenScreenshot(SETTLE, "datacenter-cooled")
                .thenServer(SETTLE, level -> trainings.forEach(TrainOperation::cancel));
    }

    /**
     * A CS-3 in a rack with no CDU sits idle, lending its AI Server nothing, and the Neural Manager says so; with a CDU
     * seated it lends the server its wafer, and trains faster than the server alone.
     */
    @ClientTest(timeoutTicks = 4000)
    public static void datacenter_aCs3IdlesWithoutACduAndLendsItsWaferWithOne(final ClientTestContext ctx) {
        final long bytes = WeightWriting.bytes(SMALL);
        final long[] alone = new long[1];
        build(ctx, new RackPlan(ADVANCED_RACK, Direction.EAST, ComputingModule.ADVANCED_AI_RACK.get(),
                ComputingModule.ADVANCED_AI_SERVER.get(), 1, HardwareItems.GPU_TESSERA_H100.get(), 0,
                Programs.TENSORSTREAM, List.of(ComputingModule.CEREBRUM_CS3.get()), true))
                .thenWaitUntilServer(level -> aiServersUp(ctx, level) >= 1, BOOT_WAIT,
                        "the AI Server to come up with its framework", level -> machines(ctx, level))
                .thenServer(SETTLE, level -> {
                    final AiMachine machine = cs3Server(ctx, level);
                    ctx.assertTrue(machine.waferTokens() == 0L && !machine.drivesWafer(),
                            "with no CDU the CS-3 lends nothing; it lends " + machine.waferTokens());
                    alone[0] = machine.trainTokens(bytes);
                });
        openManager(ctx)
                .thenWaitUntil(() -> needs(ctx, NeuralStates.LOOK_WAFER_DRY), SCREEN_WAIT,
                        "the Neural Manager to say the CS-3 sits idle")
                .thenScreenshot(SETTLE, "datacenter-cs3-idle")
                .thenServer(SETTLE, level -> place(ctx, rackAt(ctx, level, ADVANCED_RACK),
                        new ItemStack(ComputingModule.ADVANCED_RACK_CDU.get())))
                .thenWaitUntilServer(level -> cs3Server(ctx, level).waferTokens() > 0L
                                && cs3Server(ctx, level).trainTokens(bytes) > alone[0], SCREEN_WAIT,
                        "the CS-3 to lend its wafer", level -> cs3Server(ctx, level).waferTokens() + " lent, "
                                + cs3Server(ctx, level).trainTokens(bytes) + " against " + alone[0])
                .thenWaitUntil(() -> !needs(ctx, NeuralStates.LOOK_WAFER_DRY), SCREEN_WAIT,
                        "the Neural Manager to drop the note")
                .then(SETTLE, () -> manager(ctx).showPage(SERVERS))
                .thenScreenshot(SETTLE, "datacenter-cs3-working");
    }

    /**
     * Items a model made are synthetic: a dataset sampled from them is all synthetic, and a model trained on it
     * collapses, which the Neural Manager marks on the model and puts first among what needs a look.
     */
    @ClientTest(timeoutTicks = 6000)
    public static void datacenter_aModelTrainedOnSyntheticItemsCollapses(final ClientTestContext ctx) {
        final TrainOperation[] training = new TrainOperation[1];
        build(ctx, new RackPlan(STANDARD_RACK, Direction.WEST, ComputingModule.AI_RACK.get(),
                ComputingModule.AI_SERVER.get(), 1, HardwareItems.GPU_TESSERA_K40.get(), CARDS,
                Programs.TENSORSTREAM, List.of(ComputingModule.AI_POWER_SHELF.get(), ComputingModule.RACK_CDU.get()),
                true))
                .thenWaitUntilServer(level -> aiServersUp(ctx, level) >= 1, BOOT_WAIT,
                        "the AI Server to come up with its framework", level -> machines(ctx, level))
                .thenServer(SETTLE, level -> create(ctx, level, "slop-forge", Architecture.MLP, SMALL, SMALL_WINDOW,
                        COBBLESTONE))
                .thenWaitUntilServer(level -> made(ctx, level, "slop-forge"), WORK_WAIT, "the model's weights",
                        level -> "not yet written")
                .thenServer(SETTLE, level -> sampleFor(ctx, level, COBBLESTONE, SMALL, "", 200L, true))
                .thenWaitUntilServer(level -> dataset(ctx, level).isPresent(), WORK_WAIT, "the dataset",
                        level -> operations(ctx, level))
                .thenServer(SETTLE, level -> {
                    final DatasetFile read = dataset(ctx, level).orElseThrow().dataset();
                    ctx.assertTrue(read.synthetic() == read.samples(), "every sample is synthetic: "
                            + read.synthetic() + " of " + read.samples());
                });
        openManager(ctx)
                .thenServer(SETTLE, level -> training[0] = train(ctx, level, "slop-forge", "", NO_CHECKPOINT))
                .thenWaitUntilServer(level -> training[0].isDone(), WORK_WAIT, "the training to end",
                        level -> training[0].permille() + " permille, " + training[0].causeText().english())
                .thenServer(SETTLE, level -> ctx.assertTrue(model(ctx, level, "slop-forge").collapsed(),
                        "a model trained on synthetic items collapses"))
                .then(SETTLE, () -> manager(ctx).showPage(MODELS))
                .thenWaitUntil(() -> state(ctx).models().stream().anyMatch(NeuralStatePayload.ModelRow::collapsed)
                                && needs(ctx, NeuralStates.LOOK_COLLAPSED), SCREEN_WAIT,
                        "the Neural Manager to mark the model collapsed")
                .then(0, () -> ctx.assertTrue(isKey(state(ctx).needs().getFirst(), NeuralStates.LOOK_COLLAPSED),
                        "a collapse comes first among what needs a look"))
                .thenScreenshot(SETTLE, "datacenter-collapsed");
    }

    /* The first machine of the first AI Rack, as the Neural Manager was last told of it. */
    private static NeuralStatePayload.ServerRow firstOfTheRack(final ClientTestContext ctx) {
        return state(ctx).servers().stream().filter(each -> each.rack() == 1).findFirst().orElseThrow();
    }

    private static NeuralMachines.Found first(final ClientTestContext ctx, final ServerLevel level) {
        return NeuralMachines.named(level, network(ctx, level), firstOfTheRack(ctx).name()).orElseThrow();
    }

    /* Puts a model that makes items and one that talks on the rack's first server, and has it read a large one. */
    private static void fillCards(final ClientTestContext ctx, final ServerLevel level) {
        final NetworkUuid network = network(ctx, level);
        final NodeUuid server = first(ctx, level).machine().node();
        final DatasetFile stone = DatasetFile.ofItems(COBBLESTONE, 1_024L, 0L, "");
        AiFixtures.load(level, network, server, AiFixtures.trained("Diamond Forge", Architecture.MLP, 47_000_000_000L,
                stone), Offload.NONE);
        AiFixtures.load(level, network, server, ModelFile.read(LanguageModels.file(LanguageModels.get(TestAddon.MODEL)
                .orElseThrow(), 32_768L)), Offload.NONE);
        final ModelFile large = AiFixtures.trained("Masterpiece", Architecture.MLP, 280_000_000_000L, stone);
        ctx.assertTrue(NeuralFiles.write(level, network, server, "models/masterpiece.mdl", large.write()),
                "the large model's file goes on the server's drive");
        NeuralWork.lookOverDisks(level, network);
        final NeuralWork.Outcome asked = NeuralWork.load(mainframe(ctx, level), "masterpiece",
                firstOfTheRack(ctx).name(), BY);
        ctx.assertTrue(asked.ok(), "the LOAD starts; said " + asked.said().english());
    }

    /* Two conversations with the model that talks: one just answered, and one being answered. */
    private static void talkTo(final ClientTestContext ctx, final ServerLevel level) {
        final LoadedLanguageModel model = LanguageModels.loaded(Networks.of(level, network(ctx, level)).orElseThrow())
                .getFirst();
        LanguageModels.hold(model, new ModelConversation(UUID.randomUUID(), "Sales page", "mira", 900_000L))
                .orElseThrow().release();
        LanguageModels.hold(model, new ModelConversation(UUID.randomUUID(), "TinySQL", "Dev", 1_400_000L))
                .orElseThrow();
    }

    /* The crafting network, its computer on Frames 10 with the Neural Manager and a monitor, and the racks planned. */
    private static ClientTestContext build(final ClientTestContext ctx, final RackPlan... racks) {
        return ctx.thenBuild(0, world -> {
            final TestWorldBuilder.CraftingNetwork wired = world.buildCraftingNetwork();
            wired.cc().installOs(FRAMES_10);
            wired.cc().console().install(Programs.NEURAL_MANAGER.toString());
            world.placeMonitor(MONITOR, Direction.EAST);
            for (final BlockPos cable : CABLE) {
                world.setBlock(cable, ComputingModule.HBW_CABLE);
            }
            for (final RackPlan plan : racks) {
                seat(ctx, world, plan);
            }
        });
    }

    /* Stands a planned rack with its back on the cable, its AI Servers running Debian and their framework. */
    private static void seat(final ClientTestContext ctx, final TestWorldBuilder world, final RackPlan plan) {
        world.setBlock(plan.at(), plan.rack().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, plan.facing()));
        final ServerRackBlockEntity rack = world.blockEntity(plan.at(), ServerRackBlockEntity.class);
        for (int i = 0; i < plan.servers(); i++) {
            final int row = place(ctx, rack, ServerStacks.aiServerWithCards(plan.server(),
                    plan.card(), plan.cards()));
            rack.insertDrive(row, new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)));
        }
        for (final Item unit : plan.units()) {
            place(ctx, rack, new ItemStack(unit));
        }
        for (final int row : serverRows(rack)) {
            ctx.assertTrue(rack.unitHost(row).installOs(DEBIAN), "Debian goes on the AI Server in row " + row);
            rack.consoleOf(row).install(plan.framework().toString());
        }
        if (plan.water()) {
            water(ctx, rack);
        }
    }

    /* Seats {@code stack} in the first rows of the rack with room for it, and answers the row it took. */
    private static int place(final ClientTestContext ctx, final ServerRackBlockEntity rack, final ItemStack stack) {
        for (int row = 0; row < AbstractServerHostBlockEntity.CAPACITY_U; row++) {
            if (rack.getServers().insertItem(row, stack.copy(), true).isEmpty()) {
                rack.getServers().insertItem(row, stack, false);
                return row;
            }
        }
        ctx.assertTrue(false, "the rack has no room for " + stack);
        return -1;
    }

    /* The rows of the rack's AI Servers. */
    private static List<Integer> serverRows(final ServerRackBlockEntity rack) {
        final List<Integer> rows = new ArrayList<>();
        for (int row = 0; row < AbstractServerHostBlockEntity.CAPACITY_U; row++) {
            if (rack.aiServerAt(row)) {
                rows.add(row);
            }
        }
        return rows;
    }

    /* Tops the rack's cold water up at its inlet and empties its hot water's outlet. */
    private static void water(final ClientTestContext ctx, final ServerRackBlockEntity rack) {
        final Direction facing = rack.getBlockState().getValue(ServerRackBlock.FACING);
        final int top = ServerRackStructure.HEIGHT - 1;
        final IFluidHandler inlet = rack.coolantPort(ServerRackStructure.at(rack.getBlockPos(), facing, 0, top, 1));
        final IFluidHandler outlet = rack.coolantPort(ServerRackStructure.at(rack.getBlockPos(), facing, 1, top, 0));
        ctx.assertTrue(inlet != null && outlet != null, "the AI Rack takes water at its top");
        inlet.fill(new FluidStack(CoolingWater.COLD.get(), WATER), IFluidHandler.FluidAction.EXECUTE);
        outlet.drain(WATER, IFluidHandler.FluidAction.EXECUTE);
    }

    /* Sits at the monitor and opens the Neural Manager on the desktop, once it has heard from the network. */
    private static ClientTestContext openManager(final ClientTestContext ctx) {
        return ctx.thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(NeuralManagerApp.TITLE),
                        SCREEN_WAIT, "the desktop to list the Neural Manager")
                .then(SETTLE, () -> DesktopScreen.requestOpen(NeuralManagerApp.TITLE))
                .thenWaitUntil(() -> manager(ctx) != null && manager(ctx).hasState(), SCREEN_WAIT,
                        "the Neural Manager to hear from the network");
    }

    /* Makes a model at the computer, its icon the item it is for. */
    private static void create(final ClientTestContext ctx, final ServerLevel level, final String name,
                               final Architecture architecture, final long parameters, final long window,
                               final String item) {
        final NeuralWork.Outcome made = NeuralWork.create(mainframe(ctx, level), computerNode(ctx, level),
                "models/" + name + ".mdl", name, ModelIcons.ITEM + item, TILE, architecture, parameters, window);
        ctx.assertTrue(made.ok(), name + " is made; said " + made.said().english());
    }

    /*
     * Puts as many of {@code item} in storage as the fastest machine (or the one named) takes about {@code ticks} to
     * train a model of {@code parameters} on, synthetic ones when asked, and samples them all into the dataset.
     */
    private static void sampleFor(final ClientTestContext ctx, final ServerLevel level, final String item,
                                  final long parameters, final String on, final long ticks, final boolean synthetic) {
        final NetworkUuid network = network(ctx, level);
        final Optional<NeuralMachines.Found> trainer = on.isEmpty() ? NeuralWork.fastestTrainer(level, network)
                : NeuralMachines.named(level, network, on);
        ctx.assertTrue(trainer.isPresent(), "a machine trains");
        final long perTick = trainer.get().machine().trainTokens(WeightWriting.bytes(parameters));
        final long perSample = TrainWork.work(1L, AiSettings.list().tokens(item));
        final long samples = Math.max(FEW_SAMPLES, Math.min(MOST_SAMPLES, perTick * ticks / Math.max(1L, perSample)));
        final StorageKey key = StorageKey.of(itemOf(item));
        if (synthetic) {
            final long stored = SyntheticFlow.generating(() -> NetworkStorage.of(level, network).insert(key, samples));
            ctx.assertTrue(stored == samples, "the made items go into storage; " + stored + " of " + samples);
        } else {
            rackAt(ctx, level, STORAGE_RACK).getServerStorage(0).insert(itemOf(item), samples);
        }
        final NeuralWork.Outcome sampled = NeuralWork.sample(mainframe(ctx, level), key, samples, "",
                computerNode(ctx, level), DATASET, BY);
        ctx.assertTrue(sampled.ok(), "the SAMPLE starts; said " + sampled.said().english());
    }

    /* Starts a training of {@code model} on the dataset, on the machine named or the fastest. */
    private static TrainOperation train(final ClientTestContext ctx, final ServerLevel level, final String model,
                                        final String on, final long checkpointTicks) {
        final NeuralWork.Outcome started = NeuralWork.train(mainframe(ctx, level), model, DATASET,
                computerNode(ctx, level), on, checkpointTicks, BY);
        ctx.assertTrue(started.ok() && started.operation() instanceof TrainOperation,
                "the training of " + model + " starts; said " + started.said().english());
        return (TrainOperation) started.operation();
    }

    /* How many of the network's AI Servers are up with a framework. */
    private static long aiServersUp(final ClientTestContext ctx, final ServerLevel level) {
        final NetworkUuid network = network(ctx, level);
        return network == null ? 0L : NeuralMachines.on(level, network).stream()
                .filter(found -> found.machine().aiServer() && found.machine().running()
                        && found.machine().framework()).count();
    }

    /* The network's AI machines and how each stands, for a failure to show. */
    private static String machines(final ClientTestContext ctx, final ServerLevel level) {
        final NetworkUuid network = network(ctx, level);
        return network == null ? "no network" : NeuralMachines.on(level, network).stream()
                .map(found -> found.name() + (found.machine().running() ? " up" : " down")
                        + (found.machine().framework() ? " with a framework" : ""))
                .toList().toString();
    }

    /* The name the network knows the AI Server in {@code row} of {@code rack} by. */
    private static String machineAt(final ClientTestContext ctx, final ServerLevel level,
                                    final ServerRackBlockEntity rack, final int row) {
        return NeuralMachines.at(level, network(ctx, level), rack.unitHost(row).nodeUuid())
                .map(NeuralMachines.Found::name).orElse("");
    }

    /* The AI Server of the CS-3's rack, as the network reads it. */
    private static AiMachine cs3Server(final ClientTestContext ctx, final ServerLevel level) {
        final ServerRackBlockEntity rack = rackAt(ctx, level, ADVANCED_RACK);
        final AiMachine machine = AiMachine.of(rack.unitHost(serverRows(rack).getFirst()));
        ctx.assertTrue(machine != null, "the CS-3's rack holds an AI Server");
        return machine;
    }

    /* How a training and its machine stand, for a failure to show. */
    private static String trainingState(final ClientTestContext ctx, final ServerLevel level,
                                        final TrainOperation training) {
        final ServerRackBlockEntity rack = rackAt(ctx, level, STANDARD_RACK);
        final int row = serverRows(rack).getFirst();
        final Optional<NeuralMachines.Found> found = NeuralMachines.at(level, network(ctx, level),
                rack.unitHost(row).nodeUuid());
        return (training.waiting() ? "waiting" : "not waiting") + ", " + (training.isDone() ? "done" : "live")
                + (mainframe(ctx, level).liveOperations().contains(training) ? " on the Mainframe" : " off it")
                + ", machine " + found.map(f -> f.machine().running() ? "found running" : "found off")
                .orElse("not found") + ", unit " + (rack.unitHost(row).isRunning() ? "running" : "off")
                + ", cause " + training.causeText().english();
    }

    /* The rack's heat against what it sheds, for a failure to show. */
    private static String heat(final ClientTestContext ctx, final ServerLevel level) {
        final ServerRackBlockEntity rack = rackAt(ctx, level, ADVANCED_RACK);
        return rack.thermalLoadWatts() + " W of heat, " + rack.thermalBudgetWatts() + " W shed, "
                + rack.thermal().clockPercent() + "% clock";
    }

    private static boolean made(final ClientTestContext ctx, final ServerLevel level, final String name) {
        final NetworkUuid network = network(ctx, level);
        return network != null && NeuralState.of(level.getServer()).model(network, name)
                .map(entry -> entry.model().made()).orElse(false);
    }

    private static ModelFile model(final ClientTestContext ctx, final ServerLevel level, final String name) {
        final Optional<NeuralState.ModelEntry> entry = NeuralState.of(level.getServer())
                .model(network(ctx, level), name);
        ctx.assertTrue(entry.isPresent(), "the network has the model " + name);
        return entry.get().model();
    }

    private static boolean knows(final ModelFile model, final String item) {
        return model.known().stream().anyMatch(known -> known.item().equals(item) && known.accuracyBp() > 0);
    }

    private static Optional<NeuralState.DatasetEntry> dataset(final ClientTestContext ctx, final ServerLevel level) {
        final NetworkUuid network = network(ctx, level);
        return network == null ? Optional.empty() : NeuralState.of(level.getServer()).datasets(network).stream()
                .filter(entry -> entry.path().endsWith("train.ds")).findFirst();
    }

    /* The Mainframe's last Operations, for a failure to show what became of a SAMPLE. */
    private static String operations(final ClientTestContext ctx, final ServerLevel level) {
        return mainframe(ctx, level).recentOperations().stream()
                .map(record -> record.query() + " " + record.status() + " " + record.cause()).toList().toString();
    }

    private static boolean needs(final ClientTestContext ctx, final TextKey note) {
        final NeuralStatePayload state = manager(ctx) == null ? null : manager(ctx).state();
        return state != null && state.needs().stream().anyMatch(text -> isKey(text, note));
    }

    private static boolean isKey(final Text text, final TextKey key) {
        return text instanceof Text.Translated translated && translated.key().key().equals(key.key());
    }

    private static NeuralStatePayload state(final ClientTestContext ctx) {
        final NeuralStatePayload state = manager(ctx) == null ? null : manager(ctx).state();
        ctx.assertTrue(state != null, "the Neural Manager has heard from the network");
        return state;
    }

    @Nullable
    private static NeuralManagerApp manager(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        if (desktop == null) {
            return null;
        }
        final DesktopWindow window = desktop.windowFor(NeuralManagerApp.TITLE);
        return window != null && window.app() instanceof NeuralManagerApp app ? app : null;
    }

    private static MainframeBlockEntity mainframe(final ClientTestContext ctx, final ServerLevel level) {
        if (level.getBlockEntity(ctx.origin().offset(MAINFRAME)) instanceof MainframeBlockEntity mainframe) {
            return mainframe;
        }
        ctx.assertTrue(false, "no Mainframe at " + MAINFRAME);
        return null;
    }

    @Nullable
    private static NetworkUuid network(final ClientTestContext ctx, final ServerLevel level) {
        return mainframe(ctx, level).networkUuid();
    }

    private static NodeUuid computerNode(final ClientTestContext ctx, final ServerLevel level) {
        if (level.getBlockEntity(ctx.origin().offset(COMPUTER)) instanceof CraftingComputerBlockEntity computer) {
            return computer.nodeUuid();
        }
        ctx.assertTrue(false, "no computer at " + COMPUTER);
        return null;
    }

    private static ServerRackBlockEntity rackAt(final ClientTestContext ctx, final ServerLevel level,
                                                final BlockPos at) {
        if (level.getBlockEntity(ctx.origin().offset(at)) instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        ctx.assertTrue(false, "no rack at " + at);
        return null;
    }

    private static Item itemOf(final String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    /**
     * One AI Rack of the datacenter.
     *
     * @param at        where it stands
     * @param facing    where its front faces; its back meets the cable
     * @param rack      the rack's block
     * @param server    the AI Server item it seats
     * @param servers   how many
     * @param card      the graphics card each carries
     * @param cards     how many of it
     * @param framework the AI framework each runs
     * @param units     the units seated after the servers, in order
     * @param water     whether its top is given cold water
     */
    private record RackPlan(BlockPos at, Direction facing, Block rack, Item server, int servers, Item card,
                            int cards, ResourceLocation framework, List<Item> units, boolean water) {
    }
}
