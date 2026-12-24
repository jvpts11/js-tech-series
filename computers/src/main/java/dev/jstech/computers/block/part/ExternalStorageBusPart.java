/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block.part;

import dev.jstech.computers.bus.BusAbilities;
import dev.jstech.computers.bus.BusFeature;
import dev.jstech.computers.bus.BusSettings;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.menu.ExternalStorageBusMenu;
import dev.jstech.computers.operation.ExternalStores;
import dev.jstech.computers.storage.ExternalDataPort;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.multipart.PartType;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * An External Storage Bus: moves nothing itself; the network reaches the inventory its face touches as storage of its
 * own, ten times slower than its servers. The Vintage bus shows the network all of it; from the Legacy, what its filter
 * lets through, read and written or only one way; from the Standard, a priority that decides which storage the network
 * fills first; on the Advanced, tags and the loose match.
 */
public final class ExternalStorageBusPart extends AbstractBusPart {

    private int access = BusSettings.READ_WRITE;
    private long registeredAt = Long.MIN_VALUE;
    private long signatureAt = Long.MIN_VALUE;
    private long signature;
    /* What the face lets go of, as it was read last, and the tick it was read in. */
    private Map<StorageKey, Long> contents = Map.of();
    private long contentsAt = Long.MIN_VALUE;
    /* The network's other buses on this very inventory that come before this one: what they show is counted theirs. */
    private List<ExternalStorageBusPart> before = List.of();

    /** How many times slower the network reaches an external inventory than its own storage. */
    public static final int SLOWER = 10;
    /** How often, in ticks, the inventory is read again for the network's catalog. */
    public static final long SIGNATURE_EVERY = 10L;
    /* How often, in ticks, the bus says again where it is, so the network finds it after a load. */
    private static final long REGISTER_EVERY = 20L;

    public ExternalStorageBusPart(final Era era) {
        super(era, BusAbilities.external(era));
    }

    @Override
    public PartType<?> type() {
        return ComputingParts.externalBus(era());
    }

    @Override
    public ItemStack partItem() {
        return ComputingParts.externalBusItem(era());
    }

    @Override
    public AbstractContainerMenu createMenu(final int containerId, final Inventory inventory,
                                            final CableBlockEntity cable, final Direction mountedFace) {
        return ExternalStorageBusMenu.create(containerId, inventory, cable, mountedFace);
    }

    @Override
    public void serverTick() {
        final ServerLevel level = serverLevel();
        if (level == null) {
            return;
        }
        final long now = level.getGameTime();
        settleLamps(now);
        if (registeredAt == Long.MIN_VALUE || now - registeredAt >= REGISTER_EVERY) {
            registeredAt = now;
            linked = network() != null;
            ExternalStores.register(level, node(), host.getBlockPos(), face, network());
        }
    }

    @Override
    public int access() {
        return access;
    }

    /** Which way the network may use the inventory: read and write, read only, or write only. */
    public boolean setAccess(final int value, final String by) {
        if (!can(BusFeature.ACCESS)) {
            return false;
        }
        access = value == BusSettings.READ_ONLY || value == BusSettings.WRITE_ONLY ? value : BusSettings.READ_WRITE;
        signatureAt = Long.MIN_VALUE;
        return changed(BusSettings.ACCESS, by);
    }

    /** The node the network keeps the inventory's contents under: the same for the same cable face, always. */
    public NodeUuid node() {
        final String where = "external_storage_bus:" + (host == null ? 0L : host.getBlockPos().asLong()) + ":"
                + face.get3DDataValue();
        return new NodeUuid(UUID.nameUUIDFromBytes(where.getBytes(StandardCharsets.UTF_8)));
    }

    /** The network the bus's cable carries now, or null. */
    @Nullable
    public NetworkUuid networkNow() {
        return network();
    }

    /**
     * Says which of the network's buses on this very inventory come before this one, by its other faces or by the
     * other half of a double chest. What they show the network this one leaves to them, so it is counted once.
     */
    public void standBehind(final List<ExternalStorageBusPart> earlier) {
        before = earlier;
    }

    /**
     * What of the inventory the network sees: what the filter lets through and the face lets go of, since what cannot
     * be taken out is not the network's to give; and nothing when it may only write. What another bus on the same
     * inventory shows already is left out.
     */
    public Map<StorageKey, Long> visible() {
        if (before.isEmpty()) {
            return shown();
        }
        // Read together and now: a moment between the two readings would leave a difference that is in no slot.
        final Map<StorageKey, Long> theirs = new HashMap<>();
        for (final ExternalStorageBusPart other : before) {
            other.contentsAt = Long.MIN_VALUE;
            other.shown().forEach((key, count) -> theirs.merge(key, count, Math::max));
        }
        contentsAt = Long.MIN_VALUE;
        final Map<StorageKey, Long> seen = shown();
        theirs.forEach((key, count) -> seen.computeIfPresent(key, (same, own) -> own > count ? own - count : null));
        return seen;
    }

    /** How many of {@code key} the network sees in the inventory, but for what another bus on it shows already. */
    public long count(final StorageKey key) {
        final long all = shown(key);
        long theirs = 0L;
        for (final ExternalStorageBusPart other : before) {
            theirs = all > theirs ? Math.max(theirs, other.shown(key)) : theirs;
        }
        return Math.max(0L, all - theirs);
    }

