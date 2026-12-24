/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.MultiStagePattern;
import dev.jstech.computers.crafting.NetworkMultiStageOperation;
import dev.jstech.computers.crafting.NetworkProcessingOperation;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.MemberRuns;
import dev.jstech.computers.operation.NetworkInsertOperation;
import dev.jstech.computers.operation.NetworkSelectOperation;
import dev.jstech.computers.operation.NetworkUpdateOperation;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IIqlView;
import dev.jstech.computers.program.iql.IqlReader;
import dev.jstech.computers.program.iql.IqlRunStatement;
import dev.jstech.computers.program.iql.IqlScript;
import dev.jstech.computers.program.iql.IqlWait;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.trace.TracePoints;
import dev.jstech.computers.workshop.UpdateRequest;
import dev.jstech.core.jstechseries.operation.IOperationArgs;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.OperationType;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The network's Network Operations Service: the one door through which anything asks the network to do work.
 *
 * <p>The Network Interactor, the terminals, the buses, the gateways, the Crafting Manager, the programs and the
 * network's language all come in here, and never to the Mainframe's Operations core directly. The door hands each
 * request to the engine running on the Mainframe, which decides how to do it; the core then does it. Computers bind
 * to the network, not to an engine, so changing the engine changes nothing for them.
 *
 * <p>The contract has three levels. The network level is always there, engine or not: what the network holds and
 * where, its computers, its recipes, its Operations, its Mainframe, its watches, its locks and its maintenance; it
 * is read where it lives, not through here. The engine level is the verbs of {@link EngineVerb}, which every engine
 * answers. The extras are the {@link EngineCapability capabilities} an engine may offer on top. The mod's own
 * programs use the first two levels only, so they work the same with any engine.
 *
 * <p>With no engine running, the verbs that only move what is there still work, straight through the core;
 * crafting, a craft's plan, the language and an update are refused with {@link #UNAVAILABLE}.
 */
@TextHolder
public final class NetworkOperationsService {

    private final MainframeBlockEntity core;

    /** What a network with no engine running answers to a request only an engine can plan. */
    public static final TextKey UNAVAILABLE =
            TextKey.of("jsc.engine.unavailable", "Network Operations Service unavailable");
    /* The statement of a script that cannot be read, and why. */
    private static final TextKey UNREADABLE =
            TextKey.of("jsc.engine.script.unreadable", "syntax error in '%s': %s");
    /* The most letters of a statement that what is said of it names it by. */
    private static final int MOST_NAMED = 120;

    /**
     * What the verbs that only move what is there do with no engine running: the defaults of {@link INetworkEngine},
     * so the work is written once and the engine path and the no-engine path cannot drift apart.
     */
    private static final INetworkEngine CORE_VERBS = new CoreVerbs();

    public NetworkOperationsService(final MainframeBlockEntity core) {
        this.core = core;
    }

    /** The engine running on the Mainframe, or {@code null} when none is and the network has no engine. */
    @Nullable
    public INetworkEngine engine() {
        return core.runningEngine();
    }

    /** Whether the network does {@code verb} now. */
    public boolean serves(final EngineVerb verb) {
        return verb.transfer() || engine() != null;
    }

    /** Why the network refuses {@code verb} now, or {@code null} when it does it. */
    @Nullable
    public Text refusal(final EngineVerb verb) {
        return serves(verb) ? null : UNAVAILABLE.text();
    }

    /** Takes {@code demand} of {@code key} from anywhere in the network's storage into {@code to}. */
    @Nullable
    public NetworkSelectOperation pull(final StorageKey key, final long demand, final IDataSink to,
                                       final String label) {
        return pull(key, demand, to, label, null);
    }

    /** Takes {@code demand} of {@code key} into {@code to}; from the servers in {@code from} only, when given. */
    @Nullable
    public NetworkSelectOperation pull(final StorageKey key, final long demand, final IDataSink to,
                                       final String label, @Nullable final Set<NodeUuid> from) {
        final INetworkEngine engine = engine();
        if (engine != null) {
            return planned(engine.pull(core, key, demand, to, label, from));
        }
        return CORE_VERBS.pull(core, key, demand, to, label, from);
    }

    /** Puts {@code amount} of {@code key} into the network's storage. */
    @Nullable
    public NetworkInsertOperation push(final StorageKey key, final long amount, final String label) {
        final INetworkEngine engine = engine();
        return engine != null ? planned(engine.push(core, key, amount, label))
                : CORE_VERBS.push(core, key, amount, label);
    }

