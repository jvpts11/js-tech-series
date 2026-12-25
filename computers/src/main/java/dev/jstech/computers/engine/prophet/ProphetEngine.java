/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import com.google.common.base.Suppliers;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.NetworkCraftOperation;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.PendingCraftOperation;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.engine.EngineDef;
import dev.jstech.computers.engine.INetworkEngine;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IIqlCondition;
import dev.jstech.computers.program.iql.IIqlRequest;
import dev.jstech.computers.program.iql.IIqlView;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlDefinitionParser;
import dev.jstech.computers.program.iql.IqlOperation;
import dev.jstech.computers.program.iql.IqlRedstoneStatement;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.program.iql.query.ITableSource;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Prophet Database, the enterprise engine, which took the declarative states from Prophet YourIQL: told what state
 * the network is to keep, it works out the Operations to get there and stay there.
 *
 * <p>Its dialect is the network's language with the words for that: {@code KEEP item >= n} or
 * {@code KEEP item BETWEEN a AND b} holds an item at a level, counting what is already on its way, and
 * {@code WATCH item < n DO statement} runs a statement once when a level crosses a line ({@code CRAFT item TO n}
 * makes up to a level). {@code FORGET} lets either go and {@code SHOW STATES} lists them. A craft it is asked for it
 * plans as the network does.
 *
 * <p>On every tick of its Mainframe it looks again only when its interval says so, and then does only what changed
 * (see {@link ProphetStates}): on a network standing still a look is one comparison. The states and watches live in
 * the Mainframe's save, under the engine's package.
 */
public final class ProphetEngine implements INetworkEngine {

    /** Each Mainframe's states while it is loaded, read from its save the first time they are asked for. */
    private final Map<MainframeBlockEntity, ProphetMind> minds = new WeakHashMap<>();

    /** How often the states that could not hold try again, in ticks. */
    private static final long RETRY_TICKS = 600L;
    /** Who the Operations it starts are for, as the Operations log names them. */
    private static final String ASKER = "Prophet Database";
    private static final List<String> COLUMNS = List.of("state", "status", "held", "coming", "last");
    private static final String MINECRAFT = "minecraft:";
    /** What separates the kind of a stored key from the id of what it is. */
    private static final char KIND_MARK = '|';
    private static final int ACTION_ROWS = 64;
    private static final long TICKS_PER_MINUTE = 1_200L;

    @Override
    public EngineDef def() {
        return NetworkEngines.PROPHET_DATABASE;
    }

