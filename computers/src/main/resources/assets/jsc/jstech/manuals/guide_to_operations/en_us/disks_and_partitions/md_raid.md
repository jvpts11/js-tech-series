---
section: disks_and_partitions
order: 35
icon: jsc:disk_vaultis_trench_20m
---
# RAID 1 arrays on Linux

A RAID 1 array keeps the same copy of your items on two disks. When one fails, the array keeps running on the other; a new disk put in its place rebuilds the copy.

You need a computer that runs Linux, with two disks in it. A server in a rack can do the same for its drives with a card instead, whatever its system ([](jsc:raid_arrays)).

> [!DEFINE] RAID 1
> Two disks that keep the same data, so that losing one loses nothing. RAID stands for redundant array of independent disks.

What it copies is items and nothing else. The system, the programs and the files of each disk stay on that disk alone, so a disk that dies takes its files with it. Keep files you need in a backup ([](jsc:backups)).

At a Linux prompt, you look after the arrays with mdadm:

- `mdadm --create /dev/md0 --level=1 --raid-devices=2 /dev/sda /dev/sdb` makes an array of the first two disks. It holds as much as the smaller of them, and the items both already hold have to fit there. A computer has at most four arrays.
- `mdadm --detail /dev/md0` shows how it stands: "clean", "clean, degraded" (running on one disk), "clean, degraded, recovering" (its copy rebuilding, with how far it has got and the minutes left), or "inactive" (no disk left).
- `mdadm --add /dev/md0 /dev/sdc` puts a disk in place of one gone; its copy rebuilds at 210 MB a second. The new disk has to be at least as big as the array.
- `mdadm --stop /dev/md0` frees the disks. The items the array held stay on one of them, and the other holds none.

GNOME Disks lists the arrays above the disks. An array's page shows its level, its size and its state, the rebuild with its bar while one runs, and each disk with how it stands; Stop array stops it.

> [!DEFINE] Degraded
> An array running on one disk, its other disk gone.

## Taking a disk out

When you pull a disk out of an array, the items stay with the array, on its other disk. The disk in your hand has its own files and none of those items, so nothing is there twice. Only while the other disk is still rebuilding does the one you pull keep the items, as the other has no whole copy yet.

Put back, it is a disk like any new one: `mdadm --add` makes it a member again, and its copy rebuilds.

## If something goes wrong

> [!PROBLEM] mdadm says that what the two disks hold does not fit on the smaller of them.
> Take items off them until it does, then type the command again.

> [!PROBLEM] mdadm says that a disk holds corrupted data.
> No copy is made of damaged items. Run the Defrag on that disk first ([](jsc:corruption_and_the_defrag)).

> [!PROBLEM] A disk of the array died, and its files are gone.
> An array copies items only. Restore the files from a backup, or install the system again on a new disk.

> [!SEE] jsc:disks_and_partitions, jsc:raid_arrays, jsc:backups
