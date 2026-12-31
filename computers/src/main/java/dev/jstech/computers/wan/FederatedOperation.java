/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.block.DataLinkNames;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.crafting.PendingCraftOperation;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.operation.DataHandoff;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.InTransit;
import dev.jstech.computers.operation.NetworkInsertOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.index.ItemLocation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.OperationStatus;
import dev.jstech.core.text.GameText;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.LongConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * An Operation that crosses to a network this one is federated with (computers/docs/design/network.md): it runs on the
 * asking network's Mainframe, and the network it reaches runs its own half in its own storage under its own locks, each
 * side logging its own. A network that relays for it logs the crossing too.
 *
 * <ul>
 *   <li>Take: the far network takes the items from its storage onto the line, at most what the line holds, and this one
 *   takes them off at the line's speed into where they were asked to go.</li>
 *   <li>Send: the items go down the line at its speed and the far network puts them into its storage; what it has no
 *   room for comes back to whoever sent them.</li>
 *   <li>Craft: the far network makes them with its own storage, and they stay there.</li>
 * </ul>
 *
 * <p>The right the far network has to grant is apart from the way the items go: an order filled from the far
 * network's stock is a take under the right to fill its orders, what is made there for an order is a craft and then a
 * take under the right to craft for them, and what a network with no room keeps there is a send under the right to
 * keep its overflow, what does not fit coming back to the write that had no room.
 *
 * <p>Nothing it moves is ever dropped on the way. A send from storage takes out no more than the far network has room
 * for, and none when it has none; whatever comes back goes straight into the storage it came from, and what finds no
 * room there at once the Operation holds, putting it back as room appears, and is not over until it has.
 *
 * <p>While the far network's Mainframe is not loaded the Operation waits for it. When the way goes down it is
 * interrupted: what was on the line goes back where it came from, or is lost, by the rule for a network that splits,
 * when the server says so. Cancelling it cancels the far half, and what was on the line goes back the same way.
 */
public final class FederatedOperation implements INetworkOperation {

    private final UUID operationId = UUID.randomUUID();
    private final ServerLevel level;
    private final NetworkUuid home;
    private final NetworkUuid target;
    private final WanRight ask;
    private final Movement movement;
    private final StorageKey key;
    private final long requested;
    @Nullable
    private final IDataSink to;
    /* Where what was sent and did not go is given back, by how much. */
    private final LongConsumer back;
    /* A send of what this network keeps, which takes its items out of storage only as it starts across. */
    private final boolean fromStorage;
    private final String homeName;
    private final String targetName;
    private final List<NetworkUuid> relays;
    private final LineBuffer line = new LineBuffer();
    private OperationPriority priority = OperationPriority.DEFAULT;
    private OperationStatus status = OperationStatus.PENDING;
    private OperationFailure note = OperationFailure.NONE;
    @Nullable
    private INetworkOperation farHalf;
    private long moved;
    /*
     * What a send has in hand to cross: all it was asked for, from a player's hands or a write with no room; from
     * storage, what it found there as it started, and {@link #NOT_TAKEN} before.
     */
    private long sending;
    private long crossed;
    private int stalled;
    private boolean settled;
    /* Settled, whether the far network still puts away what was sent, this side having let go of it meanwhile. */
    private boolean farGoesOn;
    /* A craft there whose result comes over the line as it is made, rather than staying in the far storage. */
    private boolean bringsOver;
    /* What came back and found no room at once, by the network it goes back to, put back as room appears. */
    private final Map<NetworkUuid, Map<StorageKey, Long>> owed = new LinkedHashMap<>();
    /* The reason it settled with, shown again once nothing is held any more. */
    private OperationFailure settledNote = OperationFailure.NONE;
    /* The far servers a take is made from, or null for any. */
    @Nullable
    private Set<NodeUuid> fromThere;
    /* The hold on the far network its far half spends first, named by whoever asked; empty for none. */
    private String spendsThere = "";
    /* Who it is asked for by, as the log names them: the order it is a part of; empty for none. */
    private String by = "";
    /* The way it last had, whose ends are looked at when there is none, and how long it has been without one. */
    @Nullable
    private FederationPath lastPath;
    private int away;

