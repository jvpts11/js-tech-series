/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.PeripheralLinks;
import dev.jstech.computers.abandoned.AbandonedBuilding;
import dev.jstech.computers.abandoned.AbandonedBuildings;
import dev.jstech.computers.abandoned.AbandonedLoadouts;
import dev.jstech.computers.abandoned.AbandonedLoot;
import dev.jstech.computers.abandoned.AbandonedMachines;
import dev.jstech.computers.abandoned.AbandonedSettings;
import dev.jstech.computers.abandoned.AbandonedSoftware;
import dev.jstech.computers.abandoned.HardwareBoxBlock;
import dev.jstech.computers.abandoned.HardwareBoxBlockEntity;
import dev.jstech.computers.abandoned.HardwareBoxKind;
import dev.jstech.computers.block.AbstractSmallComputerBlock;
import dev.jstech.computers.block.AiRackBlock;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.block.ServerRackBlock;
import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.MiningComputerBlockEntity;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.ServerRouterBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.chain.machine.ComputerKit;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.datacenter.DatacenterSection;
import dev.jstech.computers.hardware.MachinePorts;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.plant.CduBlock;
import dev.jstech.computers.plant.CduBlockEntity;
import dev.jstech.computers.plant.ChillerBlockEntity;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.villager.NetworkedVillages;
import dev.jstech.computers.villager.VillageShops;
import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import dev.jstech.core.cable.CableBlock;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.CableType;
import dev.jstech.core.jstechseries.energy.BatteryBankBlockEntity;
import dev.jstech.core.jstechseries.energy.SharedEnergy;
import dev.jstech.core.jstechseries.lines.SharedPipes;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwner;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.MachineStructure;
import dev.jstech.core.machine.ProcessingMachineBlockEntity;
import dev.jstech.core.worldgen.structure.ChosenElement;
import dev.jstech.core.worldgen.structure.ITemplateChooser;
import dev.jstech.core.worldgen.structure.TemplateChoosers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.ChainMachineSite;
import dev.jstech.tests.testkit.computers.TestComputerLoad;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The abandoned buildings (computers/docs/design/survival.md, "Abandoned buildings"): every building is a structure
 * with a template for each era it may be of, working and in ruin; the chooser picks the era by the distance from the
 * world's spawn and working as often as the server says; placed, a working building's machines are whole and set to
 * come up (computers, racks, Mainframes, the mining farm's rigs with their risers and cards, the factory's machines
 * formed and the Lithography Station linked to its computer), its battery bank charged; its chests and hardware boxes
 * draw from their tables, the main chest from the one that holds a graphical system; every block of every building is
 * one a player can get, its lights are the game's own and its frames hold boxed programs.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class AbandonedBuildingGameTests {

    private static final String ARENA = "abandoned";
    private static final String SMALL = "empty";
    private static final String TURNED = "abandoned_turned";
    /* A chunk's edge: how far its blocks' places are shifted, and its last block from its first. */
    private static final int CHUNK_SHIFT = 4;
    private static final int CHUNK_EDGE = 15;
    /* How many of the wrong ones a failure names. */
    private static final int SHOWN = 8;
    private static final BlockPos FOOT = new BlockPos(1, 1, 1);
    private static final int FAR = 6000;
    /* How many buildings a chooser test draws at one place: enough for every era to turn up. */
    private static final int DRAWS = 200;
    /* The ground layer the template stands on: every cell of the mock sits a block higher in it. */
    private static final int GROUND = 1;
    /* The factory's Lithography Station: its terminal, its peripheral port, its computer behind it. */
    private static final BlockPos LITHO_TERMINAL = new BlockPos(18, 1 + GROUND, 8);
    private static final BlockPos LITHO_PORT = new BlockPos(18, 1 + GROUND, 9);
    private static final BlockPos LITHO_COMPUTER = new BlockPos(20, GROUND, 10);
    /* The factory's Electronics Assembly Line's Crafting Interface, on the cable against its inlet. */
    private static final BlockPos INTERFACE = new BlockPos(5, GROUND, 8);
    private static final int SETTLE_TICKS = 400;
    /* A charge in thousandths: full. */
    private static final int FULL = 1000;
    /* The racks' warm water given each of the datacenter's Chillers, in millibuckets. */
    private static final int RACKS_WATER = 200;
    /* The make-up water the tower is given, more than its evaporation over the test. */
    private static final int MAKE_UP = 200;
    private static final int PLANT_TICKS = 600;
    /* The racks' warm water given each of the supercomputing centre's CDUs, in millibuckets, and the time it takes. */
    private static final int CDU_WATER = 400;
    private static final int CENTRE_PLANT_TICKS = 1200;
    /** How many books of the systems and the languages turn up in a library. */
    private static final int BOOKS = 16;

    private AbandonedBuildingGameTests() {
    }

    @GameTest(template = SMALL)
    public static void buildings_haveAStructureAndATemplateOfEachEraAndState(final GameTestHelper helper) {
        final List<String> missing = new ArrayList<>();
        for (final AbandonedBuilding building : AbandonedBuilding.values()) {
            if (helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceKey.create(
                    Registries.STRUCTURE, AbandonedBuildings.structure(building))) == null) {
                missing.add(AbandonedBuildings.structure(building).toString());
            }
            for (final Era era : building.eras()) {
                for (final boolean working : new boolean[] {true, false}) {
                    final ResourceLocation template = AbandonedBuildings.template(building, era, working);
                    if (helper.getLevel().getStructureManager().get(template).isEmpty()) {
                        missing.add(template.toString());
                    }
                }
                for (final ResourceLocation table : List.of(AbandonedLoot.table(building, era),
                        AbandonedLoot.main(building, era))) {
                    if (lootTable(helper, table) == LootTable.EMPTY) {
                        missing.add(table.toString());
                    }
                }
            }
        }
        for (final Era era : HardwareEra.WITH_PARTS) {
            for (final HardwareBoxKind kind : HardwareBoxKind.values()) {
                if (lootTable(helper, AbandonedLoot.box(era, kind)) == LootTable.EMPTY) {
                    missing.add(AbandonedLoot.box(era, kind).toString());
                }
            }
        }
        helper.assertTrue(missing.isEmpty(), "nothing missing: " + missing);
        helper.succeed();
    }

    /*
     * In every building of every era, worn or whole, each monitor's screen looks into the room, never against a wall,
     * and the way the computer beside it on its desk looks. The e-waste dump's monitors lie thrown on its heaps.
     */
    @GameTest(template = SMALL)
    public static void monitors_screensLookIntoTheRoomAsTheirComputers(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        int screens = 0;
        for (final AbandonedBuilding building : AbandonedBuilding.values()) {
            if (building == AbandonedBuilding.EWASTE_DUMP) {
                continue;
            }
            for (final Era era : building.eras()) {
                for (final boolean working : new boolean[] {true, false}) {
                    final ResourceLocation id = AbandonedBuildings.template(building, era, working);
                    final Map<BlockPos, BlockState> blocks = blocksOf(helper,
                            helper.getLevel().getStructureManager().get(id).orElseThrow());
                    for (final Map.Entry<BlockPos, BlockState> monitor : blocks.entrySet()) {
                        if (!(monitor.getValue().getBlock() instanceof MonitorBlock)) {
                            continue;
                        }
                        screens++;
                        final Direction screen = monitor.getValue().getValue(MonitorBlock.FACING).getOpposite();
                        final BlockPos front = monitor.getKey().relative(screen);
                        if (blocks.getOrDefault(front, Blocks.AIR.defaultBlockState())
                                .isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
                            wrong.add(id + " " + monitor.getKey() + " against a wall");
                        }
                        for (final Direction side : Direction.Plane.HORIZONTAL) {
                            final BlockState beside = blocks.get(monitor.getKey().relative(side));
                            if (beside != null && beside.getBlock() instanceof AbstractSmallComputerBlock<?>
                                    && beside.getValue(AbstractSmallComputerBlock.FACING) != screen) {
                                wrong.add(id + " " + monitor.getKey() + " away from its computer");
                            }
                        }
                    }
                }
            }
        }
        helper.assertTrue(screens > 0, "the buildings have monitors");
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " of " + screens + " screens turned wrong: "
                + wrong.subList(0, Math.min(wrong.size(), SHOWN)));
        helper.succeed();
    }

    /**
     * A building is of any era it may be of, wherever it stands: at the spawn and far from it every era turns up, and
     * it works as often as the server says.
     */
    @GameTest(template = SMALL)
    public static void chooser_picksAnyEraWhereverTheBuildingStands(final GameTestHelper helper) {
        final ITemplateChooser chooser = TemplateChoosers.get(AbandonedBuildings.CHOOSER).orElseThrow();
        final AbandonedBuilding dump = AbandonedBuilding.EWASTE_DUMP;
        final List<ResourceLocation> templates = List.of(AbandonedBuildings.template(dump, HardwareEra.VINTAGE,
                true));
        final BlockPos spawn = helper.getLevel().getSharedSpawnPos();
        try {
            ComputersServerConfig.FILE.set(AbandonedSettings.WORKING_CHANCE, 1.0);
            for (final BlockPos at : List.of(spawn, spawn.offset(FAR, 0, FAR))) {
                final Set<ResourceLocation> drawn = new HashSet<>();
                for (int seed = 0; seed < DRAWS; seed++) {
                    drawn.add(chooser.choose(helper.getLevel(), at, RandomSource.create(seed), templates).template());
                }
                for (final Era era : dump.eras()) {
                    helper.assertTrue(drawn.contains(AbandonedBuildings.template(dump, era, true)), "a working "
                            + era.path() + " dump turns up " + (at.equals(spawn) ? "at the spawn" : "far from it"));
                }
            }
            ComputersServerConfig.FILE.set(AbandonedSettings.WORKING_CHANCE, 0.0);
            final ResourceLocation ruin = chooser.choose(helper.getLevel(), spawn, RandomSource.create(1), templates)
                    .template();
            helper.assertTrue(dump.eras().stream().anyMatch(era -> AbandonedBuildings.template(dump, era, false)
                    .equals(ruin)), "with no chance of working, a ruin: " + ruin);
        } finally {
            ComputersServerConfig.FILE.set(AbandonedSettings.WORKING_CHANCE, 0.2);
        }
        helper.succeed();
    }

    /*
     * The books of the systems and the languages turn up in a library, a university's lab and an office: every table
     * of those buildings names each of them, and a bank's names none.
     */
    @GameTest(template = SMALL)
    public static void books_turnUpInLibrariesOfficesAndUniversities(final GameTestHelper helper) throws IOException {
        final List<String> wrong = new ArrayList<>();
        for (final AbandonedBuilding building : AbandonedBuilding.values()) {
            for (final Era era : building.eras()) {
                final String table = lootFile(helper, AbandonedLoot.table(building, era));
                for (final ResourceLocation book : AbandonedLoot.books(building)) {
                    if (!table.contains("\"" + book + "\"")) {
                        wrong.add(AbandonedLoot.table(building, era) + " lacks " + book);
                    }
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), "every book where it turns up: " + wrong);
        helper.assertValueEqual(AbandonedLoot.books(AbandonedBuilding.LIBRARY).size(), BOOKS,
                "the six books of the systems and the languages, the three of OpenBSD, Wi-Fi and BorderLink, and those"
                        + " of the supercomputers, the AI, Quince, the telephones and the quantum computers");
        helper.assertTrue(AbandonedLoot.books(AbandonedBuilding.BANK).isEmpty()
                && !lootFile(helper, AbandonedLoot.table(AbandonedBuilding.BANK, HardwareEra.STANDARD))
                .contains("book_of_sigma"), "a bank holds none of them");
        helper.succeed();
    }

    @GameTest(template = SMALL)
    public static void software_everyBuildingOfEveryEraHoldsAWayToAGraphicalSystem(final GameTestHelper helper) {
        final List<String> without = new ArrayList<>();
        for (final Era era : HardwareEra.WITH_PARTS) {
            final List<ItemStack> installers = AbandonedSoftware.graphicalSystem(era);
            if (installers.isEmpty() || installers.stream().anyMatch(ItemStack::isEmpty)) {
                without.add(era.path());
            }
        }
        helper.assertTrue(without.isEmpty(), "every era has its installers: " + without);
        helper.assertValueEqual(AbandonedSoftware.graphicalSystem(HardwareEra.VINTAGE).size(), 2,
                "the Vintage's way is UNIX System V and CDE for it");
        helper.assertTrue(AbandonedSoftware.programs(AbandonedBuilding.MIDSOFT_OFFICE, HardwareEra.STANDARD).stream()
                .allMatch(program -> program.house().name().equals("Midsoft")), "a Midsoft office only Midsoft's");
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void working_computersAreWholeTheirSystemInstalledAndSetToStart(final GameTestHelper helper) {
        place(helper, AbandonedBuilding.ABANDONED_HOUSE, HardwareEra.VINTAGE, true);
        final List<AbstractSmallComputerBlockEntity> computers = found(helper, AbstractSmallComputerBlockEntity.class);
        helper.assertTrue(!computers.isEmpty(), "the house has its computer");
        for (final AbstractSmallComputerBlockEntity computer : computers) {
            helper.assertTrue(computer.buildValid(), "whole: its parts make a computer");
            helper.assertValueEqual(computer.installedOsId(), AbandonedLoadouts.system(HardwareEra.VINTAGE),
                    "its era's system installed");
            helper.assertTrue(computer.isAutoStart(), "set to come up as soon as it has energy");
        }
        helper.succeed();
    }

    /*
     * A working building's computer of every era, built of the parts it is given, is whole and shows a picture: none
     * of the eras' processors has graphics of its own, so it holds a graphics card of its era.
     */
    @GameTest(template = SMALL)
    public static void working_computersOfEveryEraShowAPicture(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        for (final Era era : HardwareEra.WITH_PARTS) {
            final Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                    (era == HardwareEra.STANDARD ? "" : era.path() + "_") + "personal_computer"));
            helper.setBlock(FOOT, block.defaultBlockState());
            if (!(helper.getBlockEntity(FOOT) instanceof AbstractSmallComputerBlockEntity computer)) {
                throw new IllegalStateException("no computer of the " + era.path());
            }
            computer.applyComponentsFromItemStack(ComputerKit.assemble(new ItemStack(block),
                    AbandonedLoadouts.parts(era)).computer());
            if (!computer.buildValid() || computer.ports(PortKind.VIDEO) <= 0) {
                wrong.add(era.path() + (computer.buildValid() ? " has no video output" : " is not whole"));
            }
        }
        helper.assertTrue(wrong.isEmpty(), "every era's computer whole, with a picture: " + wrong);
        helper.succeed();
    }

    /*
     * A working building's rack server and Mainframe of every era show a picture too: each holds the plainest graphics
     * card of its era its board takes, since a Mainframe's board drives no screen by itself; the server goes together.
     */
    @GameTest(template = SMALL)
    public static void working_serversAndMainframesOfEveryEraShowAPicture(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        for (final Era era : HardwareEra.WITH_PARTS) {
            final ItemStack server = ComputerKit.assemble(AbandonedLoadouts.server(era),
                    AbandonedLoadouts.serverParts(era)).computer();
            if (server.isEmpty() || MachinePorts.of(ServerItem.build(server), PortKind.VIDEO) <= 0) {
                wrong.add(era.path() + (server.isEmpty() ? " server does not go together" : " server"));
            }
            if (MachinePorts.of(ServerItem.buildFrom(AbandonedLoadouts.mainframeParts(era), false),
                    PortKind.VIDEO) <= 0) {
                wrong.add(era.path() + " Mainframe");
            }
        }
        helper.assertTrue(wrong.isEmpty(), "every era's server and Mainframe with a picture: " + wrong);
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void ruin_chestsDrawFromTheBuildingsTablesOfItsEra(final GameTestHelper helper) {
        place(helper, AbandonedBuilding.ABANDONED_HOUSE, HardwareEra.LEGACY, false);
        final List<ChestBlockEntity> chests = found(helper, ChestBlockEntity.class);
        helper.assertTrue(!chests.isEmpty(), "the house has its chests");
        int main = 0;
        for (final ChestBlockEntity chest : chests) {
            final ResourceLocation table = chest.getLootTable() == null ? null : chest.getLootTable().location();
            if (AbandonedLoot.main(AbandonedBuilding.ABANDONED_HOUSE, HardwareEra.LEGACY).equals(table)) {
                main++;
            } else {
                helper.assertValueEqual(table, AbandonedLoot.table(AbandonedBuilding.ABANDONED_HOUSE,
                        HardwareEra.LEGACY), "each other chest draws from the house's table of the Legacy");
            }
        }
        helper.assertValueEqual(main, 1, "one main chest, with the way to a graphical system");
        for (final AbstractSmallComputerBlockEntity computer : found(helper, AbstractSmallComputerBlockEntity.class)) {
            helper.assertTrue(!computer.isAutoStart(), "a ruin's computer is set to nothing");
        }
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void factory_machinesFormedTheStationLinkedToItsComputer(final GameTestHelper helper) {
        place(helper, AbandonedBuilding.ELECTRONICS_FACTORY, HardwareEra.STANDARD, true);
        helper.assertTrue(helper.getBlockEntity(FOOT.offset(INTERFACE)) instanceof CableBlockEntity cable
                && cable.parts().has(Direction.WEST), "the Crafting Interface on its cable, against the inlet");
        helper.assertTrue(!found(helper, BatteryBankBlockEntity.class).isEmpty()
                && found(helper, BatteryBankBlockEntity.class).getFirst().store().stored() > 0,
                "the working factory's battery bank is charged");
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.getBlockEntity(FOOT.offset(LITHO_TERMINAL)) instanceof ChainMachineBlockEntity
                    station && station.formed(), "the Lithography Station stands formed");
            final OptionalLong owner = PeripheralLinks.discoverOwner(helper.getLevel(),
                    helper.absolutePos(FOOT.offset(LITHO_PORT)).asLong());
            helper.assertTrue(owner.isPresent() && owner.getAsLong()
                            == helper.absolutePos(FOOT.offset(LITHO_COMPUTER)).asLong(),
                    "its peripheral port reaches its computer of the era before along the cable");
        });
    }

    /*
     * The supercomputing centre's plant stands as its yard and its hall draw it: the Chiller and the two Cooling Towers
     * formed, and a CDU at the head of each row of racks, whole, each of its parts bound to it.
     */
    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void supercomputingCentre_plantStandsFormedItsCdusWhole(final GameTestHelper helper) {
        place(helper, AbandonedBuilding.SUPERCOMPUTING_CENTRE, HardwareEra.STANDARD, true);
        final List<CduBlockEntity> cdus = found(helper, CduBlockEntity.class);
        helper.assertTrue(cdus.size() == 2, "a CDU at the head of each row of racks: " + cdus.size());
        for (final CduBlockEntity cdu : cdus) {
            final BlockPos origin = cdu.getBlockPos();
            for (final BlockPos part : ServerRackStructure.allPositions(origin, cdu.getBlockState().getValue(
                    CduBlock.FACING))) {
                helper.assertTrue(part.equals(origin) || helper.getLevel().getBlockEntity(part)
                        instanceof BigBlockPartBlockEntity bound && origin.equals(bound.originPos()), "the CDU at "
                        + helper.relativePos(origin) + " has its part at " + helper.relativePos(part));
            }
        }
        helper.succeedWhen(() -> {
            final Map<String, Integer> formed = new HashMap<>();
            for (final ChainMachineBlockEntity machine : found(helper, ChainMachineBlockEntity.class)) {
                if (machine.formed()) {
                    formed.merge(BuiltInRegistries.BLOCK.getKey(machine.getBlockState().getBlock()).getPath(), 1,
                            Integer::sum);
                }
            }
            helper.assertTrue(formed.getOrDefault("chiller_terminal", 0) == 1
                    && formed.getOrDefault("cooling_tower_terminal", 0) == 2,
                    "the Chiller and the two Cooling Towers stand formed: " + formed);
        });
    }

    /*
     * A working supercomputing centre is one machine on one network: every rack on the fabric behind its row, which the
     * HBW Interface joins to its Mainframe's network, with the control room's computers; every screen on an output of
     * its own; the battery banks reaching every rack, the Mainframe, the desks, the CDUs and the plant's power entries;
     * and each rack's water inlet under its row's supply from a CDU's racks' outlet, its outlet under the return to the
     * CDU's racks' inlet.
     */
    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void supercomputingCentre_isOneMachineOnOneNetwork(final GameTestHelper helper) {
        centreOnOneNetwork(helper, HardwareEra.STANDARD);
    }

    /* The same in the Advanced, its fabric the OSFP cable and its interface the Advanced's. */
    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void supercomputingCentre_isOneMachineOnOneNetworkInTheAdvanced(final GameTestHelper helper) {
        centreOnOneNetwork(helper, HardwareEra.ADVANCED);
    }

    /*
     * A working supercomputing centre's plant cools its racks: its loops filled as a player fills them, plain water at
     * each CDU's plant inlet and at the Chiller's tower inlet, and given the racks' warm water at each CDU and the
     * towers' make-up, every rack has its CDU's chilled water; the CDUs' warm water goes to the Chiller, whose cold
     * water comes back to both CDUs, and the Chiller's warm water to both towers, whose cold water comes back to it.
     */
    @GameTest(template = ARENA, timeoutTicks = CENTRE_PLANT_TICKS)
    public static void supercomputingCentre_plantCoolsEveryRack(final GameTestHelper helper) {
        place(helper, AbandonedBuilding.SUPERCOMPUTING_CENTRE, HardwareEra.STANDARD, true);
        final Set<BlockPos> powered = poweredFromBanks(helper);
        powerEntriesReached(helper, powered);
        final List<CduBlockEntity> cdus = found(helper, CduBlockEntity.class);
        final List<ServerRackBlockEntity> racks = found(helper, ServerRackBlockEntity.class);
        // The racks at work, each hotter than its air takes away, so each draws its chilled water.
        racks.forEach(rack -> TestComputerLoad.full(helper, rack));
        final List<ChainMachineBlockEntity> chillers = new ArrayList<>();
        final List<ChainMachineBlockEntity> towers = new ArrayList<>();
        final Set<BlockPos> watered = new HashSet<>();
        helper.startSequence().thenWaitUntil(() -> plant(helper, chillers, towers, 1, 2)).thenExecute(() -> {
            for (final CduBlockEntity cdu : cdus) {
                final CduPorts ports = cduPorts(helper, cdu);
                fillAt(helper, ports.racksIn(), CoolingWater.HOT.get(), CDU_WATER);
                fillAt(helper, ports.plantIn(), Fluids.WATER, CDU_WATER);
            }
            pour(helper, chillers.getFirst(), Fluids.WATER, ChillerBlockEntity.towerShare(cdus.size() * CDU_WATER));
            for (final ChainMachineBlockEntity tower : towers) {
                pour(helper, tower, Fluids.WATER, MAKE_UP);
            }
        }).thenWaitUntil(() -> {
            for (final ServerRackBlockEntity rack : racks) {
                for (final BlockPos port : rackPorts(rack)) {
                    if (rack.coolantPort(port).getFluidInTank(0).getAmount() > 0) {
                        watered.add(rack.getBlockPos());
                    }
                }
            }
            helper.assertTrue(watered.size() == racks.size(), "every rack has its chilled water: " + watered.size()
                    + " of " + racks.size());
            for (final CduBlockEntity cdu : cdus) {
                helper.assertTrue(holds(cdu, CoolingWater.COLD.get()), "the Chiller's cold water came back to the CDU"
                        + " at " + helper.relativePos(cdu.getBlockPos()));
            }
            helper.assertTrue(holds(chillers.getFirst(), CoolingWater.COLD.get()), "the towers' cold water came back"
                    + " to the Chiller");
        }).thenSucceed();
    }

    /*
     * A working datacenter is one network: its Mainframe in the hall; over each hot aisle as many Server Routers as
     * the era's rack budget asks, each taking the network on its back and giving the racks whose backs touch its length
     * of tray a section on its bottom, every rack in a section and managed; the operations room's computers on the
     * Mainframe's network, each of their screens on an output of its own; every machine able to show a picture; and the
     * battery banks of the UPS room reaching every rack, the Mainframe and the desks along the power wire.
     */
    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void datacenter_isOneNetworkPoweredByItsBanks(final GameTestHelper helper) {
        oneNetworkPowered(helper, HardwareEra.STANDARD);
    }

    /* The same in the Legacy, the oldest datacenter: its backbone the HBW cable, its routers of four racks. */
    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void datacenter_isOneNetworkPoweredByItsBanksInTheLegacy(final GameTestHelper helper) {
        oneNetworkPowered(helper, HardwareEra.LEGACY);
    }

    /* The same in the Transition, its routers of eight racks. */
    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void datacenter_isOneNetworkPoweredByItsBanksInTheTransition(final GameTestHelper helper) {
        oneNetworkPowered(helper, HardwareEra.TRANSITION);
    }

    /* The same in the Advanced, one router over each aisle. */
    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void datacenter_isOneNetworkPoweredByItsBanksInTheAdvanced(final GameTestHelper helper) {
        oneNetworkPowered(helper, HardwareEra.ADVANCED);
    }

    /*
     * A working datacenter's plant works whole: its two Chillers and its Cooling Tower stand formed, the battery banks
     * reach their power entries, and the condenser water goes round. Its loop filled as a player fills one, plain water
     * at each Chiller's cold inlet, and given the racks' warm water and the tower's make-up, both Chillers chill all of
     * the racks' water; their warm water goes along the warm run to the tower, which cools it, and all of it comes back
     * along the cold run to the Chillers: none is left in a Chiller's warm outlet or the tower's cold one.
     */
    @GameTest(template = ARENA, timeoutTicks = PLANT_TICKS)
    public static void datacenter_plantChillsAndItsWaterGoesRound(final GameTestHelper helper) {
        place(helper, AbandonedBuilding.DATACENTER, HardwareEra.STANDARD, true);
        powerEntriesReached(helper, poweredFromBanks(helper));
        final List<ChainMachineBlockEntity> chillers = new ArrayList<>();
        final List<ChainMachineBlockEntity> towers = new ArrayList<>();
        helper.startSequence().thenWaitUntil(() -> plant(helper, chillers, towers, 2, 1)).thenExecute(() -> {
            for (final ChainMachineBlockEntity chiller : chillers) {
                pour(helper, chiller, Fluids.WATER, ChillerBlockEntity.towerShare(RACKS_WATER));
                pour(helper, chiller, CoolingWater.HOT.get(), RACKS_WATER);
            }
            pour(helper, towers.getFirst(), Fluids.WATER, MAKE_UP);
        }).thenWaitUntil(() -> {
            int back = 0;
            for (final ChainMachineBlockEntity chiller : chillers) {
                final String at = "the Chiller at " + helper.relativePos(chiller.getBlockPos());
                final int chilled = held(helper, chiller, CoolingWater.COLD.get());
                helper.assertTrue(chilled == RACKS_WATER, at + " chilled all of the racks' water: " + chilled);
                helper.assertTrue(held(helper, chiller, CoolingWater.HOT.get()) == 0, at + " sent its warm water on");
                for (int tank = 0; tank < 2; tank++) {
                    if (chiller.inputTank(tank).getFluid().is(CoolingWater.COLD.get())) {
                        back += chiller.inputTank(tank).getFluid().getAmount();
                    }
                }
            }
            helper.assertTrue(held(helper, towers.getFirst(), CoolingWater.COLD.get()) == 0
                    && back == 2 * ChillerBlockEntity.towerShare(RACKS_WATER), "the tower's cold water all came back "
                    + "to the Chillers: " + back);
        }).thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void datacenter_racksFilledMainframeWhole(final GameTestHelper helper) {
        place(helper, AbandonedBuilding.DATACENTER, HardwareEra.STANDARD, true);
        final List<ServerRackBlockEntity> racks = found(helper, ServerRackBlockEntity.class);
        // Its second pair of rows are the Standard's AI Racks, which hold AI Servers and their switches.
        final int all = racks.size();
        racks.removeIf(rack -> rack.getBlockState().getBlock() instanceof AiRackBlock);
        helper.assertTrue(!racks.isEmpty() && racks.size() < all, "the datacenter has its racks, some of them AI "
                + "Racks: " + racks.size() + " of " + all);
        helper.assertTrue(!found(helper, BigBlockPartBlockEntity.class).isEmpty(), "their parts raised");
        for (final ServerRackBlockEntity rack : racks) {
            final int last = ServerRackBlockEntity.CAPACITY_U - 1;
            helper.assertValueEqual(rack.getServers().getStackInSlot(0).getItem(),
                    AbandonedLoadouts.rackUps(HardwareEra.STANDARD).getItem(), "its supply unit at its foot");
            helper.assertValueEqual(rack.getServers().getStackInSlot(last).getItem(),
                    AbandonedLoadouts.kvmSwitch(HardwareEra.STANDARD).getItem(), "its switch at its top");
            final ItemStack server = rack.getServers().getStackInSlot(1);
            helper.assertTrue(server.getItem() instanceof ServerItem
                    && ServerItem.hardware(server).nonEmptyItems().iterator().hasNext(), "a whole server between");
            helper.assertValueEqual(rack.upsReading().permille(), FULL, "its UPS charged");
        }
        helper.succeed();
    }

    @GameTest(template = TURNED, timeoutTicks = 200)
    public static void turned_racksStandWholeUnturned(final GameTestHelper helper) {
        racksStandWhole(helper, Rotation.NONE);
    }

    @GameTest(template = TURNED, timeoutTicks = 200)
    public static void turned_racksStandWholeTurnedAQuarter(final GameTestHelper helper) {
        racksStandWhole(helper, Rotation.CLOCKWISE_90);
    }

    @GameTest(template = TURNED, timeoutTicks = 200)
    public static void turned_racksStandWholeTurnedAHalf(final GameTestHelper helper) {
        racksStandWhole(helper, Rotation.CLOCKWISE_180);
    }

    @GameTest(template = TURNED, timeoutTicks = 200)
    public static void turned_racksStandWholeTurnedAQuarterBack(final GameTestHelper helper) {
        racksStandWhole(helper, Rotation.COUNTERCLOCKWISE_90);
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void miningFarm_rigsStandWholeOnTheirShelves(final GameTestHelper helper) {
        place(helper, AbandonedBuilding.MINING_FARM, HardwareEra.STANDARD, true);
        final List<MiningComputerBlockEntity> rigs = found(helper, MiningComputerBlockEntity.class);
        helper.assertTrue(!rigs.isEmpty(), "the mining farm has its Mining Computers");
        helper.assertTrue(!found(helper, BigBlockPartBlockEntity.class).isEmpty(), "their second blocks raised");
        for (final MiningComputerBlockEntity rig : rigs) {
            helper.assertValueEqual(rig.getHardware().getStackInSlot(MiningComputerBlockEntity.MOTHERBOARD_SLOT)
                    .getItem(), AbandonedLoadouts.rigParts(HardwareEra.STANDARD).getFirst().getItem(),
                    "its era's mining board");
            int risers = 0;
            for (int i = 0; i < rig.riserCount(); i++) {
                risers += rig.hasRiser(i) ? 1 : 0;
            }
            helper.assertValueEqual(risers, 6, "a riser in each of its six slots");
            helper.assertValueEqual(rig.seatedCards(), 6, "and a card standing on each");
            helper.assertValueEqual(rig.installedOsId(), AbandonedLoadouts.system(HardwareEra.STANDARD),
                    "its era's system installed");
            helper.assertTrue(rig.isAutoStart(), "set to come up as soon as it has energy");
        }
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void bank_mainframeRunsTheNetworksSystem(final GameTestHelper helper) {
        place(helper, AbandonedBuilding.BANK, HardwareEra.STANDARD, true);
        final List<AbstractCabinetComputerBlockEntity> mainframes = found(helper,
                AbstractCabinetComputerBlockEntity.class);
        helper.assertTrue(!mainframes.isEmpty(), "the bank has its Mainframe in the vault");
        for (final AbstractCabinetComputerBlockEntity mainframe : mainframes) {
            helper.assertValueEqual(mainframe.installedOsId(), AbandonedLoadouts.networkSystem(),
                    "the network's system installed");
            helper.assertTrue(mainframe.isAutoStart(), "set to come up as soon as it has energy");
        }
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void shop_hardwareBoxesDrawFromTheirTablesAndStayOpenOnceOpened(final GameTestHelper helper) {
        place(helper, AbandonedBuilding.COMPUTER_SHOP, HardwareEra.LEGACY, true);
        final List<HardwareBoxBlockEntity> boxes = found(helper, HardwareBoxBlockEntity.class);
        helper.assertTrue(!boxes.isEmpty(), "the shop has its hardware boxes");
        for (final HardwareBoxBlockEntity box : boxes) {
            final BlockState state = box.getBlockState();
            helper.assertValueEqual(state.getValue(HardwareBoxBlock.ERA), 1, "printed with the Legacy's machine");
            if (!state.getValue(HardwareBoxBlock.OPEN)) {
                helper.assertTrue(box.getLootTable() != null, "a closed box draws from its table");
            }
        }
        final HardwareBoxBlockEntity box = boxes.getFirst();
        box.startOpen(helper.makeMockPlayer(GameType.SURVIVAL));
        helper.assertTrue(box.getBlockState().getValue(HardwareBoxBlock.OPEN), "opened once, it stays open");
        helper.succeed();
    }

    /*
     * Every block of every building of every era, worn or whole, and of every village's computer shop is one a player
     * can get: it has an item, or breaking it gives one (a cauldron of water gives the cauldron). The cable gives the
     * lines it holds, and the hardware box is emptied as a chest is.
     */
    @GameTest(template = SMALL)
    public static void buildings_holdOnlyBlocksAPlayerCanGet(final GameTestHelper helper) {
        final List<ResourceLocation> templates = new ArrayList<>();
        for (final AbandonedBuilding building : AbandonedBuilding.values()) {
            for (final Era era : building.eras()) {
                templates.add(AbandonedBuildings.template(building, era, true));
                templates.add(AbandonedBuildings.template(building, era, false));
            }
        }
        VillageShops.KINDS.forEach(kind -> {
            templates.add(VillageShops.template(kind));
            templates.add(NetworkedVillages.template(kind));
        });
        final Map<BlockState, ResourceLocation> states = new LinkedHashMap<>();
        for (final ResourceLocation id : templates) {
            for (final BlockState state : blocksOf(helper, helper.getLevel().getStructureManager().get(id)
                    .orElseThrow()).values()) {
                states.putIfAbsent(state, id);
            }
        }
        final List<String> wrong = new ArrayList<>();
        states.forEach((state, id) -> {
            if (!obtainable(helper, state)) {
                wrong.add(BuiltInRegistries.BLOCK.getKey(state.getBlock()) + " in " + id);
            }
        });
        helper.assertTrue(wrong.isEmpty(), "every block one a player can get: " + wrong.stream().limit(SHOWN)
                .toList());
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void school_isLitAndItsFramesHoldBoxedPrograms(final GameTestHelper helper) {
        place(helper, AbandonedBuilding.SCHOOL, HardwareEra.VINTAGE, true);
        final boolean[] lit = new boolean[1];
        helper.forEveryBlockInStructure(pos -> lit[0] |= helper.getBlockState(pos).getLightEmission(helper.getLevel(),
                helper.absolutePos(pos)) > 0);
        helper.assertTrue(lit[0], "its ceiling lights light the room");
        // Its own arena's frames only: a test beside it may stand a building with frames of its own.
        final List<ItemFrame> frames = helper.getLevel().getEntitiesOfClass(ItemFrame.class, helper.getBounds());
        helper.assertTrue(!frames.isEmpty() && frames.stream().allMatch(frame -> frame.getItem().has(
                ComputingComponents.MEDIA_PAYLOAD.get())), "its frames hold boxed programs");
        helper.succeed();
    }

    /* {@code building}'s template of {@code era} placed at the arena's foot, as the structure places it. */
    private static void place(final GameTestHelper helper, final AbandonedBuilding building, final Era era,
                              final boolean working) {
        final ResourceLocation id = AbandonedBuildings.template(building, era, working);
        final StructureTemplate template = helper.getLevel().getStructureManager().get(id).orElseThrow();
        final BlockPos at = helper.absolutePos(FOOT);
        ChosenElement.placeTemplate(id, template, helper.getLevel(), at, at, new StructurePlaceSettings()
                .addProcessor(new AbandonedMachines(building, era, working)), RandomSource.create(1));
    }

    /*
     * A datacenter's ruin placed as the world places it, a chunk at a time and turned by {@code rotation}, its turned
     * corner at the arena's foot: each of its racks stands whole, every part of it where it faces and bound to it,
     * and none raised over the raised floor's tiles before them.
     */
    private static void racksStandWhole(final GameTestHelper helper, final Rotation rotation) {
        final ResourceLocation id = AbandonedBuildings.template(AbandonedBuilding.DATACENTER, HardwareEra.TRANSITION,
                false);
        final StructureTemplate template = helper.getLevel().getStructureManager().get(id).orElseThrow();
        final BoundingBox turned = template.getBoundingBox(new StructurePlaceSettings().setRotation(rotation),
                BlockPos.ZERO);
        final BlockPos at = helper.absolutePos(FOOT).offset(-turned.minX(), -turned.minY(), -turned.minZ());
        final BoundingBox box = turned.moved(at.getX(), at.getY(), at.getZ());
        for (int cx = box.minX() >> CHUNK_SHIFT; cx <= box.maxX() >> CHUNK_SHIFT; cx++) {
            for (int cz = box.minZ() >> CHUNK_SHIFT; cz <= box.maxZ() >> CHUNK_SHIFT; cz++) {
                final BoundingBox chunk = new BoundingBox(cx << CHUNK_SHIFT, helper.getLevel().getMinBuildHeight(),
                        cz << CHUNK_SHIFT, (cx << CHUNK_SHIFT) + CHUNK_EDGE, helper.getLevel().getMaxBuildHeight(),
                        (cz << CHUNK_SHIFT) + CHUNK_EDGE);
                ChosenElement.placeTemplate(id, template, helper.getLevel(), at, at, new StructurePlaceSettings()
                        .setRotation(rotation).setBoundingBox(chunk).addProcessor(new AbandonedMachines(
                                AbandonedBuilding.DATACENTER, HardwareEra.TRANSITION, false)), RandomSource.create(1));
            }
        }
        final List<ServerRackBlockEntity> racks = found(helper, ServerRackBlockEntity.class);
        helper.assertTrue(!racks.isEmpty(), "the datacenter has its racks");
        for (final ServerRackBlockEntity rack : racks) {
            final BlockPos origin = rack.getBlockPos();
            final Direction facing = rack.getBlockState().getValue(ServerRackBlock.FACING);
            for (final BlockPos part : ServerRackStructure.allPositions(origin, facing)) {
                if (part.equals(origin)) {
                    continue;
                }
                helper.assertTrue(helper.getLevel().getBlockEntity(part) instanceof BigBlockPartBlockEntity bound
                        && origin.equals(bound.originPos()), "the rack at " + helper.relativePos(origin) + " facing "
                        + facing + " has its part at " + helper.relativePos(part) + ", bound to it: "
                        + helper.getLevel().getBlockState(part));
            }
        }
        final int tiles = template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.IRON_TRAPDOOR,
                false).size();
        final int[] laid = new int[1];
        helper.forEveryBlockInStructure(pos -> laid[0] += helper.getBlockState(pos).is(Blocks.IRON_TRAPDOOR) ? 1 : 0);
        helper.assertValueEqual(laid[0], tiles, "the raised floor's tiles all laid");
        helper.succeed();
    }

    /*
     * Every block the power wire reaches from the arena's battery banks: the cables holding it, joined block to block,
     * and every block beside them.
     */
    static Set<BlockPos> poweredFromBanks(final GameTestHelper helper) {
        final CableType wire = SharedEnergy.INSULATED_COPPER_CABLE.get();
        final Set<BlockPos> reached = new HashSet<>();
        final Deque<BlockPos> open = new ArrayDeque<>();
        found(helper, BatteryBankBlockEntity.class).forEach(bank -> open.add(bank.getBlockPos()));
        final Set<BlockPos> seen = new HashSet<>(open);
        while (!open.isEmpty()) {
            final BlockPos at = open.poll();
            for (final Direction side : Direction.values()) {
                final BlockPos next = at.relative(side);
                reached.add(next);
                if (seen.add(next) && helper.getLevel().getBlockEntity(next) instanceof CableBlockEntity cable
                        && cable.holds(wire)) {
                    open.add(next);
                }
            }
        }
        return reached;
    }

    /* A working datacenter of {@code era} placed, then checked as one network powered by its banks. */
    private static void oneNetworkPowered(final GameTestHelper helper, final Era era) {
        place(helper, AbandonedBuilding.DATACENTER, era, true);
        final List<MainframeBlockEntity> mainframes = found(helper, MainframeBlockEntity.class);
        final List<ServerRouterBlockEntity> routers = found(helper, ServerRouterBlockEntity.class);
        final List<ServerRackBlockEntity> racks = found(helper, ServerRackBlockEntity.class);
        final List<AbstractSmallComputerBlockEntity> desks = found(helper, AbstractSmallComputerBlockEntity.class);
        helper.assertTrue(mainframes.size() == 1 && mainframes.getFirst().buildValid(), "one Mainframe, whole");
        final MainframeBlockEntity mainframe = mainframes.getFirst();
        helper.assertTrue(!routers.isEmpty() && routers.stream().allMatch(router -> router.era() == era),
                "Server Routers of the era: " + routers.size());
        helper.assertTrue(!desks.isEmpty() && desks.stream().allMatch(AbstractSmallComputerBlockEntity::buildValid),
                "the operations room's computers, whole");
        helper.assertTrue(mainframe.ports(PortKind.VIDEO) > 0 && racks.stream().allMatch(rack -> rack.ports(
                PortKind.VIDEO) > 0), "the Mainframe and every rack's servers show a picture");
        final Set<BlockPos> powered = poweredFromBanks(helper);
        helper.assertTrue(reaches(helper, powered, mainframe.getBlockPos()), "the banks reach the Mainframe");
        for (final AbstractSmallComputerBlockEntity desk : desks) {
            helper.assertTrue(powered.contains(desk.getBlockPos()), "the banks reach the computer at "
                    + helper.relativePos(desk.getBlockPos()));
        }
        for (final ServerRackBlockEntity rack : racks) {
            helper.assertTrue(ServerRackStructure.allPositions(rack.getBlockPos(), rack.getBlockState().getValue(
                    ServerRackBlock.FACING)).stream().anyMatch(powered::contains), "the banks reach the rack at "
                    + helper.relativePos(rack.getBlockPos()));
        }
        helper.succeedWhen(() -> {
            screensOnOutputsOfTheirOwn(helper);
            final Set<Long> inSections = new HashSet<>();
            for (final ServerRouterBlockEntity router : routers) {
                router.recomputeNow();
                final Direction front = router.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
                final String at = "the router at " + helper.relativePos(router.getBlockPos());
                helper.assertTrue(router.inputFace() == front, at + " takes the network on its front: "
                        + router.inputFace());
                helper.assertTrue(router.unmanagedRacks().isEmpty(), at + " manages every rack it reaches: "
                        + router.unmanagedRacks().size() + " over");
                for (final DatacenterSection section : router.sections()) {
                    helper.assertTrue(section.face() == Direction.DOWN, at + " gives its section below: "
                            + section.face());
                    helper.assertTrue(inSections.stream().noneMatch(section.rackPositions()::contains), at
                            + " shares no rack with another router");
                    inSections.addAll(section.rackPositions());
                }
            }
            for (final ServerRackBlockEntity rack : racks) {
                helper.assertTrue(inSections.contains(rack.getBlockPos().asLong()), "the rack at "
                        + helper.relativePos(rack.getBlockPos()) + " in a section");
            }
            for (final AbstractSmallComputerBlockEntity desk : desks) {
                helper.assertTrue(mainframe.nativeNetworkUuid().equals(desk.networkUuid()), "the computer at "
                        + helper.relativePos(desk.getBlockPos()) + " on the Mainframe's network");
            }
        });
    }

    /*
     * Every screen of the arena finds its computer, and no computer drives more screens than it has video outputs:
     * each screen a player turns to shows a picture.
     */
    static void screensOnOutputsOfTheirOwn(final GameTestHelper helper) {
        final Map<Long, Integer> driven = new HashMap<>();
        for (final MonitorBlockEntity monitor : found(helper, MonitorBlockEntity.class)) {
            final OptionalLong owner = PeripheralLinks.discoverOwner(helper.getLevel(),
                    monitor.getBlockPos().asLong());
            helper.assertTrue(owner.isPresent(), "the screen at " + helper.relativePos(monitor.getBlockPos())
                    + " finds its computer");
            driven.merge(owner.getAsLong(), 1, Integer::sum);
        }
        driven.forEach((owner, screens) -> {
            final BlockPos at = BlockPos.of(owner);
            helper.assertTrue(helper.getLevel().getBlockEntity(at) instanceof IPeripheralOwner computer
                    && computer.ports(PortKind.VIDEO) >= screens, "the computer at " + helper.relativePos(at)
                    + " has an output for each of its " + screens + " screens");
        });
    }

    /* Pours {@code amount} of {@code fluid} into the machine's inlet that takes it. */
    private static void pour(final GameTestHelper helper, final ChainMachineBlockEntity machine, final Fluid fluid,
                             final int amount) {
        final IFluidHandler inlet = plantPort(helper, machine, true, fluid);
        if (inlet == null || inlet.fill(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE) != amount) {
            throw new IllegalStateException("no inlet took " + amount + " mB of " + BuiltInRegistries.FLUID.getKey(
                    fluid));
        }
    }

    /* How much of {@code fluid} the machine's outlet that gives it holds. */
    private static int held(final GameTestHelper helper, final ChainMachineBlockEntity machine, final Fluid fluid) {
        final IFluidHandler outlet = plantPort(helper, machine, false, fluid);
        return outlet == null ? 0 : outlet.drain(new FluidStack(fluid, Integer.MAX_VALUE),
                IFluidHandler.FluidAction.SIMULATE).getAmount();
    }

    /* The machine's inlet, or outlet, bound to {@code fluid}, as a pipe on it sees it, or none. */
    private static IFluidHandler plantPort(final GameTestHelper helper, final ChainMachineBlockEntity machine,
                                           final boolean inlet, final Fluid fluid) {
        final MachineStructure structure = machine.structure();
        if (structure == null) {
            return null;
        }
        final ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
        for (final MachineStructure.PortAt port : structure.ports()) {
            if (port.kind().input() == inlet && machine.portProducts(port.pos()).contains(id)) {
                return helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, port.pos(),
                        ChainMachineSite.portSide(helper, port.pos(), Capabilities.FluidHandler.BLOCK));
            }
        }
        return null;
    }

    /* A working supercomputing centre of {@code era} placed, then checked as one machine on one network. */
    private static void centreOnOneNetwork(final GameTestHelper helper, final Era era) {
        place(helper, AbandonedBuilding.SUPERCOMPUTING_CENTRE, era, true);
        final List<MainframeBlockEntity> mainframes = found(helper, MainframeBlockEntity.class);
        final List<HbwInterfaceBlockEntity> interfaces = found(helper, HbwInterfaceBlockEntity.class);
        final List<ServerRackBlockEntity> racks = found(helper, ServerRackBlockEntity.class);
        final List<AbstractSmallComputerBlockEntity> desks = found(helper, AbstractSmallComputerBlockEntity.class);
        final List<CduBlockEntity> cdus = found(helper, CduBlockEntity.class);
        helper.assertTrue(mainframes.size() == 1 && mainframes.getFirst().buildValid(), "one Mainframe, whole");
        helper.assertTrue(interfaces.size() == 1, "one HBW Interface: " + interfaces.size());
        helper.assertTrue(!desks.isEmpty() && desks.stream().allMatch(AbstractSmallComputerBlockEntity::buildValid),
                "the control room's computers, whole");
        final MainframeBlockEntity mainframe = mainframes.getFirst();
        helper.assertTrue(mainframe.ports(PortKind.VIDEO) > 0 && racks.stream().allMatch(rack -> rack.ports(
                PortKind.VIDEO) > 0), "the Mainframe and every rack's nodes show a picture");
        final Set<BlockPos> powered = poweredFromBanks(helper);
        helper.assertTrue(reaches(helper, powered, mainframe.getBlockPos()), "the banks reach the Mainframe");
        for (final AbstractSmallComputerBlockEntity desk : desks) {
            helper.assertTrue(powered.contains(desk.getBlockPos()), "the banks reach the computer at "
                    + helper.relativePos(desk.getBlockPos()));
        }
        for (final ServerRackBlockEntity rack : racks) {
            helper.assertTrue(reaches(helper, powered, rack.getBlockPos()), "the banks reach the rack at "
                    + helper.relativePos(rack.getBlockPos()));
        }
        powerEntriesReached(helper, powered);
        final List<Set<BlockPos>> supplies = new ArrayList<>();
        final List<Set<BlockPos>> returns = new ArrayList<>();
        for (final CduBlockEntity cdu : cdus) {
            final CduPorts ports = cduPorts(helper, cdu);
            helper.assertTrue(powered.contains(ports.energy()), "the banks reach the back of the CDU at "
                    + helper.relativePos(cdu.getBlockPos()));
            supplies.add(pipeRun(helper, ports.racksOut().above()));
            returns.add(pipeRun(helper, ports.racksIn().above()));
        }
        for (final ServerRackBlockEntity rack : racks) {
            final List<BlockPos> ports = rackPorts(rack);
            final String at = "the rack at " + helper.relativePos(rack.getBlockPos());
            helper.assertTrue(ports.size() == 2 && supplies.stream().anyMatch(run -> run.contains(ports.getFirst()
                    .above())), at + " takes its water from a CDU's supply");
            helper.assertTrue(returns.stream().anyMatch(run -> run.contains(ports.getLast().above())), at
                    + " gives its water back to a CDU's return");
        }
        helper.succeedWhen(() -> {
            screensOnOutputsOfTheirOwn(helper);
            final HbwInterfaceBlockEntity hbw = interfaces.getFirst();
            helper.assertTrue(mainframe.nativeNetworkUuid().equals(hbw.networkUuid()), "the HBW Interface on the "
                    + "Mainframe's network");
            // The interface finds every node on the fabric: those its cluster's slots take, and the rest.
            final int nodes = racks.stream().mapToInt(rack -> rack.computerSlots().size()).sum();
            helper.assertTrue(nodes > 0 && hbw.clusterSlots().size() + hbw.unslottedNodes() == nodes, "every rack's "
                    + "nodes on the fabric: " + (hbw.clusterSlots().size() + hbw.unslottedNodes()) + " of " + nodes);
            for (final AbstractSmallComputerBlockEntity desk : desks) {
                helper.assertTrue(mainframe.nativeNetworkUuid().equals(desk.networkUuid()), "the computer at "
                        + helper.relativePos(desk.getBlockPos()) + " on the Mainframe's network");
            }
        });
    }

    /* Every power entry of the arena's machines reached by the battery banks' power wire. */
    static void powerEntriesReached(final GameTestHelper helper, final Set<BlockPos> powered) {
        helper.forEveryBlockInStructure(pos -> {
            if (helper.getBlockState(pos).is(ChainMachineBlocks.POWER_ENTRY.get())) {
                helper.assertTrue(powered.contains(helper.absolutePos(pos)), "the banks reach the power entry at "
                        + pos);
            }
        });
    }

    /* The arena's formed Chillers and Cooling Towers told into {@code chillers} and {@code towers}, so many of each. */
    static void plant(final GameTestHelper helper, final List<ChainMachineBlockEntity> chillers,
                      final List<ChainMachineBlockEntity> towers, final int chillersWanted, final int towersWanted) {
        chillers.clear();
        towers.clear();
        for (final ChainMachineBlockEntity machine : found(helper, ChainMachineBlockEntity.class)) {
            final String name = BuiltInRegistries.BLOCK.getKey(machine.getBlockState().getBlock()).getPath();
            if (machine.formed() && "chiller_terminal".equals(name)) {
                chillers.add(machine);
            } else if (machine.formed() && "cooling_tower_terminal".equals(name)) {
                towers.add(machine);
            }
        }
        helper.assertTrue(chillers.size() == chillersWanted && towers.size() == towersWanted, "the plant formed: "
                + chillers.size() + " Chillers, " + towers.size() + " towers");
    }

    /*
     * A CDU's water ports, the four top blocks it takes water at from above, by what each does, and the place behind
     * its back where its energy comes in.
     */
    record CduPorts(BlockPos racksOut, BlockPos racksIn, BlockPos plantIn, BlockPos plantOut, BlockPos energy) {
    }

    /*
     * {@code cdu}'s ports, told apart by what each takes: the racks' warm water, plain water at the plant's inlet,
     * nothing at the two outlets, of which the racks' stands in the same column across the CDU as the racks' inlet.
     */
    static CduPorts cduPorts(final GameTestHelper helper, final CduBlockEntity cdu) {
        final Direction facing = cdu.getBlockState().getValue(CduBlock.FACING);
        final Direction.Axis across = facing.getClockWise().getAxis();
        final List<BlockPos> outlets = new ArrayList<>();
        BlockPos racksIn = null;
        BlockPos plantIn = null;
        for (final BlockPos part : ServerRackStructure.allPositions(cdu.getBlockPos(), facing)) {
            if (part.equals(cdu.getBlockPos())) {
                continue;
            }
            final IFluidHandler port = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, part,
                    Direction.UP);
            if (port == null) {
                continue;
            }
            if (port.fill(new FluidStack(CoolingWater.HOT.get(), 1), IFluidHandler.FluidAction.SIMULATE) > 0) {
                racksIn = part;
            } else if (port.fill(new FluidStack(Fluids.WATER, 1), IFluidHandler.FluidAction.SIMULATE) > 0) {
                plantIn = part;
            } else {
                outlets.add(part);
            }
        }
        if (racksIn == null || plantIn == null || outlets.size() != 2) {
            throw new IllegalStateException("the CDU at " + cdu.getBlockPos() + " has not its four water ports");
        }
        final BlockPos column = racksIn;
        final BlockPos racksOut = outlets.stream().filter(out -> out.get(across) == column.get(across)).findFirst()
                .orElseThrow();
        // Its energy comes in at the foot of the racks' inlet's column, from behind its back.
        final BlockPos energy = new BlockPos(racksIn.getX(), cdu.getBlockPos().getY(), racksIn.getZ()).relative(facing
                .getOpposite());
        return new CduPorts(racksOut, racksIn, plantIn, outlets.get(outlets.get(0).equals(racksOut) ? 1 : 0), energy);
    }

    /* {@code rack}'s two water ports, the inlet first: the top blocks its coolant answers for. */
    static List<BlockPos> rackPorts(final ServerRackBlockEntity rack) {
        BlockPos inlet = null;
        BlockPos outlet = null;
        for (final BlockPos part : ServerRackStructure.allPositions(rack.getBlockPos(), rack.getBlockState().getValue(
                ServerRackBlock.FACING))) {
            final IFluidHandler port = rack.coolantPort(part);
            if (port == null) {
                continue;
            }
            if (port.fill(new FluidStack(CoolingWater.COLD.get(), 1), IFluidHandler.FluidAction.SIMULATE) > 0) {
                inlet = part;
            } else {
                outlet = part;
            }
        }
        return inlet == null || outlet == null ? List.of() : List.of(inlet, outlet);
    }

    /* Fills {@code amount} of {@code fluid} into the port that takes water from above at {@code port}. */
    private static void fillAt(final GameTestHelper helper, final BlockPos port, final Fluid fluid, final int amount) {
        final IFluidHandler handler = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, port,
                Direction.UP);
        if (handler == null || handler.fill(new FluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE)
                != amount) {
            throw new IllegalStateException("the port at " + port + " took not " + amount + " mB of "
                    + BuiltInRegistries.FLUID.getKey(fluid));
        }
    }

    /* Whether one of {@code machine}'s input tanks holds {@code fluid}. */
    private static boolean holds(final ProcessingMachineBlockEntity machine, final Fluid fluid) {
        for (int tank = 0; tank < machine.layout().inputTanks(); tank++) {
            if (machine.inputTank(tank).getFluid().is(fluid)) {
                return true;
            }
        }
        return false;
    }

    /* The pipe run through {@code at}: the cable blocks joined to it that hold the copper pipe dyed as it is. */
    static Set<BlockPos> pipeRun(final GameTestHelper helper, final BlockPos at) {
        final CableType pipe = SharedPipes.COPPER_PIPE.get();
        final Set<BlockPos> run = new HashSet<>();
        if (!(helper.getLevel().getBlockEntity(at) instanceof CableBlockEntity first) || first.wire(pipe) == null) {
            return run;
        }
        final Optional<DyeColor> colour = first.wire(pipe).colour();
        final Deque<BlockPos> open = new ArrayDeque<>(List.of(at));
        run.add(at);
        while (!open.isEmpty()) {
            final BlockPos here = open.poll();
            for (final Direction side : Direction.values()) {
                final BlockPos next = here.relative(side);
                if (!run.contains(next) && helper.getLevel().getBlockEntity(next) instanceof CableBlockEntity cable
                        && cable.wire(pipe) != null && cable.wire(pipe).colour().equals(colour)) {
                    run.add(next);
                    open.add(next);
                }
            }
        }
        return run;
    }

    /* Whether the power reaches the machine whose origin is {@code origin}, at its origin or at any of its parts. */
    static boolean reaches(final GameTestHelper helper, final Set<BlockPos> powered, final BlockPos origin) {
        return powered.stream().anyMatch(pos -> pos.equals(origin)
                || helper.getLevel().getBlockEntity(pos) instanceof BigBlockPartBlockEntity part
                && origin.equals(part.originPos()));
    }

    /* Whether a player can get {@code state}: its item, or what breaking it with a pickaxe gives. */
    static boolean obtainable(final GameTestHelper helper, final BlockState state) {
        final Block block = state.getBlock();
        if (state.isAir() || block.asItem() != Items.AIR || block instanceof CableBlock
                || block instanceof HardwareBoxBlock) {
            return true;
        }
        return !state.getDrops(new LootParams.Builder(helper.getLevel()).withParameter(LootContextParams.ORIGIN,
                Vec3.ZERO).withParameter(LootContextParams.TOOL, new ItemStack(Items.NETHERITE_PICKAXE))).isEmpty();
    }

    /* Every block {@code template} holds, by its place in it, as it was saved. */
    static Map<BlockPos, BlockState> blocksOf(final GameTestHelper helper, final StructureTemplate template) {
        final CompoundTag saved = template.save(new CompoundTag());
        final HolderGetter<Block> blocks = helper.getLevel().holderLookup(Registries.BLOCK);
        final List<BlockState> palette = new ArrayList<>();
        for (final Tag state : saved.getList("palette", Tag.TAG_COMPOUND)) {
            palette.add(NbtUtils.readBlockState(blocks, (CompoundTag) state));
        }
        final Map<BlockPos, BlockState> out = new HashMap<>();
        for (final Tag tag : saved.getList("blocks", Tag.TAG_COMPOUND)) {
            final CompoundTag block = (CompoundTag) tag;
            final ListTag pos = block.getList("pos", Tag.TAG_INT);
            out.put(new BlockPos(pos.getInt(0), pos.getInt(1), pos.getInt(2)), palette.get(block.getInt("state")));
        }
        return out;
    }

    /*
     * Takes everything in the arena away once it is checked. A test's world keeps every arena loaded to the end of the
     * run, so a place of hundreds of machines left at work would be on every tick the benchmarks measure after it.
     */
    static void takeDown(final GameTestHelper helper) {
        helper.forEveryBlockInStructure(pos -> helper.getLevel().setBlock(helper.absolutePos(pos),
                Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE
                        | Block.UPDATE_SUPPRESS_DROPS));
        // What the machines held fell out of them, and the people lived there.
        helper.killAllEntities();
    }

    /* Every block entity of {@code type} in the arena. */
    static <T> List<T> found(final GameTestHelper helper, final Class<T> type) {
        final List<T> out = new ArrayList<>();
        helper.forEveryBlockInStructure(pos -> {
            final BlockEntity entity = helper.getLevel().getBlockEntity(helper.absolutePos(pos));
            if (type.isInstance(entity)) {
                out.add(type.cast(entity));
            }
        });
        return out;
    }

    private static LootTable lootTable(final GameTestHelper helper, final ResourceLocation id) {
        return helper.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(
                Registries.LOOT_TABLE, id));
    }

    /* A loot table's file as the server read it, empty where there is none. */
    static String lootFile(final GameTestHelper helper, final ResourceLocation id) throws IOException {
        final ResourceLocation file = ResourceLocation.fromNamespaceAndPath(id.getNamespace(),
                "loot_table/" + id.getPath() + ".json");
        final Optional<Resource> resource = helper.getLevel().getServer().getResourceManager().getResource(file);
        if (resource.isEmpty()) {
            return "";
        }
        try (InputStream in = resource.get().open()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
