---
section: iql_verbs
order: 380
---
# MIGRATE, SCRUB, RESTORE and EXPORT

You use these requests to look after the storage itself: to keep what you use most on fast disks, to mend corrupted items, to bring a backup back and to write a list to a file. Each one leaves a row in the Operations log.

{{table}} shows them.

Table: The upkeep requests

| Request | What it does | An example |
| --- | --- | --- |
| `MIGRATE` | Moves items to the disks of a tier: an item, the most asked for, or the least. | `MIGRATE HOT 50 TO TIER nvme` |
| `SCRUB` | Reads every disk and mends what a copy or parity can mend. | `SCRUB` |
| `BACKUP` | Runs one of the Backup Service's jobs now, by its name. | `BACKUP 'nightly'` |
| `RESTORE` | Puts a backup back, as the Backup Console does. | `RESTORE BACKUP 'nightly'` |
| `EXPORT` | Writes a table or a log to a file on the computer that asks. | `EXPORT TABLE production.prices TO 'C:\exports\prices.csv'` |

> [!DEFINE] tier
> The kind of disk: hdd, ssd or nvme.

## Moving items between kinds of disk

MIGRATE takes an item, as in MIGRATE 64 iron_ingot TO TIER hdd. It also takes HOT and a number, for the kinds of item most asked for in the last hour of the Operations log, or COLD and a number, for the least. It moves them to the server of that tier with the most room, at the disks' speeds, with one SubOperation for each kind of item. The reply says how many kinds are on their way.

An NVMe disk hands items over many times faster than a hard disk, so HOT to nvme makes your everyday requests quicker ([](jsc:databases_weight)). End a big MIGRATE with PRIORITY LOW, and it lets the rest of your work go first.

## Mending the disks

SCRUB reads the disks of every server at their speed, with one SubOperation per server. Corrupted items on a bay with RAID 1 or RAID 5, or on a ZFS mirror, come back whole. Those on a disk without a copy are left to the Defrag and counted. The network's event log says what it mended.

## Backups and files

RESTORE takes the name of a backup job, for its newest backup, or the id of one backup as the console shows it. The Backup Service makes the backups ([](jsc:backups)), and each leaves a BACKUP row.

EXPORT LOG OPERATIONS TO and a file writes the Operations log, and EXPORT LOG EVENTS TO the event log. A table or a log is written as text, one row a line with commas between the columns, and at most 4,096 rows. Write the path as the computer's own system does, in quotes.

## If something goes wrong

> [!PROBLEM] <word> is no kind of disk: hdd, ssd or nvme
> Write one of the three after TIER.

> [!PROBLEM] no server of this network has <tier> disks with room
> Put a disk of that kind in a server ([](jsc:storage_servers)), or free some room on the ones you have.

> [!PROBLEM] this network holds no backup of a job called <name>, nor one with that id
> Check the name in the Backup Console, under Restore.

> [!PROBLEM] could not write <file> on this computer
> Check the path, and that the disk has room.

> [!PROBLEM] The event log says a disk is past half corrupted.
> Replace that disk before it dies.

> [!SEE] jsc:maintenance_analyze_vacuum_reindex, jsc:operations_catalogue
