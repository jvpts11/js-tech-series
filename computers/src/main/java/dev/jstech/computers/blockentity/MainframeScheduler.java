/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.advancement.OperationMilestones;
import dev.jstech.computers.crafting.CraftingDispatch;
import dev.jstech.computers.crafting.NetworkCraftOperation;
import dev.jstech.computers.crafting.NetworkMultiStageOperation;
import dev.jstech.computers.crafting.NetworkProcessingOperation;
import dev.jstech.computers.operation.DeadlockWatch;
import dev.jstech.computers.operation.IMachineWork;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.MemberOperation;
import dev.jstech.computers.operation.NetworkStatistics;
import dev.jstech.computers.operation.OperationStatements;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.quantum.QuantumSchedule;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.core.JsCore;
import dev.jstech.core.event.IOperationLifecycleEvent;
import dev.jstech.core.jstechseries.operation.OperationBalance;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.exec.QueueArbiter;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What the Mainframe is running, and which of it gets to run this tick.
 *
 * <p>Every Operation the network is carrying out lives here from the moment it is taken on to the moment it
 * settles. Each tick this hands out the queue slots the hardware has, feeds the ones that got a slot, ages
 * the ones that did not so a long queue of urgent work can delay a patient request but never starve it, and
 * writes down what settled. The rule the whole thing turns on is that the slots are decided afresh every
 * tick: a request that arrives urgent takes a slot on the next tick rather than waiting for whatever is
 * streaming to finish.
 *
 * <p>It counts the ticks each Operation spent waiting and running, which is what a terminal reads as how long
 * something took, and it tells the rest of the series what became of each one.
 *
 * <p>This is the Mainframe's, and only the Mainframe's: it reads the machine's pooled capacity, its buffer and
 * its queue count from it, and hands finished Operations back to it for the log. It is a piece of that machine
 * rather than a thing of its own, which is why it takes the machine rather than a set of numbers.
 */
@TextHolder
final class MainframeScheduler {

    /** The two things counted per Operation: the ticks it waited, and the ticks it actually ran. */
    private static final int WAITED = 0;
    private static final int RAN = 1;

    /** Where an Operation's saved state keeps who asked for it. */
    private static final String REQUESTED_BY = "RequestedBy";
    private static final String STATEMENT = "Statement";

    /** An Operation settled short: it delivered part of what was requested. */
    private static final TextKey SETTLED_PARTIAL = TextKey.of("jsc.operation.failure.settled_partial",
            "delivered %s of %s");
    /** An Operation settled after waiting out its timeout on a resource somebody else was holding. */
    private static final TextKey SETTLED_RESOURCE_LOCKED = TextKey.of("jsc.operation.failure.settled_resource_locked",
            "timed out waiting on a locked resource");
    /** An Operation settled with none of the above, and said nothing more about why. */
    private static final TextKey SETTLED_FAILED = TextKey.of("jsc.operation.failure.settled_failed", "failed");

    private final MainframeBlockEntity mainframe;

    /** What the network is carrying out right now, in the order it was taken on. */
    private final List<INetworkOperation> inFlight = new ArrayList<>();

    /** The same by its id: a composed Operation looks each of its steps up every tick. */
    private final Map<UUID, INetworkOperation> byId = new HashMap<>();

    /** Work an Operation's settle asked for that has to wait a tick, until the index has caught up. */
    private final List<Runnable> deferredWork = new ArrayList<>();

    /**
     * Ticks a ready Operation has spent without a queue slot, per Operation. Every aging period of deferral
     * lifts its effective priority one level, so a long queue of higher-priority work delays a low-priority
     * request but can never starve it outright. The count only grows while the Operation is passed over and is
     * dropped when it settles, so a starved Operation that finally wins a slot keeps it instead of falling
     * straight back behind the newcomers.
     */
    private final Map<INetworkOperation, Integer> deferredTicks = new IdentityHashMap<>();

    /** Per in-flight Operation: ticks spent waiting (queued or on a lock) and ticks spent running. */
    private final Map<INetworkOperation, int[]> timing = new IdentityHashMap<>();

