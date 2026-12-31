/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.worldgen.structure;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * Clears the trees out of the structures that stand treeless ({@link PlacedStructure#treeless}), the feature
 * {@code jscore:tree_clearing}: placed once a chunk in every biome, after everything that grows. A chunk's trees reach
 * a chunk to each side, and which of two chunks grows its trees first is not known, so each clears the structures of
 * the nine chunks its own trees could have reached.
 */
public final class TreeClearingFeature extends Feature<NoneFeatureConfiguration> {

    /* How far a feature's blocks may go, in chunks, and how far off the game keeps the starts it may ask for. */
    private static final int REACH = 1;
    private static final int STARTS = 8;

    public TreeClearingFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        final WorldGenLevel level = context.level();
        final ChunkPos chunk = new ChunkPos(context.origin());
        final Set<StructureStart> standing = new LinkedHashSet<>();
        for (int x = chunk.x - REACH; x <= chunk.x + REACH; x++) {
            for (int z = chunk.z - REACH; z <= chunk.z + REACH; z++) {
                standing(level, chunk, level.getChunk(x, z, ChunkStatus.STRUCTURE_REFERENCES), standing);
            }
        }
        if (standing.isEmpty()) {
            return false;
        }
        final BoundingBox reachable = new BoundingBox(SectionPos.sectionToBlockCoord(chunk.x - REACH),
                level.getMinBuildHeight(), SectionPos.sectionToBlockCoord(chunk.z - REACH),
                SectionPos.sectionToBlockCoord(chunk.x + REACH + 1) - 1, level.getMaxBuildHeight() - 1,
                SectionPos.sectionToBlockCoord(chunk.z + REACH + 1) - 1);
        int cleared = 0;
        for (final StructureStart start : standing) {
            cleared += TreeClearing.clear(level, level.getLevel().getStructureManager(), start.getPieces(), reachable);
        }
        return cleared > 0;
    }

    /* The treeless structures that reach {@code at}, whose starts the game keeps for {@code chunk}. */
    private static void standing(final WorldGenLevel level, final ChunkPos chunk, final ChunkAccess at,
                                 final Set<StructureStart> standing) {
        for (final Map.Entry<Structure, LongSet> reaching : at.getAllReferences().entrySet()) {
            if (!(reaching.getKey() instanceof PlacedStructure placed) || !placed.treeless()) {
                continue;
            }
            for (final long from : reaching.getValue()) {
                final ChunkPos start = new ChunkPos(from);
                if (start.getChessboardDistance(chunk) > STARTS) {
                    continue;
                }
                final StructureStart found = level.getChunk(start.x, start.z, ChunkStatus.STRUCTURE_STARTS)
                        .getStartForStructure(placed);
                if (found != null && found.isValid()) {
                    standing.add(found);
                }
            }
        }
    }
}
