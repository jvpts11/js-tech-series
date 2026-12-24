---
section: by_hand_basics
order: 299
icon: jsc:cd_rom
---
# Installing by hand

Most systems install themselves. You put their medium in a drive, boot from it, and the installer does the work while it asks you a few questions. Arch Linux and Gentoo do not work that way. You type each step of their installation yourself, in order, and the system answers the way the real tool would.

It takes longer, but it shows you what an installer hides: how a disk is divided, what starts the system, and where its settings are kept. What you end up with is a small Linux that has only what you put in it.

The install medium is the floppy disk, compact disc (CD), digital versatile disc (DVD) or universal serial bus (USB) stick that a system is installed from. For these two systems it is a CD. When you boot it, the CD runs its own shell, a line where you type commands, and that running CD is the live medium.

> [!DEFINE] Install medium
> The floppy disk, compact disc (CD), digital versatile disc (DVD) or universal serial bus (USB) stick a system is installed from.

> [!DEFINE] Live medium
> An install medium that is running with its own shell. The shell comes from the medium, not from your disk, and nothing is installed until you type the steps.

The shell answers with the real tools' words, and it refuses what a real machine would refuse at that step. A mistake looks like a mistake on a real computer, so you learn the same reasons the real systems give.

Table: The two systems installed by hand

| System | Shell on the medium | How it is built |
| --- | --- | --- |
| Arch Linux | `zsh` | Its packages come ready to use on the CD, and are copied to the disk. |
| Gentoo | `bash` | A ready-made base is unpacked from the CD. Then the kernel and the boot loader are compiled from source, which takes time. |

> [!DEFINE] Arch Linux
> A Linux system you install by hand from its live medium, putting ready-made packages on the disk.

> [!DEFINE] Gentoo
> A Linux system you install by hand from its live medium, compiling its kernel and its programs from source.

If you cannot choose, start with Arch Linux: it has fewer steps, takes less of the disk, and compiles nothing. Gentoo goes on compiling every program you add to it later, so it wants a strong processor.

The install ends when you type reboot. The shell refuses the reboot until the new system has everything it needs to start, and it lists what is missing. How long the steps take depends on your machine: a slow machine takes longer to compile (Gentoo) and to unpack (Arch Linux).

Before you boot the medium, check what you need ([](jsc:what_you_need)).

## If you stop halfway

You may close the monitor, or switch the computer off, and the install is where you left it when you come back, files and all. A step that is still running goes on with the monitor closed, but switching the computer off stops it, and you type it again.

Three things throw the whole install away:

- Taking the CD out of its drive. The computer restarts, and finds nothing to go on with.
- Choosing the CD again in the firmware's list, which begins a new install from the first step.
- Leaving the world, or going so far that the computer's place is no longer loaded, while the computer has no system on any disk. So finish the first install of a new computer before you go.

## If something goes wrong

> [!PROBLEM] You expect an installer to start on its own, and a shell opens instead.
> That shell is the live medium. Nothing is installed yet: read the walkthrough and type its steps, starting with help ([](jsc:the_walkthrough)).

> [!PROBLEM] The computer restarted in the middle of the install.
> The CD left its drive, or the drive lost its cable. Put the CD back, start from it, and begin again from the first step.

> [!SEE] jsc:installing, jsc:the_systems
