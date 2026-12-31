/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.operation.index.Allocation;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * The holds taken by hand on a network's storage (computers/docs/design/operations.md, "Concurrency"): each an amount
 * of one item held where it lies, under an id of its own in the index's lock table, so that every Operation contending
 * for it waits. A hold has a name or none, an owner (a player, or nobody for a job, which acts as the Mainframe) and,
 * when one was given, a time after which it lets go by itself. An unnamed hold is known by its item, which has one such
 * hold at most; a named one by its name, in any case.
 *
 * <p>A request that names a hold spends what it holds: as the request takes its items, the hold is handed over to the
 * request's own id, never let go and taken again in between, and what it spends leaves the hold.
 */
public final class HandLocks {

    private final Map<String, HandLock> byHandle = new LinkedHashMap<>();
    /* The requests that may spend holds, by their id: those whose items are taken after they were made, a craft's. */
    private final Map<UUID, List<String>> spenders = new HashMap<>();
    private final ITable table;
    private final MemoryCopies copies = new MemoryCopies(this);
    /* The holds the request being made now may spend, for the items it takes while it is made; null for none. */
    @Nullable
    private List<String> spendingNow;

    /** No time: a hold kept until somebody lets it go. */
    public static final long FOREVER = 0L;
    /** Where a hold kept in memory keeps its copy when no machine was named: the Mainframe's own memory. */
    public static final String MAINFRAME = "@mainframe";
    /* What an unnamed hold's handle starts with, before its item, so that no name a player gives can match one. */
    private static final String UNNAMED = "#";

    /** Holds kept in {@code table}, the index's lock table. */
    HandLocks(final ITable table) {
        this.table = table;
    }

    /**
     * Takes the hold {@code request} asks for: as much of its demand as is free where it may draw from.
     *
     * @return what was held where, or why nothing was
     */
    public Taken take(final Request request) {
        final String handle = handleOf(request.name(), request.key());
        if (request.demand() <= 0L || byHandle.containsKey(handle)) {
            return Taken.refused(Refusal.ALREADY);
        }
        final List<String> spending = spendingNow;
        spendingNow = null;
        try {
            final UUID id = UUID.randomUUID();
            final Allocation plan = table.lock(id, request.key(), request.demand(), request.allowed());
            if (plan.allocated() <= 0L) {
                table.unlock(id);
                return Taken.refused(Refusal.NOTHING_FREE);
            }
            final HandLock lock = new HandLock(id, request.name(), request.key(), plan.allocated(), request.owner(),
                    request.ownerName(), request.expiresAt(), request.memoryOn(), request.forNetwork());
            byHandle.put(handle, lock);
            return new Taken(lock, plan.perServer(), Refusal.NONE);
        } finally {
            spendingNow = spending;
        }
    }

    /** The hold named {@code name}, in any case, or null for none. */
    @Nullable
    public HandLock named(final String name) {
        return name.isBlank() ? null : byHandle.get(handleOf(name, null));
    }

    /** Lets go of the hold named {@code name}: what it held where, or nothing for no such hold. */
    public List<Released> letGoNamed(final String name) {
        final HandLock lock = named(name);
        return lock == null ? List.of() : List.of(letGo(lock));
    }

    /** Lets go of every hold on {@code key}, named or not: what each held where. */
    public List<Released> letGoOf(final StorageKey key) {
        final List<Released> released = new ArrayList<>();
        for (final HandLock lock : List.copyOf(byHandle.values())) {
            if (lock.key().equals(key)) {
                released.add(letGo(lock));
            }
        }
        return released;
    }

    /** Lets go of every hold; how many there were. */
    public int letGoAll() {
        final int count = byHandle.size();
        for (final HandLock lock : List.copyOf(byHandle.values())) {
            letGo(lock);
        }
        return count;
    }

    /** Lets go of every hold whose time has run out by {@code now}: what each held where. */
    public List<Released> runOut(final long now) {
        final List<Released> released = new ArrayList<>();
        for (final HandLock lock : List.copyOf(byHandle.values())) {
            if (lock.ranOutAt(now)) {
                released.add(letGo(lock));
            }
        }
        return released;
    }