    /**
     * The same, kept here or not at all, never handed on to a federated network: what another network sends or gives
     * back, so two networks with no room never pass the same items between them.
     */
    @Nullable
    public NetworkInsertOperation pushHere(final StorageKey key, final long amount, final String label) {
        return core.submitNetworkInsert(key, amount, label, false);
    }

    /** Moves {@code demand} of {@code key} from the servers in {@code from} into {@code to}. */
    @Nullable
    public NetworkSelectOperation move(final StorageKey key, final long demand, final IDataSink to,
                                       final String label, final Set<NodeUuid> from) {
        final INetworkEngine engine = engine();
        return engine != null ? planned(engine.move(core, key, demand, to, label, from))
                : CORE_VERBS.move(core, key, demand, to, label, from);
    }

    /** Sends {@code demand} of {@code key} out of the network into {@code to}: an outside inventory, or nothing. */
    @Nullable
    public NetworkSelectOperation export(final StorageKey key, final long demand, final IDataSink to,
                                         final String label) {
        final INetworkEngine engine = engine();
        return engine != null ? planned(engine.export(core, key, demand, to, label))
                : CORE_VERBS.export(core, key, demand, to, label);
    }

    /** Destroys {@code demand} of {@code key}, read out of storage into {@code destroying}: a DROP, as the log says. */
    @Nullable
    public NetworkSelectOperation drop(final StorageKey key, final long demand, final IDataSink destroying,
                                       final String label) {
        final INetworkEngine engine = engine();
        return engine != null ? planned(engine.drop(core, key, demand, destroying, label))
                : CORE_VERBS.drop(core, key, demand, destroying, label);
    }

    /** Fills a held container, through {@code to}, with {@code demand} of {@code key}. */
    @Nullable
    public NetworkSelectOperation fill(final StorageKey key, final long demand, final IDataSink to,
                                       final String label) {
        final INetworkEngine engine = engine();
        return engine != null ? planned(engine.fill(core, key, demand, to, label))
                : CORE_VERBS.fill(core, key, demand, to, label);
    }

    /** Makes what {@code request} asks for; refused, with nothing started, when no engine is running. */
    @Nullable
    public INetworkOperation craft(final CraftRequest request) {
        final INetworkEngine engine = engine();
        return engine == null ? null : chose(planned(engine.craft(core, request)));
    }

    /** Runs one machine recipe; refused when no engine is running. */
    @Nullable
    public NetworkProcessingOperation process(final ProcessingPattern pattern, final long demand,
                                              final String label) {
        final INetworkEngine engine = engine();
        return engine == null ? null : chose(planned(engine.process(core, pattern, demand, label)));
    }

    /** Runs one multi-stage recipe; refused when no engine is running. */
    @Nullable
    public NetworkMultiStageOperation pipeline(final MultiStagePattern pattern, final long demand,
                                               final String label) {
        final INetworkEngine engine = engine();
        return engine == null ? null : chose(planned(engine.pipeline(core, pattern, demand, label)));
    }

    /**
     * Changes an item the network holds with a personal-use card of the computer that asks; refused, with nothing
     * started, when no engine is running, as a craft is.
     */
    @Nullable
    public NetworkUpdateOperation update(final UpdateRequest request) {
        final INetworkEngine engine = engine();
        return engine == null ? null : planned(engine.update(core, request));
    }

    /**
     * Gives a request of another mod's kind of Operation to a machine of the network: the one named
     * {@code machine}, by its name on the network or its position, or the least busy able one when that is empty.
     * The machine does the work, so no engine is needed; the request waits for a queue like any other.
     */
    public <T extends IOperationArgs> MemberRuns.Outcome run(final OperationType<T> type, final T args,
                                                             final String machine,
                                                             final OperationPriority priority) {
        return MemberRuns.run(core, type, args, machine, priority);
    }

    /** Gives out the request a {@code RUN} statement writes, read as its kind says its requests are written. */
    public MemberRuns.Outcome run(final IqlRunStatement statement) {
        return MemberRuns.run(core, statement);
    }

    /** How the running engine plans a craft before anything is made, or {@code null} when no engine is running. */
    @Nullable
    public ICraftPlanning planner() {
        final INetworkEngine engine = engine();
        return engine == null ? null : engine.planner(core);
    }

    /** Runs a statement in the running engine's dialect for {@code caller}; refused when no engine is running. */
    public IqlEngine.Outcome query(final IIqlView caller, final String statement, final int rowLimit) {
        final INetworkEngine engine = engine();
        if (engine == null) {
            return new IqlEngine.Outcome(false, UNAVAILABLE.text(), List.of());
        }
        core.notePlanned();
        if (!(core.getLevel() instanceof ServerLevel level)) {
            return engine.query(core, caller, statement, rowLimit);
        }
        TracePoints.statementStarting(level, core.networkUuid(), statement);
        final IqlEngine.Outcome outcome = engine.query(core, caller, statement, rowLimit);
        TracePoints.statementCompleted(level, core.networkUuid(), statement, outcome.rows().size(), outcome.said());
        return outcome;
    }

