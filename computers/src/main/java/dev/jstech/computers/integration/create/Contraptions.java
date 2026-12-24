/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.machine.FileCopyJobs;
import dev.jstech.core.bigblock.AbstractBigBlock;
import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import dev.jstech.core.util.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jetbrains.annotations.Nullable;

/**
 * How J's Computers' machines ride Create's contraptions (computers/docs/design/implementation.md, "Create"). They ride
 * running, as J's Core carries every block of the series a contraption takes, in its yard, standing where the
 * contraption has them; here is what is the machines' own. One doing what it cannot lose, a copy or an install, is a
 * block Create may not move, a rack with a server doing it too. The big machines (the Mainframe, the Server Rack, the
 * Mining Computer and the WAN Gateway) and those two blocks tall (the Crypto Shop Terminal, the Extended CD Drive)
 * ride whole: each of their blocks holds on to the others, so a contraption that takes one takes them all. And where
 * Create carries their blocks itself, as when there are more than the Core's structures may have, each part turns its
 * way to the origin as the contraption turned it. It names no class of Create's.
 */
public final class Contraptions {

    private Contraptions() {
    }

    /**
     * Whether a contraption may take the block at {@code pos} now. Create asks it of every block beside the ones it
     * takes, too, so the answer changes nothing. Each block of a big machine answers for the whole of it: with the
     * origin alone held, the contraption left with the other blocks and the origin stayed behind.
     */
    public static boolean mayCarry(final BlockState state, final Level level, final BlockPos pos) {
        if (!(level instanceof ServerLevel server)) {
            return true;
        }
        final BlockPos origin = originOf(level, pos);
        final BlockEntity machine = Loaded.blockEntity(server, origin == null ? pos : origin);
        if (machine instanceof AbstractComputerBlockEntity computer) {
            return !computer.heldInPlace(server);
        }
        return !(machine instanceof AbstractServerHostBlockEntity rack) || !busy(rack, server);
    }

    /**
     * Whether the blocks at {@code pos} and {@code beside} are of one of J's Computers' machines that takes more than
     * one, a big one or one two blocks tall, which a contraption carries whole or not at all.
     */
    public static boolean sameMachine(final Level level, final BlockPos pos, final BlockPos beside) {
        final BlockPos origin = originOf(level, pos);
        return origin != null ? origin.equals(originOf(level, beside)) : halvesOfOne(level, pos, beside);
    }

    /**
     * Whether a block entity of that kind is one of J's Computers' own, whose big machines' parts turn their way to
     * the origin as a contraption that carried them itself turned them.
     */
    public static boolean turnsParts(final BlockEntityType<?> kind) {
        return JsComputers.MODID.equals(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(kind).getNamespace());
    }

    /* Whether any server of {@code rack} is installing a system, or a copy is under way on one of them. */
    private static boolean busy(final AbstractServerHostBlockEntity rack, final ServerLevel level) {
        if (FileCopyJobs.runningOn(level, rack.hostAddress()) > 0) {
            return true;
        }
        for (final int row : rack.computerSlots()) {
            if (rack.unitHost(row).installing() != null) {
                return true;
            }
        }
        return false;
    }

    /* Whether the two are the halves of one block of J's Computers two blocks tall, as a Crypto Shop Terminal is. */
    private static boolean halvesOfOne(final Level level, final BlockPos pos, final BlockPos beside) {
        final BlockState state = level.getBlockState(pos);
        if (!state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) || !ours(state.getBlock())) {
            return false;
        }
        final DoubleBlockHalf half = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF);
        final BlockState other = level.getBlockState(beside);
        return beside.equals(pos.relative(half.getDirectionToOther())) && other.is(state.getBlock())
                && other.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != half;
    }

    private static boolean ours(final Block block) {
        return JsComputers.MODID.equals(BuiltInRegistries.BLOCK.getKey(block).getNamespace());
    }

    /* The origin of the J's Computers big machine whose block stands at {@code pos}; none for any other block. */
    @Nullable
    private static BlockPos originOf(final Level level, final BlockPos pos) {
        final Block block = level.getBlockState(pos).getBlock();
        if (!ours(block)) {
            return null;
        }
        if (block instanceof AbstractBigBlock) {
            return pos.immutable();
        }
        return level.getBlockEntity(pos) instanceof BigBlockPartBlockEntity part ? part.originPos() : null;
    }
}
