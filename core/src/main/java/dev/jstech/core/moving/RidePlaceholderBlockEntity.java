/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.moving;

import dev.jstech.core.uuid.StructureUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * What a placeholder keeps among another mod's blocks ({@link RidePlaceholderBlock}): the structure of the kit whose
 * block stands there, riding that mod's structure, so the block is found again wherever that mod sets it down.
 */
public final class RidePlaceholderBlockEntity extends BlockEntity {

    private @Nullable StructureUuid structure;

    /** The key its structure's id is written under. */
    public static final String STRUCTURE = "structure";

    public RidePlaceholderBlockEntity(final BlockPos pos, final BlockState state) {
        super(StructureRides.PLACEHOLDER_ENTITY.get(), pos, state);
    }

    /** What a placeholder for the structure {@code id} keeps, written as the game writes a block entity. */
    public static CompoundTag keeping(final StructureUuid id) {
        final CompoundTag tag = new CompoundTag();
        tag.putUUID(STRUCTURE, id.value());
        return tag;
    }

    /** The structure whose block stands here, or null for one that names none. */
    public @Nullable StructureUuid structure() {
        return structure;
    }

    @Override
    protected void loadAdditional(final CompoundTag tag, final HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        structure = tag.hasUUID(STRUCTURE) ? new StructureUuid(tag.getUUID(STRUCTURE)) : null;
    }

    @Override
    protected void saveAdditional(final CompoundTag tag, final HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (structure != null) {
            tag.putUUID(STRUCTURE, structure.value());
        }
    }
}
