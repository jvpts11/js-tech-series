/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.logging.LogUtils;
import dev.jstech.computers.abandoned.AbandonedBuilding;
import dev.jstech.computers.abandoned.AbandonedBuildings;
import dev.jstech.computers.villager.NetworkedVillages;
import dev.jstech.computers.villager.VillageShops;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;

/**
 * How often the structures of J's Computers stand in the game's own overworld: worked out by the world's generator, of
 * one seed, for the places each may start at, as the world does it, with no chunk made.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class WorldStructureRatesGameTests {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String ARENA = "empty";
    private static final long SEED = 20261226L;
    private static final int LOWEST = -64;
    private static final int TALL = 384;
    /* The height the sea lies at. */
    private static final int SEA = 63;
    /* How many villages are counted, and the share of them that ought to be networked, one in ten, give or take. */
    private static final int VILLAGES = 300;
    private static final double FEWEST = 0.06;
    private static final double MOST = 0.14;
    /* How many cells each way round the origin a building is counted over. */
    private static final int CELLS = 6;
    /*
     * The share of its cells on land a building stands in at the least, as its page tells; the campus, which asks for
     * the most level ground, in fewer.
     */
    private static final double STANDS = 0.45;
    private static final double CAMPUS_STANDS = 0.2;
    /* The share of all its cells a building has a place in at the least, and the chunks it keeps clear of others. */
    private static final double HELD = 0.6;
    private static final int CLEAR = 2;

    private WorldStructureRatesGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 2400)
    public static void overworld_makesOneVillageInTenANetworkedOne(final GameTestHelper helper) {
        final Overworld world = Overworld.of(helper);
        final StructureSet villages = world.set(BuiltinStructureSets.VILLAGES);
        final Set<Structure> ours = new HashSet<>();
        for (final String kind : VillageShops.KINDS) {
            ours.add(world.structure(NetworkedVillages.structure(kind)));
        }
        int stand = 0;
        int networked = 0;
        for (final ChunkPos at : world.places(villages, 40)) {
            final Structure chosen = world.standing(villages, at);
            if (chosen != null) {
                stand++;
                networked += ours.contains(chosen) ? 1 : 0;
                if (stand == VILLAGES) {
                    break;
                }
            }
        }
        LOGGER.info("[worldgen] {} villages of {} are networked", networked, stand);
        helper.assertTrue(stand == VILLAGES, "enough villages stand to count: " + stand);
        final double share = (double) networked / stand;
        helper.assertTrue(share >= FEWEST && share <= MOST, "one village in ten is networked, not " + networked
                + " in " + stand);
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 2400)
    public static void overworld_standsTheCommonBuildingsWhereItSays(final GameTestHelper helper) {
        counted(helper, 0, 7);
    }

    @GameTest(template = ARENA, timeoutTicks = 2400)
    public static void overworld_standsTheRarerBuildingsWhereItSays(final GameTestHelper helper) {
        counted(helper, 7, 14);
    }

    @GameTest(template = ARENA, timeoutTicks = 2400)
    public static void overworld_standsTheLargestBuildingsWhereItSays(final GameTestHelper helper) {
        counted(helper, 14, AbandonedBuilding.values().length);
    }

    /**
     * A building's place stays clear of a village that stands near it, and is not lost to a set whose structures never
     * stand on that land, nor to those that lie deep under it: most of the cells hold a place.
     */
    @GameTest(template = ARENA, timeoutTicks = 2400)
    public static void overworld_keepsABuildingClearOfAVillageAndOfNoEmptyPlace(final GameTestHelper helper) {
        final Overworld world = Overworld.of(helper);
        final StructureSet villages = world.set(BuiltinStructureSets.VILLAGES);
        final List<ChunkPos> places = world.places(world.set(ResourceKey.create(Registries.STRUCTURE_SET,
                AbandonedBuildings.structure(AbandonedBuilding.DELIVERY_VAN))), CELLS);
        final int cells = (2 * CELLS + 1) * (2 * CELLS + 1);
        helper.assertTrue(places.size() >= HELD * cells, "a van has a place in most of the cells, not in "
                + places.size() + " of " + cells);
        for (final ChunkPos at : places) {
            for (int x = at.x - CLEAR; x <= at.x + CLEAR; x++) {
                for (int z = at.z - CLEAR; z <= at.z + CLEAR; z++) {
                    final ChunkPos near = new ChunkPos(x, z);
                    helper.assertFalse(villages.placement().isStructureChunk(world.state(), x, z)
                            && world.standing(villages, near) != null, "no van beside the village at " + near);
                }
            }
        }
        helper.succeed();
    }

    /* The buildings from {@code first} to before {@code last}, each standing in most of its cells on land. */
    private static void counted(final GameTestHelper helper, final int first, final int last) {
        final Overworld world = Overworld.of(helper);
        final List<String> rare = new ArrayList<>();
        for (final AbandonedBuilding building : List.of(AbandonedBuilding.values()).subList(first, last)) {
            final StructureSet set = world.set(ResourceKey.create(Registries.STRUCTURE_SET,
                    AbandonedBuildings.structure(building)));
            int stand = 0;
            for (final ChunkPos at : world.places(set, CELLS)) {
                stand += world.standing(set, at) != null ? 1 : 0;
            }
            final int land = world.onLand(set, CELLS);
            LOGGER.info("[worldgen] {} stands in {} of {} cells on land, of {} chunks each", building.serializedName(),
                    stand, land, building.spacing());
            if (stand < (building == AbandonedBuilding.HYPERSCALE_DATACENTER ? CAMPUS_STANDS : STANDS) * land) {
                rare.add(building.serializedName() + " (" + stand + " of " + land + ")");
            }
        }
        helper.assertTrue(rare.isEmpty(), "every building stands as often as its spacing says, but not " + rare);
        helper.succeed();
    }

    /* The game's own overworld of one seed, as far as its structures need it: no chunk of it is ever made. */
    private record Overworld(RegistryAccess registries, NoiseBasedChunkGenerator generator, RandomState random,
                             ChunkGeneratorStructureState state, LevelHeightAccessor height, GameTestHelper helper) {

        static Overworld of(final GameTestHelper helper) {
            final RegistryAccess registries = helper.getLevel().registryAccess();
            final HolderGetter.Provider lookup = registries.asGetterLookup();
            final MultiNoiseBiomeSource biomes = MultiNoiseBiomeSource.createFromPreset(lookup.lookupOrThrow(
                    Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST)
                    .getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD));
            final NoiseBasedChunkGenerator generator = new NoiseBasedChunkGenerator(biomes, lookup.lookupOrThrow(
                    Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD));
            final RandomState random = RandomState.create(lookup, NoiseGeneratorSettings.OVERWORLD, SEED);
            final ChunkGeneratorStructureState state = ChunkGeneratorStructureState.createForNormal(random, SEED,
                    biomes, registries.lookupOrThrow(Registries.STRUCTURE_SET));
            return new Overworld(registries, generator, random, state, LevelHeightAccessor.create(LOWEST, TALL),
                    helper);
        }

        StructureSet set(final ResourceKey<StructureSet> key) {
            final StructureSet found = this.registries.registryOrThrow(Registries.STRUCTURE_SET).get(key);
            this.helper.assertTrue(found != null, key.location() + " is a set of structures");
            return found;
        }

        Structure structure(final ResourceLocation id) {
            return this.registries.registryOrThrow(Registries.STRUCTURE).get(id);
        }

        /* The chunks one of {@code set} may start in, a cell each, as far as {@code cells} each way. */
        List<ChunkPos> places(final StructureSet set, final int cells) {
            return tried(set, cells).stream().filter(at -> set.placement().isStructureChunk(this.state, at.x, at.z))
                    .toList();
        }

        /* How many of the cells of {@code set} have the chunk they try on land. */
        int onLand(final StructureSet set, final int cells) {
            return (int) tried(set, cells).stream().filter(at -> this.generator.getBaseHeight(at.getMiddleBlockX(),
                    at.getMiddleBlockZ(), Heightmap.Types.OCEAN_FLOOR_WG, this.height, this.random) >= SEA).count();
        }

        private static List<ChunkPos> tried(final StructureSet set, final int cells) {
            final RandomSpreadStructurePlacement spread = (RandomSpreadStructurePlacement) set.placement();
            final List<ChunkPos> out = new ArrayList<>();
            for (int x = -cells; x <= cells; x++) {
                for (int z = -cells; z <= cells; z++) {
                    out.add(spread.getPotentialStructureChunk(SEED, x * spread.spacing(), z * spread.spacing()));
                }
            }
            return out;
        }

        /* Whether {@code structure} stands at that chunk, or a little off it. */
        boolean stands(final Structure structure, final ChunkPos at) {
            return structure.findValidGenerationPoint(new Structure.GenerationContext(this.registries, this.generator,
                    this.generator.getBiomeSource(), this.random, this.helper.getLevel().getStructureManager(), SEED,
                    at, this.height, structure.biomes()::contains)).isPresent();
        }

        /* The structure of {@code set} that stands at that chunk, picked by weight as the world picks it, or null. */
        Structure standing(final StructureSet set, final ChunkPos at) {
            final List<StructureSet.StructureSelectionEntry> left = new ArrayList<>(set.structures());
            final WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
            random.setLargeFeatureSeed(SEED, at.x, at.z);
            int total = left.stream().mapToInt(StructureSet.StructureSelectionEntry::weight).sum();
            while (!left.isEmpty()) {
                int pick = random.nextInt(total);
                int index = 0;
                for (final StructureSet.StructureSelectionEntry entry : left) {
                    pick -= entry.weight();
                    if (pick < 0) {
                        break;
                    }
                    index++;
                }
                final StructureSet.StructureSelectionEntry entry = left.remove(index);
                total -= entry.weight();
                final Structure structure = entry.structure().value();
                if (stands(structure, at)) {
                    return structure;
                }
            }
            return null;
        }
    }
}
