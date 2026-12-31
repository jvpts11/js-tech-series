/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.advancement.MachineOperators;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.DatabaseTexts;
import dev.jstech.computers.database.EngineMessages;
import dev.jstech.computers.database.EngineVoice;
import dev.jstech.computers.database.ItemTableVerbs;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.database.SystemTables;
import dev.jstech.computers.engine.INetworkEngine;
import dev.jstech.computers.machine.IqlTables;
import dev.jstech.computers.machine.ItemNames;
import dev.jstech.computers.operation.MemberRuns;
import dev.jstech.computers.operation.OperationStatements;
import dev.jstech.computers.neural.IqlAiRunner;
import dev.jstech.computers.integration.ForeignRequests;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IIqlCondition;
import dev.jstech.computers.program.iql.IIqlRequest;
import dev.jstech.computers.program.iql.IIqlView;
import dev.jstech.computers.program.iql.IqlBusStatement;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlDefinitionParser;
import dev.jstech.computers.program.iql.IqlError;
import dev.jstech.computers.program.iql.IqlFederatedMove;
import dev.jstech.computers.program.iql.IqlOperation;
import dev.jstech.computers.program.iql.IqlParseResult;
import dev.jstech.computers.program.iql.IqlParser;
import dev.jstech.computers.program.iql.IqlPlace;
import dev.jstech.computers.program.iql.IqlRedstoneStatement;
import dev.jstech.computers.program.iql.IqlRowCount;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.program.iql.IqlVerb;
import dev.jstech.computers.program.iql.IqlWait;
import dev.jstech.computers.program.iql.ProcedureParams;
import dev.jstech.computers.program.iql.query.ITableSource;
import dev.jstech.computers.program.iql.query.IVectorSearch;
import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.computers.program.iql.query.IqlSelect;
import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import dev.jstech.computers.program.iql.query.QueryError;
import dev.jstech.computers.program.iql.query.QueryEvaluator;
import dev.jstech.computers.program.iql.query.QueryParser;
import dev.jstech.computers.program.iql.query.QueryReads;
import dev.jstech.computers.program.iql.query.QueryTable;
import dev.jstech.computers.program.iql.query.RowParser;
import dev.jstech.computers.supercomputer.ParallelQueries;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedRequests;
import dev.jstech.computers.wan.FederatedSends;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The runtime of the network's language, as an engine that speaks it runs it: it takes a statement and either runs
 * it as an immediate action/query (through the two-method view it is handed) or, for a Layer-2 statement,
 * stores/runs a saved object against the Mainframe's catalog. CREATE/DROP touch the catalog; EXEC runs a procedure's
 * statements in order, stopping at the first error (the chosen default); a QUERY whose object is a view name runs
 * the saved query. Touching the catalog needs an engine that keeps views and procedures; ad-hoc actions do not.
 */
@TextHolder
public final class IqlEngine {

    private final MainframeBlockEntity mainframe;
    private final IIqlView computer;
    /** The most rows a read with no LIMIT of its own answers; none for a view whose rows are narrowed after it. */
    private int queryRowLimit;
    /** Whether the engine running this keeps views and procedures; one that does not refuses Layer 2. */
    private final boolean savedObjects;
    /** Why it keeps none, when that is because its setup left them out; empty otherwise. */
    private Text objectsLeftOut = Text.EMPTY;
    /** How many more statements the request being run may run, its procedures' and views' included. */
    private int statementsLeft;
    /** Whether a request is being run, so a statement that runs another does not start the count again. */
    private boolean running;
    /** Tables of the running engine's own, read before the network's: a copy, the stock as it was. */
    @Nullable
    private ITableSource ownTables;
    /** How many views are being read after a FROM now, one inside another, so one that reads itself ends. */
    private int viewsDeep;
    /**
     * What each view the query being run names gave, by the database in use and the view: read once a query, so views
     * that each name another twice are not run twice as often at every step.
     */
    private final Map<String, QueryTable> viewsRead = new HashMap<>();

    private static final int RECURSION_GUARD = 32;
    /*
     * The most statements one request runs. Depth alone does not bound the work: thirty procedures each running the
     * next one twice are thirty deep and run two billion statements, all on the server's thread.
     */
    private static final int MOST_STATEMENTS = 4_096;
    /* The column the network's tables name their items in. */
    private static final String ITEM_COLUMN = "item";
    /* The columns a COUNT of an item answers in, as the items table names them. */
    private static final List<String> COUNT_COLUMNS = List.of(ITEM_COLUMN, "qty");
    /* The columns the items of a network beyond this one are read in: by the name shown, and how many. */
    private static final List<String> ELSEWHERE_COLUMNS = List.of("name", "qty");
    /* The columns of those tables that hold what something is called, which is text even when it reads as a number. */
    private static final Set<String> NAME_COLUMNS = Set.of("name", "server", "owner", "where", "machine", "disk",
            "recipe", "event", "database", "team", "con_name", "mainframe", "network", "id", "tag");

    private static final TextKey TOO_DEEP = TextKey.of("jsc.service.iql.too_deep",
            "IQL recursion too deep (a procedure, a view or a trigger running itself?)");
    private static final TextKey TOO_MANY = TextKey.of("jsc.service.iql.too_many",
            "IQL stopped after %s statements for one request (procedures running others too many times?)");
    private static final TextKey SYNTAX = TextKey.of("jsc.service.iql.syntax", "syntax: %s");
    private static final TextKey NO_SAVED_OBJECTS = TextKey.of("jsc.service.iql.no_saved_objects",
            "the network's engine keeps no views or procedures");
    private static final TextKey GUARD_NOT_MET =
            TextKey.of("jsc.service.iql.guard_not_met", "the IF did not hold, so the %s was not run");
    /* A network beyond this one is read as its items, never its other tables. */
    private static final TextKey ELSEWHERE_ITEMS = TextKey.of("jsc.service.iql.elsewhere_items",
            "a network beyond this one is read as its items, QUERY items ON ..., and a federated one as its computers "
                    + "too, QUERY hosts ON NETWORK 'name'");
    /** Why a job is not made: jobs are the Automation Engine's, whichever engine plans the network's work. */
    public static final TextKey JOBS_NEED_AUTOMATION = TextKey.of("jsc.service.iql.jobs_need_automation",
            "jobs are kept by the Automation Engine; install it on the Mainframe first");
    /* A view after a FROM whose statement reads nothing, such as a CRAFT: there is no table to give. */
    private static final TextKey VIEW_GIVES_NO_ROWS = TextKey.of("jsc.service.iql.view_gives_no_rows",
            "the view %s runs a statement that reads no rows, so it cannot stand after FROM");
    private static final TextKey CREATED = TextKey.of("jsc.service.iql.created", "%s %s created");
    private static final TextKey NO_SUCH_OBJECT = TextKey.of("jsc.service.iql.no_such_object", "no %s named %s");
    private static final TextKey DROPPED = TextKey.of("jsc.service.iql.dropped", "%s %s dropped");
    private static final TextKey NO_PROCEDURE = TextKey.of("jsc.service.iql.no_procedure", "no procedure named %s");
    private static final TextKey PROCEDURE_STOPPED = TextKey.of("jsc.service.iql.procedure_stopped",
            "procedure %s stopped at statement %s: %s");
    private static final TextKey JOB_STOPPED = TextKey.of("jsc.service.iql.job_stopped",
            "the job %s stopped at statement %s: %s");
    private static final TextKey PROCEDURE_RAN_ONE =
            TextKey.of("jsc.service.iql.procedure_ran_one", "procedure %s ran %s statement");
    private static final TextKey PROCEDURE_RAN_MANY =
            TextKey.of("jsc.service.iql.procedure_ran_many", "procedure %s ran %s statements");
    private static final TextKey UNKNOWN_THING = TextKey.of("jsc.service.iql.unknown_thing",
            "nothing is called %s");
    private static final TextKey PROCEDURE_WAITING = TextKey.of("jsc.service.iql.procedure_waiting",
            "procedure %s ran %s statements and waits %s seconds before the rest");
    private static final TextKey PROCEDURE_WAITING_ON = TextKey.of("jsc.service.iql.procedure_waiting_on",
            "procedure %s ran %s statements and waits for its WAIT before the rest");
    private static final TextKey TOO_MANY_WAITING = TextKey.of("jsc.service.iql.too_many_waiting",
            "too many procedures are waiting on this Mainframe already");
    /** What a WAIT outside a body answers. */
    public static final TextKey WAIT_ONLY_IN_BODIES = TextKey.of("jsc.service.iql.wait_only_in_bodies",
            "WAIT pauses a procedure, a trigger or a job: here it has nothing to pause");
    /* Who a statement of a job is run for, before the job's name. */
    private static final String JOB_ACTOR = "job:";
    /* The most rows a statement shows that runs on after a WAIT, with nobody reading it. */
    private static final int GO_ON_ROWS = 4_096;
    private static final long TICKS_PER_SECOND = 20L;

