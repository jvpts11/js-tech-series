---
section: by_hand_basics
order: 300
---
# What you need

Four things must be ready before you start, and none of them is a network: the CD carries the whole base system. Each one has a refusal of its own, so the machine tells you which one is missing, and the table shows where each one comes from.

> [!DEFINE] Firmware
> The program on the motherboard that starts the computer, before any system runs.

> [!DEFINE] Era
> A generation of hardware, such as Vintage, Legacy or Standard. A computer has the era of its motherboard.

> [!DEFINE] Mainframe
> The computer that runs a network, which is every computer and device joined to it by data cable. It hosts the network's services, such as the Mirror.

First, the computer must be of Legacy era or newer. The era is the era of the motherboard in the computer, not of the parts you put on it. A Vintage computer cannot install either system. The kind of computer does not matter: a Personal Computer, a server and a Mainframe all take them.

{{table}} shows what you need.

Table: What you need

| Thing | Where it comes from | If it is missing |
| --- | --- | --- |
| A Legacy-era or newer motherboard | The motherboard in the computer. | The firmware refuses: "Arch Linux needs Legacy era hardware or newer; this machine is Vintage era." |
| An x86 processor, 64-bit ones included | Most processors are. The ones of older Quince computers, SPARC and Itanic ones are not. | The firmware refuses: "Arch Linux is built for x86 processors; this machine's processor is PowerPC." |
| A disk with room for the system: 2,048 MB free for Arch Linux, 4,096 MB for Gentoo | The computer's disk slots, named sda, sdb and so on in slot order. | `fdisk: cannot open /dev/sdb: No such file or directory` |
| The Arch Linux or Gentoo CD in a drive joined to the computer | A CD Drive reads it, and so does a DVD Drive or a Blu-ray Drive ([](jsc:drives)). | The firmware says: "No installation medium is in a drive linked to this machine." |

The disk need not be empty. The new system goes in beside what the disk already holds, so your items stay, and so does another system. Nothing the disk holds changes until the reboot at the end.

## Where the CD comes from

A Programmer sells it ([](jsc:computer_villagers)). From the Apprentice level on, one may offer a Legacy system for 16 emeralds, drawn by chance, so you may have to ask more than one before you find Arch Linux or Gentoo. The chests of abandoned buildings do not hold these two, since neither has windows. Once you have a CD, Easy Disc Creator copies it ([](jsc:easy_disc_creator)). In creative, the CDs are on the tab J's Computers - Legacy.

There is a way with no CD at all. If a Mirror of your network holds the system's boot image, the firmware starts the same shell over the network ([](jsc:network_boot)).

> [!DEFINE] Mirror
> The network's package repository: a Mirror Server on one of its computers ([](jsc:mirror)). Every package manager of the network installs from it.

A Mirror is only for what the CD does not have: a desktop, any other program, and newer versions of the base. With none, you install the base system alone and add the rest later. The machine you are installing can become the Mirror itself afterwards, filled from this same CD, which carries the system's desktops ([](jsc:mirror)).

## Starting from the CD

1. Put the CD in the drive, and switch the computer on.
2. If the computer has no system yet, the firmware's Setup opens by itself. If it has one, press [[F12]] during the self-test to open the Boot Menu ([](jsc:boot_menu)).
3. Choose the CD, which the list calls Arch Linux (live) or Gentoo (live).

The machine restarts, runs its self-test again, and then the medium's shell comes up. You know it worked when the screen ends in root@archiso ~ # on Arch Linux, or livecd ~ # on Gentoo. Look up which firmware your computer has next, since some steps depend on it ([](jsc:firmware_for_install)).

## If something goes wrong

> [!PROBLEM] The firmware's list shows "Legacy era or newer" beside the medium.
> This machine is older than the medium needs. Put a Legacy-era or newer motherboard in the computer.

> [!PROBLEM] The firmware's list shows "for x86 processors" beside the medium.
> This machine's processor is of another kind. Use a computer with an x86 processor.

> [!PROBLEM] The firmware says there is no installation medium in a linked drive.
> Put the CD in a CD Drive and join that drive to the computer ([](jsc:drives)).

> [!PROBLEM] The shell says the disk does not exist.
> Put a disk in a disk slot. Then type lsblk to list the disks the shell can see ([](jsc:disks)).

> [!PROBLEM] A desktop or another program will not install, and the Mirror does not answer.
> Finish the install without it, since the base system comes from the CD. Then join the computer to a network with a Mirror ([](jsc:mirror)) and add the program there.

> [!SEE] jsc:disks, jsc:drives, jsc:mainframes
