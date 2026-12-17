---
section: disks_and_partitions
order: 35
icon: jsc:disk_vaultis_trench_20m
---
# RAID 1 arrays on Linux

A RAID 1 array keeps the same copy on two disks. When one fails, the array keeps running on the other; a new disk put in its place rebuilds the copy.

At a Linux prompt, you look after the arrays with mdadm:

- `mdadm --create /dev/md0 --level=1 --raid-devices=2 /dev/sda /dev/sdb` makes an array of the first two disks. It holds as much as the smaller of them.
- `mdadm --detail /dev/md0` shows how it stands: clean, degraded (running on one disk), rebuilding with how far it has got and the minutes left, or failed (no disk left).
- `mdadm --add /dev/md0 /dev/sdc` puts a disk in place of one gone; its copy rebuilds at 210 MB a second.
- `mdadm --stop /dev/md0` frees the disks, what they hold untouched.

GNOME Disks lists the arrays above the disks. An array's page shows its level, its size and its state, the rebuild with its bar while one runs, and each disk with how it stands; Stop array stops it.

> [!DEFINE] Degraded
> An array running on one disk, its other disk gone.

> [!SEE] jsc:disks_and_partitions
