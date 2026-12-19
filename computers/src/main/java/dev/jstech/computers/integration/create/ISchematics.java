/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Create's schematics as AutodeckCAD makes them: a drawing kept as a schematic's file in the folder Create's Schematic
 * Table uploads into, for the player who printed it, and the Schematic item that names it, ready for a Schematicannon.
 */
public interface ISchematics {

    /** Nothing: no schematic is kept and none is made, without Create. */
    ISchematics NONE = new ISchematics() {
        @Override
        public boolean keep(final ServerLevel level, final String owner, final String file, final CompoundTag tag) {
            return false;
        }

        @Override
        public ItemStack item(final Level level, final String file, final String owner) {
            return ItemStack.EMPTY;
        }
    };

    /** Keeps {@code tag}, a structure as the game saves one, as {@code owner}'s uploaded schematic {@code file}. */
    boolean keep(ServerLevel level, String owner, String file, CompoundTag tag);

    /** The Schematic item naming {@code owner}'s uploaded schematic {@code file}. */
    ItemStack item(Level level, String file, String owner);
}
