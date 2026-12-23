/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.core.blockentity.BlockEntityFields;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** A mod's own Mainframe module in the world, as the {@link MainframeModuleBehaviour} it carries sees it. */
public interface IOwnMainframeModule {

    /** Where its block stands. */
    BlockPos pos();

    /** The level it is in, or null while it is still being loaded. */
    @Nullable
    Level level();

    /**
     * Its fields, on which a behaviour declares its own as it is made: what is declared here is saved with the module
     * and sent to whoever sees it, as the field says.
     */
    BlockEntityFields fields();

    /** Whether it is docked in a Mainframe's row: a module out of any row does nothing. */
    boolean docked();

    /** The Mainframe its row docks it on, while it is loaded; empty on a player's game and for one out of a row. */
    Optional<IComputer> computer();
}
