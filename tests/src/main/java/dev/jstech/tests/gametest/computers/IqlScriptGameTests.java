/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.machine.IqlService;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestShell;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A text of the network's language runs the same whoever hands it over: typed at a prompt, read from a file by
 * {@code run}, handed on by a program, or kept as a job's script. It is cut into its statements as the studio cuts it,
 * each is read by the network's own engine, a mistake anywhere stops it before it starts, and each is answered.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class IqlScriptGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 14;
    private static final long STOCK = 1000L;
    /* A script as the studio saves one: comments, blank lines, statements of several lines, reads and table work. */
    private static final String SAVED_BY_THE_STUDIO = """
            -- what a torch sells for
            CREATE DATABASE shop;
            CREATE TABLE shop.prices (
              item TEXT,
              price INT
            );
            INSERT INTO shop.prices VALUES ('torch', 3);

            QUERY item, price FROM shop.prices;
            QUERY items
            WHERE qty > 100;
            """;

    private IqlScriptGameTests() {
    }

    /** An engine's own statement is that engine's to read at the prompt, a block of PL/IQL with semicolons included. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void prompt_takesTheStatementsOfTheEngineThatRuns(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = stocked(helper);
        helper.startSequence()
                .thenWaitUntil(() -> indexed(helper, mainframe))
                .thenExecute(() -> {
                    runOn(helper, mainframe, NetworkEngines.PROPHET_DATABASE.program());
                    says(helper, prompt(helper, mainframe, "iql KEEP cobblestone >= 10"), "kept at 10 or more");
                    says(helper, prompt(helper, mainframe, "iql SHOW STATES"), "States: 1, watches: 0");
                    says(helper, prompt(helper, mainframe, "iql KEEP cobblestone"), "KEEP");
                    prompt(helper, mainframe, "iql BEGIN DROP 5 cobblestone; DROP 5 cobblestone; END;");
                })
                .thenWaitUntil(() -> left(helper, mainframe, STOCK - 10L))
                .thenExecute(() -> {
                    runOn(helper, mainframe, NetworkEngines.NEXTGRE_IQL.program());
                    says(helper, prompt(helper, mainframe, "iql CREATE EXTENSION nearscan"), "nearscan");
                    says(helper, prompt(helper, mainframe, "iql EXPLAIN QUERY item, SUM(qty) FROM items GROUP BY item"),
                            "GROUP BY item");
                })
                .thenSucceed();
    }

    /** NextgreIQL keeps views and procedures, and every engine says what it did in words of its own. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void engines_keepViewsAndAnswerInTheirOwnWords(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = stocked(helper);
        helper.startSequence()
                .thenWaitUntil(() -> indexed(helper, mainframe))
                .thenExecute(() -> {
                    runOn(helper, mainframe, NetworkEngines.NEXTGRE_IQL.program());
                    says(helper, prompt(helper, mainframe, "iql CREATE VIEW stone AS QUERY items"), "CREATE VIEW");
                    says(helper, prompt(helper, mainframe, "iql QUERY stone"), "obblestone");
                    says(helper, prompt(helper, mainframe, "iql CREATE PROCEDURE look AS QUERY items"),
                            "CREATE PROCEDURE");
                    says(helper, prompt(helper, mainframe, "iql EXEC look"), "look ran 1 statement");
                    says(helper, prompt(helper, mainframe, "iql DROP VIEW stone"), "DROP VIEW");
                    says(helper, prompt(helper, mainframe, "iql CREATE DATABASE shop"), "CREATE DATABASE");
                    says(helper, prompt(helper, mainframe, "iql CREATE TABLE shop.orders (id INT)"), "CREATE TABLE");
                    says(helper, prompt(helper, mainframe, "iql INSERT INTO shop.orders VALUES (1), (2)"),
                            "INSERT 0 2");
                    runOn(helper, mainframe, NetworkEngines.PROPHET_DATABASE.program());
                    says(helper, prompt(helper, mainframe, "iql DELETE FROM shop.orders WHERE id = 1"),
                            "1 row deleted.");
                    says(helper, prompt(helper, mainframe, "iql DROP TABLE shop.orders"), "Table dropped.");
                })
                .thenSucceed();
    }

    /** Several statements typed at once are each answered, in order. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void prompt_answersEachStatementOfALine(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = stocked(helper);
        helper.startSequence()
                .thenWaitUntil(() -> indexed(helper, mainframe))
                .thenExecute(() -> {
                    final List<ICliComputer.StatementResult> answers = cli(helper, mainframe).runStatements(
                            "CREATE VIEW stone AS QUERY items; QUERY stone; COUNT cobblestone", 64);
                    helper.assertValueEqual(answers.size(), 3, "the statements answered");
                    helper.assertTrue(answers.stream().allMatch(ICliComputer.StatementResult::ok),
                            "each one runs: " + answers);
                    helper.assertValueEqual(answers.get(2).rows().getFirst().quantity(), STOCK, "the COUNT's answer");
                    says(helper, prompt(helper, mainframe, "iql -- nothing here"), "usage: iql <statement>");
                })
                .thenSucceed();
    }

    /** A mistake in one statement is found before any of them runs, and names the statement. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void script_withAMistakeRunsNothing(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = stocked(helper);
        helper.startSequence()
                .thenWaitUntil(() -> indexed(helper, mainframe))
                .thenExecute(() -> {
                    says(helper, prompt(helper, mainframe, "iql DROP 10 cobblestone; FROBNICATE 1 thing"),
                            "syntax error in 'FROBNICATE 1 thing'");
                    helper.assertTrue(cli(helper, mainframe).writeFile("broken.iql",
                            "DROP 10 cobblestone;\nCREATE TABLE prices (item;\n").ok(), "the file is written");
                    final ICliComputer.FsResult refused = cli(helper, mainframe).runScript("broken.iql");
                    helper.assertTrue(!refused.ok() && refused.message().english().contains("broken.iql")
                                    && refused.message().english().contains("CREATE TABLE prices (item"),
                            "the file and the statement are named; got " + refused.message().english());
                    says(helper, prompt(helper, mainframe, "iql DROP 1 cobblestone; WAIT 5s"), "WAIT pauses");
                })
                .thenExecuteAfter(20, () -> left(helper, mainframe, STOCK))
                .thenSucceed();
    }

    /** A file the studio saved runs whole at the prompt, table statements and reads and all, each answered. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void run_readsAFileAsTheStudioSavesIt(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = stocked(helper);
        helper.startSequence()
                .thenWaitUntil(() -> indexed(helper, mainframe))
                .thenExecute(() -> {
                    helper.assertTrue(cli(helper, mainframe).writeFile("shop.iql", SAVED_BY_THE_STUDIO).ok(),
                            "the file is written");
                    final List<String> said = TestShell.shell(helper, mainframe, "run shop.iql");
                    says(helper, said, "torch");
                    says(helper, said, "Cobblestone");
                    helper.assertValueEqual(rows(helper, mainframe), 1, "the rows its INSERT wrote");
                    query(helper, mainframe, "DROP DATABASE shop");
                })
                .thenSucceed();
    }

    /** What a program hands over to be run goes the same way, and its answer is the last statement's. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void program_runsAFileAsTheStudioSavesIt(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = stocked(helper);
        helper.startSequence()
                .thenWaitUntil(() -> indexed(helper, mainframe))
                .thenExecute(() -> {
                    final IqlService iql = mainframe.services().iql();
                    helper.assertTrue(iql != null, "the Mainframe reaches its own engine");
                    final IqlEngine.Outcome last = iql.runEach(SAVED_BY_THE_STUDIO);
                    helper.assertTrue(last.ok() && !last.rows().isEmpty(),
                            "the last QUERY's rows; said " + last.message());
                    helper.assertValueEqual(rows(helper, mainframe), 1, "the rows its INSERT wrote");
                    query(helper, mainframe, "DROP DATABASE shop");
                    runOn(helper, mainframe, NetworkEngines.PROPHET_DATABASE.program());
                    final IqlEngine.Outcome kept = iql.runEach("KEEP cobblestone >= 10;\nSHOW STATES;\n");
                    helper.assertTrue(kept.ok() && kept.table().rows().size() == 1,
                            "an engine's own statements run from a program; said " + kept.message());
                })
                .thenSucceed();
    }

    /** A job whose script holds several statements runs them all, a WAIT leaving the rest to go on after it. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void job_runsItsWholeScriptAndMayWait(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = stocked(helper);
        helper.startSequence()
                .thenWaitUntil(() -> indexed(helper, mainframe))
                .thenExecute(() -> job(mainframe, "tidy", "-- twice\nDROP 10 cobblestone;\nWAIT 2s;\n"
                        + "DROP 5\ncobblestone;\n"))
                .thenWaitUntil(() -> left(helper, mainframe, STOCK - 10L))
                .thenExecute(() -> helper.assertTrue(mainframe.waitsFor(IqlEngine.jobActor("tidy")),
                        "the rest waits for its time"))
                .thenWaitUntil(() -> left(helper, mainframe, STOCK - 15L))
                .thenExecute(() -> helper.assertTrue(warnings(helper, mainframe).isEmpty(),
                        "and nothing is said of it: " + warnings(helper, mainframe)))
                .thenSucceed();
    }

    /** A job that stops says so in the network's event log, once, naming the statement. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void job_thatStopsSaysSoInTheEventLog(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = stocked(helper);
        helper.startSequence()
                .thenWaitUntil(() -> indexed(helper, mainframe))
                .thenExecute(() -> {
                    mainframe.installAutomationEngine();
                    query(helper, mainframe, "CREATE JOB lost AS { QUERY items; EXEC nowhere } EVERY 5t");
                })
                .thenWaitUntil(() -> helper.assertFalse(warnings(helper, mainframe).isEmpty(), "it says it stopped"))
                .thenExecuteAfter(60, () -> {
                    final List<String> said = warnings(helper, mainframe);
                    helper.assertValueEqual(said.size(), 1, "how many times it says so");
                    helper.assertTrue(said.getFirst().contains("the job lost stopped at statement 2")
                            && said.getFirst().contains("nowhere"), "it names the job, the statement and why: " + said);
                })
                .thenSucceed();
    }

    /** What a script job is held to as it is made: every statement in it reads, a WAIT among them as in any body. */
    @GameTest(template = ARENA)
    public static void misread_namesTheStatementAJobCouldNotRead(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = stocked(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> good = mainframe.networkOperations().statementsOf(
                            "DROP 1 cobblestone\nWAIT 5s\nCREATE TABLE t (n INT)\n");
                    helper.assertValueEqual(good.size(), 3, "a statement a line");
                    helper.assertTrue(mainframe.networkOperations().misread(good, true) == null, "each of them reads");
                    helper.assertTrue(mainframe.networkOperations().misread(good, false) != null,
                            "but a WAIT outside a body pauses nothing");
                    final Text wrong = mainframe.networkOperations().misread(
                            List.of("DROP 1 cobblestone", "KEEP cobblestone >= 10"), true);
                    helper.assertTrue(wrong != null && GameText.resolve(wrong).contains("KEEP cobblestone >= 10"),
                            "what this engine has no word for is named; got " + wrong);
                })
                .thenSucceed();
    }

    /** A worksheet on the Prophet Database is cut by what that engine reads: its procedures whole, its lines apart. */
    @GameTest(template = ARENA)
    public static void prophetWorksheet_keepsItsProceduresWhole(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = stocked(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    runOn(helper, mainframe, NetworkEngines.PROPHET_DATABASE.program());
                    final List<String> statements = mainframe.networkOperations().statementsOf("""
                            CREATE OR REPLACE PROCEDURE restock (n IN NUMBER) IS
                            BEGIN
                              CRAFT n torch;
                              CRAFT n chest;
                            END restock;
                            /
                            KEEP cobblestone >= 10
                            SHOW STATES
                            SHOW PDBS
                            """);
                    helper.assertValueEqual(statements.size(), 4, "the statements of " + statements);
                    helper.assertTrue(statements.getFirst().startsWith("CREATE OR REPLACE PROCEDURE restock")
                            && statements.getFirst().endsWith("END restock"), "the procedure is one: " + statements);
                    helper.assertTrue(mainframe.networkOperations().misread(statements, false) == null,
                            "and each of them reads; got " + mainframe.networkOperations().misread(statements, false));
                })
                .thenSucceed();
    }

    /* A storage network with a server that keeps databases and {@link #STOCK} cobblestone in it. */
    private static MainframeBlockEntity stocked(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        helper.runAfterDelay(SETTLE, () -> {
            NetworkFixtures.seededRack(helper).unitHost(0)
                    .installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
            NetworkFixtures.seededRack(helper).getServerStorage(0).insert(Items.COBBLESTONE, STOCK);
        });
        return mainframe;
    }

    private static void indexed(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        helper.assertTrue(mainframe.networkIndex().snapshot().values().stream().mapToLong(Long::longValue).sum()
                == STOCK, "the network indexes its stone");
    }

    private static void left(final GameTestHelper helper, final MainframeBlockEntity mainframe, final long wanted) {
        final long held = NetworkStorage.of(helper.getLevel(), mainframe.networkUuid()).count(Items.COBBLESTONE);
        helper.assertValueEqual(held, wanted, "the cobblestone left");
    }

    private static void runOn(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                              final ResourceLocation engine) {
        mainframe.installEngine(engine);
        helper.assertTrue(mainframe.activateEngine(engine), engine + " plans the network's work");
    }

    /* A job kept as the Automation Manager keeps a script's, which runs once: its stock never comes back up. */
    private static void job(final MainframeBlockEntity mainframe, final String name, final String script) {
        mainframe.installAutomationEngine();
        mainframe.iqlCatalog().put(IqlSavedObject.from(IqlDefinition.create(IqlDefinition.ObjectType.JOB, name, script,
                IqlDefinition.TriggerKind.WHEN, "qty(cobblestone) >= " + STOCK)));
        mainframe.markIqlCatalogChanged();
    }

    private static ServerCliComputer cli(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return new ServerCliComputer(mainframe, helper.getLevel());
    }

    private static List<String> prompt(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                       final String line) {
        return TestShell.fullShell(helper, mainframe, line);
    }

    private static void says(final GameTestHelper helper, final List<String> lines, final String text) {
        helper.assertTrue(TestShell.says(lines, text), "it says \"" + text + "\"; got " + lines);
    }

    private static void query(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                              final String statement) {
        final IqlEngine.Outcome outcome = NetworkFixtures.runIql(mainframe, cli(helper, mainframe), statement);
        helper.assertTrue(outcome.ok(), statement + " runs; said " + outcome.message());
    }

    private static int rows(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return DatabaseStore.of(helper.getLevel().getServer()).named(mainframe.networkUuid().value(), "shop")
                .table("prices").rowCount();
    }

    private static List<String> warnings(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return NetworkEventLog.of(helper.getLevel()).newest(mainframe.networkUuid(), helper.getLevel().getGameTime(),
                event -> event.level() == EventLevel.WARN, 20).stream().map(NetworkEvent::message)
                .map(GameText::resolve).toList();
    }
}
