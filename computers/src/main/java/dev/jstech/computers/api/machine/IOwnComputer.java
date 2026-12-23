/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.core.blockentity.BlockEntityFields;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwner;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * A mod's own computer in the world, as the {@link ComputerBehaviour} it carries sees it: there from the moment its
 * block is, on both sides, switched on or not.
 */
public interface IOwnComputer {

    /** Where its block stands. */
    BlockPos pos();

    /** The level it is in, or null while it is still being loaded. */
    @Nullable
    Level level();

    /**
     * Its fields, on which a behaviour declares its own as it is made: what is declared here is saved with the
     * computer and sent to whoever sees it, as the field says.
     */
    BlockEntityFields fields();

    /** Whether it is on. */
    boolean running();

    /** The name its player gave it, or its block's. */
    String name();

    /** The cards in its slots, in the order they sit. */
    List<IExpansionCardSpec> cards();

    /** Its peripheral ports: how many it has, and what is linked to each. */
    IPeripheralOwner ports();

    /** The computer as every other is reached; empty on a player's game, and before it is in its level. */
    Optional<IComputer> opened();
}
