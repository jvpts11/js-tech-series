---
section: by_hand_basics
order: 302
---
# The walkthrough on the medium

The medium carries its own walkthrough: the steps of the distribution's guide, written out in order, as a plain file. You do not need a guide from outside the game to follow it.

> [!DEFINE] Tool
> A command that takes time and holds the terminal until it ends, such as pacstrap, or emerge on Gentoo.

The walkthrough is kept in /root/install.txt, on the medium and not on your disk, so it is there whatever the disk holds. It is in English, whichever language you play in. To find it and read it:

1. Type help and press [[Enter]].
2. Type less /root/install.txt and press [[Enter]]. The whole file is printed at once, with (END) under it.
3. Turn the mouse wheel to go back up to the step you are on, then type it at the prompt.
4. Check what the shell answered, and only then type the next step.

The walkthrough lists the commands in order. Some steps carry a mark, and the table shows what each mark means.

Table: Marks in the walkthrough

| Mark | What it means |
| --- | --- |
| `*` | A step the system cannot boot without. |
| `modern firmware only` | A note under a step: the step is for a Standard or later computer. On older firmware it is left out. |

The medium greets you when it starts: "Type 'help' for the installation walkthrough." It logs you in as root on its own, so you type no name and no password.

## The steps in this book

The file says what to type, and this book says why, and what to do when a step refuses. {{table}} leads from each step to its page.

Table: The steps, and the page of each

| Step | Arch Linux | Gentoo |
| --- | --- | --- |
| Divide the disk (UEFI only) | [](jsc:partitioning_with_fdisk) | [](jsc:partitioning_with_fdisk) |
| Make the file systems | [](jsc:filesystems_and_mkfs) | [](jsc:filesystems_and_mkfs) |
| Mount the disks | [](jsc:mounting) | [](jsc:mounting) |
| Put the base system on the disk | [](jsc:arch_base_system) | [](jsc:stage_three) |
| Write the table of what to mount | [](jsc:arch_fstab) | [](jsc:fstab_by_hand) |
| Step into the new system | [](jsc:arch_chroot) | [](jsc:mounts_and_chroot) |
| Lay out the package tree | None | [](jsc:package_tree_and_world) |
| Build the kernel | None: it comes with the base | [](jsc:kernel_gentoo) |
| Install the boot loader, and write its list | [](jsc:arch_bootloader), [](jsc:arch_grub_config) | [](jsc:gentoo_bootloader) |
| Reboot | [](jsc:arch_reboot) | [](jsc:gentoo_reboot) |

On Gentoo, you step into the new system before you write the table of what to mount. On Arch Linux, the table comes first.

## What help prints

```session
{"lines": [{"prompt": "root@archiso ~ # ", "text": "help", "typed": true}, {"text": "This is the Arch Linux installation medium."}, {"text": "Nothing here installs itself: the steps are typed by hand, in"}, {"text": "order, and every tool is the real one."}, {"text": ""}, {"text": "The whole walkthrough is in /root/install.txt"}, {"text": "    less /root/install.txt"}, {"text": "A tool that is running can be stopped with CTRL+C."}], "look": "jsc:guide/terminal/zsh", "title": "Arch Linux"}
```

On Gentoo, the same help names Gentoo, and the prompt reads livecd instead of root@archiso.

## The every-step settings

The server can ask for more before a reboot. Each distribution has one setting, off by default, kept in jscomputers-server.toml. The table lists what each one adds.

{{table}} shows the every-step settings.

Table: The every-step settings

| Setting | Default | When it is on, reboot also asks for |
| --- | --- | --- |
| Every step of Arch (`install_by_hand.arch_every_step`) | Off | The hardware clock set, and a name for the machine. |
| Every step of Gentoo (`install_by_hand.gentoo_every_step`) | Off | The bind mounts, a profile, the @world update, the kernel link and a name for the machine. |

These settings change only what reboot refuses. Every command still answers the way the real tool does, so you type the same commands either way. The basic list that reboot always checks is in [When the reboot refuses](jsc:when_reboot_refuses).

## If something goes wrong

> [!PROBLEM] reboot answers: "The new system will not boot:", with a list under it.
> Each line names what is missing and the step that provides it, in brackets. Do that step, then type reboot again.

> [!PROBLEM] reboot answers: "reboot: you are inside the new system. exit first."
> Type exit to leave the new system, then type reboot.

> [!SEE] jsc:installing, jsc:the_systems
