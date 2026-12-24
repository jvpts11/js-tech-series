---
section: iql_recipe_list
order: 411
icon: jsc:import_bus
---
# Store items by type

Sometimes a network should take in only some kinds of item, such as iron ore and coal and nothing else. You set that with an Import Bus, which brings items into the network from the inventory it faces ([](jsc:buses)).

> [!DEFINE] Import Bus
> A part on a data cable that moves items from the inventory it faces into the network.

A bus moves only the items on its filter. You set the filter with a SET BUS line ([](jsc:set_bus)), or in the bus's own window. Write the bus's name in single quotes when it has a space in it.

> [!DEFINE] Filter
> The list of items a bus may move.

Table: What the recipe needs

| Need | What it takes |
| --- | --- |
| Bus | An Import Bus of the Legacy or newer for a filter, of the Advanced or the Exa for tags |
| Program | None: you type the line at the prompt |
| Engine | An engine running on the Mainframe, whichever it is |

1. Place an Import Bus on a data cable, facing the inventory it takes items from.
2. Open the bus's window and give it a name, such as Ore in ([](jsc:bus_window)).
3. Type iql SET BUS 'Ore in' FILTER ONLY iron_ore, coal at the prompt.
4. Read the reply, "bus Ore in set", and look at the filter in the bus's window: the two items are in its cells.

{{table}} shows more lines for the same bus.

Table: Lines for a bus named Ore in

| Line | What the bus does |
| --- | --- |
| `SET BUS 'Ore in' FILTER ONLY iron_ore, coal` | Moves only iron ore and coal. |
| `SET BUS 'Ore in' FILTER ALL BUT dirt` | Moves everything except dirt. |
| `SET BUS 'Ore in' FILTER NONE` | Empties the filter's cells. An Import Bus with nothing listed takes everything. |
| `SET BUS 'Ore in' FILTER TAG c:ores, c:logs` | Moves the items that carry these tags. |
| `SET BUS 'Ore in' WHEN STOCK iron_ore < 512` | Waits while the network holds 512 or more iron ore. |

Tags save you from listing every ore by name. The c: prefix marks the tags that many mods share.

> [!DEFINE] Tag
> A group of items that share a label, such as c:ores for ores.

{{table}} shows what the Import Bus of each era can set.

Table: What each era of Import Bus can set

| Era | Filter | Tags | Conditions |
| --- | --- | --- | --- |
| Vintage | No | No | No |
| Legacy | Yes | No | No |
| Transition | Yes | No | No |
| Standard | Yes | No | Yes |
| Advanced | Yes | Yes | Yes |
| Exa | Yes | Yes | Yes |

A filter holds 5 items, and a bus holds 4 tags. Conditions are the WHEN lines: they keep a bus waiting until the network meets them ([](jsc:bus_conditions)).

A filter decides what a bus moves, not where the items go. The network decides which server keeps them. To move a kind of item onto a server you choose, use MOVE ([](jsc:insert_delete_move_drop)), or keep it apart in a table of items ([](jsc:databases_items)).

## If something goes wrong

> [!PROBLEM] The reply reads "the bus Ore in cannot be set so: its era or its kind has no such setting".
> The bus is a Vintage bus, which has no filter, or you asked for tags on a bus below Advanced. A filter of more than 5 items is refused as well: use a tag, or a second bus on the same chest.

> [!PROBLEM] The reply reads "no item, fluid or gas named steel_ingt".
> Check the spelling of the item's id, such as iron_ore.

> [!PROBLEM] The reply reads "no bus named Ore in on this network".
> Check the bus's name and its spelling. The bus must be on this network.

> [!PROBLEM] The bus moves nothing.
> Check that the bus is on (SET BUS 'Ore in' ON), that its filter names items the chest holds, and that its WHEN condition holds.

> [!PROBLEM] The bus takes everything in the chest.
> Its filter is empty. List the items you want, with FILTER ONLY.

> [!SEE] jsc:buses, jsc:bus_filters_and_tags, jsc:bus_conditions, jsc:set_bus