    /** Takes up to {@code amount} of {@code key} out of the inventory for the network, where it may read. */
    public long take(final StorageKey key, final long amount) {
        final long taken = access == BusSettings.WRITE_ONLY || !admits(key) ? 0L
                : neighborPort().extract(key, amount, false);
        contentsAt = Long.MIN_VALUE;
        return lit(taken);
    }

    /** Puts up to {@code amount} of {@code key} into the inventory for the network, where it may write. */
    public long give(final StorageKey key, final long amount) {
        contentsAt = Long.MIN_VALUE;
        return lit(takesIn(key) ? neighborPort().insert(key, amount, false) : 0L);
    }

    /** Puts back what the network took and could not hand over, whether it may write there or not. */
    public void putBack(final StorageKey key, final long amount) {
        contentsAt = Long.MIN_VALUE;
        neighborPort().insert(key, amount, false);
    }

    /** Whether the network may write {@code key} into the inventory. */
    public boolean takesIn(final StorageKey key) {
        return access != BusSettings.READ_ONLY && admits(key);
    }

    /** How much room the inventory has for the network, by weight, none when it may only read. */
    public long room() {
        return access == BusSettings.READ_ONLY ? 0L : neighborPort().room();
    }

    /** That room as the network's capacity counts it: none where another bus on the same inventory counts it. */
    public long roomCounted() {
        for (final ExternalStorageBusPart other : before) {
            if (other.access != BusSettings.READ_ONLY) {
                return 0L;
            }
        }
        return room();
    }

    /**
     * How many of {@code key} the inventory would take now, of {@code most} asked: its free room says nothing of it,
     * since a slot half full of one thing, a furnace's fuel slot or a tank is room for that thing alone.
     */
    public long roomFor(final StorageKey key, final long most) {
        return takesIn(key) ? neighborPort().insert(key, most, true) : 0L;
    }

    /* A face that shows a network's own storage back to it is no storage to lend the network. */
    @Override
    protected ExternalDataPort neighborPort() {
        return super.neighborPort().withoutNetworks();
    }

    /** How many slots and tanks the inventory has, and how many hold something: what its window tells. */
    public int places() {
        return neighborPort().places();
    }

    public int placesUsed() {
        return neighborPort().placesUsed();
    }

    /** Which storage the network fills first: this one's priority where its era has one, else the network's own. */
    public int fillPriority() {
        return can(BusFeature.PRIORITY) ? priority : 0;
    }

    /** How many items a tick the network moves through the bus: a tenth of what its cable carries, at least one. */
    public long throughput() {
        return Math.max(1L, cableCarries() / SLOWER);
    }

    /** How long the inventory takes to answer, as a drive's seek: ten times the slowest drive's. */
    public int latencyTicks() {
        return StorageTier.HDD.latencyTicks() * SLOWER;
    }

    /**
     * A number that changes when what the network sees in the inventory changes, so the network's catalog reads the
     * inventory again only then. The catalog asks every tick; the inventory is read for it at most every
     * {@link #SIGNATURE_EVERY} ticks, so a large one costs the server little, and the catalog is at most that late.
     */
    public long signature() {
        final ServerLevel level = serverLevel();
        final long now = level == null ? 0L : level.getGameTime();
        if (signatureAt == Long.MIN_VALUE || now - signatureAt >= SIGNATURE_EVERY || now < signatureAt) {
            signatureAt = now;
            long sum = access;
            for (final Map.Entry<StorageKey, Long> seen : visible().entrySet()) {
                sum += seen.getKey().hashCode() * 31L + seen.getValue();
            }
            signature = sum;
        }
        return signature;
    }

    @Override
    public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
        super.save(tag, registries);
        tag.putInt("Access", access);
    }

    @Override
    public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
        super.load(tag, registries);
        final int saved = tag.getInt("Access");
        access = saved == BusSettings.READ_ONLY || saved == BusSettings.WRITE_ONLY ? saved : BusSettings.READ_WRITE;
    }

    /* What this bus lets the network see of the inventory, whether another bus on it shows it too or not. */
    private Map<StorageKey, Long> shown() {
        final Map<StorageKey, Long> seen = new LinkedHashMap<>();
        if (access != BusSettings.WRITE_ONLY) {
            contents().forEach((key, count) -> {
                if (admits(key)) {
                    seen.put(key, count);
                }
            });
        }
        return seen;
    }

    private long shown(final StorageKey key) {
        return access == BusSettings.WRITE_ONLY || !admits(key) ? 0L : neighborPort().takeable(key);
    }

    /*
     * What the face lets go of, read once a tick however often the network asks in it: the network counts, weighs and
     * lists its storage many times a tick, and each reading of a large inventory is a walk of all its slots.
     */
    private Map<StorageKey, Long> contents() {
        final ServerLevel level = serverLevel();
        if (level == null) {
            return neighborPort().takeable();
        }
        if (contentsAt != level.getGameTime()) {
            contents = neighborPort().takeable();
            contentsAt = level.getGameTime();
        }
        return contents;
    }

    /* What the network moved through the bus lights its lamps; gives the amount back. */
    private long lit(final long moved) {
        final ServerLevel level = serverLevel();
        if (moved > 0L && level != null) {
            worked(level.getGameTime());
        }
        return moved;
    }
}
