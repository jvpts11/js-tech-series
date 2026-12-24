---
section: engine_choice
order: 403
icon: jsc:mainframe
---
# The Prophet Database: its features

Beside keeping levels, the Prophet Database does a long list of things the other engines do not: message queues, backups, a standby Mainframe, tables nobody can falsify. Each one came in some version, and your Mainframe's era decides the version you run ([](jsc:prophet_database)). A Mainframe whose version is older answers ORA-00439 and names the version a feature needs.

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
| Smart Scan | 11g | A query's filtering run on the computational drives ([](jsc:near_data)). |
| GoldenGate | 11g | The catalog copied to another network of the federation. |
| Multitenant | 12c | Pluggable catalogues, one per team ([](jsc:prophet_catalogues)). |
| In-Memory | 12c | Chosen items whose reads skip the disks' wait. |
| Autonomous | 18c | How often it looks and how much it asks for, tuned by itself. |
| Blockchain Tables | 21c | Tables whose rows nobody can change or take out. |

No era has a version 8, 8i, 18c or 21c of its own. What came in version 8 or 8i starts on a Legacy Mainframe with 9i, and what came in 18c or 21c starts on an Advanced one with 23ai.

Type these statements in the worksheet of Prophet IQL Developer, on a desktop computer of the network ([](jsc:prophet_developer)). At an ordinary prompt, iql refuses most of them. SHOW FEATURES works in both, and lists the features with the ones your version has.

## PL/IQL

```iql restock.iql
CREATE OR REPLACE PROCEDURE restock (item IN ITEM, n IN NUMBER DEFAULT 64) IS
BEGIN
  CRAFT n item;
END restock;
BEGIN restock('torch'); END;
```

A PL/IQL procedure takes its parameters in brackets, each a name, IN and a type. Its statements go between BEGIN and END. CREATE OR REPLACE drops the one of that name first. A block of statements between BEGIN and END runs them in order and stops at the first that fails, naming its line.

Type PL/IQL in the prompt of the Prophet Reactive Console, one piece at a time and each on a single line: first the procedure, then the block that runs it. The worksheet cannot run it, because it takes every semicolon as the end of a statement. The ordinary CREATE PROCEDURE works on this engine too ([](jsc:databases_procedures)).

## Partitioning, In-Memory and Autonomous

PARTITION ITEMS BY MOD splits the catalog by mod, and UNPARTITION ITEMS joins it again. A query whose WHERE names one mod's items, as item LIKE 'create:%', reads that partition only. EXPLAIN PLAN FOR shows you how many it skipped.

ALTER ITEM diamond INMEMORY holds an item in memory, so every Operation that moves it skips the wait of the disks it lies on. Each kind of item held takes 64 KB of the Mainframe's memory, and an engine holds at most 256 kinds. ALTER ITEM diamond NO INMEMORY lets it go, and SHOW INMEMORY lists what is held.

ALTER SYSTEM SET AUTONOMOUS = ON lets the engine tune itself. While a state is at work or cannot hold, it looks every second and asks for more at once. While every state holds, it looks less often. The Reactions tab of the console says each time it tunes itself.

## Materialized views

```iql ores_view.iql
CREATE MATERIALIZED VIEW ores REFRESH EVERY 5 MINUTES AS QUERY item, qty FROM items WHERE item LIKE '%ore%';
QUERY * FROM ores;
REFRESH MATERIALIZED VIEW ores;
```

A materialized view keeps a query's rows as a table of the database you use. You read it as any table, and only the engine writes it. The engine runs its query again every so many minutes, or when you REFRESH it. DROP MATERIALIZED VIEW drops it with its table. An engine keeps at most 32 of them, with up to 4,096 rows each.

## Queues

A queue passes work from one program to another, even when the second one is not running yet. CREATE QUEUE orders makes one. ENQUEUE orders 'craft 64 torches' puts a message on it, and DEQUEUE orders takes the oldest off and answers with it. A program writes and reads a queue the same way, through Iql ([](jsc:iql_library)). An engine has at most 16 queues, a queue holds at most 256 messages, and a message at most 1,024 characters.

## Backups with RMAN

BACKUP DATABASE shop writes the database whole into a backup set: its tables, rows, indexes and triggers. The set is a file in the engine's folder on the Mainframe's disk, where the Backup Console and the tape library take it as any file. It is named after the database and the day, as shop_12.bkp, so a second backup on the same day takes the first one's place. A database too long for one file goes on in others beside it, with the same name and the part's number at its end. Copy and move them all together, as a restore reads every one.

RESTORE DATABASE shop reads the latest set back, once the database holds no items. A table of items comes back empty, because items that left the network never come back from a backup. LIST BACKUP lists the last 16 sets of the engine. One more takes the oldest off the list, and its files stay on the disk until you delete them.

## Flashback Query

```iql flashback.iql
QUERY item, qty FROM items AS OF 10 MINUTES AGO WHERE item = 'diamond'
```

AS OF reads the stock as it was 10 seconds, minutes or hours ago, worked back from the Operations log. It is only for reading: the stock itself is never rewound, as that would make items twice. The log keeps the last 256 Operations, so a busy network reaches back less far. A moment before the log begins answers ORA-01555, with how many minutes back you can go.

## Data Guard and RAC

A second Mainframe set to failover on the network is the standby ([](jsc:failover)). Install the Prophet Database on it as well. Once a second the engine brings the standby up to date with its states, catalogues, queues, views and procedures. When the primary goes, the standby takes over, and holds the network to the same states.

SWITCHOVER changes the two over once no Operation is in flight. FAILOVER changes them at once, and what was in flight is lost. VALIDATE STANDBY tells you whether the standby is ready, and SHOW DATA GUARD lists both with how far behind the standby is.

From 9i, the Subframes of a network running the Prophet Database are full peers ([](jsc:subframes)). A read of the part of the index a Subframe holds costs no extra wait.

## GoldenGate

START REPLICATION TO 'north' copies this network's catalog every 10 seconds to the network named north. The federation must reach that network ([](jsc:wan_gateways)), it must run the Prophet Database, and yours needs a name of its own.

There you read the copy as a table, items$ and this network's name, without crossing the long-distance line. The copy holds counts, never items, for up to 4,096 kinds, and its copied column says how many seconds old it is. STOP REPLICATION TO 'north' stops it. An engine copies to at most 8 networks.

## Blockchain tables

```iql ledger.iql
CREATE BLOCKCHAIN TABLE ledger (who TEXT, amount INT);
INSERT INTO ledger VALUES ('alice', 64);
```

A blockchain table takes rows and never lets one change or go, so nobody can argue with what it says later. UPDATE, DELETE, TRUNCATE and ALTER are refused with ORA-05715. Each row gets three columns of the chain: the day it was written, the newest block of Teracoin then, and a hash of its values with the hash of the row before it. The table can be dropped only once its newest row is 16 days old.

## If something goes wrong

> [!PROBLEM] The answer starts with ORA-00439.
> Your Mainframe's version is older than the feature. The answer names the version you need.

> [!PROBLEM] You run a PL/IQL block in the worksheet, and it answers with a syntax message.
> Type it on a single line in the prompt of the Prophet Reactive Console.

> [!PROBLEM] SWITCHOVER answers ORA-16766.
> The standby has no Prophet Database. Install it there, and wait a second for it to be brought up to date.

> [!PROBLEM] START REPLICATION answers OGG-00665.
> Your network has no name for the copy to carry. Name it first ([](jsc:network_identity)).

> [!SEE] jsc:prophet_database, jsc:prophet_catalogues, jsc:near_data, jsc:prophet_developer
