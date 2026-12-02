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
import dev.jstech.core.bigblock.AbstractBigBlock;
import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * How J's Computers' machines ride Create's contraptions (computers/docs/design/implementation.md, "Create"). They ride
 * running, as J's Core carries every block of the series a contraption takes, in its yard, standing where the
 * contraption has them; here is what is the machines' own. One doing what it cannot lose, a copy or an install, is a
 * block Create may not move. The big machines (the Mainframe, the Server Rack, the Mining Computer and the WAN Gateway)
 * ride whole: each of their blocks holds on to the others, so a contraption that takes one takes them all. And where
 * Create carries their blocks itself, as when there are more than the Core's structures may have, each part turns its
 * way to the origin as the contraption turned it. It names no class of Create's.
 */
public final class Contraptions {

    private Contraptions() {
    }

    /**
     * Whether a contraption may take the block at {@code pos} now. Create asks it of every block beside the ones it
     * takes, too, so the answer changes nothing.
     */
    public static boolean mayCarry(final BlockState state, final Level level, final BlockPos pos) {
        return !(level instanceof ServerLevel server)
                || !(level.getBlockEntity(pos) instanceof AbstractComputerBlockEntity computer)
                || !computer.heldInPlace(server);
    }

    /**
     * Whether the blocks at {@code pos} and {@code beside} are of one of J's Computers' big machines, which a
     * contraption carries whole or not at all.
     */
    public static boolean sameMachine(final Level level, final BlockPos pos, final BlockPos beside) {
        final BlockPos origin = originOf(level, pos);
        return origin != null && origin.equals(originOf(level, beside));
    }

    /**
     * Whether a block entity of that kind is one of J's Computers' own, whose big machines' parts turn their way to
     * the origin as a contraption that carried them itself turned them.
     */
    public static boolean turnsParts(final BlockEntityType<?> kind) {
        return JsComputers.MODID.equals(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(kind).getNamespace());
    }

    /* The origin of the J's Computers big machine whose block stands at {@code pos}; none for any other block. */
    @Nullable
    private static BlockPos originOf(final Level level, final BlockPos pos) {
        final Block block = level.getBlockState(pos).getBlock();
        if (!JsComputers.MODID.equals(BuiltInRegistries.BLOCK.getKey(block).getNamespace())) {
            return null;
        }
        if (block instanceof AbstractBigBlock) {
            return pos.immutable();
        }
        return level.getBlockEntity(pos) instanceof BigBlockPartBlockEntity part ? part.originPos() : null;
    }
}
