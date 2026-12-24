/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.chemical;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/**
 * A block's chemical inventory, seen without knowing which mod provides it: substances identified by registry id and
 * measured in millibuckets. An {@link IChemicalBridge} supplies ports for the blocks of the mod it integrates, so a
 * network or a bus moves chemicals through them as it moves items and fluids.
 */
public interface IChemicalPort {

    /** Pushes up to {@code amount} mB of {@code chemical} into the block; returns how much it accepted. */
    long fill(ResourceLocation chemical, long amount, boolean simulate);

    /** Pulls up to {@code amount} mB of {@code chemical} out of the block; returns how much came out. */
    long drain(ResourceLocation chemical, long amount, boolean simulate);

    /** How much of {@code chemical} the block currently holds, in mB. */
    long count(ResourceLocation chemical);

    /** Every chemical the block currently holds, in tank order, without duplicates. */
    List<ResourceLocation> available();

    /** How many tanks the block keeps its chemicals in; none when it cannot tell. */
    @ApiStatus.Experimental
    default int tanks() {
        return 0;
    }

    /** How many of those tanks hold something. */
    @ApiStatus.Experimental
    default int tanksUsed() {
        return 0;
    }

    /**
     * How much more its tanks hold together, in mB, whatever chemical: how much of one goes in is {@link #fill}'s to
     * say. None when it cannot tell, and then nothing is ever stored in it as in an inventory with room.
     */
    @ApiStatus.Experimental
    default long room() {
        return 0L;
    }
}