    /** How many ticks of its speed a line holds: how long an item takes to cross. */
    public static final int TRANSIT_TICKS = 20;
    /** What the Operation is, in the Operations tab and the log. */
    public static final String KIND = OperationRecord.KIND_FEDERATED;
    /* Ticks with nothing delivered, the far half done, before what is left on the line goes back. */
    private static final int STALL_LIMIT = 40;
    /* How long it waits for a far end nobody is near, in ticks, before it gives everything back: a day. */
    private static final int LONGEST_AWAY = 24_000;
    /* Where nothing goes back to: what an Operation takes or has made sends nothing of its own. */
    private static final LongConsumer NOWHERE = left -> { };
    /* What a send from storage has in hand before it has started across: nothing taken out yet. */
    private static final long NOT_TAKEN = -1L;

    private FederatedOperation(final ServerLevel level, final FederationPath path, final WanRight ask,
                               final Movement movement, final StorageKey key, final long requested,
                               @Nullable final IDataSink to, final LongConsumer back, final boolean fromStorage) {
        this.level = level;
        this.home = path.networks().getFirst();
        this.target = path.target();
        this.ask = ask;
        this.movement = movement;
        this.key = Objects.requireNonNull(key, "key");
        this.requested = requested;
        this.to = to;
        this.back = back;
        this.fromStorage = fromStorage;
        this.sending = fromStorage ? NOT_TAKEN : requested;
        this.homeName = WanFederation.gatewayName(level, path.out().getFirst().gateway());
        this.targetName = WanFederation.farNetworkName(level, path);
        this.relays = path.relays();
    }

    /** Takes {@code amount} of {@code key} from the far end of {@code path} into {@code to}. */
    public static FederatedOperation take(final ServerLevel level, final FederationPath path, final StorageKey key,
                                          final long amount, final IDataSink to) {
        return new FederatedOperation(level, path, WanRight.TAKE, Movement.TAKE, key, amount, to, NOWHERE, false);
    }

    /** Sends {@code amount} of {@code key}, already taken from {@code sender}, to the far end of {@code path}. */
    public static FederatedOperation send(final ServerLevel level, final FederationPath path, final StorageKey key,
                                          final long amount, final Player sender) {
        return new FederatedOperation(level, path, WanRight.SEND, Movement.SEND, key, amount, null,
                left -> returnTo(sender, key, left), false);
    }

    /**
     * Sends {@code amount} of {@code key} this network keeps to the far end of {@code path}: it takes them out of
     * storage as it starts across, at most what is there and no craft holds, and what the far network has no room for
     * goes back into this network's storage.
     */
    public static FederatedOperation sendStored(final ServerLevel level, final FederationPath path,
                                                final StorageKey key, final long amount) {
        return new FederatedOperation(level, path, WanRight.SEND, Movement.SEND, key, amount, null, NOWHERE, true);
    }

    /** Has {@code amount} of {@code key} crafted at the far end of {@code path}, where it stays. */
    public static FederatedOperation craft(final ServerLevel level, final FederationPath path, final StorageKey key,
                                           final long amount) {
        return new FederatedOperation(level, path, WanRight.CRAFT, Movement.CRAFT, key, amount, null, NOWHERE,
                false);
    }

    /** Takes {@code amount} of {@code key} an order lacks from the far end's stock into {@code to}. */
    public static FederatedOperation fill(final ServerLevel level, final FederationPath path, final StorageKey key,
                                          final long amount, final IDataSink to) {
        return new FederatedOperation(level, path, WanRight.FILL, Movement.TAKE, key, amount, to, NOWHERE, false);
    }

    /**
     * Has the far end make {@code amount} of {@code key} an order lacks and none holds, and brings what it makes over
     * into {@code to} as it is made, never into the far network's storage, where its own orders took it first.
     */
    public static FederatedOperation craftFor(final ServerLevel level, final FederationPath path, final StorageKey key,
                                              final long amount, final IDataSink to) {
        return new FederatedOperation(level, path, WanRight.CRAFT_FOR, Movement.CRAFT, key, amount, to, NOWHERE,
                false);
    }

