/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.core.id.StableNames;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** How Ethera's validators and staking pools are written into a save and read back. */
public final class EtheraNbt {

    private static final StableNames<Validator.Status> STATUSES = StableNames.of(Validator.Status.class);

    private EtheraNbt() {
    }

    public static CompoundTag save(final Staking staking) {
        final Staking.Saved saved = staking.saved();
        final CompoundTag tag = new CompoundTag();
        tag.putLong("EpochDone", saved.epochDone());
        tag.putLong("SlotDone", saved.slotDone());
        tag.putLong("MergedAt", saved.mergedAt());
        tag.putLong("MergedDayTime", saved.mergedDayTime());
        tag.putInt("MergedHeight", saved.mergedHeight());
        final ListTag validators = new ListTag();
        for (final Validator.Saved one : saved.validators()) {
            validators.add(validator(one));
        }
        tag.put("Validators", validators);
        final ListTag pools = new ListTag();
        for (final StakingPool.Saved pool : saved.pools()) {
            pools.add(pool(pool));
        }
        tag.put("Pools", pools);
        return tag;
    }

    public static void load(final Staking staking, final CompoundTag tag) {
        final List<Validator.Saved> validators = new ArrayList<>();
        for (final Tag one : tag.getList("Validators", Tag.TAG_COMPOUND)) {
            validators.add(validator((CompoundTag) one));
        }
        final List<StakingPool.Saved> pools = new ArrayList<>();
        for (final Tag one : tag.getList("Pools", Tag.TAG_COMPOUND)) {
            pools.add(pool((CompoundTag) one));
        }
        staking.restore(new Staking.Saved(validators, pools, tag.contains("EpochDone") ? tag.getLong("EpochDone") : -1L,
                tag.contains("SlotDone") ? tag.getLong("SlotDone") : -1L,
                tag.contains("MergedAt") ? tag.getLong("MergedAt") : -1L, tag.getLong("MergedDayTime"),
                tag.getInt("MergedHeight")));
    }

    private static CompoundTag validator(final Validator.Saved one) {
        final CompoundTag tag = new CompoundTag();
        tag.putInt("Index", one.index());
        tag.putString("Secret", one.secret());
        tag.putString("Withdrawal", one.withdrawal());
        tag.putInt("Number", one.number());
        tag.putString("Pool", one.pool());
        tag.putLong("Balance", one.balance());
        tag.putString("Status", one.status().serializedName());
        tag.putLong("StatusSince", one.statusSince());
        tag.putLong("LeavesAt", one.leavesAt());
        tag.putInt("EpochsOnline", one.epochsOnline());
        tag.putInt("EpochsActive", one.epochsActive());
        tag.putLong("LastReward", one.lastReward());
        tag.putLong("Seen", one.seen());
        tag.putString("Signer", one.signer());
        tag.putString("SignerAddress", one.signerAddress());
        tag.putLong("SlashedSlot", one.slashedSlot());
        tag.putString("SlashedBy", one.slashedBy());
        return tag;
    }

    private static Validator.Saved validator(final CompoundTag tag) {
        return new Validator.Saved(tag.getInt("Index"), tag.getString("Secret"), tag.getString("Withdrawal"),
                tag.getInt("Number"), tag.getString("Pool"), tag.getLong("Balance"),
                STATUSES.byName(tag.getString("Status"), Validator.Status.PENDING), tag.getLong("StatusSince"),
                tag.getLong("LeavesAt"), tag.getInt("EpochsOnline"), tag.getInt("EpochsActive"),
                tag.getLong("LastReward"), tag.getLong("Seen"), tag.getString("Signer"),
                tag.getString("SignerAddress"), tag.getLong("SlashedSlot"), tag.getString("SlashedBy"));
    }

    private static CompoundTag pool(final StakingPool.Saved pool) {
        final CompoundTag tag = new CompoundTag();
        tag.putString("Id", pool.id());
        tag.putString("Name", pool.name());
        tag.putString("Server", pool.server());
        tag.putInt("Fee", pool.feePermille());
        tag.putString("FeeAddress", pool.feeAddress());
        tag.putLong("Pooled", pool.pooled());
        tag.putLong("FeesEarned", pool.feesEarned());
        tag.put("Stakes", amounts(pool.stakes()));
        tag.put("Earned", amounts(pool.earned()));
        tag.putIntArray("Validators", pool.validators());
        final ListTag leaving = new ListTag();
        for (final StakingPool.Leaving one : pool.leaving()) {
            final CompoundTag entry = new CompoundTag();
            entry.putString("Address", one.address());
            entry.putLong("Amount", one.amount());
            leaving.add(entry);
        }
        tag.put("Leaving", leaving);
        return tag;
    }

    private static StakingPool.Saved pool(final CompoundTag tag) {
        final List<Integer> validators = new ArrayList<>();
        if (tag.get("Validators") instanceof IntArrayTag array) {
            for (final int index : array.getAsIntArray()) {
                validators.add(index);
            }
        }
        final List<StakingPool.Leaving> leaving = new ArrayList<>();
        for (final Tag one : tag.getList("Leaving", Tag.TAG_COMPOUND)) {
            final CompoundTag entry = (CompoundTag) one;
            leaving.add(new StakingPool.Leaving(entry.getString("Address"), entry.getLong("Amount")));
        }
        return new StakingPool.Saved(tag.getString("Id"), tag.getString("Name"), tag.getString("Server"),
                tag.getInt("Fee"), tag.getString("FeeAddress"), tag.getLong("Pooled"), tag.getLong("FeesEarned"),
                amounts(tag.getList("Stakes", Tag.TAG_COMPOUND)), amounts(tag.getList("Earned", Tag.TAG_COMPOUND)),
                validators, leaving);
    }

    private static ListTag amounts(final Map<String, Long> amounts) {
        final ListTag list = new ListTag();
        for (final Map.Entry<String, Long> one : amounts.entrySet()) {
            final CompoundTag entry = new CompoundTag();
            entry.putString("Address", one.getKey());
            entry.putLong("Amount", one.getValue());
            list.add(entry);
        }
        return list;
    }

    private static Map<String, Long> amounts(final ListTag list) {
        final Map<String, Long> out = new LinkedHashMap<>();
        for (final Tag one : list) {
            final CompoundTag entry = (CompoundTag) one;
            out.put(entry.getString("Address"), entry.getLong("Amount"));
        }
        return out;
    }
}