    /* The job whose body is running now, on the server's thread, so what it sets on a bus is marked with its name. */
    private static final ThreadLocal<String> RUNNING_JOB = new ThreadLocal<>();
    /* The session of its own a program types in, on the server's thread; none for a player at a terminal. */
    private static final ThreadLocal<String> SESSION = new ThreadLocal<>();
    /*
     * The last Operation the body running now started, on the server's thread, which {@code @last} names inside it;
     * empty while it has started none, and none set outside a body.
     */
    private static final ThreadLocal<String> BODY_LAST = new ThreadLocal<>();
    /* What stands between who a statement is run for and the session it is run in. */
    private static final char IN_SESSION = '#';

    public IqlEngine(final MainframeBlockEntity mainframe, final IIqlView computer, final int queryRowLimit,
                     final boolean savedObjects) {
        this.mainframe = mainframe;
        this.computer = computer;
        this.queryRowLimit = queryRowLimit;
        this.savedObjects = savedObjects;
    }

    /**
     * The same engine for a network whose engine could keep views and procedures and was set up without them, which
     * says {@code why} instead of that it keeps none; an empty reason changes nothing.
     */
    public IqlEngine withoutObjects(final Text why) {
        this.objectsLeftOut = why;
        return this;
    }

    /**
     * Has a QUERY read the tables {@code own} answers by name before the network's own: an engine's tables of its own,
     * as a copy another network sent or the stock as it was.
     */
    public IqlEngine withTables(final ITableSource own) {
        this.ownTables = own;
        return this;
    }

    /**
     * Runs a QUERY in full as {@link #run} does, noting what it read on its way, as an EXPLAIN shows it; the reads are
     * null for a statement that is not one or does not run.
     */
    public Measured measure(final String statement) {
        if (!QueryParser.isFull(statement)) {
            return new Measured(Outcome.fail(SYNTAX.with(statement)), null, null);
        }
        final QueryReads reads = new QueryReads();
        // A view it reads may run statements of its own, which are counted as a request's are.
        this.statementsLeft = MOST_STATEMENTS;
        this.viewsRead.clear();
        try {
            final IqlSelect query = QueryParser.parse(statement, dialect());
            final QueryTable answer = QueryEvaluator.searchingBy(vectorsNow(), () -> new QueryEvaluator(tablesNow(),
                    Map.of(), this.queryRowLimit, this::furthestScan).run(query, reads));
            return new Measured(new Outcome(true, IqlRowCount.of(answer.rows().size()), List.of(), tableOf(answer)),
                    reads, answer);
        } catch (final QueryError wrong) {
            return new Measured(Outcome.fail(this.refused(wrong.said())), null, null);
        }
    }

    /**
     * A QUERY measured: what it answered, as a reader sees it and with its values typed, and what it read on the
     * way; the reads and the answer are null when it did not run.
     */
    public record Measured(Outcome outcome, @Nullable QueryReads reads, @Nullable QueryTable answer) {
    }

    /** A computer seen as what the engine needs: one way to read, one way to act. */
    public static IIqlView viewOf(final ICliComputer computer) {
        return new IIqlView() {
            @Override
            public List<ICliComputer.StoredItem> queryObject(final String object,
                                                             final IIqlCondition
                                                                     where,
                                                             final String server, final int limit) {
                return computer.queryObject(object, where, server, limit);
            }

            @Override
            public IqlTable queryTable(final String object, final IIqlCondition where, final String server,
                                       final int limit, final String orderBy, final boolean descending) {
                return computer.queryTable(object, where, server, limit, orderBy, descending);
            }

            @Override
            public Text tableProblem(final String object) {
                return computer.tableProblem(object);
            }

            @Override
            public ICliComputer.OpResult execute(final IqlOperation operation) {
                return computer.execute(operation);
            }

            @Override
            public ICliComputer.OpResult request(final IIqlRequest request) {
                return computer.request(request);
            }

            @Override
            public ICliComputer.OpResult setRedstone(final IqlRedstoneStatement statement, final String by) {
                return computer.setRedstone(statement, by);
            }

            @Override
            public long fileSize(final String path) {
                return computer.fileSize(path);
            }

            @Override
            public NodeUuid node() {
                return computer instanceof ServerCliShell shell ? shell.hostNode() : null;
            }

            @Override
            public String origin() {
                return computer instanceof ServerCliShell shell ? shell.originLabel() : "";
            }
        };
    }

    /**
     * The result of running a statement: a status, what it says, and (for a read) the result rows, both as the
     * prompt lists them and as the table's columns, which is what a studio's grid shows.
     *
     * @param said    what it says, in whatever language its reader reads
     * @param table   the read with every column of its table, or {@link IqlTable#NONE} for a statement that read none
     * @param scanned how many rows a QUERY scanned on its way, every table's together; 0 for anything else, and what
     *                makes a big query take its time
     */
    public record Outcome(boolean ok, Text said, List<ICliComputer.StoredItem> rows, IqlTable table, long scanned) {

        public Outcome(final boolean ok, final Text said, final List<ICliComputer.StoredItem> rows,
                       final IqlTable table) {
            this(ok, said, rows, table, 0L);
        }

        public Outcome(final boolean ok, final Text said, final List<ICliComputer.StoredItem> rows) {
            this(ok, said, rows, IqlTable.NONE, 0L);
        }

        /** What it says in English, the machine's language: what a program is handed and a log keeps. */
        public String message() {
            return this.said.english();
        }

        static Outcome ok(final Text message) {
            return new Outcome(true, message, List.of());
        }

        static Outcome fail(final Text message) {
            return new Outcome(false, message, List.of());
        }