    @Override
    public IqlEngine.Outcome query(final MainframeBlockEntity core, final IIqlView caller, final String statement,
                                   final int rowLimit) {
        final ProphetContext ctx = context(core, caller, rowLimit);
        if (ctx == null) {
            return new IqlEngine(core, caller, rowLimit, true).run(statement);
        }
        final PlIql.Translated pl;
        try {
            pl = PlIql.translate(statement);
        } catch (final IllegalArgumentException unread) {
            return fail(ProphetDbTexts.PLIQL_BAD.with(unread.getMessage()));
        }
        if (pl != null) {
            return plIql(ctx, pl);
        }
        final ProphetFlashback.Rewritten past = ProphetFlashback.rewrite(statement);
        if (past != null) {
            return flashback(ctx, past);
        }
        final IProphetCommand command = IProphetCommand.parse(statement);
        if (command != null) {
            return ProphetEnterprise.run(ctx, command);
        }
        // The AI Vector Search's indexes, as its studio lists them (computers/docs/design/ai.md).
        if (ProphetVectors.isShow(statement)) {
            return ProphetVectors.show(ctx);
        }
        final IProphetStatement parsed = IProphetStatement.parse(statement);
        if (parsed == null) {
            return core(ctx, statement);
        }
        final ProphetMind mind = ctx.mind();
        final ProphetStates states = mind.states();
        // A session in a catalogue open read only declares nothing there; one open declares its states as its own.
        final ProphetEstate.Catalogue session = ctx.estate().session(ctx.actor());
        if (session != null && session.mode() == ProphetEstate.OpenMode.READ_ONLY
                && !(parsed instanceof IProphetStatement.ShowStates)) {
            return fail(ProphetDbTexts.READ_ONLY.with(session.name()));
        }
        return switch (parsed) {
            case IProphetStatement.Keep keep -> {
                final ProphetNames.Found found = ProphetNames.find(keep.item(), preferred(core));
                final StorageKey key = found.key();
                if (key == null) {
                    yield unknown(keep.item(), found);
                }
                final ProphetStates.KeepState kept = states.keep(key.id(), keep.lower(), keep.upper());
                if (session != null) {
                    session.keeps().put(key.id(), written(kept));
                }
                save(core, mind);
                final Text name = GameText.of(key.displayName());
                yield ok(keep.upper() == IProphetStatement.UNBOUNDED ? ProphetTexts.KEPT.with(name, keep.lower())
                        : ProphetTexts.KEPT_BAND.with(name, keep.lower(), keep.upper()));
            }
            case IProphetStatement.Watch watch -> {
                final ProphetNames.Found found = ProphetNames.find(watch.item(), preferred(core));
                final StorageKey key = found.key();
                if (key == null) {
                    yield unknown(watch.item(), found);
                }
                final ProphetStates.WatchState set = states.watch(key.id(), watch.comparison(), watch.threshold(),
                        watch.action());
                if (session != null) {
                    session.watches().put(set.number(), written(set));
                }
                save(core, mind);
                yield ok(ProphetTexts.WATCHING.with(set.number(), Text.literal(written(set))));
            }
            case IProphetStatement.Forget forget -> {
                // A name as a player writes it, or a key as the console holds it.
                final StorageKey named = ProphetNames.find(forget.item()).key();
                final StorageKey key = named != null ? named : StorageKey.byId(forget.item());
                final boolean gone = key != null && states.forget(key.id());
                if (gone) {
                    mind.forgetItem(key.id());
                    for (final ProphetEstate.Catalogue catalogue : ctx.estate().catalogues()) {
                        catalogue.keeps().remove(key.id());
                    }
                    save(core, mind);
                }
                yield gone ? ok(ProphetTexts.FORGOTTEN.with(GameText.of(key.displayName())))
                        : fail(ProphetTexts.NOT_KEPT.with(forget.item()));
            }
            case IProphetStatement.ForgetWatch forget -> {
                final boolean gone = states.forgetWatch(forget.number());
                if (gone) {
                    for (final ProphetEstate.Catalogue catalogue : ctx.estate().catalogues()) {
                        catalogue.watches().remove(forget.number());
                    }
                    save(core, mind);
                }
                yield gone ? ok(ProphetTexts.WATCH_FORGOTTEN.with(forget.number()))
                        : fail(ProphetTexts.NO_WATCH.with(forget.number()));
            }
            case IProphetStatement.ShowStates show -> listed(mind);
            case IProphetStatement.Malformed bad -> fail(usageOf(bad));
        };
    }

    /**
     * Its PL/IQL, its own statements and its states read first, each as {@link #query} would take it; the rest is the
     * core's. A block reads when every statement in it does.
     */
    @Override
    @Nullable
    public Text unreadable(final String statement) {
        final PlIql.Translated pl;
        try {
            pl = PlIql.translate(statement);
        } catch (final IllegalArgumentException unread) {
            return ProphetDbTexts.PLIQL_BAD.with(unread.getMessage());
        }
        if (pl != null) {
            for (final String one : pl.statements()) {
                final Text wrong = pl.kind() == PlIql.Translated.Kind.PROCEDURE ? INetworkEngine.super.unreadable(one)
                        : unreadable(one);
                if (wrong != null) {
                    return wrong;
                }
            }
            return null;
        }
        final ProphetFlashback.Rewritten past = ProphetFlashback.rewrite(statement);
        if (past != null) {
            return INetworkEngine.super.unreadable(past.statement());
        }
        final IProphetCommand command = IProphetCommand.parse(statement);
        if (command != null) {
            return command instanceof IProphetCommand.Malformed bad ? ProphetEnterprise.usageOf(bad) : null;
        }
        if (ProphetVectors.isShow(statement)) {
            return null;
        }
        final IProphetStatement own = IProphetStatement.parse(statement);
        if (own != null) {
            return own instanceof IProphetStatement.Malformed bad ? usageOf(bad) : null;
        }
        return INetworkEngine.super.unreadable(statement);
    }

