---
section: midsoft_installs
order: 197
icon: jsc:personal_computer
---
# Which Frames goes on which machine

Frames is Midsoft's system with a desktop, and it comes in six editions, one after another through the eras of hardware ([](jsc:eras)). This page helps you choose the one for your computer. An edition runs on the era it was made for and on every newer one, but never on an older machine.

So choose the edition by the machine you have. The editions also have a rank, from 1 for Frames 95 to 6 for Frames 12. Programs use the rank when they ask for a Frames edition, such as XP or newer. The installer does not use it.

Each edition comes on its own install medium, and a drive joined to the computer reads it: a CD goes in a CD Drive, a DVD in a DVD Drive, and a USB stick in a Dock Station or in a USB port on the front of the case ([](jsc:drives), [](jsc:case_front)).

Table: The editions and their machines

| Edition | Machine era | Install medium |
| --- | --- | --- |
| Frames 95 | Legacy | CD |
| Frames XP | Legacy | CD |
| Frames 7 | Transition | DVD |
| Frames 10 | Standard | USB stick |
| Frames 11 | Advanced | USB stick |
| Frames 12 | Exa | USB stick |

You find these media in the chests of the abandoned buildings ([](jsc:abandoned_buildings)), or buy them from a Programmer, a villager who sells systems and programs ([](jsc:computer_villagers)).

Midsoft also made three editions for computers with an Itanic processor, and for those alone: Frames XP 64-Bit Edition, Frames Server 2003 and Frames Server 2008 ([](jsc:frames_servers)).

## What each one takes

Own RAM is the memory the running system keeps for itself before any program opens. Footprint is the space the system takes on its disk. {{table}} gives both for each edition, and the page on memory says what happens when a machine has little of it ([](jsc:frames_memory)).

```table
{"caption": "Own RAM and footprint of each edition", "heads": ["Edition", "Own RAM (MB)", "Footprint (MB)"], "rows": [[{"words": "Frames 95"}, {"amount": 32, "unit": "MB"}, {"amount": 48, "unit": "MB"}], [{"words": "Frames XP"}, {"amount": 128, "unit": "MB"}, {"amount": 1536, "unit": "MB"}], [{"words": "Frames 7"}, {"amount": 1024, "unit": "MB"}, {"amount": 16384, "unit": "MB"}], [{"words": "Frames 10"}, {"amount": 3072, "unit": "MB"}, {"amount": 16384, "unit": "MB"}], [{"words": "Frames 11"}, {"amount": 8192, "unit": "MB"}, {"amount": 20480, "unit": "MB"}], [{"words": "Frames 12"}, {"amount": 16384, "unit": "MB"}, {"amount": 32768, "unit": "MB"}]]}
```

A disk measures its room in items, and an item takes 1 MB on a Vintage disk, 16 MB on a Legacy disk and 256 MB on a disk of the Transition era or newer. So the same system takes fewer items on a newer disk. The footprint counts whole items, rounded up ([](jsc:disks)).

{{table}} shows the items each edition takes on a disk.

Table: Items each edition takes on a disk

| Edition | On a Legacy disk | On a disk of the Transition or newer |
| --- | --- | --- |
| Frames 95 | 3 items | 1 item |
| Frames XP | 96 items | 6 items |
| Frames 7 | 1,024 items | 64 items |
| Frames 10 | 1,024 items | 64 items |
| Frames 11 | 1,280 items | 80 items |
| Frames 12 | 2,048 items | 128 items |

Take the smallest Legacy disk, the Vaultis Link IDE-HDD 4G. It holds 4,096 MB: room for Frames XP, which needs 1,536 MB, but not for Frames 7, which needs 16,384 MB.

Leave room beyond the footprint, too. When Frames starts, it makes a page file on the same disk, as big as the computer's memory or half as big again ([](jsc:swap)), and your programs and items share what is left.

The memory comes from the memory modules in the computer. The smallest module of the Legacy era, the Stratix Layer SDRAM-128, holds 128 MB, exactly what Frames XP keeps for itself. The system starts with one of them, but slowly and with nothing to spare, so give it two at least ([](jsc:memory)).

## The firmware

The era of the computer also sets its firmware, the program that starts the machine. A Legacy or Transition computer has the blue BIOS, and one of the Standard or newer has the UEFI, whichever edition you install ([](jsc:firmware)).

> [!DEFINE] Edition
> One version of Frames, with its own installer and its own desktop.

> [!DEFINE] Install medium
> The disc or stick a system is installed from, such as a CD or a USB stick.

> [!DEFINE] Firmware
> The program on the motherboard that starts the computer and tests its hardware before it hands over to a system.

> [!DEFINE] Own RAM
> The memory the running system keeps for itself before any program opens, in megabytes.

> [!DEFINE] Footprint
> The space a system takes on its disk, in megabytes. The disk counts it in items.

## If something goes wrong

> [!PROBLEM] The screen says: "Frames 10 needs Standard era hardware or newer; this machine is Legacy era."
> Choose the edition for this machine's era, or use a newer machine ([](jsc:eras)).

> [!PROBLEM] The screen says: "Frames Server 2003 is built for IA-64 processors; this machine's processor is x86."
> IA-64 is the Itanic's language, and this computer has another processor. Use one of the six editions of the first table instead. An Itanic says the same of those six, and takes only its own three ([](jsc:frames_servers)).

> [!PROBLEM] The screen says: "No disk is installed to put Frames 7 on."
> Install a disk in the machine first, then start the installer again ([](jsc:disks)).

> [!PROBLEM] The screen says: "The target disk has no room for", then the system's name and, in brackets, the megabytes it needs.
> Choose a bigger disk, or another disk with room ([](jsc:disks)).

> [!SEE] jsc:frames_setup_95_xp, jsc:frames_setup_7_10_11, jsc:eras
