/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.MediaDevices;
import dev.jstech.computers.advancement.ProgramTravels;
import dev.jstech.computers.block.part.CraftingInterfacePart;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.blockentity.ScannerBlockEntity;
import dev.jstech.computers.crafting.CraftingFloor;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.menu.ServerAssemblyMenu;
import dev.jstech.computers.quantum.IQuantumWork;
import dev.jstech.computers.quantum.QuantumNetwork;
import dev.jstech.computers.quantum.QuantumProblem;
import dev.jstech.computers.villager.NetworkedVillages;
import dev.jstech.computers.villager.VillageShops;
import dev.jstech.computers.villager.VillagerSettings;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.worldgen.structure.OperatorStructures;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.CraftingRig;
import dev.jstech.tests.testkit.computers.QuantumSite;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.StorageNetworkFixture;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Rules the machines and their devices keep whoever works them: an interface taken off a cable keeps its patterns, a
 * computer broken pays the experience its furnace earned, a server is open only out of power, a scanner turned off
 * scans nothing, a planner goes ahead of the searches for keys, a networked village only takes the place of one of the
 * game's own, and a player's newest program is always remembered.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DeviceRulesGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final BlockPos AT = new BlockPos(4, 2, 2);
    private static final BlockPos ELSEWHERE = new BlockPos(8, 2, 2);
    private static final String KILN = "Kiln";
    private static final int EARNED = 7;
    private static final int REMEMBERED = 64;

    private DeviceRulesGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void craftingInterface_takenOffGoesOnWithItsPatternsWhereItIsMountedNext(
            final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        CraftingRig.lay(world, AT, ELSEWHERE);
        final CraftingInterfacePart part = CraftingRig.addPart(world, new CraftingFloor.Site(AT, Direction.NORTH),
                new CraftingInterfacePart(HardwareEra.STANDARD));
        final ItemStack blank = new ItemStack(ComputingModule.CRAFTING_INTERFACE_ITEM.get());
        helper.assertTrue(ItemStack.isSameItemSameComponents(part.partItem(), blank),
                "one with nothing in it gives back a new one's item, which stacks with the others");
        final NetworkRecipe kiln = NetworkRecipe.ofProcessing(CraftingRig.pattern(Items.RAW_IRON, Items.IRON_INGOT,
                200));
        helper.assertTrue(part.place(kiln), "it takes a pattern");
        part.setName(KILN);
        part.setMaxJobs(3, "");
        helper.startSequence()
                .thenExecute(() -> helper.getLevel().destroyBlock(helper.absolutePos(AT), true))
                .thenExecuteAfter(2, () -> {
                    final ItemStack taken = helper.getEntities(EntityType.ITEM).stream().map(ItemEntity::getItem)
                            .filter(stack -> stack.is(blank.getItem())).findFirst().orElse(ItemStack.EMPTY);
                    helper.assertTrue(CraftingInterfacePart.patternsIn(taken) == 1,
                            "its pattern is in the item that fell; " + taken);
                    // Through a save, as in a chest, and onto another cable.
                    final HolderLookup.Provider registries = helper.getLevel().registryAccess();
                    mount(helper, ItemStack.parseOptional(registries, (CompoundTag) taken.save(registries)));
                    final CraftingInterfacePart moved = interfaceOn(helper);
                    helper.assertTrue(moved != null && moved.holds(kiln) && KILN.equals(moved.name())
                            && moved.maxJobs() == 3, "mounted again, it holds what it held");
                    helper.assertTrue(!moved.id().equals(part.id()), "as an interface of its own");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void personalComputer_brokenPaysTheExperienceItsFurnaceEarned(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pc.workshop().addExperience(EARNED);
                    helper.setBlock(AT, Blocks.AIR);
                })
                .thenExecuteAfter(1, () -> {
                    final int fell = helper.getLevel().getEntitiesOfClass(ExperienceOrb.class,
                            new AABB(helper.absolutePos(AT)).inflate(4)).stream().mapToInt(ExperienceOrb::getValue)
                            .sum();
                    helper.assertTrue(fell == EARNED, "what the smelting earned falls as experience; " + fell);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void floorServerAssembly_closesAsItsServerIsSwitchedOn(final GameTestHelper helper) {
        final FloorServerBlockEntity floor = placeFloorServer(helper);
        // Built, since a server with nothing in it runs nothing and stays open whatever its switch says.
        floor.getServers().setStackInSlot(FloorServerBlockEntity.SERVER_ROW, ServerStacks.defaultServer());
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(AT).east()));
        floor.setBayPower(FloorServerBlockEntity.SERVER_ROW, false);
        final ServerAssemblyMenu assembly = new ServerAssemblyMenu(1, player.getInventory(), floor);
        helper.assertTrue(assembly.stillValid(player), "out of power, its server stays open");
        // Fed as a cable would feed it, so its switch can throw.
        floor.feEnergy().receiveEnergy(Integer.MAX_VALUE, false);
        helper.assertTrue(floor.setBayPower(FloorServerBlockEntity.SERVER_ROW, true), "another player switches it on");
        helper.assertFalse(assembly.stillValid(player), "and nobody goes on taking parts out of it");
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void scanner_turnedOffInTheDeviceManagerScansNothing(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(AT);
        helper.setBlock(AT.south(), MediaDevices.SCANNER.get());
        final ScannerBlockEntity scanner = (ScannerBlockEntity) helper.getBlockEntity(AT.south());
        final ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough("Mine Log"),
                "Steve", 0, List.of(Filterable.passThrough(Component.literal("Day 1: iron."))), true));
        scanner.glass().setStackInSlot(0, book);
        final long at = helper.absolutePos(AT.south()).asLong();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(pc.setDisabled(at, true), "the computer turns it off");
                    scanner.scan();
                    helper.assertTrue(!scanner.scanning()
                            && scanner.problem() == ScannerBlockEntity.Problem.DISABLED,
                            "turned off, it does not start and says so; " + scanner.problem());
                    helper.assertTrue(pc.setDisabled(at, false), "turned on again");
                    scanner.scan();
                    helper.assertTrue(scanner.scanning(), "it reads the book; " + scanner.problem());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void quantumComputer_fullOfSearchesStillTakesAPlannersProblem(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = StorageNetworkFixture.storageNetwork(helper);
        final QuantumComputerBlockEntity computer = QuantumSite.ready(helper, new boolean[] {true});
        final QuantumNetwork quantum = QuantumNetwork.of(helper.getLevel());
        final QuantumProblem plan = new QuantumProblem(QuantumProblem.Kind.CRAFT_PLAN, 8);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.ready() && mainframe.networkUuid() != null
                        && mainframe.networkUuid().equals(computer.network()), "on the network, and ready"))
                .thenExecute(() -> {
                    for (int i = 0; i < 3; i++) {
                        computer.hand(new Work(QuantumProblem.walletKey()));
                    }
                    helper.assertTrue(computer.queued() == 3 && quantum.takerOf(computer.network(), plan) == computer,
                            "three searches wait on it, and a planner's problem goes ahead of them");
                    for (int i = 0; i < 3; i++) {
                        computer.hand(new Work(plan));
                    }
                    helper.assertTrue(quantum.takerOf(computer.network(), plan) == null,
                            "with three planners' problems before it, the next is left to its planner");
                })
                .thenSucceed();
    }

    /* A pack or an operator that took the game's villages out gets none of the networked ones in their place. */
    @GameTest(template = ARENA)
    public static void networkedVillages_joinOnlyTheKindsTheWorldStillHas(final GameTestHelper helper) {
        final RegistryAccess registries = helper.getLevel().registryAccess();
        try {
            OperatorStructures.setOff(List.of("minecraft:village_plains"));
            NetworkedVillages.join(registries, 0.5);
            helper.assertTrue(networked(registries) == VillageShops.KINDS.size() - 1,
                    "with the villages of the plains off, no networked one of them; " + networked(registries));
            OperatorStructures.setOff(List.of("minecraft:*"));
            for (final double chance : new double[] {0.5, 1.0}) {
                NetworkedVillages.join(registries, chance);
                helper.assertTrue(networked(registries) == 0 && !villages(registries).structures().isEmpty(),
                        "with every village off, none, and the set as it was; " + networked(registries));
            }
        } finally {
            OperatorStructures.setOff(List.of());
            NetworkedVillages.join(registries, VillagerSettings.networkedVillageChance());
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void programTravels_forgetsTheOneRunLongestAgoForANewOne(final GameTestHelper helper) {
        final ServerPlayer player = GameTestPlayers.join(helper, "many-programs");
        try {
            for (int i = 0; i < REMEMBERED; i++) {
                ProgramTravels.ran(player, program(i), 1L);
            }
            // Run again, the first is no longer the one run longest ago.
            ProgramTravels.ran(player, program(0), 1L);
            ProgramTravels.ran(player, program(REMEMBERED), 1L);
            final Map<String, Long> kept = player.getData(ProgramTravels.FIRST_RUN);
            helper.assertTrue(kept.size() == REMEMBERED && kept.containsKey(program(REMEMBERED))
                    && kept.containsKey(program(0)) && !kept.containsKey(program(1)),
                    "the newest is remembered, and the one run longest ago is not; " + kept.keySet());
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    private static String program(final int number) {
        return "program_" + number + ".asm";
    }

    /* Uses {@code item} on the top of the cable at {@link #ELSEWHERE}, as a player's click does. */
    private static void mount(final GameTestHelper helper, final ItemStack item) {
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, item);
        final BlockPos cable = helper.absolutePos(ELSEWHERE);
        final BlockHitResult where = new BlockHitResult(Vec3.atCenterOf(cable).relative(Direction.UP, 0.5),
                Direction.UP, cable, false);
        item.getItem().useOn(new UseOnContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, item, where));
    }

    /* The interface on any face of the cable at {@link #ELSEWHERE}, or null. */
    private static CraftingInterfacePart interfaceOn(final GameTestHelper helper) {
        for (final Direction face : Direction.values()) {
            if (TestCables.cable(helper, ELSEWHERE).parts().get(face) instanceof CraftingInterfacePart found) {
                return found;
            }
        }
        return null;
    }

    private static FloorServerBlockEntity placeFloorServer(final GameTestHelper helper) {
        final Block block = ComputingModule.FLOOR_SERVER.get();
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST);
        helper.setBlock(AT, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(AT), state, null, ItemStack.EMPTY);
        if (!(helper.getBlockEntity(AT) instanceof FloorServerBlockEntity floor)) {
            throw new IllegalStateException("no Floor Server at " + AT);
        }
        return floor;
    }

    private static int networked(final RegistryAccess registries) {
        int found = 0;
        for (final StructureSet.StructureSelectionEntry entry : villages(registries).structures()) {
            for (final String kind : VillageShops.KINDS) {
                found += entry.structure().is(NetworkedVillages.structure(kind)) ? 1 : 0;
            }
        }
        return found;
    }

    private static StructureSet villages(final RegistryAccess registries) {
        return registries.registryOrThrow(Registries.STRUCTURE_SET).getOrThrow(BuiltinStructureSets.VILLAGES);
    }

    /* A problem nobody waits for the answer of. */
    private record Work(QuantumProblem problem) implements IQuantumWork {

        @Override
        public void solved(final QuantumComputerBlockEntity by) {
        }
    }
}
