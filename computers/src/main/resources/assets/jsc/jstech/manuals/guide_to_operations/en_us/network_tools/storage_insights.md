---
section: network_tools
order: 88
icon: jsc:cd_rom
---
# Storage Insights

Storage Insights shows where the network's storage went. It is a dashboard of the network's contents: the totals, the biggest types of item, the types that are running low, and how much each server holds. You open it when you want to know what the network is short of.

It is a program of Vaultis's, the disk maker, and not on a new desktop. Find its DVD in the abandoned buildings of the Standard era ([](jsc:abandoned_buildings)), buy it from a Programmer ([](jsc:computer_villagers)), or install it from the Mirror of the network, where it is called insights ([](jsc:programs)). It goes on any computer of the network with Frames XP or later, or with another system's desktop.

{{table}} shows the tiles of Storage Insights:

Table: Tiles of Storage Insights

| Tile | What it counts |
| --- | --- |
| TYPES | The number of item types the network holds. |
| TOTAL | The total of the network's contents. |
| LOW | The number of item types running low. |

Under the tiles, the window has these sections:

Table: Sections of Storage Insights

| Section | What it shows |
| --- | --- |
| TOP ITEMS | The 16 biggest types, as a bar chart. |
| LOW STOCK | The types under the threshold, up to 24 of them, or all stocked when none are. |
| BY SERVER | How much each server holds, its bar measured against the server that holds the most. |

> [!DEFINE] Threshold
> The count under which an item type is listed as running low. It starts at 64 items.

The - and + buttons beside Threshold move the count by 16 items, from 1 to 4,096 items. The small mark at the start of a row of TOP ITEMS pins that type: pinned types stand first in the list until you close the window. The search field, which says search item..., looks among the types TOP ITEMS lists.

Click a type to see its detail view. The detail view has a Back button, the total of the type, the places it is STORED IN, what it is USED TO MAKE, and the [buses](jsc:buses) that filter it. A type no bus filters is marked as not on any bus filter. Click something it makes to see that one's detail.

When corruption hurt a server, the end of its bar turns red, and a line under the list says how much of it is corrupted and waiting for the Defrag, or that a disk has failed ([](jsc:storage_trouble)). The dashboard asks the network again on its own, every so often, so the numbers keep up with the network.

## If something goes wrong

> [!PROBLEM] The list says no match.
> No type the network holds fits the search. Try a shorter word, or look the item up in the Network window ([](jsc:network_interactor)).

> [!PROBLEM] The dashboard shows no numbers.
> The network holds no items yet, or this computer is on no network. Put items on the network, and the numbers will follow.

> [!SEE] jsc:buses, jsc:items_as_data, jsc:storage
