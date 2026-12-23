/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/** What a rack unit of a mod's own does, on the server, once a tick of the rack it is seated in. */
@FunctionalInterface
public interface IRackUnitWork {

    /** One tick of the unit seated in {@code seat}, switched on or not. */
    void tick(ISeat seat);

    /** Where the unit is, good for that tick alone. */
    interface ISeat {

        /** The level the rack stands in. */
        ServerLevel level();

        /** Where the rack is. */
        BlockPos rack();

        /** The topmost row it takes, from 0 at the top of the rack. */
        int row();

        /**
         * The unit itself, whose components hold whatever it has to remember; say {@link #changed} after changing
         * them.
         */
        ItemStack stack();

        /** Whether its row is switched on. */
        boolean on();

        /** The computers in the rack, the topmost first, switched on or not. */
        List<IComputer> computers();

        /** Has the rack saved, after the unit's components were changed. */
        void changed();
    }
}