    /** Takes {@code amount} of {@code key} the far end made for an order into {@code to}. */
    public static FederatedOperation fetchMade(final ServerLevel level, final FederationPath path,
                                               final StorageKey key, final long amount, final IDataSink to) {
        return new FederatedOperation(level, path, WanRight.CRAFT_FOR, Movement.TAKE, key, amount, to, NOWHERE,
                false);
    }

    /**
     * Keeps on the far end {@code amount} of {@code key} this network has no room for; {@code back} hears how much the
     * far end had no room for either, which goes back to the write that could not put it away.
     */
    public static FederatedOperation store(final ServerLevel level, final FederationPath path, final StorageKey key,
                                           final long amount, final LongConsumer back) {
        return new FederatedOperation(level, path, WanRight.STORE, Movement.SEND, key, amount, null, back, false);
    }

    /**
     * Has its far half spend the hold called {@code lock} on the far network first, as a request that names a hold
     * spends it (computers/docs/design/operations.md, "Concurrency"); the same Operation, for chaining.
     */
    public FederatedOperation spendingThere(final String lock) {
        this.spendsThere = lock == null ? "" : lock;
        return this;
    }

    /** Has its far half take from the servers in {@code servers} only, or from any for none; the same Operation. */
    public FederatedOperation takingFrom(final Set<NodeUuid> servers) {
        this.fromThere = servers.isEmpty() ? null : Set.copyOf(servers);
        return this;
    }

    /** Names who it is asked for by, as the log says it: the order it is a part of; empty for nobody to name. */
    public FederatedOperation askedFor(final String by) {
        this.by = by;
        return this;
    }

    /** The network it reaches. */
    public NetworkUuid target() {
        return target;
    }

    /**
     * How many it has moved for good: those at the far end of a send, those here of a take. A send's is worked out as
     * it ends, and is final once it {@link #isOver}.
     */
    public long moved() {
        return moved;
    }

    /**
     * Whether nothing of it moves any more, so {@link #moved} is final. It may still hold what came back and found no
     * room, which keeps it from being {@link #isDone done}.
     */
    public boolean isOver() {
        return settled && !farGoesOn;
    }

    /**
     * How many a send has put in the far network's hands: what is there, and what the far network's write is still
     * putting away, which that network's own Mainframe saves. What a save written now counts as moved.
     */
    public long landed() {
        return movement != Movement.SEND || farHalf == null || isOver() ? moved : sending - notPutAway();
    }

    /** How many a send from storage asked for and has not taken out yet, as it has not started; none for any other. */
    public long notTaken() {
        return sending == NOT_TAKEN && !settled ? requested : 0L;
    }

    /** Where it has got to, as its record's reason says it. */
    public OperationFailure note() {
        return note;
    }

    /**
     * Whether it only follows work the far network does on its own queues and computers, a craft made there: it holds
     * none of this network's queues, and what it brings over as it is made crosses at the line's speed.
     */
    public boolean followsFarWork() {
        return movement == Movement.CRAFT;
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return KIND;
    }

    @Override
    public void tick(final long throughputBudget) {
        if (settled) {
            restore();
            return;
        }
        final FederationPath path = WanFederation.of(level).path(home, target, level.getGameTime()).orElse(null);
        if (path == null) {
            // With nobody near its far end the line stands as it stood, out of sight: that is no line down.
            if (outOfSight() && ++away < LONGEST_AWAY) {
                status = OperationStatus.WAITING;
                note = OperationFailure.of(WanTexts.NOT_LOADED, targetName);
            } else {
                lineDown();
            }
            return;
        }
        lastPath = path;
        away = 0;
        if (!path.allows(ask)) {
            // Refused part way: what it has in hand or on the line goes back before it settles.
            unwind();
            give(OperationStatus.FAILED, OperationFailure.of(WanTexts.NOT_ALLOWED, targetName,
                    GameText.resolve(WanTexts.rightName(ask))));
            return;
        }
        final MainframeBlockEntity far = DataWires.mainframeOf(level, target);
        if (far == null) {
            status = OperationStatus.WAITING;
            note = OperationFailure.of(WanTexts.NOT_LOADED, targetName);
            return;
        }
        final long speed = Math.max(0L, Math.min(path.speedAt(level.getGameTime()), throughputBudget));
        switch (movement) {
            case TAKE -> take(far, path, speed);
            case SEND -> send(far, path, speed);
            case CRAFT -> craft(far, path, speed);
        }
    }