    @Override
    public void tick(final MainframeBlockEntity core, final ServerLevel level) {
        final ProphetMind mind = mind(core);
        final long now = level.getGameTime();
        // What its own statements keep going runs on its own clocks, whether or not the states look this tick.
        if (core.networkUuid() != null && ProphetEnterprise.tick(new ProphetContext(this, core, level, mind,
                version(core), "", lazyView(core, level), ACTION_ROWS), now)) {
            save(core, mind);
        }
        if (!mind.due(now) || !mind.reacting()) {
            return;
        }
        if (mind.retryDue(now, RETRY_TICKS)) {
            mind.states().retry(now);
        }
        final boolean landed = landResumed(core, mind);
        final List<ProphetStates.Reaction> reactions = mind.states().evaluate(core.networkIndex().version(), now,
                item -> held(core, mind, item));
        for (final ProphetStates.Reaction reaction : reactions) {
            if (reaction.kind() == ProphetStates.Reaction.CRAFT) {
                keepUp(core, mind, reaction.item(), reaction.amount(), now);
            } else {
                try {
                    fire(core, level, mind, reaction, now);
                } catch (final RuntimeException | StackOverflowError broken) {
                    /*
                     * A watch is kept with the world and fires at every start: one whose statement breaks is refused
                     * and logged, never let stop the server, or that world would not load again.
                     */
                    JsComputers.LOGGER.error("The watch \"{}\" broke as it fired", reaction.action(), broken);
                    mind.reacted(now, "", ProphetTexts.WATCH_REFUSED.with((int) reaction.amount(),
                            Text.literal(String.valueOf(broken.getMessage()))));
                }
            }
        }
        if (landed || !reactions.isEmpty()) {
            save(core, mind);
        }
    }

    /** The states kept on {@code core}, as the console lists them. */
    public List<StateRow> states(final MainframeBlockEntity core) {
        final ProphetMind mind = mind(core);
        final List<StateRow> out = new ArrayList<>();
        for (final ProphetStates.KeepState keep : mind.states().keeps()) {
            final StorageKey key = mind.key(keep.item());
            final List<Text> operations = new ArrayList<>();
            for (final ProphetMind.Started operation : mind.operations(keep.item())) {
                operations.add(Text.literal("#" + ShortId.of(operation.id().toString()) + " "
                        + OperationRecord.statusName(operation.status())));
            }
            final Text last = mind.lastReaction(keep.item());
            out.add(new StateRow(keep.item(), key == null ? Text.literal(keep.item()) : GameText.of(key.displayName()),
                    written(keep), ProphetTexts.status(keep.status()), tone(keep.status()), keep.held(),
                    keep.inFlight(), keep.lower(), keep.upper(), last == null ? Text.EMPTY : last, keep.samples(),
                    operations));
        }
        return out;
    }

    /** The watches set on {@code core}, as the console lists them. */
    public List<WatchRow> watches(final MainframeBlockEntity core) {
        final List<WatchRow> out = new ArrayList<>();
        for (final ProphetStates.WatchState watch : mind(core).states().watches()) {
            out.add(new WatchRow(watch.number(), written(watch), watch.status() == ProphetStates.Status.FIRED,
                    watch.armed(), watch.fired()));
        }
        return out;
    }

    /** What it did lately on {@code core}, the newest first. */
    public List<ReactionRow> reactions(final MainframeBlockEntity core) {
        final List<ReactionRow> out = new ArrayList<>();
        for (final ProphetMind.Reacted reacted : mind(core).reactions()) {
            out.add(new ReactionRow(reacted.at(), reacted.what()));
        }
        return out;
    }

    /** How it looks and reacts on {@code core}. */
    public Settings settings(final MainframeBlockEntity core) {
        final ProphetMind mind = mind(core);
        return new Settings(mind.interval(), mind.maxBatch(), mind.reacting());
    }

    /** Sets how it looks and reacts on {@code core}; values not on the lists fall back to the defaults. */
    public void configure(final MainframeBlockEntity core, final Settings settings) {
        final ProphetMind mind = mind(core);
        mind.interval(settings.interval());
        mind.maxBatch(settings.maxBatch());
        mind.reacting(settings.reacting());
        mind.states().touch();
        save(core, mind);
    }

    @Override
    public boolean heldInMemory(final MainframeBlockEntity core, final StorageKey key) {
        return ProphetFeature.IN_MEMORY.in(version(core)) && mind(core).estate().hot().contains(key.id());
    }

