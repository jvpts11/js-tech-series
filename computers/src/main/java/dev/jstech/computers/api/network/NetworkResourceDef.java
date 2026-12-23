/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.network;

import dev.jstech.core.text.TextKey;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Something a mod brings that a network can store and move, that is neither an item nor a fluid: mana, souls, charge.
 * Registered through {@code ComputersRegisterEvent.resource}, on both sides, it is a kind of key of its own
 * ({@code StorageKey.resource(id)}): SELECT, INSERT, the buses and the Network Interactor treat it as they treat a
 * gas. A thousand of it weighs on a disk what one item weighs.
 *
 * @param id      its id
 * @param name    its name, as every list shows it
 * @param unit    what it is counted in, as numbers of it are written: {@code mB}, {@code souls}
 * @param picture its picture in the lists, a square one in the mod's files, with its folder and its extension:
 *                {@code mymod:textures/gui/mana.png}
 * @param door    how it is put into a block of the world and taken out of one
 */
public record NetworkResourceDef(ResourceLocation id, TextKey name, String unit, ResourceLocation picture,
                                 IDoor door) {

    public NetworkResourceDef {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(unit, "unit");
        Objects.requireNonNull(picture, "picture");
        Objects.requireNonNull(door, "door");
    }

    /** Finds the store of the resource a block has on a face. */
    @FunctionalInterface
    public interface IDoor {

        /** The store of the block at {@code pos} on its face {@code side}, or null when it keeps none there. */
        @Nullable
        IStore at(Level level, BlockPos pos, @Nullable Direction side);
    }

    /** What a block keeps of the resource. */
    public interface IStore {

        /** Puts up to {@code amount} in and answers how much went; with {@code simulate}, how much would. */
        long insert(long amount, boolean simulate);

        /** Takes up to {@code amount} out and answers how much came; with {@code simulate}, how much would. */
        long extract(long amount, boolean simulate);

        /** How much it holds. */
        long held();

        /** How much it holds when full. */
        long capacity();
    }
}
