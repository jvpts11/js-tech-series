---
section: midsoft_installs
order: 201
icon: jsc:cd_rom
---
# The Midsoft Boot Manager

The Midsoft Boot Manager is the list a Frames machine shows as it starts, so that you can choose which Frames to run. Every edition of Frames brings it. It shows up only when there is a choice, which means two Frames or more on the computer's disks. With one, the machine starts it at once.

Each line names an edition, then its disk and its partition in brackets, such as "Frames XP (Disk 1, partition 1)". Disks are counted from 0. The star marks the default, the system that starts if you do nothing: the one you installed last, until you put another disk first in the boot order ([](jsc:firmware)). What you choose here counts for this start only.

```drawing jsc:boot_loader 97 The Midsoft Boot Manager of a machine with Frames 7 and Frames XP, each on a disk of its own.
{"system":"jsc:frames_7","beside":["jsc:frames_xp"]}
```

Table: The keys in the list

| Key | What it does |
| --- | --- |
| `Up` | Moves the cursor up the list. |
| `Down` | Moves the cursor down the list. |
| `Enter` | Starts the system under the cursor. |
| `Esc` | Closes the monitor. The computer goes on counting, and starts the default by itself. |

The countdown lasts 5 seconds, which is 100 ticks ([](jsc:units_and_ticks)). The first key you press stops it, whichever key it is, and the list then waits for you.

> [!DEFINE] Tick
> One beat of the game: 20 ticks make a second.

On a computer of the Standard era or newer, which has the UEFI, the list ends with "Change firmware settings". It opens the firmware's Setup ([](jsc:firmware)). On an older computer you enter the Setup with [[DEL]] while the machine tests itself.

The list knows only Frames. A Linux, a BSD or any other system beside it never shows here, even on the same disk. To start one of those, press [[F12]] during the self-test and pick it in the Boot Menu, which lists every system on every partition ([](jsc:boot_menu)). GRUB, the boot manager of a Linux, does list the Frames, so on a computer with both it can do the choosing ([](jsc:two_systems)).

## If something goes wrong

> [!PROBLEM] The screen says "kickmgr is missing", and the computer does not start that system.
> The manager's file, Frames/kickmgr.sys, is gone from the system's disk. Start that edition's install medium and install it again on the same partition, without formatting it: that puts the file back and keeps yours. The Rescue Stick does it too ([](jsc:rescue_stick)).

> [!PROBLEM] The countdown starts the system you did not want.
> Press any key while it counts to stop it, then choose with the arrows and Enter.

> [!PROBLEM] The list does not appear, although two systems are installed.
> One of them is not a Frames: use the Boot Menu, with [[F12]]. If both are, the server has turned boot managers off, with the setting boot.show_boot_menu in the file jscomputers-server.toml.

> [!SEE] jsc:two_systems, jsc:boot_menu, jsc:firmware
