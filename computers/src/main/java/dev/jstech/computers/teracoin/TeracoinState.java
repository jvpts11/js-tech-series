/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.storage.SaveCopies;
import dev.jstech.core.persistence.SaveLayout;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * The world's Teracoin chain, saved as the world's state: one for the whole server, whatever dimension its miners and
 * wallets are in, so it lives with the overworld's data. Beside it, who made each wallet, which the chain itself never
 * knows, and since when a wallet has held what the advancements ask it to hold.
 */
public final class TeracoinState extends SavedData {

    private final TeracoinChain chain = new TeracoinChain();
    /* Ethera, the second chain, and its proof of stake. */
    private final TeracoinChain ethera = new TeracoinChain(Coin.ETA, EtheraSettings.rules(15, Trc.of(2)));
    private final Staking staking = new Staking();
    /* Who made each wallet, by its address. */
    private final Map<String, UUID> owners = new HashMap<>();
    /* Since when, in game ticks, each wallet has held enough without sending any. */
    private final Map<String, Long> heldSince = new HashMap<>();
    /* The layout version of the file just read, until a copy of it is kept if it needs one; -1 with nothing to do. */
    private int readAt = -1;

    /** The layout the file is saved in; one saved before Ethera says no version, which reads as version 0. */
    public static final SaveLayout LAYOUT = SaveLayout.of(JsComputers.MODID + ":teracoin");
    private static final String FILE = "jsc_teracoin";

    public static TeracoinState of(final MinecraftServer server) {
        final TeracoinState state = server.overworld().getDataStorage().computeIfAbsent(factory(), FILE);
        if (state.readAt >= 0) {
            // Before the first save over it: the version before would save this file again without Ethera's chain.
            SaveCopies.keep(server.overworld(), FILE, LAYOUT, state.readAt);
            state.readAt = -1;
        }
        state.chain.useRules(TeracoinSettings.rules());
        state.ethera.useRules(EtheraSettings.rules());
        return state;
    }

    public static SavedData.Factory<TeracoinState> factory() {
        return new SavedData.Factory<>(TeracoinState::new, TeracoinState::load);
    }

    /** The chain. Whoever changes it marks it changed ({@link #setDirty()}), so it is saved. */
    public TeracoinChain chain() {
        return chain;
    }

    /** The chain of {@code coin}. */
    public TeracoinChain chain(final Coin coin) {
        return coin == Coin.ETA ? ethera : chain;
    }

    /** Ethera's chain. Whoever changes it marks it changed, so it is saved. */
    public TeracoinChain ethera() {
        return ethera;
    }

    /** Ethera's validators and staking pools. Whoever changes them marks it changed, so they are saved. */
    public Staking staking() {
        return staking;
    }

    /** Who made the wallet of {@code address}, or null when nobody is known to. */
    @Nullable
    public UUID ownerOf(final String address) {
        return owners.get(address);
    }

    /** Every wallet whose maker is known, by its address. */
    public Map<String, UUID> owners() {
        return Collections.unmodifiableMap(owners);
    }

    /** Notes that {@code player} made the wallet of {@code address}. */
    public void own(final String address, final UUID player) {
        if (!player.equals(owners.put(address, player))) {
            setDirty();
        }
    }

    /** Since when the wallet of {@code address} has held enough without sending any, or null. */
    @Nullable
    public Long heldSince(final String address) {
        return heldSince.get(address);
    }

    /** Sets since when the wallet of {@code address} has held enough, or forgets it for null. */
    public void holdSince(final String address, @Nullable final Long tick) {
        final Long was = tick == null ? heldSince.remove(address) : heldSince.put(address, tick);
        if (!Objects.equals(was, tick)) {
            setDirty();
        }
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        tag.put("Chain", TeracoinNbt.save(chain));
        tag.put("Ethera", TeracoinNbt.save(ethera));
        tag.put("Staking", EtheraNbt.save(staking));
        final ListTag made = new ListTag();
        for (final Map.Entry<String, UUID> owner : owners.entrySet()) {
            final CompoundTag one = new CompoundTag();
            one.putString("Address", owner.getKey());
            one.putUUID("Player", owner.getValue());
            final Long since = heldSince.get(owner.getKey());
            if (since != null) {
                one.putLong("HeldSince", since);
            }
            made.add(one);
        }
        tag.put("Owners", made);
        return LAYOUT.stamp(tag);
    }

    private static TeracoinState load(final CompoundTag saved, final HolderLookup.Provider registries) {
        final TeracoinState state = new TeracoinState();
        state.readAt = SaveLayout.versionOf(saved);
        final CompoundTag tag = LAYOUT.read(saved);
        TeracoinNbt.load(state.chain, tag.getCompound("Chain"));
        if (tag.contains("Ethera")) {
            TeracoinNbt.load(state.ethera, tag.getCompound("Ethera"));
        }
        EtheraNbt.load(state.staking, tag.getCompound("Staking"));
        for (final Tag element : tag.getList("Owners", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) element;
            if (one.hasUUID("Player")) {
                state.owners.put(one.getString("Address"), one.getUUID("Player"));
                if (one.contains("HeldSince")) {
                    state.heldSince.put(one.getString("Address"), one.getLong("HeldSince"));
                }
            }
        }
        return state;
    }
}
