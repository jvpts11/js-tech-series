---
section: storage
order: 123
icon: jsc:vaultis_array_pcie3
---
# When storage goes wrong

Storage goes wrong in a few known ways, and the game says which. An [Operation](jsc:what_operations_are) that does not finish its whole job shows its status in the Network Manager ([](jsc:network_manager)): "partial" when some of the job was done, "failed" when none was, and "locked" when it gave up waiting.

Each Operation reserves the items it will take, and another Operation that needs the same items waits for it. In the messages below, <item> stands for the name of the item.

## Operations on the network

Table: Messages of an Operation

| Message | What it means, and the fix |
| --- | --- |
| "the network had no room left for the <item>" | Not all of the items fit. Add disks or servers to the network. |
| "there was no room left for the <item> where it was going" | The place you sent the items to is full: your inventory, a computer's local storage or a chest. Make room there. |
| "the network has no storage online for the <item>: its servers are dark or gone" | No server with disks is on the network. Give the rack energy, switch the server's bay on and check its cable ([](jsc:storage_servers)). |
| "the network was not holding enough <item>" | The network had less of the item than you asked for. Stock more of it, or ask for less. |
| "another Operation was holding the <item> it needed" | Another Operation reserved the items this one needs. Wait for it, or cancel it ([](jsc:cancelling_and_the_log)). |
| "took the <number> <item> that were free; other Operations held the rest" | Part of the items was reserved. Ask again for the rest once the other Operations are done. |

## Buses and inventories

Table: Messages at a bus and an inventory

| Message | What it means, and the fix |
| --- | --- |
| "the chest is full" | The inventory has no free room. Take items out of it. |
| "on no network" | The bus's cable is not on a network. Join it to one ([](jsc:data_cables)). |
| "no inventory before it" | The bus faces nothing. Put it on a data cable beside an inventory. |
| ON DEMAND, with "Moves only while its cable has a redstone signal" | The bus moves only when its cable has a signal. Give the cable a redstone signal, or change the bus's mode. |

## Disks and racks

Table: Messages about disks and RAID

| Message | What it means, and the fix |
| --- | --- |
| "needs <number> drives" | The server has fewer disks than that RAID mode needs, so its Setup refuses the mode. Add disks, then set the mode again ([](jsc:raid_arrays)). |
| "<mode> DEGRADED" | The array lost disks but still serves its items. Put a replacement disk in the bay ([](jsc:raid_arrays)). |
| "<mode> FAILED" | More disks are gone than the mode can lose, so the array gives no room. Put the missing disks back. |
| "REBUILD <number>%" | A replacement disk is joining the array. The array goes on serving its items meanwhile, a quarter slower. |
| "Blocked - the chassis does not cable this slot" | That slot cannot hold a disk. Use another slot. |

> [!WARNING] Pulling any disk out of a RAID 0 array erases the data on every disk of the array. RAID 0 keeps no second copy.

Pulling a disk out of a RAID 1 or RAID 5 array keeps its items on the other disks, as far as they have room for them. The array keeps working while it waits for a replacement, and it rebuilds when the replacement goes into the bay ([](jsc:raid_arrays)).

## Room on a disk

A disk's tooltip says how much it can hold, as "Holds" and a count of items, or of millibuckets of fluid. Once it holds something, a line that starts with "Used" says how much of it is used, and across how many kinds of thing. How many items a disk holds depends on its era as well as its size ([](jsc:items_as_data)). The STORAGE gauge of the Network program shows the room in use on the whole network ([](jsc:network_interactor)).

## If something goes wrong

> [!PROBLEM] An Operation says "the network had no room left for the <item>".
> Add disks or servers. A bigger disk holds more items. A newer era's disk holds more megabytes.

> [!PROBLEM] Items you stored no longer show on the network.
> The items of a disk show only while its server is on the network, so check first that the rack has energy, that the server's bay is on and that its cable is whole. If only some of them are gone, a disk may be corrupted: This PC and the Storage Insights show how much, and the Defrag brings back what it can ([](jsc:corruption_and_the_defrag)).

> [!PROBLEM] A bus moves nothing.
> Its filter lets nothing through, its mode is ON DEMAND with no redstone signal on its cable, or it is on no network. Check each of these.

> [!PROBLEM] A file does not fit, and the computer says "Not enough free space".
> Delete files you do not need, or use a bigger disk.

> [!PROBLEM] Installing a system says "The target disk has no room for <system> (<number> MB needed)."
> Use a bigger disk. The number is the room in megabytes (MB) that the system needs.

> [!SEE] jsc:local_storage, jsc:external_storage_bus, jsc:raid_arrays, jsc:disks