        /* A query's own table, with no item in it to list by itself. */
        static Outcome table(final IqlTable table, final long scanned) {
            return new Outcome(true, IqlRowCount.of(table.rows().size()), List.of(), table, scanned);
        }

        static Outcome read(final List<ICliComputer.StoredItem> rows, final IqlTable table) {
            return new Outcome(true, IqlRowCount.of(rows.size()), rows, table);
        }
    }

    /** Runs {@code body} as the job named {@code job}: what it sets on a bus is marked with the job's name. */
    public static <T> T asJob(final String job, final Supplier<T> body) {
        final String outer = RUNNING_JOB.get();
        RUNNING_JOB.set(job);
        try {
            return body.get();
        } finally {
            if (outer == null) {
                RUNNING_JOB.remove();
            } else {
                RUNNING_JOB.set(outer);
            }
        }
    }

    /**
     * Runs {@code body} in the session {@code session} of whoever is acting: the database a USE in it chooses and the
     * transaction a BEGIN in it opens are its own, apart from what the same player does at a terminal.
     */
    public static void inSession(final String session, final Runnable body) {
        final String outer = SESSION.get();
        SESSION.set(session);
        try {
            body.run();
        } finally {
            if (outer == null) {
                SESSION.remove();
            } else {
                SESSION.set(outer);
            }
        }
    }

    /** The player {@code actor} says a statement is run for, whatever session of theirs; empty for a job or nobody. */
    public static Optional<UUID> playerOf(final String actor) {
        final int at = actor.indexOf(IN_SESSION);
        try {
            return Optional.of(UUID.fromString(at < 0 ? actor : actor.substring(0, at)));
        } catch (final IllegalArgumentException notAPlayer) {
            return Optional.empty();
        }
    }

    public Outcome run(final String statement) {
        final Outcome outcome;
        if (this.running) {
            outcome = run(statement, 0);
        } else {
            this.running = true;
            this.statementsLeft = MOST_STATEMENTS;
            try {
                outcome = run(statement, 0);
            } finally {
                this.running = false;
            }
        }
        // Somebody's statement, not a job firing on its own: those run with nobody acting.
        if (outcome.ok()) {
            JscEvents.awardActing(mainframe.getLevel(), JscEvents.IQL_QUERY, "");
        }
        return outcome;
    }

    private Outcome run(final String statement, final int depth) {
        if (depth > RECURSION_GUARD) {
            return Outcome.fail(TOO_DEEP.text());
        }
        if (--this.statementsLeft < 0) {
            return Outcome.fail(TOO_MANY.with(MOST_STATEMENTS));
        }
        // Each Operation it gives rise to keeps it in the Operations log, as typed: the innermost statement.
        return OperationStatements.running(statement.strip(), () -> runOne(statement, depth));
    }

    private Outcome runOne(final String statement, final int depth) {
        // A QUERY in full (columns, joins, groups, subqueries) reads rows through the query engine; today's shape
        // goes on as it always went.
        if (QueryParser.isFull(statement)) {
            return runQuery(statement);
        }
        // A statement on the databases or their rows: its shape tells it from the item verbs.
        if (RowParser.isRow(statement)) {
            return runRows(statement, depth);
        }
        if (IqlWait.isWait(statement)) {
            return Outcome.fail(WAIT_ONLY_IN_BODIES.text());
        }
        // GO ends a batch in a script, as Midsoft's studio reads it: nothing to run.
        if (statement.strip().equalsIgnoreCase("GO")) {
            return Outcome.ok(Text.EMPTY);
        }
        final IqlParseResult parsed = IqlParser.tryParse(statement);
        if (!parsed.ok()) {
            return Outcome.fail(SYNTAX.with(parsed.error()));
        }
        if (parsed.isDefinition()) {
            return runDefinition(parsed.definition(), depth);
        }
        if (parsed.isBus()) {
            final String job = RUNNING_JOB.get();
            return IqlBusSetter.apply(mainframe, parsed.bus(), job == null ? IqlBusSetter.TYPED : job);
        }
        if (parsed.isCrafting()) {
            final String job = RUNNING_JOB.get();
            return IqlCraftingSetter.apply(mainframe, parsed.crafting(), job == null ? IqlBusSetter.TYPED : job);
        }
        if (parsed.isRedstone()) {
            final String job = RUNNING_JOB.get();
            final ICliComputer.OpResult set = computer.setRedstone(parsed.redstone(),
                    job == null ? IqlBusSetter.TYPED : job);
            return new Outcome(set.ok(), set.message(), List.of());
        }
        // The racks' bays are switched through their PDUs.
        if (parsed.isPower()) {
            return IqlPowerSetter.apply(mainframe, parsed.power());
        }
        // Create's Rotation Speed Controllers the network's computers read are set through the control cable.
        if (parsed.isKinetics()) {
            return IqlKineticsSetter.apply(mainframe, parsed.kinetics());
        }
        // The blocks for other mods: a Rotational Interface, the trains and schedules, an uplink, an order.
        if (parsed.isDevice()) {
            final String job = RUNNING_JOB.get();
            return IqlDeviceSetter.apply(mainframe, parsed.device(), job == null ? IqlBusSetter.TYPED : job);
        }
        // Another mod's kind of Operation goes to a machine of the network, through the network's door.
        if (parsed.isRun()) {
            final MemberRuns.Outcome given = mainframe.networkOperations().run(parsed.run());
            return new Outcome(given.ok(), given.said(), List.of());
        }
        // The AI's statements go through the AI's door, as the Neural Manager's and Sigma's do.
        if (parsed.isAi()) {
            final String job = RUNNING_JOB.get();
            final NeuralWork.Outcome done = IqlAiRunner.run(mainframe, parsed.ai(), computer.node(),
                    job == null ? computer.origin() : job);
            return new Outcome(done.ok(), done.said(), List.of());
        }
        // What this network keeps goes across a federation to the network the MOVE names.
        if (parsed.isFederated()) {
            return sendAcross(parsed.federated());
        }
        // An Operation's life, the storage's upkeep, CHECK CRAFT and a composed Operation: the machine's to carry out.
        if (parsed.isRequest()) {
            final ICliComputer.OpResult result = computer.request(parsed.request());
            return new Outcome(result.ok(), result.message(), List.of());
        }
        // An item verb that names a database's table of items holds or lets go the items for that table.
        final RowRunner.Done onTables = ItemTableVerbs.run(mainframe, parsed.operation(), actor(), engineAt(depth));
        if (onTables != null) {
            return new Outcome(onTables.ok(), EngineMessages.said(dialect(), onTables.said()), List.of());
        }
        return runOperation(parsed.operation(), depth);
    }

    /* A QUERY in full, in the running engine's dialect, over the network's tables: what it answers, or what's wrong. */
    private Outcome runQuery(final String statement) {
        if (this.viewsDeep == 0) {
            this.viewsRead.clear();
        }
        try {
            final IqlSelect query = QueryParser.parse(statement, dialect());
            final QueryReads reads = new QueryReads();
            final QueryTable answer = QueryEvaluator.searchingBy(vectorsNow(), () -> new QueryEvaluator(tablesNow(),
                    Map.of(), this.queryRowLimit, this::furthestScan).run(query, reads));
            return Outcome.table(tableOf(answer), reads.workedRows());
        } catch (final QueryError wrong) {
            return Outcome.fail(this.refused(wrong.said()));
        }
    }

