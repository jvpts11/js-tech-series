/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.guide;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/** Opens one copy of a manual on a player's screen, where that copy was put down. */
@ApiStatus.Experimental
@FunctionalInterface
public interface IManualCopyOpener {

    /**
     * Opens it.
     *
     * @param manual  the manual's id
     * @param copy    which copy of it, or null for one the world has not numbered yet, which opens at its cover
     * @param lectern the lectern it is read from, or null when it is in the reader's hands
     */
    void open(String manual, @Nullable UUID copy, @Nullable BlockPos lectern);
}
