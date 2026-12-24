---
section: bus_programming
order: 131
icon: jsc:export_bus
---
# Programming buses

Programs can set a bus, as well as the window can. That is worth it when you have many buses to set alike, or when a setting should change by itself. A program can turn a bus off when a storm comes, for example, or change its filter once an order is done. You never need it to use a bus.

There are two ways to do it. IQL is the network's query language, good for one line typed at a prompt ([](jsc:iql)). Sigma is a programming language, good for a program that decides, and its sister language is Sigma#. The Book of Sigma covers both ([](jsc:sigma_two_languages)).

1. Give the bus a name in its window ([](jsc:bus_window)). A program finds a bus by its name, on its own network.
2. At the prompt of a computer on the network, type iql and a statement from the first table, such as iql SET BUS 'Ore in' OFF.
3. Press [[Enter]]. The answer is "bus Ore in set", and the setting changes in the bus's window too, marked with who set it.

A name matches regardless of capital letters, and the first bus with that name on the network is the one used, so give no two buses the same name. Put a name in quotes when it has spaces.

Vanilla items are written by their short name, such as iron_ore. Items from other mods are written in full, as namespace:path. Fluids are written with the word FLUID before them, as in FLUID water.

## IQL statements

Each statement sets one thing. To set two, write two statements.

Table: IQL statements for a bus

| Statement | What it sets |
| --- | --- |
| `SET BUS 'Ore in' ON` | Turns the bus on. |
| `SET BUS 'Ore in' OFF` | Turns the bus off. |
| `SET BUS 'Ore in' MODE ON DEMAND` | Moves only while there is a redstone signal. MODE CONTINUOUS moves at all times. |
| `SET BUS 'Ore in' FILTER ONLY iron_ore, coal` | Lists the items the bus moves, 5 at most. |
| `SET BUS 'Ore in' FILTER ALL BUT dirt` | Moves everything except the listed items. |
| `SET BUS 'Ore in' FILTER NONE` | Clears the whole filter, its tags too. |
| `SET BUS 'Ore in' FILTER TAG NONE` | Clears the tags and leaves the listed items. |
| `SET BUS 'Ore in' FILTER TAG c:ores, c:logs` | Lists tags, on an Advanced or an Exa bus, in place of the ones it had. |
| `SET BUS 'Ore in' MATCH FUZZY` | Matches loosely, on an Advanced or an Exa bus. MATCH EXACT matches exactly. |
| `SET BUS 'Ore in' KEEP 16 MAX 64` | Sets KEEP and MAX for the whole bus. |
| `SET BUS 'Ore in' KEEP iron_ore 16 MAX iron_ore 64` | Sets KEEP and MAX for one listed item, on a Transition bus. |
| `SET BUS 'Ore in' PRIORITY 5` | Sets the priority, on a Standard or later bus. |
| `SET BUS 'Ore in' WHEN STOCK iron_ore < 512` | Adds a STOCK condition. |
| `SET BUS 'Ore in' WHEN STOCK TAG c:ores < 4096` | Adds a STOCK condition for a tag. |
| `SET BUS 'Ore in' WHEN TIME BETWEEN 18:00 AND 06:00` | Sets the HOURS condition, and replaces the old one. |
| `SET BUS 'Ore in' AFTER BUS 'Coal in'` | Adds an AFTER condition. |
| `SET BUS 'Ore in' WHEN ALWAYS` | Takes every condition off, and the bus works at any time. |
| `SET BUS 'Chest wall' ACCESS READ ONLY` | Sets what the network may do with an External Storage Bus: READ ONLY, WRITE ONLY or READ AND WRITE. |

Each statement adds a condition, except for the hours, where the new pair replaces the old one. WHEN ALWAYS takes all of them off at once. To take off just one, use the bus's window ([](jsc:bus_conditions)).

## Sigma calls

