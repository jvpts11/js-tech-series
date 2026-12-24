---
section: hardware
order: 23
icon: jsc:disk_vaultis_trench_20m
---
# Corruption and the Defrag

Corruption is damage to what a disk holds: some of its items can no longer be read. The Defrag is the program that tries to bring them back, and every system has one.

Storage is never corrupted in normal play. Two things corrupt it:

- **A network conflict**, two Mainframes on one network ([](jsc:network_identity)), corrupts a tenth of what both networks store.
- **A thermal trip**, a computer that shuts down at 100 °C ([](jsc:cooling)), may corrupt its disks: each has one chance in four of losing sight of a twentieth of what it holds.

> [!DEFINE] Corrupted item
> An item a disk still holds but nobody can read: it leaves the network's index until the Defrag gives it back or loses it.

> [!DEFINE] Bad sectors
> The part of a disk that heavy corruption ruined: the disk holds that much less.

Corrupted items still take their room on the disk, and This PC and the Storage Insights show how much of each disk is corrupted, in red. Corruption can also hit a system's own files, and a system missing the file that starts it does not start. What a Personal Computer keeps to itself, and does not share with the network, is never touched.

{{table}} shows how hurt a disk gets:

Table: How hurt a disk gets

| Corrupted | What it does |
| --- | --- |
| Up to half | Only the items, waiting for the Defrag |
| Over half | Bad sectors take what goes over half: at 70%, the disk holds a fifth less |
| Over nine tenths | The disk dies, with all it held |

## Running the Defrag

Run it on the computer that has the disk, as soon as you can, and before the disk is hurt more: the less of an SSD or an NVMe drive is corrupted, the more comes back. Every system has its own Defrag, named and started this way:

Table: The Defrag on each system

| System | Program | How to start it |
| --- | --- | --- |
| MC-DOS and MC-NET | `DEFRAG` | Type defrag at the prompt, then press Enter |
| Frames 95, XP and 7 | Disk Defragmenter | Open it from the Start menu |
| Frames 10, 11 and 12 | Optimize Drives | Open it from the Start menu |
| Linux, the BSDs and the UNIXes | `fsck` | Type fsck -y and the disk's device, such as /dev/sdb1 on Linux |
| Quince's desktops | Disk Utility | Open it from the applications |

> [!DEFINE] Disk Defragmenter
> The Defrag of Frames 95, XP and 7; Frames 10 and later call it Optimize Drives.

When you run the Defrag, a pass tries every corrupted item once. What comes back is part of your disk again; what does not is lost. Every pass also mends a quarter of the bad sectors left. At its end it says what it recovered and what was lost. While a pass runs, the computer keeps working, but that disk answers the network twice as slowly.

{{table}} shows a pass on each kind of disk.

Table: A pass on each kind of disk

| Disk | Chance an item comes back | A pass takes |
| --- | --- | --- |
| Hard disk | 95% | 3 minutes |
| SSD | 70%, 10 less for every tenth corrupted; none from 70% | 1 minute |
| NVMe | 60%, 15 less for every tenth corrupted; none from 50% | 30 seconds |

Frames 7 and later run the Defrag on their own once every seven game days on a disk that needs it; its Configure schedule or Change settings button turns that on or off. A system that no longer starts is mended by taking its disk to a Dock Station on another computer and running the Defrag there, or by installing the system again.

## What a server may change

The server's settings decide what a failing network costs, in jscomputers-server.toml under [item_loss]: corruption turns all corruption off, network_conflict what a conflict costs, and network_split whether an Operation loses what it carried when the network splits under it, a cable pulled between the Mainframe and a server. All of them are on unless the server says otherwise.

## If something goes wrong

> [!PROBLEM] Items are missing from the network after two Mainframes met on it.
> The conflict corrupted them. Separate the Mainframes, then run the Defrag on each disk.

> [!PROBLEM] The Defrag gave nothing back on an NVMe disk.
> Half of it or more was corrupted, and NVMe gives nothing back from there. A hard disk would.

> [!PROBLEM] The Defrag says it is already running.
> A computer mends one disk at a time. Let the pass end, then start the next.

> [!PROBLEM] This PC says a disk has failed.
> Over nine tenths of it was corrupted, and it died with all it held. Replace it.

> [!SEE] jsc:disks, jsc:network_identity, jsc:cooling, jsc:storage_insights
