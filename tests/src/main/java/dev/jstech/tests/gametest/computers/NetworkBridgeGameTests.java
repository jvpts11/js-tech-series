/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import appeng.api.config.Actionable;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.common.api.support.network.InWorldNetworkNodeContainer;
import com.refinedmods.refinedstorage.common.api.support.network.NetworkNodeContainerProvider;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.refinedmods.refinedstorage.neoforge.api.RefinedStorageNeoForgeApi;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.NetworkBridgeBlock;
import dev.jstech.computers.integration.NetworkBridgeBlockEntity;
import dev.jstech.computers.integration.ae2.Ae2Computers;
import dev.jstech.core.integration.create.CreateIntegration;
import dev.jstech.computers.integration.refined.RefinedComputers;
import dev.jstech.computers.operation.ForeignStores;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.StorageNetworkFixture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * The ME and Refined Computational Interfaces (computers/docs/AE2_AND_REFINED_STORAGE.md): each is shown exactly when
 * its mod is there, and, joined at its face to that mod's network and at its back to ours, each network sees, and
 * counts, what the other holds of its own, items and fluids alike. The other mods' classes are reached only from the
 * nested classes, which load only when their mod is present.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NetworkBridgeGameTests {

    private static final String ARENA = "empty";
    /* Our network's line on to the interface's back, the interface facing south, and the other mod's blocks after. */
    private static final BlockPos LINE = new BlockPos(2, 2, 3);
    private static final BlockPos BRIDGE = new BlockPos(2, 2, 4);
    private static final BlockPos DRIVE = new BlockPos(2, 2, 5);
    private static final BlockPos POWER = new BlockPos(2, 2, 6);
    /* What each test puts in the other network, and in ours. */
    private static final int DIAMONDS = 10;
    private static final int EMERALDS = 5;
    private static final int WATER = 1000;
    /* How long the other mod's network is given to come up before anything is put in it. */
    private static final int BOOT = 40;

    private NetworkBridgeGameTests() {
    }

    @GameTest(template = ARENA)
    public static void bridges_existAndAreShownExactlyWithTheirMods(final GameTestHelper helper) {
        helper.assertTrue((IntegrationBlocks.ME_INTERFACE != null) == Ae2Computers.MOD.isLoaded(),
                "the ME Computational Interface exists exactly when AE2 is there");
        helper.assertTrue((IntegrationBlocks.REFINED_INTERFACE != null) == RefinedComputers.MOD.isLoaded(),
                "the Refined Computational Interface exactly when Refined Storage is");
        helper.assertTrue((IntegrationBlocks.STATION_MONITOR != null) == CreateIntegration.isLoaded(),
                "and the blocks for Create exactly when Create is");
        if (IntegrationBlocks.ME_INTERFACE != null) {
            helper.assertTrue(IntegrationBlocks.shown(IntegrationBlocks.ME_INTERFACE.get().asItem())
                    == Ae2Computers.on(), "the ME Computational Interface is shown exactly while AE2 works");
        }
        if (IntegrationBlocks.REFINED_INTERFACE != null) {
            helper.assertTrue(IntegrationBlocks.shown(IntegrationBlocks.REFINED_INTERFACE.get().asItem())
                    == RefinedComputers.on(), "the Refined one exactly while Refined Storage works");
        }
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void meInterface_lendsEachNetworkTheOthersStorage(final GameTestHelper helper) {
        if (!Ae2Computers.on()) {
            helper.assertTrue(IntegrationBlocks.ME_INTERFACE == null || IntegrationBlocks.hidden()
                    .contains(IntegrationBlocks.ME_INTERFACE.get().asItem()), "without AE2 the interface is not there");
            helper.succeed();
            return;
        }
        final MainframeBlockEntity mainframe = ourNetwork(helper, IntegrationBlocks.ME_INTERFACE.get());
        WithAe2.build(helper);
        helper.runAfterDelay(BOOT, () -> {
            WithAe2.putDiamondsAndWater(helper);
            storage(helper, mainframe).insert(emerald(), EMERALDS);
        });
        helper.succeedWhen(() -> {
            final NetworkStorage ours = storage(helper, mainframe);
            helper.assertTrue(throughIt(helper, ours, diamond()) >= DIAMONDS, "our network sees AE2's diamonds, "
                    + "kept in AE2's cells: " + throughIt(helper, ours, diamond()) + " (" + seen(helper, mainframe)
                    + ")");
            helper.assertTrue(throughIt(helper, ours, water()) >= WATER, "and its water: "
                    + throughIt(helper, ours, water()));
            final long emeralds = WithAe2.emeralds(helper);
            helper.assertTrue(emeralds >= EMERALDS, "and AE2 sees our emeralds: " + emeralds);
            helper.assertTrue(throughIt(helper, ours, emerald()) == 0L, "which stay on our own drives");
        });
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void refinedInterface_lendsEachNetworkTheOthersStorage(final GameTestHelper helper) {
        if (!RefinedComputers.on()) {
            helper.assertTrue(IntegrationBlocks.REFINED_INTERFACE == null || IntegrationBlocks.hidden()
                    .contains(IntegrationBlocks.REFINED_INTERFACE.get().asItem()),
                    "without Refined Storage the interface is not there");
            helper.succeed();
            return;
        }
        final MainframeBlockEntity mainframe = ourNetwork(helper, IntegrationBlocks.REFINED_INTERFACE.get());
        WithRefined.build(helper);
        helper.runAfterDelay(BOOT, () -> {
            WithRefined.putDiamondsAndWater(helper);
            storage(helper, mainframe).insert(emerald(), EMERALDS);
        });
        helper.succeedWhen(() -> {
            final NetworkStorage ours = storage(helper, mainframe);
            helper.assertTrue(throughIt(helper, ours, diamond()) >= DIAMONDS, "our network sees Refined Storage's "
                    + "diamonds, kept on its disks: " + throughIt(helper, ours, diamond()) + " ("
                    + seen(helper, mainframe) + "; " + WithRefined.state(helper) + ")");
            helper.assertTrue(throughIt(helper, ours, water()) >= WATER, "and its water: "
                    + throughIt(helper, ours, water()));
            final long emeralds = WithRefined.emeralds(helper);
            helper.assertTrue(emeralds >= EMERALDS, "and Refined Storage sees our emeralds: " + emeralds);
            helper.assertTrue(throughIt(helper, ours, emerald()) == 0L, "which stay on our own drives");
        });
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void bridge_withNoNetworkAtItsBackLendsNothing(final GameTestHelper helper) {
        // Without AE2 it does not exist; the run with every mod plays this.
        if (IntegrationBlocks.ME_INTERFACE == null) {
            helper.succeed();
            return;
        }
        helper.setBlock(BRIDGE, IntegrationBlocks.ME_INTERFACE.get().defaultBlockState()
                .setValue(NetworkBridgeBlock.FACING, Direction.SOUTH));
        helper.runAfterDelay(5, () -> {
            final NetworkBridgeBlockEntity bridge = NetworkBridgeBlockEntity.of(helper.getBlockEntity(BRIDGE));
            helper.assertTrue(bridge != null, "the interface has its block entity");
            helper.assertTrue(bridge.network() == null, "with nothing at its back it joins no network of ours");
            helper.assertTrue((bridge.adapter() != null) == Ae2Computers.on(),
                    "its adapter is made exactly when AE2 is there");
            helper.succeed();
        });
    }

    /* Placed against another block its mod's face meets that block; placed against our cable, its data port does. */
    @GameTest(template = ARENA)
    public static void bridge_placedAgainstOurCableTurnsItsDataPortToIt(final GameTestHelper helper) {
        if (IntegrationBlocks.ME_INTERFACE == null) {
            helper.succeed();
            return;
        }
        final BlockPos cable = new BlockPos(1, 2, 1);
        final BlockPos stone = new BlockPos(1, 2, 3);
        TestCables.lay(helper, cable, ComputingModule.HBW_CABLE);
        helper.setBlock(stone, Blocks.STONE);
        final Block block = IntegrationBlocks.ME_INTERFACE.get();
        final Direction onCable = placedAgainst(helper, block, cable).getValue(NetworkBridgeBlock.FACING);
        helper.assertTrue(onCable == Direction.EAST,
                "against our cable the mod's face looks away from it, its port on the cable; got " + onCable);
        final Direction onStone = placedAgainst(helper, block, stone).getValue(NetworkBridgeBlock.FACING);
        helper.assertTrue(onStone == Direction.WEST,
                "against another block the mod's face looks at it; got " + onStone);
        helper.succeed();
    }

    /* Our network's storage, once the Mainframe has its network: on a busy server that takes some ticks. */
    private static NetworkStorage storage(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        helper.assertTrue(mainframe.networkUuid() != null, "our Mainframe has its network");
        return NetworkStorage.of(helper.getLevel(), mainframe.networkUuid());
    }

    /* How much of {@code key} our network counts through the interface: what the other mod keeps in its storage. */
    private static long throughIt(final GameTestHelper helper, final NetworkStorage ours, final StorageKey key) {
        final NetworkBridgeBlockEntity bridge = NetworkBridgeBlockEntity.of(helper.getBlockEntity(BRIDGE));
        return bridge == null ? 0L : ours.breakdown(key).getOrDefault(bridge.node(), 0L);
    }

    /* What the interface sees, for a failure to say: the network at its back against ours, and its adapter. */
    private static String seen(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        final NetworkBridgeBlockEntity bridge = NetworkBridgeBlockEntity.of(helper.getBlockEntity(BRIDGE));
        if (bridge == null) {
            return "no interface";
        }
        final List<String> lent = new ArrayList<>();
        for (final ForeignStores.Mount mount : ForeignStores.of(helper.getLevel()).of(mainframe.networkUuid(),
                helper.getLevel().getGameTime())) {
            lent.add(mount.store().view().toString());
        }
        return "network at its back " + bridge.network() + ", ours " + mainframe.networkUuid() + ", adapter "
                + bridge.adapter() + ", lent " + lent;
    }

    /* Our storage network, a line from it to where the interface stands, and the interface, facing south. */
    private static MainframeBlockEntity ourNetwork(final GameTestHelper helper, final Block bridge) {
        final MainframeBlockEntity mainframe = StorageNetworkFixture.storageNetwork(helper);
        TestCables.lay(helper, LINE, ComputingModule.HBW_CABLE);
        helper.setBlock(BRIDGE, bridge.defaultBlockState().setValue(NetworkBridgeBlock.FACING, Direction.SOUTH));
        return mainframe;
    }

    /* How {@code block} stands when a player places it on the east face of the block at {@code against}. */
    private static BlockState placedAgainst(final GameTestHelper helper, final Block block, final BlockPos against) {
        final BlockPos at = helper.absolutePos(against);
        return block.getStateForPlacement(new BlockPlaceContext(helper.getLevel(), null, InteractionHand.MAIN_HAND,
                new ItemStack(block), new BlockHitResult(at.getCenter(), Direction.EAST, at, false)));
    }

    private static StorageKey diamond() {
        return StorageKey.of(new ItemStack(Items.DIAMOND));
    }

    private static StorageKey emerald() {
        return StorageKey.of(new ItemStack(Items.EMERALD));
    }

    private static StorageKey water() {
        return StorageKey.of(new FluidStack(Fluids.WATER, 1));
    }

    /* A cell, a disk or a block of another mod, by its id. */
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
            helper.assertTrue(ItemHandlerHelper.insertItem(handler, stack, false).isEmpty(),
                    "it takes " + stack);
        }
    }

    /* AE2's side: a drive with an item cell and a fluid cell, powered by a creative energy cell. */
    private static final class WithAe2 {

        private WithAe2() {
        }

        /* A drive meets nothing at its front, so it looks aside, away from the interface and the cell. */
        static void build(final GameTestHelper helper) {
            helper.setBlock(DRIVE, block("ae2:drive").defaultBlockState()
                    .setValue(BlockStateProperties.FACING, Direction.EAST));
            helper.setBlock(POWER, block("ae2:creative_energy_cell"));
            fill(helper, DRIVE, new ItemStack(item("ae2:item_storage_cell_1k")),
                    new ItemStack(item("ae2:fluid_storage_cell_1k")));
        }

        static void putDiamondsAndWater(final GameTestHelper helper) {
            put(helper, AEItemKey.of(Items.DIAMOND), DIAMONDS);
            put(helper, AEFluidKey.of(Fluids.WATER), WATER);
        }

        static long emeralds(final GameTestHelper helper) {
            return grid(helper).getStorageService().getCachedInventory().get(AEItemKey.of(Items.EMERALD));
        }

        private static void put(final GameTestHelper helper, final AEKey key, final long amount) {
            final long put = grid(helper).getStorageService().getInventory().insert(key, amount, Actionable.MODULATE,
                    IActionSource.empty());
            helper.assertTrue(put == amount, "AE2 takes " + amount + " of " + key + ": " + put);
        }

        private static IGrid grid(final GameTestHelper helper) {
            final IInWorldGridNodeHost host = GridHelper.getNodeHost(helper.getLevel(), helper.absolutePos(DRIVE));
            final IGridNode node = host == null ? null : host.getGridNode(Direction.UP);
            helper.assertTrue(node != null && node.getGrid() != null, "the drive is on an ME network");
            return node.getGrid();
        }
    }

    /* Refined Storage's side: a disk drive with an item disk and a fluid disk, run by a creative controller. */
    private static final class WithRefined {

        private WithRefined() {
        }

        /*
         * A drive meets nothing at its front, so it looks aside, away from the interface and the controller. The
         * disks go in once it is on the controller's network, as a player puts them in after placing it: a disk put
         * into a drive that is on no network yet is not offered to the network it then joins.
         */
        static void build(final GameTestHelper helper) {
            helper.setBlock(DRIVE, lookingEast(block("refinedstorage:disk_drive").defaultBlockState()));
            helper.setBlock(POWER, block("refinedstorage:creative_controller"));
            helper.runAfterDelay(BOOT / 2, () -> fill(helper, DRIVE, held(helper, "refinedstorage:1k_storage_disk"),
                    held(helper, "refinedstorage:64b_fluid_storage_disk")));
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

        static void putDiamondsAndWater(final GameTestHelper helper) {
            put(helper, ItemResource.ofItemStack(new ItemStack(Items.DIAMOND)), DIAMONDS);
            put(helper, new FluidResource(Fluids.WATER), WATER);
        }

        static long emeralds(final GameTestHelper helper) {
            return root(helper).get(ItemResource.ofItemStack(new ItemStack(Items.EMERALD)));
        }

        private static void put(final GameTestHelper helper, final ResourceKey key, final long amount) {
            final StorageNetworkComponent root = root(helper);
            final long put = root.insert(key, amount, Action.EXECUTE, Actor.EMPTY);
            helper.assertTrue(put == amount, "Refined Storage takes " + amount + " of " + key + ": " + put
                    + " (it holds " + root.getAll().size() + " kinds, stores " + root.getStored() + ")");
        }

        /* The interface's node as Refined Storage sees it, for a failure to say. */
        static String state(final GameTestHelper helper) {
            final NetworkNodeContainerProvider provider = helper.getLevel().getCapability(
                    RefinedStorageNeoForgeApi.INSTANCE.getNetworkNodeContainerProviderCapability(),
                    helper.absolutePos(BRIDGE), Direction.SOUTH);
            if (provider == null || provider.getContainers().isEmpty()) {
                return "the interface is no node of Refined Storage";
            }
            final Network network = provider.getContainers().iterator().next().getNode().getNetwork();
            if (network == null) {
                return "its node is on no network";
            }
            return network.getComponent(StorageNetworkComponent.class) == root(helper)
                    ? "its node is on the controller's network" : "its node is on another network";
        }

        private static StorageNetworkComponent root(final GameTestHelper helper) {
            final NetworkNodeContainerProvider provider = helper.getLevel().getCapability(
                    RefinedStorageNeoForgeApi.INSTANCE.getNetworkNodeContainerProviderCapability(),
                    helper.absolutePos(POWER), null);
            helper.assertTrue(provider != null && !provider.getContainers().isEmpty(),
                    "the controller is a node of Refined Storage");
            final InWorldNetworkNodeContainer container = provider.getContainers().iterator().next();
            final Network network = container.getNode().getNetwork();
            helper.assertTrue(network != null, "the controller is on a network");
            return network.getComponent(StorageNetworkComponent.class);
        }
    }
}
