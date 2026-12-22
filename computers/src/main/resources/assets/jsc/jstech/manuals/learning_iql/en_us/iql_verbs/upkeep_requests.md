---
section: iql_verbs
order: 380
---
# MIGRATE, SCRUB, RESTORE and EXPORT

You use these requests to look after the storage itself. Each one leaves a row in the Operations log.

{{table}} shows them.

Table: The upkeep requests

| Request | What it does | An example |
| --- | --- | --- |
| `MIGRATE` | Moves items to the disks of a tier: an item, the most asked for, or the least. | `MIGRATE HOT 50 TO TIER nvme` |
| `SCRUB` | Reads every disk and mends what a copy or parity can mend. | `SCRUB` |
| `RESTORE` | Puts a backup back, as the Backup Console does. | `RESTORE BACKUP 'nightly'` |
| `EXPORT` | Writes a table or a log to a file on the computer that asks. | `EXPORT TABLE production.prices TO 'C:\exports\prices.csv'` |

> [!DEFINE] tier
> The kind of disk: hdd, ssd or nvme.

MIGRATE takes an item (MIGRATE 64 iron_ingot TO TIER hdd), HOT and a number for the items most asked for in the last hour of the Operations log, or COLD and a number for the least. It moves them to the server of that tier with the most room, at the disks' speeds, with one SubOperation per server.

SCRUB reads the disks of every server at their speed, with one SubOperation per server. Corrupted items on a bay with RAID 1 or RAID 5, or on a ZFS mirror, come back whole. Those on a disk without a copy are left to the Defrag and counted. The network's event log says what it mended.

EXPORT LOG OPERATIONS and EXPORT LOG EVENTS write the logs. The Backup Service's own jobs make backups, and each leaves a BACKUP row.

## If something goes wrong

> [!PROBLEM] The tier is unknown.
> Use hdd, ssd or nvme.

> [!PROBLEM] The event log says a disk is past half corrupted.
> Replace that disk before it dies.

> [!SEE] jsc:maintenance_analyze_vacuum_reindex, jsc:operations_catalogue
