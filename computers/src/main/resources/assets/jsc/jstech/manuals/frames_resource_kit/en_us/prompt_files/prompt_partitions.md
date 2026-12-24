---
section: prompt_files
order: 238
---
# Partitions: FDISK and diskpart

A disk can hold several partitions, each a drive of its own ([](jsc:partitions)). That is how one disk holds two systems, or keeps your files apart from the system. MC-DOS divides a disk with FDISK, and Frames with diskpart; on Frames XP and later, Disk Management does the same in a window. All three come with the system.

You need them only to change a disk yourself: an installer makes the partitions its system needs ([](jsc:installing)).

> [!DEFINE] Disk Management
> The window of Frames XP to 12 that makes, formats, resizes and deletes the volumes of each disk.

> [!WARNING] Deleting or formatting a partition erases what is on it, files and items, and there is no undo. Look at the list before you choose.

## FDISK, on MC-DOS

FDISK opens a menu, and you type the number of what you want. An empty choice leaves it.

Table: The menu of FDISK

| Choice | What it does |
| --- | --- |
| `1` | Makes a DOS partition in the free space, of the size you type in megabytes, 2,048 at most. |
| `2` | Sets the active partition, the one the machine starts from. |
| `3` | Deletes a partition. |
| `4` | Shows the partitions, with an A beside the active one. |
| `5` | Goes on to the next disk, when the computer has more than one. |

```command
id: jsc:command/mc_dos/fdisk
```

## diskpart, on Frames

diskpart takes its commands at its own prompt, DISKPART>. It works on what you selected, so you always say which disk first. This makes a new partition on a second disk, ready to use:

1. Type diskpart and press [[Enter]].
2. Type list disk. It shows the disks of the computer, by number from 0.
3. Type `select disk` and the number of your disk. The second disk is the one listed as "Disk 1".
4. Type create partition primary. It takes the largest free space; add size=4096 to take only that many megabytes.
5. Type format fs=ntfs quick.
6. Type exit.

```session
{"lines": [{"prompt": "DISKPART> ", "text": "select disk 1", "typed": true}, {"text": "Disk 1 is now the selected disk."}, {"prompt": "DISKPART> ", "text": "create partition primary", "typed": true}, {"text": "DiskPart succeeded in creating the specified partition."}], "look": "jsc:guide/terminal/dos", "title": "Frames"}
```

{{table}} shows the rest of its commands. help lists them all.

Table: The commands of diskpart

| Command | What it does |
| --- | --- |
| `list volume` | Shows every volume of every disk. |
| `select volume 0` | Picks one of them, and its disk with it. |
| `list partition` | Shows the partitions of the selected disk. |
| `select partition 1` | Picks one of them. |
| `detail disk, detail volume` | Shows more of what is selected: its type, its capacity and its free space. |
| `format fs=fat32 label=DATA` | Formats the selected partition: ntfs, fat, fat32 or exfat, with a name if you give one. |
| `extend` | Grows it into the free space after it, or by size=N megabytes. |
| `shrink desired=N` | Shrinks it by that many megabytes. |
| `active` | Makes it the one the machine starts from, on an MBR disk. |
| `delete partition` | Deletes it. |
| `convert gpt, convert mbr` | Changes the partition table of an empty disk. |

```command
id: jsc:command/frames/diskpart
```

## If something goes wrong

> [!PROBLEM] diskpart says: "There is no disk selected. Select a disk and try again."
> Type select disk and the number list disk shows, first. For a partition it is the same, with select partition.

> [!PROBLEM] diskpart says: "Virtual Disk Service error:", then "It is in use by the running system."
> No tool deletes or formats the partition the system runs from. Choose another one, or change it from another system.

> [!PROBLEM] The tool says: "There is not enough free space there."
> The partitions already fill the disk. Shrink or delete one of them first.

> [!PROBLEM] The tool says: "This disk's partition table has no room for another partition."
> An MBR disk holds four. Delete one, or convert the disk to GPT while it is empty.

> [!SEE] jsc:partitions, jsc:format_a_drive, jsc:disk_tools_of_each_system
