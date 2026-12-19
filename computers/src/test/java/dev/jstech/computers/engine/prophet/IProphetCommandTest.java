/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class IProphetCommandTest {

    @Test
    void parse_readsThePluggableCatalogues() {
        assertEquals(new IProphetCommand.CreatePluggable("team_red", "Red", ""),
                IProphetCommand.parse("CREATE PLUGGABLE DATABASE team_red FOR TEAM 'Red';"));
        assertEquals(new IProphetCommand.CreatePluggable("team_red", "", "team_red.pdb"),
                IProphetCommand.parse("create pluggable database team_red using 'team_red.pdb'"));
        assertEquals(new IProphetCommand.AlterPluggable("team_red", IProphetCommand.AlterPluggable.Action.OPEN, ""),
                IProphetCommand.parse("ALTER PLUGGABLE DATABASE team_red OPEN"));
        assertEquals(new IProphetCommand.AlterPluggable("team_red",
                IProphetCommand.AlterPluggable.Action.OPEN_READ_ONLY, ""),
                IProphetCommand.parse("ALTER PLUGGABLE DATABASE team_red OPEN READ ONLY"));
        assertEquals(new IProphetCommand.AlterPluggable("team_red", IProphetCommand.AlterPluggable.Action.CLOSE, ""),
                IProphetCommand.parse("ALTER PLUGGABLE DATABASE team_red CLOSE;"));
        assertEquals(new IProphetCommand.AlterPluggable("team_red", IProphetCommand.AlterPluggable.Action.UNPLUG,
                "team_red.pdb"), IProphetCommand.parse("ALTER PLUGGABLE DATABASE team_red UNPLUG INTO 'team_red.pdb'"));
        assertEquals(new IProphetCommand.DropPluggable("team_red"),
                IProphetCommand.parse("DROP PLUGGABLE DATABASE team_red INCLUDING DATAFILES"));
        assertEquals(new IProphetCommand.SetContainer("CDB$ROOT"),
                IProphetCommand.parse("ALTER SESSION SET CONTAINER = CDB$ROOT"));
        assertEquals(new IProphetCommand.ShowPluggables(), IProphetCommand.parse("SHOW PDBS"));
    }

    @Test
    void parse_aPluggableStatementWrittenWrongIsMalformed() {
        assertEquals(new IProphetCommand.Malformed(IProphetCommand.BAD_PLUGGABLE),
                IProphetCommand.parse("ALTER PLUGGABLE DATABASE team_red EXPLODE"));
    }

    @Test
    void parse_readsTheQueues() {
        assertEquals(new IProphetCommand.Queue("orders", true), IProphetCommand.parse("CREATE QUEUE orders"));
        assertEquals(new IProphetCommand.Queue("orders", false), IProphetCommand.parse("DROP QUEUE orders;"));
        assertEquals(new IProphetCommand.Enqueue("orders", "craft 64 torches, it's late"),
                IProphetCommand.parse("ENQUEUE orders 'craft 64 torches, it''s late'"));
        assertEquals(new IProphetCommand.Dequeue("orders"), IProphetCommand.parse("DEQUEUE orders"));
        assertEquals(new IProphetCommand.ShowQueues(), IProphetCommand.parse("SHOW QUEUES"));
        assertEquals(new IProphetCommand.Malformed(IProphetCommand.BAD_QUEUE),
                IProphetCommand.parse("ENQUEUE orders craft"));
    }

    @Test
    void parse_readsTheMaterializedViews() {
        assertEquals(new IProphetCommand.CreateView("ores", 5, "QUERY item, qty FROM items WHERE item LIKE '%ore%'"),
                IProphetCommand.parse("CREATE MATERIALIZED VIEW ores REFRESH EVERY 5 MINUTES AS"
                        + " QUERY item, qty FROM items WHERE item LIKE '%ore%';"));
        assertEquals(new IProphetCommand.CreateView("all_items", 0, "QUERY * FROM items"),
                IProphetCommand.parse("CREATE MATERIALIZED VIEW all_items AS QUERY * FROM items"));
        assertEquals(new IProphetCommand.View("ores", false), IProphetCommand.parse("REFRESH MATERIALIZED VIEW ores"));
        assertEquals(new IProphetCommand.View("ores", true), IProphetCommand.parse("DROP MATERIALIZED VIEW ores"));
        assertEquals(new IProphetCommand.Malformed(IProphetCommand.BAD_VIEW),
                IProphetCommand.parse("CREATE MATERIALIZED VIEW ores"));
    }

    @Test
    void parse_readsTheEnginesSettings() {
        assertEquals(new IProphetCommand.Partition(true), IProphetCommand.parse("PARTITION ITEMS BY MOD"));
        assertEquals(new IProphetCommand.Partition(false), IProphetCommand.parse("UNPARTITION ITEMS;"));
        assertEquals(new IProphetCommand.InMemory("diamond", true),
                IProphetCommand.parse("ALTER ITEM diamond INMEMORY"));
        assertEquals(new IProphetCommand.InMemory("Oak Planks", false),
                IProphetCommand.parse("ALTER ITEM Oak Planks NO INMEMORY"));
        assertEquals(new IProphetCommand.ShowInMemory(), IProphetCommand.parse("SHOW INMEMORY"));
        assertEquals(new IProphetCommand.Autonomous(true), IProphetCommand.parse("ALTER SYSTEM SET AUTONOMOUS = ON"));
        assertEquals(new IProphetCommand.Autonomous(false),
                IProphetCommand.parse("alter system set autonomous=false;"));
        assertEquals(new IProphetCommand.Malformed(IProphetCommand.BAD_INMEMORY),
                IProphetCommand.parse("ALTER ITEM diamond"));
    }

    @Test
    void parse_readsBackupsAndReplication() {
        assertEquals(new IProphetCommand.Backup("shop", false), IProphetCommand.parse("BACKUP DATABASE shop"));
        assertEquals(new IProphetCommand.Backup("shop", true), IProphetCommand.parse("RESTORE DATABASE shop;"));
        assertEquals(new IProphetCommand.ListBackups(), IProphetCommand.parse("LIST BACKUP"));
        assertEquals(new IProphetCommand.Replication("north", true),
                IProphetCommand.parse("START REPLICATION TO 'north'"));
        assertEquals(new IProphetCommand.Replication("north", false),
                IProphetCommand.parse("STOP REPLICATION TO 'north';"));
        assertEquals(new IProphetCommand.Malformed(IProphetCommand.BAD_BACKUP),
                IProphetCommand.parse("BACKUP DATABASE"));
        assertEquals(new IProphetCommand.Malformed(IProphetCommand.BAD_REPLICATION),
                IProphetCommand.parse("START REPLICATION TO north"));
    }

    @Test
    void parse_readsDataGuard() {
        assertEquals(new IProphetCommand.DataGuard(IProphetCommand.DataGuard.Kind.SWITCHOVER),
                IProphetCommand.parse("SWITCHOVER TO STANDBY"));
        assertEquals(new IProphetCommand.DataGuard(IProphetCommand.DataGuard.Kind.FAILOVER),
                IProphetCommand.parse("FAILOVER;"));
        assertEquals(new IProphetCommand.DataGuard(IProphetCommand.DataGuard.Kind.VALIDATE),
                IProphetCommand.parse("VALIDATE STANDBY"));
        assertEquals(new IProphetCommand.DataGuard(IProphetCommand.DataGuard.Kind.SHOW),
                IProphetCommand.parse("SHOW DATA GUARD"));
    }

    @Test
    void parse_readsExplainFeaturesAndBlockchainTables() {
        assertEquals(new IProphetCommand.ExplainPlan("QUERY * FROM items"),
                IProphetCommand.parse("EXPLAIN PLAN FOR QUERY * FROM items"));
        assertEquals(new IProphetCommand.ShowFeatures(), IProphetCommand.parse("SHOW FEATURES"));
        assertEquals(new IProphetCommand.BlockchainTable("TABLE ledger (who TEXT, amount INT)"),
                IProphetCommand.parse("CREATE BLOCKCHAIN TABLE ledger (who TEXT, amount INT)"));
    }

    @Test
    void parse_anythingElseIsNoneOfThese() {
        assertNull(IProphetCommand.parse("QUERY items"));
        assertNull(IProphetCommand.parse("KEEP torch >= 256"));
        assertNull(IProphetCommand.parse("CREATE TABLE prices (item ITEM)"));
    }
}