    /* The vector indexes a QUERY's VECTOR_DISTANCE reads: the database in use's, through their loaded models. */
    private IVectorSearch vectorsNow() {
        final RowRunner runner = runner(0);
        return runner == null ? IVectorSearch.NONE : runner.vectors();
    }

    /*
     * The most joined rows a QUERY reads on this network: a million where a supercomputer is ready to work it in
     * parallel, so one large table reaches the parallel plan as well as many together; the Mainframe's own limit
     * elsewhere.
     */
    private int furthestScan() {
        return mainframe.getLevel() instanceof ServerLevel level
                ? ParallelQueries.mostScanned(level, mainframe.networkUuid()) : QueryEvaluator.MOST_SCANNED;
    }

    /*
     * The tables a QUERY reads: the running engine's own first, then the network's databases' and system tables, and
     * last the saved views, each read as the table its statement gives.
     */
    private ITableSource tablesNow() {
        final RowRunner runner = runner(0);
        final ITableSource network = runner == null ? this::tableOf : runner::table;
        final ITableSource own = this.ownTables;
        return (database, name) -> {
            final QueryTable mine = own != null && database == null ? own.table(null, name) : null;
            final QueryTable kept = mine != null ? mine : network.table(database, name);
            return kept != null ? kept : viewAsTable(database, name);
        };
    }

    /*
     * What the view called {@code name} gives now, as a table after a FROM; null when no view goes by the name. It is
     * run whole: what the query round it keeps, sorts, joins or counts is over every row the view has.
     */
    @Nullable
    private QueryTable viewAsTable(@Nullable final String database, final String name) {
        final IqlSavedObject view = this.savedObjects ? viewNamed(database, name) : null;
        if (view == null) {
            return null;
        }
        final NetworkUuid network = mainframe.networkUuid();
        final String read = (network == null ? "" : RowRunner.using(network, actor())) + "/" + view.name();
        final QueryTable before = this.viewsRead.get(read);
        if (before != null) {
            return before;
        }
        if (this.viewsDeep >= RECURSION_GUARD) {
            throw new QueryError(TOO_DEEP.text());
        }
        final int most = this.queryRowLimit;
        this.queryRowLimit = Integer.MAX_VALUE;
        this.viewsDeep++;
        try {
            final QueryTable given = inItsDatabase(view, () -> rowsOf(view));
            this.viewsRead.put(read, given);
            return given;
        } finally {
            this.viewsDeep--;
            this.queryRowLimit = most;
        }
    }

    /* The rows the statement of {@code view} reads now, typed as a table's are. */
    private QueryTable rowsOf(final IqlSavedObject view) {
        if (QueryParser.isFull(view.body())) {
            return new QueryEvaluator(tablesNow(), Map.of(), this.queryRowLimit, this::furthestScan)
                    .run(QueryParser.parse(view.body(), dialect()));
        }
        final IqlParseResult parsed = IqlParser.tryParse(view.body());
        final IqlOperation read = parsed.ok() ? parsed.operation() : null;
        if (read == null || read.verb() != IqlVerb.QUERY && read.verb() != IqlVerb.COUNT) {
            throw new QueryError(VIEW_GIVES_NO_ROWS.with(view.name()));
        }
        final Outcome given = runOperation(read, this.viewsDeep);
        if (!given.ok()) {
            throw new QueryError(given.said());
        }
        return typed(given.table());
    }

    /*
     * The view called {@code name} in the database {@code database}; with none named, in the one in use, and then the
     * network's own, which every database reads. One made as {@code scores.best} is the database scores' view best.
     */
    @Nullable
    private IqlSavedObject viewNamed(@Nullable final String database, final String name) {
        final NetworkUuid network = mainframe.networkUuid();
        final String in = database != null ? database : network == null ? RowRunner.MASTER
                : RowRunner.using(network, actor());
        final IqlSavedObject there = mainframe.iqlCatalog().get(IqlDefinition.ObjectType.VIEW, in + "." + name);
        return there != null || database != null && !RowRunner.MASTER.equalsIgnoreCase(database) ? there
                : mainframe.iqlCatalog().get(IqlDefinition.ObjectType.VIEW, name);
    }

    /* Runs {@code work} in the database {@code view} was made in, whose tables its statement names by themselves. */
    private <T> T inItsDatabase(final IqlSavedObject view, final Supplier<T> work) {
        final int dot = view.name().indexOf('.');
        final NetworkUuid network = mainframe.networkUuid();
        if (dot <= 0 || network == null || !(mainframe.getLevel() instanceof ServerLevel level)
                || DatabaseStore.of(level.getServer()).named(network.value(), view.name().substring(0, dot)) == null) {
            return work.get();
        }
        return RowRunner.inDatabase(network, actor(), view.name().substring(0, dot), work);
    }

    /* A statement on the network's databases or the rows of their tables; what it did, or why it was refused. */
    private Outcome runRows(final String statement, final int depth) {
        final RowRunner runner = runner(depth);
        if (runner == null) {
            return Outcome.fail(EngineMessages.said(dialect(), DatabaseTexts.NO_ENGINE.text()));
        }
        try {
            // A FILE literal is a file of the computer that ran the statement; a vector, its database's index's.
            final RowRunner.Done done = QueryEvaluator.readingFilesBy(this.computer::fileSize,
                    () -> QueryEvaluator.searchingBy(runner.vectors(),
                            () -> runner.run(RowParser.parse(statement, dialect()))));
            return new Outcome(done.ok(), done.ok() ? EngineVoice.done(dialect(), done.said(), statement)
                    : EngineMessages.said(dialect(), done.said()), List.of());
        } catch (final QueryError wrong) {
            return Outcome.fail(this.refused(wrong.said()));
        }
    }

    /*
     * The network's databases as whoever is acting reaches them: a job by its name, a player by theirs, each with the
     * database USE chose and the transaction they opened; null off a network.
     */
    @Nullable
    private RowRunner runner(final int depth) {
        if (mainframe.networkUuid() == null || !(mainframe.getLevel() instanceof ServerLevel level)) {
            return null;
        }
        return new RowRunner(mainframe, level, actor(), dialect(), this::tableOf, this.queryRowLimit,
                engineAt(depth));
    }

    /*
     * The engine as the databases reach it from a statement {@code depth} deep: the item verbs as typed, and a
     * trigger's body one deeper, so triggers firing triggers stop at the same depth as procedures do.
     */
    private RowRunner.IEngine engineAt(final int depth) {
        return new RowRunner.IEngine() {
            @Override
            public ICliComputer.OpResult execute(final IqlOperation operation) {
                return computer.execute(operation);
            }

            @Override
            public RowRunner.Done runBody(final String name, final List<String> statements) {
                final Outcome ran = IqlEngine.runBody(mainframe, name, statements, one -> run(one, depth + 1), "",
                        DatabaseTexts.TRIGGER_STOPPED);
                return ran.ok() ? RowRunner.Done.ok(ran.said()) : RowRunner.Done.refused(ran.said());
            }
        };
    }

    /** Who a statement run now is run for, as the databases keep each one's USE and transaction. */
    public static String actorNow() {
        return actor();
    }

