---
section: engine_choice
order: 401
icon: jsc:mainframe
---
# Processing near the data

A query that reads a large table and answers a few rows spends most of its time moving rows across the cable. The Exa age brings hardware that works where the data is, so only the answer crosses.

> [!DEFINE] computational drive
> A Vaultis Bolt NVMe CS drive, with a processor of its own that filters and sums rows where they lie.

> [!DEFINE] PIM memory
> The DDR6-PIM modules, which work a query's steps in memory inside the modules themselves.

With computational drives in the servers a table of yours lies on, a query's scan, its WHERE and its sums run on the drives, and only the rows that come out cross the cable. With PIM memory in the Mainframe, the steps in memory (sorting, grouping, joining) run in the modules. Moving items is the same either way.

## Which engines do it

The Prophet Database does it from 11g, as its Smart Scan. NextgreIQL does it once you create its extension: CREATE EXTENSION nearscan, and DROP EXTENSION nearscan undoes it. The Midsoft IQL Server and Prophet YourIQL never do.

## Seeing where each step ran

```iql explain.iql
EXPLAIN PLAN FOR QUERY item, COUNT(*) FROM shop.sales WHERE qty > 1000 GROUP BY item
```

On the Prophet Database, EXPLAIN PLAN FOR and a query runs it and shows its plan instead of its rows; on NextgreIQL, write EXPLAIN QUERY. Each step has a row, the last first: what it did, to what, how many rows came out of it, and where it ran ({{table}}).

Table: Where a step of a plan runs

| Where it ran | What it means |
| --- | --- |
| on the drive | On a computational drive, beside the rows. |
| in memory | In the Mainframe's memory. |
| in memory (PIM) | In the Mainframe's PIM modules. |
| on the server | On the Mainframe, after crossing the cable. |

The line under the plan tells you what crossed the cable: with Smart Scan, how many rows were read on how many drives and how few crossed; without it, how many rows crossed to be worked on the server. The catalog of master is read from the Mainframe's memory, so nothing of it crosses.

> [!SEE] jsc:prophet_features, jsc:databases_weight