    @Override
    public boolean isDone() {
        return settled && owed.isEmpty();
    }

    @Override
    public boolean isWaiting() {
        /*
         * A take with nothing on its line waits on the far network, whose own queues serve it: it holds none here
         * until there is something to bring in. Holding one, a fetch whose far end waited kept every queue of a small
         * Mainframe, and the takes the far network had asked of this one, which its far end waited on, never ran.
         */
        return status == OperationStatus.WAITING || movement == Movement.TAKE && !settled && line.count() == 0L;
    }

    @Override
    public void abandon() {
        letGo(OperationStatus.DISCARDED);
    }

    @Override
    public void cancel() {
        letGo(OperationStatus.DISCARDED);
    }

    /*
     * What is on its line, by the network it was taken from, what was sent and is not over yet, by this one, and what
     * found no room to go back to. Handed to the far network to put away, what was sent is in the hands of its write.
     */
    @Override
    public Map<NetworkUuid, Map<StorageKey, Long>> inHand() {
        final Map<NetworkUuid, Map<StorageKey, Long>> hand = new LinkedHashMap<>();
        owed.forEach((network, items) -> hand.put(network, new LinkedHashMap<>(items)));
        if (!settled) {
            onTheLine().forEach((what, amount) -> hand.computeIfAbsent(movement == Movement.SEND ? home : target,
                    any -> new LinkedHashMap<>()).merge(what, amount, Long::sum));
        }
        return hand;
    }

    /* A write already under way on the far network goes on there by itself; whatever else is under way stops. */
    @Override
    public Map<NetworkUuid, Map<StorageKey, Long>> handOver() {
        final Map<NetworkUuid, Map<StorageKey, Long>> hand = inHand();
        owed.clear();
        line.empty();
        if (!settled) {
            if (movement == Movement.SEND) {
                leaveFarWrite();
            } else {
                cancelFarHalf();
            }
            give(OperationStatus.DISCARDED, OperationFailure.of(WanTexts.CANCELLED_BOTH, targetName));
        }
        return hand;
    }

    @Override
    public Map<StorageKey, Long> lose() {
        // What it still holds, over and with no room for it to go back to, goes with the machine holding it.
        final Map<StorageKey, Long> lost = new LinkedHashMap<>(settled ? Map.of() : onTheLine());
        owed.values().forEach(held -> held.forEach((what, amount) -> lost.merge(what, amount, Long::sum)));
        owed.clear();
        if (settled) {
            return lost;
        }
        line.empty();
        crossed = 0L;
        if (movement == Movement.SEND) {
            // What crossed already is the far network's to put away: it does not go down with this one.
            leaveFarWrite();
        } else {
            cancelFarHalf();
        }
        give(OperationStatus.FAILED, OperationFailure.of(WanTexts.LINE_FELL, String.valueOf(total(lost))));
        return lost;
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = priority;
    }

    @Override
    public String askedBy() {
        return by;
    }

    @Override
    public OperationRecord toRecord() {
        // What it does for an order or for room is named so; what a player asked for, by the way the items go.
        final byte type = ask == WanRight.STORE ? OperationRecord.TYPE_STORE
                : movement == Movement.TAKE && ask != WanRight.TAKE ? OperationRecord.TYPE_FETCH
                : switch (movement) {
                    case SEND -> OperationRecord.TYPE_SEND;
                    case CRAFT -> OperationRecord.TYPE_CRAFT;
                    case TAKE -> OperationRecord.TYPE_RECEIVE;
                };
        return new OperationRecord(operationId, type, key, requested, moved, (byte) status.id(), priority,
                List.of(), List.of(), 0L, 0L, note, KIND, targetName, "");
    }

    @Override
    public OperationRecord liveRecord() {
        return toRecord();
    }

