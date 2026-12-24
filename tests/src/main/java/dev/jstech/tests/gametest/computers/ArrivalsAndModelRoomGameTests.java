/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaBoards;
import dev.jstech.computers.ExaGraphics;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.ContextWindow;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.ModelRoom;
import dev.jstech.computers.ai.SpokenWindow;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.hardware.BuildValidation;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.neural.AiSettings;
import dev.jstech.computers.neural.InferOperation;
import dev.jstech.computers.neural.IqlAiRunner;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralTexts;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.neural.PretrainedModelFunction;
import dev.jstech.computers.neural.SampleOperation;
import dev.jstech.computers.operation.InTransit;
import dev.jstech.computers.operation.NetworkInsertOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.iql.IqlAiStatement;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.souk.SoukDelivery;
import dev.jstech.computers.souk.SoukItems;
import dev.jstech.computers.souk.SoukNbt;
import dev.jstech.computers.souk.SoukService;
import dev.jstech.computers.souk.SoukSite;
import dev.jstech.computers.souk.SoukState;
import dev.jstech.computers.souk.SoukTicks;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.WanFixtures.FAR_PORT;
import static dev.jstech.tests.testkit.computers.WanFixtures.farGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.farMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.farRack;
import static dev.jstech.tests.testkit.computers.WanFixtures.line;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearRack;