    @Override
    public boolean subframesArePeers(final MainframeBlockEntity core) {
        return ProphetFeature.RAC.in(version(core));
    }

    /** Lets go of what was read from {@code core}'s save, so the next ask reads it again: its standby was updated. */
    void forget(final MainframeBlockEntity core) {
        minds.remove(core);
    }

    /** Keeps on {@code target} the copy of the network {@code from}'s catalogue that network sent. */
    void received(final MainframeBlockEntity target, final String from, final ProphetEstate.Copy copy) {
        final ProphetMind mind = mind(target);
        mind.estate().received(from, copy);
        save(target, mind);
    }

    /** The tables of the engine's own a query reads by name: the copies other networks sent. */
    ITableSource tablesOf(final ProphetContext ctx) {
        return tablesOf(ctx, -1L);
    }

    /**
     * The tables of the engine's own a query reads by name: the copies other networks sent, and the stock as it was
     * {@code ticksAgo} before now when that is not -1.
     */
    ITableSource tablesOf(final ProphetContext ctx, final long ticksAgo) {
        final long now = ctx.level().getGameTime();
        return (database, name) -> {
            if (database != null) {
                return null;
            }
            if (ticksAgo >= 0 && ProphetFlashback.AS_OF_TABLE.equalsIgnoreCase(name)) {
                return ProphetFlashback.table(ctx.core(), now, ticksAgo);
            }
            return ProphetCopies.table(ctx.estate(), name, now);
        };
    }

    /** Writes what the engine keeps on {@code core} into its save. */
    void save(final MainframeBlockEntity core, final ProphetMind mind) {
        final CompoundTag tag = core.engineData(def().program());
        for (final String old : List.copyOf(tag.getAllKeys())) {
            tag.remove(old);
        }
        mind.save(tag);
        core.markEngineDataChanged();
    }

    /*
     * Which of several things that go by one name the network means: what it can make, the result of a pattern or a
     * machine recipe it holds; then what it holds. Worked out only when a name is shared.
     */
    static List<Predicate<StorageKey>> preferred(final MainframeBlockEntity core) {
        final Supplier<Set<StorageKey>> makes = Suppliers.memoize(() -> {
            final Set<StorageKey> out = new HashSet<>();
            for (final CraftingPattern pattern : core.networkPatterns()) {
                out.add(StorageKey.of(pattern.result()));
            }
            for (final NetworkRecipe recipe : core.networkMachineRecipes()) {
                final StorageKey made = recipe.resultKey();
                if (made != null) {
                    out.add(made);
                }
            }
            return out;
        });
        return List.of(key -> makes.get().contains(key), key -> core.networkIndex().grossAvailable(key, null) > 0);
    }

    /* What a statement is run with on {@code core}, or null off a network or a level. */
    @Nullable
    private ProphetContext context(final MainframeBlockEntity core, final IIqlView caller, final int rowLimit) {
        if (core.networkUuid() == null || !(core.getLevel() instanceof ServerLevel level)) {
            return null;
        }
        return new ProphetContext(this, core, level, mind(core), version(core), IqlEngine.actorNow(), caller,
                rowLimit);
    }

    /* The version of the engine {@code core} runs, or empty for none. */
    private String version(final MainframeBlockEntity core) {
        return core.installedEngines().getOrDefault(def().program(), "");
    }

    /*
     * The statement in the language's core, its tables of the engine's own read first; a view or a procedure made
     * from a session in a catalogue is that catalogue's own, and one open read only makes nothing.
     */
    private IqlEngine.Outcome core(final ProphetContext ctx, final String statement) {
        final IqlDefinition definition = definitionOf(statement);
        final ProphetEstate.Catalogue session = ctx.estate().session(ctx.actor());
        final boolean defines = definition != null && definition.verb() != IqlDefinition.Verb.EXEC;
        if (defines && session != null && session.mode() == ProphetEstate.OpenMode.READ_ONLY) {
            return fail(ProphetDbTexts.READ_ONLY.with(session.name()));
        }
        // Its views and procedures are PL/IQL's, which it has had since its first version.
        final IqlEngine.Outcome outcome = new IqlEngine(ctx.core(), ctx.caller(), ctx.rowLimit(), true)
                .withTables(tablesOf(ctx)).run(statement);
        if (outcome.ok() && defines) {
            final String key = ProphetEstate.Catalogue.key(definition.objectType(), definition.name());
            if (definition.verb() == IqlDefinition.Verb.CREATE && session != null) {
                session.objects().add(key);
                ctx.save();
            } else if (definition.verb() == IqlDefinition.Verb.DROP) {
                for (final ProphetEstate.Catalogue catalogue : ctx.estate().catalogues()) {
                    catalogue.objects().remove(key);
                }
                ctx.save();
            }
        }
        return outcome;
    }

