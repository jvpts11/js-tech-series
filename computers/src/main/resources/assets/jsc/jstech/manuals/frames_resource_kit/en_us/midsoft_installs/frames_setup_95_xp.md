---
section: midsoft_installs
order: 198
icon: jsc:cd_rom
---
# Setting up Frames 95 and XP

Setup is the installer that puts Frames on a disk: it asks where the system goes and what to call the computer, then copies the files. Frames 95 and Frames XP each come on a CD of their own, so you need a CD Drive joined to the computer, or an internal one in its case ([](jsc:drives)), and a disk with room ([](jsc:frames_which_machine)).

Both start the same way. Put the CD in the drive, turn the computer on, and press [[F12]] while it tests itself. The Boot Menu opens: choose "Frames 95 installer" or "Frames XP installer" ([](jsc:boot_menu)). If the computer has no system yet, it goes to its firmware by itself, and you start the installer from there ([](jsc:setup_utility)).

You can close the monitor at any time with [[Esc]]. Setup stays where it was, and a copy that has begun goes on without you.

## Frames 95

1. Read the check on the first page, then press [[Enter]] to continue, or [[F3]] to leave.
2. Choose the disk for the system with [[Up]] and [[Down]], then press [[Enter]].
3. Type the computer's name, then press [[Enter]].
4. Wait while the files are copied, and leave the CD in.
5. When the page says "Setup is finished.", take the CD out and press [[Enter]] to restart into Frames.

Table: The pages of Frames 95

| Page | What it shows |
| --- | --- |
| Welcome | "Setup is checking this computer before it starts.", with the Generation, the Processor, the Memory, the disk and the Installation medium, each with its answer. |
| Disk | "Choose a Disk", with the disks of the machine, what each holds and what is free on it. |
| Name | "Computer Name": how the computer is called at the prompt and on the network. A name holds up to 256 letters. |
| Copy | "Copying Files". |
| Done | "Setup is finished." |

Setup proposes the first disk that has room for the system. On an empty disk it takes the whole of it. On a disk with something on it already, it uses the free space beside what is there and leaves the rest alone, and a line under the list says which of the two it is going to do.

If the disk you want has no room, the page says "No room here. Erase this disk, or choose another." To erase it, press [[E]]. Setup asks "Erase Disk 0?", with the number of your disk, and [[Y]] says yes. Nothing is erased yet: that happens as the copy starts, and choosing another disk before then takes it back.

## Frames XP

The setup of Frames XP starts on a blue text screen, and goes on in a window once the files are copied. It does not choose between whole disks: it lists every partition of every disk, and the free space between them ([](jsc:partitions)).

1. Choose where the system goes with [[Up]] and [[Down]]: a partition, or some unpartitioned space. On a new disk, that space is the only row. Press [[Enter]].
2. Choose how to format it, and press [[Enter]] again. If you are not sure, take the first row, the quick NTFS.
3. Wait for the first copy, and leave the CD in.
4. Type the computer's name when the window asks for it, then press [[Enter]].
5. Wait for the rest of the copy.
6. When the page says "Setup is finished.", take the CD out and press [[Enter]] to restart into Frames.

{{table}} shows the keys of the two text pages:

Table: The keys of the Frames XP setup

| Key | What it does |
| --- | --- |
| `UP, DOWN` | Choose a row of the list. |
| `ENTER` | Goes on with the chosen row. |
| `C` | On unpartitioned space: makes a partition there, of the size you give it. |
| `D` | On a partition: asks whether to delete it, on a page of its own. Press L there to delete it. Every file and item on it is lost. |
| `ESC` | Goes back to the list from any of the other pages. |
| `F3` | Leaves the setup, as long as the copy has not begun. |

These are its pages, in order:

Table: The pages of Frames XP

| Page | What it shows |
| --- | --- |
| Partitions | "The following list shows the existing partitions and unpartitioned space on this computer." A grey band marks the chosen row. |
| Create | "You asked Setup to create a new partition", with the size in MB, which starts at the largest there is room for. Type another and press ENTER. |
| Delete | "You asked Setup to delete the partition", and the partition's name and size. Only L deletes it: ENTER does nothing here. |
| Format | The file systems you can format the partition with: NTFS or FAT, each quick or not. On a partition that Frames can use as it is, there is a last row, "Leave the current file system intact (no changes)". |
| Copy | "Please wait while Setup copies files to the disk." |
| Name | "Computer Name", in the window. |
| Install | The steps Installing Frames and Finalizing installation. |
| Done | "Setup is finished.", and the key ENTER restarts the computer. |

```drawing jsc:installer 97 Frames XP's setup asks for the disk.
{"system":"jsc:frames_xp","page":"disk"}
```

NTFS is the file system to take. FAT is the older one: above 2 GB it is FAT32, which keeps no file over 4 GB. There is no key to erase a whole disk here. Delete its partitions one by one with [[D]] and [[L]], and they become free space.

You need [[C]] only to split a disk, such as one partition for Frames and another for your items. With the space left whole, [[Enter]] on it makes the partition by itself.

Frames Server 2003 has the same blue pages ([](jsc:frames_servers)). After them it goes on in a dress of its own: the five steps of the setup stand at the left with the seconds it still takes, and the right tells what a server can do.

> [!DEFINE] Setup
> The installer program that copies a system onto a disk.

## If something goes wrong

> [!PROBLEM] Frames 95 says: "No disk in this machine has room for it."
> Erase a disk you no longer need, or add a bigger disk ([](jsc:disks)).

> [!PROBLEM] Frames 95 says: "No room here. Erase this disk, or choose another."
> Choose another disk from the list, or press [[E]] to erase this one if you do not need what is on it.

> [!PROBLEM] Frames XP says: "There is not room for Frames XP here."
> Choose a bigger partition or free space, or delete a partition you no longer need with [[D]] and [[L]].

> [!PROBLEM] Frames XP says: "The disk's partition table has no room for another partition."
> A disk of this era holds four partitions at most. Delete one, or install on a partition that is already there.

> [!PROBLEM] The firmware does not offer the installer, and says: "No installation medium is in a drive linked to this machine."
> Put the CD in a CD Drive that is joined to the computer, and close its tray ([](jsc:peripheral_cables)).

> [!PROBLEM] The copy stops and says: "The medium was taken out before the system was written."
> Put the CD back in the drive and start the setup again. Leave the CD in until the copy is done.

> [!SEE] jsc:frames_setup_7_10_11, jsc:frames_95, jsc:frames_xp, jsc:installing
