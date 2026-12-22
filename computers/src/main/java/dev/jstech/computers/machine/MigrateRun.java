/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.IMachineWork;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.IndexUpkeep;
import dev.jstech.computers.operation.NetworkStatistics;
import dev.jstech.computers.operation.OperationTypeId;
import dev.jstech.computers.operation.index.ItemLocation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IqlMigrate;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;

/**
 * A MIGRATE (computers/docs/design/operations.md, "Upkeep of the storage"): items moved between the network's servers
 * by the kind of their disks, one MOVE for each item from the servers of another kind to the server of the kind asked
 * for with the most room. It is one Operation in the log, its MOVEs its SubOperations; it holds no queue of its own,
 * since its work is its MOVEs', which hold theirs.
 */
@TextHolder
final class MigrateRun implements IMachineWork {

    private final UUID operationId = UUID.randomUUID();
    private final String by;
    private final StorageKey shown;
    private final List<Child> children;
    private OperationPriority priority;
    private boolean cancelled;
    private boolean done;
    private byte status = OperationRecord.STATUS_PROCESSING;

    private static final TextKey NOTHING_TO_MOVE = TextKey.of("jsc.migrate.nothing_to_move",
            "nothing to migrate: every %s is on %s already, or this network holds none");
    private static final TextKey NOTHING_OF_THEM = TextKey.of("jsc.migrate.nothing_of_them",
            "nothing to migrate: those items are on %s already, or this network holds none");
    private static final TextKey NO_ROOM = TextKey.of("jsc.migrate.no_room",
            "no server of this network has %s disks with room");
    private static final TextKey MIGRATING = TextKey.of("jsc.migrate.migrating",
            "migrating %s kinds of item to %s");
    private static final TextKey TO_TIER = TextKey.of("jsc.migrate.to_tier", "to %s");
    private static final TextKey UNKNOWN_ITEM = TextKey.of("jsc.migrate.unknown_item", "no such item: %s");
    /* The kinds of Operation that ask for an item, which what is hot and what is cold are counted by. */
    private static final Set<Byte> ASKING = Set.of(OperationRecord.TYPE_SELECT, OperationRecord.TYPE_MOVE,
            OperationRecord.TYPE_DELETE, OperationRecord.TYPE_SEND, OperationRecord.TYPE_CRAFT);

    private MigrateRun(final String by, final StorageKey shown, final List<Child> children,
                       final OperationPriority priority) {
        this.by = by;
        this.shown = shown;
        this.children = children;
        this.priority = priority;
    }

