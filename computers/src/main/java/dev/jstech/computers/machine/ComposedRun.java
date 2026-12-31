/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.CraftCheck;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.operation.IMachineWork;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.IndexUpkeep;
import dev.jstech.computers.operation.ManualLocking;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.NetworkStorageSink;
import dev.jstech.computers.operation.OperationStatements;
import dev.jstech.computers.operation.OperationTypeId;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IqlComposed;
import dev.jstech.computers.program.iql.IqlOperation;
import dev.jstech.computers.program.iql.IqlOptions;
import dev.jstech.computers.program.iql.IqlPlace;
import dev.jstech.computers.program.iql.IqlVerb;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedRequests;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.core.jstechseries.operation.OperationBalance;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * A composed Operation (computers/docs/design/operations.md, "Composed Operations"): one Operation whose steps run in
 * order, each with the verbs in front of it before the verb that acts. LOCK holds what the step uses, all of it or
 * none, waiting while another holds it; FETCH brings what is missing from the federated networks; CRAFT makes what is
 * still missing; then the action. What a step holds or brings is spent by the next. A step that fails ends it FAILED,
 * what the earlier steps did staying done and everything it held let go; a step that ends partial passes on less.
 * It holds no queue of its own: its work is its steps', which hold theirs.
 */
@TextHolder
final class ComposedRun implements IMachineWork {

    private final UUID operationId = UUID.randomUUID();
    private final String shortId = ShortId.of(operationId.toString());
    private final MainframeBlockEntity mainframe;
    private final ServerLevel level;
    private final IqlService iql;
    private final IqlComposed composed;
    private final String by;
    @Nullable
    private final UUID owner;
    private final List<Phase> phases = new ArrayList<>();
    /* The holds kept to the end of the chain, by a step that is a LOCK; and those kept for the step at hand. */
    private final List<String> chainLocks = new ArrayList<>();
    private final List<String> stepLocks = new ArrayList<>();
    /* The holds taken on federated networks for what is fetched from them, by name, whatever the fetch left of them. */
    private final List<String> farLocks = new ArrayList<>();
    private final List<UUID> children = new ArrayList<>();
    /* Every Operation a step started that was let spend the holds, to be forgotten as spenders when the run ends. */
    private final List<UUID> spenders = new ArrayList<>();
    /* The item each step names, read once as every verb that acts on an item reads it; null where it names none. */
    private final List<StorageKey> keys;
    private final Deque<Kind> pending = new ArrayDeque<>();
    private OperationPriority priority = OperationPriority.DEFAULT;
    private int step = -1;
    /* Whether what the steps with LOCK in front use was asked for, before the first step. */
    private boolean upfrontTaken;
    @Nullable
    private Phase current;
    /* What a LOCK waits to hold, by item, while another Operation holds it, and whose the holds go to. */
    private Map<StorageKey, Long> lockingFor = Map.of();
    private List<String> lockTarget = stepLocks;
    private int waited;
    private boolean partial;
    private boolean paused;
    private boolean done;
    private byte status = OperationRecord.STATUS_PROCESSING;
    private OperationFailure cause = OperationFailure.NONE;

    private static final TextKey STARTED = TextKey.of("jsc.composed.started",
            "composed Operation %s started, steps: %s");
    private static final TextKey STEP_FAILED = TextKey.of("jsc.composed.step_failed",
            "step %s of %s, %s, did not go through: its own row says why");
    private static final TextKey STEP_FAILED_WHY = TextKey.of("jsc.composed.step_failed_why",
            "step %s of %s, %s, did not go through: %s");
    private static final TextKey HELD = TextKey.of("jsc.composed.held",
            "step %s waited as long as it could for what another Operation held: %s");
    private static final TextKey HELD_NOW = TextKey.of("jsc.composed.held_now",
            "step %s found what it needs held by another Operation, and was told not to wait: %s");
    private static final TextKey DEADLOCK = TextKey.of("jsc.composed.deadlock",
            "it gave way to Operation %s: each held what the other waited for");
    private static final TextKey NONE_TO_FETCH = TextKey.of("jsc.composed.none_to_fetch",
            "step %s found none of %s to bring from another network");
    private static final TextKey CHAIN = TextKey.of("jsc.composed.chain", "composed");
    private static final String LOCK_NAME = "composed-";
    /* The names a run gives what it holds, here and on a federated network, told from any a player types. */
    private static final Pattern OWN_HOLD = Pattern.compile("composed-[0-9a-f]+-(?:far-)?-?\\d+-\\d+(?:-\\d+)?");
    /*
     * How long a federated network keeps what a fetch held there when this one can no longer let it go, its line cut
     * or its Mainframe unloaded: a day of the world.
     */
    private static final long FAR_HOLD_TICKS = 24_000L;

