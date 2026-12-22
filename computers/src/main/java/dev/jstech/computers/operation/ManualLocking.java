/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.trace.TracePoints;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.GameProfileCache;
import org.jetbrains.annotations.Nullable;

/**
 * Holds taken and let go by hand on a network's storage, each written in its Operations log as a LOCK or an UNLOCK
 * whose SubOperations are the servers whose items it held or let go, with how many on each
 * (computers/docs/design/operations.md, "Concurrency"); and the holds whose time runs out, let go by themselves.
 */
@TextHolder
public final class ManualLocking {

    /** Why a hold was not taken: one of that name, or an unnamed one on the item, is held already. */
    public static final TextKey ALREADY_LOCKED =
            TextKey.of("jsc.service.operations.already_locked", "%s is already locked");
    /** Why a hold was not taken: nothing of the item was free. */
    public static final TextKey NOTHING_TO_LOCK = TextKey.of("jsc.service.operations.nothing_to_lock",
            "nothing to lock: the network holds no free %s");
    /** Why nothing was let go: no hold of that name, nor on that item. */
    public static final TextKey NOT_LOCKED = TextKey.of("jsc.service.operations.not_locked", "%s is not locked");
    /** Who let go of a hold whose time ran out, as its UNLOCK's row says it. */
    public static final TextKey RAN_OUT = TextKey.of("jsc.lock.ran_out", "its time ran out");
    /** How often, in ticks, the holds are looked over for one whose time ran out. */
    public static final long LOOK_EVERY = 20L;
    private static final TextKey RAN_OUT_NAMED = TextKey.of("jsc.event_log.lock_ran_out",
            "The lock %s on %s %s ran out and let them go");
    private static final TextKey RAN_OUT_UNNAMED = TextKey.of("jsc.event_log.lock_ran_out_unnamed",
            "The lock on %s %s ran out and let them go");

    private ManualLocking() {
    }

    /**
     * Takes the hold {@code request} asks for on {@code mainframe}'s network and writes its LOCK in the log as asked by
     * {@code by}: completed with what it held where, or failed with why nothing was.
     */
    public static HandLocks.Taken lock(final MainframeBlockEntity mainframe, final HandLocks.Request request,
                                       final String by) {
        final NetworkUuid network = mainframe.networkUuid();
        if (!mainframe.isRunning() || network == null || !(mainframe.getLevel() instanceof ServerLevel level)) {
            return new HandLocks.Taken(null, Map.of(), HandLocks.Refusal.NOTHING_FREE);
        }
        final HandLocks.Taken taken = mainframe.networkIndex().handLocks().take(request);
        final String item = request.key().displayName().getString();
        final HandLocks.HandLock lock = taken.lock();
        if (lock != null) {
            TracePoints.lockedByHand(level, network, request.key(), lock.amount());
            record(mainframe, level, OperationRecord.TYPE_LOCK, lock.id(), request.key(), request.demand(),
                    lock.amount(), taken.perServer(), OperationFailure.NONE, by, request.name());
        } else {
            final TextKey why = taken.refusal() == HandLocks.Refusal.ALREADY ? ALREADY_LOCKED : NOTHING_TO_LOCK;
            record(mainframe, level, OperationRecord.TYPE_LOCK, UUID.randomUUID(), request.key(), request.demand(),
                    0L, Map.of(), OperationFailure.of(why, request.name().isBlank() ? item : request.name()), by,
                    request.name());
        }
        return taken;
    }

    /**
     * Takes the hold {@code request} asks for on the network of {@code far}, for the network of {@code home} across
     * their federation: a LOCK in both logs, the far one asked by {@code farBy} with its servers as SubOperations, this
     * one asked by {@code by} with the far network, {@code farName}, as its one SubOperation.
     */
    public static HandLocks.Taken lockAcross(final MainframeBlockEntity home, final MainframeBlockEntity far,
                                             final HandLocks.Request request, final String by, final String farBy,
                                             final String farName) {
        final HandLocks.Taken taken = lock(far, request, farBy);
        if (home.getLevel() instanceof ServerLevel level) {
            final HandLocks.HandLock lock = taken.lock();
            final List<OperationRecord.SubRow> there = lock == null ? List.of() : List.of(new OperationRecord.SubRow(
                    farName, lock.amount(), lock.amount(), OperationRecord.SubRow.SUB_COMPLETED,
                    OperationRecord.TYPE_LOCK));
            final OperationFailure cause = lock != null ? OperationFailure.NONE : OperationFailure.of(
                    taken.refusal() == HandLocks.Refusal.ALREADY ? ALREADY_LOCKED : NOTHING_TO_LOCK,
                    request.name().isBlank() ? request.key().displayName().getString() : request.name());
            recordRows(home, OperationRecord.TYPE_LOCK, lock == null ? UUID.randomUUID() : lock.id(), request.key(),
                    request.demand(), taken.held(), there, cause, by, request.name());
        }
        return taken;
    }

