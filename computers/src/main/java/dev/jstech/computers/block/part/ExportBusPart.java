/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block.part;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.bus.BusAbilities;
import dev.jstech.computers.bus.BusActivity;
import dev.jstech.computers.bus.BusFeature;
import dev.jstech.computers.menu.ExportBusMenu;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.NetworkSelectOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.storage.ExternalDataPort;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.trace.TracePoints;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.multipart.PartType;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * An Export Bus: takes data out of the network into the block its face touches, as DELETE Operations the Mainframe
 * dispatches ("DELETE" = leaves the network for an external inventory, not destruction), at its era's speed and never
 * faster than its cable carries. It sends what its filter lists, filling the chest up to what it was set to keep, a
 * move at a time of at most its max; the Vintage bus sends the one kind it is set to. When several buses want the same
 * item, the ones of a higher priority take it first.
 */
public non-sealed class ExportBusPart extends AbstractBusPart {

    private NetworkSelectOperation activeOp;
    private StorageKey sentKey;
    private long sentAmount;
    private int ticksSinceExport;
    /* What the bus may still send at its speed: a tick's worth is added each tick, up to a second's worth. */
    private long credit;
    /*
     * What it sends when it sends all but some, by tag or by a loose match: the network's kinds it lets through, and
     * the reading of the network they were taken from, null when they are to be taken again.
     */
    private List<StorageKey> candidates = List.of();
    @Nullable
    private Kinds takenFrom;
    /* Where in its list the next send starts, so every kind gets its turn. */
    private int next;
    /* How many of a long list were tried since the last send with nothing to send, and until when the bus rests. */
    private int fruitless;
    private long restsUntil = Long.MIN_VALUE;

    protected static final int EXPORT_INTERVAL = 2;
    private static final int SECOND = 20;
    private static final long KINDS_KEPT = 20L;
    /*
     * The most kinds tried in one turn. Each is counted in the chest and offered to it, slot by slot, so a network of
     * thousands of kinds before a full chest is gone through over some seconds, never all of it at once.
     */
    private static final int TRIES = 64;
    /* How long a bus waits, in ticks, once a whole long list had nothing to send. */
    private static final long REST = 20L;

    /* The kinds each network holds, read once for every bus on it that sends by more than its list. */
    private static final Map<ServerLevel, Map<NetworkUuid, Kinds>> KINDS = new WeakHashMap<>();

    public ExportBusPart(final Era era) {
        super(era);
    }

    /** One that can be set to what {@code abilities} say, for a part of the same body that is no plain Export Bus. */
    protected ExportBusPart(final Era era, final BusAbilities abilities) {
        super(era, abilities);
    }

    @Override
    public PartType<?> type() {
        return ComputingParts.exportBus(era());
    }

    @Override
    public AbstractContainerMenu createMenu(final int containerId, final Inventory inventory,
                                            final CableBlockEntity cable, final Direction mountedFace) {
        return ExportBusMenu.create(containerId, inventory, cable, mountedFace);
    }

    @Override
    public void serverTick() {
        final ServerLevel level = serverLevel();
        if (level == null) {
            return;
        }
        settleLamps(level.getGameTime());
        final NetworkUuid network = network();
        linked = network != null;
        // Wait for the in-flight DELETE to finish before starting another.
        if (activeOp != null) {
            if (!activeOp.isDone()) {
                return;
            }
            settle(level);
        }
        if (++ticksSinceExport < EXPORT_INTERVAL) {
            return;
        }
        ticksSinceExport = 0;
        final long speed = speed();
        if (network == null || speed <= 0L) {
            return;
        }
        credit = Math.min(credit + speed * EXPORT_INTERVAL, speed * SECOND);
        if (level.getGameTime() < restsUntil || !mayMove(level, network)) {
            return;
        }
        final ExternalDataPort dest = neighborPort();
        final MainframeBlockEntity mainframe = mainframe();
        if (dest.isEmpty() || mainframe == null) {
            return;
        }
        final NetworkStorage storage = NetworkStorage.of(level, network);
        final List<StorageKey> keys = candidates(level, network, storage);
        final int tries = Math.min(keys.size(), TRIES);
        for (int i = 0; i < tries; i++) {
            final StorageKey key = keys.get((next + i) % keys.size());
            /*
             * A bus that wants a kind says so with its priority even while the network has none, so a bus of a higher
             * priority keeps its turn while it waits; then failed DELETEs are not spun on a kind the network lacks.
             */
            final long want = want(level, dest, key);
            if (want <= 0L || !firstFor(level, network, key.id()) || storage.count(key) <= 0L) {
                continue;
            }
            activeOp = mainframe.networkOperations().export(key, want, new Facing(),
                    MoveLabels.bus(MoveLabels.EXPORT_BUS, name()));
            if (activeOp != null) {
                activeOp.abortWhen(this::unmounted);
                TracePoints.exported(level, network, name(), key, want);
                sentKey = key;
                sentAmount = want;
                credit -= want;
                next = (next + i + 1) % keys.size();
                fruitless = 0;
            }
            return;
        }
        if (keys.size() > TRIES) {
            // A long list is gone through a stretch a turn; gone through whole with nothing to send, the bus rests.
            next = (next + TRIES) % keys.size();
            fruitless += TRIES;
            if (fruitless >= keys.size()) {
                fruitless = 0;
                restsUntil = level.getGameTime() + REST;
            }
        }
    }

    @Override
    public ItemStack partItem() {
        return ComputingParts.exportBusItem(era());
    }

    /* A filter just changed sends what it now lets through from the next send, not a second later. */
    @Override
    protected void filterChanged() {
        takenFrom = null;
        fruitless = 0;
        restsUntil = Long.MIN_VALUE;
    }

    /* A finished send, written to the activity as the move it made. */
    private void settle(final ServerLevel level) {
        activity.clock(level.getGameTime(), level.getDayTime());
        final long moved = activeOp.moved();
        if (sentKey != null && moved > 0L) {
            activity.moved(level.getGameTime(), sentKey.id(), moved, moved < sentAmount);
            worked(level.getGameTime());
        }
        activeOp = null;
        sentKey = null;
        sentAmount = 0L;
        markHostChanged();
    }

    /*
     * The kinds the bus sends: the Vintage bus its one kind; a filter of only these, matched exactly, its items; all
     * but some, tags, or a filter matched loosely, the network's kinds that the filter lets through.
     */
    private List<StorageKey> candidates(final ServerLevel level, final NetworkUuid network,
                                        final NetworkStorage storage) {
        if (!can(BusFeature.FILTER)) {
            final StorageKey one = filterKey();
            return one == null ? List.of() : List.of(one);
        }
        if (!exclude && tags.isEmpty()) {
            final List<StorageKey> listed = filterKeys();
            // A filter that lists nothing sends nothing, however it matches.
            if (listed.isEmpty() || !loose()) {
                return listed;
            }
        }
        final Kinds held = kindsOf(level, network, storage);
        if (takenFrom != held) {
            takenFrom = held;
            final List<StorageKey> through = new ArrayList<>();
            for (final StorageKey key : held.keys()) {
                if (admits(key)) {
                    through.add(key);
                }
            }
            candidates = through;
        }
        return candidates;
    }

    /* Whether an item listed stands for every one of its kind, whatever its damage and components. */
    private boolean loose() {
        return fuzzy && can(BusFeature.FUZZY);
    }

    /*
     * How many of {@code key} to send now: as many as the credit and the max allow, up to what the chest is set to
     * keep and what it has room for. A chest that has its keep, or no room, is a hold written to the activity.
     */
    private long want(final ServerLevel level, final ExternalDataPort dest, final StorageKey key) {
        final long now = level.getGameTime();
        final int keepTarget = keepFor(key);
        final long held = dest.count(key);
        // One line for all it holds back when it sends more than it lists: a line a kind would push its moves out.
        final String what = exclude || !tags.isEmpty() ? "" : key.id();
        if (keepTarget > 0 && held >= keepTarget) {
            activity.held(now, what, BusActivity.KEEPS, keepTarget);
            return 0L;
        }
        final int most = maxFor(key);
        long want = Math.min(credit, most > 0 ? most : Long.MAX_VALUE);
        if (keepTarget > 0) {
            want = Math.min(want, keepTarget - held);
        }
        if (want <= 0L) {
            return 0L;
        }
        final long room = dest.insert(key, want, true);
        if (room <= 0L) {
            activity.held(now, what, BusActivity.FULL, 0L);
            return 0L;
        }
        return Math.min(want, room);
    }

    /* The kinds {@code network} holds, read again at most once a second whatever the number of buses that ask. */
    private static Kinds kindsOf(final ServerLevel level, final NetworkUuid network, final NetworkStorage storage) {
        final Map<NetworkUuid, Kinds> known = KINDS.computeIfAbsent(level, any -> new HashMap<>());
        final long now = level.getGameTime();
        final Kinds last = known.get(network);
        if (last != null && last.fresh(now)) {
            return last;
        }
        // Whatever no bus asked about lately goes too, so a network that is gone is not kept.
        known.values().removeIf(each -> !each.fresh(now));
        final Kinds read = new Kinds(now, List.copyOf(storage.query().keySet()));
        known.put(network, read);
        return read;
    }

    /* Whether this bus is on its cable no more: taken off, or gone out of the loaded world with it. */
    private boolean unmounted() {
        return host.isRemoved() || host.getPart(face) != this;
    }

    /*
     * The inventory the bus faces, found again at every delivery: a move takes several ticks, and a chest broken or
     * unloaded meanwhile takes nothing more of it, so what is left stays in the network.
     */
    private final class Facing implements IDataSink {

        @Override
        public long insert(final StorageKey key, final long amount, final boolean simulate) {
            return unmounted() ? 0L : neighborPort().insert(key, amount, simulate);
        }
    }

    /**
     * What a network held as it was last read for its Export Buses.
     *
     * @param at   the game time it was read at
     * @param keys every kind it held
     */
    private record Kinds(long at, List<StorageKey> keys) {

        /* Whether it still stands at {@code now}; a clock set back makes it old. */
        boolean fresh(final long now) {
            return now >= at && now - at < KINDS_KEPT;
        }
    }
}
