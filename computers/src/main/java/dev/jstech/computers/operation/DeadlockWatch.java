/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Finds the Operations that wait on one another (computers/docs/design/operations.md, "Concurrency"): who waits on whom
 * is read from what each waits for and who holds it, as databases follow it, and the first circle found has one of its
 * members give way, the one of lower priority, or the newer at the same priority, so the others go on rather than all
 * waiting out the server's time.
 *
 * <p>The holders of everything waited for are read in one pass and the circle is looked for in another
 * ({@link WaitCircle}), so thousands of Operations waiting on the same item cost a look in proportion to how many
 * they are.
 */
@TextHolder
public final class DeadlockWatch {

    /** What the network's event log says of a deadlock: which Operation gave way, to which. */
    public static final TextKey GAVE_WAY = TextKey.of("jsc.event_log.deadlock",
            "Deadlock: Operation %s gave way to %s, each holding what the other waited for");
    /** How often, in ticks, the Operations in flight are looked over for one. */
    public static final long LOOK_EVERY = 20L;

    private DeadlockWatch() {
    }

    /**
     * Looks over {@code live}, the Operations in flight in the order they were taken on, against what {@code index}
     * says each one's waits are held by, and makes the member of the first circle found that can give way do so.
     *
     * @return the circle that gave way, the one that gave way first; empty when none was found
     */
    public static List<INetworkOperation> check(final NetworkIndex index, final List<INetworkOperation> live) {
        final Map<INetworkOperation, Set<StorageKey>> waits = new LinkedHashMap<>();
        final Set<StorageKey> wanted = new HashSet<>();
        for (final INetworkOperation waiter : live) {
            final Set<StorageKey> keys = waiter.isDone() ? Set.of() : waiter.waitsOn();
            if (!keys.isEmpty()) {
                waits.put(waiter, keys);
                wanted.addAll(keys);
            }
        }
        // A circle has two members at least, each waiting.
        if (waits.size() < 2) {
            return List.of();
        }
        final List<INetworkOperation> circle = WaitCircle.first(waits, ownersOf(index, live, wanted));
        if (circle.isEmpty()) {
            return List.of();
        }
        for (final INetworkOperation victim : givers(circle, live)) {
            final INetworkOperation other = circle.get((circle.indexOf(victim) + 1) % circle.size());
            if (victim.deadlocked(ShortId.of(other.operationId().toString()))) {
                final List<INetworkOperation> named = new ArrayList<>(circle);
                named.remove(victim);
                named.addFirst(victim);
                return named;
            }
        }
        return List.of();
    }

    /* The live Operations holding some of each of {@code wanted}: under their own id, or by a hold of theirs. */
    private static Map<StorageKey, Set<INetworkOperation>> ownersOf(final NetworkIndex index,
                                                                    final List<INetworkOperation> live,
                                                                    final Set<StorageKey> wanted) {
        final Map<StorageKey, List<UUID>> holders = index.holdersOf(wanted);
        if (holders.isEmpty()) {
            return Map.of();
        }
        final Map<UUID, INetworkOperation> byHold = new HashMap<>();
        for (final INetworkOperation operation : live) {
            byHold.putIfAbsent(operation.operationId(), operation);
            operation.ownHolds().forEach(hold -> byHold.putIfAbsent(hold, operation));
        }
        final Map<StorageKey, Set<INetworkOperation>> owners = new HashMap<>();
        holders.forEach((key, ids) -> {
            for (final UUID id : ids) {
                final INetworkOperation owner = byHold.get(id);
                if (owner != null) {
                    owners.computeIfAbsent(key, any -> new LinkedHashSet<>()).add(owner);
                }
            }
        });
        return owners;
    }

    /* The members in the order they give way: the lowest priority first, the newer first at the same priority. */
    private static List<INetworkOperation> givers(final List<INetworkOperation> circle,
                                                  final List<INetworkOperation> live) {
        final Map<INetworkOperation, Integer> age = new HashMap<>();
        for (int i = 0; i < live.size(); i++) {
            age.put(live.get(i), i);
        }
        final List<INetworkOperation> order = new ArrayList<>(circle);
        order.sort(Comparator.comparing((INetworkOperation member) -> member.priority())
                .thenComparing(Comparator.comparingInt((INetworkOperation member) -> age.getOrDefault(member, 0))
                        .reversed()));
        return order;
    }
}
