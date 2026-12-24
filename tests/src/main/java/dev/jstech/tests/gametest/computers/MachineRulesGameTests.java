/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.abandoned.AbandonedBuilding;
import dev.jstech.computers.abandoned.AbandonedBuildings;
import dev.jstech.computers.block.part.ComputingParts;
import dev.jstech.computers.block.part.ExternalStorageBusPart;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.ServerDrivesHandler;
import dev.jstech.computers.menu.ServerAssemblyMenu;
import dev.jstech.computers.operation.ExternalStores;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.workshop.UpdateAction;
import dev.jstech.computers.workshop.Workshop;
import dev.jstech.core.multipart.PartType;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.QuantumSite;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Rules of the computers' blocks met from outside them: one inventory counted once however many External Storage Buses
 * face it, a quantum computer's processor no pipe takes, a server's assembly that stays with the server it was opened
 * on, the Workshop telling the game what a player made on it and asking a price for books, and the abandoned
 * buildings standing clear of each other on land left as it is.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MachineRulesGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos CABLE_WEST = new BlockPos(2, 2, 2);
    private static final BlockPos CABLE_EAST = new BlockPos(3, 2, 2);
    private static final BlockPos RACK = new BlockPos(2, 2, 1);
    /* The halves of a double chest facing south, one south of each cable. */
    private static final BlockPos CHEST_WEST = new BlockPos(2, 2, 3);
    private static final BlockPos CHEST_EAST = new BlockPos(3, 2, 3);
    private static final BlockPos PC = new BlockPos(2, 2, 2);
    private static final int SETTLE = 6;
    /* Past the time a bus takes to say where it is and the network to read it. */
    private static final int SEEN = 40;
    private static final String NAME = "Excalibur";
    /* A bay a storage server has and a rack's plain server does not. */
    private static final int LAST_BAY = 9;
    private static final long SEED = 20_261_224L;
    /* How many cells of the campuses' spread are looked at each way from the first. */
    private static final int CELLS = 3;

    private MachineRulesGameTests() {
    }

    /** A bus on each half of a double chest shows the network the chest once, not twice over. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void externalBuses_onBothHalvesOfAChestCountItOnce(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = networkByADoubleChest(helper, new ItemStack(Items.EMERALD, 20));
        mount(helper, CABLE_WEST, ComputingParts.EXTERNAL.get());
        mount(helper, CABLE_EAST, ComputingParts.EXTERNAL.get());
        helper.startSequence()
                .thenExecuteAfter(SEEN, () -> {
                    helper.assertTrue(ExternalStores.of(helper.getLevel(), mainframe.networkUuid()).size() == 2,
                            "both buses are on the network");
                    helper.assertTrue(stock(helper, mainframe, Items.EMERALD) == 20,
                            "the network counts the 20 emeralds once; got " + stock(helper, mainframe, Items.EMERALD));
                })
                .thenSucceed();
    }

    /** With a filter each, two buses on one chest show the network what each lets through. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void externalBuses_withFiltersOfTheirOwnShowEachItsOwn(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = networkByADoubleChest(helper, new ItemStack(Items.EMERALD, 20),
                new ItemStack(Items.DIAMOND, 5));
        mount(helper, CABLE_WEST, ComputingParts.LEGACY_EXTERNAL.get()).setFilterSlot(0,
                new ItemStack(Items.EMERALD), "");
        mount(helper, CABLE_EAST, ComputingParts.LEGACY_EXTERNAL.get()).setFilterSlot(0,
                new ItemStack(Items.DIAMOND), "");
        helper.startSequence()
                .thenExecuteAfter(SEEN, () -> helper.assertTrue(stock(helper, mainframe, Items.EMERALD) == 20
                                && stock(helper, mainframe, Items.DIAMOND) == 5,
                        "20 emeralds through one and 5 diamonds through the other; got "
                                + stock(helper, mainframe, Items.EMERALD) + " and "
                                + stock(helper, mainframe, Items.DIAMOND)))
                .thenSucceed();
    }

    /** No pipe or hopper reaches the processor of a quantum computer, by its faces or, while it is on, at all. */
    @GameTest(template = ARENA)
    public static void quantumProcessor_isNoPipesToTake(final GameTestHelper helper) {
        final QuantumComputerBlockEntity computer = QuantumSite.build(helper);
        final ServerLevel level = helper.getLevel();
        for (final Direction side : Direction.values()) {
            helper.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK, computer.getBlockPos(), side) == null,
                    "its console offers no items on its " + side + " face");
        }
        computer.togglePower();
        final IItemHandler inside = level.getCapability(Capabilities.ItemHandler.BLOCK, computer.getBlockPos(), null);
        helper.assertTrue(inside == null || inside.extractItem(0, 1, false).isEmpty(),
                "switched on, it gives its processor to nobody");
        helper.assertTrue(computer.moduleStack().is(ExaModules.QPU_STARLING.get()), "and still has it");
        helper.succeed();
    }

    /** A bay the server in hand does not have takes no drive, which would be lost. */
    @GameTest(template = ARENA)
    public static void assembly_takesNoDriveInABayTheServerLacks(final GameTestHelper helper) {
        final ItemStack[] held = {new ItemStack(ComputingModule.STORAGE_SERVER.get())};
        final ServerDrivesHandler bays = new ServerDrivesHandler(() -> held[0], () -> { });
        helper.assertTrue(bays.isItemValid(LAST_BAY, drive()), "a storage server's last bay takes a drive");
        held[0] = new ItemStack(ComputingModule.SERVER.get());
        helper.assertTrue(bays.getSlots() <= LAST_BAY, "a plain server has no such bay; it has " + bays.getSlots());
        helper.assertFalse(bays.isItemValid(LAST_BAY, drive()), "so it takes none there");
        helper.assertTrue(bays.insertItem(LAST_BAY, drive(), false).getCount() == 1, "and gives the drive back");
        helper.succeed();
    }

    /** The assembly opened on the server in hand closes when another server is swapped into it. */
    @GameTest(template = ARENA)
    public static void assembly_closesWhenAnotherServerIsHeld(final GameTestHelper helper) {
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ComputingModule.STORAGE_SERVER.get()));
        final ServerAssemblyMenu menu = new ServerAssemblyMenu(1, player.getInventory(), InteractionHand.MAIN_HAND);
        helper.assertTrue(menu.stillValid(player), "it is open on the server held");
        menu.setServerName(NAME);
        helper.assertTrue(menu.stillValid(player), "and stays open as that server changes");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ComputingModule.SERVER.get()));
        helper.assertFalse(menu.stillValid(player), "but not on another");
        helper.succeed();
    }

    /** What is crafted at the Workshop and taken out of its furnace is told to the game, as a block's is. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void workshop_tellsTheGameWhatThePlayerMade(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerPlayer player = player(helper);
                    final int[] told = new int[2];
                    final Consumer<PlayerEvent.ItemCraftedEvent> crafted = event -> told[0] +=
                            event.getEntity() == player && event.getCrafting().is(Items.OAK_PLANKS) ? 1 : 0;
                    final Consumer<PlayerEvent.ItemSmeltedEvent> smelted = event -> told[1] +=
                            event.getEntity() == player ? event.getSmelting().getCount() : 0;
                    NeoForge.EVENT_BUS.addListener(PlayerEvent.ItemCraftedEvent.class, crafted);
                    NeoForge.EVENT_BUS.addListener(PlayerEvent.ItemSmeltedEvent.class, smelted);
                    try {
                        final Workshop workshop = pc.workshop();
                        workshop.put(Workshop.GRID, new ItemStack(Items.OAK_LOG, 2));
                        helper.assertTrue(workshop.craft(player, true) == 2, "two logs are made planks");
                        workshop.put(Workshop.FURNACE_OUT, new ItemStack(Items.IRON_INGOT, 3));
                        workshop.shiftTake(player, Workshop.FURNACE_OUT);
                    } finally {
                        NeoForge.EVENT_BUS.unregister(crafted);
                        NeoForge.EVENT_BUS.unregister(smelted);
                        player.getInventory().clearContent();
                    }
                    helper.assertTrue(told[0] == 2, "each craft is told; got " + told[0]);
                    helper.assertTrue(told[1] == 3, "and the three ingots taken; got " + told[1]);
                })
                .thenSucceed();
    }

    /** Two enchanted books are combined, at the price of a combine, and never repaired for nothing. */
    @GameTest(template = ARENA)
    public static void workshop_combiningTwoBooksIsPaidFor(final GameTestHelper helper) {
        final ItemStack left = sharpness(helper, 4);
        final ItemStack right = sharpness(helper, 4);
        final Workshop.AnvilResult made = Workshop.anvilFor(player(helper), left, right,
                left.getHoverName().getString());
        helper.assertTrue(Workshop.anvilAction(left, right) == UpdateAction.COMBINE, "two books are combined");
        helper.assertTrue(!made.result().isEmpty() && made.anvilLevels() > 0, "into one of the next level");
        helper.assertFalse(made.price().free(), "at a price; got " + made.price());
        helper.assertTrue(Workshop.anvilAction(new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_SWORD))
                == UpdateAction.REPAIR, "while two plain swords are still a repair");
        helper.succeed();
    }

    /** An item an UPDATE leaves on the anvil is offered with the name it has, not with its name taken off. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void workshop_keepsTheNameOfAnItemLeftOnItsAnvil(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ItemStack sword = new ItemStack(Items.IRON_SWORD);
                    sword.set(DataComponents.CUSTOM_NAME, Component.literal(NAME));
                    helper.assertTrue(pc.workshop().offer(Workshop.ANVIL_LEFT, sword).isEmpty(), "it lies there");
                    helper.assertTrue(NAME.equals(pc.workshop().anvilName()), "under its name; got "
                            + pc.workshop().anvilName());
                    helper.assertTrue(pc.workshop().anvil(player(helper)).result().isEmpty(),
                            "and the anvil makes nothing of it as it is");
                })
                .thenSucceed();
    }

    /** The land round the hacker's den stays as it is: levelled to its foot, it would be a pit round its basement. */
    @GameTest(template = ARENA)
    public static void hackersDen_leavesTheLandAsItIs(final GameTestHelper helper) {
        for (final AbandonedBuilding building : AbandonedBuilding.values()) {
            final TerrainAdjustment shaped = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE)
                    .getOrThrow(ResourceKey.create(Registries.STRUCTURE, AbandonedBuildings.structure(building)))
                    .terrainAdaptation();
            helper.assertTrue(shaped == (building.sunk() > 0 ? TerrainAdjustment.NONE : TerrainAdjustment.BEARD_THIN),
                    building.serializedName() + " shapes its land by " + shaped);
        }
        helper.succeed();
    }

    /** No other abandoned building starts where its ground would run into a Hyperscale Datacenter's. */
    @GameTest(template = ARENA)
    public static void campuses_standClearOfEveryOtherBuilding(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Registry<StructureSet> sets = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        final Map<AbandonedBuilding, Holder<StructureSet>> laid = new EnumMap<>(AbandonedBuilding.class);
        for (final AbandonedBuilding building : AbandonedBuilding.values()) {
            laid.put(building, sets.getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE_SET,
                    AbandonedBuildings.structure(building))));
        }
        final ChunkGeneratorStructureState state = ChunkGeneratorStructureState.createForFlat(
                level.getChunkSource().randomState(), SEED, new FixedBiomeSource(level.registryAccess()
                        .registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS)), laid.values().stream());
        final AbandonedBuilding campus = AbandonedBuilding.HYPERSCALE_DATACENTER;
        final RandomSpreadStructurePlacement spread =
                (RandomSpreadStructurePlacement) laid.get(campus).value().placement();
        int campuses = 0;
        for (int x = -CELLS; x <= CELLS; x++) {
            for (int z = -CELLS; z <= CELLS; z++) {
                final ChunkPos at = spread.getPotentialStructureChunk(SEED, x * spread.spacing(), z * spread.spacing());
                if (!spread.isStructureChunk(state, at.x, at.z)) {
                    continue;
                }
                campuses++;
                laid.forEach((building, set) -> {
                    if (building != campus) {
                        noneNear(helper, state, set.value().placement(), at, campus.reach() + building.reach(),
                                building.serializedName());
                    }
                });
            }
        }
        helper.assertTrue(campuses > 0, "campuses are laid");
        helper.succeed();
    }

    /* Fails when {@code placement} starts one with its middle under {@code blocks} from the middle of {@code at}. */
    private static void noneNear(final GameTestHelper helper, final ChunkGeneratorStructureState state,
                                 final StructurePlacement placement, final ChunkPos at, final int blocks,
                                 final String name) {
        final int chunks = (blocks - 1) / 16;
        for (int x = at.x - chunks; x <= at.x + chunks; x++) {
            for (int z = at.z - chunks; z <= at.z + chunks; z++) {
                helper.assertFalse(placement.isStructureChunk(state, x, z), name + " starts at " + x + ", " + z
                        + ", within " + blocks + " blocks of the campus at " + at);
            }
        }
    }

    /* A running Mainframe, two cables and a rack, and a double chest south of the cables holding {@code stacks}. */
    private static MainframeBlockEntity networkByADoubleChest(final GameTestHelper helper, final ItemStack... stacks) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE_WEST, ComputingModule.HBW_CABLE);
        TestCables.lay(helper, CABLE_EAST, ComputingModule.HBW_CABLE);
        world.placeSeededRack(RACK);
        final BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
        helper.setBlock(CHEST_WEST, chest.setValue(ChestBlock.TYPE, ChestType.RIGHT));
        helper.setBlock(CHEST_EAST, chest.setValue(ChestBlock.TYPE, ChestType.LEFT));
        helper.assertBlockProperty(CHEST_WEST, ChestBlock.TYPE, ChestType.RIGHT);
        helper.assertBlockProperty(CHEST_EAST, ChestBlock.TYPE, ChestType.LEFT);
        if (!(helper.getBlockEntity(CHEST_WEST) instanceof Container half)) {
            throw new IllegalStateException("no chest at " + CHEST_WEST);
        }
        for (int slot = 0; slot < stacks.length; slot++) {
            half.setItem(slot, stacks[slot].copy());
        }
        return mainframe;
    }

    /* An External Storage Bus on the south face of the cable at {@code cable}. */
    private static ExternalStorageBusPart mount(final GameTestHelper helper, final BlockPos cable,
                                                final PartType<ExternalStorageBusPart> type) {
        final ExternalStorageBusPart bus = type.create();
        TestCables.cable(helper, cable).addPart(Direction.SOUTH, bus);
        return bus;
    }

    private static long stock(final GameTestHelper helper, final MainframeBlockEntity mainframe, final Item item) {
        return mainframe.networkUuid() == null ? 0L
                : NetworkStorage.of(helper.getLevel(), mainframe.networkUuid()).count(item);
    }

    private static ItemStack drive() {
        return new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
    }

    private static ItemStack sharpness(final GameTestHelper helper, final int level) {
        return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(helper.getLevel().registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SHARPNESS), level));
    }

    /* A player of its own for each test, one the server has not logged in. */
    private static ServerPlayer player(final GameTestHelper helper) {
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "machine-rules-test"));
        player.getInventory().clearContent();
        return player;
    }
}
