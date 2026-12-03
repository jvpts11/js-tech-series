/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The side of a network bridge (an ME or a Refined Computational Interface) that names the other mod's classes: its
 * node on the other mod's network, the storage and the crafts it lends each way. Made by the other mod's guard once
 * that mod is met; the bridge's block entity hands it its life.
 */
public interface IBridgeAdapter {

    /** A tick on the server, with the network of ours at the bridge's back, or null when it has none. */
    void tick(ServerLevel level, @Nullable NetworkUuid network);

    /** The bridge is gone from the world, broken or its chunk unloaded: its node leaves the other network. */
    void removed();

    /** Writes what the other mod keeps of its node. */
    void save(CompoundTag tag, HolderLookup.Provider registries);

    /** Reads what the other mod keeps of its node. */
    void load(CompoundTag tag, HolderLookup.Provider registries);
}
