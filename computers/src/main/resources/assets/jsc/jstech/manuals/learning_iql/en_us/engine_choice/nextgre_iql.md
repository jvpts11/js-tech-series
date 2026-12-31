---
section: engine_choice
order: 396
icon: jsc:mainframe
---
# NextgreIQL and EXPLAIN

NextgreIQL is the engine that shows you how it plans. Before any work is done, you can ask for the plan of a CRAFT or a SELECT, and read which steps it would take and where each step runs. Take it when your crafts are slow, and you want to know why.

> [!DEFINE] Query plan
> The steps the engine chose to answer a statement, with where each step runs and what it costs in ticks.

A craft is made in steps, and each step runs at a bench or on a machine. A bench is a Crafting Computer, where hand-made recipes run. A machine is a processing machine, and it runs its own recipes.

> [!DEFINE] Bench
> A Crafting Computer, where hand-made crafting recipes run.

> [!DEFINE] Machine
> A processing machine, which runs its own recipes.

You can also change a plan with hints ([](jsc:nextgre_hints)), which are words written after a CRAFT.

> [!DEFINE] Hint
> A setting written after a CRAFT that changes the plan it makes, such as PREFER MACHINE.

{{table}} shows the version for each era. You install it on the Mainframe, in place of the Midsoft IQL Server ([](jsc:engine_services)). It holds 48 MB of the Mainframe's memory.

Table: NextgreIQL versions by era

| Era of the Mainframe | NextgreIQL version |
| --- | --- |
| Legacy | 7.0 |
| Transition | 8.3 |
| Standard | 9.0 |
| Advanced | 16 |
| Exa | 18 |

It keeps views and procedures ([](jsc:iql_views)), and your databases and your jobs work as on any engine ([](jsc:databases_master)).

When a statement is done, NextgreIQL answers with a tag: the statement's own name, and how many rows it changed.

Table: What NextgreIQL answers

| You type | It answers |
| --- | --- |
| `CREATE TABLE orders (id INT)` | `CREATE TABLE` |
| `INSERT INTO orders VALUES (1), (2)` | `INSERT 0 2` |
| `DELETE FROM orders WHERE id = 1` | `DELETE 1` |
| `CREATE VIEW low AS QUERY * FROM items WHERE qty < 64` | `CREATE VIEW` |
| `USE shop` | `You are now connected to database "shop".` |

The nought after an INSERT is always there, and means nothing. A refusal begins with ERROR.

## Showing a plan with EXPLAIN

EXPLAIN shows the plan without starting it. The place to ask is the engine's own program, the Nextgre Planner Studio, on any desktop computer of the network ([](jsc:nextgre_planner_studio)). At a prompt, iql does not know the word.

1. Open the Nextgre Planner Studio.
2. Type CRAFT, the quantity and the item name, such as CRAFT 64 iron_ingot. You may write EXPLAIN in front, or leave it to the Studio.
3. Press Explain, or [[F7]].

```iql explain_craft.iql
EXPLAIN CRAFT 64 iron_ingot
```

The Studio draws the plan as boxes, one for each step. A Sigma program that runs the statement gets it as a table instead, with one row for each step ([](jsc:iql_library)).

{{table}} shows the columns of an explained plan:

Table: The columns of an explained plan

| Column | What it shows |
| --- | --- |
| `step` | The step's label and its quantity, as the steps table below shows. |
| `where` | Whether a bench or a machine runs the step, and how many runs it takes. |
| `estimate` | The cost in ticks, worked out before anything runs. |
| `actual` | Blank until the plan runs. Then it shows the time the step took. |
| `hints` | The hints that shaped the step. |

Each step of the plan is one of these:

Table: The steps of a plan

| Step label | What it means |
| --- | --- |
| `Craft <item> x<n>` | Makes the item, in the quantity shown. |
| `Process <item> x<n>` | Processes the item in a machine. |
| `Pull <item> x<n>` | Takes items from one storage server. There is one row for each server. |
| `Index Seek <item> x<n>` | One read for the whole quantity, from the servers named after from. |
| `Missing <item> x<n>` | The network holds none of it and makes none of it. |

Steps that run side by side are grouped. The group says how many steps it has, and how many of them run at once.

## Running a plan with EXPLAIN ANALYZE

EXPLAIN ANALYZE does the work as well. The engine starts the craft, and the plan fills in the actual time of each step as the step runs. In the Studio, press Explain Analyze, or [[Shift]]+[[F7]].

The answer names the plan the engine chose, how many plans it weighed, and the first eight characters of the Operation. The Studio shows the times as they come.

## Where the items come from

EXPLAIN SELECT shows where the items would come from, without moving anything. The answer gives the quantity, the item, how many servers would hand it over, and the cost in ticks.

EXPLAIN also takes a QUERY, and tells you what the query read and where ([](jsc:near_data)).

## ANALYZE on its own

A plain ANALYZE, with no statement after it, does the maintenance of the network's index, at the Mainframe's prompt ([](jsc:maintenance_analyze_vacuum_reindex)). NextgreIQL then gathers statistics for the Studio, and the answer gives the item types, servers and recipes it measured. The button Gather Statistics in the Studio gathers them from any computer.

The Studio shows these statistics: item types indexed, servers, recipes timed, crafts measured, and the time of the last ANALYZE.

## How the engine chooses a plan

The engine does not guess a plan. It gives every candidate plan a cost in ticks, one for each way it found to make the item, and it chooses the cheapest. It times each craft that runs, so its next plans reckon with the speed of your own network.

The Studio's Rules tab lists the rules that shape the weighing: Weigh machines against benches, Weigh every recipe of the result, Use measured times, Count steps that run at once, and Weigh the fastest servers. You can switch these rules in the Studio.

The Mainframe keeps the last 16 plans, and the Studio's History tab lists them. Other mods can add rules, hints and statistics to NextgreIQL.

## If something goes wrong

> [!PROBLEM] The answer is "syntax: unknown verb: EXPLAIN".
> You typed it after iql at a prompt, or the network runs another engine. Use the Nextgre Planner Studio, on a network that runs NextgreIQL.

> [!PROBLEM] The answer is "EXPLAIN shows the plans of CRAFT, SELECT and QUERY".
> Put EXPLAIN only before one of those three.

> [!PROBLEM] The answer is "EXPLAIN needs a statement to explain".
> Write the CRAFT or the SELECT after EXPLAIN.

> [!PROBLEM] The answer is "no item is called" and the name you typed.
> Check the spelling, and use the short name, such as iron_ingot.

> [!PROBLEM] The answer says that nothing on the network knows how to make the item.
> No recipe makes it. Teach the network one ([](jsc:pattern_encoders)), or choose another item.

> [!PROBLEM] The answer says every plan for the item was set aside.
> The planner's rules rejected every plan. Look at the Rules tab of the Nextgre Planner Studio.

> [!PROBLEM] The answer says the network could not start the craft.
> Check the network's storage and machines.

> [!SEE] jsc:nextgre_hints, jsc:nextgre_planner_studio
