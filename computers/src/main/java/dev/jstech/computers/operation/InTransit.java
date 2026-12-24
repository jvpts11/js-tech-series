/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.persistence.SaveFiles;
import dev.jstech.core.persistence.SaveLayout;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/**
 * What is on its way between two places when the world is saved, and what is owed to a network that had no room for it.
 *
 * <p>An Operation that moves items has some in hand for a while: taken off a player or a disk and not written yet, or
 * taken out of storage and not handed over yet. Those are in no block and on no disk, so a world closed, or a game that
 * stopped at once, in the middle of it would come back without them. Every save writes what each running Mainframe's
 * Operations have in hand at that moment beside the disks' contents, and once the world is read again, its Operations
 * gone, the network they belong to is owed them: its Mainframe puts them back into its storage as there is room.
 */
public final class InTransit extends SavedData {

    private final Map<NetworkUuid, Map<StorageKey, Long>> owed = new LinkedHashMap<>();
    /* The Mainframes running now, asked what their Operations have in hand as the world is saved. */
    private final Set<ICarrier> carriers = Collections.newSetFromMap(new IdentityHashMap<>());
    /* The version a newer mod saved the file in, until its copy is kept; 0 when none did. */
    private int newer;

    private static final String FILE = "jsc_in_transit";
    /** The layout the file is saved in. */
    public static final SaveLayout LAYOUT = SaveLayout.of(JsComputers.MODID + ":in_transit");
    private static final String NETWORKS = "Networks";
    private static final String NETWORK = "Network";
    private static final String ITEMS = "Items";
    private static final String KEY = "Key";
    private static final String COUNT = "Count";

    /** A machine whose Operations carry items between two places. */
    public interface ICarrier {

        /** What its Operations have in hand now and nothing else saves, by the network it goes back to. */
        Map<NetworkUuid, Map<StorageKey, Long>> inHand();

        /** The world is about to close: hands what they carry to {@code to} and lets the rest go where it belongs. */
        void settle(InTransit to);
    }

    /** What the world {@code server} runs is owed, kept with its overworld as the disks' contents are. */
    public static InTransit of(final MinecraftServer server) {
        final InTransit kept = server.overworld().getDataStorage().computeIfAbsent(factory(), FILE);
        if (kept.newer > 0) {
            SaveFiles.keepNewerCopy(server.overworld(), FILE, kept.newer);
            kept.newer = 0;
        }
        return kept;
    }

    /** How a world makes it afresh and reads it back from its save. */
    public static SavedData.Factory<InTransit> factory() {
        return new SavedData.Factory<>(InTransit::new, InTransit::load);
    }

    /** Has every running Mainframe settle what it carries before a closing world saves its players and its blocks. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> {
            final InTransit now = of(event.getServer());
            List.copyOf(now.carriers).forEach(carrier -> carrier.settle(now));
        });
    }

    /**
     * Gives {@code amount} of {@code key} back to {@code network}: into its storage as much as there is room for now,
     * and the rest as soon as there is. For what an Operation could not leave where it was going and whoever it came
     * from can take back no more.
     */
    public static void giveBack(final ServerLevel level, final NetworkUuid network, final StorageKey key,
                                final long amount) {
        if (amount > 0L) {
            of(level.getServer()).owe(network, key,
                    amount - NetworkStorage.of(level, network).insert(key, amount));
        }
    }

    /** {@code carrier} runs from now on: what it has in hand is written with every save. */
    public void carries(final ICarrier carrier) {
        carriers.add(carrier);
    }

    /** {@code carrier} is gone: whatever it had in hand it has given back or handed here. */
    public void carriesNoMore(final ICarrier carrier) {
        carriers.remove(carrier);
    }

    /** {@code network} is owed that much more of {@code key}. */
    public void owe(final NetworkUuid network, final StorageKey key, final long amount) {
        if (amount > 0L) {
            owed.computeIfAbsent(network, any -> new LinkedHashMap<>()).merge(key, amount, Long::sum);
            setDirty();
        }
    }

