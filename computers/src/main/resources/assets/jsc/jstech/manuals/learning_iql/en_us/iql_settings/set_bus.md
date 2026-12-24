---
section: iql_settings
order: 375
---
# SET BUS

SET BUS changes the settings of a [bus](jsc:buses) from the prompt. A bus is the part on a data cable that moves items between the network and a chest or a machine. SET BUS does what the bus's window does: it switches the bus on or off, chooses the items it moves, how many, and when ([](jsc:bus_window)). Use it when a script or a job has to change a bus, or when you have many buses to set alike.

1. Give the bus a name in its window. That name is how IQL finds it, so give each bus of a network its own.
2. At a prompt of the same network, type iql SET BUS, the name, and one setting. Put the name in quotes when it has spaces; capitals do not matter.
3. Read the reply. When it says "bus Ore in set", the bus has changed already, and its window marks the setting with IQL, or with the name of the job that made it.

Each statement changes one setting, so you type one statement for each setting you need.

```iql bus.iql
SET BUS 'Ore in' ON
SET BUS 'Ore in' KEEP 16 MAX 64
```

Table: The settings of SET BUS

| Statement | What it does |
| --- | --- |
| `SET BUS 'x' ON` | Switches the bus on. |
| `SET BUS 'x' OFF` | Switches the bus off. |
| `SET BUS 'x' MODE CONTINUOUS` | The bus moves all the time. |
| `SET BUS 'x' MODE ON DEMAND` | The bus moves only while its cable carries a redstone signal. |
| `SET BUS 'x' FILTER ONLY a, b` | The bus moves only these items, 5 at most. |
| `SET BUS 'x' FILTER ALL BUT a, b` | The bus moves everything except these. |
| `SET BUS 'x' FILTER NONE` | Empties the filter's cells. The bus keeps its tags. |
| `SET BUS 'x' FILTER TAG c:ores, c:logs` | Lists every item with these tags, 4 tags at most, in place of the tags it had. |
| `SET BUS 'x' MATCH FUZZY` | A loose match: any damage or components. |
| `SET BUS 'x' MATCH EXACT` | An exact match. |
| `SET BUS 'x' KEEP 16 MAX 64` | An Import Bus leaves 16 in the chest, and an Export Bus fills the chest up to 16. One move takes at most 64. |
| `SET BUS 'x' MAX 64` | One move takes at most 64. 0 is no limit. |
| `SET BUS 'x' KEEP iron_ore 16 MAX iron_ore 64` | The same, for one listed item, on a Transition bus. |
| `SET BUS 'x' PRIORITY 5` | Which bus goes first. A whole number, which may be negative. |
| `SET BUS 'x' WHEN STOCK iron_ore < 512` | Moves only while the network holds fewer than 512 of the item. |
| `SET BUS 'x' WHEN STOCK TAG c:ores < 4096` | The same, counting every item with the tag. |
| `SET BUS 'x' WHEN TIME BETWEEN 18 AND 6` | Moves only between these hours, in place of the hours it had. The range may cross midnight. |
| `SET BUS 'x' AFTER BUS 'Coal in'` | Waits until the named bus finishes. |
| `SET BUS 'x' ACCESS READ AND WRITE` | On an External Storage Bus: the network may take from and put into the inventory. |
| `SET BUS 'x' ACCESS READ ONLY` | The network may only take from the inventory. |
| `SET BUS 'x' ACCESS WRITE ONLY` | The network may only put into the inventory. |

After WHEN STOCK, the only comparison allowed is the < sign. KEEP and MAX take a whole number that is not negative. The hours after WHEN TIME are whole hours from 0 to 23, written 18 or 18:00. A list of items is separated by commas. An item of Minecraft takes its short name, an item of another mod its full name with the colon, and a fluid is written with its kind first, as in FLUID water.

Not every bus takes every setting: a filter needs a Legacy bus or a newer one, a condition or a priority a Standard one, and tags or a fuzzy match an Advanced one ([](jsc:buses_by_era)). What each setting means is explained with the window ([](jsc:bus_keep_max_and_priority), [](jsc:bus_filters_and_tags)).

WHEN and AFTER BUS add a condition, and a bus holds 4 conditions at most. IQL cannot take one off again, except the hours, which the next WHEN TIME replaces: remove the others in the bus's window ([](jsc:bus_conditions)).

A job can switch a bus too, such as CREATE JOB stop_ore AS SET BUS 'Ore in' OFF WHEN qty(iron_ore) >= 5000 ([](jsc:iql_jobs)).

{{table}} lists what the network answers.

Table: The replies of SET BUS

| Reply | What it means |
| --- | --- |
| `bus <name> set` | The setting is saved. |
| `no bus named <name> on this network` | No bus of that name is on the network. |
| `the bus <name> cannot be set so: its era or its kind has no such setting` | This bus does not offer that setting. The sixth item of a filter and the fifth condition are refused the same way. |
| `<item> is not in the filter of the bus <name>` | The item must be one the bus's filter lists. |
| `no item, fluid or gas named <item>` | The name is not an item, a fluid or a gas. |

## If something goes wrong

> [!PROBLEM] SET BUS needs the bus's name, in quotes when it has spaces
> Type the name after BUS, and quote it when it has spaces.

> [!PROBLEM] The reply says "SET BUS needs a setting: ON, OFF, MODE, FILTER, MATCH, KEEP, MAX, PRIORITY, WHEN, AFTER BUS or ACCESS".
> Add one setting word after the name.

> [!PROBLEM] a bus has no setting <word>
> Use one of the settings in {{table:-2}}. A name with a space in it that you did not quote gives this too: the second word is read as the setting.

> [!PROBLEM] unexpected token: <word>
> A statement has one setting. Type the next setting as a new statement.

> [!PROBLEM] no bus named <name> on this network
> Check the name in the bus's window. A bus in a part of the world that is not loaded is not found either.

> [!PROBLEM] expected a count, got: <text>
> Type a whole number after KEEP or MAX.

> [!PROBLEM] not an hour of the day: <text>
> Type a whole hour from 0 to 23. Minutes are refused, so 18:30 is not one.

> [!PROBLEM] The bus is set, and it moves nothing.
> Open its window: the ACTIVITY tab says what holds it back ([](jsc:bus_activity)).

> [!SEE] jsc:bus_filters_and_tags, jsc:bus_keep_max_and_priority, jsc:bus_conditions
