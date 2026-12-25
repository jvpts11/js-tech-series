/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the Prophet Database says of its catalogues, queues, materialized views, partitions, memory, tuning, backups,
 * copies, standby, plans and blockchain tables: its refusals numbered as Prophet numbers them.
 */
@TextHolder
final class ProphetDbTexts {

    static final TextKey NOT_ENABLED = TextKey.of("jsc.prophet.not_enabled",
            "ORA-00439: feature not enabled: %s (it came with Prophet Database %s; this Mainframe runs %s)");

    // Multitenant.
    static final TextKey PDB_CREATED = TextKey.of("jsc.prophet.pdb.created", "Pluggable database %s created.");
    static final TextKey PDB_PLUGGED = TextKey.of("jsc.prophet.pdb.plugged",
            "Pluggable database %s created from %s: %s views, %s procedures and %s states came with it.");
    static final TextKey PDB_EXISTS = TextKey.of("jsc.prophet.pdb.exists",
            "ORA-65012: Pluggable database %s already exists.");
    static final TextKey PDB_MISSING = TextKey.of("jsc.prophet.pdb.missing",
            "ORA-65011: Pluggable database %s does not exist.");
    static final TextKey PDB_TOO_MANY = TextKey.of("jsc.prophet.pdb.too_many",
            "ORA-65010: a Prophet Database holds at most %s pluggable databases.");
    static final TextKey PDB_ALTERED = TextKey.of("jsc.prophet.pdb.altered", "Pluggable database %s altered: %s.");
    static final TextKey PDB_ALREADY_OPEN = TextKey.of("jsc.prophet.pdb.already_open",
            "ORA-65019: pluggable database %s already open");
    static final TextKey PDB_ALREADY_CLOSED = TextKey.of("jsc.prophet.pdb.already_closed",
            "ORA-65020: pluggable database %s already closed");
    static final TextKey PDB_NOT_CLOSED = TextKey.of("jsc.prophet.pdb.not_closed",
            "ORA-65025: Pluggable database %s is not closed.");
    static final TextKey PDB_UNPLUGGED = TextKey.of("jsc.prophet.pdb.unplugged",
            "Pluggable database %s unplugged into %s: its definitions went with it, never its items.");
    static final TextKey PDB_DROPPED = TextKey.of("jsc.prophet.pdb.dropped", "Pluggable database %s dropped.");
    static final TextKey PDB_FILE_UNREAD = TextKey.of("jsc.prophet.pdb.file_unread",
            "ORA-65026: metadata file error: %s could not be read.");
    static final TextKey PDB_FILE_UNWRITTEN = TextKey.of("jsc.prophet.pdb.file_unwritten",
            "ORA-65026: metadata file error: %s could not be written.");
    static final TextKey PDB_CLASH = TextKey.of("jsc.prophet.pdb.clash",
            "ORA-65122: %s is already among this Mainframe's objects; drop it before opening %s.");
    static final TextKey SESSION_ALTERED = TextKey.of("jsc.prophet.pdb.session",
            "Session altered: the container is %s.");
    static final TextKey NO_RIGHTS = TextKey.of("jsc.prophet.pdb.no_rights",
            "ORA-01031: insufficient privileges: %s belongs to the team %s.");
    static final TextKey READ_ONLY = TextKey.of("jsc.prophet.pdb.read_only",
            "ORA-16000: %s is open for read-only access.");
    static final TextKey NOT_OPEN = TextKey.of("jsc.prophet.pdb.not_open", "ORA-01109: %s is not open.");
    static final TextKey MODE_READ_WRITE = TextKey.of("jsc.prophet.pdb.read_write", "READ WRITE");
    static final TextKey MODE_READ_ONLY = TextKey.of("jsc.prophet.pdb.mode_read_only", "READ ONLY");
    static final TextKey MODE_MOUNTED = TextKey.of("jsc.prophet.pdb.mounted", "MOUNTED");
    static final TextKey MODE_CLOSED = TextKey.of("jsc.prophet.pdb.closed", "closed");
    static final TextKey EVERYONE = TextKey.of("jsc.prophet.pdb.everyone", "all");
    static final TextKey PDBS_LISTED = TextKey.of("jsc.prophet.pdb.listed", "Pluggable databases: %s, open: %s.");