    /*
     * PL/IQL run: a procedure made, in the place of one of its name only once the new one is taken, so a refused or
     * misread one leaves the old as it was; a block's statements or a call run in order, stopping at the first that
     * fails.
     */
    private IqlEngine.Outcome plIql(final ProphetContext ctx, final PlIql.Translated pl) {
        if (pl.kind() == PlIql.Translated.Kind.PROCEDURE) {
            return core(ctx, pl.statements().getFirst());
        }
        IqlEngine.Outcome last = ok(ProphetDbTexts.PLIQL_DONE.text());
        for (int i = 0; i < pl.statements().size(); i++) {
            last = query(ctx.core(), ctx.caller(), pl.statements().get(i), ctx.rowLimit());
            if (!last.ok()) {
                return fail(ProphetDbTexts.PLIQL_STOPPED.with(i + 1, last.said()));
            }
        }
        return pl.statements().size() == 1 ? last : ok(ProphetDbTexts.PLIQL_DONE.text());
    }

    /* A QUERY of the stock as it was, refused on a version without it or for a moment the log does not reach. */
    private IqlEngine.Outcome flashback(final ProphetContext ctx, final ProphetFlashback.Rewritten past) {
        if (!ctx.has(ProphetFeature.FLASHBACK_QUERY)) {
            return ctx.notEnabled(ProphetFeature.FLASHBACK_QUERY);
        }
        final long now = ctx.level().getGameTime();
        final long reach = ProphetFlashback.beyondReach(ctx.core(), now, past.ticksAgo());
        if (reach >= 0) {
            return fail(ProphetDbTexts.SNAPSHOT_TOO_OLD.with(reach / TICKS_PER_MINUTE));
        }
        return new IqlEngine(ctx.core(), ctx.caller(), ctx.rowLimit(), true)
                .withTables(tablesOf(ctx, past.ticksAgo())).run(past.statement());
    }

    /* The definition {@code statement} makes, drops or runs, or null for any other statement. */
    @Nullable
    private static IqlDefinition definitionOf(final String statement) {
        try {
            return IqlDefinitionParser.tryParse(statement);
        } catch (final RuntimeException unread) {
            return null;
        }
    }

    /*
     * A computer's view of {@code core} made only when something is read or done through it: a tick that refreshes
     * nothing makes none.
     */
    private static IIqlView lazyView(final MainframeBlockEntity core, final ServerLevel level) {
        final Supplier<IIqlView> made = Suppliers.memoize(() -> IqlEngine.viewOf(new ServerCliComputer(core, level)));
        return new IIqlView() {
            @Override
            public List<ICliComputer.StoredItem> queryObject(final String object, final IIqlCondition where,
                                                             final String server, final int limit) {
                return made.get().queryObject(object, where, server, limit);
            }

            @Override
            public IqlTable queryTable(final String object, final IIqlCondition where, final String server,
                                       final int limit, final String orderBy, final boolean descending) {
                return made.get().queryTable(object, where, server, limit, orderBy, descending);
            }

            @Override
            public Text tableProblem(final String object) {
                return made.get().tableProblem(object);
            }

            @Override
            public ICliComputer.OpResult execute(final IqlOperation operation) {
                return made.get().execute(operation);
            }

            @Override
            public ICliComputer.OpResult request(final IIqlRequest request) {
                return made.get().request(request);
            }

            @Override
            public ICliComputer.OpResult setRedstone(final IqlRedstoneStatement statement, final String by) {
                return made.get().setRedstone(statement, by);
            }

            @Override
            public NodeUuid node() {
                return made.get().node();
            }

            @Override
            public String origin() {
                return made.get().origin();
            }
        };
    }