    /** Every hold, oldest first. */
    public List<HandLock> all() {
        return List.copyOf(byHandle.values());
    }

    /** Whether any hold is on {@code key}. */
    public boolean holds(final StorageKey key) {
        for (final HandLock lock : byHandle.values()) {
            if (lock.key().equals(key)) {
                return true;
            }
        }
        return false;
    }

    /** How much of each item the holds keep in all. */
    public Map<StorageKey, Long> totals() {
        final Map<StorageKey, Long> out = new LinkedHashMap<>();
        for (final HandLock lock : byHandle.values()) {
            out.merge(lock.key(), lock.amount(), Long::sum);
        }
        return out;
    }

    /**
     * Takes again the holds a world was saved with, once its catalog has been read: each against what is there now,
     * holding what it can, with its name, owner and time as they were.
     *
     * @return how many could be taken again
     */
    public int restore(final List<HandLock> saved) {
        int taken = 0;
        for (final HandLock lock : saved) {
            final Request again = new Request(lock.name(), lock.key(), lock.amount(), null, lock.owner(),
                    lock.ownerName(), lock.expiresAt(), lock.memoryOn(), lock.forNetwork());
            if (take(again).lock() != null) {
                taken++;
            }
        }
        return taken;
    }

    /**
     * Makes a request with {@code submit} that may spend the hold named {@code name}: what the request takes as it is
     * made comes out of the hold first. A request that takes its items later is let spend it by
     * {@link #letSpend(UUID, String)}.
     */
    public <T> T spending(final String name, final Supplier<T> submit) {
        return spendingAll(List.of(name), submit);
    }

    /** The same with every hold {@code names} names, each spent for the item it keeps. */
    public <T> T spendingAll(final Collection<String> names, final Supplier<T> submit) {
        final List<String> before = spendingNow;
        spendingNow = handlesOf(names);
        try {
            return submit.get();
        } finally {
            spendingNow = before;
        }
    }

    /**
     * Goes on with the request {@code operation} by {@code work}, which may spend what that request was let spend: a
     * plan made some seconds after its order was asked for reads the order's holds as its own, as one made at once
     * does.
     */
    public <T> T spendingAs(final UUID operation, final Supplier<T> work) {
        final List<String> before = spendingNow;
        spendingNow = spenders.getOrDefault(operation, before);
        try {
            return work.get();
        } finally {
            spendingNow = before;
        }
    }

    /** Lets the request {@code operation} spend the hold named {@code name} whenever it takes its items. */
    public void letSpend(final UUID operation, final String name) {
        letSpendAll(operation, List.of(name));
    }

    /** The same with every hold {@code names} names. */
    public void letSpendAll(final UUID operation, final Collection<String> names) {
        spenders.put(operation, handlesOf(names));
    }

    /**
     * Lets {@code operation}, the request being made now, spend later too what it may spend as it is made: one that
     * waits for what others hold takes its items only once they are let go of.
     */
    public void keepSpending(final UUID operation) {
        if (spendingNow != null) {
            spenders.put(operation, spendingNow);
        }
    }

    /** How much of {@code key} the request {@code operation} may take out of holds; it takes nothing here. */
    public long spendable(final UUID operation, final StorageKey key) {
        long total = 0L;
        for (final String handle : spentBy(operation, key)) {
            total += byHandle.get(handle).amount();
        }
        return total;
    }

    /**
     * What the holds the request {@code operation} may spend keep, by item; those of the request being made now when
     * {@code operation} is null or was let spend none. A request that plans what it will take counts this with what is
     * free: held against everybody else, it is the request's own.
     */
    public Map<StorageKey, Long> spendableBy(@Nullable final UUID operation) {
        final List<String> handles = operation == null ? spendingNow : spenders.getOrDefault(operation, spendingNow);
        if (handles == null || handles.isEmpty()) {
            return Map.of();
        }
        final Map<StorageKey, Long> out = new LinkedHashMap<>();
        for (final String one : handles) {
            final HandLock held = byHandle.get(one);
            if (held != null && !held.id().equals(operation)) {
                out.merge(held.key(), held.amount(), Long::sum);
            }
        }
        return out;
    }

