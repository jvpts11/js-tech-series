---
section: engine_choice
order: 403
icon: jsc:mainframe
---
# The Prophet Database: its features

Beside its states, the Prophet Database has the features of the enterprise engine it is modelled on, each from the version it came in. A Mainframe whose version is older answers ORA-00439 and names the version a feature needs. SHOW FEATURES lists them for the version you run.

Table: The features of the Prophet Database by version

| Feature | From | What it gives you |
| --- | --- | --- |
| PL/IQL | 7 | Procedures written as Prophet writes them. |
| Partitioning | 8 | The catalog split by mod; a query on one mod reads that part only. |
| Materialized Views | 8i | A query's rows kept as a table and refreshed on a schedule. |
| RMAN | 8i | A database written out whole into a backup set, and read back. |
| Advanced Queuing | 8i | Message queues between programs. |
| RAC | 9i | Subframes read their parts of the index with no hop. |
| Data Guard | 9i | A standby Mainframe kept up to date, which takes over with everything. |
| Flashback Query | 9i | The stock read as it was at a past moment. |
| Smart Scan | 11g | A query's filtering run on the computational drives. |
| GoldenGate | 11g | The catalog copied to another network of the federation. |
| Multitenant | 12c | Pluggable catalogues, one per team. |
| In-Memory | 12c | Chosen items whose reads skip the disks' wait. |
| Autonomous | 18c | How often it looks and how much it asks for, tuned by itself. |
| Blockchain Tables | 21c | Tables whose rows nobody can change or take out. |

## PL/IQL

```iql restock.iql
CREATE OR REPLACE PROCEDURE restock (item IN ITEM, n IN NUMBER DEFAULT 64) IS
BEGIN
  CRAFT n item;
END restock;
BEGIN restock('torch'); END;
```

A PL/IQL procedure takes its parameters in brackets, each a name, IN and a type, and its statements between BEGIN and END. CREATE OR REPLACE drops the one of that name first. A block of statements between BEGIN and END runs them in order and stops at the first that fails, naming its line.

## Partitioning, In-Memory and Autonomous

PARTITION ITEMS BY MOD splits the catalog by mod, and UNPARTITION ITEMS joins it again. A query whose WHERE names one mod's items, as item LIKE 'create:%', reads that partition only, and EXPLAIN PLAN shows how many it skipped.

ALTER ITEM diamond INMEMORY holds an item in memory: every Operation that moves it skips the wait of the disks it lies on. ALTER ITEM diamond NO INMEMORY lets it go, and SHOW INMEMORY lists what is held, at most 256 kinds of item.

ALTER SYSTEM SET AUTONOMOUS = ON has the engine tune how often it looks and how much it asks for at once: it looks every second and asks for more while a state is at work or cannot hold, and looks less often while every state holds. Its Reactions say each time it tunes itself.

## Materialized views

```iql ores_view.iql
CREATE MATERIALIZED VIEW ores REFRESH EVERY 5 MINUTES AS QUERY item, qty FROM items WHERE item LIKE '%ore%';
QUERY * FROM ores;
REFRESH MATERIALIZED VIEW ores;
```

A materialized view keeps a query's rows as a table of the database you use. You read it as any table, and nothing writes it but the engine, which runs its query again every so many minutes, or when you REFRESH it. DROP MATERIALIZED VIEW drops it with its table.

## Queues

CREATE QUEUE orders makes a queue. ENQUEUE orders 'craft 64 torches' puts a message on it, and DEQUEUE orders takes the oldest off and answers with it. A program writes and reads a queue the same way, through Iql or Iql.Connect, so two programs pass work to each other. A queue holds at most 256 messages.

## Backups with RMAN

BACKUP DATABASE shop writes the database whole, its tables, rows, indexes and triggers, into a backup set in the engine's folder on the Mainframe's disk, where the Backup Console and the tape library take it as any file. RESTORE DATABASE shop reads the latest set back. A table of items comes back empty: items that left the network never come back from a backup. LIST BACKUP lists the sets.

## Flashback Query

```iql flashback.iql
QUERY item, qty FROM items AS OF 10 MINUTES AGO WHERE item = 'diamond'
```

AS OF reads the stock as it was 10 seconds, minutes or hours ago, worked back from the Operations log. Only reading: the stock itself is never rewound, as that would make items twice. A moment older than the log reaches answers ORA-01555.

## Data Guard and RAC

A Mainframe set to failover on the network is the standby. Once a second the Prophet Database brings it up to date: its states, catalogues, queues, views and procedures. When the primary goes, the standby takes over as the failover Mainframe does, and holds the network to the same states.

SWITCHOVER changes the two over once no Operation is in flight. FAILOVER changes them at once, and what was in flight is lost. VALIDATE STANDBY tells you whether the standby is ready, and SHOW DATA GUARD lists both with how far behind the standby is.

From 9i, the Subframes of a network running the Prophet Database are full peers: a lookup on the part of the index a Subframe holds pays no hop.

## GoldenGate

START REPLICATION TO 'north' copies this network's catalog to the network named north, every 10 seconds, when the federation reaches it and it runs the Prophet Database. There you read it as a table of its own, items$ and this network's name, without crossing the long-distance line. The copy holds counts, never items, and its copied column says how many seconds old it is. STOP REPLICATION TO 'north' stops it.

## Blockchain tables

```iql ledger.iql
CREATE BLOCKCHAIN TABLE ledger (who TEXT, amount INT);
INSERT INTO ledger VALUES ('alice', 64);
```

A blockchain table takes rows and never lets one change or go: UPDATE, DELETE, TRUNCATE and ALTER are refused with ORA-05715. Each row gets three columns of the chain: the day it was written, the newest block of Teracoin then, and a hash of its values with the hash of the row before it. The table can be dropped only once its newest row is 16 days old.

> [!SEE] jsc:prophet_database, jsc:prophet_catalogues, jsc:near_data, jsc:prophet_developer