    /** Lets go of the hold named {@code name} and writes its UNLOCK as asked by {@code by}; empty for no such hold. */
    public static List<HandLocks.Released> unlockNamed(final MainframeBlockEntity mainframe, final String name,
                                                       final String by) {
        final List<HandLocks.Released> released = mainframe.networkIndex().handLocks().letGoNamed(name);
        written(mainframe, released, by);
        return released;
    }

    /**
     * Lets go of every hold on {@code key}, named or not, and writes an UNLOCK for each as asked by {@code by}; when
     * there was none, a failed UNLOCK saying so.
     */
    public static List<HandLocks.Released> unlockItem(final MainframeBlockEntity mainframe, final StorageKey key,
                                                      final String by) {
        final List<HandLocks.Released> released = mainframe.networkIndex().handLocks().letGoOf(key);
        if (released.isEmpty() && mainframe.getLevel() instanceof ServerLevel level) {
            record(mainframe, level, OperationRecord.TYPE_UNLOCK, UUID.randomUUID(), key, 0L, 0L, Map.of(),
                    OperationFailure.of(NOT_LOCKED, key.displayName().getString()), by, "");
        }
        written(mainframe, released, by);
        return released;
    }

    /**
     * Lets go of the holds on {@code mainframe}'s network whose time has run out, each written as an UNLOCK whose time
     * ran out, and told in the network's event log.
     */
    public static void runOut(final MainframeBlockEntity mainframe, final ServerLevel level) {
        final List<HandLocks.Released> released = mainframe.networkIndex().handLocks().runOut(level.getGameTime());
        if (released.isEmpty()) {
            return;
        }
        written(mainframe, released, GameText.resolve(RAN_OUT.text()));
        for (final HandLocks.Released one : released) {
            final HandLocks.HandLock lock = one.lock();
            final String item = lock.key().displayName().getString();
            NetworkEvents.record(level, mainframe.networkUuid(), EventLevel.INFO, mainframe.nodeUuid(),
                    mainframe.hostname(), lock.named() ? RAN_OUT_NAMED.with(lock.name(), lock.amount(), item)
                            : RAN_OUT_UNNAMED.with(lock.amount(), item));
        }
    }

    /**
     * Who a hold belongs to, as the lock list shows it: the player {@code owner}'s name, or {@code asker} (the machine
     * that asked, as a job's hold has no player behind it).
     */
    public static String ownerName(final ServerLevel level, @Nullable final UUID owner, final String asker) {
        if (owner == null) {
            return asker;
        }
        final ServerPlayer online = level.getServer().getPlayerList().getPlayer(owner);
        if (online != null) {
            return online.getGameProfile().getName();
        }
        final GameProfileCache profiles = level.getServer().getProfileCache();
        return profiles == null ? asker : profiles.get(owner).map(GameProfile::getName).orElse(asker);
    }

    private static void written(final MainframeBlockEntity mainframe, final List<HandLocks.Released> released,
                                final String by) {
        if (!(mainframe.getLevel() instanceof ServerLevel level)) {
            return;
        }
        for (final HandLocks.Released one : released) {
            final HandLocks.HandLock lock = one.lock();
            record(mainframe, level, OperationRecord.TYPE_UNLOCK, lock.id(), lock.key(), lock.amount(), lock.amount(),
                    one.perServer(), OperationFailure.NONE, by, lock.name());
        }
    }

    /* One LOCK's or UNLOCK's row: its servers as SubOperations of its kind, the hold's name where the machine goes. */
    private static void record(final MainframeBlockEntity mainframe, final ServerLevel level, final byte type,
                               final UUID id, final StorageKey key, final long requested, final long moved,
                               final Map<NodeUuid, Long> perServer, final OperationFailure cause, final String by,
                               final String name) {
        final List<OperationRecord.SubRow> subs = new ArrayList<>();
        for (final Map.Entry<NodeUuid, Long> server : perServer.entrySet()) {
            if (subs.size() >= OperationRecord.MAX_SUBS) {
                break;
            }
            subs.add(new OperationRecord.SubRow(NetworkLookup.serverLabel(level, server.getKey()), server.getValue(),
                    server.getValue(), OperationRecord.SubRow.SUB_COMPLETED, type));
        }
        recordRows(mainframe, type, id, key, requested, moved, subs, cause, by, name);
    }

    private static void recordRows(final MainframeBlockEntity mainframe, final byte type, final UUID id,
                                   final StorageKey key, final long requested, final long moved,
                                   final List<OperationRecord.SubRow> subs, final OperationFailure cause,
                                   final String by, final String name) {
        final byte status = cause == OperationFailure.NONE ? OperationRecord.STATUS_COMPLETED
                : OperationRecord.STATUS_FAILED;
        final OperationRecord made = new OperationRecord(id, type, key, requested, moved, status,
                OperationPriority.DEFAULT, List.of(), List.copyOf(subs), 0L, 0L, cause, "", name, "").withBy(by);
        final String statement = statement();
        mainframe.recordOperation(statement == null ? made : made.withQuery(statement));
    }

    @Nullable
    private static String statement() {
        final String typed = OperationStatements.current();
        return typed == null || typed.isBlank() ? null : typed;
    }
}
