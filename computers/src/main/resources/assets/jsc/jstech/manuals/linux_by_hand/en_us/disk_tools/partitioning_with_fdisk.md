---
section: disk_tools
order: 305
---
# Dividing a disk (fdisk)

fdisk is the editor that writes a disk's partition table: the list of where each partition begins and ends. You open it on a whole disk, and it asks you what to do next. Only a computer with UEFI (Unified Extensible Firmware Interface) needs this step: on a BIOS, skip it, and go on with the whole disk ([](jsc:firmware_for_install)).

The editor works in memory. Nothing reaches the disk until you type w, so you can try things and throw them away. Leaving with q, or with [[Ctrl]]+[[C]], drops everything you typed since the editor opened.

> [!WARNING] Writing with w replaces the partition table you made before from this medium, and the partitions it held are gone.

{{table}} shows the commands of fdisk.

Table: The commands of fdisk

| Letter | What it does |
| --- | --- |
| `m` | Prints the menu of commands; help does the same. |
| `g` | Makes a new, empty GUID Partition Table (GPT), and removes the partitions shown. |
| `n` | Adds a partition, by a size or by three questions. |
| `t` | Changes the type of a partition. |
| `d` | Deletes a partition. |
| `p` | Prints the table: the disk, its label and its partitions. |
| `w` | Writes the table to the disk and leaves the editor. |
| `q` | Leaves the editor without writing anything. |

## The steps for a UEFI disk

Two partitions are enough: a small one that the firmware reads, and the rest of the disk for the system.

1. Type fdisk /dev/sda and press [[Enter]], with the name lsblk gave your disk.
2. Type g and press [[Enter]], to make a GPT.
3. Type n +512M and press [[Enter]], for the first partition.
4. Type t and press [[Enter]], then type 1 and press [[Enter]], to make it the EFI system partition.
5. Type n and press [[Enter]] four times, to make the second partition from the rest of the disk: once for the command, and once for each of its three questions.
6. Type p and press [[Enter]], and check that the first row ends in EFI System and the second in Linux filesystem.
7. Type w and press [[Enter]], to write the table and leave.

Then type lsblk. It worked when sda1 and sda2 are listed under sda. The next step is to give each one a file system ([](jsc:filesystems_and_mkfs)).

## Making a new table (g)

A new disk has no partition table, and fdisk says so when you open it. Type g to make a GPT, the modern kind that UEFI machines read. The old kind, which p prints as dos, is not one this editor can make.

The line that g prints shows the disk's GUID, a long identifier that stays the same for that disk. Once you have written the GPT, fdisk finds it again the next time you open it on that disk.

## Making a partition (n)

With a size on the line, n makes the partition at once. Type n +512M for 512 megabytes, or n +1G for a gigabyte. A plain number, such as "n 1024", also means megabytes. Sizes are whole numbers: for a gigabyte and a half, type n +1536M.

Typed alone, n asks three questions in turn. For the first two, press [[Enter]]: the editor picks the number and the starting sector for you, and takes no other. The third asks where the partition ends, and the question shows the range. On a 1G disk it reads:

"Last sector, +/-sectors or +/-size{K,M,G,T,P} (2048-2097118, default 2095103):"

Press [[Enter]] to take the rest of the disk, or type a size such as +512M. A sector is 512 bytes, and a megabyte is 2,048 sectors, so the question also takes a sector number.

When the partition is made, the editor says so: "Created a new partition 1 of type 'Linux filesystem' and of size 512 MiB." Every new partition starts as a Linux filesystem. You change it with t, when it is to be the EFI (Extensible Firmware Interface) system partition.

How big should the root be? The base system needs 1,464 MB of it on Arch Linux and 1,024 MB on Gentoo, so give it the rest of the disk.

## Choosing the type (t)

Table: The words that set a type

| Type | Words you can type |
| --- | --- |
| EFI System | `1, uefi, efi, ef` |
| Linux filesystem | `20, linux, 83` |