    // Advanced Queuing.
    static final TextKey QUEUE_CREATED = TextKey.of("jsc.prophet.queue.created", "Queue %s created.");
    static final TextKey QUEUE_DROPPED = TextKey.of("jsc.prophet.queue.dropped", "Queue %s dropped.");
    static final TextKey QUEUE_EXISTS = TextKey.of("jsc.prophet.queue.exists",
            "ORA-24006: cannot create QUEUE, %s already exists");
    static final TextKey QUEUE_MISSING = TextKey.of("jsc.prophet.queue.missing", "ORA-24010: QUEUE %s does not exist");
    static final TextKey QUEUE_FULL = TextKey.of("jsc.prophet.queue.full",
            "ORA-24002: QUEUE %s is full: %s messages wait on it");
    static final TextKey QUEUES_TOO_MANY = TextKey.of("jsc.prophet.queue.too_many",
            "ORA-24001: a Prophet Database keeps at most %s queues");
    static final TextKey MESSAGE_TOO_LONG = TextKey.of("jsc.prophet.queue.too_long",
            "ORA-24003: a message is at most %s characters");
    static final TextKey ENQUEUED = TextKey.of("jsc.prophet.queue.enqueued",
            "Message enqueued on %s: %s waiting.");
    static final TextKey QUEUE_EMPTY = TextKey.of("jsc.prophet.queue.empty",
            "ORA-25228: no message waits on %s");
    static final TextKey DEQUEUED = TextKey.of("jsc.prophet.queue.dequeued", "Message dequeued from %s: %s");
    static final TextKey QUEUES_LISTED = TextKey.of("jsc.prophet.queue.listed", "Queues: %s.");

    // Materialized Views.
    static final TextKey VIEW_CREATED = TextKey.of("jsc.prophet.view.created",
            "Materialized view %s created: %s rows.");
    static final TextKey VIEW_REFRESHED = TextKey.of("jsc.prophet.view.refreshed",
            "Materialized view %s refreshed: %s rows.");
    static final TextKey VIEW_DROPPED = TextKey.of("jsc.prophet.view.dropped", "Materialized view %s dropped.");
    static final TextKey VIEW_EXISTS = TextKey.of("jsc.prophet.view.exists",
            "ORA-12006: a materialized view or table named %s already exists");
    static final TextKey VIEW_MISSING = TextKey.of("jsc.prophet.view.missing",
            "ORA-12003: materialized view %s does not exist");
    static final TextKey VIEW_TOO_MANY = TextKey.of("jsc.prophet.view.too_many",
            "ORA-12000: a Prophet Database keeps at most %s materialized views");
    static final TextKey VIEW_NO_DATABASE = TextKey.of("jsc.prophet.view.no_database",
            "ORA-12014: the database %s is not there to keep %s's rows in");
    static final TextKey VIEW_QUERY_FAILED = TextKey.of("jsc.prophet.view.query_failed",
            "ORA-12008: the query of %s failed: %s");
    static final TextKey VIEW_NOT_A_QUERY = TextKey.of("jsc.prophet.view.not_a_query",
            "ORA-12008: a materialized view is made AS a QUERY");
    static final TextKey VIEW_REFRESH_TOLD = TextKey.of("jsc.prophet.view.refresh_told",
            "Refreshed the materialized view %s: %s rows.");

    // Partitioning.
    static final TextKey PARTITIONED = TextKey.of("jsc.prophet.partition.on",
            "Table items partitioned by mod. Partitions: %s.");
    static final TextKey UNPARTITIONED = TextKey.of("jsc.prophet.partition.off", "Table items no longer partitioned.");

    // In-Memory.
    static final TextKey INMEMORY_ON = TextKey.of("jsc.prophet.inmemory.on",
            "%s is held in memory: its reads skip the disks' wait.");
    static final TextKey INMEMORY_OFF = TextKey.of("jsc.prophet.inmemory.off", "%s is no longer held in memory.");
    static final TextKey INMEMORY_FULL = TextKey.of("jsc.prophet.inmemory.full",
            "ORA-64353: the in-memory area holds at most %s items");
    static final TextKey INMEMORY_NOT = TextKey.of("jsc.prophet.inmemory.not", "%s was not held in memory.");
    static final TextKey INMEMORY_LISTED = TextKey.of("jsc.prophet.inmemory.listed",
            "Items held in memory: %s, taking %s of it.");