    /**
     * Runs {@code text}, however many statements it holds, for {@code caller}, as a studio runs a script: one
     * statement after another, each read by the running engine and answered, up to the first the network refuses. What
     * a prompt, a file, a program and a studio hand over is all read by this one rule.
     *
     * <p>Several are looked over before any of them runs, so a mistake in the third stops the run before the first two
     * have moved anything; the answer then is that one statement's alone. Empty for a text with no statement in it.
     */
    public List<Answered> script(final IIqlView caller, final String text, final int rowLimit) {
        final List<String> statements = statementsOf(text);
        // One statement of one line is refused by the engine in its own words; of anything longer the place is named.
        if (statements.size() > 1 || !statements.isEmpty() && statements.getFirst().indexOf('\n') >= 0) {
            final Text wrong = misread(statements, false);
            if (wrong != null) {
                return List.of(new Answered(false, new IqlEngine.Outcome(false, wrong, List.of())));
            }
        }
        final List<Answered> answers = new ArrayList<>(statements.size());
        for (final String statement : statements) {
            final IqlEngine.Outcome outcome = query(caller, statement, rowLimit);
            answers.add(new Answered(true, outcome));
            if (!outcome.ok()) {
                break;
            }
        }
        return answers;
    }

    /**
     * Which statement of {@code statements} the running engine cannot read, and why, or {@code null} when it reads
     * every one, or none runs to say.
     *
     * @param body whether they are the body of a job, a procedure or a trigger, which alone a WAIT pauses
     */
    @Nullable
    public Text misread(final List<String> statements, final boolean body) {
        final INetworkEngine engine = engine();
        if (engine == null) {
            return null;
        }
        for (final String statement : statements) {
            if (!body && IqlWait.isWait(statement)) {
                return UNREADABLE.with(inShort(statement), IqlEngine.WAIT_ONLY_IN_BODIES.text());
            }
            if (engine.unreadable(statement) != null) {
                final IqlReader.Misread wrong = IqlReader.misread(statement, engine::unreadable);
                return UNREADABLE.with(inShort(wrong.where()), wrong.why());
            }
        }
        return null;
    }

    /**
     * The statements {@code text} holds, cut as {@link IqlScript} cuts a script: at its semicolons, and at the ends of
     * its lines where the running engine reads every line as a statement.
     */
    public List<String> statementsOf(final String text) {
        final INetworkEngine engine = engine();
        final List<String> statements = new ArrayList<>();
        for (final IqlScript.Statement statement : IqlScript.split(text,
                line -> engine != null && engine.unreadable(line) == null)) {
            statements.add(statement.text());
        }
        return statements;
    }

    /**
     * What a statement of a script came to.
     *
     * @param ran     whether it was given to the engine to run; false for the one that stopped the script as it was
     *                looked over, when nothing of it ran
     * @param outcome what it answered, or which statement could not be read and why
     */
    public record Answered(boolean ran, IqlEngine.Outcome outcome) {
    }

    /* A statement on one line and not too long, to be named in what is said of it. */
    private static String inShort(final String statement) {
        final String line = statement.strip().replaceAll("\\s+", " ");
        return line.length() <= MOST_NAMED ? line : line.substring(0, MOST_NAMED) + "...";
    }

    /* Tells a trace how the engine chose to make what a craft asks for. */
    @Nullable
    private <T extends INetworkOperation> T chose(@Nullable final T operation) {
        if (operation != null && core.getLevel() instanceof ServerLevel level) {
            TracePoints.planChosen(level, core.networkUuid(), operation);
        }
        return operation;
    }

    /** Counts a request the engine took on, for the plans the network's services show for today. */
    @Nullable
    private <T> T planned(@Nullable final T operation) {
        if (operation != null) {
            core.notePlanned();
        }
        return operation;
    }

    /* An engine with nothing of its own: only the default verbs are ever asked of it. */
    private static final class CoreVerbs implements INetworkEngine {

        @Override
        public EngineDef def() {
            throw new UnsupportedOperationException("The core verbs are not an engine that can be chosen");
        }

        @Override
        public IqlEngine.Outcome query(final MainframeBlockEntity core, final IIqlView caller,
                                       final String statement, final int rowLimit) {
            throw new UnsupportedOperationException("The core verbs have no language");
        }
    }
}