    /* Asks for what a state lacks, at most a batch at a time, and counts it as on its way until it settles. */
    private void keepUp(final MainframeBlockEntity core, final ProphetMind mind, final String item,
                        final long lacking, final long now) {
        final StorageKey key = mind.key(item);
        final long amount = Math.min(lacking, mind.maxBatch());
        final AtomicReference<INetworkOperation> started = new AtomicReference<>();
        // Settled, the craft leaves what the Mainframe saves too, or a reload would take it for one still on its way.
        final INetworkOperation operation = key == null || amount <= 0 ? null
                : core.networkOperations().craft(CraftRequest.of(key, amount, true, ASKER, () -> {
                    settled(core, mind, item, amount, started.get());
                    save(core, mind);
                }));
        started.set(operation);
        if (operation == null) {
            mind.states().cannotHold(item, now, RETRY_TICKS);
            mind.reacted(now, item, ProphetTexts.NOTHING_MAKES.with(key == null ? Text.literal(item)
                    : GameText.of(key.displayName())));
            return;
        }
        mind.states().started(item, amount);
        mind.started(item, operation);
        if (operation.isDone()) {
            // It settled before it could be noted, so the settle callback found nothing to close.
            mind.ended(item, operation);
        } else {
            mind.flying(operation.operationId(), item, amount);
        }
        mind.reacted(now, item, ProphetTexts.ASKED_FOR.with(amount, GameText.of(key.displayName()),
                ShortId.of(operation.operationId().toString())));
    }

    /*
     * Work set going for a state settled. What it made arrives; work that made nothing at all (no way to make it
     * from what the network holds) leaves the state unable to hold until something changes, rather than asking again
     * each time the network moves.
     */
    private static void settled(final MainframeBlockEntity core, final ProphetMind mind, final String item,
                                final long amount, @Nullable final INetworkOperation operation) {
        // Only what the work made is on its way into the network; an operation of no count made all it was asked.
        final long made = operation instanceof PendingCraftOperation pending
                ? pending.delivered() == null ? 0L : pending.delivered().delivered()
                : operation instanceof NetworkCraftOperation craft ? craft.delivered() : amount;
        mind.states().settled(item, amount, made, core.networkIndex().version());
        if (operation != null) {
            mind.ended(item, operation);
            mind.landed(operation.operationId());
        }
        if (made <= 0) {
            mind.states().cannotHold(item, core.getLevel() == null ? 0L : core.getLevel().getGameTime(),
                    RETRY_TICKS);
        }
    }

    /*
     * Settles the crafts read back from the save that are done or gone: a craft resumed after a reload no longer calls
     * back. One gone was finished as it was resumed, or could not be, and what it made is in the count already.
     * Whether it settled any.
     */
    private static boolean landResumed(final MainframeBlockEntity core, final ProphetMind mind) {
        boolean landed = false;
        for (final Map.Entry<UUID, ProphetMind.Flying> entry : mind.resumed().entrySet()) {
            final INetworkOperation operation = core.findOperation(entry.getKey());
            if (operation != null && !operation.isDone()
                    || operation == null && stillCrafting(core, mind.key(entry.getValue().item()))) {
                continue;
            }
            final long made = operation instanceof NetworkCraftOperation craft ? craft.delivered() : 0L;
            mind.states().settled(entry.getValue().item(), entry.getValue().asked(), made,
                    core.networkIndex().version());
            mind.landed(entry.getKey());
            landed = true;
        }
        return landed;
    }

    /*
     * Whether a craft of {@code key} it asked for is under way: one resumed after a reload comes back under a new id.
     */
    private static boolean stillCrafting(final MainframeBlockEntity core, @Nullable final StorageKey key) {
        if (key == null) {
            return false;
        }
        for (final INetworkOperation operation : core.liveOperations()) {
            if (itsCraft(operation, key)) {
                return true;
            }
        }
        return false;
    }

    /* How much of {@code key} the crafts it asked for and still running have yet to bring. */
    private static long onItsWay(final MainframeBlockEntity core, final StorageKey key) {
        long coming = 0L;
        for (final INetworkOperation operation : core.liveOperations()) {
            if (itsCraft(operation, key)) {
                final OperationRecord live = operation.liveRecord();
                coming += Math.max(0L, live.requested() - (operation instanceof NetworkCraftOperation craft
                        ? craft.delivered() : live.moved()));
            }
        }
        return coming;
    }

