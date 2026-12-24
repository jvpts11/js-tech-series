---
section: racks
order: 57
icon: jsc:vaultis_array_pcie3
covers_family: jsc:raid_arrays
---
# RAID modes

RAID joins the drives of a server into one array, so that the network sees one big disk in place of several. It buys you speed, or it buys you safety: with the right mode, a drive can die or be pulled out, and the items stay.

A server needs a RAID controller for it: an expansion card, the Vaultis Array of each era, in one of the server's expansion slots. Until you set a mode, the drives stay separate. You set the mode in the server's firmware, on the storage page of the Setup ([](jsc:firmware)). The card keeps the mode, so it goes with the card.

{{table}} shows the storage cards. The read cache, the Vaultis Cache of each era, is the other kind: it needs no mode, and cuts the time each read from the server's drives takes, by more in each newer era. A server can hold one of each.

```table
source: jsc:storage_cards
caption: Storage cards
heads: Card | What it is | Slot | Era | Read latency cut
```

## Choosing a mode

The card joins the drives in one of these modes:

Table: Array modes

| Mode | Drives needed | Survives a lost drive | Throughput |
| --- | --- | --- | --- |
| NONE | 1 | No | 100% |
| RAID 0 | 2 | No | 125% |
| RAID 1 | 2 | Yes, down to one drive | 100% |
| RAID 5 | 3 | Yes, one drive | 100% |

RAID 0 uses the space of all its drives and is the fastest, but losing any one of them loses everything, since it keeps no copy. RAID 1 keeps every item on every drive, so it gives the space of its smallest drive. RAID 5 gives the space of its drives but one, at the size of the smallest: three drives of 4,096 items make an array of 8,192 items. For the items you care about, RAID 5 is the usual choice.

The modes count the drives in the server's own bays and those of a Drive Shelf right under it ([](jsc:rack_equipment)).

## Setting it

1. Take the server out of the rack, and seat a Vaultis Array in one of its expansion slots in its Server Assembly ([](jsc:assembly_screen)). Mount it again, with its drives in its bays.
2. Open the Setup of the server: with a monitor showing the server ([](jsc:server_racks)), switch its bay on, and press [[DEL]] while it runs its self-test ([](jsc:setup_utility)).
3. Go to the page of the storage controller. The board calls it Storage Controller, Integrated Storage (RAID) or Storage, and [[Tab]] goes from page to page.
4. Press Up or Down to move to the mode you want. Each line says how many items the array would hold, and RAID 0 adds "+25% throughput", RAID 1 "survives to 1 drive" and RAID 5 "survives 1 loss". The mode in force has a star.
5. Press [[Enter]] to apply it. When the array already has a mode, the first press only asks, and the foot of the screen reads "Enter again changes the array and keeps what it holds." Press [[Enter]] again to change it.

You see that it worked when the star moves to the mode you chose, and the server's card on the rack screen names it under RAID.

> [!CAUTION] Choose the mode before you fill the drives. What they hold stays on them when you change the mode, but a mode with less room takes nothing new until enough has been taken out.

Outside a server, a storage card sits in its slot and does nothing. What happens to an array when you pull a drive is told with the bays ([](jsc:rack_drive_bays)). A Linux computer can also make a RAID 1 array with no card at all ([](jsc:md_raid)).

## If something goes wrong

> [!PROBLEM] The server's drives do not join.
> No mode is set, so the drives stay independent. Set a mode on the storage page.

> [!PROBLEM] The firmware says "No storage controller fitted."
> Seat a Vaultis Array card in one of this machine's expansion slots.

> [!PROBLEM] The firmware says the mode needs more drives, such as "needs 3 drives".
> Add drives to the server's bays, or choose a mode that needs fewer.

> [!PROBLEM] The rack says that the array is DEGRADED.
> A drive is missing. The array still works, but it may not survive losing another. Put a drive back in the empty bay, and it rebuilds ([](jsc:rack_drive_bays)).

> [!SEE] jsc:rack_drive_bays, jsc:setup_utility, jsc:md_raid
