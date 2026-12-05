/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import appeng.api.config.Actionable;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.crafting.CalculationStrategy;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingSimulationRequester;
import appeng.api.networking.crafting.ICraftingSubmitResult;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import com.refinedmods.refinedstorage.api.autocrafting.Ingredient;
import com.refinedmods.refinedstorage.api.autocrafting.Pattern;
import com.refinedmods.refinedstorage.api.autocrafting.PatternLayout;
import com.refinedmods.refinedstorage.api.autocrafting.calculation.CancellationToken;
import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.autocrafting.AutocraftingNetworkComponent;
import com.refinedmods.refinedstorage.api.network.impl.node.patternprovider.PatternProviderNetworkNode;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.common.api.support.network.NetworkNodeContainerProvider;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.refinedmods.refinedstorage.neoforge.api.RefinedStorageNeoForgeApi;
import dev.jstech.computers.crafting.PendingCraftOperation;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.NetworkBridgeBlock;
import dev.jstech.computers.integration.NetworkBridgeBlockEntity;
import dev.jstech.computers.integration.NetworkBridgeTexts;
import dev.jstech.computers.integration.ae2.Ae2Computers;
import dev.jstech.computers.integration.refined.RefinedComputers;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.CraftingFixtures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Crafts across the ME and Refined Computational Interfaces (computers/docs/AE2_AND_REFINED_STORAGE.md): AE2 and
 * Refined Storage have our network make what its patterns make, out of what it holds, and an order of ours that falls
 * short has the other mod make what it lacks, from what that mod holds. Our side is the crafting network the
 * autocrafting tests share, its Ethernet line ending where the interface stands; the other mods' classes are reached
 * only from the nested classes, which load only with their mod.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NetworkBridgeCraftGameTests {

    private static final String ARENA = "empty";
    /* The interface south of our network's Ethernet line, facing south; the other mod's blocks around its drive. */
    private static final BlockPos BRIDGE = new BlockPos(4, 2, 3);
    private static final BlockPos DRIVE = BRIDGE.south();
    private static final BlockPos POWER = DRIVE.south();
    private static final BlockPos CPU = DRIVE.above();
    private static final BlockPos MAKER = DRIVE.west();
    private static final BlockPos ASSEMBLER = MAKER.west();
    private static final int SETTLE = 10;
    private static final int BOOT = 40;
    /* Past the first look each interface takes at what the networks make, which it takes again every 100 ticks. */
    private static final int OFFERED = 160;
    private static final int PLANKS = 8;
    private static final int STICKS = 4;

    private NetworkBridgeCraftGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void meInterface_ae2HasOurNetworkMakeWhatItAsksFor(final GameTestHelper helper) {
        if (!Ae2Computers.on()) {
            helper.succeed();
            return;
        }
        final CraftingFixtures.Network net = ours(helper, IntegrationBlocks.ME_INTERFACE.get());
        WithAe2.build(helper);
        final AtomicReference<Future<ICraftingPlan>> planned = new AtomicReference<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.OAK_LOG, 2);
                    net.cc().loadPattern(CraftingFixtures.planksPattern(4));
                })
                .thenExecuteAfter(OFFERED, () -> planned.set(WithAe2.plan(helper, Items.OAK_PLANKS, PLANKS)))
                .thenWaitUntil(() -> helper.assertTrue(planned.get().isDone(), "AE2 plans the planks"))
                .thenExecute(() -> WithAe2.submit(helper, planned.get()))
                .thenWaitUntil(() -> helper.assertTrue(theirs(helper, net, Items.OAK_PLANKS) >= PLANKS,
                        "AE2 gets the planks our network made, kept in its cells: "
                                + theirs(helper, net, Items.OAK_PLANKS)))
                .thenExecute(() -> helper.assertTrue(net.storage(helper).count(Items.OAK_LOG) == 0,
                        "made of our logs"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void meInterface_ourCraftHasAe2MakeWhatItLacks(final GameTestHelper helper) {
        if (!Ae2Computers.on()) {
            helper.succeed();
            return;
        }
        final CraftingFixtures.Network net = ours(helper, IntegrationBlocks.ME_INTERFACE.get());
        WithAe2.build(helper);
        WithAe2.planksMaker(helper);
        final AtomicReference<INetworkOperation> craft = new AtomicReference<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> net.cc().loadPattern(CraftingFixtures.sticksPattern()))
                .thenExecuteAfter(BOOT, () -> WithAe2.put(helper, Items.OAK_LOG, 1))
                .thenExecuteAfter(OFFERED, () -> craft.set(sticks(net)))
                .thenWaitUntil(() -> helper.assertTrue(settled(craft.get()), "our order of sticks settles"))
                .thenExecute(() -> made(helper, net, craft.get(), "AE2"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void refinedInterface_refinedHasOurNetworkMakeWhatItAsksFor(final GameTestHelper helper) {
        if (!RefinedComputers.on()) {
            helper.succeed();
            return;
        }
        final CraftingFixtures.Network net = ours(helper, IntegrationBlocks.REFINED_INTERFACE.get());
        WithRefined.build(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.OAK_LOG, 2);
                    net.cc().loadPattern(CraftingFixtures.planksPattern(4));
                })
                .thenExecuteAfter(OFFERED, () -> helper.assertTrue(WithRefined.ensure(helper, Items.OAK_PLANKS,
                        PLANKS), "Refined Storage starts a task for the planks"))
                .thenWaitUntil(() -> helper.assertTrue(theirs(helper, net, Items.OAK_PLANKS) >= PLANKS,
                        "Refined Storage gets the planks our network made, kept on its disks: "
                                + theirs(helper, net, Items.OAK_PLANKS)))
                .thenExecute(() -> helper.assertTrue(net.storage(helper).count(Items.OAK_LOG) == 0,
                        "made of our logs"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void refinedInterface_ourCraftHasRefinedMakeWhatItLacks(final GameTestHelper helper) {
        if (!RefinedComputers.on()) {
            helper.succeed();
            return;
        }
        final CraftingFixtures.Network net = ours(helper, IntegrationBlocks.REFINED_INTERFACE.get());
        WithRefined.build(helper);
        helper.setBlock(MAKER, block("refinedstorage:autocrafter"));
        final AtomicReference<INetworkOperation> craft = new AtomicReference<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> net.cc().loadPattern(CraftingFixtures.sticksPattern()))
                .thenExecuteAfter(BOOT, () -> {
                    WithRefined.put(helper, Items.OAK_LOG, 1);
                    WithRefined.teachPlanks(helper);
                })
                .thenExecuteAfter(OFFERED, () -> craft.set(sticks(net)))
                .thenWaitUntil(() -> helper.assertTrue(settled(craft.get()), "our order of sticks settles"))
                .thenExecute(() -> made(helper, net, craft.get(), "Refined Storage"))
                .thenSucceed();
    }

    /*
     * Refined Storage with no disk of its own: the planks it makes for our order have nowhere to go, ours keeping
     * nothing it waits for, so the order gives up on its task after a while and says why, rather than wait for ever.
     */
    @GameTest(template = ARENA, timeoutTicks = 1600)
    public static void refinedInterface_ourCraftGivesUpWhereRefinedHasNoRoomOfItsOwn(final GameTestHelper helper) {
        if (!RefinedComputers.on()) {
            helper.succeed();
            return;
        }
        final CraftingFixtures.Network net = ours(helper, IntegrationBlocks.REFINED_INTERFACE.get());
        WithRefined.buildWithoutDisks(helper);
        helper.setBlock(MAKER, block("refinedstorage:autocrafter"));
        final AtomicReference<INetworkOperation> craft = new AtomicReference<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> net.cc().loadPattern(CraftingFixtures.sticksPattern()))
                .thenExecuteAfter(BOOT, () -> {
                    WithRefined.put(helper, Items.OAK_LOG, 1);
                    WithRefined.teachPlanks(helper);
                })
                .thenExecuteAfter(OFFERED, () -> craft.set(sticks(net)))
                .thenWaitUntil(() -> helper.assertTrue(settled(craft.get()), "our order of sticks settles"))
                .thenExecute(() -> {
                    final OperationRecord record = PendingCraftOperation.following(craft.get()).toRecord();
                    helper.assertTrue(record.status() == OperationRecord.STATUS_FAILED,
                            "it fails: " + record.status());
                    helper.assertTrue(record.cause().key().equals(NetworkBridgeTexts.REFINED_NO_ROOM.key()),
                            "and says Refined Storage had no room of its own: " + record.cause());
                })
                .thenSucceed();
    }

    /* Our crafting network, with the interface against the end of its Ethernet line, facing south. */
    private static CraftingFixtures.Network ours(final GameTestHelper helper, final Block bridge) {
        final CraftingFixtures.Network net = CraftingFixtures.buildCraftingNetwork(helper);
        helper.setBlock(BRIDGE, bridge.defaultBlockState().setValue(NetworkBridgeBlock.FACING, Direction.SOUTH));
        return net;
    }

    /* An order of sticks on our network, which holds no planks and makes none. */
    private static INetworkOperation sticks(final CraftingFixtures.Network net) {
        return net.mainframe().networkOperations().craft(CraftRequest.of(StorageKey.of(Items.STICK), STICKS, false,
                "test", null));
    }

    /*
     * Whether an order is over: the craft its request became once planned, which makes the sticks, is done; or the
     * request itself failed before it became one.
     */
    private static boolean settled(final INetworkOperation asked) {
        if (asked == null) {
            return false;
        }
        final INetworkOperation now = PendingCraftOperation.following(asked);
        return now.isDone() && (now != asked || asked.toRecord().status() != OperationRecord.STATUS_COMPLETED);
    }

    /* The order of sticks completed, made of planks the other mod made for it. */
    private static void made(final GameTestHelper helper, final CraftingFixtures.Network net,
                             final INetworkOperation asked, final String other) {
        final INetworkOperation craft = PendingCraftOperation.following(asked);
        helper.assertTrue(craft.toRecord().status() == OperationRecord.STATUS_COMPLETED,
                "it completed, with planks " + other + " made; " + craft.toRecord().cause());
        helper.assertTrue(net.storage(helper).count(Items.STICK) >= STICKS,
                "the sticks are in our network: " + net.storage(helper).count(Items.STICK));
    }

    /* How much of {@code item} our network counts through the interface: what the other mod keeps of its own. */
    private static long theirs(final GameTestHelper helper, final CraftingFixtures.Network net, final Item item) {
        final NetworkBridgeBlockEntity bridge = NetworkBridgeBlockEntity.of(helper.getBlockEntity(BRIDGE));
        return bridge == null ? 0L : net.storage(helper).breakdown(StorageKey.of(item))
                .getOrDefault(bridge.node(), 0L);
    }

    private static Item item(final String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    private static Block block(final String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
    }

    /* Puts {@code stacks} into the block at {@code relative} through what it offers as an item handler. */
    private static void fill(final GameTestHelper helper, final BlockPos relative, final ItemStack... stacks) {
        final IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(relative), null);
        helper.assertTrue(handler != null, "the block at " + relative + " takes items");
        for (final ItemStack stack : stacks) {
            helper.assertTrue(ItemHandlerHelper.insertItem(handler, stack, false).isEmpty(), "it takes " + stack);
        }
    }

    /*
     * AE2's side: a drive looking aside with an item cell, a creative energy cell, a crafting CPU on the drive and,
     * when it makes planks, a pattern provider with the planks' crafting pattern beside a Molecular Assembler.
     */
    private static final class WithAe2 {

        private WithAe2() {
        }

        static void build(final GameTestHelper helper) {
            helper.setBlock(DRIVE, block("ae2:drive").defaultBlockState()
                    .setValue(BlockStateProperties.FACING, Direction.EAST));
            helper.setBlock(POWER, block("ae2:creative_energy_cell"));
            helper.setBlock(CPU, block("ae2:1k_crafting_storage"));
            fill(helper, DRIVE, new ItemStack(item("ae2:item_storage_cell_1k")));
        }

        static void planksMaker(final GameTestHelper helper) {
            helper.setBlock(MAKER, block("ae2:pattern_provider"));
            helper.setBlock(ASSEMBLER, block("ae2:molecular_assembler"));
            final ItemStack[] grid = new ItemStack[9];
            Arrays.fill(grid, ItemStack.EMPTY);
            grid[0] = new ItemStack(Items.OAK_LOG);
            final ItemStack pattern = PatternDetailsHelper.encodeCraftingPattern(planksRecipe(helper), grid,
                    new ItemStack(Items.OAK_PLANKS, 4), false, false);
            helper.assertTrue(helper.getBlockEntity(MAKER) instanceof PatternProviderLogicHost,
                    "a pattern provider stands beside the drive");
            final PatternProviderLogicHost provider = (PatternProviderLogicHost) helper.getBlockEntity(MAKER);
            helper.assertTrue(provider.getLogic().getPatternInv().addItems(pattern).isEmpty(),
                    "it takes the planks' pattern");
        }

        static void put(final GameTestHelper helper, final Item item, final long amount) {
            final long put = grid(helper).getStorageService().getInventory().insert(AEItemKey.of(item), amount,
                    Actionable.MODULATE, IActionSource.empty());
            helper.assertTrue(put == amount, "AE2 takes " + amount + " of " + item + ": " + put);
        }

        static Future<ICraftingPlan> plan(final GameTestHelper helper, final Item item, final long amount) {
            final IGridNode node = node(helper);
            return node.getGrid().getCraftingService().beginCraftingCalculation(helper.getLevel(), new Asker(node),
                    AEItemKey.of(item), amount, CalculationStrategy.REPORT_MISSING_ITEMS);
        }

        static void submit(final GameTestHelper helper, final Future<ICraftingPlan> planned) {
            final ICraftingPlan plan;
            try {
                plan = planned.get();
            } catch (final InterruptedException | ExecutionException failed) {
                throw new GameTestAssertException("AE2 could not plan it: " + failed);
            }
            helper.assertTrue(plan.missingItems().isEmpty(), "AE2 lacks nothing for it: " + plan.missingItems());
            final ICraftingSubmitResult result = grid(helper).getCraftingService().submitJob(plan, null, null, false,
                    IActionSource.empty());
            helper.assertTrue(result.successful(), "and runs it on its crafting CPU: " + result);
        }

        @SuppressWarnings("unchecked")
        private static RecipeHolder<CraftingRecipe> planksRecipe(final GameTestHelper helper) {
            return (RecipeHolder<CraftingRecipe>) helper.getLevel().getRecipeManager()
                    .byKey(ResourceLocation.withDefaultNamespace("oak_planks")).orElseThrow();
        }

        private static IGridNode node(final GameTestHelper helper) {
            final IInWorldGridNodeHost host = GridHelper.getNodeHost(helper.getLevel(), helper.absolutePos(DRIVE));
            final IGridNode node = host == null ? null : host.getGridNode(Direction.UP);
            helper.assertTrue(node != null && node.getGrid() != null, "the drive is on an ME network");
            return node;
        }

        private static IGrid grid(final GameTestHelper helper) {
            return node(helper).getGrid();
        }

        /* Who asks AE2 to plan: no one in particular, on the drive's network. */
        private record Asker(IGridNode node) implements ICraftingSimulationRequester {

            @Override
            public IActionSource getActionSource() {
                return IActionSource.empty();
            }

            @Override
            public IGridNode getGridNode() {
                return node;
            }
        }
    }

    /*
     * Refined Storage's side: a disk drive looking aside, a creative controller, and the disks put in once the drive
     * is on the controller's network, as a player puts them in after placing it.
     */
    private static final class WithRefined {

        private WithRefined() {
        }

        static void build(final GameTestHelper helper) {
            buildWithoutDisks(helper);
            helper.runAfterDelay(BOOT / 2, () -> fill(helper, DRIVE, held(helper, "refinedstorage:1k_storage_disk")));
        }

        /* Its drive, empty, and its controller: a Refined Storage network that keeps nothing of its own. */
        static void buildWithoutDisks(final GameTestHelper helper) {
            helper.setBlock(DRIVE, lookingEast(block("refinedstorage:disk_drive").defaultBlockState()));
            helper.setBlock(POWER, block("refinedstorage:creative_controller"));
        }

        static void put(final GameTestHelper helper, final Item item, final long amount) {
            final long put = root(helper).insert(ItemResource.ofItemStack(new ItemStack(item)), amount,
                    Action.EXECUTE, Actor.EMPTY);
            helper.assertTrue(put == amount, "Refined Storage takes " + amount + " of " + item + ": " + put);
        }

        static boolean ensure(final GameTestHelper helper, final Item item, final long amount) {
            return network(helper, POWER).getComponent(AutocraftingNetworkComponent.class).ensureTask(
                    ItemResource.ofItemStack(new ItemStack(item)), amount, Actor.EMPTY, CancellationToken.NONE)
                    == AutocraftingNetworkComponent.EnsureResult.TASK_CREATED;
        }

        /* The Autocrafter beside the drive makes four planks of a log, as its crafting pattern would. */
        static void teachPlanks(final GameTestHelper helper) {
            final NetworkNodeContainerProvider provider = provider(helper, MAKER);
            helper.assertTrue(provider.getContainers().iterator().next().getNode()
                    instanceof PatternProviderNetworkNode, "an Autocrafter stands beside the drive");
            final PatternProviderNetworkNode autocrafter = (PatternProviderNetworkNode) provider.getContainers()
                    .iterator().next().getNode();
            autocrafter.setPattern(0, new Pattern(UUID.randomUUID(), PatternLayout.internal(
                    List.of(new Ingredient(1, List.of(ItemResource.ofItemStack(new ItemStack(Items.OAK_LOG))))),
                    List.of(new ResourceAmount(ItemResource.ofItemStack(new ItemStack(Items.OAK_PLANKS)), 4)),
                    List.of())));
        }

        private static StorageNetworkComponent root(final GameTestHelper helper) {
            return network(helper, POWER).getComponent(StorageNetworkComponent.class);
        }

        private static Network network(final GameTestHelper helper, final BlockPos at) {
            final Network network = provider(helper, at).getContainers().iterator().next().getNode().getNetwork();
            helper.assertTrue(network != null, "the block at " + at + " is on a Refined Storage network");
            return network;
        }

        private static NetworkNodeContainerProvider provider(final GameTestHelper helper, final BlockPos at) {
            final NetworkNodeContainerProvider provider = helper.getLevel().getCapability(
                    RefinedStorageNeoForgeApi.INSTANCE.getNetworkNodeContainerProviderCapability(),
                    helper.absolutePos(at), null);
            helper.assertTrue(provider != null && !provider.getContainers().isEmpty(),
                    "the block at " + at + " is a node of Refined Storage");
            return provider;
        }

        /* Refined Storage's own facing, its "direction", turned east. */
        private static BlockState lookingEast(final BlockState state) {
            final Property<?> direction = state.getBlock().getStateDefinition().getProperty("direction");
            return direction == null ? state : set(state, direction, "east");
        }

        private static <T extends Comparable<T>> BlockState set(final BlockState state, final Property<T> property,
                                                                final String value) {
            return property.getValue(value).map(chosen -> state.setValue(property, chosen)).orElse(state);
        }

        /* A disk as a player hands it over: Refined Storage gives a disk its storage while a player carries it. */
        private static ItemStack held(final GameTestHelper helper, final String id) {
            final ItemStack disk = new ItemStack(item(id));
            disk.inventoryTick(helper.getLevel(), helper.makeMockPlayer(GameType.SURVIVAL), 0, false);
            return disk;
        }
    }
}