    /** The hold whose id in the lock table is {@code id}, or null for none. */
    @Nullable
    public HandLock byId(final UUID id) {
        for (final HandLock lock : byHandle.values()) {
            if (lock.id().equals(id)) {
                return lock;
            }
        }
        return null;
    }

    /** Forgets that the request {@code operation} may spend a hold, once it has settled. */
    public void forget(final UUID operation) {
        spenders.remove(operation);
        copies.forget(operation);
    }

    /** The hot copies the holds keep in machines' memory. */
    public MemoryCopies copies() {
        return copies;
    }

    /**
     * The name of the hold of {@code key} set aside for the federated network {@code network}, the one its RECEIVE
     * takes first; empty when none is.
     */
    public String setAsideFor(final String network, final StorageKey key) {
        for (final HandLock lock : byHandle.values()) {
            if (lock.named() && lock.key().equals(key) && lock.forNetwork().equalsIgnoreCase(network)) {
                return lock.name();
            }
        }
        return "";
    }

    /* The hold whose handle is {@code handle}, or null for none. */
    @Nullable
    HandLock byHandle(final String handle) {
        return byHandle.get(handle);
    }

    /* How a hold is known among the others: its name in lower case, or its item for an unnamed one. */
    static String handleOf(final HandLock lock) {
        return handleOf(lock.name(), lock.key());
    }

    /**
     * Hands over to {@code operation}, which is taking {@code demand} of {@code key}, what the hold it may spend keeps
     * of it: called by the index as the request takes its items, before it takes any that are free.
     *
     * @return what was handed over, on each server; empty when the request may spend no hold of that item
     */
    Map<NodeUuid, Long> spendFor(final UUID operation, final StorageKey key, final long demand) {
        if (demand <= 0L) {
            return Map.of();
        }
        /*
         * Every hold of the item the request may spend, one after another: an Operation of several steps may keep more
         * than one of the same item, and all of them are its own.
         */
        final Map<NodeUuid, Long> all = new LinkedHashMap<>();
        long wanted = demand;
        for (final String handle : spentBy(operation, key)) {
            if (wanted <= 0L) {
                break;
            }
            final HandLock lock = byHandle.get(handle);
            final Map<NodeUuid, Long> handed = table.transfer(lock.id(), operation, key,
                    Math.min(wanted, lock.amount()));
            // What a hot copy kept in memory is handed over hot: the request reads it without the disks' wait.
            copies.handedOver(handle, operation);
            long total = 0L;
            for (final Map.Entry<NodeUuid, Long> one : handed.entrySet()) {
                total += one.getValue();
                all.merge(one.getKey(), one.getValue(), Long::sum);
            }
            wanted -= total;
            final long left = lock.amount() - total;
            if (left <= 0L) {
                byHandle.remove(handle);
                copies.drop(handle);
                table.unlock(lock.id());
            } else {
                byHandle.put(handle, lock.withAmount(left));
            }
        }
        return all;
    }

    /** Forgets every hold without touching the lock table, which is being cleared with it. */
    void clear() {
        byHandle.clear();
        spenders.clear();
        spendingNow = null;
        copies.clear();
    }

