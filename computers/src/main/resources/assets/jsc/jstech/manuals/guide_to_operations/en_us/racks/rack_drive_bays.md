---
section: racks
order: 56
---
# Drive bays and hot-swap

The disks that hold your items sit in the drive bays at the front of a rack. A drive bay holds one disk, and you can pull the disk out and put it back while the machine is on, which is called hot-swap.

> [!DEFINE] Hot-swap
> Taking a part out of a machine, or putting one in, while the machine stays on.

You fill the bays on the rack screen ([](jsc:server_racks)). The front slots of a machine's rows are its bays, open as far as its chassis cables them ([](jsc:server_types)). Put a disk in one, or take one out, while the machine runs. The room it gives counts for the network at once, as long as the server is on and the rack is on the network.

A drive bay takes only a disk of the rack's era or an older one, as a computer's disk slots do ([](jsc:disks)). Hold the pointer over an empty bay and it tells you what it is: "Drive bay - hotswap a disk here", or "Array member slot" and the array's mode when the server's drives form an array.

## A server's drives go with it

When you pull a server out of a rack, the drives in its own bays go inside its item, with all they hold, and its tooltip says how many. Mount it again, in any rack or in an immersion tank ([](jsc:immersion_tank)), and they go back into its bays. A rack that is broken drops its servers with their drives inside.

You can also put a server's drives in, or take them out, with the server in your hand. Its assembly screen ([](jsc:assembly_screen)) shows its drive bays at its front, before its wall of fans: five to a strip, two strips for a 2U server. The DRIVES readout counts the drives in them.

A Drive Shelf's drives belong to the shelf, not to the server above it, and stay in the rack ([](jsc:rack_equipment)).

## Pulling a drive

Drives can join into one volume, called RAID. Depending on the mode, a RAID array keeps working when a drive is lost ([](jsc:raid_arrays)).

> [!DEFINE] RAID
> A way of joining several drives into one volume, with or without a copy of the data.

What happens when you pull a drive depends on the bay it is in ({{table}}).

Table: Pulling a drive

| Bay | What happens |
| --- | --- |
| An independent drive | It leaves with the items on it. |
| A RAID 0 array | The whole array loses its items. |
| A RAID 1 or RAID 5 array | The array keeps working while a replacement drive rebuilds it. |

In a RAID 1 or RAID 5 array, a pulled drive's contents move to the drives that stay, as far as those drives have room for them. So the drive comes out empty, or with only what found no room.

After you pull an independent drive or one of a RAID 0 array, the network's index still lists what was on it, and doubts that server until it is read again. A server that runs the Integrity Monitor service sees to it by itself ([](jsc:network_services)).

To rebuild a RAID 1 or RAID 5 array, put another disk in the empty bay. The rebuild starts by itself, and takes 20 ticks for each 1,000 items of array capacity. It never takes less than 40 ticks, which is 2 seconds, or more than 3 minutes. While it runs, the rack shows REBUILD and a percentage, and the array moves items a quarter slower. An array short of a drive is marked DEGRADED, and one that lost more drives than its mode allows is marked FAILED.

## If something goes wrong

> [!PROBLEM] The bay refuses the item.
> A drive bay takes only a disk of the rack's era or an older one. Hold the item over the bay to read which rule keeps it out.

> [!PROBLEM] The array lost everything.
> A RAID 0 array keeps no copy, so it loses everything when a drive is lost. Use RAID 1 or RAID 5 for a copy ([](jsc:raid_arrays)).

> [!PROBLEM] The array stays DEGRADED with a new disk in.
> It still has fewer drives than it was made with. Fill every bay that held one of its drives.

> [!SEE] jsc:server_types, jsc:raid_arrays, jsc:disks
