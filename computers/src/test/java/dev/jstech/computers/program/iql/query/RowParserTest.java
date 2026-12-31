/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class RowParserTest {

    @Test
    void isRow_tellsRowStatementsFromTheItemVerbs() {
        assertTrue(RowParser.isRow("CREATE DATABASE shop"));
        assertTrue(RowParser.isRow("CREATE TABLE prices (item ITEM)"));
        assertTrue(RowParser.isRow("CREATE INDEX by_price ON prices (price)"));
        assertTrue(RowParser.isRow("USE shop"));
        assertTrue(RowParser.isRow("INSERT INTO prices VALUES ('coal', 1)"));
        assertTrue(RowParser.isRow("UPDATE prices SET price = 2"));
        assertTrue(RowParser.isRow("DELETE FROM prices WHERE price > 1"));
        assertTrue(RowParser.isRow("BEGIN TRANSACTION"));
        assertTrue(RowParser.isRow("CREATE TRIGGER t AFTER INSERT ON sales AS { CRAFT 1 torch }"));
        assertFalse(RowParser.isRow("INSERT 64 diamond"));
        assertFalse(RowParser.isRow("UPDATE diamond WITH card"));
        assertFalse(RowParser.isRow("UPDATE power SET on = true"));
        assertFalse(RowParser.isRow("DELETE 64 coal TO bus-3"));
        assertFalse(RowParser.isRow("CREATE VIEW low AS QUERY items"));
        assertFalse(RowParser.isRow("BEGIN restock('torch'); restock('coal'); restock('iron'); END;"));
    }

    @Test
    void isRow_leavesAnActionOnAnItemToTheItemVerbs() {
        assertFalse(RowParser.isRow("UPDATE diamond_sword SET ENCHANT WITH sharpness"));
        assertFalse(RowParser.isRow("UPDATE minecraft:iron_pickaxe SET REPAIR"));
        assertFalse(RowParser.isRow("UPDATE 1 stone_sword SET NAME 'Old Friend'"));
        assertFalse(RowParser.isRow("update raw_iron set smelt"));
        assertTrue(RowParser.isRow("UPDATE prices SET repair = 2"));
        assertTrue(RowParser.isRow("UPDATE shop.prices SET name = 'anvil'"));
    }

    @Test
    void isRow_leavesEachDevicesTableToItsOwnStatement() {
        assertFalse(RowParser.isRow("UPDATE create_trains SET schedule = 'freight' WHERE name = 'Red'"));
        assertFalse(RowParser.isRow("UPDATE create_schedule SET station = 'North' WHERE stop = 1"));
        assertFalse(RowParser.isRow("UPDATE create_kinetics SET speed = 64"));
    }

    @Test
    void parse_createDatabaseOnItsServersWithItsLog() {
        assertEquals(new RowStatement.CreateDatabase("ores", List.of("srv-1", "srv-2"), "srv-3"),
                parse("CREATE DATABASE ores ON srv-1, srv-2 LOG ON srv-3"));
        assertEquals(new RowStatement.CreateDatabase("shop", List.of(), null), parse("CREATE DATABASE shop"));
        assertEquals(new RowStatement.CreateDatabase("logs", List.of("pc-3ee932"), "srv-01a"),
                parse("CREATE DATABASE logs ON pc-3ee932 LOG ON srv-01a"));
    }

    @Test
    void parse_aServerNameStopsAtASpace() {
        assertThrows(QueryError.class, () -> parse("ALTER DATABASE shop ADD FILE ON srv - 4"));
    }

    @Test
    void parse_alterDropTruncateAndUseADatabase() {
        assertEquals(new RowStatement.AlterDatabase("shop", "srv-4"), parse("ALTER DATABASE shop ADD FILE ON srv-4"));
        assertEquals(new RowStatement.DropDatabase("shop", true), parse("DROP DATABASE shop WITH ITEMS"));
        assertEquals(new RowStatement.TruncateDatabase("shop", false), parse("TRUNCATE DATABASE shop"));
        assertEquals(new RowStatement.Use("shop"), parse("USE shop"));
    }

    @Test
    void parse_createTableWithItsRules() {
        final RowStatement.CreateTable table = (RowStatement.CreateTable) parse(
                "CREATE TABLE shop.prices (item ITEM PRIMARY KEY, price REAL NOT NULL, note TEXT DEFAULT 'new',"
                        + " code INT UNIQUE, stock INT DEFAULT -1)");
        assertEquals(new RowStatement.TableName("shop", "prices"), table.name());
        assertFalse(table.items());
        assertEquals(List.of("item"), table.primaryKey());
        assertEquals(5, table.columns().size());
        assertTrue(table.columns().get(1).notNull());
        assertEquals(IqlValue.text("new"), table.columns().get(2).defaultValue());
        assertTrue(table.columns().get(3).unique());
        assertEquals(IqlValue.of(-1L), table.columns().get(4).defaultValue());
    }

    @Test
    void parse_aPrimaryKeyOfSeveralColumns() {
        final RowStatement.CreateTable table = (RowStatement.CreateTable) parse(
                "CREATE TABLE stock (item ITEM, server TEXT, PRIMARY KEY (item, server))");
        assertEquals(List.of("item", "server"), table.primaryKey());
    }

    @Test
    void parse_anItemTableWithColumnsOfItsOwn() {
        final RowStatement.CreateTable table = (RowStatement.CreateTable) parse(
                "CREATE TABLE ores AS ITEMS (price REAL)");
        assertTrue(table.items());
        assertEquals("price", table.columns().getFirst().name());
    }

    @Test
    void parse_refusesAnUnknownType() {
        assertThrows(QueryError.class, () -> parse("CREATE TABLE t (a NUMBERS)"));
    }

    @Test
    void parse_alterTableAddsOrDropsAColumn() {
        final RowStatement.AlterTable add = (RowStatement.AlterTable) parse("ALTER TABLE prices ADD COLUMN stock INT");
        assertEquals("stock", add.add().name());
        assertNull(add.drop());
        final RowStatement.AlterTable drop = (RowStatement.AlterTable) parse("ALTER TABLE prices DROP COLUMN note");
        assertEquals("note", drop.drop());
    }

    @Test
    void parse_alterTableHasAColumnReferenceAnother() {
        final RowStatement.AddReference named = (RowStatement.AddReference) parse(
                "ALTER TABLE shop.orders ADD CONSTRAINT buyer FOREIGN KEY (who) REFERENCES people (name)");
        assertEquals("shop.orders", named.name().shown());
        assertEquals("who", named.column());
        assertEquals("people", named.references().table());
        assertEquals("name", named.referenced());
        final RowStatement.AddReference toKey = (RowStatement.AddReference) parse(
                "ALTER TABLE orders ADD FOREIGN KEY (who) REFERENCES people");
        assertNull(toKey.referenced(), "with no brackets it is the other table's key");
    }

    @Test
    void parse_aReferenceWithNoBracketsIsTheOtherTablesKey() {
        final RowStatement.CreateTable create = (RowStatement.CreateTable) parse(
                "CREATE TABLE orders (id INT PRIMARY KEY, who TEXT REFERENCES people NOT NULL, qty INT)");
        assertEquals("people", create.columns().get(1).references().table());
        assertNull(create.columns().get(1).referencedColumn());
        assertEquals(3, create.columns().size());
    }

    @Test
    void parse_insertValuesOrAQuery() {
        final RowStatement.Insert values = (RowStatement.Insert) parse(
                "INSERT INTO prices (item, price) VALUES ('diamond', 8.5), ('coal', 0.1)");
        assertEquals(List.of("item", "price"), values.columns());
        assertEquals(2, values.values().size());
        assertNull(values.query());
        final RowStatement.Insert query = (RowStatement.Insert) parse(
                "INSERT INTO history QUERY item, qty FROM items");
        assertEquals(0, query.values().size());
        assertEquals(2, query.query().columns().size());
    }

    @Test
    void parse_insertAFileLiteral() {
        final RowStatement.Insert insert = (RowStatement.Insert) parse(
                "INSERT INTO docs VALUES ('manual', FILE '/home/steve/manual.pdf')");
        final IqlExpr file = insert.values().getFirst().get(1);
        assertInstanceOf(IqlExpr.Call.class, file);
        assertEquals("FILE", ((IqlExpr.Call) file).function());
    }

    @Test
    void parse_updateAndDeleteWithTheirWhere() {
        final RowStatement.Update update = (RowStatement.Update) parse(
                "UPDATE prices SET price = price * 2, note = 'dear' WHERE item = 'diamond'");
        assertEquals(2, update.set().size());
        assertEquals("note", update.set().get(1).column());
        assertTrue(update.where() != null);
        final RowStatement.Delete delete = (RowStatement.Delete) parse("DELETE FROM prices");
        assertNull(delete.where());
    }

    @Test
    void parse_triggersKeepTheirBodyAsWritten() {
        final RowStatement.CreateTrigger trigger = (RowStatement.CreateTrigger) parse(
                "CREATE TRIGGER log_sales AFTER UPDATE ON shop.sales AS { INSERT INTO history QUERY * FROM inserted }");
        assertEquals("log_sales", trigger.name());
        assertEquals(RowStatement.TriggerEvent.UPDATE, trigger.event());
        assertEquals(new RowStatement.TableName("shop", "sales"), trigger.table());
        assertEquals("{ INSERT INTO history QUERY * FROM inserted }", trigger.body());
        assertInstanceOf(RowStatement.DropTrigger.class, parse("DROP TRIGGER log_sales"));
    }

    @Test
    void parse_transactions() {
        assertEquals(new RowStatement.Transaction(RowStatement.Transaction.Kind.BEGIN), parse("BEGIN TRANSACTION"));
        assertEquals(new RowStatement.Transaction(RowStatement.Transaction.Kind.COMMIT), parse("COMMIT"));
        assertEquals(new RowStatement.Transaction(RowStatement.Transaction.Kind.ROLLBACK),
                parse("ROLLBACK TRANSACTION"));
    }

    @Test
    void parse_refusesWordsAfterTheStatement() {
        assertThrows(QueryError.class, () -> parse("USE shop please"));
    }

    private static RowStatement parse(final String statement) {
        return RowParser.parse(statement, IqlDialect.MIDSOFT);
    }
}