    // Autonomous.
    static final TextKey AUTONOMOUS_ON = TextKey.of("jsc.prophet.autonomous.on",
            "System altered: the engine tunes how often it looks and how much it asks for by itself.");
    static final TextKey AUTONOMOUS_OFF = TextKey.of("jsc.prophet.autonomous.off",
            "System altered: how often it looks and how much it asks for are yours to set.");
    static final TextKey AUTONOMOUS_TUNED = TextKey.of("jsc.prophet.autonomous.tuned",
            "Tuned itself: it looks every %s s and asks for %s at once.");

    // RMAN.
    static final TextKey BACKED_UP = TextKey.of("jsc.prophet.rman.backed_up",
            "Backup set of %s written to %s on %s: %s.");
    static final TextKey RESTORED = TextKey.of("jsc.prophet.rman.restored",
            "Database %s restored from %s, as of day %s; its tables of items came back empty, their items never do.");
    static final TextKey RESTORED_CHAINS = TextKey.of("jsc.prophet.rman.restored_chains",
            "Database %s restored from %s, as of day %s; its tables of items came back empty, their items never do,"
                    + " and its blockchain tables stay as they are now.");
    static final TextKey NO_BACKUP = TextKey.of("jsc.prophet.rman.no_backup", "RMAN-06023: no backup of %s found");
    static final TextKey NO_DATABASE = TextKey.of("jsc.prophet.rman.no_database",
            "RMAN-06004: no database named %s on this network");
    static final TextKey BACKUP_FAILED = TextKey.of("jsc.prophet.rman.backup_failed",
            "RMAN-03002: failure of backup command: %s could not be written");
    static final TextKey RESTORE_FAILED = TextKey.of("jsc.prophet.rman.restore_failed",
            "RMAN-03002: failure of restore command: %s could not be read");
    static final TextKey RESTORE_HOLDS = TextKey.of("jsc.prophet.rman.restore_holds",
            "RMAN-06054: %s holds items in its tables; move them out before restoring it");
    static final TextKey NO_FILE_HOST = TextKey.of("jsc.prophet.rman.no_host",
            "RMAN-06003: no server of this network keeps the engine's files");
    static final TextKey BACKUPS_LISTED = TextKey.of("jsc.prophet.rman.listed", "Backup sets: %s.");

    // GoldenGate.
    static final TextKey REPLICATING = TextKey.of("jsc.prophet.ggs.replicating",
            "Replication to %s started: the catalogue is copied there every %s seconds, read there as %s.");
    static final TextKey REPLICATION_STOPPED = TextKey.of("jsc.prophet.ggs.stopped", "Replication to %s stopped.");
    static final TextKey NO_SUCH_NETWORK = TextKey.of("jsc.prophet.ggs.no_network",
            "OGG-00664: no network named %s is reachable through the federation");
    static final TextKey NOT_REPLICATING = TextKey.of("jsc.prophet.ggs.not_replicating",
            "OGG-01224: nothing is replicated to %s");
    static final TextKey REPLICAS_TOO_MANY = TextKey.of("jsc.prophet.ggs.too_many",
            "OGG-01031: a Prophet Database replicates to at most %s networks");
    static final TextKey UNNAMED = TextKey.of("jsc.prophet.ggs.unnamed",
            "OGG-00665: this network has no name for the copy to go by; name it first");