    /*
     * Who asked for each Operation, when somebody was acting as it was taken on; the advancements credit them. It
     * goes into the Operation's saved state (stampAsker), and a resume takes the Operation on in their name again.
     */
    private final Map<INetworkOperation, UUID> askedBy = new IdentityHashMap<>();

    /* The statement each Operation came from, when one was typed; it goes into the Operations log with it. */
    private final Map<INetworkOperation, String> statementOf = new IdentityHashMap<>();

    /** The last hour of settled Operations by type, and the day's peak concurrency; RAM only. */
    private final NetworkStatistics statistics = new NetworkStatistics();

    /** Gives the processing jobs their Crafting Interfaces and credits what their machines give back. */
    private final CraftingDispatch crafting = new CraftingDispatch();

    /** The order a quantum computer of the network chose for the Operations waiting for a queue, when it did. */
    private final QuantumSchedule quantumOrder;

    /** The Operations the last tick granted a queue slot to; the views report the rest as PENDING. */
    private Set<INetworkOperation> lastGranted = Set.of();

    /** The same by their ids, the one on the fastest queue first. */
    private List<UUID> lastInOrder = List.of();

    /** How many have finished here since the world was made, which the save carries. */
    private long completedTotal;

    MainframeScheduler(final MainframeBlockEntity mainframe) {
        this.mainframe = mainframe;
        this.quantumOrder = new QuantumSchedule(mainframe);
    }

    /**
     * Takes an Operation on and announces it on the series' event bus.
     *
     * <p>Every submission and every resume goes through here, so the bus sees each Operation exactly once.
     */
    void track(final INetworkOperation operation) {
        inFlight.add(operation);
        final INetworkOperation before = byId.put(operation.operationId(), operation);
        Acting.current().ifPresent(player -> askedBy.put(operation, player));
        final String statement = OperationStatements.current();
        if (statement != null) {
            statementOf.put(operation, statement);
        }
        if (before != null && before != operation) {
            /*
             * It goes on under the id of one already here, as a craft does once its plan is made: the same Operation
             * to whoever asked, so it keeps who asked, the statement and the time counted, and is announced once.
             */
            final UUID asker = askedBy.get(before);
            if (asker != null) {
                askedBy.putIfAbsent(operation, asker);
            }
            final String asked = statementOf.get(before);
            if (asked != null) {
                statementOf.putIfAbsent(operation, asked);
            }
            final int[] counted = timing.get(before);
            if (counted != null) {
                timing.put(operation, counted.clone());
            }
            return;
        }
        post(net -> new IOperationLifecycleEvent.Created(
                net, operation.operationId(), operation.typeId()));
    }

    /** Who asked for the Operation with that id, when it is in flight and somebody did. */
    Optional<UUID> askedBy(final UUID operationId) {
        return Optional.ofNullable(find(operationId)).map(askedBy::get);
    }

    /**
     * Writes who asked for an Operation into the state it is saved as, so that when it resumes after a reload it is
     * taken on in their name again, see {@link #askerIn}.
     */
    void stampAsker(final INetworkOperation operation, final CompoundTag state) {
        final UUID asker = askedBy.get(operation);
        if (asker != null) {
            state.putUUID(REQUESTED_BY, asker);
        }
        final String statement = statementOf.get(operation);
        if (statement != null) {
            state.putString(STATEMENT, statement);
        }
    }

    /** The statement the Operation saved as {@code state} came from, or null when none was typed. */
    @Nullable
    static String statementIn(final CompoundTag state) {
        return state.contains(STATEMENT) ? state.getString(STATEMENT) : null;
    }

    /** Who asked for the Operation saved as {@code state}, or null when nobody did. */
    @Nullable
    static UUID askerIn(final CompoundTag state) {
        return state.hasUUID(REQUESTED_BY) ? state.getUUID(REQUESTED_BY) : null;
    }

    /** Runs {@code work} on the next tick, after the storage index has caught up with this one. */
    void runNextTick(final Runnable work) {
        deferredWork.add(work);
    }