    private ComposedRun(final MainframeBlockEntity mainframe, final ServerLevel level, final IqlService iql,
                        final IqlComposed composed, final List<StorageKey> keys, final String by,
                        @Nullable final UUID owner) {
        this.mainframe = mainframe;
        this.level = level;
        this.iql = iql;
        this.composed = composed;
        this.keys = keys;
        this.by = by;
        this.owner = owner;
    }

    /** Whether {@code name} is one a run gives what it holds, which only it lets go. */
    static boolean ownHold(final String name) {
        return OWN_HOLD.matcher(name).matches();
    }

    /** Starts the composed Operation {@code composed} on the network of {@code mainframe}, its steps run as asked. */
    static ICliComputer.OpResult start(final MainframeBlockEntity mainframe, final IqlService iql,
                                       final IqlComposed composed) {
        final NetworkUuid home = mainframe.networkUuid();
        if (!(mainframe.getLevel() instanceof ServerLevel world) || home == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        final Map<StorageKey, Long> held = NetworkStorage.of(world, home).query();
        final List<StorageKey> keys = new ArrayList<>(composed.steps().size());
        for (final IqlComposed.Step step : composed.steps()) {
            final IqlOperation action = step.action();
            final boolean named = !action.item().isEmpty() && !action.isAnyItem() && !action.byPattern()
                    && !action.playersOwn();
            final StorageKey key = named ? ItemNames.exactly(action.item(), held) : null;
            /*
             * Refused before anything starts, in the words CHECK CRAFT says them: started, a chain of a thing nobody
             * knows or nothing makes failed a moment later where no one was looking.
             */
            if (named && key == null) {
                return ICliComputer.OpResult.fail(OperationsService.UNKNOWN_ITEM.with(action.item()));
            }
            final boolean made = action.verb() == IqlVerb.CRAFT && !action.options().place().given()
                    || key != null && makesFirst(mainframe, step, key) && !keys.contains(key);
            if (made && key != null && !mainframe.anythingMakes(key)
                    && !FederatedSupply.madeElsewhere(mainframe, key)) {
                return ICliComputer.OpResult.fail(IqlRequests.CHECK_NONE.with(key.displayName().getString()));
            }
            keys.add(key);
        }
        final String by = iql.originLabel();
        final UUID owner = Acting.current().orElse(null);
        final ComposedRun run = mainframe.submitNeural((level, network) -> new ComposedRun(mainframe, level, iql,
                composed, keys, by, owner));
        if (run == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        run.priority = composed.steps().getLast().action().priority();
        return ICliComputer.OpResult.ok(STARTED.with(run.shortId, composed.steps().size()));
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return OperationTypeId.COMPOSED.registryId();
    }

    @Override
    public void tick(final long throughputBudget) {
        if (done || paused) {
            return;
        }
        if (current == null) {
            if (!next()) {
                finish();
            }
            return;
        }
        // A LOCK, in front or a step of its own, keeps trying until it holds everything, or gives up.
        if ((current.kind == Kind.LOCK || current.kind == Kind.CHAIN_LOCK) && !lockingFor.isEmpty()) {
            tryLock();
            return;
        }
        long moved = 0L;
        for (final UUID child : children) {
            final INetworkOperation live = mainframe.findOperation(child);
            if (live != null && !live.isDone()) {
                current.moved = moved + live.liveRecord().moved();
                return;
            }
            final OperationRecord ended = outcome(child, live);
            moved += ended == null ? 0L : ended.moved();
        }
        settle(moved);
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
        if (done) {
            return;
        }
        stopChildren();
        end(OperationRecord.STATUS_DISCARDED, OperationFailure.NONE);
    }

    @Override
    public boolean pause(final boolean pause) {
        if (done) {
            return false;
        }
        this.paused = pause;
        for (final UUID child : children) {
            final INetworkOperation live = mainframe.findOperation(child);
            if (live != null && !live.isDone()) {
                live.pause(pause);
            }
        }
        return true;
    }

    @Override
    public boolean paused() {
        return paused && !done;
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = priority;
        for (final UUID child : children) {
            final INetworkOperation live = mainframe.findOperation(child);
            if (live != null && !live.isDone()) {
                live.setPriority(priority);
            }
        }
    }

    @Override
    public String askedBy() {
        return by;
    }

    @Override
    public Set<StorageKey> waitsOn() {
        if (done) {
            return Set.of();
        }
        final Set<StorageKey> keys = new HashSet<>(lockingFor.keySet());
        for (final UUID child : children) {
            final INetworkOperation live = mainframe.findOperation(child);
            if (live != null && !live.isDone()) {
                keys.addAll(live.waitsOn());
            }
        }
        return keys;
    }

    @Override
    public List<UUID> ownHolds() {
        final HandLocks locks = mainframe.networkIndex().handLocks();
        final List<UUID> held = new ArrayList<>();
        for (final String name : everyLock()) {
            final HandLocks.HandLock lock = locks.named(name);
            if (lock != null) {
                held.add(lock.id());
            }
        }
        return held;
    }

    @Override
    public boolean deadlocked(final String with) {
        if (done) {
            return false;
        }
        stopChildren();
        end(OperationRecord.STATUS_RESOURCE_LOCKED, OperationFailure.of(DEADLOCK, with));
        return true;
    }

    @Override
    public OperationRecord toRecord() {
        final List<OperationRecord.SubRow> subs = new ArrayList<>();
        for (final Phase phase : phases) {
            if (subs.size() >= OperationRecord.MAX_SUBS) {
                break;
            }
            subs.add(new OperationRecord.SubRow(phase.label, phase.planned, phase.moved, phase.state, phase.type));
        }
        final StorageKey named = keys.getLast();
        final StorageKey key = named != null ? named
                : StorageKey.of(IndexUpkeep.icon(Items.CHAIN, GameText.component(CHAIN)));
        final Phase end = phases.isEmpty() ? null : phases.getLast();
        final OperationRecord record = new OperationRecord(operationId, OperationRecord.TYPE_COMPOSED, key,
                end == null ? 0L : end.planned, end == null ? 0L : end.moved, status, priority, List.of(),
                List.copyOf(subs), 0L, 0L, cause, "", "", "");
        return paused() ? record.withHold(OperationRecord.HOLD_PAUSED) : record;
    }

    @Override
    public OperationRecord liveRecord() {
        return toRecord();
    }

    /*
     * Whether the CRAFT in front of {@code step} has something to make as the network stands: it makes only what the
     * network is short of, so one with enough in stock, or whose FETCH brings the rest first, needs no recipe at all.
     */
    private static boolean makesFirst(final MainframeBlockEntity mainframe, final IqlComposed.Step step,
                                      final StorageKey key) {
        return step.has(IqlComposed.Prep.CRAFT) && !step.has(IqlComposed.Prep.FETCH)
                && step.action().quantity() > mainframe.networkIndex().grossAvailable(key, null);
    }

    /* Starts the next phase of the step at hand, or the first of the next step; false when no step is left. */
    private boolean next() {
        if (step < 0 && !upfrontTaken) {
            /*
             * With LOCK in front of any step, everything those steps will use is held before the first one starts,
             * all of it or none, so nothing starts by halves; each step then spends from it as it goes.
             */
            upfrontTaken = true;
            final Map<StorageKey, Long> all = upfront();
            if (!all.isEmpty()) {
                children.clear();
                waited = 0;
                step = 0;
                beginLock(Kind.LOCK, all, chainLocks);
                step = -1;
                return true;
            }
        }
        if (pending.isEmpty()) {
            releaseAll(stepLocks);
            step++;
            if (step >= composed.steps().size()) {
                return false;
            }
            final IqlComposed.Step at = composed.steps().get(step);
            for (final IqlComposed.Prep prep : at.preps()) {
                if (prep == IqlComposed.Prep.LOCK) {
                    continue; // held before the first step
                }
                pending.add(prep == IqlComposed.Prep.FETCH ? Kind.FETCH : Kind.CRAFT);
            }
            pending.add(at.action().verb() == IqlVerb.LOCK ? Kind.CHAIN_LOCK : Kind.ACT);
        }
        children.clear();
        waited = 0;
        final IqlComposed.Step at = composed.steps().get(step);
        final IqlOperation action = at.action();
        final StorageKey key = keys.get(step);
        final long amount = action.quantity() > 0L ? action.quantity() : key == null ? 0L : gross(key);
        switch (pending.poll()) {
            case LOCK -> beginLock(Kind.LOCK, holdsFor(at, key, amount), stepLocks);
            case CHAIN_LOCK -> beginLock(Kind.CHAIN_LOCK, key == null ? Map.of() : Map.of(key, Math.min(amount,
                    gross(key))), chainLocks);
            case FETCH -> fetch(at, key, amount);
            case CRAFT -> craftMissing(at, key, amount);
            case ACT -> act(at);
            case null -> {
                return false;
            }
        }
        return true;
    }

    /* What every step with LOCK in front will use, together, as is free now: what the LOCK before the first holds. */
    private Map<StorageKey, Long> upfront() {
        final Map<StorageKey, Long> all = new LinkedHashMap<>();
        for (int i = 0; i < composed.steps().size(); i++) {
            final IqlComposed.Step each = composed.steps().get(i);
            if (!each.has(IqlComposed.Prep.LOCK)) {
                continue;
            }
            final StorageKey key = keys.get(i);
            final long amount = each.action().quantity() > 0L ? each.action().quantity()
                    : key == null ? 0L : gross(key);
            holdsFor(each, key, amount).forEach((item, wanted) -> all.merge(item, wanted, Long::sum));
        }
        // Never more than there is: a FETCH or a CRAFT after it brings the rest.
        all.replaceAll((item, wanted) -> Math.min(wanted, gross(item)));
        all.values().removeIf(wanted -> wanted <= 0L);
        return all;
    }

    /* What a step's LOCK holds: a craft's every ingredient it takes from stock, or the item itself, what there is. */
    private Map<StorageKey, Long> holdsFor(final IqlComposed.Step at, @Nullable final StorageKey key,
                                          final long amount) {
        if (key == null) {
            return Map.of();
        }
        if (at.action().verb() == IqlVerb.CRAFT) {
            return CraftCheck.of(mainframe, key, amount, ownHeld()).uses();
        }
        return Map.of(key, Math.min(amount, gross(key)));
    }

    private void beginLock(final Kind kind, final Map<StorageKey, Long> holds, final List<String> into) {
        current = phase(kind, OperationRecord.TYPE_LOCK, listed(holds), total(holds));
        lockingFor = new LinkedHashMap<>(holds);
        if (lockingFor.isEmpty()) {
            current.state = OperationRecord.SubRow.SUB_COMPLETED;
            current = null;
            return;
        }
        lockTarget = into;
        tryLock();
    }

    /* Holds all a LOCK asks for or none of it; waits while another holds it, as the step's own time allows. */
    private void tryLock() {
        final HandLocks locks = mainframe.networkIndex().handLocks();
        final List<String> taken = new ArrayList<>();
        boolean all = true;
        int n = 0;
        for (final Map.Entry<StorageKey, Long> want : lockingFor.entrySet()) {
            final String name = LOCK_NAME + shortId + "-" + step + "-" + phases.size() + "-" + n++;
            final HandLocks.Taken got = locks.take(new HandLocks.Request(name, want.getKey(), want.getValue(), null,
                    owner, ManualLocking.ownerName(level, owner, by), HandLocks.FOREVER));
            if (got.lock() != null) {
                taken.add(name);
            }
            if (got.held() < want.getValue()) {
                all = false;
                break;
            }
        }
        if (all) {
            lockTarget.addAll(taken);
            current.moved = current.planned;
            current.state = OperationRecord.SubRow.SUB_COMPLETED;
            lockingFor = Map.of();
            current = null;
            return;
        }
        releaseAll(taken);
        // The LOCK before the first step answers to the first step's words about held items.
        final int at = Math.max(0, step);
        final IqlOperation action = composed.steps().get(at).action();
        if (action.options().held() == IqlOptions.Held.NOWAIT) {
            end(OperationRecord.STATUS_FAILED, OperationFailure.of(HELD_NOW, String.valueOf(at + 1),
                    said(current)));
            return;
        }
        final long patience = action.options().waitTicks() > 0L ? action.options().waitTicks()
                : OperationBalance.waitingTimeoutTicks();
        if (++waited > patience) {
            end(OperationRecord.STATUS_RESOURCE_LOCKED, OperationFailure.of(HELD, String.valueOf(at + 1),
                    said(current)));
        }
    }

    /* FETCH: what is missing brought from the federated networks, by name or any, into this network's storage. */
    private void fetch(final IqlComposed.Step at, @Nullable final StorageKey key, final long amount) {
        final Map<StorageKey, Long> missing = new LinkedHashMap<>();
        if (key != null && at.action().verb() == IqlVerb.CRAFT) {
            // What the chain holds for the craft is not missing: only what neither it nor the network has is brought.
            missing.putAll(CraftCheck.of(mainframe, key, amount, ownHeld()).lacks());
        } else if (key != null && amount > gross(key)) {
            missing.put(key, amount - gross(key));
        }
        current = phase(Kind.FETCH, OperationRecord.TYPE_FETCH, listed(missing), total(missing));
        if (missing.isEmpty()) {
            current.state = OperationRecord.SubRow.SUB_COMPLETED;
            current = null;
            return;
        }
        final IqlPlace place = at.action().options().place();
        final String network = place.kind() == IqlPlace.Kind.NETWORK ? place.name() : null;
        final boolean holdThere = at.has(IqlComposed.Prep.LOCK) && network != null;
        int n = 0;
        for (final Map.Entry<StorageKey, Long> lack : missing.entrySet()) {
            final String spends = holdThere ? LOCK_NAME + shortId + "-far-" + step + "-" + n++ : "";
            if (holdThere) {
                farLocks.add(spends);
                FederatedRequests.lockThere(mainframe, network, new HandLocks.Request(spends, lack.getKey(),
                        lack.getValue(), null, owner, ManualLocking.ownerName(level, owner, by),
                        level.getGameTime() + FAR_HOLD_TICKS), by);
            }
            started(at.text(), () -> FederatedRequests.receive(mainframe, network, lack.getKey(), lack.getValue(),
                    new NetworkStorageSink(level, mainframe.networkUuid()), spends, priority));
        }
        if (children.isEmpty()) {
            end(OperationRecord.STATUS_FAILED, OperationFailure.of(NONE_TO_FETCH, String.valueOf(step + 1),
                    listed(missing)));
        }
    }

    /* CRAFT in front: what is still missing of the item made, before the action takes it. */
    private void craftMissing(final IqlComposed.Step at, @Nullable final StorageKey key, final long amount) {
        final long missing = key == null ? 0L : amount - gross(key);
        current = phase(Kind.CRAFT, OperationRecord.TYPE_CRAFT, Math.max(0L, missing) + " "
                + shown(key, at.action().item()), Math.max(0L, missing));
        if (missing <= 0L) {
            current.state = OperationRecord.SubRow.SUB_COMPLETED;
            current = null;
            return;
        }
        final ICliComputer.OpResult said = started(at.text(), () -> spending(() -> iql.execute(
                IqlOperation.action(IqlVerb.CRAFT, missing, at.action().item()))));
        if (children.isEmpty()) {
            fail(said);
        }
    }

    /* The action: the step's own request, its network after FROM left to its FETCH, spending what the chain holds. */
    private void act(final IqlComposed.Step at) {
        final IqlOperation action = at.action();
        final IqlOptions options = action.options();
        final IqlOperation asked = at.has(IqlComposed.Prep.FETCH) && "FROM".equals(options.placeBy())
                ? action.withOptions(new IqlOptions(options.lockName(), options.lockTicks(), options.inMemory(),
                options.memoryOn(), options.forNetwork(), IqlPlace.NONE, "", options.usingLock(), options.held(),
                options.waitTicks())) : action;
        final long planned = action.quantity() > 0L ? action.quantity() : 0L;
        // The row's kind says the verb, as the Operations list says an Operation's: the label names only what it is of.
        current = phase(Kind.ACT, typeOf(action.verb()), (planned > 0L ? planned + " " : "")
                + shown(keys.get(step), action.item()), planned);
        final ICliComputer.OpResult said = started(at.text(), () -> spending(() -> iql.execute(asked)));
        if (children.isEmpty()) {
            if (said.ok()) {
                current.moved = current.planned;
                current.state = OperationRecord.SubRow.SUB_COMPLETED;
                current = null;
            } else {
                fail(said);
            }
        }
    }

    /* Runs {@code work} as the step's statement, for whoever asked, keeping the Operations it starts as children. */
    private ICliComputer.OpResult started(final String statement, final Supplier<ICliComputer.OpResult> work) {
        final List<ICliComputer.OpResult> said = new ArrayList<>(1);
        Acting.as(owner, () -> {
            final MainframeBlockEntity.Started<ICliComputer.OpResult> ran =
                    mainframe.capturingStarted(() -> OperationStatements.running(statement, work));
            children.addAll(ran.operations());
            said.add(ran.answer());
        });
        return said.isEmpty() || said.getFirst() == null ? ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME)
                : said.getFirst();
    }

    /* The names of every hold it keeps: the chain's, then the step's. */
    private List<String> everyLock() {
        final List<String> all = new ArrayList<>(chainLocks);
        all.addAll(stepLocks);
        return all;
    }

    /* Runs {@code work} letting what it starts spend every hold the chain and the step keep. */
    private ICliComputer.OpResult spending(final Supplier<ICliComputer.OpResult> work) {
        final List<String> all = everyLock();
        if (all.isEmpty()) {
            return work.get();
        }
        final HandLocks locks = mainframe.networkIndex().handLocks();
        final MainframeBlockEntity.Started<ICliComputer.OpResult> ran =
                mainframe.capturingStarted(() -> locks.spendingAll(all, work));
        for (final UUID made : ran.operations()) {
            locks.letSpendAll(made, all);
            spenders.add(made);
        }
        return ran.answer();
    }

    /* What the chain and the step at hand hold for the run now, by item. */
    private Map<StorageKey, Long> ownHeld() {
        final HandLocks locks = mainframe.networkIndex().handLocks();
        final Map<StorageKey, Long> held = new LinkedHashMap<>();
        for (final String name : everyLock()) {
            final HandLocks.HandLock lock = locks.named(name);
            if (lock != null) {
                held.merge(lock.key(), lock.amount(), Long::sum);
            }
        }
        return held;
    }

    /*
     * A phase's children all settled: on to the next phase with what they moved, or the end, when nothing moved. The
     * step that fails ends the chain there, with the reason its own Operation gave.
     */
    private void settle(final long moved) {
        boolean failed = !children.isEmpty();
        boolean whole = true;
        String why = "";
        for (final UUID child : children) {
            final OperationRecord record = outcome(child, mainframe.findOperation(child));
            final byte ended = record == null ? OperationRecord.STATUS_COMPLETED : record.status();
            failed &= ended != OperationRecord.STATUS_COMPLETED && ended != OperationRecord.STATUS_PARTIAL
                    && (record == null || record.moved() <= 0L);
            whole &= ended == OperationRecord.STATUS_COMPLETED;
            if (why.isEmpty() && record != null && ended != OperationRecord.STATUS_COMPLETED) {
                why = record.failureText().map(Component::getString).orElse("");
            }
        }
        current.moved = moved;
        if (failed) {
            current.state = OperationRecord.SubRow.SUB_FAILED;
            final String at = String.valueOf(step + 1);
            final String of = String.valueOf(composed.steps().size());
            end(OperationRecord.STATUS_FAILED, why.isEmpty() ? OperationFailure.of(STEP_FAILED, at, of, said(current))
                    : OperationFailure.of(STEP_FAILED_WHY, at, of, said(current), why));
            return;
        }
        partial |= !whole;
        current.state = OperationRecord.SubRow.SUB_COMPLETED;
        current = null;
    }

    private void fail(final ICliComputer.OpResult said) {
        current.state = OperationRecord.SubRow.SUB_FAILED;
        end(OperationRecord.STATUS_FAILED, OperationFailure.of(STEP_FAILED_WHY, String.valueOf(step + 1),
                String.valueOf(composed.steps().size()), said(current), said.message().english()));
    }

    /* A phase as a sentence names it: its verb, then what it is of. */
    private static String said(final Phase phase) {
        return OperationTypeId.verbOf(phase.type) + " " + phase.label;
    }

    /*
     * How the Operation {@code child} ended: its row in the log, or, when it ended this very tick and the log has not
     * been written yet, the Operation as it stands. Read from the log alone, a step that had just failed had no row,
     * and was taken for one that went through.
     */
    @Nullable
    private OperationRecord outcome(final UUID child, @Nullable final INetworkOperation live) {
        final OperationRecord logged = settled(child);
        return logged != null || live == null ? logged : live.toRecord();
    }

    private void finish() {
        end(partial ? OperationRecord.STATUS_PARTIAL : OperationRecord.STATUS_COMPLETED, OperationFailure.NONE);
    }

    private void end(final byte ending, final OperationFailure why) {
        releaseAll(stepLocks);
        releaseAll(chainLocks);
        releaseFar();
        final HandLocks locks = mainframe.networkIndex().handLocks();
        spenders.forEach(locks::forget);
        spenders.clear();
        lockingFor = Map.of();
        status = ending;
        cause = why;
        done = true;
    }

    private void stopChildren() {
        for (final UUID child : children) {
            final INetworkOperation live = mainframe.findOperation(child);
            if (live != null && !live.isDone()) {
                live.cancel();
            }
        }
    }

    private void releaseAll(final List<String> names) {
        final HandLocks locks = mainframe.networkIndex().handLocks();
        for (final String name : names) {
            locks.letGoNamed(name);
        }
        names.clear();
    }

    /*
     * Lets go of what is left of the holds taken on the federated networks: what a fetch brought less of than was held,
     * failed to bring or was stopped at. Their names are this run's alone, so each network lets go of its own.
     */
    private void releaseFar() {
        final NetworkUuid home = mainframe.networkUuid();
        if (!farLocks.isEmpty() && home != null) {
            for (final FederationPath path : WanFederation.of(level).reachable(home, level.getGameTime())) {
                final MainframeBlockEntity far = DataWires.mainframeOf(level, path.target());
                if (far != null) {
                    farLocks.forEach(far.networkIndex().handLocks()::letGoNamed);
                }
            }
        }
        farLocks.clear();
    }

    @Nullable
    private OperationRecord settled(final UUID child) {
        for (final OperationRecord record : mainframe.recentOperations()) {
            if (record.id().equals(child)) {
                return record;
            }
        }
        return null;
    }

    private long gross(final StorageKey key) {
        return mainframe.networkIndex().grossAvailable(key, null);
    }

    private Phase phase(final Kind kind, final byte type, final String label, final long planned) {
        final Phase made = new Phase(kind, type, label, planned);
        phases.add(made);
        return made;
    }

    private static byte typeOf(final IqlVerb verb) {
        return switch (verb) {
            case SELECT -> OperationRecord.TYPE_SELECT;
            case MOVE -> OperationRecord.TYPE_MOVE;
            case DELETE -> OperationRecord.TYPE_DELETE;
            case SEND -> OperationRecord.TYPE_SEND;
            case RECEIVE -> OperationRecord.TYPE_RECEIVE;
            case LOCK -> OperationRecord.TYPE_LOCK;
            default -> OperationRecord.TYPE_CRAFT;
        };
    }

    private static String shown(@Nullable final StorageKey key, final String written) {
        return key == null ? written : key.displayName().getString();
    }

    private static String listed(final Map<StorageKey, Long> items) {
        final List<String> parts = new ArrayList<>();
        items.forEach((key, amount) -> parts.add(amount + " " + key.displayName().getString()));
        return String.join(", ", parts);
    }

    private static long total(final Map<StorageKey, Long> items) {
        long sum = 0L;
        for (final long amount : items.values()) {
            sum += amount;
        }
        return sum;
    }

    /** What a phase of a step does. */
    private enum Kind {
        /** A LOCK in front: holds what the step uses. */
        LOCK,
        /** A step that is a LOCK: holds to the end of the chain. */
        CHAIN_LOCK,
        /** A FETCH in front: brings what is missing. */
        FETCH,
        /** A CRAFT in front: makes what is still missing. */
        CRAFT,
        /** The step's own request. */
        ACT
    }

    /** One phase of a step, as its SubOperation row shows it. */
    private static final class Phase {
        private final Kind kind;
        private final byte type;
        private final String label;
        private final long planned;
        private long moved;
        private byte state = OperationRecord.SubRow.SUB_STREAMING;

        private Phase(final Kind kind, final byte type, final String label, final long planned) {
            this.kind = kind;
            this.type = type;
            this.label = label;
            this.planned = planned;
        }
    }
}
