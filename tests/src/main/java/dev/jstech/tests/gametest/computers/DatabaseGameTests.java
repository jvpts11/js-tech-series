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
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.DbTable;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.prophet.ProphetEngine;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.operation.payload.iql.IqlPayloads;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The network's databases: a player's database made beside master with its files on the servers; tables, their rows
 * and their rules; a table of items holding real items; triggers, transactions, procedures with parameters and WAIT;
 * a file stored whole; what master refuses; and the statement an Operation keeps in the log.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DatabaseGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final int ROWS = 64;
    private static final int STOCK = 200;
    /* A small embedding model: its parameters and the window it reads. */
    private static final long PARAMETERS = 1_000_000L;
    private static final int WINDOW = 512;
    private static final BlockPos RACK = new BlockPos(3, 2, 2);

    private DatabaseGameTests() {
    }

    /** A database is made beside master, its files written on the servers, and dropped with them. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void createDatabase_isMadeBesideMasterAndDroppedAgain(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    final Database shop = database(helper, mainframe, "shop");
                    helper.assertTrue(shop != null, "the database is made");
                    helper.assertFalse(shop.fileServers().isEmpty(), "its files lie on the network's servers");
                    helper.assertTrue(IqlPayloads.ismsSchema(helper.getLevel(), mainframe, 1).databases().stream()
                            .anyMatch(db -> db.name().equals("shop")), "the studio is told of it");
                    refused(helper, mainframe, "CREATE DATABASE shop", "a second database of the same name");
                    refused(helper, mainframe, "DROP DATABASE master", "master cannot be dropped");
                    refused(helper, mainframe, "TRUNCATE DATABASE master", "nor emptied");
                    ok(helper, mainframe, "DROP DATABASE shop");
                    helper.assertTrue(database(helper, mainframe, "shop") == null, "and it is gone");
                })
                .thenSucceed();
    }

    /** A column that references another table's takes only what is there, and what it needs does not go. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void references_holdBothTablesToEachOther(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE quarry");
                    ok(helper, mainframe, "USE quarry");
                    ok(helper, mainframe, "CREATE TABLE people (who TEXT PRIMARY KEY, since INT)");
                    refused(helper, mainframe, "CREATE TABLE orders (id INT PRIMARY KEY, who TEXT REFERENCES nobody(who))",
                            "a table that is not there");
                    refused(helper, mainframe, "CREATE TABLE orders (id INT PRIMARY KEY, n INT REFERENCES people(since))",
                            "a column two rows may share");
                    ok(helper, mainframe, "CREATE TABLE orders (id INT PRIMARY KEY, who TEXT NOT NULL"
                            + " REFERENCES people(who), state TEXT DEFAULT 'open')");
                    ok(helper, mainframe, "INSERT INTO people VALUES ('mira', 121)");
                    ok(helper, mainframe, "INSERT INTO orders (id, who) VALUES (1, 'mira')");
                    refused(helper, mainframe, "INSERT INTO orders (id, who) VALUES (2, 'kai')", "nobody of that name");
                    refused(helper, mainframe, "UPDATE orders SET who = 'kai' WHERE id = 1", "nor changed to one");
                    refused(helper, mainframe, "DELETE FROM people WHERE who = 'mira'", "an order needs them");
                    refused(helper, mainframe, "UPDATE people SET who = 'noor' WHERE who = 'mira'", "under that name");
                    refused(helper, mainframe, "DROP TABLE people", "while another table references it");
                    ok(helper, mainframe, "UPDATE people SET since = 122 WHERE who = 'mira'");
                    final IsmsSchemaPayload.DbTable orders = IqlPayloads.ismsSchema(helper.getLevel(), mainframe, 1)
                            .databases().stream().filter(db -> db.name().equals("quarry")).findFirst().orElseThrow()
                            .tables().stream().filter(table -> table.name().equals("orders")).findFirst()
                            .orElseThrow();
                    helper.assertValueEqual(orders.referenceOf(1), "people(who)", "a tool is told what it references");
                    helper.assertValueEqual(orders.defaultOf(2), "'open'", "and its default, as IQL writes it");
                    ok(helper, mainframe, "DELETE FROM orders WHERE id = 1");
                    ok(helper, mainframe, "DELETE FROM people WHERE who = 'mira'");
                    ok(helper, mainframe, "DROP TABLE orders");
                    ok(helper, mainframe, "DROP TABLE people");
                })
                .thenSucceed();
    }

    /** A column that is there is made to reference another table's, once every row of it keeps to that. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void references_areAddedToAColumnThatIsThere(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE quarry");
                    ok(helper, mainframe, "USE quarry");
                    ok(helper, mainframe, "CREATE TABLE people (who TEXT PRIMARY KEY, since INT)");
                    ok(helper, mainframe, "CREATE TABLE orders (id INT PRIMARY KEY, who TEXT, qty INT)");
                    ok(helper, mainframe, "INSERT INTO people VALUES ('mira', 121)");
                    ok(helper, mainframe, "INSERT INTO orders VALUES (1, 'mira', 64), (2, 'kai', 8)");
                    refused(helper, mainframe, "ALTER TABLE orders ADD FOREIGN KEY (who) REFERENCES people (who)",
                            "an order of somebody who is not there");
                    refused(helper, mainframe, "ALTER TABLE orders ADD FOREIGN KEY (qty) REFERENCES people",
                            "a number that references a name");
                    refused(helper, mainframe, "ALTER TABLE orders ADD FOREIGN KEY (buyer) REFERENCES people",
                            "a column the table has not");
                    ok(helper, mainframe, "INSERT INTO orders VALUES (3, 'noor', 1)");
                    ok(helper, mainframe, "DELETE FROM orders WHERE id > 1");
                    ok(helper, mainframe, "ALTER TABLE orders ADD FOREIGN KEY (who) REFERENCES people");
                    refused(helper, mainframe, "INSERT INTO orders VALUES (2, 'kai', 8)", "nobody of that name");
                    refused(helper, mainframe, "DELETE FROM people WHERE who = 'mira'", "an order needs them");
                    ok(helper, mainframe, "CREATE TABLE visits (id INT PRIMARY KEY, who TEXT REFERENCES people)");
                    refused(helper, mainframe, "INSERT INTO visits VALUES (1, 'kai')", "no brackets means the key");
                    ok(helper, mainframe, "DROP DATABASE quarry");
                })
                .thenSucceed();
    }

    /** A player's table takes rows by its types and rules, changes and loses them, and QUERY reads them in full. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void tables_takeRowsByTheirRulesAndQueryReadsThem(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "USE shop");
                    ok(helper, mainframe, "CREATE TABLE prices (item ITEM PRIMARY KEY, price REAL NOT NULL,"
                            + " note TEXT DEFAULT 'new')");
                    ok(helper, mainframe, "INSERT INTO prices (item, price) VALUES ('diamond', 8.5),"
                            + " ('iron_ingot', 0.25), ('cobblestone', 0.01)");
                    refused(helper, mainframe, "INSERT INTO prices VALUES ('diamond', 9, 'again')",
                            "a primary key another row holds");
                    refused(helper, mainframe, "INSERT INTO prices (item) VALUES ('coal')",
                            "no price where one must be");
                    ok(helper, mainframe, "UPDATE prices SET price = price * 2 WHERE item = 'diamond'");
                    ok(helper, mainframe, "DELETE FROM prices WHERE price < 0.1");
                    final IqlEngine.Outcome read = query(mainframe, "QUERY item, price, note FROM shop.prices"
                            + " ORDER BY price DESC");
                    helper.assertTrue(read.ok() && read.table().rows().size() == 2, "two rows left; said "
                            + read.message());
                    helper.assertValueEqual(read.table().rows().get(0).get(1).english(), "17",
                            "the diamond's price doubled");
                    helper.assertValueEqual(read.table().rows().get(0).get(2).english(), "new",
                            "the note its default");
                    final IqlEngine.Outcome joined = query(mainframe, "QUERY p.item, i.qty FROM prices p"
                            + " JOIN master.items i ON i.item = p.item");
                    helper.assertTrue(joined.ok(), "a table joins the network's items; said " + joined.message());
                })
                .thenSucceed();
    }

    /** SELECT takes items; on a player's table it says to read rows with QUERY. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void select_onAPlayersTableSaysToUseQuery(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "CREATE TABLE shop.notes (line TEXT)");
                    final IqlEngine.Outcome select = query(mainframe, "SELECT * FROM shop.notes");
                    helper.assertTrue(!select.ok() && select.message().contains("QUERY"),
                            "SELECT points at QUERY; said " + select.message());
                })
                .thenSucceed();
    }

    /** A table of items holds real items apart; a database holding items refuses DROP until told WITH ITEMS. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void itemTables_holdRealItemsApart(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> rack(helper).getServerStorage(0).insert(Items.COBBLESTONE, STOCK))
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().snapshot()
                        .getOrDefault(StorageKey.of(Items.COBBLESTONE), 0L) == STOCK, "the network indexes the stone"))
                .thenExecute(() -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "CREATE TABLE shop.ores AS ITEMS (price REAL)");
                    ok(helper, mainframe, "MOVE 64 cobblestone FROM items TO shop.ores");
                    final DbTable ores = database(helper, mainframe, "shop").table("ores");
                    helper.assertValueEqual(ores.itemCount(), 64L, "the table holds the items it was given");
                    final String both = shown(query(mainframe, "QUERY i.qty, o.qty FROM items i JOIN shop.ores o"
                            + " ON o.item = i.item"));
                    helper.assertTrue(both.contains(STOCK - 64 + ", 64"),
                            "and the items table, master's, the rest; got " + both);
                    helper.assertTrue(shown(query(mainframe, "COUNT cobblestone")).contains(Integer.toString(STOCK)),
                            "a COUNT of the item is of all the network holds; got "
                                    + shown(query(mainframe, "COUNT cobblestone")));
                    final String each = shown(query(mainframe, "QUERY item FROM shop.ores"));
                    helper.assertTrue(each.contains("cobblestone") && !each.contains("minecraft:"),
                            "each table writes an item alike; got " + each);
                    refused(helper, mainframe, "INSERT INTO shop.ores VALUES ('diamond', 64, 1.0)",
                            "a row written in an item table would invent items");
                    refused(helper, mainframe, "DROP DATABASE shop", "a database holding items");
                    ok(helper, mainframe, "MOVE * FROM shop TO master.items");
                    helper.assertValueEqual(database(helper, mainframe, "shop").table("ores").itemCount(), 0L,
                            "and lets them go");
                    helper.assertValueEqual(NetworkStorage.of(helper.getLevel(), mainframe.networkUuid())
                            .count(Items.COBBLESTONE), (long) STOCK, "no item made or lost");
                    ok(helper, mainframe, "DROP DATABASE shop");
                })
                .thenSucceed();
    }

    /**
     * A table of items keeps the columns of its own that an UPDATE writes, by their types and rules, for as long as it
     * holds the kind; a transaction puts them back, and the items themselves no UPDATE changes.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void itemTables_keepTheirOwnColumns(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    rack(helper).getServerStorage(0).insert(Items.COBBLESTONE, STOCK);
                    rack(helper).getServerStorage(0).insert(Items.DIRT, STOCK);
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkIndex().snapshot()
                                .getOrDefault(StorageKey.of(Items.DIRT), 0L) == STOCK, "the network indexes the dirt"))
                .thenExecute(() -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "CREATE TABLE shop.ores AS ITEMS (price REAL DEFAULT 1.0, shelf INT UNIQUE)");
                    ok(helper, mainframe, "MOVE 64 cobblestone FROM items TO shop.ores");
                    ok(helper, mainframe, "MOVE 32 dirt FROM items TO shop.ores");
                    ok(helper, mainframe, "UPDATE shop.ores SET price = 2.5, shelf = 1 WHERE item = 'cobblestone'");
                    final String each = shown(query(mainframe, "QUERY item, price, shelf FROM shop.ores"));
                    helper.assertTrue(each.contains("cobblestone, 2.5, 1") && each.contains("dirt, 1, NULL"),
                            "each kind reads its own, and the defaults where none is written; got " + each);
                    refused(helper, mainframe, "UPDATE shop.ores SET shelf = 1", "two kinds would share a shelf");
                    refused(helper, mainframe, "UPDATE shop.ores SET price = 'dear'", "a price is a number");
                    refused(helper, mainframe, "UPDATE shop.ores SET qty = 1000", "it would invent items");
                    refused(helper, mainframe, "UPDATE shop.ores SET colour = 'red'", "there is no such column");
                    ok(helper, mainframe, "BEGIN TRANSACTION");
                    ok(helper, mainframe, "UPDATE shop.ores SET price = price * 10");
                    helper.assertTrue(shown(query(mainframe, "QUERY price FROM shop.ores")).contains("25"),
                            "written by what it was; got " + shown(query(mainframe, "QUERY * FROM shop.ores")));
                    ok(helper, mainframe, "ROLLBACK");
                    helper.assertTrue(shown(query(mainframe, "QUERY price FROM shop.ores")).contains("2.5"),
                            "and put back; got " + shown(query(mainframe, "QUERY * FROM shop.ores")));
                    final DbTable ores = database(helper, mainframe, "shop").table("ores");
                    ok(helper, mainframe, "MOVE * FROM shop TO master.items");
                    helper.assertTrue(ores.itemCount() == 0L && ores.extras().isEmpty(),
                            "with the last of a kind go its columns: " + ores.extras());
                    ok(helper, mainframe, "DROP DATABASE shop");
                })
                .thenSucceed();
    }

    /** A trigger runs after rows are written; a transaction rolled back puts them back; items refuse one. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void triggersAndTransactions_workOnRows(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "USE shop");
                    ok(helper, mainframe, "CREATE TABLE sales (item TEXT, qty INT)");
                    ok(helper, mainframe, "CREATE TABLE history (item TEXT, qty INT)");
                    ok(helper, mainframe, "CREATE TRIGGER log_sales AFTER INSERT ON sales AS"
                            + " { INSERT INTO history QUERY item, qty FROM inserted }");
                    ok(helper, mainframe, "INSERT INTO sales VALUES ('torch', 64)");
                    helper.assertValueEqual(rows(helper, mainframe, "shop", "history"), 1,
                            "the trigger wrote the sale to the history");
                    ok(helper, mainframe, "BEGIN TRANSACTION");
                    ok(helper, mainframe, "DELETE FROM sales");
                    refused(helper, mainframe, "DROP 10 cobblestone", "an item verb inside a transaction");
                    ok(helper, mainframe, "ROLLBACK");
                    helper.assertValueEqual(rows(helper, mainframe, "shop", "sales"), 1, "the rows came back");
                    refused(helper, mainframe, "COMMIT", "no transaction open");
                })
                .thenSucceed();
    }

    /** An item written by the name the game shows is the item: found by its id, and joined with the items table. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void anItemColumn_keepsTheItemNotTheNameTyped(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "USE shop");
                    ok(helper, mainframe, "CREATE TABLE prices (item ITEM PRIMARY KEY, code INT UNIQUE)");
                    ok(helper, mainframe, "INSERT INTO prices (item) VALUES ('Iron Ingot'), ('ram_ddr5_49152')");
                    refused(helper, mainframe, "INSERT INTO prices (item) VALUES ('minecraft:iron_ingot')",
                            "the same item by its id");
                    final String each = shown(query(mainframe, "QUERY item FROM prices WHERE item = 'iron_ingot'"
                            + " OR item = 'jsc:ram_ddr5_49152' ORDER BY item"));
                    helper.assertTrue(each.contains("iron_ingot") && each.contains("ram_ddr5_49152"),
                            "each is found by its id; got " + each);
                    ok(helper, mainframe, "DROP DATABASE shop");
                })
                .thenSucceed();
    }

    /** Triggers firing triggers stop at a depth, and the one that failed alone says why, once. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void aTriggerFiringItself_isRefusedInOneSentence(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "USE shop");
                    ok(helper, mainframe, "CREATE TABLE t (id INT PRIMARY KEY)");
                    ok(helper, mainframe, "CREATE TRIGGER chain AFTER INSERT ON t AS"
                            + " { INSERT INTO t QUERY MAX(id) + 1 FROM t }");
                    final String said = query(mainframe, "INSERT INTO t VALUES (1)").message();
                    helper.assertTrue(said.contains("the trigger chain stopped") && said.contains("too deep")
                            && said.indexOf("chain") == said.lastIndexOf("chain"), "it says why once; got " + said);
                    helper.assertValueEqual(rows(helper, mainframe, "shop", "t"), 0, "and no row is left of it");
                    ok(helper, mainframe, "DROP DATABASE shop");
                })
                .thenSucceed();
    }

    /**
     * A rollback undoes each of the transaction's own changes, newest first, finding each row again however the
     * table moved: the update's old value comes back, the insert goes, the deleted keyed row is there again.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void rollback_undoesItsOwnChangesNewestFirst(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE depot");
                    ok(helper, mainframe, "USE depot");
                    ok(helper, mainframe, "CREATE TABLE stock (item TEXT PRIMARY KEY, qty INT)");
                    ok(helper, mainframe, "INSERT INTO stock VALUES ('torch', 64)");
                    ok(helper, mainframe, "INSERT INTO stock VALUES ('coal', 8)");
                    ok(helper, mainframe, "BEGIN TRANSACTION");
                    ok(helper, mainframe, "UPDATE stock SET qty = 1 WHERE item = 'torch'");
                    ok(helper, mainframe, "DELETE FROM stock WHERE item = 'coal'");
                    ok(helper, mainframe, "INSERT INTO stock VALUES ('iron', 3)");
                    ok(helper, mainframe, "UPDATE stock SET qty = 2 WHERE item = 'torch'");
                    ok(helper, mainframe, "ROLLBACK");
                    helper.assertValueEqual(rows(helper, mainframe, "depot", "stock"), 2,
                            "the insert is undone and the delete put back");
                    final IqlEngine.Outcome torch =
                            query(mainframe, "QUERY item, qty FROM stock WHERE item = 'torch'");
                    helper.assertTrue(torch.ok() && torch.table().rows().size() == 1
                                    && torch.table().rows().get(0).get(1).english().equals("64"),
                            "both updates are undone, the last first, back to the value before the transaction; read "
                                    + shown(torch));
                    final IqlEngine.Outcome coal = query(mainframe, "QUERY item, qty FROM stock WHERE item = 'coal'");
                    helper.assertTrue(coal.ok() && coal.table().rows().size() == 1
                                    && coal.table().rows().get(0).get(1).english().equals("8"),
                            "the deleted row comes back as it was; read " + shown(coal));
                    ok(helper, mainframe, "DROP DATABASE depot");
                })
                .thenSucceed();
    }

    /**
     * A rollback never leaves two rows sharing a key: one player's update changed a row's key inside a transaction,
     * another player took the old key meanwhile, and the rollback keeps the row as it is rather than put it back over
     * the other player's, saying so.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void rollback_keepsARowWhoseOldKeyAnotherPlayerTook(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final UUID first = UUID.randomUUID();
        final UUID second = UUID.randomUUID();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE keys");
                    Acting.as(first, () -> {
                        ok(helper, mainframe, "USE keys");
                        ok(helper, mainframe, "CREATE TABLE stock (item TEXT PRIMARY KEY, qty INT)");
                        ok(helper, mainframe, "INSERT INTO stock VALUES ('torch', 64)");
                        ok(helper, mainframe, "BEGIN TRANSACTION");
                        ok(helper, mainframe, "UPDATE stock SET item = 'lantern' WHERE item = 'torch'");
                    });
                    Acting.as(second, () -> {
                        ok(helper, mainframe, "USE keys");
                        ok(helper, mainframe, "INSERT INTO stock VALUES ('torch', 5)");
                    });
                    Acting.as(first, () -> {
                        final IqlEngine.Outcome rolled = query(mainframe, "ROLLBACK");
                        helper.assertTrue(rolled.ok() && rolled.message().contains("kept"),
                                "the rollback says it kept the row; said " + rolled.message());
                        final IqlEngine.Outcome torches = query(mainframe,
                                "QUERY item, qty FROM stock WHERE item = 'torch'");
                        helper.assertTrue(torches.ok() && torches.table().rows().size() == 1,
                                "one row only has the key torch; read " + shown(torches));
                        helper.assertValueEqual(rows(helper, mainframe, "keys", "stock"), 2,
                                "the lantern stays, and the other player's torch");
                    });
                    ok(helper, mainframe, "DROP DATABASE keys");
                })
                .thenSucceed();
    }

    /** A procedure takes its values by place or by name; WAIT leaves the rest to run later in the world's time. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void procedures_takeParametersAndWaitWithoutHoldingTheTick(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "CREATE TABLE shop.log (what TEXT, n INT)");
                    ok(helper, mainframe, "CREATE PROCEDURE note @what TEXT, @n INT = 1 AS"
                            + " { INSERT INTO shop.log VALUES (@what, @n); WAIT 40t; INSERT INTO shop.log VALUES"
                            + " ('later', @n) }");
                    ok(helper, mainframe, "EXEC note 'first', 5");
                    helper.assertValueEqual(rows(helper, mainframe, "shop", "log"), 1, "the first insert ran at once");
                    refused(helper, mainframe, "EXEC note @n = 'many'", "a value of the wrong type");
                    refused(helper, mainframe, "WAIT 30", "WAIT alone has nothing to pause");
                })
                .thenIdle(60)
                .thenExecute(() -> helper.assertValueEqual(rows(helper, mainframe, "shop", "log"), 2,
                        "the rest ran after the wait"))
                .thenSucceed();
    }

    /** A FILE literal stores a file of the computer that ran the statement, weighing what it weighs there. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void file_storesAFileOfTheComputerWhole(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeMainframeWithSystem(
                new BlockPos(1, 2, 2), ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "freebsd"));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        TestWorldBuilder.forGameTest(helper).placeSeededRack(RACK, Direction.EAST)
                .unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer computer = new ServerCliComputer(mainframe, helper.getLevel());
                    helper.assertTrue(computer.writeFile("/root/manual.txt", "a manual of forty-two letters, near"
                            + " enough").ok(), "the file is written");
                    ok(helper, mainframe, "CREATE DATABASE docs");
                    ok(helper, mainframe, "CREATE TABLE docs.files (name TEXT, body FILEPOINTER)");
                    ok(helper, mainframe, "INSERT INTO docs.files VALUES ('manual', FILE '/root/manual.txt')");
                    final DbTable files = database(helper, mainframe, "docs").table("files");
                    helper.assertTrue(files.fileBytes() > 0L, "the file weighs on the database; "
                            + files.fileBytes());
                    refused(helper, mainframe, "INSERT INTO docs.files VALUES ('none', FILE '/root/nowhere.txt')",
                            "a file the computer does not hold");
                })
                .thenSucceed();
    }

    /** The system tables list what the server holds, readable from any database. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void systemTables_listTheDatabasesTables(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "CREATE TABLE shop.prices (item ITEM, price REAL)");
                    ok(helper, mainframe, "USE shop");
                    final IqlEngine.Outcome tables = query(mainframe, "QUERY * FROM tables");
                    helper.assertTrue(tables.ok() && tables.table().rows().stream()
                                    .anyMatch(row -> row.stream().anyMatch(cell -> cell.english().equals("prices"))),
                            "the tables table lists prices; said " + tables.message());
                    refused(helper, mainframe, "DROP TABLE tables", "a system table is the world's");
                })
                .thenSucceed();
    }

    /** The hosts table says what each machine is in the words the computers table has for it, not its given name. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void hosts_sayWhatEachMachineIs(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final Set<String> hosts = column(helper, mainframe, "QUERY kind FROM hosts");
                    final Set<String> computers = column(helper, mainframe, "QUERY kind FROM computers");
                    helper.assertTrue(hosts.equals(computers) && hosts.contains("Mainframe")
                            && hosts.contains("Server"), "a Mainframe and a server; hosts say " + hosts
                            + ", computers " + computers);
                })
                .thenSucceed();
    }

    /** An Operation keeps the statement that set it going, as typed, in the Mainframe's log. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void operations_keepTheStatementThatMadeThem(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final String statement = "DROP 10 cobblestone";
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    rack(helper).getServerStorage(0).insert(Items.COBBLESTONE, STOCK);
                    ok(helper, mainframe, statement);
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.recentOperations().stream()
                                .map(OperationRecord::query).anyMatch(statement::equals),
                        "the log keeps the statement; " + mainframe.recentOperations().stream()
                                .map(OperationRecord::query).toList()))
                .thenSucceed();
    }

    /**
     * A vector index is the Prophet Database's alone, and only over a table's item column; made, it names the model
     * it searches by, and is rebuilt and dropped by its name.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void vectorIndex_isTheProphetDatabasesOverAnItemColumn(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final ResourceLocation prophet = NetworkEngines.PROPHET_DATABASE.program();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    ok(helper, mainframe, "CREATE DATABASE shop");
                    ok(helper, mainframe, "USE shop");
                    ok(helper, mainframe, "CREATE TABLE ores (item ITEM PRIMARY KEY, price REAL)");
                    refused(helper, mainframe, "CREATE VECTOR INDEX ores_alike ON ores (item) USING MODEL 'forge'",
                            "only the Prophet Database searches by vector");
                    mainframe.installEngine(prophet);
                    mainframe.activateEngine(prophet);
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.runningEngine() instanceof ProphetEngine,
                        "the Prophet Database runs"))
                .thenExecute(() -> {
                    ok(helper, mainframe, "USE shop");
                    refused(helper, mainframe, "CREATE VECTOR INDEX ores_alike ON ores (price) USING MODEL 'forge'",
                            "a vector index reads the item column only");
                    ok(helper, mainframe, "CREATE VECTOR INDEX ores_alike ON ores (item) USING MODEL 'forge'");
                    final Database.Index index = database(helper, mainframe, "shop").indexes().get("ores_alike");
                    helper.assertTrue(index != null && index.vector() && "forge".equals(index.model()),
                            "the index is kept with the model it searches by: " + index);
                    ok(helper, mainframe, "ALTER INDEX ores_alike REBUILD");
                    ok(helper, mainframe, "DROP INDEX ores_alike");
                    refused(helper, mainframe, "DROP INDEX ores_alike", "it is gone");
                })
                .thenSucceed();
    }

    /**
     * What the manual teaches, from its first line: an index over the network's own items, made with nothing in use,
     * and the query that finds what is most like a diamond pickaxe among what the servers hold.
     */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void vectorIndex_overTheNetworksItemsFindsWhatIsAlike(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = storageNetwork(helper);
        final ResourceLocation prophet = NetworkEngines.PROPHET_DATABASE.program();
        final String alike = "QUERY item, qty FROM items ORDER BY VECTOR_DISTANCE(item, 'diamond_pickaxe')"
                + " FETCH FIRST 2 ROWS ONLY";
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    mainframe.installEngine(prophet);
                    mainframe.activateEngine(prophet);
                    for (final Item item : List.of(Items.COBBLESTONE, Items.BREAD, Items.DIAMOND_PICKAXE,
                            Items.DIAMOND_AXE)) {
                        rack(helper).getServerStorage(0).insert(item, 1);
                    }
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.runningEngine() instanceof ProphetEngine,
                        "the Prophet Database runs"))
                .thenExecute(() -> {
                    ok(helper, mainframe, "CREATE VECTOR INDEX items_vec ON items (item) USING MODEL 'items-embed'");
                    helper.assertFalse(query(mainframe, alike).ok(), "with its model loaded nowhere, no item has one");
                    final NodeUuid node = mainframe.nodeUuid();
                    final ModelFile model = new ModelFile(UUID.randomUUID(), "items-embed", "item:minecraft:book",
                            "#d6f2f2", Architecture.TRANSFORMER, PARAMETERS, WINDOW,
                            List.of(new ModelFile.Known("minecraft:diamond", 9_000, 1_024L,
                                    ModelFile.Use.GENERATES)), 3_072L, 0L, "", ModelFile.WRITTEN, List.of());
                    NeuralState.of(helper.getLevel().getServer()).load(node, new NeuralState.Loaded(
                            mainframe.networkUuid(), node, "models/items-embed.mdl", model, Offload.NONE));
                })
                .thenWaitUntil(() -> {
                    final IqlEngine.Outcome found = query(mainframe, alike);
                    helper.assertTrue(found.ok(), "with its model loaded the query runs: " + found.said().english());
                    final List<String> items = found.table().rows().stream()
                            .map(row -> row.getFirst().english()).toList();
                    helper.assertTrue(items.size() == 2 && items.get(0).contains("diamond_pickaxe")
                            && items.get(1).contains("diamond_axe"), "the most alike first: " + items);
                })
                .thenSucceed();
    }

    private static IqlEngine.Outcome query(final MainframeBlockEntity mainframe, final String statement) {
        if (!(mainframe.getLevel() instanceof ServerLevel level)) {
            throw new IllegalStateException("the Mainframe is not in a server's world");
        }
        return mainframe.networkOperations().query(IqlEngine.viewOf(new ServerCliComputer(mainframe, level)),
                statement, ROWS);
    }

    /* The first column a query reads, each value once. */
    private static Set<String> column(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                      final String statement) {
        final IqlEngine.Outcome outcome = query(mainframe, statement);
        helper.assertTrue(outcome.ok() && outcome.table() != null, statement + " reads; said " + outcome.message());
        return outcome.table().rows().stream().map(row -> row.getFirst().english()).collect(Collectors.toSet());
    }

    /* What a query read, its message and its rows' cells, for a failure to show. */
    private static String shown(final IqlEngine.Outcome outcome) {
        return outcome.message() + " " + (outcome.table() == null ? "" : outcome.table().rows().stream()
                .map(row -> row.stream().map(Text::english).toList().toString()).toList());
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

    private static Database database(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                     final String name) {
        return DatabaseStore.of(helper.getLevel().getServer()).named(mainframe.networkUuid().value(), name);
    }

    private static int rows(final GameTestHelper helper, final MainframeBlockEntity mainframe, final String db,
                            final String table) {
        return database(helper, mainframe, db).table(table).rowCount();
    }

    /** A running Mainframe, a cable and a rack with one server running Debian, the rack behind the cable. */
    private static MainframeBlockEntity storageNetwork(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe =
                TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        TestWorldBuilder.forGameTest(helper).placeSeededRack(RACK, Direction.EAST)
                .unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian"));
        return mainframe;
    }

    private static ServerRackBlockEntity rack(final GameTestHelper helper) {
        if (helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack) {
            return rack;
        }
        throw new IllegalStateException("no rack at " + RACK);
    }
}
