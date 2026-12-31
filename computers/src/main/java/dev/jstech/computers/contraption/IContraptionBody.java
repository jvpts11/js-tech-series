/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import dev.jstech.core.text.Text;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Something of many blocks that moves in the world, whichever mod moves it: a ship, a train, a crane. */
public interface IContraptionBody {

    /** What tells it from every other while it is loaded; the same for each car of one train. */
    Object same();

    /** A name of its own that outlives its being unloaded or taken apart, as a train has; empty for none. */
    default String lasting() {
        return "";
    }

    ContraptionShape shape();

    /** What it is called by the mod that moves it, or empty. */
    default String name() {
        return "";
    }

    /** What it does besides moving or standing, as a train's way says; empty for nothing to say. */
    default Text doing() {
        return Text.EMPTY;
    }

    Vec3 at();

    /** Blocks a second, each way. */
    Vec3 speed();

    /** How fast it goes round on the spot, in turns a minute; 0 for what does not turn. */
    default double turning() {
        return 0.0;
    }

    /** The way it faces, in degrees from north towards east. */
    double heading();

    /** Where the block of the level at {@code pos}, one of those aboard, stands among its own. */
    Vec3 local(BlockPos pos);

    /** Hands over each of its blocks and where it stands among the others. */
    void hull(IHullTaker out);

    /**
     * What the block among its own at ({@code x}, {@code y}, {@code z}) holds, as a player who sees it is told: the
     * parts in a case, what a monitor is on. An empty tag for a block that holds nothing to be seen.
     */
    default CompoundTag shown(final int x, final int y, final int z) {
        return new CompoundTag();
    }

    /** What its chests and barrels hold. */
    Cargo cargo();

    /** Takes a contraption's blocks one by one. */
    interface IHullTaker {

        void block(int x, int y, int z, BlockState state);
    }

    /**
     * What is stowed aboard.
     *
     * @param stores how many containers there are
     * @param items  how many items are in them, and {@code room} how many they take at most
     * @param place  where the first of them stands among the blocks
     */
    record Cargo(int stores, long items, long room, Vec3 place) {

        public static final Cargo NONE = new Cargo(0, 0L, 0L, Vec3.ZERO);

        public Cargo and(final Cargo other) {
            return new Cargo(this.stores + other.stores, this.items + other.items, this.room + other.room,
                    this.stores == 0 ? other.place : this.place);
        }
    }
}
