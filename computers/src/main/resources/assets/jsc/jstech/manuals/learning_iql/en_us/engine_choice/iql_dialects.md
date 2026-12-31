---
section: engine_choice
order: 404
icon: jsc:mainframe
---
# The four dialects side by side

The four engines read the same IQL. Every statement in the chapters before this one works on all of them, written the same way. A dialect is what is left: the few words one engine has and the others do not, the way it answers, and the names it gives its files.

You need this page when you change engines, when a statement copied from another network is refused, or when an answer does not look like the ones in this book.

## Which dialect you are in

The dialect goes with the engine that runs on the Mainframe, not with the computer you type at. Open the Network Manager and look at the Services tab: the running engine says which dialect it speaks ([](jsc:network_manager)).

With only a prompt at hand, ask for a table that does not exist, and look at how the refusal begins ({{table}}).

```iql who_answers.iql
DELETE FROM nothing_here
```

Table: How each engine begins a refusal

| Engine | It answers |
| --- | --- |
| Midsoft IQL Server | `Msg 208: Invalid object name 'nothing_here'.` |
| NextgreIQL | `ERROR:  Invalid object name 'nothing_here'.` |
| Prophet YourIQL | `ERROR 1146: Invalid object name 'nothing_here'.` |
| Prophet Database | `ORA-00942: Invalid object name 'nothing_here'.` |

The number is the engine's own for that fault, so the same fault has a number on three of them and none on NextgreIQL.

## The first rows of a query

This is the difference you meet first. {{table}} asks each engine for the ten items you have most of.

Table: The ten fullest items, on each engine

| Engine | You write |
| --- | --- |
| Midsoft IQL Server | `QUERY TOP 10 item, qty FROM items ORDER BY qty DESC` |
| NextgreIQL | `QUERY item, qty FROM items ORDER BY qty DESC LIMIT 10` |
| Prophet YourIQL | `QUERY item, qty FROM items ORDER BY qty DESC LIMIT 10` |
| Prophet Database | `QUERY item, qty FROM items ORDER BY qty DESC FETCH FIRST 10 ROWS ONLY` |

LIMIT works on all four. Use it in a script or a program you mean to share, and it runs on any network. TOP is refused by every engine but Midsoft's, and FETCH FIRST by every engine but the Prophet Database.

## What only one engine knows

Table: The words of one engine alone

| Words | Engine | What they are for |
| --- | --- | --- |
| `EXPLAIN CRAFT`, `EXPLAIN SELECT`, `EXPLAIN ANALYZE` | NextgreIQL | The plan of a craft or a transfer, before or after it runs ([](jsc:nextgre_iql)) |
| `PREFER MACHINE` and the other hints | NextgreIQL | Changing the plan of a craft ([](jsc:nextgre_hints)) |
| `CREATE EXTENSION` | NextgreIQL | Adding a feature to the engine, as nearscan ([](jsc:near_data)) |
| `KEEP`, `WATCH`, `FORGET`, `SHOW STATES` | Prophet Database | A level the engine keeps by itself ([](jsc:prophet_database)) |
| `AS OF 10 MINUTES AGO` | Prophet Database | The stock as it was ([](jsc:prophet_features)) |
| `CREATE MATERIALIZED VIEW`, `CREATE QUEUE`, `BACKUP DATABASE`, `CREATE BLOCKCHAIN TABLE` | Prophet Database | Its features, each from a version on ([](jsc:prophet_features)) |
| `CREATE VECTOR INDEX`, `VECTOR_DISTANCE` | Prophet Database | Items that are like one another ([](jsc:vector_search)) |

Two engines show how a query over tables was run, and each asks in its own words: EXPLAIN QUERY on NextgreIQL, EXPLAIN PLAN FOR QUERY on the Prophet Database.

Views and procedures are kept by all of them, with one gap: Prophet YourIQL keeps none before version 5.0, which is the Transition's ([](jsc:prophet_youriql)).

## A procedure, written two ways

This one runs on any engine that keeps procedures:

```iql restock.iql
CREATE PROCEDURE restock @item ITEM, @n INT = 64 AS { CRAFT @n @item };
EXEC restock 'torch';
```

The Prophet Database runs it too, and also takes it in PL/IQL, the way Prophet writes a procedure:

```iql restock_plsql.iql
CREATE OR REPLACE PROCEDURE restock (item IN ITEM, n IN NUMBER DEFAULT 64) IS
BEGIN
  CRAFT n item;
END restock;
BEGIN restock('torch'); END;
```

In the first form a parameter has an at sign before its name, everywhere it appears. In PL/IQL it has none.

## What each one says when it is done

The work done is the same. The words are not, which matters to a Sigma program that reads them. {{table}} shows the answer to CREATE TABLE and to an INSERT of two rows.

Table: The answer to the same work

| Engine | `CREATE TABLE orders (id INT)` | `INSERT INTO orders VALUES (1), (2)` |
| --- | --- | --- |
| Midsoft IQL Server | `Commands completed successfully: table orders created.` | `(2 rows affected)` |
| NextgreIQL | `CREATE TABLE` | `INSERT 0 2` |
| Prophet YourIQL | `Query OK, 0 rows affected` | `Query OK, 2 rows affected` |
| Prophet Database | `Table created.` | `2 rows created.` |

## Where each one keeps its files

A database you make is written on the disks of your servers, with the names of the engine that runs. {{table}} shows them for a database called shop, on a server with Linux. On Frames the folders lie under Program Files, ProgramData or `C:\app`.

Table: The files of a database called shop

| Engine | Its folder | The data | The log |
| --- | --- | --- | --- |
| Midsoft IQL Server | `/var/opt/msiql/data` | `shop.mdf` | `shop_log.ldf` |
| NextgreIQL | `/var/lib/nextgreiql/data` | `base/shop/16384.1` | `nx_wal/000000010000000000000001` |
| Prophet YourIQL | `/var/lib/youriql` | `shop/shop.ibd` | `ib_logfile0` |
| Prophet Database | `/u01/app/prophet/oradata` | `shop/shop01.dbf` | `shop/redo01.log` |

## Taking a script to another engine

1. Change TOP or FETCH FIRST to LIMIT, at the end of the query.
2. Look for the words in the table of what only one engine knows. The other engines have no form of them, so that part of the script stays behind.
3. Write PL/IQL procedures again with CREATE PROCEDURE and at signs.
4. Try the script on one item before you let it loose on the network.

Your databases, their rows and your jobs need nothing: they work with whichever engine you change to. Your views and procedures stay saved, and wait for an engine that keeps them.

## If something goes wrong

> [!PROBLEM] The answer is "TOP is the Midsoft IQL Server's; this engine limits with LIMIT".
> Take TOP and its number out, and write LIMIT and the number at the end.

> [!PROBLEM] The answer is "FETCH FIRST is the Prophet Database's; this engine limits with LIMIT".
> Write LIMIT and the number in its place.

> [!PROBLEM] The answer is "syntax: unknown verb", with KEEP, WATCH or EXPLAIN after it.
> The word belongs to an engine the network does not run, or that engine takes it only in its own program ([](jsc:prophet_console), [](jsc:nextgre_planner_studio)).

> [!PROBLEM] CREATE VIEW or CREATE PROCEDURE is refused: the network's engine keeps no views or procedures.
> The network runs Prophet YourIQL 3.23, the Legacy's. Use another engine, or a Mainframe of a later era.

> [!PROBLEM] A program that read an engine's answers stopped working when the engine changed.
> It looks for the words of the old one. Have it read the rows of a QUERY instead, which are the same on all four.

> [!SEE] jsc:iql_engines_overview, jsc:engine_services