    /*
     * Whether {@code operation} is a craft of {@code key} it asked for that is under way: at work, still being planned,
     * or read back from the save and waiting to be planned again. Taken for gone while it was planned, what it is to
     * bring would be asked for a second time.
     */
    private static boolean itsCraft(final INetworkOperation operation, final StorageKey key) {
        return ComputingOperations.CRAFT.equals(operation.typeId()) && ASKER.equals(operation.askedBy())
                && !operation.isDone() && key.equals(operation.liveRecord().key());
    }

    /* Runs what a watch says: CRAFT item TO n makes up to that level; anything else is a statement. */
    private void fire(final MainframeBlockEntity core, final ServerLevel level, final ProphetMind mind,
                      final ProphetStates.Reaction reaction, final long now) {
        final String[] words = reaction.action().strip().split("\\s+");
        final int number = (int) reaction.amount();
        final int last = words.length - 1;
        if (words.length >= 4 && words[0].equalsIgnoreCase("CRAFT") && words[last - 1].equalsIgnoreCase("TO")) {
            // The item is every word between CRAFT and TO, named as a KEEP names it.
            final StorageKey key = ProphetNames.find(String.join(" ", List.of(words).subList(1, last - 1)),
                    preferred(core)).key();
            final long target = digits(words[last]);
            // What its own crafts still have on the way counts as there, or a watch fired again overshoots the level.
            final long lacking = key == null || target < 0 ? 0L
                    : target - core.networkIndex().grossAvailable(key, null) - onItsWay(core, key);
            if (lacking <= 0) {
                mind.reacted(now, "", ProphetTexts.NOTHING_TO_DO.with(number));
                return;
            }
            final long amount = Math.min(lacking, mind.maxBatch());
            final INetworkOperation operation = core.networkOperations().craft(CraftRequest.of(key, amount, true,
                    ASKER, null));
            mind.reacted(now, "", operation == null
                    ? ProphetTexts.WATCH_REFUSED.with(number, ProphetTexts.NOTHING_MAKES.with(
                            GameText.of(key.displayName())))
                    : ProphetTexts.WATCH_FIRED.with(number, ProphetTexts.ASKED_FOR.with(amount,
                            GameText.of(key.displayName()), ShortId.of(operation.operationId().toString()))));
            return;
        }
        final IqlEngine.Outcome outcome = query(core, IqlEngine.viewOf(new ServerCliComputer(core, level)),
                reaction.action(), ACTION_ROWS);
        mind.reacted(now, "", (outcome.ok() ? ProphetTexts.WATCH_FIRED : ProphetTexts.WATCH_REFUSED)
                .with(number, outcome.said()));
    }

    private IqlEngine.Outcome listed(final ProphetMind mind) {
        final List<List<Text>> rows = new ArrayList<>();
        final List<ICliComputer.StoredItem> lines = new ArrayList<>();
        for (final ProphetStates.KeepState keep : mind.states().keeps()) {
            final Text last = mind.lastReaction(keep.item());
            rows.add(List.of(Text.literal(written(keep)), ProphetTexts.status(keep.status()),
                    Text.literal(Long.toString(keep.held())), Text.literal(Long.toString(keep.inFlight())),
                    last == null ? Text.EMPTY : last));
            lines.add(new ICliComputer.StoredItem(Text.literal(written(keep)), keep.held(),
                    ProphetTexts.status(keep.status())));
        }
        for (final ProphetStates.WatchState watch : mind.states().watches()) {
            rows.add(List.of(Text.literal(written(watch)), ProphetTexts.status(watch.status()), Text.EMPTY,
                    Text.EMPTY, Text.EMPTY));
            lines.add(new ICliComputer.StoredItem(Text.literal(written(watch)), watch.fired(),
                    ProphetTexts.status(watch.status())));
        }
        return new IqlEngine.Outcome(true, ProphetTexts.LISTED.with(mind.states().keeps().size(),
                mind.states().watches().size()), lines, new IqlTable(COLUMNS, rows));
    }

    /* How a state's chip is coloured: held, at work, in trouble, or waiting. */
    private static byte tone(final ProphetStates.Status status) {
        return switch (status) {
            case HOLDING -> StateRow.TONE_GOOD;
            case WORKING, FIRED -> StateRow.TONE_WORKING;
            case CANNOT_HOLD, OVER -> StateRow.TONE_BAD;
            case NEW, ARMED -> StateRow.TONE_WAITING;
        };
    }

