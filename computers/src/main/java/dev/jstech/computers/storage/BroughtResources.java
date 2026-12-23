/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.storage;

import dev.jstech.computers.api.network.NetworkResourceDef;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** The resources other mods have the networks store (computers/docs/design/api.md), by their ids. */
public final class BroughtResources {

    private static final Map<ResourceLocation, NetworkResourceDef> RESOURCES = new LinkedHashMap<>();

    private BroughtResources() {
    }

    /**
     * Declares one, while the game loads.
     *
     * @throws IllegalStateException when one of the same id is declared already
     */
    public static void declare(final NetworkResourceDef resource) {
        if (RESOURCES.putIfAbsent(resource.id(), resource) != null) {
            throw new IllegalStateException("the resource " + resource.id() + " is declared twice");
        }
    }

    /** The resource of that id, or empty when no mod brings it, or none does any more. */
    public static Optional<NetworkResourceDef> of(@Nullable final ResourceLocation id) {
        return Optional.ofNullable(id == null ? null : RESOURCES.get(id));
    }

    /** The channel of every resource the block keeps on that face, or null when it keeps none. */
    @Nullable
    static IDataChannel channel(final Level level, final BlockPos pos, @Nullable final Direction side) {
        if (RESOURCES.isEmpty()) {
            return null;
        }
        final Map<ResourceLocation, NetworkResourceDef.IStore> found = new LinkedHashMap<>();
        RESOURCES.forEach((id, resource) -> {
            final NetworkResourceDef.IStore store = resource.door().at(level, pos, side);
            if (store != null) {
                found.put(id, store);
            }
        });
        return found.isEmpty() ? null : new Channel(found);
    }

    /* The stores of a face, each of its own resource. */
    private record Channel(Map<ResourceLocation, NetworkResourceDef.IStore> stores) implements IDataChannel {

        @Override
        public StorageKey.Kind kind() {
            return StorageKey.Kind.RESOURCE;
        }

        @Override
        public long insert(final StorageKey key, final long amount, final boolean simulate) {
            final NetworkResourceDef.IStore store = storeOf(key);
            return store == null || amount <= 0L ? 0L : held(store.insert(amount, simulate), amount);
        }

        @Override
        public long extract(final StorageKey key, final long amount, final boolean simulate) {
            final NetworkResourceDef.IStore store = storeOf(key);
            return store == null || amount <= 0L ? 0L : held(store.extract(amount, simulate), amount);
        }

        @Override
        public long count(final StorageKey key) {
            final NetworkResourceDef.IStore store = storeOf(key);
            return store == null ? 0L : Math.max(0L, store.held());
        }

        @Override
        public List<StorageKey> available() {
            final List<StorageKey> out = new ArrayList<>();
            stores.forEach((id, store) -> {
                if (store.held() > 0L) {
                    out.add(StorageKey.resource(id));
                }
            });
            return out;
        }

        @Override
        public int places() {
            return stores.size();
        }

        @Override
        public int placesUsed() {
            return available().size();
        }

        @Override
        public long room() {
            long room = 0L;
            for (final NetworkResourceDef.IStore store : stores.values()) {
                room += Math.max(0L, store.capacity() - store.held());
            }
            return room;
        }

        @Nullable
        private NetworkResourceDef.IStore storeOf(final StorageKey key) {
            return key.kind() == StorageKey.Kind.RESOURCE ? stores.get(key.registryId()) : null;
        }

        /* What a store of another mod's says it moved, never more than it was asked nor less than nothing. */
        private static long held(final long said, final long asked) {
            return Math.max(0L, Math.min(asked, said));
        }
    }
}
