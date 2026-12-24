---
section: bus_windows
order: 129
icon: jsc:import_bus
---
# A bus's window

A bus's window is where you tell it what to move, and where you see what it has done. Right-click a placed bus to open it. The title in capitals at the top says which bus it is, such as IMPORT BUS or EXTERNAL STORAGE BUS. A lamp at the top right shows the state of its cable, and your own inventory is at the foot of the first tab.

Table: The tabs of the window

| Tab | What it shows |
| --- | --- |
| CONFIGURE | The name of the bus and its settings, row by row. |
| ACTIVITY | What the bus moved lately, and what held it back ([](jsc:bus_activity)). |
| SOFTWARE | The settings written as IQL and Sigma lines, and which program set what. |

## The lamp

The lamp is green when the bus's cable reaches a network. Hover it and it says LINKED. It is red when the cable reaches no network, and then it says OFFLINE. If the cable is too long, it also says how many cables the run has, how far that cable reaches, and that a router or a repeater on the way renews it.

## CONFIGURE

The NAME field comes first. Type a name, up to 32 characters, and the change reaches the server at once. Software finds the bus by this name, so give each bus one ([](jsc:programming_buses)).

Below the name, the rows show the settings your bus's era has. Vintage shows the fewest, and Advanced and Exa show the most ([](jsc:buses_by_era)). Each row has a label, its controls and sometimes a note. When the rows do not fit, scroll them with the mouse wheel. On an Import and an Export Bus, the last row, SPEED, only informs: it shows how many items a tick the bus moves there, and how many its cable carries.

{{table}} shows how you change a row.

Table: How you change a row

| Kind of row | How you change it |
| --- | --- |
| Filter cells | Pick an item up with the pointer from your inventory, and click a cell with it to list it. You keep the item. With nothing on the pointer, click the cell to clear it. |
| Option words, such as ONLY THESE or ON DEMAND | Click the option you want. |
| Numbers: KEEP, MAX and PRIORITY | Click the - or + buttons. Each click changes the number by 1. With Shift held, KEEP and MAX change by 16. |
| Conditions and tags | Click the + button to add one. Click a tag, or the x at the end of a condition's row, to take it off. |

What each setting does is on its own page: filters ([](jsc:bus_filters_and_tags)), KEEP, MAX, PRIORITY, MODE and POWER ([](jsc:bus_keep_max_and_priority)), and conditions ([](jsc:bus_conditions)). There is no button to save: each change counts at once.

## SOFTWARE

The SOFTWARE tab writes the bus's settings as IQL statements and as Sigma calls, so you see what to type to set a bus the same way from a program. It is only for reading, and you need none of it to use a bus. ADDRESS shows the bus's name as an address, such as bus://Ore in. The section SET BY PROGRAMS lists who set which setting, with lines such as "IQL: the keep", or says that nothing is set by a program yet.

> [!DEFINE] Sigma
> A programming language of the mod. Its calls set buses the same way IQL statements do.

Hover a setting that a program set, and it says which program set it. Changing the setting in the window takes it back by hand.

## If something goes wrong

> [!PROBLEM] A program cannot find the bus.
> The bus has no name, or the program uses another one. Give the bus the name the program uses, in CONFIGURE. ADDRESS says "Give the bus a name in CONFIGURE so software can find it." when the name is missing.

> [!PROBLEM] The lamp says OFFLINE.
> The bus's cable is on no network. Join the cable to a network ([](jsc:first_network)). If it is joined already, hover the lamp: a run longer than its cable reaches carries nothing, and needs a router or a repeater on the way ([](jsc:data_cables)).

> [!PROBLEM] A setting is not the one you set.
> A program set it. Hover the setting to see which program, and change it by hand to take it back.

> [!SEE] jsc:bus_activity, jsc:programming_buses