    /* Who a statement is run for: a job by its name, else the player acting, whose USE and transaction it reads. */
    private static String actor() {
        final String job = RUNNING_JOB.get();
        if (job != null) {
            return JOB_ACTOR + job;
        }
        final String session = SESSION.get();
        return Acting.current().map(UUID::toString).orElse("") + (session == null ? "" : IN_SESSION + session);
    }

    /* Why a query was not run, as the engine says it: a table that is not there has its number, and is no syntax. */
    private Text refused(final Text why) {
        return EngineMessages.numbered(why) ? EngineMessages.said(dialect(), why) : SYNTAX.with(why);
    }

    /* The network engine's touch of dialect: Midsoft's TOP, the Prophet Database's FETCH FIRST. */
    private IqlDialect dialect() {
        return dialectOf(mainframe);
    }

    /** The dialect the engine running on {@code mainframe} speaks: Midsoft's when none runs. */
    public static IqlDialect dialectOf(@Nullable final MainframeBlockEntity mainframe) {
        final INetworkEngine engine = mainframe == null ? null : mainframe.runningEngine();
        return engine == null ? IqlDialect.MIDSOFT : IqlDialect.of(engine.def().dialect());
    }

    /*
     * A table a QUERY names, as the network keeps it; null when it keeps none by that name. It is read whole: a WHERE,
     * a sum and an order are over every row of it, and only what comes of them is cut to the rows the asker is shown.
     * A table past what one query may read is the evaluator's to refuse, which says so.
     */
    @Nullable
    private QueryTable tableOf(@Nullable final String database, final String name) {
        final IqlTable table = computer.queryTable(name.toLowerCase(Locale.ROOT), null, "", Integer.MAX_VALUE, "",
                false);
        return table.columns().isEmpty() ? null : typed(table);
    }

    /* {@code table}'s cells of text read as what they are: its names as text, its numbers as numbers, its items. */
    private static QueryTable typed(final IqlTable table) {
        final List<List<String>> cells = new ArrayList<>(table.rows().size());
        for (final List<Text> row : table.rows()) {
            final List<String> cellsOfRow = new ArrayList<>(row.size());
            for (final Text cell : row) {
                cellsOfRow.add(cell.english());
            }
            cells.add(cellsOfRow);
        }
        return itemsTyped(QueryTable.fromText(table.columns(), cells, NAME_COLUMNS));
    }

    /*
     * {@code read} with its item column read as items, so a QUERY finds one by its id, the end of its id or the name
     * the game shows, as it does in a player's table; a table with no item column as it came.
     */
    private static QueryTable itemsTyped(final QueryTable read) {
        final int at = read.columns().indexOf(ITEM_COLUMN);
        if (at < 0) {
            return read;
        }
        final List<List<IqlValue>> rows = new ArrayList<>(read.rows().size());
        for (final List<IqlValue> row : read.rows()) {
            final List<IqlValue> typed = new ArrayList<>(row);
            if (at < typed.size() && typed.get(at) instanceof IqlValue.Text text && !text.value().isEmpty()) {
                typed.set(at, new IqlValue.Item(text.value()));
            }
            rows.add(typed);
        }
        final List<IqlType> types = new ArrayList<>(read.types());
        types.set(at, IqlType.ITEM);
        return new QueryTable(read.columns(), types, rows);
    }

    /* What a QUERY answers, as a studio's grid and a program's rows read a table. */
    private static IqlTable tableOf(final QueryTable answer) {
        final List<List<Text>> rows = new ArrayList<>(answer.rows().size());
        for (final List<IqlValue> row : answer.rows()) {
            final List<Text> cells = new ArrayList<>(row.size());
            for (final IqlValue value : row) {
                cells.add(Text.literal(value.shown()));
            }
            rows.add(cells);
        }
        return new IqlTable(answer.columns(), rows);
    }

    private Outcome sendAcross(final IqlFederatedMove move) {
        final StorageKey only = move.everything() ? null : StorageKey.byName(move.item());
        if (!move.everything() && only == null) {
            return Outcome.fail(UNKNOWN_THING.with(move.item()));
        }
        final ICliComputer.OpResult sent = FederatedSends.send(mainframe, move.network(), only,
                move.quantity() == IqlOperation.ALL ? FederatedSends.ALL : move.quantity(), move.priority());
        return new Outcome(sent.ok(), sent.message(), List.of());
    }

    private Outcome runDefinition(final IqlDefinition definition, final int depth) {
        // Jobs are the Automation Engine's, kept whichever engine plans the network's work; views and procedures only
        // where that engine keeps them.
        if (!savedObjects && definition.objectType() != IqlDefinition.ObjectType.JOB) {
            return Outcome.fail(this.objectsLeftOut.isEmpty() ? NO_SAVED_OBJECTS.text() : this.objectsLeftOut);
        }
        return switch (definition.verb()) {
            case CREATE -> create(definition);
            case DROP -> drop(definition);
            case EXEC -> runProcedure(definition.name(), definition.body(), depth);
        };
    }

    private Outcome create(final IqlDefinition definition) {
        /*
         * A job that switches a bus on between two hours of the day is the bus's own hours, kept on the bus and marked
         * with the job's name: the bus moves only then, which a job firing once as the hours begin could not say.
         */
        final IqlBusStatement hours = busHours(definition);
        if (hours != null) {
            return IqlBusSetter.apply(mainframe, hours, definition.name());
        }
        // A job is the Automation Engine's to keep and fire; the statement only asks for one.
        if (definition.objectType() == IqlDefinition.ObjectType.JOB && !mainframe.isAutomationEngineInstalled()) {
            return Outcome.fail(JOBS_NEED_AUTOMATION.text());
        }
        mainframe.iqlCatalog().put(IqlSavedObject.from(definition));
        mainframe.markIqlCatalogChanged();
        // A job fires later with nobody at the keyboard; it is credited to whoever set it up.
        if (definition.objectType() == IqlDefinition.ObjectType.JOB) {
            Acting.current().ifPresent(player -> MachineOperators.note(mainframe, player));
        }
        return Outcome.ok(this.objectSaid(definition, true));
    }

    /* What keeping or dropping an object answers: a job is the Automation Engine's, the rest the engine's own words. */
    private Text objectSaid(final IqlDefinition definition, final boolean made) {
        final Text plain = (made ? CREATED : DROPPED).with(typeName(definition.objectType()), definition.name());
        return definition.objectType() == IqlDefinition.ObjectType.JOB ? plain : EngineVoice.object(dialect(),
                definition.objectType() == IqlDefinition.ObjectType.VIEW, made, plain);
    }

