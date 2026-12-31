/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.jstech.core.dimension.RuntimeDimensions;
import dev.jstech.core.worldgen.structure.PlacedStructure;
import dev.jstech.core.worldgen.structure.StructureFit;
import dev.jstech.core.worldgen.structure.StructurePlacer;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestWorldGen;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A structure's fit that looks round its chunk's middle for land that suits it: said in its file, kept through it,
 * none where the file says none, as every file written before it could be said, and counted in how far the
 * structure reaches. And a fit is not asked of a structure somebody places by hand.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class StructureFitGameTests {

    private static final String ARENA = "empty";
    /* How many chunks each way of the test land are looked at for one that does not suit a hut. */
    private static final int CHUNKS_ACROSS = 32;

    private StructureFitGameTests() {
    }

    @GameTest(template = ARENA)
    public static void fit_keepsHowFarItLooksAndLooksNowhereWhenUnsaid(final GameTestHelper helper) {
        final StructureFit looking = new StructureFit(40, 7, 55, 180, true, 0).searching(1);
        final JsonElement written = StructureFit.CODEC.encodeStart(JsonOps.INSTANCE, looking).getOrThrow();
        helper.assertValueEqual(StructureFit.CODEC.parse(JsonOps.INSTANCE, written).getOrThrow(), looking,
                "a fit that looks round, read from what was written of it");
        helper.assertValueEqual(looking.reach(), 80, "it reaches its footprint from the furthest place it tries");

        final JsonObject old = new JsonObject();
        old.addProperty("footprint", 12);
        old.addProperty("slope", 6);
        final StructureFit read = StructureFit.CODEC.parse(JsonOps.INSTANCE, old).getOrThrow();
        helper.assertValueEqual(read.search(), 0, "a file that says nothing of looking round looks nowhere");
        helper.assertValueEqual(read.reach(), 12, "and reaches its footprint");
        helper.assertFalse(StructureFit.CODEC.encodeStart(JsonOps.INSTANCE, read).getOrThrow().getAsJsonObject()
                .has("search"), "and is written as it was, with nothing added");

        helper.assertValueEqual(looking.searching(9).search(), StructureFit.FURTHEST_SEARCH,
                "it looks no further than the furthest");
        helper.succeed();
    }

    /*
     * The land refuses a structure where the world, or a mod, would place it by its rules; the game's own command,
     * told where by somebody, places it there all the same.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void fit_isNotAskedOfAStructurePlacedByHand(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ResourceKey<Level> copy = copy("by_hand");
        final ServerLevel land = RuntimeDimensions.getOrCreate(server, copy, TestWorldGen.TEST_LAND.id());
        try {
            final PlacedStructure hut = hut(land);
            final ChunkGenerator generator = land.getChunkSource().getGenerator();
            ChunkPos refused = null;
            for (int tried = 0; tried < CHUNKS_ACROSS * CHUNKS_ACROSS && refused == null; tried++) {
                final ChunkPos at = new ChunkPos(tried % CHUNKS_ACROSS, tried / CHUNKS_ACROSS);
                if (look(land, hut, at).isEmpty()) {
                    refused = at;
                }
            }
            helper.assertTrue(refused != null, "some of the test land does not suit a hut");
            helper.assertTrue(StructurePlacer.place(land, TestWorldGen.HUT.id(), refused).isEmpty(),
                    "placed as the world would place it, it does not stand at " + refused);
            final StructureStart start = hut.generate(land.registryAccess(), generator, generator.getBiomeSource(),
                    land.getChunkSource().randomState(), land.getStructureManager(), land.getSeed(), refused, 0, land,
                    biome -> true);
            helper.assertTrue(start.isValid(), "and placed by hand, as the game's command does, it does");
        } finally {
            RuntimeDimensions.remove(server, copy);
        }
        helper.succeed();
    }

    /*
     * One that looks round stands wherever one that does not would, and also where the middle of the chunk does not
     * suit it and a place beside it does: there, on the ground read for it.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void fit_thatLooksRoundStandsBesideAMiddleThatDoesNotSuitIt(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ResourceKey<Level> copy = copy("looking");
        final ServerLevel land = RuntimeDimensions.getOrCreate(server, copy, TestWorldGen.TEST_LAND.id());
        try {
            final PlacedStructure hut = hut(land);
            final PlacedStructure looking = new PlacedStructure(new Structure.StructureSettings(hut.biomes(),
                    hut.spawnOverrides(), hut.step(), hut.terrainAdaptation()), hut.startPool(), hut.size(),
                    hut.reach(), hut.fit().searching(StructureFit.FURTHEST_SEARCH), hut.foundation(), hut.growth(),
                    hut.expansionHack(), hut.treeless());
            BlockPos beside = null;
            ChunkPos chunk = null;
            for (int tried = 0; tried < CHUNKS_ACROSS * CHUNKS_ACROSS && beside == null; tried++) {
                chunk = new ChunkPos(tried % CHUNKS_ACROSS, tried / CHUNKS_ACROSS);
                final boolean stands = look(land, hut, chunk).isPresent();
                final Optional<Structure.GenerationStub> found = look(land, looking, chunk);
                helper.assertTrue(!stands || found.isPresent(), "it stands wherever the other does, as at " + chunk);
                if (!stands && found.isPresent()) {
                    beside = found.get().position();
                }
            }
            helper.assertTrue(beside != null, "it stands at more places than the one that does not look round");
            final int away = Math.max(Math.abs(beside.getX() - chunk.getMiddleBlockX()),
                    Math.abs(beside.getZ() - chunk.getMiddleBlockZ()));
            helper.assertTrue(away >= hut.fit().footprint() - 1 && away <= StructureFit.FURTHEST_SEARCH
                    * hut.fit().footprint() + 1, "beside its chunk's middle, no further than it looks: " + away);
        } finally {
            RuntimeDimensions.remove(server, copy);
        }
        helper.succeed();
    }

    /* Where {@code structure} would start in the chunk {@code at} of the land, or none where it does not suit it. */
    private static Optional<Structure.GenerationStub> look(final ServerLevel land, final PlacedStructure structure,
                                                           final ChunkPos at) {
        final ChunkGenerator generator = land.getChunkSource().getGenerator();
        return structure.findValidGenerationPoint(new Structure.GenerationContext(land.registryAccess(), generator,
                generator.getBiomeSource(), land.getChunkSource().randomState(), land.getStructureManager(),
                land.getSeed(), at, land, biome -> true));
    }

    private static PlacedStructure hut(final ServerLevel land) {
        return (PlacedStructure) land.registryAccess().registryOrThrow(Registries.STRUCTURE)
                .get(TestWorldGen.HUT.id());
    }

    private static ResourceKey<Level> copy(final String name) {
        return ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(JsTests.MODID,
                name + "_" + UUID.randomUUID().toString().substring(0, 8)));
    }
}