    /** {@code locks} as a world keeps them: what each held, of what, by whom, and when it lets go. */
    public static ListTag save(final List<HandLock> locks, final HolderLookup.Provider registries) {
        final ListTag holds = new ListTag();
        for (final HandLock lock : locks) {
            StorageKey.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), lock.key())
                    .result().ifPresent(encoded -> {
                        final CompoundTag hold = new CompoundTag();
                        hold.put("key", encoded);
                        hold.putLong("amount", lock.amount());
                        hold.putString("name", lock.name());
                        if (lock.owner() != null) {
                            hold.putUUID("owner", lock.owner());
                        }
                        hold.putString("ownerName", lock.ownerName());
                        hold.putLong("expires", lock.expiresAt());
                        hold.putString("memoryOn", lock.memoryOn());
                        hold.putString("forNetwork", lock.forNetwork());
                        holds.add(hold);
                    });
        }
        return holds;
    }

    /** The holds a world was saved with, to {@link #restore} once its catalog is read; holds written unnamed too. */
    public static List<HandLock> load(final ListTag holds, final HolderLookup.Provider registries) {
        final List<HandLock> out = new ArrayList<>();
        for (int i = 0; i < holds.size(); i++) {
            final CompoundTag hold = holds.getCompound(i);
            StorageKey.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), hold.get("key"))
                    .result().ifPresent(key -> out.add(new HandLock(UUID.randomUUID(), hold.getString("name"), key,
                            hold.getLong("amount"), hold.hasUUID("owner") ? hold.getUUID("owner") : null,
                            hold.getString("ownerName"), hold.contains("expires", Tag.TAG_LONG)
                            ? hold.getLong("expires") : FOREVER, hold.getString("memoryOn"),
                            hold.getString("forNetwork"))));
        }
        return out;
    }

    /* The handles of the holds of {@code key} the request {@code operation} may spend, in the order they were given. */
    private List<String> spentBy(final UUID operation, final StorageKey key) {
        final List<String> handles = spenders.getOrDefault(operation, spendingNow);
        if (handles == null || handles.isEmpty()) {
            return List.of();
        }
        List<String> found = List.of();
        for (final String one : handles) {
            final HandLock held = byHandle.get(one);
            if (held != null && held.key().equals(key) && !held.id().equals(operation)) {
                if (found.isEmpty()) {
                    found = new ArrayList<>(2);
                }
                found.add(one);
            }
        }
        return found;
    }

    private Released letGo(final HandLock lock) {
        final Map<NodeUuid, Long> held = table.heldOn(lock.id(), lock.key());
        copies.drop(handleOf(lock.name(), lock.key()));
        byHandle.remove(handleOf(lock.name(), lock.key()));
        table.unlock(lock.id());
        return new Released(lock, held);
    }

    private static List<String> handlesOf(final Collection<String> names) {
        final List<String> handles = new ArrayList<>(names.size());
        for (final String name : names) {
            handles.add(handleOf(name, null));
        }
        return List.copyOf(handles);
    }

    /* A named hold by its name in lower case; an unnamed one by its item, never confused with a name. */
    private static String handleOf(final String name, @Nullable final StorageKey key) {
        if (!name.isBlank()) {
            return name.strip().toLowerCase(Locale.ROOT);
        }
        return UNNAMED + (key == null ? "" : key.registryId());
    }

    /** What the holds are kept in: the index's lock table, as the index takes and lets go of its own holds. */
    interface ITable {

        /** Holds up to {@code demand} of {@code key} under {@code id}, from {@code allowed} or anywhere. */
        Allocation lock(UUID id, StorageKey key, long demand, @Nullable Set<NodeUuid> allowed);

        /** Lets go of all {@code id} holds. */
        void unlock(UUID id);

        /** What {@code id} holds of {@code key}, on each server. */
        Map<NodeUuid, Long> heldOn(UUID id, StorageKey key);

        /** Hands up to {@code amount} of {@code from}'s hold of {@code key} to {@code to}. */
        Map<NodeUuid, Long> transfer(UUID from, UUID to, StorageKey key, long amount);
    }

    /** Why a hold was not taken. */
    public enum Refusal {
        /** It was taken. */
        NONE,
        /** A hold of that name, or an unnamed one on that item, is held already. */
        ALREADY,
        /** Nothing of the item was free to hold. */
        NOTHING_FREE
    }

    /**
     * One hold taken by hand.
     *
     * @param id        its id in the lock table
     * @param name      the name it was given, empty for none
     * @param key       what it holds
     * @param amount    how much it holds
     * @param owner     the player who took it, or null for a job
     * @param ownerName who took it, as the lock list shows them
     * @param expiresAt the world's tick it lets go on, or {@link #FOREVER}
     * @param memoryOn   the machine whose memory keeps a hot copy of its items, {@link #MAINFRAME} for the Mainframe's,
     *                   empty for none
     * @param forNetwork the federated network it is set aside for, whose RECEIVE takes it first; empty for none
     */
    public record HandLock(UUID id, String name, StorageKey key, long amount, @Nullable UUID owner, String ownerName,
                           long expiresAt, String memoryOn, String forNetwork) {

        /** One kept in no machine's memory and set aside for no network. */
        public HandLock(final UUID id, final String name, final StorageKey key, final long amount,
                        @Nullable final UUID owner, final String ownerName, final long expiresAt) {
            this(id, name, key, amount, owner, ownerName, expiresAt, "", "");
        }

        /** Whether it was given a name. */
        public boolean named() {
            return !name.isBlank();
        }

        /** Whether it keeps a hot copy of its items in a machine's memory. */
        public boolean inMemory() {
            return !memoryOn.isBlank();
        }

        /** Whether its time has run out by {@code now}; never for one kept until let go. */
        public boolean ranOutAt(final long now) {
            return expiresAt != FOREVER && now >= expiresAt;
        }

        /** How many ticks it has left at {@code now}; {@link #FOREVER} for one kept until let go. */
        public long ticksLeft(final long now) {
            return expiresAt == FOREVER ? FOREVER : Math.max(1L, expiresAt - now);
        }

        HandLock withAmount(final long left) {
            return new HandLock(id, name, key, left, owner, ownerName, expiresAt, memoryOn, forNetwork);
        }
    }

    /**
     * A hold asked for.
     *
     * @param name      its name, empty for none
     * @param key       what to hold
     * @param demand    how much
     * @param allowed   the servers it may draw from, or null for any
     * @param owner     the player asking, or null for a job
     * @param ownerName who is asking, as the lock list shows them
     * @param expiresAt the world's tick it lets go on, or {@link #FOREVER}
     * @param memoryOn   the machine whose memory is to keep a hot copy, {@link #MAINFRAME} for the Mainframe's, empty
     *                   for none
     * @param forNetwork the federated network it is set aside for; empty for none
     */
    public record Request(String name, StorageKey key, long demand, @Nullable Set<NodeUuid> allowed,
                          @Nullable UUID owner, String ownerName, long expiresAt, String memoryOn,
                          String forNetwork) {

        /** One kept in no machine's memory and set aside for no network. */
        public Request(final String name, final StorageKey key, final long demand,
                       @Nullable final Set<NodeUuid> allowed, @Nullable final UUID owner, final String ownerName,
                       final long expiresAt) {
            this(name, key, demand, allowed, owner, ownerName, expiresAt, "", "");
        }

        /** An unnamed hold kept until let go, owned by nobody: the old way of holding an item. */
        public static Request unnamed(final StorageKey key, final long demand, @Nullable final Set<NodeUuid> allowed) {
            return new Request("", key, demand, allowed, null, "", FOREVER);
        }
    }

    /**
     * What taking a hold did.
     *
     * @param lock      the hold, or null when none was taken
     * @param perServer what it holds on each server
     * @param refusal   why none was taken, or {@link Refusal#NONE}
     */
    public record Taken(@Nullable HandLock lock, Map<NodeUuid, Long> perServer, Refusal refusal) {

        static Taken refused(final Refusal why) {
            return new Taken(null, Map.of(), why);
        }

        /** How much it holds in all; 0 when none was taken. */
        public long held() {
            return lock == null ? 0L : lock.amount();
        }
    }

    /**
     * A hold let go.
     *
     * @param lock      the hold, as it stood
     * @param perServer what it held on each server
     */
    public record Released(HandLock lock, Map<NodeUuid, Long> perServer) {
    }
}