    /* {@code CREATE JOB n AS SET BUS 'x' ON WHEN TIME BETWEEN a AND b} as the bus's hours, or null for any other. */
    @Nullable
    private static IqlBusStatement busHours(final IqlDefinition definition) {
        if (definition.objectType() != IqlDefinition.ObjectType.JOB
                || definition.triggerKind() != IqlDefinition.TriggerKind.WHEN
                || !IqlBusStatement.isSetBus(definition.body())) {
            return null;
        }
        final int[] hours = IqlBusStatement.hoursOf(definition.triggerSpec());
        if (hours == null) {
            return null;
        }
        try {
            final IqlBusStatement body = IqlBusStatement.parse(definition.body());
            return body.change() instanceof IqlBusStatement.Power power && power.on()
                    ? new IqlBusStatement(body.bus(), new IqlBusStatement.Hours(hours[0], hours[1])) : null;
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }

    private Outcome drop(final IqlDefinition definition) {
        final boolean removed = definition.objectType() == IqlDefinition.ObjectType.JOB
                ? mainframe.deleteJob(definition.name())
                : mainframe.iqlCatalog().remove(definition.objectType(), definition.name());
        if (!removed) {
            return Outcome.fail(NO_SUCH_OBJECT.with(typeName(definition.objectType()), definition.name()));
        }
        if (definition.objectType() != IqlDefinition.ObjectType.JOB) {
            mainframe.markIqlCatalogChanged();
        }
        return Outcome.ok(this.objectSaid(definition, false));
    }

    /* A procedure with the values {@code args} gives its parameters, each put in its body as a value. */
    private Outcome runProcedure(final String name, final String args, final int depth) {
        final IqlSavedObject procedure = mainframe.iqlCatalog().get(IqlDefinition.ObjectType.PROCEDURE, name);
        if (procedure == null) {
            return Outcome.fail(NO_PROCEDURE.with(name));
        }
        final Map<String, ProcedureParams.Bound> values;
        try {
            values = ProcedureParams.bind(ProcedureParams.declare(procedure.triggerSpec()), args);
        } catch (final IqlError wrong) {
            return Outcome.fail(PROCEDURE_STOPPED.with(name, 0, wrong.text()));
        }
        final List<String> statements = new ArrayList<>();
        try {
            for (final String statement : IqlDefinitionParser.splitBody(procedure.body())) {
                statements.add(ProcedureParams.substitute(statement, values, singleQuoted(statement)));
            }
        } catch (final IqlError wrong) {
            return Outcome.fail(PROCEDURE_STOPPED.with(name, 0, wrong.text()));
        }
        return runBody(mainframe, name, statements, statement -> run(statement, depth + 1));
    }

    /**
     * Runs the body of the job {@code job} as that job, through {@code view}: its statements one after another, as a
     * procedure's are, whether they were written in the job or read from a file, a WAIT among them leaving the rest to
     * go on in the world's time.
     *
     * @param rowLimit how many rows a read in it may bring back when it sets no limit of its own
     */
    static Outcome runJob(final MainframeBlockEntity mainframe, final IIqlView view, final String job,
                          final String body, final int rowLimit) {
        final List<String> statements =
                mainframe.networkOperations().statementsOf(IqlDefinitionParser.unbraced(body));
        return asJob(job, () -> runBody(mainframe, job, statements,
                statement -> mainframe.networkOperations().query(view, statement, rowLimit), "", JOB_STOPPED));
    }

    /**
     * A body's statements one after another, through {@code one}, stopping at the first that fails; at a WAIT the
     * rest is left to {@code mainframe}, to go on when its time comes.
     */
    static Outcome runBody(final MainframeBlockEntity mainframe, final String name, final List<String> statements,
                           final Function<String, Outcome> one) {
        return runBody(mainframe, name, statements, one, "", PROCEDURE_STOPPED);
    }

    /*
     * The same, {@code startedLast} the id of the last Operation the body started before it was left waiting, and
     * {@code stopped} how it says that it stopped: its name, the statement and why.
     */
    private static Outcome runBody(final MainframeBlockEntity mainframe, final String name,
                                   final List<String> statements, final Function<String, Outcome> one,
                                   final String startedLast, final TextKey stopped) {
        return runBody(mainframe, name, statements, one, startedLast, stopped, 0);
    }

    /*
     * The same for what is left of a body after a WAIT, {@code done} statements of it having come before: a statement
     * that stops it is named by its place in the body as it was written, not by its place in what was left.
     */
    private static Outcome runBody(final MainframeBlockEntity mainframe, final String name,
                                   final List<String> statements, final Function<String, Outcome> one,
                                   final String startedLast, final TextKey stopped, final int done) {
        int ran = 0;
        String last = startedLast;
        for (int i = 0; i < statements.size(); i++) {
            final int place = done + i + 1;
            final IqlWait.Wait wait;
            try {
                wait = IqlWait.read(statements.get(i));
            } catch (final IqlError wrong) {
                return Outcome.fail(stopped.with(name, place, wrong.text()));
            }
            if (wait != null) {
                final List<String> rest = statements.subList(i + 1, statements.size());
                if (rest.isEmpty()) {
                    break;
                }
                final long now = mainframe.getLevel() == null ? 0L : mainframe.getLevel().getGameTime();
                final IqlWait.Until until = wait.until() == null || wait.until().kind() != IqlWait.Until.Kind.OPERATION
                        || !IqlWait.LAST.equalsIgnoreCase(wait.until().operation()) ? wait.until()
                        : new IqlWait.Until(IqlWait.Until.Kind.OPERATION, last, "", wait.until().compare(), 0L);
                final long due = until == null ? now + wait.ticks()
                        : wait.ticks() == IqlWait.NO_TIMEOUT ? Long.MAX_VALUE : now + wait.ticks();
                if (!mainframe.waitBody(new IqlWait.Paused(due, name, rest, actor(), until, last, place))) {
                    return Outcome.fail(stopped.with(name, place, TOO_MANY_WAITING.text()));
                }
                return Outcome.ok(until == null ? PROCEDURE_WAITING.with(name, ran, wait.ticks() / TICKS_PER_SECOND)
                        : PROCEDURE_WAITING_ON.with(name, ran));
            }
            final String statement = statements.get(i);
            final String before = last;
            final MainframeBlockEntity.Started<Outcome> result = mainframe.capturingStarted(
                    () -> withLast(before, () -> one.apply(statement)));
            if (!result.answer().ok()) {
                return Outcome.fail(stopped.with(name, place, result.answer().said()));
            }
            if (!result.operations().isEmpty()) {
                last = result.operations().getLast().toString();
            }
            ran++;
        }
        return Outcome.ok((ran == 1 ? PROCEDURE_RAN_ONE : PROCEDURE_RAN_MANY).with(name, ran));
    }

    /**
     * Runs on what {@code paused} left at a WAIT, through {@code view}, as whoever it ran for: a job by its name, a
     * player as them, so what it does is theirs as it was before the wait. What it came to.
     */
    public static Outcome goOn(final MainframeBlockEntity mainframe, final IIqlView view,
                               final IqlWait.Paused paused) {
        final TextKey stopped = paused.actor().equals(jobActor(paused.name())) ? JOB_STOPPED : PROCEDURE_STOPPED;
        final Supplier<Outcome> rest = () -> {
            try {
                return runBody(mainframe, paused.name(), paused.statements(),
                        statement -> mainframe.networkOperations().query(view, statement, GO_ON_ROWS), paused.last(),
                        stopped, paused.done());
            } catch (final RuntimeException | StackOverflowError broken) {
                // What waits is kept with the world: a body that breaks is let go, or that world would never load.
                JsComputers.LOGGER.error("The body \"{}\" broke going on after its WAIT", paused.name(), broken);
                return Outcome.fail(Text.literal(String.valueOf(broken.getMessage())));
            }
        };
        if (paused.actor().startsWith(JOB_ACTOR)) {
            final Outcome outcome = asJob(paused.actor().substring(JOB_ACTOR.length()), rest);
            ended(mainframe, paused.actor());
            return outcome;
        }
        final AtomicReference<Outcome> outcome = new AtomicReference<>();
        final Runnable goes = () -> outcome.set(rest.get());
        final int at = paused.actor().indexOf(IN_SESSION);
        final Runnable going = at < 0 ? goes : () -> inSession(paused.actor().substring(at + 1), goes);
        Acting.as(playerOf(paused.actor()).orElse(null), going);
        return outcome.get();
    }

    /** Who the statements of the job {@code job} are run for, as the databases and the bodies left waiting know it. */
    public static String jobActor(final String job) {
        return JOB_ACTOR + job;
    }

    /**
     * What {@code @last} names in a statement of the body running now: the id of the last Operation that body started,
     * empty when it has started none, and null when no body is running.
     */
    @Nullable
    public static String bodyLast() {
        return BODY_LAST.get();
    }

    /** Ends the run of the job {@code job}: a transaction it left open is undone, unless the rest of its body waits. */
    public static void jobEnded(final MainframeBlockEntity mainframe, final String job) {
        ended(mainframe, jobActor(job));
    }

    /** The same for whoever a body ran for, once it runs no more; a player's transaction is theirs to end. */
    public static void ended(final MainframeBlockEntity mainframe, final String actor) {
        if (actor.startsWith(JOB_ACTOR) && mainframe.networkUuid() != null
                && mainframe.getLevel() instanceof ServerLevel level && !mainframe.waitsFor(actor)) {
            RowRunner.rollBack(level.getServer(), mainframe.networkUuid(), actor);
        }
    }

    /* Runs a statement of a body with {@code last} as the Operation the body started last. */
    private static Outcome withLast(final String last, final Supplier<Outcome> statement) {
        final String outer = BODY_LAST.get();
        BODY_LAST.set(last);
        try {
            return statement.get();
        } finally {
            if (outer == null) {
                BODY_LAST.remove();
            } else {
                BODY_LAST.set(outer);
            }
        }
    }

    /* Whether {@code statement} quotes its texts with single quotes: a QUERY in full and a statement on rows. */
    private static boolean singleQuoted(final String statement) {
        return QueryParser.isFull(statement) || RowParser.isRow(statement);
    }

    private Outcome runOperation(final IqlOperation operation, final int depth) {
        if ((operation.verb() == IqlVerb.QUERY || operation.verb() == IqlVerb.COUNT)
                && operation.options().place().given()) {
            return elsewhere(operation);
        }
        if (operation.verb() == IqlVerb.QUERY || operation.verb() == IqlVerb.COUNT) {
            final IqlSavedObject view = viewNamed(null, operation.item());
            if (view != null) {
                return inItsDatabase(view, () -> runView(view, operation, depth));
            }
            // A name no table has, or one more than one other mod's table has, is said rather than read as nothing;
            // a COUNT names an item where no table has the name.
            final Text problem = computer.tableProblem(operation.item());
            if (problem != null) {
                return operation.verb() == IqlVerb.COUNT ? count(operation) : Outcome.fail(problem);
            }
            final Text never = IqlTables.problem(operation.item(), operation.where());
            if (never != null) {
                return Outcome.fail(never);
            }
            final int limit = operation.limit() > 0 ? operation.limit() : queryRowLimit;
            final boolean ordered = !operation.orderBy().isEmpty();
            /*
             * Pass the whole WHERE so the read filters on every field (qty/name/damaged/...), not just name. An
             * ORDER BY sorts every row there is before the LIMIT takes the first ones, so the limit is applied after.
             */
            final List<ICliComputer.StoredItem> rows =
                    computer.queryObject(operation.item(), operation.where(), "", ordered ? Integer.MAX_VALUE : limit);
            // The same read with every column, sorted by any of them, for whoever shows a table.
            final IqlTable table = computer.queryTable(operation.item(), operation.where(), "", limit,
                    operation.orderBy(), operation.orderByDescending());
            return Outcome.read(ordered ? ordered(rows, operation).stream().limit(limit).toList() : rows, table);
        }
        // The IF guard decides whether the action runs at all, read against the network's holding of its item.
        if (operation.guard() != null && !operation.guard().matches(guardRow(operation))) {
            return Outcome.ok(GUARD_NOT_MET.with(operation.verb().name()));
        }
        final ICliComputer.OpResult result = computer.execute(operation);
        return new Outcome(result.ok(), result.message(), List.of());
    }

    /*
     * {@code QUERY view [WHERE ...] [ORDER BY ...] [LIMIT n]}: the saved query run, and what the statement says after
     * the view's name done to the rows it gives. Where the view reads one table and sets no LIMIT, the two are one
     * read of that table, which keeps its rows' own shape; otherwise the view gives every row it has and those are
     * narrowed by the columns it answers in.
     */
    private Outcome runView(final IqlSavedObject view, final IqlOperation asked, final int depth) {
        if (asked.where() == null && asked.orderBy().isEmpty() && asked.limit() <= 0) {
            return run(view.body(), depth + 1);
        }
        final IqlOperation both = QueryParser.isFull(view.body()) ? null
                : joined(IqlParser.tryParse(view.body()).operation(), asked);
        if (both != null) {
            if (depth > RECURSION_GUARD) {
                return Outcome.fail(TOO_DEEP.text());
            }
            return runOperation(both, depth + 1);
        }
        final int most = this.queryRowLimit;
        this.queryRowLimit = Integer.MAX_VALUE;
        final Outcome given;
        try {
            given = run(view.body(), depth + 1);
        } finally {
            this.queryRowLimit = most;
        }
        if (!given.ok() || given.table().isNone()) {
            return given;
        }
        final IqlTable kept = IqlTables.narrowed(given.table(), asked.where(), asked.orderBy(),
                asked.orderByDescending(), asked.limit() > 0 ? asked.limit() : most);
        return Outcome.table(kept, given.scanned());
    }

    /*
     * The one read that {@code saved}, a view's query, and {@code asked}, a QUERY of the view, make together: both
     * WHEREs, and the order and the limit asked for before the view's own order. Null when they are not one, as with a
     * view that takes only its first rows, which the WHERE asked for comes after.
     */
    @Nullable
    private static IqlOperation joined(@Nullable final IqlOperation saved, final IqlOperation asked) {
        if (saved == null || saved.verb() != IqlVerb.QUERY || saved.limit() > 0) {
            return null;
        }
        final IIqlCondition where = saved.where() == null ? asked.where()
                : asked.where() == null ? saved.where() : new IIqlCondition.And(saved.where(), asked.where());
        final IqlOperation order = asked.orderBy().isEmpty() ? saved : asked;
        return new IqlOperation(IqlVerb.QUERY, IqlOperation.NONE, saved.item(), "", "", where, null, order.orderBy(),
                order.orderByDescending(), asked.limit(), saved.priority(), null, "", false, false, saved.options());
    }

    /*
     * {@code COUNT item [WHERE ...]}: how many of the item the network holds, every variant of it the WHERE keeps
     * counted together, in one row, none being a row of 0. The item is named as a SELECT names one: by its id, or by
     * the name the game shows, what the network holds first.
     */
    private Outcome count(final IqlOperation operation) {
        final StorageKey byId = StorageKey.byName(operation.item());
        final StorageKey named = byId != null ? byId
                : ItemNames.exactly(operation.item(), mainframe.networkIndex().snapshot());
        if (named == null) {
            return Outcome.fail(UNKNOWN_THING.with(operation.item()));
        }
        // Read by what the rows can be found by, so only this item's are; the id then tells two mods' namesakes apart.
        final IIqlCondition itself = named.isItem()
                ? new IIqlCondition.Comparison(ITEM_COLUMN, IIqlCondition.Op.EQ, named.registryId().getPath())
                : new IIqlCondition.Comparison("name", IIqlCondition.Op.EQ, named.displayName().getString());
        final String id = named.registryId().toString();
        long held = 0L;
        for (final ICliComputer.StoredItem row : computer.queryObject(IqlTables.STOCK,
                operation.where() == null ? itself : new IIqlCondition.And(itself, operation.where()), "",
                Integer.MAX_VALUE)) {
            held += row.id().equals(id) ? row.quantity() : 0L;
        }
        final Text name = GameText.of(named.displayName());
        return Outcome.read(List.of(new ICliComputer.StoredItem(name, held, Text.EMPTY, id)),
                new IqlTable(COUNT_COLUMNS, List.of(List.of(Text.literal(named.registryId().getPath()),
                        Text.literal(Long.toString(held))))));
    }

    /*
     * A QUERY or a COUNT of a network beyond this one: a federated network's items as its see right lets this one read
     * them, asked of its Mainframe now, or another mod's network's as it was last read; filtered, sorted and cut as the
     * network's own items are.
     */
    private Outcome elsewhere(final IqlOperation operation) {
        if (operation.verb() == IqlVerb.QUERY && SystemTables.HOSTS_TABLE.equalsIgnoreCase(operation.item())
                && !operation.options().place().foreign()) {
            return hostsElsewhere(operation);
        }
        if (operation.verb() == IqlVerb.QUERY && !"items".equalsIgnoreCase(operation.item())) {
            return Outcome.fail(ELSEWHERE_ITEMS.text());
        }
        final IqlPlace place = operation.options().place();
        final Map<StorageKey, Long> stock;
        if (place.foreign()) {
            stock = ForeignRequests.stock(mainframe, place);
            if (stock == null) {
                return Outcome.fail(ForeignRequests.notJoined(place));
            }
        } else {
            final FederatedRequests.Stock there = FederatedRequests.stockThere(mainframe, place.name());
            if (there.refusal() != null) {
                return Outcome.fail(there.refusal());
            }
            stock = there.items();
        }
        final String only = operation.verb() == IqlVerb.COUNT && !operation.isAnyItem()
                ? operation.item().substring(operation.item().indexOf(':') + 1) : null;
        final List<ICliComputer.StoredItem> rows = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> held : stock.entrySet()) {
            final String item = held.getKey().registryId().getPath();
            final String name = held.getKey().displayName().getString();
            final long qty = held.getValue();
            final Function<String, String> row = field -> switch (field.toLowerCase(Locale.ROOT)) {
                case "qty", "count", "amount", "quantity" -> Long.toString(qty);
                case "item" -> item;
                case "name" -> name;
                default -> null;
            };
            if ((only == null || only.equalsIgnoreCase(item) || only.equalsIgnoreCase(name))
                    && (operation.where() == null || operation.where().matches(row))) {
                rows.add(new ICliComputer.StoredItem(GameText.of(held.getKey().displayName()), qty, Text.EMPTY,
                        held.getKey().registryId().toString()));
            }
        }
        final int limit = operation.limit() > 0 ? operation.limit() : queryRowLimit;
        final List<ICliComputer.StoredItem> sorted = (operation.orderBy().isEmpty() ? rows
                : ordered(rows, operation)).stream().limit(limit).toList();
        final List<List<Text>> cells = new ArrayList<>(sorted.size());
        for (final ICliComputer.StoredItem row : sorted) {
            cells.add(List.of(row.name(), Text.literal(Long.toString(row.quantity()))));
        }
        return Outcome.read(sorted, new IqlTable(ELSEWHERE_COLUMNS, cells));
    }

