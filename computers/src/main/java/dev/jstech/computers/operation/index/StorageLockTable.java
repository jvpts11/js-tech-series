/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.index;

import dev.jstech.core.uuid.NodeUuid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Tracks which items each Operation has reserved, per server.
 */
public final class StorageLockTable<K> {

    private final Map<UUID, Map<K, Map<NodeUuid, Long>>> byOperation = new HashMap<>();
    private final Map<K, Map<NodeUuid, Long>> aggregate = new HashMap<>();

    public void lock(final UUID operation, final K key, final Map<NodeUuid, Long> allocation) {
        for (final Map.Entry<NodeUuid, Long> entry : allocation.entrySet()) {
            final long quantity = entry.getValue();
            if (quantity <= 0L) {
                continue;
            }
            byOperation.computeIfAbsent(operation, op -> new HashMap<>())
                    .computeIfAbsent(key, k -> new HashMap<>())
                    .merge(entry.getKey(), quantity, Long::sum);
            aggregate.computeIfAbsent(key, k -> new HashMap<>())
                    .merge(entry.getKey(), quantity, Long::sum);
        }
    }

    public void unlock(final UUID operation) {
        final Map<K, Map<NodeUuid, Long>> held = byOperation.remove(operation);
        if (held == null) {
            return;
        }
        for (final Map.Entry<K, Map<NodeUuid, Long>> perItem : held.entrySet()) {
            for (final Map.Entry<NodeUuid, Long> perServer : perItem.getValue().entrySet()) {
                subtractAggregate(perItem.getKey(), perServer.getKey(), perServer.getValue());
            }
        }
    }

    public void release(final UUID operation, final K key, final NodeUuid server, final long amount) {
        if (amount <= 0L) {
            return;
        }
        final Map<K, Map<NodeUuid, Long>> held = byOperation.get(operation);
        final Map<NodeUuid, Long> perServer = held == null ? null : held.get(key);
        final Long current = perServer == null ? null : perServer.get(server);
        if (current == null) {
            return;
        }
        final long released = Math.min(amount, current);
        if (released >= current) {
            perServer.remove(server);
            if (perServer.isEmpty()) {
                held.remove(key);
            }
            if (held.isEmpty()) {
                byOperation.remove(operation);
            }
        } else {
            perServer.put(server, current - released);
        }
        subtractAggregate(key, server, released);
    }

    public long lockedOn(final K key, final NodeUuid server) {
        final Map<NodeUuid, Long> aggForItem = aggregate.get(key);
        return aggForItem == null ? 0L : aggForItem.getOrDefault(server, 0L);
    }

    public long totalLocked(final K key) {
        final Map<NodeUuid, Long> aggForItem = aggregate.get(key);
        if (aggForItem == null) {
            return 0L;
        }
        long sum = 0L;
        for (final long locked : aggForItem.values()) {
            sum += locked;
        }
        return sum;
    }

    public boolean holdsLocks(final UUID operation) {
        return byOperation.containsKey(operation);
    }

    /** What {@code operation} holds of {@code key} on each server it holds some on. */
    public Map<NodeUuid, Long> heldOn(final UUID operation, final K key) {
        final Map<K, Map<NodeUuid, Long>> held = byOperation.get(operation);
        final Map<NodeUuid, Long> perServer = held == null ? null : held.get(key);
        return perServer == null ? Map.of() : Map.copyOf(perServer);
    }

    /** What {@code operation} holds of {@code key}, on every server. */
    public long heldBy(final UUID operation, final K key) {
        final Map<K, Map<NodeUuid, Long>> held = byOperation.get(operation);
        final Map<NodeUuid, Long> perServer = held == null ? null : held.get(key);
        long sum = 0L;
        if (perServer != null) {
            for (final long quantity : perServer.values()) {
                sum += quantity;
            }
        }
        return sum;
    }

    /**
     * Hands up to {@code amount} of what {@code from} holds of {@code key} over to {@code to}, server by server. What
     * is held in all stays as it was: the hold changes hands without being let go and taken again, so nothing else can
     * take the items in between.
     *
     * @return what changed hands, on each server
     */
    public Map<NodeUuid, Long> transfer(final UUID from, final UUID to, final K key, final long amount) {
        final Map<NodeUuid, Long> moved = new LinkedHashMap<>();
        final Map<K, Map<NodeUuid, Long>> held = byOperation.get(from);
        final Map<NodeUuid, Long> perServer = held == null ? null : held.get(key);
        if (perServer == null || amount <= 0L || from.equals(to)) {
            return moved;
        }
        long left = amount;
        final Iterator<Map.Entry<NodeUuid, Long>> servers = perServer.entrySet().iterator();
        while (left > 0L && servers.hasNext()) {
            final Map.Entry<NodeUuid, Long> server = servers.next();
            final long there = server.getValue();
            final long handed = Math.min(left, there);
            moved.put(server.getKey(), handed);
            left -= handed;
            if (handed >= there) {
                servers.remove();
            } else {
                server.setValue(there - handed);
            }
        }
        if (perServer.isEmpty()) {
            held.remove(key);
            if (held.isEmpty()) {
                byOperation.remove(from);
            }
        }
        final Map<NodeUuid, Long> taker = byOperation.computeIfAbsent(to, op -> new HashMap<>())
                .computeIfAbsent(key, k -> new HashMap<>());
        moved.forEach((server, quantity) -> taker.merge(server, quantity, Long::sum));
        return moved;
    }

    /**
     * Who holds some of each of {@code keys}: the ids of the Operations and holds keeping any of it, with nothing for
     * a key nobody holds. All of them are answered in one pass over what is held, however many are asked.
     */
    public Map<K, List<UUID>> holdersOf(final Set<K> keys) {
        final Map<K, List<UUID>> holders = new HashMap<>();
        byOperation.forEach((operation, held) -> {
            for (final K key : held.keySet()) {
                if (keys.contains(key)) {
                    holders.computeIfAbsent(key, any -> new ArrayList<>()).add(operation);
                }
            }
        });
        return holders;
    }

    public int lockingOperationCount() {
        return byOperation.size();
    }

    public void clear() {
        byOperation.clear();
        aggregate.clear();
    }

    /**
     * Takes a released amount off the per-server aggregate. An entry that is not there is left alone
     * instead of being created with a negative amount, which would make free stock look larger than it is.
     */
    private void subtractAggregate(final K key, final NodeUuid server, final long amount) {
        final Map<NodeUuid, Long> aggForItem = aggregate.get(key);
        final Long current = aggForItem == null ? null : aggForItem.get(server);
        if (current == null) {
            return;
        }
        if (current - amount <= 0L) {
            aggForItem.remove(server);
        } else {
            aggForItem.put(server, current - amount);
        }
        if (aggForItem.isEmpty()) {
            aggregate.remove(key);
        }
    }
}
