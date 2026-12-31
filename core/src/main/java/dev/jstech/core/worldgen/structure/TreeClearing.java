/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.worldgen.structure;

import dev.jstech.core.JsCore;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * Takes out of a structure the trees the world grew in it. The game builds a structure before its trees, which then
 * grow from any earth in its grounds and spread their tops through its rooms and over its roofs. What the structure's
 * own template put down stays, its own logs and leaves with it; a trunk that stood in it goes whole, and what is left
 * of a tree beside it withers as the game's own leaves do.
 */
public final class TreeClearing {

    /* The leaves left beside what was taken, asked to look for their trunk again once the world runs. */
    private static final int SOON = 1;
    /* How far out of a structure a tree that stood in it is followed. */
    private static final int BEYOND = 8;
    /** {@code jscore:tree_parts}: what the world's trees are made of, and what grows on them. */
    public static final TagKey<Block> TREE_PARTS = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "tree_parts"));

    private TreeClearing() {
    }

    /**
     * Clears the trees out of {@code pieces} and over them, within {@code reachable}.
     *
     * @return how many blocks went
     */
    public static int clear(final WorldGenLevel level, final StructureTemplateManager templates,
                            final List<StructurePiece> pieces, final BoundingBox reachable) {
        final List<Own> owned = new ArrayList<>();
        for (final StructurePiece piece : pieces) {
            if (piece.getBoundingBox().intersects(reachable)) {
                Own.of(level, templates, piece).ifPresent(owned::add);
            }
        }
        final List<BlockPos> gone = new ArrayList<>();
        for (final Own own : owned) {
            clearOver(level, own, owned, reachable, gone);
        }
        fell(level, owned, reachable, gone);
        for (final BlockPos at : gone) {
            for (final Direction side : Direction.values()) {
                final BlockPos beside = at.relative(side);
                if (reachable.isInside(beside) && level.getBlockState(beside).getBlock() instanceof LeavesBlock leaves) {
                    level.scheduleTick(beside, leaves, SOON);
                }
            }
        }
        return gone.size();
    }

    /* Every part of a tree in the columns of {@code own}, from its foot up to the highest thing over it. */
    private static void clearOver(final WorldGenLevel level, final Own own, final List<Own> owned,
                                  final BoundingBox reachable, final List<BlockPos> gone) {
        final BoundingBox box = own.box();
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int x = Math.max(box.minX(), reachable.minX()); x <= Math.min(box.maxX(), reachable.maxX()); x++) {
            for (int z = Math.max(box.minZ(), reachable.minZ()); z <= Math.min(box.maxZ(), reachable.maxZ()); z++) {
                for (int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z); y >= box.minY(); y--) {
                    if (level.getBlockState(at.set(x, y, z)).is(TREE_PARTS) && !held(owned, at)) {
                        take(level, at, gone);
                    }
                }
            }
        }
    }

    /* The trunks and boughs that went on from those taken, with what grew on them, so no half of a tree hangs there. */
    private static void fell(final WorldGenLevel level, final List<Own> owned, final BoundingBox reachable,
                             final List<BlockPos> gone) {
        final Deque<BlockPos> felled = new ArrayDeque<>(gone);
        while (!felled.isEmpty()) {
            final BlockPos from = felled.poll();
            for (final BlockPos beside : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(1, 1, 1))) {
                if (!reachable.isInside(beside) || owned.stream().noneMatch(own -> near(own.box(), beside))) {
                    continue;
                }
                final BlockState state = level.getBlockState(beside);
                if (state.is(TREE_PARTS) && !state.is(BlockTags.LEAVES) && !held(owned, beside)) {
                    take(level, beside, gone);
                    felled.add(gone.getLast());
                }
            }
        }
    }

    private static void take(final WorldGenLevel level, final BlockPos at, final List<BlockPos> gone) {
        // Its neighbours keep the shape they were built in: a fence of the structure's own stays as its template has it.
        level.setBlock(at, level.getFluidState(at).createLegacyBlock(),
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        gone.add(at.immutable());
    }

    private static boolean held(final List<Own> owned, final BlockPos at) {
        for (final Own own : owned) {
            if (own.holds(at)) {
                return true;
            }
        }
        return false;
    }

    private static boolean near(final BoundingBox box, final BlockPos at) {
        return at.getX() >= box.minX() - BEYOND && at.getX() <= box.maxX() + BEYOND
                && at.getZ() >= box.minZ() - BEYOND && at.getZ() <= box.maxZ() + BEYOND;
    }

    /* The blocks one piece put down: its template's, where the piece stands and turned as it is. */
    private record Own(BoundingBox box, BlockPos foot, Rotation back, TemplateContents contents) {

        /* Those of {@code piece}; none of a piece whose element is not a chosen template. */
        static Optional<Own> of(final WorldGenLevel level, final StructureTemplateManager templates,
                                final StructurePiece piece) {
            if (!(piece instanceof PoolElementStructurePiece placed)
                    || !(placed.getElement() instanceof ChosenElement element)) {
                return Optional.empty();
            }
            final Rotation back = switch (placed.getRotation()) {
                case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
                case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
                case NONE, CLOCKWISE_180 -> placed.getRotation();
            };
            final ResourceLocation template = element.choice(level, placed.getPosition()).template();
            return Optional.of(new Own(placed.getBoundingBox(), placed.getPosition(), back,
                    TemplateContents.of(templates.getOrCreate(template))));
        }

        boolean holds(final BlockPos at) {
            return this.box.isInside(at) && this.contents.holds(StructureTemplate.transform(at.subtract(this.foot),
                    Mirror.NONE, this.back, BlockPos.ZERO));
        }
    }
}
