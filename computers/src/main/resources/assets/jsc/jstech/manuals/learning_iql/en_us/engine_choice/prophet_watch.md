---
section: engine_choice
order: 400
icon: jsc:mainframe
---
# The Prophet Database: watches, forgetting and SHOW STATES

A watch does something once, when the stock of an item crosses a line you drew. KEEP is for a level you always want; a watch is for everything else, such as moving the excess to another server, or crafting a large batch when the last one runs low. You write the condition as an item, a comparison and a number, and after DO the action, as you would write any statement.

Watches belong to the Prophet Database, so your Mainframe must run it ([](jsc:prophet_database)). Type them in the prompt of the Prophet Reactive Console ([](jsc:prophet_console)).

1. Type WATCH, the item, the comparison and the number.
2. Type DO, then the action.
3. Press Apply. The answer says watch 1 set, and writes the watch back in full, so you can check it.

```iql watch_redstone.iql
WATCH redstone < 500 DO CRAFT redstone TO 1000
```

Table: The comparisons

| Comparison | Means |
| --- | --- |
| `<` | below |
| `<=` | at most |
| `>` | above |
| `>=` | at least |

The first watch you set is number 1, and the next ones count up from it. A number is never used again, even after you let its watch go. The Subscriptions tab of the console lists them all.

A watch compares what the network holds, and leaves out what is still on its way. It fires once, when its condition comes true. It is armed again only after the condition has stopped being true.

## What a watch does

Table: The actions of a watch

| Action | What happens |
| --- | --- |
| `CRAFT item TO n` | Asks for what is missing to reach n of the item, counting what the network holds and what the watch already asked for. |
| Any other statement | Runs as a statement, and its answer shows in the Reactions tab. |

CRAFT with TO asks for one batch each time the watch fires, and never more than the largest batch in the settings. For a level the engine must reach whatever it takes, write a KEEP instead.

## Forgetting

Table: Forgetting an item or a watch

| Statement | What happens |
| --- | --- |
| `FORGET item` | The item is no longer kept. |
| `FORGET WATCH n` | The watch with that number is let go. |

FORGET and WATCH name the item in any of the ways KEEP does: its full id, its short name, or the name the game shows ([](jsc:prophet_database)). Forgetting an item also clears its record of recent Operations.

## SHOW STATES

SHOW STATES lists what the engine keeps and watches. Type it as two words, in any capitals, in the console or after iql at a prompt. The answer counts the states and the watches, and then shows a table.

Table: The table of SHOW STATES

| Column | What it shows |
| --- | --- |
| state | The state as you wrote it, or the WATCH statement for a watch. |
| status | The status word from the table below. |
| held | What the network holds of the item. |
| coming | How much of the item is on its way. |
| last | The last thing the engine did for it; left empty on a watch row. |

## The status words

Table: The status words

| Status | What it means |
| --- | --- |
| New | Not looked at yet. |
| Holding | In its band, with nothing on its way. |
| Working | Work is on its way to bring it into its band or keep it there. |
| Cannot hold | Below its band, and nothing could be set going. |
| Over | Above its band; nothing is thrown away to bring it down. |
| Armed | A watch waiting for its condition. |
| Fired | A watch whose condition came true. |

Holding is the good state. Cannot hold and Over need your attention. The others wait, or are in progress.

The engine does not react to watches while it is stopped or paused, so no watch fires then.

## If something goes wrong

> [!PROBLEM] The answer is "syntax: WATCH item < n DO statement (the comparison one of <, <=, >, >=)".
> Write WATCH, the item, one comparison, a number, DO, and the action. Leave a space on each side of the comparison.

> [!PROBLEM] The Reactions tab says the watch fired, and was refused, with a reason after the colon.
> Read the reason, fix the statement, let the watch go with FORGET WATCH, and set it again.

> [!PROBLEM] The Reactions tab says the watch fired with nothing to make.
> The network already holds the target, or it is on its way, so nothing is wrong.

> [!PROBLEM] FORGET says the item is not kept.
> Check the item's name in SHOW STATES. When two mods have an item of that name, write its full id.

> [!PROBLEM] FORGET WATCH says no watch is numbered that number.
> Check the number in SHOW STATES.

> [!SEE] jsc:prophet_database, jsc:prophet_youriql, jsc:prophet_console, jsc:engine_problems
