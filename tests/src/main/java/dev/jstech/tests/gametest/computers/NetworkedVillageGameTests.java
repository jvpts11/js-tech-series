/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.abandoned.AbandonedLoadouts;
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.HubBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PrinterBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.villager.ComputerVillagers;
import dev.jstech.computers.villager.NetworkedVillages;
import dev.jstech.computers.villager.VillageMachines;
import dev.jstech.computers.villager.VillageShops;
import dev.jstech.computers.villager.VillagerSettings;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.jstechseries.peripheral.IPeripheralEndpoint;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.worldgen.structure.ChosenElement;
import dev.jstech.core.worldgen.structure.ITemplateChooser;
import dev.jstech.core.worldgen.structure.TemplateChoosers;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Networked Village (computers/docs/design/survival.md, "Villagers"): placed as the world places it, a chunk at a
 * time, a village of each kind and each era is one network, its Mainframe and rack in the Town Hall, every building's
 * computers on it through a router of their own, all of them whole and reached by the batteries' power, every screen
 * on a computer; its servers hold what the village put away; people live in it, each with a bed; and it takes the
 * place of one of the game's villages as often as the server says.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NetworkedVillageGameTests {

    private static final String ARENA = "village";
    private static final String SMALL = "empty";
    private static final BlockPos FOOT = new BlockPos(1, 1, 1);
    private static final int CHUNK_SHIFT = 4;
    private static final int CHUNK_EDGE = 15;
    private static final int SETTLE_TICKS = 400;
    /* Enough draws for each of the five eras to turn up. */
    private static final int DRAWS = 100;
    private static final int COMPUTERS = 13;
    /* What a village puts away: whatever its servers hold is one of these. */
    private static final List<Item> PUT_AWAY = List.of(Items.WHEAT, Items.BREAD, Items.POTATO, Items.CARROT,
            Items.COAL, Items.IRON_INGOT, Items.EMERALD);

    private NetworkedVillageGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void village_ofThePlainsIsOneVintageNetwork(final GameTestHelper helper) {
        oneNetwork(helper, "plains", HardwareEra.VINTAGE);
    }

    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void village_ofTheDesertIsOneLegacyNetwork(final GameTestHelper helper) {
        oneNetwork(helper, "desert", HardwareEra.LEGACY);
    }

    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void village_ofTheSavannaIsOneTransitionNetwork(final GameTestHelper helper) {
        oneNetwork(helper, "savanna", HardwareEra.TRANSITION);
    }

    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void village_ofTheSnowIsOneStandardNetwork(final GameTestHelper helper) {
        oneNetwork(helper, "snowy", HardwareEra.STANDARD);
    }

    @GameTest(template = ARENA, timeoutTicks = SETTLE_TICKS)
    public static void village_ofTheTaigaIsOneAdvancedNetwork(final GameTestHelper helper) {
        oneNetwork(helper, "taiga", HardwareEra.ADVANCED);
    }

    /* A village is of any of the five eras with parts of their own, and its machines are told which. */
    @GameTest(template = SMALL)
    public static void chooser_givesAVillageAnyOfTheFiveEras(final GameTestHelper helper) {
        final ITemplateChooser chooser = TemplateChoosers.get(NetworkedVillages.CHOOSER).orElseThrow();
        for (final String kind : VillageShops.KINDS) {
            final Set<Era> drawn = new HashSet<>();
            for (int seed = 0; seed < DRAWS; seed++) {
                final ITemplateChooser.Choice choice = chooser.choose(helper.getLevel(), BlockPos.ZERO,
                        RandomSource.create(seed), List.of(NetworkedVillages.template(kind)));
                helper.assertValueEqual(choice.template(), NetworkedVillages.template(kind), "the kind's own template");
                if (choice.processors().getFirst() instanceof VillageMachines machines) {
                    helper.assertValueEqual(machines.kind(), kind, "its machines told the kind");
                    drawn.add(machines.era());
                }
            }
            helper.assertTrue(drawn.containsAll(HardwareEra.WITH_PARTS) && drawn.size() == HardwareEra.WITH_PARTS
                    .size(), "every era turns up in the " + kind + ": " + drawn);
        }
        helper.succeed();
    }

    /*
     * The villages stand among the game's own, each kind in place of the game's as often as the server says: none when
     * it says none, only they when it says all, the game's own villages keeping their shares between them.
     */
    @GameTest(template = SMALL)
    public static void villages_takeThePlaceOfTheGamesAsOftenAsTheServerSays(final GameTestHelper helper) {
        final RegistryAccess registries = helper.getLevel().registryAccess();
        for (final String kind : VillageShops.KINDS) {
            helper.assertTrue(registries.registryOrThrow(Registries.STRUCTURE).getHolder(ResourceKey.create(
                    Registries.STRUCTURE, NetworkedVillages.structure(kind))).orElseThrow().is(StructureTags.VILLAGE),
                    "the " + kind + " one is a village to the game");
        }
        final int before = villages(registries).structures().size();
        try {
            for (final double chance : new double[] {0.0, 0.1, 0.5, 1.0}) {
                NetworkedVillages.join(registries, chance);
                int ours = 0;
                int plains = 0;
                int networkedPlains = 0;
                for (final StructureSet.StructureSelectionEntry entry : villages(registries).structures()) {
                    final ResourceLocation id = entry.structure().unwrapKey().map(ResourceKey::location).orElseThrow();
                    ours += id.getPath().startsWith("networked_village/") ? 1 : 0;
                    if (id.equals(ResourceLocation.withDefaultNamespace("village_plains"))) {
                        plains = entry.weight();
                    } else if (id.equals(NetworkedVillages.structure("plains"))) {
                        networkedPlains = entry.weight();
                    }
                }
                helper.assertValueEqual(ours, chance > 0.0 ? VillageShops.KINDS.size() : 0, "of ours at " + chance);
                // It is picked more often than that, for the places whose ground does not suit a whole village.
                final double share = (double) networkedPlains / Math.max(1, plains + networkedPlains);
                helper.assertTrue(chance == 0.0 || chance == 1.0 ? share == chance : share >= chance && plains > 0,
                        "a village of the plains is a networked one as often as " + chance + " and more, the game's "
                                + "own still there for the rest: " + networkedPlains + " to " + plains);
            }
        } finally {
            NetworkedVillages.join(registries, VillagerSettings.networkedVillageChance());
        }
        helper.assertValueEqual(villages(registries).structures().size(), before, "joined again as it was");
        helper.succeed();
    }

    /*
     * A drive found with things on it, as a structure lays one: it carries them itself until it is first read, and
     * then its volume holds them, once.
     */
    @GameTest(template = SMALL)
    public static void foundDrive_givesWhatItCameWithOnce(final GameTestHelper helper) {
        final ItemStack drive = DriveVolumes.bringing(AbandonedLoadouts.disk(HardwareEra.STANDARD),
                Map.of(StorageKey.of(Items.WHEAT), 40L));
        final ItemStack copy = drive.copy();
        helper.assertTrue(DriveVolumes.usedWeight(drive) == 0L, "nothing is counted before it is read");
        helper.assertValueEqual(DriveVolumes.peek(drive).count(StorageKey.of(Items.WHEAT)), 40L, "a look finds them");
        helper.assertTrue(DriveVolumes.usedWeight(drive) > 0L, "and its summary says so");
        DriveVolumes.of(drive).take(StorageKey.of(Items.WHEAT), 40L);
        helper.assertValueEqual(DriveVolumes.peek(drive).count(StorageKey.of(Items.WHEAT)), 0L,
                "taken, they do not come back");
        helper.assertValueEqual(DriveVolumes.of(copy).count(StorageKey.of(Items.WHEAT)), 40L,
                "another found drive has its own");
        DriveVolumes.erase(drive);
        DriveVolumes.erase(copy);
        helper.succeed();
    }

    /* A village of {@code kind} and {@code era} placed a chunk at a time, then checked whole. */
    private static void oneNetwork(final GameTestHelper helper, final String kind, final Era era) {
        placeByChunks(helper, kind, era);
        final List<MainframeBlockEntity> mainframes = found(helper, MainframeBlockEntity.class);
        final List<ServerRackBlockEntity> racks = found(helper, ServerRackBlockEntity.class);
        final List<AbstractSmallComputerBlockEntity> computers = found(helper, AbstractSmallComputerBlockEntity.class);
        helper.assertTrue(mainframes.size() == 1 && mainframes.getFirst().buildValid()
                && mainframes.getFirst().isAutoStart(), "one Mainframe, whole and set to come up");
        helper.assertValueEqual(racks.size(), 1, "one rack beside it");
        helper.assertValueEqual(computers.size(), COMPUTERS, "the village's computers");
        final MainframeBlockEntity mainframe = mainframes.getFirst();
        final ServerRackBlockEntity rack = racks.getFirst();
        helper.assertValueEqual(mainframe.installedOsId(), AbandonedLoadouts.networkSystem(),
                "the Mainframe runs the network's system");
        helper.assertTrue(rack.rackEra() == era && mainframe.ports(PortKind.VIDEO) > 0, "of the village's era");
        // A bare processor heats without end: the Mainframe would stop, and the village's network with it.
        helper.assertValueEqual(mainframe.thermal().bareProcessors(), 0, "of its processors with no cooler over them");
        final Set<BlockPos> powered = AbandonedBuildingGameTests.poweredFromBanks(helper);
        helper.assertTrue(AbandonedBuildingGameTests.reaches(helper, powered, mainframe.getBlockPos())
                && AbandonedBuildingGameTests.reaches(helper, powered, rack.getBlockPos()),
                "the batteries reach the Mainframe and the rack");
        for (final AbstractSmallComputerBlockEntity computer : computers) {
            final String at = "the computer at " + helper.relativePos(computer.getBlockPos());
            helper.assertTrue(computer.buildValid() && computer.isAutoStart(), at + " whole and set to come up");
            helper.assertValueEqual(BuiltInRegistries.BLOCK.getKey(computer.getBlockState().getBlock()).getPath(),
                    (era == HardwareEra.STANDARD ? "" : era.path() + "_") + "personal_computer", at + " is of the era");
            helper.assertTrue(powered.contains(computer.getBlockPos()), "the batteries reach " + at);
        }
        for (final CableBlockEntity cable : found(helper, CableBlockEntity.class)) {
            helper.assertFalse(cable.isEmpty(), "the cable at " + helper.relativePos(cable.getBlockPos())
                    + " holds its lines");
        }
        peopleLiveThere(helper);
        helper.startSequence().thenWaitUntil(() -> {
            AbandonedBuildingGameTests.screensOnOutputsOfTheirOwn(helper);
            final List<BlockPos> off = computers.stream().filter(computer -> !mainframe.nativeNetworkUuid().equals(
                    computer.networkUuid())).map(computer -> helper.relativePos(computer.getBlockPos())).toList();
            helper.assertTrue(off.isEmpty(), "every computer on the village's network, not " + off.size() + ": "
                    + off);
            helper.assertTrue(mainframe.nativeNetworkUuid().equals(rack.networkUuid()), "the rack on it");
            for (final IPeripheralEndpoint device : List.of(only(helper, HubBlockEntity.class),
                    only(helper, PrinterBlockEntity.class))) {
                helper.assertValueEqual(device.linkedOwner().orElse(0L), mainframe.getBlockPos().asLong(),
                        "the server room's hub, and the printer on it, on the Mainframe");
            }
            final NetworkStorage storage = NetworkStorage.of(helper.getLevel(), mainframe.nativeNetworkUuid());
            helper.assertTrue(PUT_AWAY.stream().anyMatch(item -> storage.count(item) > 0),
                    "the network holds what the village put away");
        }).thenExecute(() -> AbandonedBuildingGameTests.takeDown(helper)).thenSucceed();
    }

    /* Villagers, a bed for each, their job sites, an iron golem, and chests of the houses' tables. */
    private static void peopleLiveThere(final GameTestHelper helper) {
        final List<Villager> villagers = helper.getLevel().getEntitiesOfClass(Villager.class, helper.getBounds());
        helper.assertTrue(!villagers.isEmpty(), "villagers live there");
        helper.assertValueEqual(helper.getLevel().getEntitiesOfClass(IronGolem.class, helper.getBounds()).size(), 1,
                "an iron golem keeps it");
        final int[] beds = new int[1];
        final int[] desks = new int[1];
        final int[] benches = new int[1];
        final List<BlockPos> odd = new ArrayList<>();
        helper.forEveryBlockInStructure(pos -> {
            final BlockState state = helper.getBlockState(pos);
            beds[0] += state.is(BlockTags.BEDS) && state.getValue(BedBlock.PART) == BedPart.HEAD ? 1 : 0;
            desks[0] += state.is(ComputerVillagers.PROGRAMMERS_DESK.get()) ? 1 : 0;
            benches[0] += state.is(ComputerVillagers.REPAIR_BENCH.get()) ? 1 : 0;
            if (state.is(Blocks.STRUCTURE_VOID) || state.is(Blocks.JIGSAW) || state.is(Blocks.STRUCTURE_BLOCK)) {
                odd.add(pos);
            }
        });
        helper.assertTrue(beds[0] >= villagers.size(), "a bed for each of the " + villagers.size() + ": " + beds[0]);
        helper.assertTrue(desks[0] > 0 && benches[0] > 0, "the two professions' job sites");
        helper.assertTrue(odd.isEmpty(), "nothing of the template's own is left: " + odd);
        final List<ChestBlockEntity> chests = found(helper, ChestBlockEntity.class);
        helper.assertTrue(!chests.isEmpty() && chests.stream().allMatch(chest -> chest.getLootTable() != null
                && helper.getLevel().getServer().reloadableRegistries().getKeys(Registries.LOOT_TABLE).contains(
                chest.getLootTable().location())), "every chest draws from a table there is");
    }

    private static StructureSet villages(final RegistryAccess registries) {
        return registries.registryOrThrow(Registries.STRUCTURE_SET).getOrThrow(BuiltinStructureSets.VILLAGES);
    }

    private static void placeByChunks(final GameTestHelper helper, final String kind, final Era era) {
        final ResourceLocation id = NetworkedVillages.template(kind);
        final StructureTemplate template = helper.getLevel().getStructureManager().get(id).orElseThrow();
        final BlockPos at = helper.absolutePos(FOOT);
        final BoundingBox box = template.getBoundingBox(new StructurePlaceSettings(), at);
        for (int cx = box.minX() >> CHUNK_SHIFT; cx <= box.maxX() >> CHUNK_SHIFT; cx++) {
            for (int cz = box.minZ() >> CHUNK_SHIFT; cz <= box.maxZ() >> CHUNK_SHIFT; cz++) {
                final BoundingBox chunk = new BoundingBox(cx << CHUNK_SHIFT, helper.getLevel().getMinBuildHeight(),
                        cz << CHUNK_SHIFT, (cx << CHUNK_SHIFT) + CHUNK_EDGE, helper.getLevel().getMaxBuildHeight(),
                        (cz << CHUNK_SHIFT) + CHUNK_EDGE);
                // Every shape known, as a piece is placed: a bed across two chunks' edge keeps its first half.
                ChosenElement.placeTemplate(id, template, helper.getLevel(), at, at, new StructurePlaceSettings()
                        .setKnownShape(true).setBoundingBox(chunk).addProcessor(new VillageMachines(kind, era)),
                        RandomSource.create(1));
            }
        }
    }

    private static <T> List<T> found(final GameTestHelper helper, final Class<T> type) {
        return AbandonedBuildingGameTests.found(helper, type);
    }

    /* The arena's one block entity of {@code type}. */
    private static <T> T only(final GameTestHelper helper, final Class<T> type) {
        final List<T> found = found(helper, type);
        helper.assertValueEqual(found.size(), 1, "of the village's " + type.getSimpleName());
        return found.getFirst();
    }
}
