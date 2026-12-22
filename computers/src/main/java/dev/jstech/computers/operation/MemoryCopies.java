/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The hot copies that holds taken IN MEMORY keep of their items (computers/docs/design/operations.md, "Concurrency"):
 * each in one machine's memory, 4 MB an item, out of what that machine's programs use. The items stay on their disks,
 * for memory never stores items: a power loss only empties the copies, which are warmed again after the boot. A copy
 * grows as its servers' disks are read, and shrinks as its hold is spent; what a request takes from a hold with a copy
 * it reads without the disks' wait.
 */
public final class MemoryCopies {

    private final HandLocks locks;
    private final Map<String, Copy> byHandle = new LinkedHashMap<>();
    /* The requests handed items from a hold with a warm copy, which read them at memory's speed. */
    private final Set<UUID> hot = new HashSet<>();

    /** What one item takes in memory, in megabytes, as every machine counts it. */
    public static final int ITEM_MB = 4;

    MemoryCopies(final HandLocks locks) {
        this.locks = locks;
    }

    /** The megabytes the copies of the network {@code network} keep in the memory of its machine {@code host}. */
    public static int mbOn(final ServerLevel level, @Nullable final NetworkUuid network,
                           @Nullable final NodeUuid host) {
        if (network == null || host == null) {
            return 0;
        }
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        return mainframe == null ? 0 : mainframe.networkIndex().handLocks().copies().mbOn(host);
    }

    /** Starts the copy of the hold {@code lock} in the memory of {@code host}, cold until its disks are read. */
    public void begin(final HandLocks.HandLock lock, final NodeUuid host, final String hostName) {
        byHandle.put(HandLocks.handleOf(lock), new Copy(host, hostName));
    }

    /** Sets how much of the hold {@code lock} its copy keeps warm now. */
    public void warmed(final HandLocks.HandLock lock, final long amount) {
        final Copy copy = byHandle.get(HandLocks.handleOf(lock));
        if (copy != null) {
            copy.warm = Math.max(0L, amount);
        }
    }

    /** How much of the hold {@code lock} its copy keeps warm: never more than the hold has left; 0 for no copy. */
    public long warmOf(final HandLocks.HandLock lock) {
        final Copy copy = byHandle.get(HandLocks.handleOf(lock));
        return copy == null ? 0L : Math.min(copy.warm, lock.amount());
    }

    /** Whether the request {@code operation} was handed its items from a warm copy, so it reads them from memory. */
    public boolean hotFor(final UUID operation) {
        return hot.contains(operation);
    }

    /** The megabytes the copies keep in the memory of {@code host}. */
    public int mbOn(final NodeUuid host) {
        long items = 0L;
        for (final Map.Entry<String, Copy> each : byHandle.entrySet()) {
            final HandLocks.HandLock lock = locks.byHandle(each.getKey());
            if (lock != null && each.getValue().host.equals(host)) {
                items += Math.min(each.getValue().warm, lock.amount());
            }
        }
        return (int) Math.min(Integer.MAX_VALUE, items * ITEM_MB);
    }

    /** Every copy as it stands, oldest first. */
    public List<Shown> all() {
        final List<Shown> out = new ArrayList<>();
        for (final Map.Entry<String, Copy> each : byHandle.entrySet()) {
            final HandLocks.HandLock lock = locks.byHandle(each.getKey());
            if (lock != null) {
                out.add(new Shown(lock, each.getValue().hostName, Math.min(each.getValue().warm, lock.amount())));
            }
        }
        return out;
    }

    /** Whether any copy is kept, warm or warming. */
    public boolean any() {
        return !byHandle.isEmpty();
    }

    /* The hold known as {@code handle} handed items to {@code operation}: hot, when its copy was warm. */
    void handedOver(final String handle, final UUID operation) {
        final Copy copy = byHandle.get(handle);
        if (copy != null && copy.warm > 0L) {
            hot.add(operation);
        }
    }

    void forget(final UUID operation) {
        hot.remove(operation);
    }

    void drop(final String handle) {
        byHandle.remove(handle);
    }

    void clear() {
        byHandle.clear();
        hot.clear();
    }

    /**
     * A copy as the lock list shows it.
     *
     * @param lock     its hold
     * @param hostName the machine whose memory keeps it
     * @param warm     how much of the hold it keeps warm
     */
    public record Shown(HandLocks.HandLock lock, String hostName, long warm) {
    }

    /** One copy: in which machine's memory, and how much is warm. */
    private static final class Copy {
        private final NodeUuid host;
        private final String hostName;
        private long warm;

        private Copy(final NodeUuid host, final String hostName) {
            this.host = host;
            this.hostName = hostName;
        }
    }
}
