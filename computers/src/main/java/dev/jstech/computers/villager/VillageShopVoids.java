/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.villager;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;

/**
 * Clears the structure void out of the computer shops of villages that stand already. Up to 0.6.9a the shops' templates
 * said structure void where they meant nothing, and the game builds that as a block: unseen, but outlined under the
 * crosshair and named by what tells a block's name. A chunk that holds any is looked at as it loads, and what lies
 * inside a shop is taken away; anywhere else it is somebody's own and stays.
 */
public final class VillageShopVoids {

    private static final int SECTION = 16;

    private VillageShopVoids() {
    }

    /** Hands the game's bus what looks at the chunks, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ChunkEvent.Load.class, VillageShopVoids::onChunkLoad);
    }

    /**
     * Takes the structure void out of the parts of village shops that lie in {@code chunk}.
     *
     * @return how many blocks went
     */
    public static int clear(final ServerLevel level, final LevelChunk chunk) {
        final List<BoundingBox> shops = shopsIn(level, chunk);
        int gone = 0;
        for (final BlockPos at : shops.isEmpty() ? List.<BlockPos>of() : voids(level, chunk)) {
            if (shops.stream().anyMatch(shop -> shop.isInside(at))) {
                level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                gone++;
            }
        }
        return gone;
    }

    /* On a later turn of the server's loop, as finding the shop may read the chunk its village starts in. */
    private static void onChunkLoad(final ChunkEvent.Load event) {
        if (event.isNewChunk() || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getChunk() instanceof LevelChunk chunk) || !holdsVoid(chunk)) {
            return;
        }
        final MinecraftServer server = level.getServer();
        server.tell(new TickTask(server.getTickCount(), () -> {
            // The chunk, or a dimension made while the game runs, may be gone by then.
            if (server.getLevel(level.dimension()) == level && level.hasChunk(chunk.getPos().x, chunk.getPos().z)) {
                clear(level, chunk);
            }
        }));
    }

    /* Whether a section of the chunk knows the block at all, which its palette says without going over its blocks. */
    private static boolean holdsVoid(final LevelChunk chunk) {
        for (final LevelChunkSection section : chunk.getSections()) {
            if (knowsVoid(section)) {
                return true;
            }
        }
        return false;
    }

    private static boolean knowsVoid(final LevelChunkSection section) {
        return !section.hasOnlyAir() && section.maybeHas(state -> state.is(Blocks.STRUCTURE_VOID));
    }

    private static List<BlockPos> voids(final ServerLevel level, final LevelChunk chunk) {
        final List<BlockPos> found = new ArrayList<>();
        for (int i = 0; i < chunk.getSectionsCount(); i++) {
            final LevelChunkSection section = chunk.getSection(i);
            if (!knowsVoid(section)) {
                continue;
            }
            final BlockPos corner = new BlockPos(chunk.getPos().getMinBlockX(),
                    level.getSectionYFromSectionIndex(i) * SECTION, chunk.getPos().getMinBlockZ());
            for (int place = 0; place < SECTION * SECTION * SECTION; place++) {
                final int x = place % SECTION;
                final int z = place / SECTION % SECTION;
                final int y = place / (SECTION * SECTION);
                if (section.getBlockState(x, y, z).is(Blocks.STRUCTURE_VOID)) {
                    found.add(corner.offset(x, y, z));
                }
            }
        }
        return found;
    }

    /* The boxes of the village shops that reach into the chunk, by the structures it says it is part of. */
    private static List<BoundingBox> shopsIn(final ServerLevel level, final LevelChunk chunk) {
        final List<BoundingBox> shops = new ArrayList<>();
        for (final Map.Entry<Structure, LongSet> of : chunk.getAllReferences().entrySet()) {
            for (final long from : of.getValue()) {
                final ChunkAccess start = level.getChunk(ChunkPos.getX(from), ChunkPos.getZ(from),
                        ChunkStatus.STRUCTURE_STARTS, true);
                final StructureStart village = start == null ? null : start.getStartForStructure(of.getKey());
                if (village != null && village.isValid()) {
                    village.getPieces().stream().filter(VillageShopVoids::isShop).map(StructurePiece::getBoundingBox)
                            .forEach(shops::add);
                }
            }
        }
        return shops;
    }

    /* A village's piece names its template in what it says of itself, which is where VillageShops reads it too. */
    private static boolean isShop(final StructurePiece piece) {
        if (!(piece instanceof PoolElementStructurePiece placed)) {
            return false;
        }
        final String element = placed.getElement().toString();
        return VillageShops.KINDS.stream().anyMatch(kind -> element.contains(VillageShops.template(kind).toString()));
    }
}