    /**
     * Starts the MIGRATE {@code asked} on the network of {@code mainframe}, through the servers {@code iql} reaches.
     *
     * @param by who asked, as the log shows it
     */
    static ICliComputer.OpResult start(final MainframeBlockEntity mainframe, final IqlService iql,
                                       final IqlMigrate asked, final String by) {
        final NetworkUuid network = mainframe.networkUuid();
        if (!(mainframe.getLevel() instanceof ServerLevel level) || network == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        // The request's reader takes these three words and no other.
        final StorageTier tier = switch (asked.tier()) {
            case "nvme" -> StorageTier.NVME;
            case "ssd" -> StorageTier.SSD;
            default -> StorageTier.HDD;
        };
        final List<StorageKey> keys;
        if (asked.rank() == IqlMigrate.Rank.ITEM) {
            final StorageKey key = StorageKey.byName(asked.item());
            if (key == null) {
                return ICliComputer.OpResult.fail(UNKNOWN_ITEM.with(asked.item()));
            }
            keys = List.of(key);
        } else {
            keys = ranked(mainframe, level, asked.rank(), (int) Math.min(Integer.MAX_VALUE, asked.count()));
        }
        final NodeUuid destination = roomiest(mainframe, level, network, tier);
        if (destination == null) {
            return ICliComputer.OpResult.fail(NO_ROOM.with(asked.tier()));
        }
        final List<Child> children = new ArrayList<>();
        for (final StorageKey key : keys) {
            final Set<NodeUuid> from = new HashSet<>();
            long there = 0L;
            for (final ItemLocation location : mainframe.networkIndex().locations(key)) {
                if (location.tier() != tier && !location.server().equals(destination)) {
                    from.add(location.server());
                    there += location.quantity();
                }
            }
            final long demand = asked.rank() == IqlMigrate.Rank.ITEM && asked.count() > 0L
                    ? Math.min(asked.count(), there) : there;
            if (from.isEmpty() || demand <= 0L) {
                continue;
            }
            final INetworkOperation move = mainframe.networkOperations().move(key, demand,
                    iql.serverSinkOf(destination), by, from);
            if (move != null) {
                move.setPriority(asked.priority());
                children.add(new Child(key.displayName().getString() + " > "
                        + NetworkLookup.serverLabel(level, destination), demand, move));
            }
        }
        if (children.isEmpty()) {
            return ICliComputer.OpResult.fail(keys.size() == 1
                    ? NOTHING_TO_MOVE.with(keys.getFirst().displayName().getString(), asked.tier())
                    : NOTHING_OF_THEM.with(asked.tier()));
        }
        final StorageKey shown = keys.size() == 1 ? keys.getFirst() : StorageKey.of(IndexUpkeep.icon(Items.HOPPER,
                Component.literal(TO_TIER.with(asked.tier().toUpperCase(Locale.ROOT)).english())));
        mainframe.submitNeural((serverLevel, net) -> new MigrateRun(by, shown, children, asked.priority()));
        return ICliComputer.OpResult.ok(MIGRATING.with(children.size(), asked.tier()));
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return OperationTypeId.MIGRATE.registryId();
    }

    @Override
    public void tick(final long throughputBudget) {
        if (done) {
            return;
        }
        long moved = 0L;
        boolean any = false;
        for (final Child child : children) {
            if (!child.move().isDone()) {
                return;
            }
            final long here = child.move().toRecord().moved();
            moved += here;
            any |= here > 0L;
        }
        long asked = 0L;
        for (final Child child : children) {
            asked += child.demand();
        }
        done = true;
        status = cancelled ? OperationRecord.STATUS_DISCARDED : moved >= asked ? OperationRecord.STATUS_COMPLETED
                : any ? OperationRecord.STATUS_PARTIAL : OperationRecord.STATUS_FAILED;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public void abandon() {
        cancel();
    }

    @Override
    public void cancel() {
        cancelled = true;
        for (final Child child : children) {
            if (!child.move().isDone()) {
                child.move().cancel();
            }
        }
    }

    @Override
    public boolean pause(final boolean pause) {
        boolean any = false;
        for (final Child child : children) {
            any |= !child.move().isDone() && child.move().pause(pause);
        }
        return any;
    }

    @Override
    public boolean paused() {
        return !done && children.stream().anyMatch(child -> child.move().paused());
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = priority;
        for (final Child child : children) {
            child.move().setPriority(priority);
        }
    }

    @Override
    public String askedBy() {
        return by;
    }

    @Override
    public OperationRecord toRecord() {
        final List<OperationRecord.SubRow> subs = new ArrayList<>();
        long asked = 0L;
        long moved = 0L;
        for (final Child child : children) {
            final OperationRecord record = child.move().isDone() ? child.move().toRecord()
                    : child.move().liveRecord();
            asked += child.demand();
            moved += record.moved();
            if (subs.size() < OperationRecord.MAX_SUBS) {
                subs.add(new OperationRecord.SubRow(child.label(), child.demand(), record.moved(),
                        child.move().isDone() ? OperationRecord.SubRow.SUB_COMPLETED
                                : OperationRecord.SubRow.SUB_STREAMING, OperationRecord.TYPE_MOVE));
            }
        }
        final OperationRecord record = new OperationRecord(operationId, OperationRecord.TYPE_MIGRATE, shown, asked,
                moved, status, priority, List.of(), List.copyOf(subs), 0L, 0L, OperationFailure.NONE, "", "", "");
        return paused() ? record.withHold(OperationRecord.HOLD_PAUSED) : record;
    }

    @Override
    public OperationRecord liveRecord() {
        return toRecord();
    }

    /* The kinds held now, the most asked for in the last hour first (HOT) or the least (COLD), {@code most} of them. */
    private static List<StorageKey> ranked(final MainframeBlockEntity mainframe, final ServerLevel level,
                                           final IqlMigrate.Rank rank, final int most) {
        final long since = level.getGameTime() - NetworkStatistics.TICKS_PER_HOUR;
        final Map<StorageKey, Long> asked = new HashMap<>();
        for (final OperationRecord record : mainframe.recentOperations()) {
            if (record.settledAt() >= since && ASKING.contains(record.type()) && record.key() != null) {
                asked.merge(record.key(), record.requested(), Long::sum);
            }
        }
        final Map<StorageKey, Long> held = mainframe.networkIndex().snapshot();
        final Comparator<StorageKey> byAsks = Comparator.comparingLong(key -> asked.getOrDefault(key, 0L));
        final Comparator<StorageKey> order = rank == IqlMigrate.Rank.HOT ? byAsks.reversed()
                : byAsks.thenComparing(Comparator.comparingLong((StorageKey key) -> held.getOrDefault(key, 0L))
                        .reversed());
        return held.keySet().stream()
                .filter(key -> rank == IqlMigrate.Rank.COLD || asked.getOrDefault(key, 0L) > 0L)
                .sorted(order).limit(Math.max(0, most)).toList();
    }

    /* The server of {@code tier} disks with the most room on the network, or null for none with any. */
    private static NodeUuid roomiest(final MainframeBlockEntity mainframe, final ServerLevel level,
                                     final NetworkUuid network, final StorageTier tier) {
        NodeUuid best = null;
        long most = 0L;
        for (final ItemLocation room : mainframe.networkIndex().freeSpace(level, network)) {
            if (room.tier() == tier && room.quantity() > most) {
                best = room.server();
                most = room.quantity();
            }
        }
        return best;
    }

    /** One MOVE of a MIGRATE: what it moves where, how many, and the Operation. */
    private record Child(String label, long demand, INetworkOperation move) {
    }
}
