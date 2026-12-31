/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.engine.NearData;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.prophet.ProphetEngine;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.CraftFiles;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Prophet Database's features on a Standard Mainframe, which runs 12c: each answered from the version it came in,
 * and refused before it; pluggable catalogues, queues, materialized views, Flashback Query, EXPLAIN PLAN, In-Memory
 * items and PL/IQL. Prophet YourIQL keeps saved objects; NextgreIQL runs near the data once its extension is made.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ProphetFeaturesGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 14;
    private static final int ROWS = 64;
    private static final ResourceLocation PROPHET = NetworkEngines.PROPHET_DATABASE.program();
    /* Where the engine on Debian puts a catalogue it unplugs, and as many brackets as a file holds. */
    private static final String CATALOGUE = "/u01/app/prophet/oradata/bomb.pdb";
    private static final int BRACKETS = 32_000;
    /* The column of LIST BACKUPS that says where a backup is. */
    private static final int PATH_COLUMN = 2;

    private ProphetFeaturesGameTests() {
    }

    /** 12c answers what came by 12c and refuses what came after, naming the version it needs. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void features_areAnsweredFromTheirVersionOn(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, PROPHET);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    ok(helper, net, "PARTITION ITEMS BY MOD");
                    ok(helper, net, "UNPARTITION ITEMS");
                    final IqlEngine.Outcome autonomous = query(helper, net, "ALTER SYSTEM SET AUTONOMOUS = ON");
                    helper.assertTrue(!autonomous.ok() && autonomous.message().contains("ORA-00439")
                                    && autonomous.message().contains("18c"),
                            "Autonomous came in 18c; said " + autonomous.message());
                    final IqlEngine.Outcome chain = query(helper, net, "CREATE BLOCKCHAIN TABLE ledger (who TEXT)");
                    helper.assertTrue(!chain.ok() && chain.message().contains("ORA-00439"),
                            "blockchain tables came in 21c; said " + chain.message());
                    final IqlEngine.Outcome listed = query(helper, net, "SHOW FEATURES");
                    helper.assertTrue(listed.ok() && listed.table().rows().size() >= 10,
                            "the features are listed; said " + listed.message());
                })
                .thenSucceed();
    }

    /** A pluggable catalogue is made, opened, worked in, closed, unplugged into a file and plugged back. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void catalogues_plugUnplugAndKeepTheirOwnStates(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, PROPHET);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    // A Mainframe runs Linux or Frames, whose disk takes the file a catalogue is unplugged into.
                    net.mainframe().uninstallOs();
                    helper.assertTrue(net.mainframe().installOs(ResourceLocation.fromNamespaceAndPath(
                            JsComputers.MODID, "debian")), "the Mainframe runs Debian");
                    net.mainframe().installEngine(PROPHET);
                    net.mainframe().activateEngine(PROPHET);
                })
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    ok(helper, net, "CREATE PLUGGABLE DATABASE team_red");
                    ok(helper, net, "ALTER PLUGGABLE DATABASE team_red OPEN");
                    ok(helper, net, "ALTER SESSION SET CONTAINER = team_red");
                    ok(helper, net, "KEEP oak_planks >= 4");
                    ok(helper, net, "ALTER SESSION SET CONTAINER = CDB$ROOT");
                    final IqlEngine.Outcome pdbs = query(helper, net, "SHOW PDBS");
                    helper.assertTrue(pdbs.ok() && pdbs.table().rows().size() == 1, "the catalogue is listed; said "
                            + pdbs.message());
                    final IqlEngine.Outcome open = query(helper, net, "ALTER PLUGGABLE DATABASE team_red UNPLUG"
                            + " INTO 'team_red.pdb'");
                    helper.assertTrue(!open.ok() && open.message().contains("ORA-65025"),
                            "an open catalogue is not unplugged; said " + open.message());
                    ok(helper, net, "ALTER PLUGGABLE DATABASE team_red CLOSE");
                    ok(helper, net, "ALTER PLUGGABLE DATABASE team_red UNPLUG INTO 'team_red.pdb'");
                    helper.assertTrue(query(helper, net, "SHOW PDBS").table().rows().isEmpty(), "unplugged, gone");
                    ok(helper, net, "CREATE PLUGGABLE DATABASE team_red USING 'team_red.pdb'");
                    helper.assertTrue(query(helper, net, "SHOW PDBS").table().rows().size() == 1,
                            "plugged back from its file");
                })
                .thenSucceed();
    }

    /**
     * A catalogue's file any player can write holds nothing but brackets, enough to overflow whoever reads it one
     * inside another; a watch, which fires inside the Mainframe's tick, plugs it in. It is refused, and all goes on.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void catalogues_refuseAFileOfBracketsWhoeverPlugsItIn(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, PROPHET);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    net.mainframe().uninstallOs();
                    helper.assertTrue(net.mainframe().installOs(ResourceLocation.fromNamespaceAndPath(
                            JsComputers.MODID, "debian")), "the Mainframe runs Debian");
                    net.mainframe().installEngine(PROPHET);
                    net.mainframe().activateEngine(PROPHET);
                })
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    ok(helper, net, "CREATE PLUGGABLE DATABASE team_red");
                    ok(helper, net, "ALTER PLUGGABLE DATABASE team_red UNPLUG INTO 'bomb.pdb'");
                    final ServerCliComputer shell = new ServerCliComputer(net.mainframe(), helper.getLevel());
                    helper.assertTrue(shell.readFile(CATALOGUE).ok(), "the catalogue's file is on the disk");
                    helper.assertTrue(shell.writeMade(CATALOGUE, "{a:" + "[".repeat(BRACKETS)).ok(),
                            "and is written over");
                    final IqlEngine.Outcome plugged = query(helper, net,
                            "CREATE PLUGGABLE DATABASE x USING 'bomb.pdb'");
                    helper.assertTrue(!plugged.ok(), "typed, it is refused; said " + plugged.message());
                    ok(helper, net, "WATCH oak_planks < 999 DO CREATE PLUGGABLE DATABASE x USING 'bomb.pdb'");
                })
                .thenIdle(SETTLE * 5)
                .thenExecute(() -> helper.assertTrue(query(helper, net, "SHOW PDBS").ok(),
                        "fired by a watch it is refused too, and the engine goes on"))
                .thenSucceed();
    }

    /**
     * A backup is text on a disk and says which database it is: one that was made to say it is another brings back what
     * it holds as a database of its own, and the other keeps its place.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void restore_takesThePlaceOfNoDatabaseButItsOwn(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, PROPHET);
        final DatabaseStore store = DatabaseStore.of(helper.getLevel().getServer());
        // A database's files are kept by the network's servers, which take a system to keep any.
        net.rack().unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    net.mainframe().uninstallOs();
                    helper.assertTrue(net.mainframe().installOs(ResourceLocation.fromNamespaceAndPath(
                            JsComputers.MODID, "debian")), "the Mainframe runs Debian");
                    net.mainframe().installEngine(PROPHET);
                    net.mainframe().activateEngine(PROPHET);
                })
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    ok(helper, net, "CREATE DATABASE mine");
                    ok(helper, net, "CREATE DATABASE theirs");
                    ok(helper, net, "BACKUP DATABASE mine");
                    final UUID network = net.mainframe().networkUuid().value();
                    final Database theirs = store.named(network, "theirs");
                    final Database mine = store.named(network, "mine");
                    final String path = query(helper, net, "LIST BACKUPS").table().rows().getFirst().get(PATH_COLUMN)
                            .english();
                    final ServerCliComputer shell = new ServerCliComputer(net.mainframe(), helper.getLevel());
                    final String text = shell.readFile(path).message().english();
                    final String said = text.replace(NbtUtils.createUUID(mine.id()).toString(),
                            NbtUtils.createUUID(theirs.id()).toString());
                    helper.assertFalse(said.equals(text), "the backup says whose it is");
                    helper.assertTrue(shell.writeMade(path, said).ok(), "and is made to say another's");
                    ok(helper, net, "RESTORE DATABASE mine");
                    helper.assertTrue(store.byId(theirs.id()) == theirs, "the other database keeps its place");
                    final Database back = store.named(network, "mine");
                    helper.assertTrue(back != null && !back.id().equals(theirs.id()), "and mine is back beside it");
                    helper.assertTrue(shell.writeMade(path, "{Name:\"mine\"}").ok(), "with no id at all,");
                    helper.assertFalse(query(helper, net, "RESTORE DATABASE mine").ok(), "it is refused");
                })
                .thenSucceed();
    }

    /** A queue gives its messages back oldest first. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void queues_giveTheOldestMessageFirst(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, PROPHET);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    ok(helper, net, "CREATE QUEUE orders");
                    ok(helper, net, "ENQUEUE orders 'craft 64 torches'");
                    ok(helper, net, "ENQUEUE orders 'craft 8 chests'");
                    final IqlEngine.Outcome first = query(helper, net, "DEQUEUE orders");
                    helper.assertTrue(first.ok() && first.message().contains("craft 64 torches"),
                            "the oldest comes first; said " + first.message());
                    refused(helper, net, "ENQUEUE nowhere 'x'", "a queue that does not exist");
                })
                .thenSucceed();
    }

    /** A materialized view keeps a query's rows as a table, read as any table. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void materializedViews_keepAQuerysRows(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, PROPHET);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    ok(helper, net, "CREATE MATERIALIZED VIEW logs REFRESH EVERY 5 MINUTES AS"
                            + " QUERY item, qty FROM items WHERE item LIKE '%log%'");
                    final IqlEngine.Outcome read = query(helper, net, "QUERY * FROM logs");
                    helper.assertTrue(read.ok() && read.table().rows().size() == 1,
                            "the view's table holds the logs' row; said " + read.message());
                    ok(helper, net, "REFRESH MATERIALIZED VIEW logs");
                    ok(helper, net, "DROP MATERIALIZED VIEW logs");
                    refused(helper, net, "QUERY * FROM logs", "dropped, its table goes with it");
                })
                .thenSucceed();
    }

    /** Flashback reads the stock as it was; a time older than the log reaches is refused. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void flashback_readsTheStockAsItWas(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, PROPHET);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    final IqlEngine.Outcome then = query(helper, net,
                            "QUERY item, qty FROM items AS OF 2 SECONDS AGO WHERE item = 'oak_log'");
                    helper.assertTrue(then.ok() && then.table().rows().size() == 1,
                            "the stock as it was, one row of logs; said " + then.message());
                    // A log not yet full reaches back to the start, so any moment is within reach.
                    helper.assertTrue(query(helper, net, "QUERY item, qty FROM items AS OF 3 HOURS AGO").ok(),
                            "a moment before the log began reads as the start");
                })
                .thenSucceed();
    }

    /** EXPLAIN PLAN answers a plan, each step with where it ran, in place of the rows. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void explainPlan_answersThePlanWithWhereEachStepRan(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, PROPHET);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    final IqlEngine.Outcome plan = query(helper, net,
                            "EXPLAIN PLAN FOR QUERY item, qty FROM items WHERE qty > 1");
                    helper.assertTrue(plan.ok(), "the plan is answered; said " + plan.message());
                    helper.assertValueEqual(plan.table().columns(), NearData.PLAN_COLUMNS, "the plan's columns");
                    helper.assertTrue(plan.table().rows().size() >= 2, "a step a row; " + plan.table().rows());
                })
                .thenSucceed();
    }

    /** An item kept in memory is listed, and let go. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void inMemory_keepsAnItemInMemory(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, PROPHET);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    ok(helper, net, "ALTER ITEM oak_log INMEMORY");
                    helper.assertTrue(query(helper, net, "SHOW INMEMORY").table().rows().size() == 1, "listed");
                    ok(helper, net, "ALTER ITEM oak_log NO INMEMORY");
                    helper.assertTrue(query(helper, net, "SHOW INMEMORY").table().rows().isEmpty(), "let go");
                })
                .thenSucceed();
    }

    /** A procedure written in PL/IQL is the network's own, run by a block. */
    @GameTest(template = ARENA, timeoutTicks = 900)
    public static void plIql_procedureRunsByABlock(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, PROPHET);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    ok(helper, net, "CREATE OR REPLACE PROCEDURE restock (n IN NUMBER DEFAULT 4) IS BEGIN"
                            + " CRAFT n oak_planks; END restock;");
                    ok(helper, net, "BEGIN restock(8); END;");
                })
                .thenWaitUntil(() -> helper.assertTrue(net.storage(helper.getLevel())
                                .count(StorageKey.of(Items.OAK_PLANKS)) >= 8,
                        "the planks are made up to 8"))
                .thenSucceed();
    }

    /** Data Guard says how it stands even with no standby. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void dataGuard_showsHowItStands(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, PROPHET);
        helper.startSequence()
                .thenWaitUntil(() -> ready(helper, net))
                .thenExecute(() -> {
                    final IqlEngine.Outcome shown = query(helper, net, "SHOW DATA GUARD");
                    helper.assertTrue(shown.ok(), "it says how it stands; said " + shown.message());
                    refused(helper, net, "SWITCHOVER", "no standby to switch with");
                })
                .thenSucceed();
    }

    /** Prophet YourIQL on a Standard Mainframe, 5.6, keeps saved views. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void yourIql_keepsSavedViewsFromFive(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, NetworkEngines.PROPHET_YOURIQL.program());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue("5.6".equals(net.mainframe().installedEngines()
                        .get(NetworkEngines.PROPHET_YOURIQL.program())), "5.6 is installed"))
                .thenExecute(() -> {
                    ok(helper, net, "CREATE VIEW low AS QUERY items WHERE qty < 64");
                    refused(helper, net, "KEEP oak_planks >= 4", "YourIQL keeps no states");
                })
                .thenSucceed();
    }

    /** NextgreIQL explains a query, and runs near the data once its extension is made. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void nextgre_makesItsNearScanExtensionAndExplains(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, NetworkEngines.NEXTGRE_IQL.program());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(net.mainframe().runningEngine() != null
                        && net.mainframe().runningEngine().def().program().equals(
                        NetworkEngines.NEXTGRE_IQL.program()), "NextgreIQL runs"))
                .thenExecute(() -> {
                    ok(helper, net, "CREATE EXTENSION nearscan");
                    final IqlEngine.Outcome plan = query(helper, net,
                            "EXPLAIN QUERY item, qty FROM items WHERE qty > 1");
                    helper.assertTrue(plan.ok() && plan.table().columns().equals(NearData.PLAN_COLUMNS),
                            "the plan is answered; said " + plan.message());
                    final IqlEngine.Outcome brief = query(helper, net, "EXPLAIN QUERY items WHERE qty > 1");
                    helper.assertTrue(brief.ok() && brief.table().columns().equals(NearData.PLAN_COLUMNS),
                            "and so is the short form's; said " + brief.message());
                    ok(helper, net, "DROP EXTENSION nearscan");
                })
                .thenSucceed();
    }

    /* A crafting network running {@code engine}, with the planks recipe and eight logs in its server. */
    private static TestWorldBuilder.CraftingNetwork network(final GameTestHelper helper,
                                                            final ResourceLocation engine) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.runAfterDelay(SETTLE, () -> {
            net.mainframe().installEngine(engine);
            net.mainframe().activateEngine(engine);
            net.cc().loadPattern(CraftFiles.oakPlanks());
            net.seed(Items.OAK_LOG, 8);
        });
        return net;
    }

    private static void ready(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        helper.assertTrue(net.mainframe().runningEngine() instanceof ProphetEngine, "the Prophet Database runs");
        helper.assertTrue(net.mainframe().networkIndex().snapshot().getOrDefault(StorageKey.of(Items.OAK_LOG), 0L)
                == 8L, "the network indexes the logs");
    }

    private static IqlEngine.Outcome query(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                           final String statement) {
        return net.mainframe().networkOperations().query(
                IqlEngine.viewOf(new ServerCliComputer(net.cc(), helper.getLevel())), statement, ROWS);
    }

    private static void ok(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                           final String statement) {
        final IqlEngine.Outcome outcome = query(helper, net, statement);
        helper.assertTrue(outcome.ok(), statement + " runs; said " + outcome.message());
    }

    private static void refused(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                final String statement, final String why) {
        final IqlEngine.Outcome outcome = query(helper, net, statement);
        helper.assertFalse(outcome.ok(), statement + " is refused, " + why + "; said " + outcome.message());
    }
}
