---
section: engine_choice
order: 401
icon: jsc:mainframe
---
# Processing near the data

A query that reads a large table and answers a few rows spends most of its time moving rows across the cable. The Exa era brings hardware that works where the data is, so only the answer crosses.

> [!DEFINE] computational drive
> A Vaultis Bolt NVMe CS drive, with a processor of its own that filters and sums rows where they lie.

> [!DEFINE] PIM memory
> The DDR6-PIM modules, which work a query's steps in memory inside the modules themselves.

You need the hardware, an engine that uses it, and a table of your own ([](jsc:databases_tables)). With computational drives in the servers that table lies on, a query's scan, its WHERE and its sums run on the drives, and only the rows that come out cross the cable. A query that joins two tables reads them the ordinary way. With PIM memory in the Mainframe, the steps in memory (sorting, grouping, joining) run in the modules. Moving items is the same either way.

## Which engines do it

The Prophet Database does it from 11g, as its Smart Scan, with nothing to switch on. NextgreIQL does it once you create its extension: CREATE EXTENSION nearscan, and DROP EXTENSION nearscan undoes it. The prompt does not take those two statements, so run them from a Sigma program with Iql.Run ([](jsc:iql_library)). The Midsoft IQL Server and Prophet YourIQL never do it.

## Seeing where each step ran

```iql explain.iql
EXPLAIN PLAN FOR QUERY item, COUNT(*) FROM shop.sales WHERE qty > 1000 GROUP BY item
```

On the Prophet Database, EXPLAIN PLAN FOR and a query runs it and shows its plan instead of its rows. Type it in the worksheet of Prophet IQL Developer, or write the query alone there and press Explain Plan ([](jsc:prophet_developer)). On NextgreIQL, write EXPLAIN QUERY. Its Planner Studio shows you the line under the plan, and a Sigma program gets every step.

Each step has a row, the last first. The column step says what it did, object to what, rows how many rows came out of it, and ran_on where it ran ({{table}}).

Table: Where a step of a plan runs

| Where it ran | What it means |
| --- | --- |
| on the drive | On a computational drive, beside the rows. |
| in memory | In the Mainframe's memory. |
| in memory (PIM) | In the Mainframe's PIM modules. |
| on the server | On the Mainframe, after crossing the cable. |

The line under the plan tells you what crossed the cable. With Smart Scan, it says how many rows were read on how many drives, and how few crossed. Without it, it says how many rows crossed to be worked on the server. The catalog of master is read from the Mainframe's memory, so nothing of it crosses.

## If something goes wrong

> [!PROBLEM] You have computational drives, and no step says on the drive.
> The query reads a table of master, or joins two tables, or the drives are in servers your table does not lie on. Make the database on the servers that have them, with CREATE DATABASE and ON ([](jsc:databases_master)).

> [!SEE] jsc:prophet_features, jsc:databases_weight