    /*
     * The lock of this key the far network set aside for this one, by the name its players know this network by, or
     * its short id; empty for none.
     */
    private String setAsideForHome(final MainframeBlockEntity far) {
        final String byName = far.networkIndex().handLocks().setAsideFor(FederatedSends.nameOf(level, home), key);
        return byName.isEmpty() ? far.networkIndex().handLocks().setAsideFor(ShortId.of(home.asString()), key)
                : byName;
    }

    /* Take: the far half onto the line, this side off it at the line's speed. */
    private void take(final MainframeBlockEntity far, final FederationPath path, final long speed) {
        line.holdAtMost(path.speed() * TRANSIT_TICKS);
        if (farHalf == null) {
            // With no lock named, what the far network set aside for this one is taken first (a LOCK FOR NETWORK).
            final String spends = spendsThere.isEmpty() ? setAsideForHome(far) : spendsThere;
            farHalf = spends.isEmpty() ? far.networkOperations().pull(key, requested, line, WanTexts.from(homeName),
                    fromThere) : far.networkIndex().handLocks().spending(spends, () -> far.networkOperations().pull(
                    key, requested, line, WanTexts.from(homeName), fromThere));
            if (farHalf == null) {
                give(OperationStatus.FAILED, OperationFailure.of(WanTexts.FAR_REFUSED, targetName));
                return;
            }
        }
        final long delivered = to == null ? 0L : line.deliver(to, speed);
        moved += delivered;
        status = OperationStatus.PROCESSING;
        note = crossing(path, moved);
        if (moved >= requested) {
            give(OperationStatus.COMPLETED, OperationFailure.of(WanTexts.ALL_HERE, String.valueOf(moved)));
            return;
        }
        stalled = farHalf.isDone() && delivered == 0L ? stalled + 1 : 0;
        if (farHalf.isDone() && (line.count() == 0L || stalled >= STALL_LIMIT)) {
            giveBack(line.empty());
            give(moved > 0L ? OperationStatus.COMPLETED_PARTIAL : OperationStatus.FAILED,
                    OperationFailure.of(WanTexts.SOME_HERE, String.valueOf(moved), String.valueOf(requested)));
        }
    }

    /* Send: the items cross at the line's speed, and the far network puts them away once they are all over. */
    private void send(final MainframeBlockEntity far, final FederationPath path, final long speed) {
        if (farHalf == null) {
            if (sending == NOT_TAKEN) {
                // Taken out only as far as the far network has room: nothing leaves for a network with none.
                final long room = roomFor(level, far, key);
                if (room <= 0L) {
                    give(OperationStatus.FAILED, OperationFailure.of(WanTexts.NO_ROOM_THERE, targetName,
                            key.displayName().getString()));
                    return;
                }
                sending = takeStored(Math.min(requested, room));
                if (sending == 0L) {
                    give(OperationStatus.FAILED, OperationFailure.of(WanTexts.NONE_KEPT,
                            key.displayName().getString()));
                    return;
                }
            }
            crossed = Math.min(sending, crossed + speed);
            status = OperationStatus.PROCESSING;
            note = crossing(path, crossed);
            if (crossed < sending) {
                return;
            }
            // Put away there and nowhere further: two networks with no room never hand the same items on and on.
            farHalf = far.networkOperations().pushHere(key, sending, WanTexts.from(homeName));
            if (farHalf == null) {
                giveBackHere(sending);
                give(OperationStatus.FAILED, OperationFailure.of(WanTexts.FAR_REFUSED, targetName));
            }
            return;
        }
        if (!farHalf.isDone()) {
            return;
        }
        final long leftover = notPutAway();
        moved = sending - leftover;
        giveBackHere(leftover);
        give(leftover == 0L && sending >= requested ? OperationStatus.COMPLETED
                        : moved > 0L ? OperationStatus.COMPLETED_PARTIAL : OperationStatus.FAILED,
                OperationFailure.of(WanTexts.TOOK, targetName, String.valueOf(moved), String.valueOf(requested)));
    }

