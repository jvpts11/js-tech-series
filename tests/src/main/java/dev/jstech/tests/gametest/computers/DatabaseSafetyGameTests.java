/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.DbTable;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.database.TableHolds;
import dev.jstech.computers.database.TableSeal;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.prophet.ProphetEngine;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a network's databases never lose by a statement: what a transaction emptied or dropped, what a player who left
 * had open, a blockchain table's rows, the items a shared database holds, a backup larger than a file, and a procedure
 * whose replacement was refused.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DatabaseSafetyGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 14;
    private static final int ROWS = 64;
    private static final int STOCK = 200;
    private static final long HELD = 64L;
    /* The columns of a blockchain table, its own one and the chain's. */
    private static final String LEDGER = " (who TEXT, chain_day INT, chain_block INT, chain_hash TEXT)";
    /* Rows enough, each this long, for a backup no single file holds. */
    private static final int LONG_ROWS = 50;
    private static final int LINE = 1_000;
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos CABLE = new BlockPos(2, 2, 2);
    private static final BlockPos RACK = new BlockPos(3, 2, 2);
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");
    private static final ResourceLocation PROPHET = NetworkEngines.PROPHET_DATABASE.program();

    private DatabaseSafetyGameTests() {
    }

    /** ROLLBACK brings back a table emptied or dropped in its transaction, and takes away one made in it. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void rollback_bringsBackATableEmptiedOrDropped(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "USE shop");
                    ok(helper, mainframe, "CREATE TABLE orders (item TEXT PRIMARY KEY, qty INT)");
                    ok(helper, mainframe, "INSERT INTO orders VALUES ('torch', 64), ('coal', 8)");
                    ok(helper, mainframe, "BEGIN TRANSACTION");
                    ok(helper, mainframe, "TRUNCATE TABLE orders");
                    helper.assertValueEqual(rows(helper, mainframe, "orders"), 0, "the table is emptied");
                    ok(helper, mainframe, "ROLLBACK");
                    helper.assertValueEqual(rows(helper, mainframe, "orders"), 2, "both rows are back");
                    helper.assertValueEqual(table(helper, mainframe, "orders").rows().getFirst().getFirst().shown(),
                            "torch", "in the order they were in");
                    ok(helper, mainframe, "BEGIN TRANSACTION");
                    ok(helper, mainframe, "INSERT INTO orders VALUES ('iron', 1)");
                    ok(helper, mainframe, "DROP TABLE orders");
                    helper.assertTrue(table(helper, mainframe, "orders") == null, "the table is dropped");
                    ok(helper, mainframe, "ROLLBACK");
                    helper.assertValueEqual(rows(helper, mainframe, "orders"), 2,
                            "it is back with the rows it had before the transaction");
                    ok(helper, mainframe, "BEGIN TRANSACTION");
                    ok(helper, mainframe, "CREATE TABLE drafts (n INT)");
                    ok(helper, mainframe, "INSERT INTO drafts VALUES (1)");
                    ok(helper, mainframe, "ROLLBACK");
                    helper.assertTrue(table(helper, mainframe, "drafts") == null, "a table made in it is gone");
                    ok(helper, mainframe, "DROP DATABASE shop");
                })
                .thenSucceed();
    }

    /** What no rollback could undo is refused inside a transaction, and changes nothing. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void transaction_refusesWhatItCouldNotUndo(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "USE shop");
                    ok(helper, mainframe, "CREATE TABLE orders (item TEXT, qty INT)");
                    ok(helper, mainframe, "INSERT INTO orders VALUES ('torch', 64)");
                    ok(helper, mainframe, "BEGIN TRANSACTION");
                    refused(helper, mainframe, "DROP DATABASE shop", "its files would be gone");
                    refused(helper, mainframe, "TRUNCATE DATABASE shop", "every table at once");
                    refused(helper, mainframe, "ALTER TABLE orders ADD COLUMN note TEXT", "every row in its place");
                    ok(helper, mainframe, "COMMIT");
                    helper.assertValueEqual(rows(helper, mainframe, "orders"), 1, "nothing was touched");
                    ok(helper, mainframe, "ALTER TABLE orders ADD COLUMN note TEXT");
                    ok(helper, mainframe, "DROP DATABASE shop");
                })
                .thenSucceed();
    }

    /** A player who leaves with a transaction open has it undone, and it holds them back no more when they return. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void leaving_undoesTheTransactionLeftOpen(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final UUID player = UUID.randomUUID();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "CREATE TABLE shop.orders (item TEXT, qty INT)");
                    ok(helper, mainframe, "INSERT INTO shop.orders VALUES ('torch', 64)");
                    Acting.as(player, () -> {
                        ok(helper, mainframe, "BEGIN TRANSACTION");
                        ok(helper, mainframe, "DELETE FROM shop.orders");
                    });
                    helper.assertTrue(RowRunner.inTransaction(mainframe.networkUuid(), player.toString()),
                            "the player has a transaction open");
                    RowRunner.rollBackAll(helper.getLevel().getServer(), player);
                    helper.assertFalse(RowRunner.inTransaction(mainframe.networkUuid(), player.toString()),
                            "it is closed as they leave");
                    ok(helper, mainframe, "USE shop");
                    helper.assertValueEqual(rows(helper, mainframe, "orders"), 1, "and what it deleted is back");
                    ok(helper, mainframe, "DROP DATABASE shop");
                })
                .thenSucceed();
    }

    /** A blockchain table whose newest row is fresh is not emptied nor dropped with its database either. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void blockchainTable_isKeptFromItsDatabasesStatements(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "USE shop");
                    ok(helper, mainframe, "CREATE TABLE notes (line TEXT)");
                    ok(helper, mainframe, "INSERT INTO notes VALUES ('one')");
                    ok(helper, mainframe, "CREATE TABLE ledger" + LEDGER);
                    table(helper, mainframe, "ledger").seal(TableSeal.BLOCKCHAIN);
                    ok(helper, mainframe, "INSERT INTO ledger VALUES ('ana')");
                    refused(helper, mainframe, "TRUNCATE DATABASE shop", "its record may not be emptied");
                    refused(helper, mainframe, "DROP DATABASE shop", "its record is too fresh");
                    helper.assertValueEqual(rows(helper, mainframe, "ledger"), 1, "the record is whole");
                    helper.assertValueEqual(rows(helper, mainframe, "notes"), 1, "and nothing beside it was touched");
                    table(helper, mainframe, "ledger").seal(TableSeal.NONE);
                    ok(helper, mainframe, "TRUNCATE DATABASE shop");
                    ok(helper, mainframe, "DROP DATABASE shop");
                })
                .thenSucceed();
    }

    /** A database that shares the network's disks goes on sharing them, and holding its items, once given a file. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void addFile_leavesASharedDatabasesItemsHeld(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final StorageKey stone = StorageKey.of(Items.COBBLESTONE);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> TestWorldBuilder.forGameTest(helper).blockEntity(RACK,
                        ServerRackBlockEntity.class).getServerStorage(0).insert(Items.COBBLESTONE, STOCK))
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().snapshot()
                        .getOrDefault(stone, 0L) == STOCK, "the network indexes the stone"))
                .thenExecute(() -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "USE shop");
                    ok(helper, mainframe, "CREATE TABLE ores AS ITEMS");
                    ok(helper, mainframe, "MOVE 64 cobblestone FROM items TO shop.ores");
                    ok(helper, mainframe, "ALTER DATABASE shop ADD FILE ON " + serverName(helper, mainframe));
                    final Database shop = shop(helper, mainframe);
                    helper.assertTrue(shop.shared(), "it still shares the network's disks");
                    TableHolds.keep(mainframe);
                    final DbTable ores = shop.table("ores");
                    helper.assertValueEqual(TableHolds.heldOf(mainframe, shop, ores,
                            TableHolds.keyOf(stone, helper.getLevel().registryAccess())), HELD,
                            "and the network still holds its items for it");
                    ok(helper, mainframe, "DROP DATABASE shop WITH ITEMS");
                })
                .thenSucceed();
    }

    /**
     * A backup longer than one file goes on in the files beside it and comes back whole, and leaves a blockchain
     * table with every row it has now.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void restore_readsALongBackupAndLeavesABlockchainTable(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> runProphetOnDebian(helper, mainframe))
                .thenWaitUntil(() -> helper.assertTrue(mainframe.runningEngine() instanceof ProphetEngine,
                        "the Prophet Database runs"))
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "USE shop");
                    ok(helper, mainframe, "CREATE TABLE notes (line TEXT)");
                    for (int i = 0; i < LONG_ROWS; i++) {
                        ok(helper, mainframe, "INSERT INTO notes VALUES ('" + "x".repeat(LINE) + "')");
                    }
                    ok(helper, mainframe, "CREATE TABLE ledger" + LEDGER);
                    table(helper, mainframe, "ledger").seal(TableSeal.BLOCKCHAIN);
                    ok(helper, mainframe, "INSERT INTO ledger VALUES ('ana')");
                    ok(helper, mainframe, "BACKUP DATABASE shop");
                    ok(helper, mainframe, "INSERT INTO ledger VALUES ('bia')");
                    ok(helper, mainframe, "DELETE FROM notes");
                    ok(helper, mainframe, "RESTORE DATABASE shop");
                    ok(helper, mainframe, "USE shop");
                    helper.assertValueEqual(rows(helper, mainframe, "notes"), LONG_ROWS, "every note is back");
                    helper.assertValueEqual(rows(helper, mainframe, "ledger"), 2,
                            "and the record keeps the row added after the backup");
                    table(helper, mainframe, "ledger").seal(TableSeal.NONE);
                    ok(helper, mainframe, "DROP DATABASE shop");
                })
                .thenSucceed();
    }

    /** A procedure whose replacement is refused stays as it was. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void createOrReplace_keepsTheOldProcedureWhenRefused(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> runProphetOnDebian(helper, mainframe))
                .thenWaitUntil(() -> helper.assertTrue(mainframe.runningEngine() instanceof ProphetEngine,
                        "the Prophet Database runs"))
                .thenExecute(() -> {
                    ok(helper, mainframe, "CREATE OR REPLACE PROCEDURE restock IS BEGIN QUERY items; END;");
                    final IqlSavedObject before = procedure(mainframe);
                    helper.assertTrue(before != null, "the procedure is made");
                    ok(helper, mainframe, "CREATE PLUGGABLE DATABASE team_red");
                    ok(helper, mainframe, "ALTER PLUGGABLE DATABASE team_red OPEN READ ONLY");
                    ok(helper, mainframe, "ALTER SESSION SET CONTAINER = team_red");
                    refused(helper, mainframe, "CREATE OR REPLACE PROCEDURE restock IS BEGIN QUERY servers; END;",
                            "the catalogue is open read only");
                    helper.assertTrue(before.equals(procedure(mainframe)), "the old one is still there");
                    ok(helper, mainframe, "ALTER SESSION SET CONTAINER = CDB$ROOT");
                    ok(helper, mainframe, "CREATE OR REPLACE PROCEDURE restock IS BEGIN QUERY servers; END;");
                    helper.assertTrue(procedure(mainframe) != null && procedure(mainframe).body().contains("servers"),
                            "and an accepted one takes its place");
                })
                .thenSucceed();
    }

    /* The Mainframe with Debian on it, whose disk takes the engine's files, running the Prophet Database. */
    private static void runProphetOnDebian(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        mainframe.uninstallOs();
        helper.assertTrue(mainframe.installOs(DEBIAN), "the Mainframe runs Debian");
        mainframe.installEngine(PROPHET);
        mainframe.activateEngine(PROPHET);
    }

    private static IqlSavedObject procedure(final MainframeBlockEntity mainframe) {
        return mainframe.iqlCatalog().get(IqlDefinition.ObjectType.PROCEDURE, "restock");
    }

    private static IqlEngine.Outcome query(final MainframeBlockEntity mainframe, final String statement) {
        if (!(mainframe.getLevel() instanceof ServerLevel level)) {
            throw new IllegalStateException("the Mainframe is not in a server's world");
        }
        return mainframe.networkOperations().query(IqlEngine.viewOf(new ServerCliComputer(mainframe, level)),
                statement, ROWS);
    }

    private static void ok(final GameTestHelper helper, final MainframeBlockEntity mainframe, final String statement) {
        final IqlEngine.Outcome outcome = query(mainframe, statement);
        helper.assertTrue(outcome.ok(), statement + " runs; said " + outcome.message());
    }

    private static void refused(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                final String statement, final String why) {
        final IqlEngine.Outcome outcome = query(mainframe, statement);
        helper.assertFalse(outcome.ok(), statement + " is refused, " + why + "; said " + outcome.message());
    }

    private static Database shop(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return DatabaseStore.of(helper.getLevel().getServer()).named(mainframe.networkUuid().value(), "shop");
    }

    private static DbTable table(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                 final String name) {
        return shop(helper, mainframe).table(name);
    }

    private static int rows(final GameTestHelper helper, final MainframeBlockEntity mainframe, final String table) {
        return table(helper, mainframe, table).rowCount();
    }

    /* The hostname of the network's server, which a statement names it by. */
    private static String serverName(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        for (final NetworkHosts.Host host : HostIndex.hostsOf(helper.getLevel(), mainframe.networkUuid())) {
            if (host.slot() >= 0) {
                return host.hostname();
            }
        }
        throw new IllegalStateException("the network has no server");
    }

    /** A running Mainframe, a cable and a rack with one server running Debian, the rack behind the cable. */
    private static MainframeBlockEntity storageNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE, ComputingModule.HBW_CABLE);
        TestWorldBuilder.forGameTest(helper).placeSeededRack(RACK, Direction.EAST).unitHost(0).installOs(DEBIAN);
        return mainframe;
    }
}