Type L to see the types the editor knows. It prints two rows, EFI System and Linux filesystem, and then asks again. With one partition on the disk, t selects it and asks for the type. With several, it asks which partition first, and Enter picks the last one. You can say both on one line: t 1 uefi sets the type of partition 1.

When the change works, the editor prints the old and new type, exactly as it writes them: "Changed type of partition 'Linux filesystem' to 'EFI System'."

## Printing, deleting and writing (p, d, w)

p prints the table as the editor sees it, before anything is written. It starts with the disk's size, and then one row for each partition. The rows show Device, Start, End, Sectors, Size and Type, in that order.

d deletes a partition, and the others keep their numbers, so a disk may go from partition 1 to partition 3. The next one you make takes the number that is free. The editor prints "Partition 2 has been deleted.", with the number of the one you chose.

w stores the table on the disk. The editor then says that the partition table has been altered, and that it is syncing the disks. After that the partitions show in lsblk, and mkfs can use them.

> [!DEFINE] GPT
> The modern kind of partition table, which UEFI machines read.

> [!DEFINE] GUID
> A globally unique identifier: a long code, which looks random, that a partition table or a partition is given so that it can be told apart from others.

> [!DEFINE] Sector
> The smallest piece of a disk that the table counts in: 512 bytes.

> [!DEFINE] EFI system partition
> A small partition that the firmware reads to find the boot loader. Only UEFI machines need one.

## The same in four lines (parted)

parted is another tool for the same work. It has no questions: you say all of it on one line, and it is done at once, with no w at the end. The disc of NixOS uses it, and the other discs have it too.

```text
parted /dev/sda -- mklabel gpt
parted /dev/sda -- mkpart ESP fat32 1MB 512MB
parted /dev/sda -- set 1 esp on
parted /dev/sda -- mkpart root ext4 512MB 100%
```

The first line makes a new GPT, and asks before it takes away what the disk held. The second makes the small partition and the third says that the firmware reads it. The last gives the rest of the disk to the system. Type parted /dev/sda -- print to see the table.

## On a disk that already holds something

The first p shows the partitions that are on the disk now, whoever made them. Nothing is lost while you look: only w changes the disk.

Two warnings are worth stopping for. "This disk is currently in use" means a file system of it is mounted, so unmount it first with umount. "The device contains", with the name of a table or a file system, means w is about to replace it, and what it held goes with it. If you did not expect to find anything there, type q and check the disk's name with lsblk.

## If something goes wrong

> [!PROBLEM] fdisk: bad usage
> You did not name a disk. Type fdisk /dev/sda, with the name lsblk gave your disk.

> [!PROBLEM] fdisk: cannot open /dev/sda2: No such file or directory
> fdisk opens a whole disk only, not a partition. Use the disk's name, such as sda.

> [!PROBLEM] Device does not contain a recognized partition table.
> This is information, not a refusal: the disk has no partitions yet. Type g to make a GPT, then n.

> [!PROBLEM] No partition is defined yet!
> t and d need a partition to act on. Make one with n first.

> [!PROBLEM] Value out of range.
> The size or number is too big or too small for this disk, or the size has a decimal. Use a smaller, whole size, or press [[Enter]] to take what is left.

> [!PROBLEM] No free sectors available.
> The disk is full, or an earlier partition took the rest of it, or there are 128 partitions. Delete the last partition with d. A partition that took the rest has to be deleted and made again with a size.

> [!PROBLEM] Failed to parse partition type 'swap'.
> Type 1 or uefi for an EFI system partition, 20 or linux for a Linux filesystem, or L to see the list.

> [!PROBLEM] x: unknown command
> The letter x is not a command of the editor. Type m to see the commands it has.

> [!PROBLEM] mkfs.fat: sda1 is not an EFI System partition.
> The partition's type was never set to EFI. Run fdisk /dev/sda, then type t 1 uefi, then type w.

> [!PROBLEM] You quit with q or [[Ctrl]]+[[C]], and your changes are gone.
> Both leave without writing. Only w keeps the changes, so type w before you leave.

> [!SEE] jsc:firmware, jsc:eras, jsc:arch_bootloader