    // Data Guard.
    static final TextKey NO_STANDBY = TextKey.of("jsc.prophet.dg.no_standby",
            "ORA-16532: no standby Mainframe on this network: set a Mainframe to failover on it");
    static final TextKey STANDBY_NO_ENGINE = TextKey.of("jsc.prophet.dg.no_engine",
            "ORA-16766: the standby %s does not have the Prophet Database installed");
    static final TextKey SWITCHED = TextKey.of("jsc.prophet.dg.switched",
            "Switchover done: %s is the primary now, and %s its standby.");
    static final TextKey SWITCH_BUSY = TextKey.of("jsc.prophet.dg.busy",
            "ORA-16467: %s Operations are in flight on the primary; let them settle, or FAILOVER.");
    static final TextKey FAILED_OVER = TextKey.of("jsc.prophet.dg.failed_over",
            "Failover done: %s is the primary now; %s Operations in flight were lost.");
    static final TextKey VALID = TextKey.of("jsc.prophet.dg.valid",
            "Standby %s is ready for switchover: Prophet Database %s, applied %s s ago.");
    static final TextKey VALID_STALE = TextKey.of("jsc.prophet.dg.stale",
            "Standby %s has not caught up yet: it is applied once a second while the primary runs.");
    static final TextKey DG_SHOWN = TextKey.of("jsc.prophet.dg.shown", "Data Guard: %s. Protection: %s.");
    static final TextKey PROTECTION = TextKey.of("jsc.prophet.dg.protection", "Maximum availability");
    static final TextKey SYNCHRONIZED = TextKey.of("jsc.prophet.dg.synchronized", "synchronized");
    static final TextKey NOT_SYNCHRONIZED = TextKey.of("jsc.prophet.dg.not_synchronized", "not synchronized");
    static final TextKey ROLE_PRIMARY = TextKey.of("jsc.prophet.dg.primary", "PRIMARY");
    static final TextKey ROLE_STANDBY = TextKey.of("jsc.prophet.dg.standby", "STANDBY");
    static final TextKey NEVER = TextKey.of("jsc.prophet.dg.never", "never");
    static final TextKey SECONDS = TextKey.of("jsc.prophet.dg.seconds", "%s s");

    // Features.
    static final TextKey FEATURES_LISTED = TextKey.of("jsc.prophet.features.listed",
            "Prophet Database %s: %s of %s features.");
    static final TextKey FEATURE_HERE = TextKey.of("jsc.prophet.features.here", "yes");
    static final TextKey FEATURE_LATER = TextKey.of("jsc.prophet.features.later", "from %s");

    // Flashback Query.
    static final TextKey SNAPSHOT_TOO_OLD = TextKey.of("jsc.prophet.flashback.too_old",
            "ORA-01555: snapshot too old: the Operations log reaches back %s minutes");

    // Blockchain Tables.
    static final TextKey BLOCKCHAIN_CREATED = TextKey.of("jsc.prophet.blockchain.created",
            "Table %s created: a blockchain table, each row chained to the one before and to Teracoin's block %s.");

    // PL/IQL.
    static final TextKey PLIQL_DONE = TextKey.of("jsc.prophet.pliql.done",
            "PL/IQL procedure successfully completed.");
    static final TextKey PLIQL_BAD = TextKey.of("jsc.prophet.pliql.bad",
            "PLS-00103: %s could not be read as a parameter");
    static final TextKey PLIQL_STOPPED = TextKey.of("jsc.prophet.pliql.stopped", "ORA-06512: at line %s: %s");

    // Usage of a command written wrong.
    static final TextKey USAGE_PLUGGABLE = TextKey.of("jsc.prophet.usage.pluggable",
            "CREATE PLUGGABLE DATABASE name [FOR TEAM 'team'] [USING 'file'] | ALTER PLUGGABLE DATABASE name OPEN"
                    + " [READ ONLY] | CLOSE | UNPLUG INTO 'file' | DROP PLUGGABLE DATABASE name |"
                    + " ALTER SESSION SET CONTAINER = name");
    static final TextKey USAGE_QUEUE = TextKey.of("jsc.prophet.usage.queue",
            "CREATE QUEUE name | DROP QUEUE name | ENQUEUE name 'message' | DEQUEUE name");
    static final TextKey USAGE_VIEW = TextKey.of("jsc.prophet.usage.view",
            "CREATE MATERIALIZED VIEW name [REFRESH EVERY n MINUTES] AS QUERY ... | REFRESH MATERIALIZED VIEW name"
                    + " | DROP MATERIALIZED VIEW name");
    static final TextKey USAGE_INMEMORY = TextKey.of("jsc.prophet.usage.inmemory",
            "ALTER ITEM item INMEMORY | ALTER ITEM item NO INMEMORY");
    static final TextKey USAGE_BACKUP = TextKey.of("jsc.prophet.usage.backup",
            "BACKUP DATABASE name | RESTORE DATABASE name");
    static final TextKey USAGE_REPLICATION = TextKey.of("jsc.prophet.usage.replication",
            "START REPLICATION TO 'network' | STOP REPLICATION TO 'network'");

    private ProphetDbTexts() {
    }
}
