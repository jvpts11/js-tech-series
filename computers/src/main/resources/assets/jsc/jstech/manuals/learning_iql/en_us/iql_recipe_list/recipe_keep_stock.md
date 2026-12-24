---
section: iql_recipe_list
order: 410
icon: jsc:mainframe
---
# Keep a stock of an item

A stock is how many of an item the network holds. Often you want a number to stay where it is: 512 iron ingots ready for the next build, and never fewer. IQL has three ways to ask for that, and they work differently. Choose the one that fits what you need.

> [!DEFINE] Stock
> How many of an item the whole network holds, counted over all its servers.

All three only ask for crafts, so the network needs a pattern for the item, a Crafting Computer that can make it, and the ingredients ([](jsc:how_autocrafting_works)). {{table}} shows the ways to keep a stock.

Table: The ways to keep a stock

| Way | What it needs | When to use it |
| --- | --- | --- |
| KEEP, a level that the Prophet Database holds | The Prophet Database running on the Mainframe | You run that engine: it is the surest way |
| A job that crafts while the stock is low | Any engine running, and the Automation Engine installed on the Mainframe | You keep the engine your Mainframe came with |
| An IF on one action, once | Any engine running | You want one order, not a standing rule |

## KEEP: name the level, and let the engine hold it

KEEP belongs to the Prophet Database, one of the engines a Mainframe can run ([](jsc:prophet_database)). You name the item and the level, and the engine works out the crafts that reach the level and keep it there. It counts what is already on its way, the items being crafted or moved toward the stock, so it orders only what is still missing.

1. Install the Prophet Database on the Mainframe, and make it the running engine ([](jsc:engine_services)).
2. Open the Prophet Reactive Console, its program for the desktop, on a computer of the network ([](jsc:prophet_console)).
3. Type the KEEP line in the console and press Apply.
4. Look at the States tab, where the item shows with its status.

Table: Lines for KEEP

| Line | What it asks for |
| --- | --- |
| `KEEP iron_ingot >= 512` | At least 512 iron ingots, crafted as needed. |
| `KEEP iron_ingot BETWEEN 256 AND 512` | Between 256 and 512 iron ingots. |

The spaces around >= are required, and so are the words BETWEEN and AND. A name with no colon means minecraft:, so iron_ingot is the vanilla iron ingot. A mod's item needs its full name, with the mod's name before the colon. The iql command of a prompt does not know KEEP, so type it in the console.

When the level is kept, the console confirms it with a line that ends in "kept at 512 or more".

The engine looks at the network in ticks. One tick is one step of the game, and 20 ticks make one second.

> [!DEFINE] Tick
> One step of the game: 20 of them make one second.

Table: Settings of the engine

| Setting | Choices | Default |
| --- | --- | --- |
| Look at the network every | 20, 40, 100 or 200 ticks: 1, 2, 5 or 10 seconds | 20 ticks, 1 second |
| Ask for at most, in one craft | 64, 256, 1,024 or 4,096 items | 1,024 items |

You find both settings in the console's Settings tab, with the one that turns its reactions on and off. The Prophet Database reacts only while the Mainframe is on.

A watch, written WATCH item < n DO statement, runs that statement once when a level crosses the line you set. Inside a watch, CRAFT item TO n makes the item up to a level ([](jsc:prophet_watch)).

A state that reads Cannot hold means the network cannot reach the level right now.

## A job: craft while the stock is low

A job is a saved statement that the network runs by itself ([](jsc:iql_jobs)). The Automation Engine keeps the jobs and fires them on time, and it does so only while the Mainframe is on.

> [!DEFINE] Automation Engine
> The Mainframe's service that keeps the jobs and fires them on time.

The job crafts an item from a pattern, the recipe the network holds for that item.

> [!DEFINE] Pattern
> The recipe the network holds for an item, which tells it what to craft that item from.

1. Install the Automation Engine on the Mainframe ([](jsc:automation_engine)).
2. Check that the Mainframe is on and that an engine is running.
3. Make sure the network holds a pattern for the item ([](jsc:patterns)).
4. Type the job at the prompt, with iql in front ([](jsc:where_to_type_iql)).

```table
{"caption": "Lines for a job", "rows": [[{"words": "Every minute, craft 64 while below 512"}, {"literal": "CREATE JOB keep_iron AS CRAFT 64 iron_ingot IF qty < 512 EVERY 1m"}], [{"words": "Restock 64 when below 512"}, {"literal": "CREATE JOB restock_iron AS CRAFT 64 iron_ingot WHEN qty(iron_ingot) < 512"}]]}
```

The reply reads "job keep_iron created".

The first line looks at the stock every minute, and orders 64 more until the network holds 512 ingots. Choose this one when the stock may be far below the level. Set the interval longer than one craft takes, because the job counts only what is on the network, not what is on its way: with a short one, it orders more than you asked for.

The second line has a WHEN trigger, which fires on the rising edge of its condition: the moment the condition turns from false to true. It fires once for that moment, and not again while the condition stays true. So it makes 64 each time the stock falls below 512 ingots, and if that is not enough to bring it back up, nothing more happens. Use it for a stock that is full now and falls a little at a time.

> [!DEFINE] Rising edge
> The moment a condition turns from false to true.

The Automation Manager writes the second kind of job for you, without any IQL. Its form is called Restock below: you give it an item and an amount, and it creates a job that crafts that amount when the stock falls below the same amount ([](jsc:automation_manager)).

## An IF guard: one craft, when the stock is low

An IF clause on one action runs that action once, and only if its condition holds. It does not come back by itself, so use it for one order, not for a standing rule.

{{table}} shows a line with an IF.

```table
{"caption": "A line with an IF", "rows": [[{"words": "Craft 64 only when the stock is below 100"}, {"literal": "CRAFT 64 iron_ingot IF qty < 100"}]]}
```

The IF reads the network's whole stock of the item the action names. When the condition does not hold, the reply reads "the IF did not hold, so the CRAFT was not run". That is not an error: the line went through and did nothing.

## If something goes wrong

> [!PROBLEM] The reply reads "syntax: KEEP item >= n, or KEEP item BETWEEN a AND b".
> Write the spaces around >= and the words BETWEEN and AND, and give a level with each.

> [!PROBLEM] The reply reads "syntax: unknown verb: KEEP".
> You typed it at a prompt, or the network runs another engine. Type it in the Prophet Reactive Console, on a network whose engine is the Prophet Database.

> [!PROBLEM] The reply reads "no item is called steel_ingt".
> Check the item's id. A mod's item needs its mod's name before the colon.

> [!PROBLEM] The reply reads "jobs are kept by the Automation Engine; install it on the Mainframe first".
> Install the Automation Engine on the Mainframe ([](jsc:automation_engine)).

> [!PROBLEM] A state says Cannot hold, or the job fires and the stock does not grow.
> The network cannot make the item. Give it a pattern for the item and the materials that pattern uses, then ask for one craft yourself: the network says what is missing ([](jsc:when_a_craft_goes_wrong)).

> [!PROBLEM] Nothing fires while the Mainframe is off.
> Turn the Mainframe on. Jobs and the Prophet Database wait for it.

> [!SEE] jsc:iql_jobs, jsc:prophet_youriql, jsc:automation_manager, jsc:engines
