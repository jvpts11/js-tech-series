/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.abandoned.AbandonedBuilding;
import dev.jstech.computers.abandoned.AbandonedBuildings;
import dev.jstech.computers.abandoned.AbandonedLoot;
import dev.jstech.computers.abandoned.AbandonedMachines;
import dev.jstech.computers.abandoned.HyperscaleHouse;
import dev.jstech.computers.block.AiRackBlock;
import dev.jstech.computers.block.ImmersionTankStructure;
import dev.jstech.computers.block.ServerRackBlock;
import dev.jstech.computers.block.ServerRackStructure;
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.ServerRouterBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.datacenter.DatacenterSection;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.plant.CduBlockEntity;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.MachineStructure;
import dev.jstech.core.worldgen.structure.ChosenElement;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.gametest.computers.AbandonedBuildingGameTests.CduPorts;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Hyperscale Datacenter (computers/docs/design/survival.md, "Abandoned buildings"): placed as the world places it,
 * a chunk at a time, a working campus of each of its eras is one network, every rack in a section of a Server Router
 * that manages it; its battery hall reaches every machine; its plant stands formed, and from the Exa's and the
 * Advanced's CDUs its water reaches every rack and every tank and goes round by the Chillers and the towers; its racks
 * hold the units of their role; its front and its lobby wear the name of the house it belongs to; and its vault holds
 * the largest models of its era.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class HyperscaleDatacenterGameTests {

    private static final String ARENA = "campus";
    private static final String SMALL = "empty";
    private static final AbandonedBuilding CAMPUS = AbandonedBuilding.HYPERSCALE_DATACENTER;
    private static final BlockPos FOOT = new BlockPos(1, 1, 1);
    private static final int CHUNK_SHIFT = 4;
    private static final int CHUNK_EDGE = 15;
    private static final int SETTLE_TICKS = 600;
    private static final int CHILLERS = 5;
    private static final int TOWERS = 3;
    private static final int AI_SERVERS = 2;

    private HyperscaleDatacenterGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void campus_isOneNetworkPoweredByItsBanks(final GameTestHelper helper) {
        oneCampus(helper, HardwareEra.STANDARD);
    }

    /* The same in the Advanced, its halls the Advanced's AI Racks on chilled water. */
    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void campus_isOneNetworkPoweredAndCooledInTheAdvanced(final GameTestHelper helper) {
        oneCampus(helper, HardwareEra.ADVANCED);
    }

    /* The same in the Exa, with its immersion tanks. */
    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void campus_isOneNetworkPoweredAndCooledInTheExa(final GameTestHelper helper) {
        oneCampus(helper, HardwareEra.EXA);
    }

    /*
     * A campus wears the name of whichever house it belongs to: the band across its front laid cell by cell as the
     * house's letters and ground, its lobby's wall in its ground and its lobby's sign with its name.
     */
    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void front_wearsTheNameOfTheHouseItBelongsTo(final GameTestHelper helper) {
        final List<Marked> marked = marked(helper, HardwareEra.EXA, "house");
        helper.assertTrue(marked.stream().filter(cell -> "front".equals(cell.mark().getString("house"))).count()
                == (long) HyperscaleHouse.BAND_WIDTH * HyperscaleHouse.BAND_HEIGHT, "the whole band is marked");
        // Only the blocks round the house's name, so one arena shows them all, one after another.
        final BoundingBox around = BoundingBox.encapsulatingPositions(marked.stream().map(cell -> helper.absolutePos(
                FOOT.offset(cell.at()))).toList()).orElseThrow();
        for (final HyperscaleHouse house : HyperscaleHouse.values()) {
            place(helper, HardwareEra.EXA, house, around);
            final List<String> wrong = new ArrayList<>();
            for (final Marked cell : marked) {
                final BlockPos at = FOOT.offset(cell.at());
                final String shown = BuiltInRegistries.BLOCK.getKey(helper.getBlockState(at).getBlock()).getPath();
                final String wanted = switch (cell.mark().getString("house")) {
                    case "front" -> switch (house.at(cell.mark().getInt("column"), cell.mark().getInt("row"))) {
                        case LETTER -> house.letters();
                        case GROUND -> house.ground();
                        case NONE -> "air";
                    };
                    case "sign" -> shown;
                    default -> house.ground();
                };
                if (!wanted.equals(shown)) {
                    wrong.add(cell.at() + " is " + shown + ", not " + wanted);
                }
                if (helper.getLevel().getBlockEntity(helper.absolutePos(at)) instanceof SignBlockEntity sign) {
                    helper.assertValueEqual(sign.getFrontText().getMessage(1, false).getString(), house.shown(),
                            "the lobby's sign");
                }
            }
            helper.assertTrue(wrong.isEmpty(), house.shown() + ": " + wrong);
        }
        helper.succeed();
    }

    /* The vault's chest always holds one of its era's largest models, on a disk an AI Server's media slot takes. */
    @GameTest(template = SMALL)
    public static void vault_holdsTheLargestModelsOfItsEra(final GameTestHelper helper) throws IOException {
        for (final Era era : CAMPUS.eras()) {
            final String table = AbandonedBuildingGameTests.lootFile(helper, AbandonedLoot.vault(era));
            helper.assertTrue(table.contains("jsc:pretrained_model") && table.contains("\"parameters\""),
                    "the vault of the " + era.path() + " holds a model of a size of its own");
            final long chests = marks(helper, era, AbandonedMachines.LOOT).stream()
                    .filter(tag -> "vault".equals(tag.getString(AbandonedMachines.LOOT))).count();
            helper.assertValueEqual(chests, 1L, "one vault in the campus of the " + era.path());
        }
        helper.succeed();
    }

    /* A working campus of {@code era} placed a chunk at a time, then checked whole. */
    private static void oneCampus(final GameTestHelper helper, final Era era) {
        placeByChunks(helper, era);
        final List<MainframeBlockEntity> mainframes = found(helper, MainframeBlockEntity.class);
        final List<ServerRouterBlockEntity> routers = found(helper, ServerRouterBlockEntity.class);
        final List<ServerRackBlockEntity> racks = found(helper, ServerRackBlockEntity.class);
        final List<AbstractSmallComputerBlockEntity> desks = found(helper, AbstractSmallComputerBlockEntity.class);
        final List<CduBlockEntity> cdus = found(helper, CduBlockEntity.class);
        helper.assertTrue(mainframes.size() == 1 && mainframes.getFirst().buildValid(), "one Mainframe, whole");
        helper.assertValueEqual((long) racks.size(), marked(helper, era, "machine").stream().filter(cell -> "rack"
                .equals(cell.mark().getString("machine"))).count(), "every rack and tank of the campus stands");
        helper.assertTrue(!routers.isEmpty() && routers.stream().allMatch(router -> router.era() == era),
                "Server Routers of the era: " + routers.size());
        helper.assertTrue(!desks.isEmpty() && desks.stream().allMatch(AbstractSmallComputerBlockEntity::buildValid),
                "the operations centre's computers, whole");
        final MainframeBlockEntity mainframe = mainframes.getFirst();
        helper.assertTrue(mainframe.ports(PortKind.VIDEO) > 0, "the Mainframe shows a picture");
        racksHoldTheirRoles(helper, racks, era);
        final Set<BlockPos> powered = AbandonedBuildingGameTests.poweredFromBanks(helper);
        helper.assertTrue(AbandonedBuildingGameTests.reaches(helper, powered, mainframe.getBlockPos()),
                "the banks reach the Mainframe");
        for (final AbstractSmallComputerBlockEntity desk : desks) {
            helper.assertTrue(powered.contains(desk.getBlockPos()), "the banks reach the computer at "
                    + helper.relativePos(desk.getBlockPos()));
        }
        for (final ServerRackBlockEntity rack : racks) {
            helper.assertTrue(powered.stream().anyMatch(pos -> pos.equals(rack.getBlockPos()))
                    || AbandonedBuildingGameTests.reaches(helper, powered, rack.getBlockPos()),
                    "the banks reach the rack at " + helper.relativePos(rack.getBlockPos()));
        }
        AbandonedBuildingGameTests.powerEntriesReached(helper, powered);
        final List<CduPorts> ports = new ArrayList<>();
        for (final CduBlockEntity cdu : cdus) {
            ports.add(AbandonedBuildingGameTests.cduPorts(helper, cdu));
            helper.assertTrue(powered.contains(ports.getLast().energy()), "the banks reach the back of the CDU at "
                    + helper.relativePos(cdu.getBlockPos()));
        }
        watered(helper, racks, ports);
        final List<ChainMachineBlockEntity> chillers = new ArrayList<>();
        final List<ChainMachineBlockEntity> towers = new ArrayList<>();
        helper.startSequence().thenWaitUntil(() -> {
            AbandonedBuildingGameTests.plant(helper, chillers, towers, CHILLERS, TOWERS);
            plantGoesRound(helper, ports, chillers, towers);
            AbandonedBuildingGameTests.screensOnOutputsOfTheirOwn(helper);
            everyRackInASection(helper, routers, racks);
            for (final AbstractSmallComputerBlockEntity desk : desks) {
                helper.assertTrue(mainframe.nativeNetworkUuid().equals(desk.networkUuid()), "the computer at "
                        + helper.relativePos(desk.getBlockPos()) + " on the Mainframe's network");
            }
        }).thenExecute(() -> AbandonedBuildingGameTests.takeDown(helper)).thenSucceed();
    }

    /* Every rack stands whole, its parts bound to it, and holds the units of its role. */
    private static void racksHoldTheirRoles(final GameTestHelper helper, final List<ServerRackBlockEntity> racks,
                                            final Era era) {
        int ai = 0;
        int tapes = 0;
        for (final ServerRackBlockEntity rack : racks) {
            final String at = "the rack at " + helper.relativePos(rack.getBlockPos());
            if (rack instanceof ImmersionTankBlockEntity tank) {
                helper.assertValueEqual(tank.immersionFluid().getFluidAmount(), ImmersionTankBlockEntity.CAPACITY, at
                        + " is a tank full of its fluid");
            } else {
                for (final BlockPos part : ServerRackStructure.allPositions(rack.getBlockPos(), rack.getBlockState()
                        .getValue(ServerRackBlock.FACING))) {
                    helper.assertTrue(part.equals(rack.getBlockPos()) || helper.getLevel().getBlockEntity(part)
                            instanceof BigBlockPartBlockEntity bound && rack.getBlockPos().equals(bound.originPos()), at
                            + " has its part at " + helper.relativePos(part));
                }
            }
            int servers = 0;
            final Set<String> units = new HashSet<>();
            for (int row = 0; row < ServerRackBlockEntity.CAPACITY_U; row++) {
                final ItemStack unit = rack.getServers().getStackInSlot(row);
                units.add(BuiltInRegistries.ITEM.getKey(unit.getItem()).getPath());
                if (unit.getItem() instanceof ServerItem) {
                    servers++;
                    helper.assertTrue(ServerItem.hardware(unit).nonEmptyItems().iterator().hasNext(), at
                            + " holds a whole server in row " + row);
                }
            }
            if (rack.getBlockState().getBlock() instanceof AiRackBlock) {
                ai++;
                helper.assertValueEqual(servers, AI_SERVERS, at + " holds its AI Servers");
                helper.assertTrue(units.stream().anyMatch(unit -> unit.contains("gpu_interconnect_switch"))
                        && units.stream().anyMatch(unit -> unit.contains("high_compute_switch")), at
                        + " holds the switches that join its cards and the racks: " + units);
            }
            for (int slot = 0; slot < rack.tapes().getSlots(); slot++) {
                tapes += rack.tapes().getStackInSlot(slot).isEmpty() ? 0 : 1;
            }
        }
        helper.assertTrue(ai > 0 == era.isAtLeast(HardwareEra.ADVANCED), "AI Racks from the Advanced on: " + ai);
        helper.assertTrue(tapes > 0, "some of the backup row's tapes are left in their libraries");
    }

    /* Every rack and every tank in a section of one router, which manages it. */
    private static void everyRackInASection(final GameTestHelper helper, final List<ServerRouterBlockEntity> routers,
                                            final List<ServerRackBlockEntity> racks) {
        final Set<Long> inSections = new HashSet<>();
        for (final ServerRouterBlockEntity router : routers) {
            router.recomputeNow();
            final String at = "the router at " + helper.relativePos(router.getBlockPos());
            helper.assertTrue(router.inputFace() == router.getBlockState().getValue(HorizontalDirectionalBlock.FACING),
                    at + " takes the network on its front: " + router.inputFace());
            helper.assertTrue(router.unmanagedRacks().isEmpty(), at + " manages every rack it reaches: "
                    + router.unmanagedRacks().size() + " over");
            for (final DatacenterSection section : router.sections()) {
                helper.assertTrue(inSections.stream().noneMatch(section.rackPositions()::contains), at
                        + " shares no rack with another router");
                inSections.addAll(section.rackPositions());
            }
        }
        for (final ServerRackBlockEntity rack : racks) {
            helper.assertTrue(inSections.contains(rack.getBlockPos().asLong()), "the rack at " + helper.relativePos(
                    rack.getBlockPos()) + " in a section");
        }
    }

    /*
     * Every rack with water ports between a CDU's supply and a CDU's return, and every tank, whose exchanger is a CDU's
     * of its own, on the plant's chilled water and its warm water.
     */
    private static void watered(final GameTestHelper helper, final List<ServerRackBlockEntity> racks,
                                final List<CduPorts> cdus) {
        final Set<BlockPos> supply = new HashSet<>();
        final Set<BlockPos> back = new HashSet<>();
        final Set<BlockPos> chilled = new HashSet<>();
        final Set<BlockPos> warm = new HashSet<>();
        for (final CduPorts cdu : cdus) {
            supply.addAll(AbandonedBuildingGameTests.pipeRun(helper, cdu.racksOut().above()));
            back.addAll(AbandonedBuildingGameTests.pipeRun(helper, cdu.racksIn().above()));
            chilled.addAll(AbandonedBuildingGameTests.pipeRun(helper, cdu.plantIn().above()));
            warm.addAll(AbandonedBuildingGameTests.pipeRun(helper, cdu.plantOut().above()));
        }
        for (final ServerRackBlockEntity rack : racks) {
            final String at = "the rack at " + helper.relativePos(rack.getBlockPos());
            if (rack instanceof ImmersionTankBlockEntity) {
                final Direction facing = rack.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
                final Direction end = ImmersionTankStructure.portFace(facing);
                helper.assertTrue(chilled.contains(ImmersionTankStructure.coldInlet(rack.getBlockPos(), facing)
                        .relative(end)) && warm.contains(ImmersionTankStructure.hotOutlet(rack.getBlockPos(), facing)
                        .relative(end)), at + ", a tank, on the plant's chilled and warm water");
                continue;
            }
            if (rack.getBlockState().getBlock() instanceof AiRackBlock) {
                final List<BlockPos> ports = AbandonedBuildingGameTests.rackPorts(rack);
                helper.assertTrue(ports.isEmpty() || supply.contains(ports.getFirst().above())
                        && back.contains(ports.getLast().above()), at + " on a CDU's supply and return");
            }
        }
    }

    /*
     * The plant's water goes round: the CDUs' chilled water comes from every Chiller and their warm water goes to every
     * Chiller; the Chillers' warm water goes to every tower, and the towers' cold water comes back to every Chiller.
     */
    private static void plantGoesRound(final GameTestHelper helper, final List<CduPorts> cdus,
                                       final List<ChainMachineBlockEntity> chillers,
                                       final List<ChainMachineBlockEntity> towers) {
        final Set<BlockPos> chilled = beside(helper, port(chillers.getFirst(), false, CoolingWater.COLD.get()));
        final Set<BlockPos> warm = beside(helper, port(chillers.getFirst(), true, CoolingWater.HOT.get()));
        final Set<BlockPos> toTowers = beside(helper, port(chillers.getFirst(), false, CoolingWater.HOT.get()));
        final Set<BlockPos> fromTowers = beside(helper, port(chillers.getFirst(), true, Fluids.WATER));
        for (final ChainMachineBlockEntity chiller : chillers) {
            final String at = "the Chiller at " + helper.relativePos(chiller.getBlockPos());
            helper.assertTrue(touches(toTowers, port(chiller, false, CoolingWater.HOT.get())), at
                    + " sends its warm water to the towers");
            helper.assertTrue(touches(fromTowers, port(chiller, true, Fluids.WATER)), at
                    + " takes the towers' cold water");
            helper.assertTrue(cdus.isEmpty() || touches(chilled, port(chiller, false, CoolingWater.COLD.get()))
                    && touches(warm, port(chiller, true, CoolingWater.HOT.get())), at + " chills the CDUs' water");
        }
        for (final ChainMachineBlockEntity tower : towers) {
            final String at = "the tower at " + helper.relativePos(tower.getBlockPos());
            helper.assertTrue(touches(toTowers, port(tower, true, CoolingWater.HOT.get())), at
                    + " takes the Chillers' warm water");
            helper.assertTrue(touches(fromTowers, port(tower, false, CoolingWater.COLD.get())), at
                    + " gives its cold water back");
        }
        for (final CduPorts cdu : cdus) {
            helper.assertTrue(chilled.contains(cdu.plantIn().above()) && warm.contains(cdu.plantOut().above()),
                    "the CDU with its inlet at " + helper.relativePos(cdu.plantIn()) + " on the Chillers' water");
        }
    }

    /* The place of the machine's inlet, or outlet, that is bound to {@code fluid}. */
    private static BlockPos port(final ChainMachineBlockEntity machine, final boolean inlet, final Fluid fluid) {
        final MachineStructure structure = machine.structure();
        final ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
        if (structure != null) {
            for (final MachineStructure.PortAt port : structure.ports()) {
                if (port.kind().input() == inlet && machine.portProducts(port.pos()).contains(id)) {
                    return port.pos();
                }
            }
        }
        throw new IllegalStateException("the machine at " + machine.getBlockPos() + " has no port for " + id);
    }

    /* The pipe run laid against {@code port}. */
    private static Set<BlockPos> beside(final GameTestHelper helper, final BlockPos port) {
        final Set<BlockPos> run = new HashSet<>();
        for (final Direction side : Direction.values()) {
            run.addAll(AbandonedBuildingGameTests.pipeRun(helper, port.relative(side)));
        }
        return run;
    }

    private static boolean touches(final Set<BlockPos> run, final BlockPos port) {
        for (final Direction side : Direction.values()) {
            if (run.contains(port.relative(side))) {
                return true;
            }
        }
        return false;
    }

    /* A working campus of {@code era} placed as the world places it, each chunk going through all of it. */
    private static void placeByChunks(final GameTestHelper helper, final Era era) {
        final StructureTemplate template = helper.getLevel().getStructureManager().get(AbandonedBuildings.template(
                CAMPUS, era, true)).orElseThrow();
        final BoundingBox box = template.getBoundingBox(new StructurePlaceSettings(), helper.absolutePos(FOOT));
        for (int cx = box.minX() >> CHUNK_SHIFT; cx <= box.maxX() >> CHUNK_SHIFT; cx++) {
            for (int cz = box.minZ() >> CHUNK_SHIFT; cz <= box.maxZ() >> CHUNK_SHIFT; cz++) {
                place(helper, era, HyperscaleHouse.of(era).getFirst(), new BoundingBox(cx << CHUNK_SHIFT,
                        helper.getLevel().getMinBuildHeight(), cz << CHUNK_SHIFT, (cx << CHUNK_SHIFT) + CHUNK_EDGE,
                        helper.getLevel().getMaxBuildHeight(), (cz << CHUNK_SHIFT) + CHUNK_EDGE));
            }
        }
    }

    /* The part of a working campus of {@code era} within {@code box}, {@code house}'s, at the arena's foot. */
    private static void place(final GameTestHelper helper, final Era era, final HyperscaleHouse house,
                              final BoundingBox box) {
        final ResourceLocation id = AbandonedBuildings.template(CAMPUS, era, true);
        final StructureTemplate template = helper.getLevel().getStructureManager().get(id).orElseThrow();
        final BlockPos at = helper.absolutePos(FOOT);
        ChosenElement.placeTemplate(id, template, helper.getLevel(), at, at, new StructurePlaceSettings()
                .setKnownShape(true).setBoundingBox(box).addProcessor(new AbandonedMachines(CAMPUS, era, true,
                        Optional.of(house))), RandomSource.create(1));
    }

    private static <T> List<T> found(final GameTestHelper helper, final Class<T> type) {
        return AbandonedBuildingGameTests.found(helper, type);
    }

    /**
     * A cell of the template marked with what the processor makes of it.
     *
     * @param at   its place in the template
     * @param mark what it is marked with
     */
    private record Marked(BlockPos at, CompoundTag mark) {
    }

    /* The cells of the campus of {@code era} whose mark says {@code key}. */
    private static List<Marked> marked(final GameTestHelper helper, final Era era, final String key) {
        final List<Marked> out = new ArrayList<>();
        for (final Tag tag : blocks(helper, era)) {
            final CompoundTag block = (CompoundTag) tag;
            final CompoundTag mark = block.getCompound("nbt").getCompound(AbandonedMachines.MARK);
            if (mark.contains(key)) {
                final ListTag pos = block.getList("pos", Tag.TAG_INT);
                out.add(new Marked(new BlockPos(pos.getInt(0), pos.getInt(1), pos.getInt(2)), mark));
            }
        }
        return out;
    }

    /* The data of every cell of the campus of {@code era} that has {@code key}. */
    private static List<CompoundTag> marks(final GameTestHelper helper, final Era era, final String key) {
        return blocks(helper, era).stream().map(block -> ((CompoundTag) block).getCompound("nbt"))
                .filter(data -> data.contains(key)).toList();
    }

    private static ListTag blocks(final GameTestHelper helper, final Era era) {
        return helper.getLevel().getStructureManager().get(AbandonedBuildings.template(CAMPUS, era, true))
                .orElseThrow().save(new CompoundTag()).getList("blocks", Tag.TAG_COMPOUND);
    }
}