    /** Each of those networks is owed what it is listed with. */
    public void owe(final Map<NetworkUuid, Map<StorageKey, Long>> all) {
        all.forEach((network, items) -> items.forEach((key, amount) -> owe(network, key, amount)));
    }

    /** What {@code network} is owed, by kind. */
    public Map<StorageKey, Long> owedTo(final NetworkUuid network) {
        return Collections.unmodifiableMap(owed.getOrDefault(network, Map.of()));
    }

    /** Puts what {@code network} is owed into its storage, as much as there is room for; how much went in. */
    public long putBack(final ServerLevel level, final NetworkUuid network) {
        final Map<StorageKey, Long> items = owed.get(network);
        if (items == null) {
            return 0L;
        }
        final NetworkStorage storage = NetworkStorage.of(level, network);
        long back = 0L;
        for (final Iterator<Map.Entry<StorageKey, Long>> each = items.entrySet().iterator(); each.hasNext(); ) {
            final Map.Entry<StorageKey, Long> one = each.next();
            final long stored = storage.insert(one.getKey(), one.getValue());
            back += stored;
            if (stored >= one.getValue()) {
                each.remove();
            } else {
                one.setValue(one.getValue() - stored);
            }
        }
        if (items.isEmpty()) {
            owed.remove(network);
        }
        if (back > 0L) {
            setDirty();
        }
        return back;
    }

    /* What is carried changes every tick and says so to nobody, so it is asked for whenever the world is saved. */
    @Override
    public boolean isDirty() {
        return super.isDirty() || !carriers.isEmpty();
    }

    @Override
    public CompoundTag save(final CompoundTag tag, final HolderLookup.Provider registries) {
        final Map<NetworkUuid, Map<StorageKey, Long>> all = new LinkedHashMap<>();
        owed.forEach((network, items) -> all.put(network, new LinkedHashMap<>(items)));
        for (final ICarrier carrier : carriers) {
            carrier.inHand().forEach((network, items) -> items.forEach((key, amount) -> all.computeIfAbsent(network,
                    any -> new LinkedHashMap<>()).merge(key, amount, Long::sum)));
        }
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        final ListTag networks = new ListTag();
        all.forEach((network, items) -> {
            final ListTag list = new ListTag();
            items.forEach((key, amount) -> StorageKey.CODEC.encodeStart(ops, key).result()
                    .filter(written -> amount > 0L).ifPresent(written -> {
                        final CompoundTag one = new CompoundTag();
                        one.put(KEY, written);
                        one.putLong(COUNT, amount);
                        list.add(one);
                    }));
            if (!list.isEmpty()) {
                final CompoundTag one = new CompoundTag();
                one.putString(NETWORK, network.asString());
                one.put(ITEMS, list);
                networks.add(one);
            }
        });
        tag.put(NETWORKS, networks);
        return LAYOUT.stamp(tag);
    }

    private static InTransit load(final CompoundTag saved, final HolderLookup.Provider registries) {
        final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        final InTransit read = new InTransit();
        final int found = SaveLayout.versionOf(saved);
        read.newer = LAYOUT.isNewer(found) ? found : 0;
        for (final Tag each : LAYOUT.read(saved).getList(NETWORKS, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) each;
            final Optional<NetworkUuid> network = NetworkUuid.parse(one.getString(NETWORK));
            for (final Tag item : one.getList(ITEMS, Tag.TAG_COMPOUND)) {
                final CompoundTag owed = (CompoundTag) item;
                final Optional<StorageKey> key = StorageKey.CODEC.parse(ops, owed.get(KEY)).result();
                if (network.isPresent() && key.isPresent()) {
                    read.owe(network.get(), key.get(), owed.getLong(COUNT));
                }
            }
        }
        return read;
    }
}