    /* The computers of a federated network by their full names, filtered, sorted and cut as this network's own are. */
    private Outcome hostsElsewhere(final IqlOperation operation) {
        final FederatedRequests.Hosts there = FederatedRequests.hostsThere(mainframe,
                operation.options().place().name());
        if (there.refusal() != null) {
            return Outcome.fail(there.refusal());
        }
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final Map<String, Text> host : there.rows()) {
            if (operation.where() == null || operation.where().matches(field -> {
                final Text cell = host.get(field.toLowerCase(Locale.ROOT));
                return cell == null ? null : cell.english();
            })) {
                rows.add(host);
            }
        }
        final String by = operation.orderBy().toLowerCase(Locale.ROOT);
        if (SystemTables.HOSTS.contains(by)) {
            final Comparator<Map<String, Text>> order = Comparator.comparing(row -> row.get(by).english());
            rows.sort(operation.orderByDescending() ? order.reversed() : order);
        }
        final int limit = operation.limit() > 0 ? operation.limit() : queryRowLimit;
        final List<List<Text>> cells = rows.stream().limit(limit)
                .map(row -> SystemTables.HOSTS.stream().map(row::get).toList()).toList();
        return Outcome.table(new IqlTable(SystemTables.HOSTS, cells), there.rows().size());
    }

    /** The rows sorted by the statement's ORDER BY: quantity as a number, name and item as words. */
    private static List<ICliComputer.StoredItem> ordered(final List<ICliComputer.StoredItem> rows,
                                                         final IqlOperation operation) {
        final Comparator<ICliComputer.StoredItem> order = switch (operation.orderBy().toLowerCase(Locale.ROOT)) {
            case "qty", "count", "amount", "quantity" -> Comparator.comparingLong(ICliComputer.StoredItem::quantity);
            case "name", "item" -> Comparator.comparing(row -> row.name().english().toLowerCase(Locale.ROOT));
            case "server" -> Comparator.comparing(row -> row.detail().english().toLowerCase(Locale.ROOT));
            default -> null;
        };
        if (order == null) {
            return rows;
        }
        final List<ICliComputer.StoredItem> sorted = new ArrayList<>(rows);
        sorted.sort(operation.orderByDescending() ? order.reversed() : order);
        return sorted;
    }

    /**
     * What an IF guard reads: the item the statement names, as the network holds it ({@code qty} is all of it, every
     * variant counted), or the whole network's holding for a {@code *}.
     */
    private Function<String, String> guardRow(final IqlOperation operation) {
        final String item = operation.isAnyItem() ? null
                : operation.item().substring(operation.item().indexOf(':') + 1);
        final IIqlCondition only = item == null ? null
                : new IIqlCondition.Comparison("item", IIqlCondition.Op.EQ, item);
        final List<ICliComputer.StoredItem> rows = computer.queryObject(IqlTables.STOCK, only, "", Integer.MAX_VALUE);
        final long total = rows.stream().mapToLong(ICliComputer.StoredItem::quantity).sum();
        final String name = rows.isEmpty() ? operation.item() : rows.get(0).name().english();
        return field -> switch (field.toLowerCase(Locale.ROOT)) {
            case "qty", "count", "amount" -> Long.toString(total);
            case "item" -> item == null ? IqlOperation.ANY_ITEM : item;
            case "name" -> name;
            default -> null;
        };
    }

    private static String typeName(final IqlDefinition.ObjectType type) {
        return type.name().toLowerCase(Locale.ROOT);
    }
}
