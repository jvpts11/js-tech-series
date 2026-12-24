---
section: starting_a_computer
order: 6
icon: jsc:floppy_disk
---
# The Boot Menu and the boot manager

Two menus can stand between the power button and your system. The Boot Menu belongs to the firmware, and it starts a disk or a medium for one start only: you use it to run an installer, or to start another disk just this once. The boot manager belongs to the system, and it lets you choose between the systems on your disks.

## The Boot Menu

Press [[F12]] while the self-test runs ([](jsc:turning_on)), and the Boot Menu lists every disk and medium that can start the computer. {{table}} shows its keys.

Table: The keys in the Boot Menu

| Key | What it does |
| --- | --- |
| `Up and Down` | Select an entry in the list. |
| `Enter` | Boot the selected entry. |
| Any other key | Closes the menu, and the computer starts as it always does. |

```text
{"text": "The screen is titled Boot Menu. On a blue BIOS machine it reads \"Boot Menu  (this boot only)\"."}
```

The computer does not save the choice, so the next start follows the boot order ([](jsc:firmware)) again. To change the order for good, use the Setup ([](jsc:setup_utility)).

## Boot managers

Some systems show a start menu of their own before they start: GRUB does this on Linux, and FreeBSD has its own loader. The Midsoft Boot Manager of Frames shows only when the computer has more than one system to choose from ([](jsc:two_systems)).

If you do nothing, the boot manager counts down, and after 5 seconds it starts the highlighted entry by itself. Press any key to stop the count and take your time, or [[Enter]] to start the highlighted entry at once. GRUB also has an entry that opens the firmware's Setup, Firmware Settings.

Its help reads: "Use the Up and Down keys to select which entry is highlighted. Press Enter to boot the selected entry."

On a server, the setting boot.show_boot_menu decides whether a machine stops at its boot manager every time it starts. It is on by default. Turn it off, and the chosen system boots at once. The setting is in the file jscomputers-server.toml.

> [!DEFINE] Boot manager
> The system's own start menu, shown before the system starts. It lets you choose one of the systems on a disk.

```drawing jsc:boot_loader 97 GRUB, a boot manager, choosing between Debian and Frames XP.
{"system":"jsc:debian","beside":["jsc:frames_xp"]}
```

## If something goes wrong

> [!PROBLEM] F12 does nothing.
> The Boot Menu opens only while the self-test runs, and only when a disk or medium can start the computer ([](jsc:no_bootable_device)).

> [!PROBLEM] The boot manager starts the wrong system.
> Press Up or Down to highlight the system you want, then press Enter. The first key you press stops the count.

> [!PROBLEM] The computer stops at the boot manager every time it starts.
> Turn off boot.show_boot_menu in the file jscomputers-server.toml.

> [!SEE] jsc:two_systems, jsc:help_on_a_computer, jsc:firmware
