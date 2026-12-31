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
import dev.jstech.core.dimension.RuntimeDimensions;
import dev.jstech.core.worldgen.CoreFeatures;
import dev.jstech.core.worldgen.structure.PlacedStructure;
import dev.jstech.core.worldgen.structure.StructurePlacer;
import dev.jstech.core.worldgen.structure.TreeClearing;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestWorldGen;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The abandoned buildings stand clear of the trees the world grows after them, and keep what is their own. */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class TreelessBuildingGameTests {

    private static final String ARENA = "empty";
    private static final int CHUNKS_ACROSS = 24;
    /* How high over a roof the tree of the test spreads, and how far beside the building it stands. */
    private static final int OVER = 4;
    /* As the world grows a tree: nothing beside it changes its shape. */
    private static final int AS_GROWN = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private TreelessBuildingGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void treesGrownThroughABuilding_goAndWhatIsItsOwnStays(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ResourceKey<Level> copy = ResourceKey.create(Registries.DIMENSION, ResourceLocation
                .fromNamespaceAndPath(JsTests.MODID, "treeless_" + UUID.randomUUID().toString().replace('-', '_')));
        final ServerLevel land = RuntimeDimensions.getOrCreate(server, copy, TestWorldGen.TEST_LAND.id());
        try {
            int row = 0;
            for (final AbandonedBuilding building : List.of(AbandonedBuilding.ABANDONED_HOUSE,
                    AbandonedBuilding.EWASTE_DUMP, AbandonedBuilding.SCHOOL)) {
                final StructureStart start = stand(land, building, row++);
                helper.assertTrue(start != null, building.serializedName() + " stands somewhere in the test land");
                clearOf(helper, land, start, building.serializedName());
            }
        } finally {
            RuntimeDimensions.remove(server, copy);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void everyBiome_clearsItsTreesAfterTheyAllGrew(final GameTestHelper helper) {
        final List<String> without = new ArrayList<>();
        helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).holders().forEach(biome -> {
            if (!clearsLast(biome.value())) {
                without.add(biome.key().location().toString());
            }
        });
        helper.assertTrue(without.isEmpty(), "the trees are cleared last of what grows, but not in " + without);
        for (final AbandonedBuilding building : AbandonedBuilding.values()) {
            helper.assertTrue(helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE)
                    .get(AbandonedBuildings.structure(building)) instanceof PlacedStructure placed && placed.treeless(),
                    building.serializedName() + " stands treeless");
        }
        helper.succeed();
    }

    /* A trunk in the building's highest open column, its top over the roof and out beside the walls, then the feature. */
    private static void clearOf(final GameTestHelper helper, final ServerLevel land, final StructureStart start,
                                final String name) {
        final BoundingBox box = start.getPieces().getFirst().getBoundingBox();
        final Map<BlockPos, BlockState> own = states(land, box);
        final int middle = box.getCenter().getZ();
        final BlockState trunk = Blocks.JUNGLE_LOG.defaultBlockState();
        final BlockState leaf = Blocks.JUNGLE_LEAVES.defaultBlockState();
        int grown = 0;
        for (int y = box.minY() + 1; y <= box.maxY() + OVER; y++) {
            for (int x = box.minX(); x <= box.maxX(); x++) {
                final BlockPos at = new BlockPos(x, y, middle);
                if (land.getBlockState(at).isAir()) {
                    land.setBlock(at, (x + y) % 2 == 0 ? trunk : leaf, AS_GROWN);
                    grown++;
                }
            }
        }
        // The bough that goes on past the walls, and the leaves round its end, which nothing holds up afterwards.
        final BlockPos bough = new BlockPos(box.maxX() + 1, box.maxY() + OVER, middle);
        final BlockPos twig = bough.east();
        for (final BlockPos at : List.of(bough, bough.west())) {
            land.setBlock(at, trunk, AS_GROWN);
        }
        land.setBlock(twig, leaf, AS_GROWN);
        helper.assertTrue(grown > OVER * box.getXSpan(), "a tree grew through " + name);
        for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
            for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) {
                CoreFeatures.TREE_CLEARING.get().place(NoneFeatureConfiguration.INSTANCE, land,
                        land.getChunkSource().getGenerator(), RandomSource.create(1),
                        new ChunkPos(x, z).getWorldPosition());
            }
        }
        for (final Map.Entry<BlockPos, BlockState> was : own.entrySet()) {
            helper.assertTrue(land.getBlockState(was.getKey()).equals(was.getValue()), name + " is as it was built at "
                    + was.getKey() + ": " + was.getValue() + ", not " + land.getBlockState(was.getKey()));
        }
        for (int x = box.minX(); x <= box.maxX(); x++) {
            helper.assertTrue(!land.getBlockState(new BlockPos(x, box.maxY() + OVER, middle))
                    .is(TreeClearing.TREE_PARTS), "nothing of the tree hangs over " + name);
        }
        helper.assertTrue(land.getBlockState(bough).isAir(), "the bough that went on past its walls went with it");
        helper.assertTrue(land.getBlockState(twig).getBlock() instanceof LeavesBlock leaves
                && land.getBlockTicks().hasScheduledTick(twig, leaves), "and the leaves left beside it look for a trunk");
    }

    private static Map<BlockPos, BlockState> states(final ServerLevel land, final BoundingBox box) {
        final Map<BlockPos, BlockState> out = new HashMap<>();
        BlockPos.betweenClosedStream(box).forEach(at -> out.put(at.immutable(), land.getBlockState(at)));
        return out;
    }

    private static StructureStart stand(final ServerLevel land, final AbandonedBuilding building, final int row) {
        final ResourceLocation id = AbandonedBuildings.structure(building);
        for (int tried = 0; tried < CHUNKS_ACROSS * CHUNKS_ACROSS; tried++) {
            final StructureStart start = StructurePlacer.place(land, id, new ChunkPos(tried % CHUNKS_ACROSS * 2,
                    (row * CHUNKS_ACROSS + tried / CHUNKS_ACROSS) * 2)).orElse(null);
            if (start != null) {
                return start;
            }
        }
        return null;
    }

    private static boolean clearsLast(final Biome biome) {
        final int step = List.of(GenerationStep.Decoration.values())
                .indexOf(GenerationStep.Decoration.VEGETAL_DECORATION);
        final List<HolderSet<PlacedFeature>> steps = biome.getGenerationSettings().features();
        if (steps.size() <= step || steps.get(step).size() == 0) {
            return false;
        }
        final HolderSet<PlacedFeature> grown = steps.get(step);
        return grown.get(grown.size() - 1).value().feature().value().feature() == CoreFeatures.TREE_CLEARING.get();
    }
}
