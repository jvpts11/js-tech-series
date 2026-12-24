---
section: starting_a_computer
order: 5
icon: jsc:motherboard_atx_standard_lga1150
---
# The Setup

The Setup is the firmware's own settings screen. You go there to install a system, to choose which disk starts first, to format a disk, and to see what is in the machine and how warm it is. You open it with [[DEL]] while the self-test runs ([](jsc:turning_on)), and a computer with no system opens it by itself.

What it looks like depends on the era of the motherboard ([](jsc:firmware)), but it does the same things on all of them. The Vintage and Legacy boards open on a menu: move with the arrow keys and press [[Enter]] on a line to open it. [[Escape]] brings you back to the menu, and leaves the Setup from there. The Transition board has tabs along the top. The Standard and Advanced boards open in EZ Mode, which shows the whole machine on one panel, and [[F7]] changes to their Advanced Mode. The Exa board opens on what you can start. On every one of them [[Tab]] goes to the next page, and everything on the screen can be clicked too.

```drawing jsc:firmware 97 The menu of a Legacy board's Setup.
{"look":"legacy"}
```

{{table}} shows what you can do in the Setup, and what each board calls it.

Table: What the Setup does

| What it does | Where it is |
| --- | --- |
| Start from a disk or a drive | Boot Sequence, Boot Devices, the Boot tab, or the cards of the EZ Mode and of the Exa's Start page. |
| Choose which disk starts first | The same place. |
| Install a system | Install a System, or Install, on every board. |
| Format a disk | Format a Disk, or Format, on every board. |
| Start an installer from the network | Boot From the Network, Network (PXE) or HTTP Boot, from the Legacy on ([](jsc:network_boot)). |
| Read the parts of the machine | Standard CMOS Setup, Standard CMOS Features, Main, Hardware or Machine. |
| Read how warm it is | Hardware Monitor, PC Health Status or Monitor. |
| Set the array of a server's drives | Storage Controller, Integrated Storage or Storage. |
| Set the processor's clock | Frequency Setup, Frequency / Voltage Control, Ai Tweaker, OC Explorer or Tune ([](jsc:overclocking)). |

## The keys

{{table}} shows the keys. They work on the page that lists the disks and drives, whichever board you are on.

Table: The keys in the Setup

| Key | What it does |
| --- | --- |
| `Arrows` | Move the selection. |
| `Enter` | Starts the selected disk or drive. Starting an installer installs its system. |
| `+` | Puts the selected disk first in the order, and keeps it there. |
| `I` | Installs a system from an installer in one of the drives. |
| `F` | Formats the selected disk. The first press only arms it, and the second press formats. |
| `1 to 9` | Picks that disk or drive. From a menu, it opens the page too. |
| `F10` | Saves what you changed and leaves. |
| `Escape` | Goes back, or leaves the Setup. |

On the boards with pictures you can also drag a disk to the front of the row to put it first.

```drawing jsc:firmware 97 An Advanced board's EZ Mode. Its first disk starts first.
{"look":"advanced"}
```

> [!WARNING] Formatting a disk erases everything on it, the items the network keeps there too, and the data cannot be brought back.

## The storage page

This page matters only on a server with a storage controller. It lists four modes for the array of its drives ([](jsc:raid_arrays)), and the one in force has a star. [[Enter]] applies the mode you are on, once the server has the drives it needs. On an array that already works it asks twice. Changing the mode keeps what is stored there. What changes is how much the array holds and how many dead drives it stands.

{{table}} shows the RAID modes.

Table: The RAID modes on the storage page

| Option | Drives it needs | Note on the screen |
| --- | --- | --- |
| `NONE (independent)` | 1 | None: each drive works on its own. |
| `RAID0` | 2 | \+25% throughput |
| `RAID1` | 2 | survives to 1 drive |
| `RAID5` | 3 | survives 1 loss |

## If something goes wrong

> [!PROBLEM] The storage page says "No storage controller fitted."
> This machine has no storage controller, so it has no RAID modes ([](jsc:raid_arrays)).

> [!PROBLEM] The storage page says "needs 3 drives", or another number.
> The server has too few drives for that mode. Put more in its bays, or choose another mode.

> [!PROBLEM] Install finds no system to install.
> Put an installation medium in a drive that is joined to the computer, and one the computer can run ([](jsc:installing)).

> [!PROBLEM] The screen says "Choose a disk and press F."
> Nothing is formatted until you choose a disk on the page that lists them. Pick it, then press F twice.

> [!SEE] jsc:firmware, jsc:boot_menu, jsc:installing, jsc:overclocking