    /** The rolling statistics of this Mainframe's Operations, over the last game hour, day and 7 days. */
    NetworkStatistics statistics() {
        return statistics;
    }

    /** How many Operations this Mainframe has finished, over its whole life. */
    long completedTotal() {
        return completedTotal;
    }

    /** Sets the lifetime tally, which is what reading a save back does. */
    void completedTotal(final long total) {
        this.completedTotal = total;
    }

    /** The Operations the queues run now, the one on the fastest queue first; empty while nothing runs. */
    List<UUID> onQueues() {
        return inFlight.isEmpty() ? List.of() : lastInOrder;
    }

    /** The Operations in flight right now, for views that need the live objects rather than the log. */
    List<INetworkOperation> live() {
        return List.copyOf(inFlight);
    }

    /** How many are in flight, which is what the concurrency reading and the resume counting want. */
    int liveCount() {
        return inFlight.size();
    }

    /** The one taken on at that position, for code that has to reach the ones it just submitted. */
    INetworkOperation liveAt(final int index) {
        return inFlight.get(index);
    }

    boolean hasActive() {
        return !inFlight.isEmpty();
    }

    /**
     * How many are waiting rather than moving: blocked on somebody else's hold, or past the last queue slot.
     *
     * <p>A machine stage is neither: it runs under its Crafting Computer's threads and never takes a queue
     * slot at all, so it is left out of both this and the running count.
     */
    int queuedCount(final int slots) {
        int used = 0;
        int queued = 0;
        for (final INetworkOperation operation : inFlight) {
            if (operation.isDone()) {
                continue;
            }
            if (operation.isWaiting()) {
                queued++; // blocked on another Operation's hold, not streaming
            } else if (!occupiesQueue(operation)) {
                continue;
            } else if (used < slots) {
                used++;
            } else {
                queued++;
            }
        }
        return queued;
    }

    /** How many are moving right now, which is at most the number of queue slots there are. */
    int runningCount(final int slots) {
        int used = 0;
        for (final INetworkOperation operation : inFlight) {
            if (!operation.isDone() && !operation.isWaiting() && !operation.paused() && occupiesQueue(operation)
                    && used < slots) {
                used++;
            }
        }
        return used;
    }