    private long held(final MainframeBlockEntity core, final ProphetMind mind, final String item) {
        final StorageKey key = mind.key(item);
        return key == null ? 0L : core.networkIndex().grossAvailable(key, null);
    }

    /** How a state is written, the item by its short name. */
    static String written(final ProphetStates.KeepState keep) {
        return keep.upper() == IProphetStatement.UNBOUNDED
                ? "KEEP " + shortName(keep.item()) + " >= " + keep.lower()
                : "KEEP " + shortName(keep.item()) + " BETWEEN " + keep.lower() + " AND " + keep.upper();
    }

    /** How a watch is written, the item by its short name. */
    static String written(final ProphetStates.WatchState watch) {
        return "WATCH " + shortName(watch.item()) + " " + watch.comparison().symbol() + " " + watch.threshold()
                + " DO " + watch.action();
    }

    /* An item's id as a player writes it: without the kind a stored key carries, nor the game's own namespace. */
    private static String shortName(final String item) {
        final String id = item.substring(item.indexOf(KIND_MARK) + 1);
        return id.startsWith(MINECRAFT) ? id.substring(MINECRAFT.length()) : id;
    }

    private static long digits(final String word) {
        try {
            return Long.parseLong(word.toLowerCase(Locale.ROOT));
        } catch (final NumberFormatException e) {
            return -1L;
        }
    }

    private static IqlEngine.Outcome ok(final Text said) {
        return new IqlEngine.Outcome(true, said, List.of());
    }

    private static IqlEngine.Outcome fail(final Text said) {
        return new IqlEngine.Outcome(false, said, List.of());
    }

    /* How the state statement that begins as {@code bad} does is written. */
    private static Text usageOf(final IProphetStatement.Malformed bad) {
        return (switch (bad.what()) {
            case IProphetStatement.BAD_WATCH -> ProphetTexts.USAGE_WATCH;
            case IProphetStatement.BAD_FORGET -> ProphetTexts.USAGE_FORGET;
            default -> ProphetTexts.USAGE_KEEP;
        }).text();
    }

    /* A name that stands for nothing known, or for several things, which are named for the player to pick from. */
    private static IqlEngine.Outcome unknown(final String name, final ProphetNames.Found found) {
        return fail(found.could().isEmpty() ? ProphetTexts.UNKNOWN_ITEM.with(name)
                : ProphetTexts.SEVERAL_ITEMS.with(name, String.join(", ", found.could())));
    }

    private ProphetMind mind(final MainframeBlockEntity core) {
        return minds.computeIfAbsent(core, mainframe -> ProphetMind.load(mainframe.engineData(def().program())));
    }

    /**
     * A state as the console lists it.
     *
     * @param item       the item's id
     * @param name       the item's name
     * @param written    the state as written
     * @param status     where it stands, in words
     * @param tone       how its chip is coloured: one of the {@code TONE_} constants
     * @param held       what the network held when last looked at
     * @param inFlight   what is on its way
     * @param lower      the bottom of its band
     * @param upper      the top of its band, or {@link IProphetStatement#UNBOUNDED}
     * @param last       the last thing done for it
     * @param samples    the levels seen lately, the oldest first
     * @param operations the Operations set going for it lately, each with where it stands
     */
    public record StateRow(String item, Text name, String written, Text status, byte tone, long held, long inFlight,
                           long lower, long upper, Text last, List<ProphetStates.Sample> samples,
                           List<Text> operations) {

        public static final byte TONE_GOOD = 0;
        public static final byte TONE_WORKING = 1;
        public static final byte TONE_BAD = 2;
        public static final byte TONE_WAITING = 3;
    }

    /**
     * A watch as the console lists it.
     *
     * @param number  its number
     * @param written the watch as written
     * @param fired   whether it fired and waits for its condition to stop
     * @param armed   whether it waits for its condition
     * @param times   how many times it fired
     */
    public record WatchRow(int number, String written, boolean fired, boolean armed, int times) {
    }

    /**
     * Something it did.
     *
     * @param at   the game time
     * @param what what it did
     */
    public record ReactionRow(long at, Text what) {
    }

    /**
     * How it looks and reacts.
     *
     * @param interval how often it looks, in ticks
     * @param maxBatch the most it asks for in one craft
     * @param reacting whether it reacts at all
     */
    public record Settings(int interval, long maxBatch, boolean reacting) {
    }
}
