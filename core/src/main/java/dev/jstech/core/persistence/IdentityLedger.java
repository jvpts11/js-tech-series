/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.persistence;

import dev.jstech.core.JsCore;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Where in the world each identity is: the one block, and the place in it, that holds the thing carrying it. A thing
 * copied with its data (a creative player's middle click, a structure block, a world editor) carries the identity of
 * the one it was copied from, and only a book kept for the whole world tells the two apart when the chunks they stand
 * in are never loaded together: a block that finds its thing written down elsewhere has the copy.
 *
 * <p>A block keeps its entries through {@link HeldIdentities}. The book lives with the overworld's saved data.
 */
@ApiStatus.Experimental
public final class IdentityLedger extends SavedData {

    private final Map<Identity, Holder> holders = new HashMap<>();
    /* The version a newer mod saved the file in, until its copy is kept; 0 when none did. */
    private int newer;

    public static final String DATA_NAME = "jstech_identities";
    /** The layout the file is saved in. */
    public static final SaveLayout LAYOUT = SaveLayout.of(JsCore.MODID + ":identities");
    private static final String BLOCKS = "Blocks";
    private static final String DIMENSION = "Dimension";
    private static final String POS = "Pos";
    private static final String THINGS = "Things";
    private static final String KIND = "Kind";
    private static final String ID = "Id";
    private static final String PLACE = "Place";

    public IdentityLedger() {
    }

    /** How the book is made and read back. */
    public static SavedData.Factory<IdentityLedger> factory() {
        return new SavedData.Factory<>(IdentityLedger::new, IdentityLedger::load);
    }

    /** The world's book. */
    public static IdentityLedger get(final MinecraftServer server) {
        final IdentityLedger ledger = server.overworld().getDataStorage().computeIfAbsent(factory(), DATA_NAME);
        if (ledger.newer > 0) {
            SaveFiles.keepNewerCopy(server.overworld(), DATA_NAME, ledger.newer);
            ledger.newer = 0;
        }
        return ledger;
    }

    /** Where the thing with {@code identity} is; null for one no block holds. */
    @Nullable
    public Holder holderOf(final Identity identity) {
        return holders.get(identity);
    }

    /** Every block that holds a thing with an identity of {@code kind}, each once: the whole book is read for it. */
    public Set<GlobalPos> blocksHolding(final ResourceLocation kind) {
        final Set<GlobalPos> blocks = new HashSet<>();
        holders.forEach((identity, holder) -> {
            if (identity.kind().equals(kind)) {
                blocks.add(holder.block());
            }
        });
        return blocks;
    }

    /** Writes down that the thing with {@code identity} is at {@code here}. */
    public void hold(final Identity identity, final Holder here) {
        if (!here.equals(holders.put(identity, here))) {
            setDirty();
        }
    }

    /** The thing with {@code identity} left {@code block}; nothing when it is written down at another. */
    public void letGo(final Identity identity, final GlobalPos block) {
        final Holder holder = holders.get(identity);
        if (holder != null && holder.block().equals(block)) {
            holders.remove(identity);
            setDirty();
        }
    }

    /** How many identities it has written down. */
    public int size() {
        return holders.size();
    }

    /* A block's things together under its place, so a cabinet full of drives writes where it stands once. */
    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final Map<GlobalPos, ListTag> byBlock = new HashMap<>();
        holders.forEach((identity, holder) -> {
            final CompoundTag one = new CompoundTag();
            one.putString(KIND, identity.kind().toString());
            one.putUUID(ID, identity.id());
            one.putInt(PLACE, holder.place());
            byBlock.computeIfAbsent(holder.block(), block -> new ListTag()).add(one);
        });
        final ListTag blocks = new ListTag();
        byBlock.forEach((block, things) -> {
            final CompoundTag one = new CompoundTag();
            one.putString(DIMENSION, block.dimension().location().toString());
            one.putLong(POS, block.pos().asLong());
            one.put(THINGS, things);
            blocks.add(one);
        });
        tag.put(BLOCKS, blocks);
        return LAYOUT.stamp(tag);
    }

    private static IdentityLedger load(final CompoundTag saved, final HolderLookup.Provider registries) {
        final IdentityLedger ledger = new IdentityLedger();
        final int found = SaveLayout.versionOf(saved);
        if (LAYOUT.isNewer(found)) {
            ledger.newer = found;
        }
        final CompoundTag tag = LAYOUT.read(saved);
        for (final Tag element : tag.getList(BLOCKS, Tag.TAG_COMPOUND)) {
            final CompoundTag block = (CompoundTag) element;
            final ResourceLocation dimension = ResourceLocation.tryParse(block.getString(DIMENSION));
            if (dimension == null) {
                continue;
            }
            final GlobalPos at = GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dimension),
                    BlockPos.of(block.getLong(POS)));
            for (final Tag thing : block.getList(THINGS, Tag.TAG_COMPOUND)) {
                final CompoundTag one = (CompoundTag) thing;
                final ResourceLocation kind = ResourceLocation.tryParse(one.getString(KIND));
                final UUID id = one.hasUUID(ID) ? one.getUUID(ID) : null;
                if (kind != null && id != null) {
                    ledger.holders.put(new Identity(kind, id), new Holder(at, one.getInt(PLACE)));
                }
            }
        }
        return ledger;
    }

    /**
     * Where a thing is: the block that holds it and the place in it, as the block numbers its places.
     *
     * @param block the block, and its dimension
     * @param place which of the block's places
     */
    public record Holder(GlobalPos block, int place) {
    }
}