    /*
     * A send from storage takes its items out as it starts across: at most what it was asked for, and never what a
     * craft holds reserved. Asked to send what is no longer there, it sends what is.
     */
    private long takeStored(final long most) {
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, home);
        final IDataSink taken = (what, amount, simulate) -> amount;
        return mainframe == null ? 0L
                : NetworkStorage.of(level, home).selectUnreserved(key, most, taken, mainframe.networkIndex());
    }

    /**
     * How many of {@code key} the network {@code far} runs has room for now, the room its writes under way hold
     * already left out.
     */
    public static long roomFor(final ServerLevel level, final MainframeBlockEntity far, final StorageKey key) {
        long room = 0L;
        final ServerLevel there = far.getLevel() instanceof ServerLevel theirs ? theirs : level;
        for (final ItemLocation free : far.networkIndex().roomFor(there, far.networkUuid(), key, Integer.MAX_VALUE)) {
            room += free.quantity();
        }
        return room;
    }

    /*
     * Craft: the far network makes them its own way; this side follows it to the end. Made for an order here, what it
     * makes goes onto the line as it is made and crosses at the line's speed, the line holding all of it meanwhile.
     */
    private void craft(final MainframeBlockEntity far, final FederationPath path, final long speed) {
        if (farHalf == null) {
            farHalf = far.networkOperations().craft(CraftRequest.of(key, requested, true, WanTexts.from(homeName),
                    null));
            if (farHalf == null) {
                // A far network whose engine runs refuses a craft only when nothing there makes the thing asked for.
                give(OperationStatus.FAILED, far.networkOperations().engine() == null
                        ? OperationFailure.of(WanTexts.FAR_REFUSED, targetName)
                        : OperationFailure.of(WanTexts.FAR_MAKES_NONE, targetName, key.displayName().getString()));
                return;
            }
            if (to != null) {
                line.holdAtMost(Long.MAX_VALUE);
                bringsOver = farHalf.deliverResultTo(line);
            }
        }
        followHandOver();
        status = OperationStatus.PROCESSING;
        note = path.hops() > 1 ? through(path) : OperationFailure.of(WanTexts.CRAFTING_THERE, targetName);
        final long delivered = bringsOver ? line.deliver(to, speed) : 0L;
        moved += delivered;
        // What this side has no room for goes back to the far network's storage, as a take's does.
        stalled = bringsOver && farHalf.isDone() && delivered == 0L ? stalled + 1 : 0;
        if (stalled >= STALL_LIMIT) {
            giveBack(line.empty());
        }
        if (farHalf.isDone() && line.count() == 0L) {
            final OperationRecord there = farHalf.toRecord();
            if (!bringsOver) {
                moved = there.moved();
            }
            final OperationStatus ended = !bringsOver
                    ? OperationStatus.of(there.status()).orElse(OperationStatus.FAILED)
                    : moved >= requested ? OperationStatus.COMPLETED
                    : moved > 0L ? OperationStatus.COMPLETED_PARTIAL : OperationStatus.FAILED;
            /*
             * Short of what was asked, it ends with the far network's own reason, what it lacked or could not make:
             * "crafted there: 0" told whoever asked nothing of why.
             */
            give(ended, ended != OperationStatus.COMPLETED && there.cause().isPresent() ? there.cause()
                    : OperationFailure.of(WanTexts.CRAFTED_THERE, targetName, String.valueOf(there.moved())));
        }
    }

    /** How much of what was made there it brought over: none when it was left in the far network's storage. */
    public long broughtOver() {
        return bringsOver ? moved : 0L;
    }

    /** How much the far network made of what it was asked to: brought over, or left in its storage. */
    public long madeThere() {
        final INetworkOperation there = PendingCraftOperation.following(farHalf);
        return there == null ? 0L : there.toRecord().moved();
    }

    /*
     * The way is down, and the Operation with it: what was on the line is lost when the server says a network that
     * splits loses it, else it goes back where it came from.
     */
    private void lineDown() {
        final Map<StorageKey, Long> onIt = onTheWire();
        if (!onIt.isEmpty() && ComputersServerConfig.loseOnNetworkSplit()) {
            line.empty();
            cancelFarHalf();
            if (movement == Movement.SEND) {
                // What had not started across is here still, and what is lost is only what was between the two.
                giveBackHere(sending - total(onIt));
            }
            crossed = 0L;
            sending = 0L;
            final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, home);
            if (mainframe != null) {
                mainframe.lostInSplit(level, onIt);
            }
            give(OperationStatus.FAILED, OperationFailure.of(WanTexts.LINE_FELL, String.valueOf(total(onIt))));
            return;
        }
        unwind();
        give(OperationStatus.FAILED, OperationFailure.of(WanTexts.LINE_DOWN, targetName));
    }

    /* Cancelled or let go of: the far half is cancelled and what was on its way goes back where it came from. */
    private void letGo(final OperationStatus ending) {
        if (settled) {
            return;
        }
        unwind();
        give(ending, OperationFailure.of(WanTexts.CANCELLED_BOTH, targetName));
    }

    /* Stops the far half and gives what was on its way back: to the far network when taken, here when sent. */
    private void unwind() {
        cancelFarHalf();
        if (movement == Movement.TAKE || movement == Movement.CRAFT) {
            // Held for the far network until its storage can be reached, when nobody is near it now.
            giveBack(line.empty());
        } else if (movement == Movement.SEND) {
            // Not over yet, all of it; part way into the far network's storage, what it had not put away.
            final long left = farHalf == null ? Math.max(0L, sending) : notPutAway();
            // What it had put away stays there, and counts as sent: whoever asked sends the rest alone.
            moved = farHalf == null ? 0L : sending - left;
            giveBackHere(left);
        }
    }

    /* What the far network's write, over, found no room for; none while it still writes, or before it began. */
    private long notPutAway() {
        return farHalf instanceof NetworkInsertOperation insert && insert.isDone() ? insert.leftover() : 0L;
    }

    /*
     * Lets the far network's write of what was sent go on there by itself, this side being gone before it is over: what
     * it puts away counts as moved, and what finds no room there goes back to this network once that is known.
     */
    private void leaveFarWrite() {
        if (!(farHalf instanceof NetworkInsertOperation insert)) {
            return;
        }
        if (insert.isDone()) {
            moved = sending - insert.leftover();
            return;
        }
        farGoesOn = true;
        insert.onSettle(() -> {
            farGoesOn = false;
            moved = sending - insert.leftover();
            InTransit.giveBack(level, home, key, insert.leftover());
        });
    }

    /*
     * A far craft still being planned is a stand-in that steps aside a few ticks in, once its plan lands and the craft
     * it became takes over: from then on that craft is the far half, waited on to its end and cancelled with this one.
     * Followed past the stand-in, a craft there read as done having made nothing, and an order asked again and again.
     */
    private void followHandOver() {
        farHalf = PendingCraftOperation.following(farHalf);
    }

    private void cancelFarHalf() {
        followHandOver();
        if (farHalf == null || farHalf.isDone()) {
            return;
        }
        final MainframeBlockEntity far = DataWires.mainframeOf(level, target);
        if (far == null || !far.cancelOperation(farHalf.operationId())) {
            farHalf.cancel();
        }
    }

    /* Settles it, and has every network that relayed it log the crossing too. */
    private void give(final OperationStatus ending, final OperationFailure why) {
        status = ending;
        note = why;
        settledNote = why;
        settled = true;
        // Over, its line takes nothing more: what its far half still hands it stays in the far network's storage.
        line.holdAtMost(0L);
        for (final NetworkUuid relay : relays) {
            final MainframeBlockEntity between = DataWires.mainframeOf(level, relay);
            if (between != null) {
                between.recordRelayed(new OperationRecord(operationId, toRecord().type(), key, requested, moved,
                        (byte) status.id(), priority, List.of(), List.of(), 0L, 0L,
                        OperationFailure.of(WanTexts.RELAYED, homeName, targetName), KIND, targetName, ""));
            }
        }
    }

    /* Where a crossing has got to: on its line, or through the networks that relay it. */
    private OperationFailure crossing(final FederationPath path, final long here) {
        if (path.hops() > 1) {
            return through(path);
        }
        final String line = GameText.resolve(DataLinkNames.of(path.out().getFirst().line()));
        return OperationFailure.of(WanTexts.IN_TRANSIT, line, String.valueOf(here), String.valueOf(requested));
    }

    private OperationFailure through(final FederationPath path) {
        final List<String> names = new ArrayList<>();
        for (int hop = 0; hop < path.hops() - 1; hop++) {
            names.add(WanFederation.farGatewayName(level, path.out().get(hop)));
        }
        return OperationFailure.of(WanTexts.THROUGH, String.join(", ", names), String.valueOf(path.hops()));
    }

    /*
     * What is on its way and not yet where it goes: what the line holds, or what was sent and the far network has not
     * been handed yet, or had no room for and this side has not taken back yet.
     */
    private Map<StorageKey, Long> onTheLine() {
        if (movement == Movement.TAKE || movement == Movement.CRAFT) {
            return line.held();
        }
        final long here = farHalf == null ? sending : notPutAway();
        return here > 0L ? Map.of(key, here) : Map.of();
    }

    /*
     * What the line falling catches between the two networks: all a take's line holds, and of a send what is crossing,
     * a line's length of it at most, never what has not left here.
     */
    private Map<StorageKey, Long> onTheWire() {
        if (movement != Movement.SEND) {
            return line.held();
        }
        final long speed = lastPath == null ? 0L : lastPath.speed();
        final long wire = farHalf != null ? 0L : Math.min(Math.max(0L, crossed), speed * TRANSIT_TICKS);
        return wire > 0L ? Map.of(key, wire) : Map.of();
    }

    /* Whether an end of the way it last had, or the far Mainframe itself, stands where nothing is loaded now. */
    private boolean outOfSight() {
        if (lastPath == null) {
            return false;
        }
        return DataWires.mainframeOf(level, target) == null || lastPath.out().stream().anyMatch(edge ->
                !edge.byTelephone() && !DataWires.homeOf(level, edge.to()).isLoaded(BlockPos.of(edge.farGateway())));
    }

    private void giveBack(final Map<StorageKey, Long> items) {
        items.forEach((what, amount) -> owe(target, what, amount));
        restore();
    }

    /* What was sent and did not go, back where it came from: this network's storage, or whoever sent it. */
    private void giveBackHere(final long amount) {
        if (amount <= 0L) {
            return;
        }
        if (!fromStorage) {
            back.accept(amount);
            return;
        }
        owe(home, key, amount);
        restore();
    }

    private void owe(final NetworkUuid network, final StorageKey what, final long amount) {
        if (amount > 0L) {
            owed.computeIfAbsent(network, n -> new LinkedHashMap<>()).merge(what, amount, Long::sum);
        }
    }

    /*
     * Puts back what it holds, straight into the storage of the network each lot came from, as much as finds room;
     * what does not it keeps holding, and says so, until it does.
     */
    private void restore() {
        long holding = 0L;
        for (final var network = owed.entrySet().iterator(); network.hasNext(); ) {
            final Map.Entry<NetworkUuid, Map<StorageKey, Long>> lots = network.next();
            final NetworkStorage storage = NetworkStorage.of(level, lots.getKey());
            for (final var lot = lots.getValue().entrySet().iterator(); lot.hasNext(); ) {
                final Map.Entry<StorageKey, Long> held = lot.next();
                final long left = held.getValue() - storage.insert(held.getKey(), held.getValue());
                if (left <= 0L) {
                    lot.remove();
                } else {
                    held.setValue(left);
                    holding += left;
                }
            }
            if (lots.getValue().isEmpty()) {
                network.remove();
            }
        }
        if (settled) {
            note = holding > 0L ? OperationFailure.of(WanTexts.HOLDING, String.valueOf(holding)) : settledNote;
        }
    }

    /* What a player sent and the far network did not take, back in the player's hands. */
    private static void returnTo(final Player sender, final StorageKey key, final long amount) {
        long left = amount;
        while (left > 0L) {
            final int count = (int) Math.min(left, key.prototype().getMaxStackSize());
            DataHandoff.returnToPlayer(sender, key.stack(count));
            left -= count;
        }
    }

    /* How the items go: from the far network to here, from here to it, or made there and kept there. */
    private enum Movement {
        TAKE,
        SEND,
        CRAFT
    }

    private static long total(final Map<StorageKey, Long> items) {
        long sum = 0L;
        for (final long amount : items.values()) {
            sum += amount;
        }
        return sum;
    }
}