/**
 * What counts only once it is where it was going, and what fits where it is loaded. Of OpenSouk
 * (computers/docs/design/teracoin.md): an order cut short while the buyer's network writes it, or whose Mainframe
 * leaves meanwhile, paid for once and when all of it is there; and the items of a listing taken down or an order
 * refunded, sent home until they are there. Of the network's AI (computers/docs/design/ai.md): the items a SAMPLE could
 * not give back, owed until there is room; a stock that never was, which teaches nothing; and the models found in the
 * world, with a window the hardware of their era holds, and loaded with a shorter one where that does not fit.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ArrivalsAndModelRoomGameTests {

    private static final String WAN = "wan";
    private static final String ARENA = "empty";
    private static final StorageKey COBBLE = StorageKey.of(Items.COBBLESTONE);
    private static final int STACK = 64;
    /* What the buyer's network has written of a stack when its order is cancelled. */
    private static final int WRITTEN = 16;
    private static final int SETTLE = 10;
    /* Ticks enough for a disk to have answered a write that was held. */
    private static final int ANSWERED = 40;
    private static final BlockPos RACK = new BlockPos(3, 2, 2);
    private static final String LOST = "datasets/lost.ds";
    /* A Transformer whose whole window takes 1.7 TB, more than eight K40s and their server hold. */
    private static final long VAST = 900_000_000L;
    private static final long GOLD_TOKENS = 600_000L;
    private static final long STONE_TOKENS = 3_000L;
    private static final int DRAWS = 48;
    private static final long MB = 1L << 20;

    private ArrivalsAndModelRoomGameTests() {
    }

    // OpenSouk

    /**
     * An order cancelled while the buyer's network writes it counts what that network had put away: the rest alone goes
     * the next time, and its seller is owed once, when all of it is there.
     */
    @GameTest(template = WAN, timeoutTicks = 600)
    public static void soukOrder_cancelledPartWay_countsWhatArrivedAndSendsTheRest(final GameTestHelper helper) {
        final Shop shop = Shop.build(helper);
        final AtomicReference<SoukSite.Order> order = new AtomicReference<>();
        final AtomicReference<NetworkInsertOperation> write = new AtomicReference<>();
        final long[] arrived = new long[1];
        helper.startSequence()
                .thenWaitUntil(shop::assertFederated)
                .thenExecute(shop::stockNear)
                .thenWaitUntil(() -> shop.assertStock(STACK, 0))
                .thenExecute(() -> order.set(shop.orderToFar()))
                .thenWaitUntil(() -> write.set(shop.heldWrite()))
                .thenExecuteAfter(ANSWERED, () -> {
                    write.get().pause(false);
                    write.get().tick(WRITTEN);
                    arrived[0] = write.get().writtenTotal();
                    helper.assertTrue(arrived[0] > 0L && arrived[0] < STACK, "part of it is written: " + arrived[0]);
                    final FederatedOperation send = shop.send();
                    helper.assertTrue(shop.near().cancelOperation(send.operationId()), "the send is cancelled");
                    helper.assertValueEqual(send.moved(), arrived[0], "and counts what had arrived");
                    SoukTicks.second(shop.server(), false);
                    helper.assertValueEqual((long) order.get().sent(), arrived[0], "so does the order");
                    helper.assertValueEqual(order.get().state(), SoukSite.OrderState.PAID, "which is not delivered");
                    helper.assertTrue(shop.state().owed().isEmpty(), "and nobody is owed for part of it");
                })
                .thenWaitUntil(() -> shop.assertStock(STACK - arrived[0], arrived[0]))
                .thenExecute(() -> helper.assertTrue(shop.toBuyer(order.get()), "the rest leaves"))
                .thenWaitUntil(() -> shop.assertDelivered(order.get()))
                .thenWaitUntil(() -> shop.assertPaidOnce(order.get()))
                .thenSucceed();
    }

    /**
     * An order whose Mainframe leaves while the buyer's network writes it, as when the world closes, is sent no second
     * time: that write goes on by itself, a save written meanwhile already counts it, and it is paid for once it ends.
     */
    @GameTest(template = WAN, timeoutTicks = 600)
    public static void soukOrder_whoseMainframeLeavesMidWrite_isNeitherSentNorPaidTwice(final GameTestHelper helper) {
        final Shop shop = Shop.build(helper);
        final AtomicReference<SoukSite.Order> order = new AtomicReference<>();
        final AtomicReference<NetworkInsertOperation> write = new AtomicReference<>();
        helper.startSequence()
                .thenWaitUntil(shop::assertFederated)
                .thenExecute(shop::stockNear)
                .thenWaitUntil(() -> shop.assertStock(STACK, 0))
                .thenExecute(() -> order.set(shop.orderToFar()))
                .thenWaitUntil(() -> write.set(shop.heldWrite()))
                .thenExecute(() -> {
                    final FederatedOperation send = shop.send();
                    helper.assertTrue(send.handOver().isEmpty(), "nothing is left in the hands of the near Mainframe");
                    helper.assertFalse(send.isOver(), "the far network still writes what it was sent");
                    SoukTicks.second(shop.server(), false);
                    helper.assertValueEqual(order.get().state(), SoukSite.OrderState.PAID, "so it is not delivered");
                    helper.assertTrue(shop.toBuyer(order.get()), "it is still on its way");
                    helper.assertValueEqual(shop.saved().order(order.get().id()).sent(), STACK,
                            "a world read again from a save written now has it all there");
                    write.get().pause(false);
                })
                .thenWaitUntil(() -> shop.assertDelivered(order.get()))
                .thenWaitUntil(() -> shop.assertPaidOnce(order.get()))
                .thenSucceed();
    }

    /** The items of a listing taken down go home once its seller's network has room, not forgotten till then. */
    @GameTest(template = WAN, timeoutTicks = 600)
    public static void soukListing_takenDown_isSentHomeUntilItIsThere(final GameTestHelper helper) {
        final Shop shop = Shop.build(helper);
        final AtomicReference<SoukSite.Listing> listing = new AtomicReference<>();
        helper.startSequence()
                .thenWaitUntil(shop::assertFederated)
                .thenExecute(() -> {
                    shop.stockNear();
                    shop.fillFar();
                })
                .thenWaitUntil(() -> shop.assertStock(STACK, 0))
                .thenWaitUntil(() -> shop.assertFarRoom(0))
                .thenExecute(() -> {
                    listing.set(shop.listingFromFar());
                    shop.state().close(listing.get().id(), "Steve");
                    SoukDelivery.takenDown(helper.getLevel(), shop.site(), listing.get());
                })
                .thenWaitUntil(shop::assertNothingSent)
                .thenExecute(() -> {
                    SoukTicks.second(shop.server(), false);
                    helper.assertValueEqual(listing.get().goingHome(), STACK, "a full network took none of them");
                    helper.assertValueEqual(shop.state().heldOf(listing.get().item()), (long) STACK,
                            "and nobody else may sell them");
                    shop.makeFarRoom(STACK);
                })
                .thenWaitUntil(() -> shop.assertFarRoom(STACK))
                .thenExecute(() -> SoukDelivery.home(helper.getLevel(), shop.site(), shop.state(), listing.get()))
                .thenWaitUntil(() -> {
                    SoukTicks.second(shop.server(), false);
                    helper.assertValueEqual(listing.get().goingHome(), 0, "with room they are home");
                })
                .thenWaitUntil(() -> shop.assertStock(0, STACK))
                .thenSucceed();
    }

    /** A refunded order's items go back to their seller as there is room, the rest asked again until all are there. */
    @GameTest(template = WAN, timeoutTicks = 900)
    public static void soukOrder_refunded_isSentBackUntilAllOfItIsHome(final GameTestHelper helper) {
        final Shop shop = Shop.build(helper);
        final AtomicReference<SoukSite.Order> order = new AtomicReference<>();
        helper.startSequence()
                .thenWaitUntil(shop::assertFederated)
                .thenExecute(() -> {
                    shop.stockNear();
                    shop.fillFar();
                    shop.makeFarRoom(STACK / 2);
                })
                .thenWaitUntil(() -> shop.assertStock(STACK, 0))
                .thenWaitUntil(() -> shop.assertFarRoom(STACK / 2))
                .thenExecute(() -> {
                    final SoukSite.Listing listing = shop.listingFromFar();
                    order.set(shop.state().buy(listing.id(), "Alex", SoukDelivery.TO_TERMINAL + "counter",
                            "trc1qalex", helper.getLevel().getGameTime(), 0L));
                    shop.state().atTerminal(order.get().id(), "counter");
                    shop.state().dispute(order.get().id(), "Alex", "never came");
                    shop.state().decide(order.get().id(), false);
                    SoukDelivery.toSeller(helper.getLevel(), shop.site(), shop.state(), order.get());
                })
                .thenWaitUntil(() -> {
                    SoukTicks.second(shop.server(), false);
                    helper.assertValueEqual(order.get().sent(), STACK / 2, "half of it found room");
                })
                .thenExecute(() -> {
                    helper.assertTrue(order.get().goesBack(), "the other half is still the seller's to have");
                    shop.makeFarRoom(STACK / 2);
                })
                .thenWaitUntil(() -> shop.assertFarRoom(STACK / 2))
                .thenExecute(() -> SoukDelivery.toSeller(helper.getLevel(), shop.site(), shop.state(), order.get()))
                .thenWaitUntil(() -> {
                    SoukTicks.second(shop.server(), false);
                    helper.assertFalse(order.get().goesBack(), "and goes once it has room too");
                })
                .thenWaitUntil(() -> shop.assertStock(0, STACK))
                .thenSucceed();
    }

    // SAMPLE

    /**
     * A SAMPLE that cannot write its dataset, the room its items left taken meanwhile, gives back what fits and has the
     * network owed the rest: the world's save keeps it, and it is in storage as soon as there is room.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void sample_owesWhatFindsNoRoomToGoBack(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> rack(helper).getServerStorage(0).insert(Items.COBBLESTONE, STACK))
                .thenWaitUntil(() -> helper.assertValueEqual(stored(helper, mainframe), (long) STACK, "it is stored"))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = mainframe.networkUuid();
                    final SampleOperation sample = SampleOperation.items(level, network, COBBLE, STACK, null, "",
                            NodeUuid.random(), LOST, "IQL");
                    sample.tick(STACK - 1L);
                    helper.assertValueEqual(sample.inHand().get(network).get(COBBLE), sample.sampled(),
                            "a save written now has all it read");
                    fill(rack(helper));
                    rack(helper).getServerStorage(0).extract(Items.STONE, WRITTEN);
                    for (int tick = 0; tick < STACK && !sample.isDone(); tick++) {
                        sample.tick(STACK);
                    }
                    final long back = stored(helper, mainframe);
                    helper.assertValueEqual(sample.toRecord().status(), OperationRecord.STATUS_FAILED,
                            "its dataset cannot be written");
                    helper.assertTrue(sample.toRecord().cause().key().equals(NeuralTexts.NOT_WRITTEN_SOME_WAIT.key()),
                            "and it says some of it waits; said " + sample.toRecord().cause());
                    helper.assertTrue(back > 0L && back < STACK, "part of it found room: " + back);
                    helper.assertValueEqual(back + owed(level.getServer(), network), (long) STACK,
                            "and the network is owed the rest");
                    helper.assertValueEqual(back + owedAfterReload(level.getServer(), network), (long) STACK,
                            "in a world read again too");
                    rack(helper).getServerStorage(0).extract(Items.STONE, Long.MAX_VALUE / 4);
                })
                .thenWaitUntil(() -> helper.assertValueEqual(stored(helper, mainframe), (long) STACK,
                        "with room, all of it is back"))
                .thenExecute(() -> helper.assertValueEqual(owed(helper.getLevel().getServer(),
                        mainframe.networkUuid()), 0L, "and nothing is owed any more"))
                .thenSucceed();
    }

    /** The stock of an item the network never held is no history: a SAMPLE of it writes no dataset, and says so. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void sampleStock_ofAnItemNeverHeldIsRefused(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final SampleOperation none = stock(helper, mainframe, 0L);
                    helper.assertTrue(none.isDone() && none.toRecord().status() == OperationRecord.STATUS_FAILED
                            && none.toRecord().cause().key().equals(NeuralTexts.NOTHING_TO_SAMPLE.key()),
                            "there is nothing to sample; said " + none.toRecord().cause());
                    final SampleOperation some = stock(helper, mainframe, 5L);
                    helper.assertValueEqual(some.toRecord().status(), OperationRecord.STATUS_COMPLETED,
                            "a stock there is teaches how it goes");
                })
                .thenSucceed();
    }

    // Models

    /**
     * A model whose whole window no machine of the network holds loads all the same, with the window the dearest item
     * it makes that does fit takes; a LOAD may ask for another, and is refused one that does not fit.
     */
    @GameTest(template = ARENA, timeoutTicks = 2400)
    public static void load_takesAWindowThatFits(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = AiFixtures.build(TestWorldBuilder.forGameTest(helper),
                ComputingModule.AI_RACK.get(), ComputingModule.AI_SERVER.get(), 1,
                HardwareItems.GPU_TESSERA_K40.get(), 8, Programs.TENSORSTREAM,
                List.of(ComputingModule.AI_POWER_SHELF.get()));
        final ModelFile vast = new ModelFile(UUID.randomUUID(), "vast", "item:minecraft:gold_ingot", "#d6f2f2",
                Architecture.TRANSFORMER, VAST, Architecture.TRANSFORMER.largestWindow(),
                List.of(knows("minecraft:cobblestone"), knows("minecraft:gold_ingot"),
                        knows("minecraft:netherite_ingot")), 3_072L, 0L, "", ModelFile.WRITTEN, List.of());
        final AtomicReference<NodeUuid> machine = new AtomicReference<>();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(AiFixtures.aiServersUp(helper.getLevel(),
                        net.mainframe().networkUuid()) >= 1, "the AI Server is up"))
                .thenExecute(() -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = net.mainframe().networkUuid();
                    final NodeUuid via = net.cc().nodeUuid();
                    helper.assertTrue(NeuralFiles.write(level, network, via, "models/vast.mdl", vast.write()),
                            "the model is on a disk");
                    NeuralState.of(level.getServer()).seeModel(network, via, "models/vast.mdl", vast);
                    final ServerRackBlockEntity rack = (ServerRackBlockEntity) helper.getBlockEntity(AiFixtures.RACK);
                    final int row = AiFixtures.serverRows(rack).getFirst();
                    machine.set(rack.unitHost(row).nodeUuid());
                    final String on = AiFixtures.machineAt(level, network, rack, row);
                    final NeuralWork.Outcome fitted = NeuralWork.load(net.mainframe(), "vast", on, "IQL");
                    helper.assertTrue(fitted.ok() && fitted.said().english().contains("a window of " + GOLD_TOKENS),
                            "it loads with what gold takes; said " + fitted.said().english());
                    fitted.operation().cancel();
                    helper.assertFalse(load(net, on, " WINDOW 30000000").ok(), "netherite's does not fit there");
                    final NeuralWork.Outcome asked = load(net, on, " WINDOW " + STONE_TOKENS);
                    helper.assertTrue(asked.ok(), "a shorter one is taken as asked; said " + asked.said().english());
                })
                .thenWaitUntil(() -> helper.assertTrue(!NeuralState.of(helper.getLevel().getServer())
                        .loaded(machine.get()).isEmpty(), "the model is loaded"))
                .thenExecute(() -> {
                    final NeuralState.Loaded loaded = NeuralState.of(helper.getLevel().getServer())
                            .loaded(machine.get()).getFirst();
                    helper.assertValueEqual(loaded.model().window(), STONE_TOKENS, "with that window");
                    helper.assertTrue(InferOperation.refusal(loaded, "minecraft:cobblestone", STONE_TOKENS) == null,
                            "it makes what fits in it");
                    helper.assertTrue(InferOperation.refusal(loaded, "minecraft:gold_ingot", GOLD_TOKENS) != null,
                            "and nothing that does not");
                })
                .thenSucceed();
    }

    /**
     * Every model the world hands out loads whole on a full AI Rack of its era, and what it knows fits in its window:
     * the largest, from a Hyperscale Datacenter's vault, and the ones on sticks.
     */
    @GameTest(template = ARENA)
    public static void foundModels_fitTheHardwareOfTheirEra(final GameTestHelper helper) {
        final Map<Era, Long> vaults = Map.of(HardwareEra.STANDARD, 20_000_000_000L, HardwareEra.ADVANCED,
                200_000_000_000L, HardwareEra.EXA, 2_000_000_000_000L);
        vaults.forEach((era, parameters) -> {
            assertFit(helper, era, PretrainedModelFunction.large(era, 0.98F, parameters));
            assertFit(helper, era, PretrainedModelFunction.builder(era));
        });
        helper.succeed();
    }

    /**
     * The room a found model's window is worked out for is one the era's own hardware gives: an AI Server of each era
     * runs with eight of its largest compute cards on the baseboard, and three of them hold as much.
     */
    @GameTest(template = ARENA)
    public static void modelRoom_isWhatThreeAiServersOfTheEraHold(final GameTestHelper helper) {
        assertRoom(helper, HardwareEra.STANDARD, ComputingModule.AI_SERVER.get(),
                ComputingModule.MOTHERBOARD_EEB_S_2011.get(), HardwareItems.GPU_TESSERA_K40.get());
        assertRoom(helper, HardwareEra.ADVANCED, ComputingModule.ADVANCED_AI_SERVER.get(),
                HardwareItems.MOTHERBOARD_EEB_A_SP5.get(), HardwareItems.GPU_TESSERA_B300.get());
        assertRoom(helper, HardwareEra.EXA, ComputingModule.EXA_AI_SERVER.get(),
                ExaBoards.MOTHERBOARD_EEB_EXA_DUAL_SP9.get(), ExaGraphics.GPU_TESSERA_BN200.get());
        helper.succeed();
    }

    /* An AI Server on {@code board} with its baseboard full of {@code card}, fed by its rack's Power Shelf. */
    private static void assertRoom(final GameTestHelper helper, final Era era, final Item machine, final Item board,
                                   final Item card) {
        final ItemStack server = new ItemStack(machine);
        final NonNullList<ItemStack> parts = NonNullList.withSize(ServerHardwareHandler.SLOTS, ItemStack.EMPTY);
        parts.set(ServerHardwareHandler.MOBO, new ItemStack(board));
        parts.set(ServerHardwareHandler.CPU_START, new ItemStack(EraParts.cpuFor(board)));
        parts.set(ServerHardwareHandler.RAM_START, new ItemStack(EraParts.ramFor(board)));
        parts.set(ServerHardwareHandler.PSU, new ItemStack(EraParts.psuFor(era)));
        for (final int seat : ServerHardwareHandler.cardSlots(ServerItem.chassisOf(server))) {
            parts.set(seat, new ItemStack(card));
        }
        server.set(ComputingComponents.SERVER_HARDWARE.get(), ItemContainerContents.fromItems(parts));
        final ComputerBuild build = ServerItem.build(server);
        helper.assertTrue(build != null, "the AI Server of the " + era.path() + " is built");
        final BuildValidation runs = build.withSupply(RackUnitItem.SHELF_SUPPLY).validate();
        helper.assertTrue(runs.valid(), "it runs with eight of them; said " + runs.problems());
        helper.assertValueEqual(3L * build.effectiveVramMb() * MB, ModelRoom.of(era), "what three of the "
                + era.path() + " hold");
    }

    private static void assertFit(final GameTestHelper helper, final Era era, final LootItemFunction.Builder found) {
        final LootTable table = LootTable.lootTable().withPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(ComputingModule.USB_FLASH_DRIVE_64G.get()).apply(found))).build();
        final LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .create(LootContextParamSets.CHEST);
        for (int draw = 0; draw < DRAWS; draw++) {
            final ModelFile model = ModelFile.read(table.getRandomItems(params).getFirst()
                    .get(ComputingComponents.CARRIED_MODEL.get()));
            helper.assertTrue(model != null && !model.known().isEmpty(), "every draw carries a model");
            final String what = model.architecture().serializedName() + " of the " + era.path();
            helper.assertTrue(SpokenWindow.bytes(model, model.window()) <= ModelRoom.of(era), what
                    + " asks for more than its era holds with a window of " + model.window());
            for (final ModelFile.Known known : model.known()) {
                helper.assertTrue(ContextWindow.fits(AiSettings.list().tokens(known.item()), model.window()), what
                        + " knows " + known.item() + ", which its window of " + model.window() + " cannot make");
            }
        }
    }

    private static NeuralWork.Outcome load(final TestWorldBuilder.CraftingNetwork net, final String on,
                                           final String clause) {
        return IqlAiRunner.run(net.mainframe(), IqlAiStatement.parse("LOAD MODEL 'vast' ON '" + on + "'" + clause),
                net.cc().nodeUuid(), "IQL");
    }

    private static ModelFile.Known knows(final String item) {
        return new ModelFile.Known(item, 9_000, 1_024L, ModelFile.Use.GENERATES);
    }

    /* A SAMPLE STOCK OF diamonds the network holds {@code now} of and nothing ever changed, run to its end. */
    private static SampleOperation stock(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                         final long now) {
        final SampleOperation sample = SampleOperation.stock(helper.getLevel(), mainframe.networkUuid(),
                StorageKey.of(Items.DIAMOND), () -> now, List::of, mainframe.nodeUuid(), "datasets/diamond.ds", "IQL");
        sample.tick(1L);
        return sample;
    }

    private static long stored(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return NetworkStorage.of(helper.getLevel(), mainframe.networkUuid()).count(Items.COBBLESTONE);
    }

    private static long owed(final MinecraftServer server, final NetworkUuid network) {
        return InTransit.of(server).owedTo(network).getOrDefault(COBBLE, 0L);
    }

    /* What the network is owed in a world read back from a save written now. */
    private static long owedAfterReload(final MinecraftServer server, final NetworkUuid network) {
        final HolderLookup.Provider registries = server.registryAccess();
        return InTransit.factory().deserializer().apply(InTransit.of(server).save(new CompoundTag(), registries),
                registries).owedTo(network).getOrDefault(COBBLE, 0L);
    }

    /* Fills a rack's first server with stone until it takes no more: a network with no room. */
    private static void fill(final ServerRackBlockEntity rack) {
        for (int i = 0; i < 10_000 && rack.getServerStorage(0).insert(Items.STONE, 1_000_000) > 0; i++) {
            // keeps writing until the server is full
        }
    }

    private static ServerRackBlockEntity rack(final GameTestHelper helper) {
        if (helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        throw new IllegalStateException("no rack at " + RACK);
    }

    /* A running Mainframe, a cable and a rack with one server running Debian, the rack behind the cable. */
    private static MainframeBlockEntity storageNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe =
                TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        TestWorldBuilder.forGameTest(helper).placeSeededRack(RACK, Direction.EAST)
                .unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
        return mainframe;
    }

    /**
     * An OpenSouk site on the near place's network, federated with the far place's, which lets it send: Steve sells
     * and Alex buys, neither with TRC of the chain, which only the site's own books are asked about here.
     */
    private record Shop(GameTestHelper helper, MainframeBlockEntity near, ServerRackBlockEntity nearStore,
                        MainframeBlockEntity far, ServerRackBlockEntity farStore, SoukSite state) {

        static Shop build(final GameTestHelper helper) {
            final MainframeBlockEntity near = nearMainframe(helper);
            nearGateway(helper);
            final ServerRackBlockEntity nearStore = nearRack(helper);
            final MainframeBlockEntity far = farMainframe(helper);
            final WanGatewayBlockEntity gateway = farGateway(helper);
            gateway.setPortSettings(FAR_PORT, gateway.portSettings(FAR_PORT).with(WanRight.SEND, true));
            final ServerRackBlockEntity farStore = farRack(helper);
            line(helper);
            final SoukSite state = SoukState.of(helper.getLevel().getServer()).site(UUID.randomUUID().toString());
            state.join("Steve", "hash", "trc1qsteve", 0L);
            state.join("Alex", "hash", "trc1qalex", 0L);
            return new Shop(helper, near, nearStore, far, farStore, state);
        }

        MinecraftServer server() {
            return helper.getLevel().getServer();
        }

        SoukService.Site site() {
            return new SoukService.Site(helper.getLevel(), null, 0, state.id(), near.networkUuid(), null);
        }

        /* The site as a world read from a save written now has it. */
        SoukSite saved() {
            return SoukNbt.load(SoukNbt.save(state));
        }

        void stockNear() {
            nearStore.getServerStorage(0).insert(Items.COBBLESTONE, STACK);
        }

        void fillFar() {
            fill(farStore);
        }

        void makeFarRoom(final int items) {
            farStore.getServerStorage(0).extract(Items.STONE, items);
        }

        /* A stack of the near network's cobblestone, put up by Steve from the far one. */
        SoukSite.Listing listingFromFar() {
            return state.list("Steve", SoukSite.Kind.ITEM, "Cobblestone", "", 5L, new SoukSite.Goods(
                    SoukItems.encode(COBBLE, helper.getLevel().registryAccess()), STACK, "", "", 0), 0L,
                    new SoukSite.Origin(far.networkUuid().asString(), "far"));
        }

        /* The same stack bought by Alex for the far network, and on its way there. */
        SoukSite.Order orderToFar() {
            final SoukSite.Listing listing = state.list("Steve", SoukSite.Kind.ITEM, "Cobblestone", "", 5L,
                    SoukItems.encode(COBBLE, helper.getLevel().registryAccess()), STACK, "", "", 0, 0L);
            final SoukSite.Order order = state.buy(listing.id(), "Alex", SoukDelivery.TO_NETWORK
                    + far.networkUuid().asString(), "trc1qalex", helper.getLevel().getGameTime(), 0L);
            helper.assertTrue(toBuyer(order), "the items leave");
            return order;
        }

        boolean toBuyer(final SoukSite.Order order) {
            return SoukDelivery.toBuyer(helper.getLevel(), site(), state, order);
        }

        /* The far network's write of what it was sent, held as soon as it is seen, before its disk has answered. */
        NetworkInsertOperation heldWrite() {
            final NetworkInsertOperation write = far.liveOperations().stream()
                    .filter(NetworkInsertOperation.class::isInstance).map(NetworkInsertOperation.class::cast)
                    .findFirst().orElse(null);
            helper.assertTrue(write != null && !write.isDone(), "the far network writes what it was sent");
            write.pause(true);
            return write;
        }

        /* The send under way on the near Mainframe. */
        FederatedOperation send() {
            return near.liveOperations().stream().filter(FederatedOperation.class::isInstance)
                    .map(FederatedOperation.class::cast).findFirst().orElseThrow();
        }

        void assertFederated() {
            helper.assertTrue(near.networkUuid() != null && far.networkUuid() != null && WanFederation.of(
                    helper.getLevel()).path(near.networkUuid(), far.networkUuid(), helper.getLevel().getGameTime())
                    .isPresent(), "federated");
        }

        void assertStock(final long here, final long there) {
            helper.assertTrue(near.networkIndex().available(COBBLE) == here
                    && far.networkIndex().available(COBBLE) == there, here + " here and " + there + " there; got "
                    + near.networkIndex().available(COBBLE) + " and " + far.networkIndex().available(COBBLE));
        }

        void assertFarRoom(final long items) {
            helper.assertValueEqual(FederatedOperation.roomFor(helper.getLevel(), far, COBBLE), items,
                    "the room the far network has");
        }

        void assertNothingSent() {
            helper.assertTrue(near.liveOperations().stream().noneMatch(FederatedOperation.class::isInstance),
                    "the send is over");
        }

        void assertDelivered(final SoukSite.Order order) {
            SoukTicks.second(server(), false);
            helper.assertValueEqual(order.state(), SoukSite.OrderState.DELIVERED, "all of it is there");
        }

        void assertPaidOnce(final SoukSite.Order order) {
            helper.assertValueEqual(state.owed().stream().filter(one -> one.order() == order.id()).count(), 1L,
                    "its seller is owed once");
            assertStock(0, STACK);
        }
    }
}
