---
section: starting_a_computer
order: 4
icon: jsc:motherboard_atx_standard_lga1150
---
# Firmware: the BIOS and the UEFI

The firmware lives on the motherboard, not on any disk, so it is there before any system. It is the first program that runs when the computer starts: it checks the hardware ([](jsc:turning_on)), finds the disks and drives, and hands the computer to a system. If no system is found, it waits on the screen for you.

Its kind depends on the era of the motherboard. Older boards have a BIOS, and newer boards have a UEFI. Both are firmware, and each era has its own look:

Table: The firmware of each era

| Era | Firmware on the screen |
| --- | --- |
| Vintage | A text BIOS: a menu in capitals on the tube. |
| Legacy | A blue BIOS: yellow words on blue, a red bar on the chosen line. |
| Transition | A grey BIOS with tabs along the top. |
| Standard | A UEFI with pictures: an EZ Mode with the whole machine on one panel. |
| Advanced | A gamers' UEFI, black and red, with dials. |
| Exa | A UEFI in titanium and cyan that asks what to start. |

The machines of Sun, Pakard, IMB and Quince are the exception: their makers wrote their own firmware, and a Mainframe is one of them. See [](jsc:house_firmware).

A board can also come with no firmware on it, and its tooltip says so: every board assembled at a bench does, while the boards you find in abandoned buildings, buy from a villager or take from the creative tabs have theirs. A computer built on a blank board powers up and turns its fans, and nothing more: no self-test, no picture, and the monitor says the motherboard has no firmware. A Preinstaller writes the firmware of the board's era onto the board, or onto the computer it is in ([](jsc:computer_making_machines)).

You meet the firmware in three places: the self-test each time the computer starts ([](jsc:turning_on)), the Boot Menu, where you pick what to start this once ([](jsc:boot_menu)), and the Setup, where its settings are ([](jsc:setup_utility)).

The boot order is the list of disks in the order the firmware tries them. You change the order in the Setup, by putting a disk first ([](jsc:setup_utility)).

```drawing jsc:firmware 97 A Vintage board's text BIOS, on its menu.
{"look":"vintage"}
```

```drawing jsc:firmware 97 A Standard board's UEFI, in its EZ Mode.
{"look":"standard"}
```

```drawing jsc:firmware 97 An Exa board's UEFI, asking what to start.
{"look":"exa"}
```

> [!DEFINE] Boot order
> The order the firmware tries the disks in when the computer starts. The first disk with a system on it starts.

The Boot Menu ([](jsc:boot_menu)) is the same choice for one start only. A disk you pick there is not saved, so the next start follows the boot order again.

A disk with two systems on it can show a menu before it starts. See [Two systems on one computer](jsc:two_systems).

The Setup also lists what the firmware found in the machine and says how warm it is. On a server with a storage controller, it sets the array of its drives ([](jsc:raid_arrays)). On a computer you built yourself, it sets how fast the processor runs ([](jsc:overclocking)).

> [!DEFINE] BIOS
> Basic Input/Output System: the older kind of firmware. The Vintage, Legacy and Transition boards have a BIOS.

> [!DEFINE] UEFI
> Unified Extensible Firmware Interface: the newer kind of firmware. The Standard, Advanced and Exa boards have a UEFI.

## If something goes wrong

> [!PROBLEM] The fans turn, and the monitor says the motherboard has no firmware.
> The board is blank. Take the computer, or the board alone, to a Preinstaller ([](jsc:computer_making_machines)).

> [!PROBLEM] The screen reports that nothing can start, in words that depend on the era.
> No disk has a system yet, and no install medium is in a drive. Put one in, and start from it ([](jsc:installing)). The exact words depend on the era ([](jsc:no_bootable_device)).

> [!PROBLEM] A disk is not in the list.
> The disk is not connected to the computer, or the medium is in the wrong kind of drive. A floppy goes in a Floppy Drive and a CD in a CD Drive ([](jsc:drives)).

> [!PROBLEM] The computer starts from the wrong disk.
> Put the right disk first in the Setup, or pick it in the Boot Menu ([](jsc:setup_utility)).