    /** Whether any Operation of a kind is in flight, asked with a test rather than by handing the list out. */
    boolean anyLive(final Predicate<INetworkOperation> test) {
        for (final INetworkOperation operation : inFlight) {
            if (test.test(operation)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether craft work other than {@code besides} is moving now: a machine at work on a step, a craft past its wait,
     * or something made or fetched on a federated network for one.
     */
    boolean craftingAtWork(final INetworkOperation besides) {
        return anyLive(operation -> operation != besides && !operation.isDone()
                && (operation instanceof NetworkProcessingOperation step && step.atWork()
                || operation instanceof NetworkCraftOperation craft && craft.atWork()
                || operation instanceof FederatedOperation));
    }

    /** The in-flight Operation with this id, or null when it has settled or never existed. */
    @Nullable
    INetworkOperation find(final UUID id) {
        return byId.get(id);
    }

    /**
     * Changes the scheduling level of an in-flight Operation; the next tick re-grants the queue slots with the
     * new level. Returns false when no Operation with that id is in flight any more.
     */
    boolean setPriority(final UUID id, final OperationPriority priority) {
        final INetworkOperation operation = find(id);
        if (operation == null || operation.isDone()) {
            return false;
        }
        operation.setPriority(priority);
        mainframe.setChanged();
        return true;
    }

    /**
     * What every in-flight Operation looks like right now, as the views read it: one row an order. A craft's machine
     * steps are its own stages, shown in its detail, and stood in the list each as a CRAFT of its own.
     */
    List<OperationRecord> liveRecords() {
        return liveRecords(false);
    }

    /**
     * What every in-flight Operation looks like right now, a craft's machine steps among them: the engine as whoever
     * inspects it sees it, each share of a step on its own machine.
     */
    List<OperationRecord> inFlightRecords() {
        return liveRecords(true);
    }

    private List<OperationRecord> liveRecords(final boolean withSteps) {
        final List<OperationRecord> out = new ArrayList<>(inFlight.size());
        for (final INetworkOperation operation : inFlight) {
            if (!withSteps && operation instanceof NetworkProcessingOperation step && step.isNested()) {
                continue;
            }
            // One that stepped aside for the Operation it became is listed as that one, not twice.
            if (operation.isDone() && operation.silent()) {
                continue;
            }
            final int[] counted = timingOf(operation);
            OperationRecord record = operation.liveRecord().withTiming(counted[WAITED], counted[RAN]);
            final String statement = statementOf.get(operation);
            if (statement != null) {
                record = record.withQuery(statement);
            }
            /*
             * A ready Operation the last tick did not grant a slot to is queued: the scheduler decides, the
             * view only reports it. A machine stage keeps its live status (PROCESSING while it runs): it is
             * gated by its Crafting Computer's threads, not a Mainframe queue, so it is never forced to PENDING.
             */
            if (!operation.isDone() && !operation.isWaiting() && !operation.paused() && occupiesQueue(operation)
                    && !lastGranted.contains(operation)) {
                record = record.withStatus(OperationRecord.STATUS_PENDING);
            }
            out.add(record);
        }
        return out;
    }

    /**
     * Drops everything in flight, which is what a Mainframe losing power or its network does.
     *
     * <p>Each one is told to give back what it was holding first; the Operations that keep a record of
     * themselves are settled by the caller before this, so nothing is lost by the forgetting.
     */
    void abandonAll() {
        for (final INetworkOperation operation : inFlight) {
            operation.abandon();
        }
        clear();
    }

    /**
     * The log's row of an Operation given up on before it settled, for the caller that settles one outside the tick:
     * how long it had waited and run, who asked for it and the statement it came from, as one that settled keeps.
     */
    OperationRecord discarded(final INetworkOperation operation) {
        final int[] counted = timingOf(operation);
        final OperationRecord made = operation.toRecord().withTiming(counted[WAITED], counted[RAN])
                .withBy(operation.askedBy()).withStatus(OperationRecord.STATUS_DISCARDED);
        final String statement = statementOf.get(operation);
        return statement == null ? made : made.withQuery(statement);
    }

    /** Says an Operation was given up on, for the caller that settled one outside the tick. */
    void postDiscarded(final INetworkOperation operation) {
        post(net -> new IOperationLifecycleEvent.Discarded(
                net, operation.operationId(), operation.typeId()));
    }

    /** Forgets everything without telling any of them, for the caller that has already dealt with them. */
    void clear() {
        inFlight.clear();
        byId.clear();
        timing.clear();
        deferredTicks.clear();
        askedBy.clear();
        statementOf.clear();
        lastGranted = Set.of();
    }

    /**
     * One tick of the whole thing: the deferred work, the slots, the feeding, and what settled.
     */
    void tick() {
        if (!deferredWork.isEmpty()) {
            final List<Runnable> work = new ArrayList<>(deferredWork);
            deferredWork.clear();
            work.forEach(Runnable::run);
        }
        if (inFlight.isEmpty()) {
            mainframe.queuesWorked(0.0);
            lastGranted = Set.of();
            deferredTicks.clear();
            timing.clear();
            /*
             * What a settled job is still owed keeps coming out of its machine after the last job has gone. Not while
             * saved jobs wait to resume, though: their buses must keep what they saw when those jobs began.
             */
            if (!mainframe.resumesOperations() && crafting.wantsIdleTick(mainframe.gameTime())) {
                dispatchCrafting();
            }
            return;
        }
        // Progress lives in the Operations themselves and is saved with the block entity.
        mainframe.markDirtyOnly();
        // Operations waiting on one another are found and one gives way, rather than all waiting out the server's time.
        if (mainframe.gameTime() % DeadlockWatch.LOOK_EVERY == 0L) {
            final List<INetworkOperation> gave = DeadlockWatch.check(mainframe.networkIndex(), List.copyOf(inFlight));
            if (gave.size() > 1) {
                mainframe.logDeadlock(gave.get(0), gave.get(1));
            }
        }
        /*
         * A queue processes at most the RAM buffer per tick: a buffer smaller than the CPU leaves the CPU idle
         * waiting on RAM, so the effective rate is the lesser of the two. Subframes pool their share of
         * capacity and their GPUs' queues into the Mainframe that orchestrates them.
         */
        /*
         * With part of the index on disk for want of memory, every look-up of the rest waits on the disk: the pace
         * falls toward the disk's, and nothing stops.
         */
        final long hardware = Math.min(mainframe.pooledCapacity(), mainframe.ramBuffer());
        final long effectiveCapacity = hardware <= 0L ? hardware
                : Math.max(1L, (long) Math.floor(hardware * mainframe.indexMemory().pace()));
        final int slots = Math.max(1, mainframe.pooledQueues());
        /*
         * The crafting networks are looked at for the machine steps running, and otherwise only as when nothing runs:
         * a SELECT or a move in flight gives them nothing to do.
         */
        if (runsMachineSteps()
                || !mainframe.resumesOperations() && crafting.wantsIdleTick(mainframe.gameTime())) {
            dispatchCrafting();
        }
        feed(effectiveCapacity, slots);
        settle();
    }

    /*
     * Gives every Operation its tick, at the speed of the queue it runs on. A job on a machine goes at what its
     * Crafting Computer does for it, which it asks that computer itself: the card governs how fast any craft runs, on
     * a bench or a machine, and the computer shares its speed among all it works for.
     */
    private void feed(final long effectiveCapacity, final int slots) {
        /*
         * Iterate a snapshot: a multi-stage operation submits its sub-stage into the list mid-tick, which
         * would otherwise be a concurrent modification. The new stage simply ticks next tick.
         */
        final List<INetworkOperation> snapshot = new ArrayList<>(inFlight);
        /*
         * The queue slots go to the ready Operations by effective priority (level plus aging), submission
         * order inside a level. Re-deciding every tick means a higher-priority request takes over a slot the
         * next tick instead of waiting for whatever was streaming to finish.
         */
        final List<QueueArbiter.Candidate<INetworkOperation>> ready = new ArrayList<>();
        for (final INetworkOperation operation : snapshot) {
            if (!operation.isDone() && !operation.isWaiting() && !operation.paused() && occupiesQueue(operation)) {
                ready.add(new QueueArbiter.Candidate<>(
                        operation, operation.priority(), deferredTicks.getOrDefault(operation, 0)));
            }
        }
        // The order a quantum computer chose for the line, while it has one: the arbiter keeps it inside a level.
        if (ready.size() > slots || quantumOrder.ordered()) {
            quantumOrder.consider(ready.stream().map(QueueArbiter.Candidate::operation).toList(), slots,
                    mainframe.gameTime());
            if (quantumOrder.ordered()) {
                ready.sort(Comparator.comparingInt(each -> quantumOrder.placeOf(each.operation())));
            }
        }
        final List<INetworkOperation> grantedInOrder = QueueArbiter.grant(ready, slots,
                OperationBalance.priorityAgingTicks());
        final Set<INetworkOperation> granted = Collections.newSetFromMap(new IdentityHashMap<>());
        granted.addAll(grantedInOrder);
        lastGranted = granted;
        lastInOrder = grantedInOrder.stream().map(INetworkOperation::operationId).toList();
        /*
         * Each granted Operation runs on a queue of its own, the fastest queues to the Operations granted first: the
         * processor's queue at its full capacity, a graphics card's no faster than the card can run it.
         */
        final Map<INetworkOperation, Long> queueOf = new IdentityHashMap<>();
        final long[] speeds = mainframe.pooledQueueSpeeds(effectiveCapacity);
        for (int i = 0; i < grantedInOrder.size(); i++) {
            queueOf.put(grantedInOrder.get(i), i < speeds.length ? speeds[i] : effectiveCapacity);
        }
        // The capacity given out this tick, of all the queues had, is what the Stats tab's graph draws.
        long given = 0L;
        long total = 0L;
        for (int i = 0; i < slots; i++) {
            final long speed = i < speeds.length ? speeds[i] : effectiveCapacity;
            total += speed;
            given += i < grantedInOrder.size() ? speed : 0L;
        }
        statistics.observe(mainframe.gameTime(), inFlight.size(), given, total);
        // The share of its queues given out is how hard the Mainframe works, which heats it and draws its power.
        mainframe.queuesWorked(total == 0L ? 0.0 : given / (double) total);
        for (final INetworkOperation operation : snapshot) {
            if (operation.isDone()) {
                continue;
            }
            if (operation.paused()) {
                // Paused: it gives up its queue and keeps what it holds until resumed.
                countTick(operation, WAITED);
                operation.tick(0L);
            } else if (operation.isWaiting()) {
                countTick(operation, WAITED);
                operation.tick(0L); // lock retry + timeout only; holds no queue slot
            } else if (!occupiesQueue(operation)) {
                /*
                 * A craft's machine stage runs under its Crafting Computer's thread ceiling, not a Mainframe
                 * queue: it always gets its feed and never counts against the queue budget.
                 */
                countTick(operation, RAN);
                operation.tick(effectiveCapacity);
            } else if (granted.contains(operation)) {
                countTick(operation, RAN);
                operation.tick(Math.min(effectiveCapacity, queueOf.getOrDefault(operation, effectiveCapacity)));
            } else {
                /*
                 * Ready Operations beyond the queue count stay PENDING this tick: no progress, no latency
                 * countdown, since their disks have not started reading yet. Their wait is what ages them.
                 */
                countTick(operation, WAITED);
                deferredTicks.merge(operation, 1, Integer::sum);
            }
        }
    }

    /** Writes down and lets go of everything that finished this tick. */
    private void settle() {
        final Iterator<INetworkOperation> it = inFlight.iterator();
        while (it.hasNext()) {
            final INetworkOperation operation = it.next();
            if (!operation.isDone()) {
                continue;
            }
            deferredTicks.remove(operation);
            final UUID asker = askedBy.remove(operation);
            final String statement = statementOf.remove(operation);
            final int[] counted = timing.remove(operation);
            final int waited = counted == null ? 0 : counted[WAITED];
            final int ran = counted == null ? 0 : counted[RAN];
            /*
             * A craft's machine steps are nested stages, not operations of their own: the parent craft logs
             * them as its sub-operations, so don't write them to the log or the lifetime tally separately.
             * A silent Operation (a placeholder that became a real one) leaves no trace either.
             */
            final boolean nested = operation instanceof NetworkProcessingOperation proc && proc.isNested();
            if (!nested && !operation.silent()) {
                final OperationRecord made = operation.toRecord().withTiming(waited, ran)
                        .withBy(operation.askedBy());
                final OperationRecord record = statement == null ? made : made.withQuery(statement);
                mainframe.recordOperation(record);
                statistics.record(mainframe.gameTime(), record.type(), !record.completed(), waited, ran,
                        record.moved());
                if (record.completed()) {
                    completedTotal++; // network Operations count toward the lifetime tally too
                }
                postSettled(operation, record);
                OperationMilestones.report(mainframe, asker, operation.typeId(), record,
                        operation instanceof NetworkCraftOperation craft && craft.madeOnAMachine()
                                || operation instanceof NetworkMultiStageOperation pipeline
                                && pipeline.hasMachineStage());
            }
            it.remove();
            byId.remove(operation.operationId(), operation);
        }
    }

    /* Whether a processing job (a step run on a machine) is in flight and not done. */
    private boolean runsMachineSteps() {
        for (final INetworkOperation operation : inFlight) {
            if (operation instanceof NetworkProcessingOperation proc && !proc.isDone()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gives every running processing job a Crafting Interface that holds its recipe and may take it now, and
     * credits what the machines gave back since the last tick to the jobs that fed them. A job with no interface
     * free waits; it times out only when no interface holds its recipe at all.
     */
    private void dispatchCrafting() {
        final List<NetworkProcessingOperation> jobs = new ArrayList<>();
        for (final INetworkOperation operation : inFlight) {
            if (operation instanceof NetworkProcessingOperation proc && !proc.isDone()) {
                jobs.add(proc);
            }
        }
        final ServerLevel level = mainframe.getLevel() instanceof ServerLevel server ? server : null;
        final NetworkUuid network = mainframe.networkUuid();
        if (level == null || network == null) {
            return;
        }
        crafting.tick(level, network, mainframe.craftingComputerPositions(), jobs);
    }

    /**
     * Whether {@code operation} occupies one of the Mainframe's operation queues. A craft's machine stage is
     * orchestrated by its Crafting Computer and gated by that computer's crafting threads, not by the
     * Mainframe, so it never occupies a Mainframe queue: the queues gate distinct operations (a craft, a
     * SELECT, an INSERT), the crafting threads gate one craft's concurrent stages. A request of another mod's
     * kind holds a queue only until it is given to its machine: from then on the work is the machine's. A craft
     * made on a federated network holds none either: the far network's queues and computers make it, this side
     * only follows it, and held here it kept the fetches the far craft itself waits on from ever starting. Every
     * other operation occupies a queue.
     */
    private static boolean occupiesQueue(final INetworkOperation operation) {
        // An AI Operation's work is the accelerators' of the machines it went to: the Mainframe only dispatches it.
        return !(operation instanceof NetworkProcessingOperation proc && proc.isNested())
                && !(operation instanceof MemberOperation member && member.handedOff())
                && !(operation instanceof FederatedOperation federated && federated.followsFarWork())
                && !(operation instanceof IMachineWork);
    }

    private void countTick(final INetworkOperation operation, final int slot) {
        final int[] counted = timing.computeIfAbsent(operation, o -> new int[2]);
        if (slot == RAN && counted[RAN] == 0) {
            post(net -> new IOperationLifecycleEvent.Started(
                    net, operation.operationId(), operation.typeId()));
        }
        counted[slot]++;
    }

    /** The scheduler's timing of an in-flight Operation as {@code [waited, ran]}, zeros before its first tick. */
    private int[] timingOf(final INetworkOperation operation) {
        final int[] counted = timing.get(operation);
        return counted == null ? new int[2] : counted;
    }

    /** Posts one settled Operation's outcome: completed, failed (short), or discarded. */
    private void postSettled(final INetworkOperation operation, final OperationRecord record) {
        if (record.completed()) {
            post(net -> new IOperationLifecycleEvent.Completed(net,
                    operation.operationId(), operation.typeId(), record.waitedTicks() + record.ranTicks()));
        } else if (record.status() == OperationRecord.STATUS_DISCARDED) {
            post(net -> new IOperationLifecycleEvent.Discarded(net,
                    operation.operationId(), operation.typeId()));
        } else {
            post(net -> new IOperationLifecycleEvent.Failed(net,
                    operation.operationId(), operation.typeId(), settleReason(record)));
        }
    }

    /*
     * The reason travels on a lifecycle event other code reads and records, so it is kept in the English the key
     * was declared with rather than in whatever language this side of the game has loaded.
     */
    private static String settleReason(final OperationRecord record) {
        return switch (record.status()) {
            case OperationRecord.STATUS_PARTIAL -> SETTLED_PARTIAL.with(record.moved(), record.requested()).english();
            case OperationRecord.STATUS_RESOURCE_LOCKED -> SETTLED_RESOURCE_LOCKED.text().english();
            default -> SETTLED_FAILED.text().english();
        };
    }

    /**
     * Posts a lifecycle event for this Mainframe's network. Without a network (a Mainframe that just left one,
     * dropping its Operations on the way out) there is nobody to tell, so nothing is built or posted.
     */
    private void post(final Function<NetworkUuid, IOperationLifecycleEvent> event) {
        final NetworkUuid net = mainframe.networkUuid();
        if (net != null) {
            JsCore.events().post(event.apply(net));
        }
    }
}
