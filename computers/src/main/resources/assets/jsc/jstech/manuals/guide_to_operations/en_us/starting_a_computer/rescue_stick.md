---
section: starting_a_computer
order: 10
icon: jsc:usb_flash_drive
---
# The Rescue Stick

The Rescue Stick is a USB stick with a small system of its own, which starts a computer whose system will not and mends what it can, without installing anything. Try it before you install a broken system again: your programs, your files and the items on the disk stay where they are.

You find it in abandoned computer shops, hacker's dens, Midsoft offices and startups of the Standard era or later ([](jsc:abandoned_buildings)); no recipe makes it. It starts any computer of the Standard era or later.

> [!DEFINE] Rescue Stick
> A bootable USB stick whose own small system checks, repairs and wipes a computer's disks without installing anything.

## Starting from it

1. Plug the stick into a USB port on the front of the case, or into a Dock Station joined to the computer, and switch the computer on.
2. Press [[F12]] during the self-test, and choose the stick in the Boot Menu ([](jsc:boot_menu)).
3. Its menu counts down to its first choice. Up and down choose, and Enter starts.

Table: The stick's menu

| Choice | What it does |
| --- | --- |
| Start the rescue system | The usual choice. |
| Start it and copy it into memory | Then the stick can come out while you work. |
| Start it with safe graphics | For a screen that stays black. |
| Check the memory | Tests the memory pass after pass, until a key is pressed. |
| Start the first disk instead | Skips the rescue. |
| Turn the computer off | Switches it off. |

## The tools

The rescue system lists the computer's disks under Found, each partition marked ok or needs checking, and whether its start-up is whole. Choose a tool, then a disk. For a system that will not start, begin with Mend the start-up.

Table: The rescue tools

| Tool | What it does |
| --- | --- |
| Repair a file system | Checks the disk's file systems left unclean and marks them clean. |
| Recover deleted files | Puts back the programs' files deleted from the disk. |
| Mend the start-up | Puts back the files the start-up needs and starts the machine from this disk. |
| Check a disk's health | Reads the disk's bad sectors and damage. |
| Wipe a disk | Erases every partition and file on the disk. It cannot be undone. |

Reset a password, Copy a disk to another, Copy files to the network and A shell are greyed: this rescue system has no such tools. Enter chooses, Tab switches between the tools and the disks, Esc leaves the screen while the rescue goes on, and F10 turns the computer off. Switching the computer off ends the rescue.

## If something goes wrong

> [!PROBLEM] The stick is not in the boot menu.
> The computer is older than the Standard era, or the stick is not plugged in.

> [!PROBLEM] Mend the start-up says it found no system to start.
> The disk holds no system. Install one ([](jsc:installing)).

> [!PROBLEM] Check a disk's health says the disk is dead.
> Nothing on it can be read. Put a new disk in and install again.

> [!SEE] jsc:boot_menu, jsc:no_bootable_device, jsc:installing