A Sigma program starts from bus("Ore in") and calls what it wants to set. Calls can follow one another on one line, as in the KEEP and MAX row. The full list is in the Book of Sigma ([](jsc:buses_library)).

Table: Sigma calls for a bus

| Call | What it sets |
| --- | --- |
| `bus("Ore in").Only("iron_ore, coal");` | Lists the items the bus moves. |
| `bus("Ore in").AllBut("dirt");` | Moves everything except the listed items. |
| `bus("Ore in").Tag("c:ores");` | Adds a tag to the ones the bus lists. |
| `bus("Ore in").Fuzzy(true);` | Matches loosely. |
| `bus("Ore in").Keep(16).Max(64);` | Sets KEEP and MAX for the whole bus. |
| `bus("Ore in").Item("iron_ore").Keep(16);` | Sets KEEP for one listed item. |
| `bus("Ore in").Priority(5);` | Sets the priority. |
| `bus("Ore in").WhenStock("iron_ore", 512);` | Adds a STOCK condition. |
| `bus("Ore in").Between(18, 6);` | Adds the HOURS condition, from 18:00 to 06:00. |
| `bus("Ore in").After(bus("Coal in"));` | Adds an AFTER condition. |
| `bus("Ore in").OnDemand();` | Moves only with a redstone signal. |
| `bus("Ore in").Off();` | Turns the bus off, and On() turns it on. |

The SOFTWARE tab of a bus shows the IQL and Sigma lines that would set it as it is now, which is a good way to learn them ([](jsc:bus_window)). It writes an HOURS condition in job form, such as CREATE JOB bus_hours AS SET BUS 'Ore in' ON WHEN TIME BETWEEN 18:00 AND 06:00. That line makes no job: it becomes the bus's own HOURS condition.

## When a statement is refused

Table: Messages from a bus statement

| Message | What it means |
| --- | --- |
| SET BUS needs the bus's name, in quotes when it has spaces | The statement has no bus name, or a name with spaces and no quotes. |
| SET BUS needs a setting: ON, OFF, MODE, FILTER, MATCH, KEEP, MAX, PRIORITY, WHEN, AFTER BUS or ACCESS | The statement names no setting. Write one of the words listed. |
| a bus has no setting, and then the word you typed | The word after the bus name is not a setting. Check its spelling. |
| no bus named Ore in on this network | No bus has that name on the network the program runs on. |
| bus Ore in set | The statement worked, and the bus is set. |
| the bus Ore in cannot be set so: its era or its kind has no such setting | The bus has no such setting, such as PRIORITY on a Legacy bus, or ON and OFF on an External Storage Bus. The same is said of a sixth item in a filter and of a fifth condition. |
| no item, fluid or gas named, and then the name you typed | The filter does not know that name, and items from other mods need their full name. |
| coal is not in the filter of the bus Ore in | A KEEP or MAX for one item needs that item in the filter first. |
| not an hour of the day: 18:30 | An hour after BETWEEN must be a whole hour from 0 to 23, such as 18 or 18:00. |
| 25 is not an hour of the day | The same, said to a Sigma program that calls Between. |

## If something goes wrong

> [!PROBLEM] A program's line says no bus has the name.
> Check the bus's name in CONFIGURE, and check that the bus is on the network the program runs on. A bus in a part of the world that is not loaded is not found either.

> [!PROBLEM] A Sigma program stops at a line that sets a bus.
> The bus refused the setting, and the program stops there and says why, in the words of the table above.

> [!PROBLEM] The bus does not take a fifth condition.
> A bus holds up to 4 conditions. Take one off first, then set the new one.

> [!PROBLEM] A setting does not change.
> The bus's era does not have that setting. Check which settings each era has in Buses by era ([](jsc:buses_by_era)).

> [!PROBLEM] Setting an hour is refused.
> Use whole hours from 0 to 23, such as 18 for six in the evening.

> [!SEE] jsc:iql, jsc:what_iql_is, jsc:buses_library
