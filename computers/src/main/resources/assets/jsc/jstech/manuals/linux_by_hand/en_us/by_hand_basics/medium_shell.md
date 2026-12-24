---
section: by_hand_basics
order: 303
---
# The medium's commands and Ctrl+C

The shell of the medium answers a fixed list of commands. Most are the real tools of the installation, with their real names. A few, such as help, exit and reboot, are the medium's own.

A word the shell does not know gets the refusal of the system the shell belongs to: bash on Gentoo, zsh on Arch Linux. Each system has its own commands, so a command of the other system is refused.

{{table}} shows the commands on both systems:

Table: Commands on both systems

| Group | Commands |
| --- | --- |
| Files and folders | `ls, du, cat, less, more, cd, echo, nano, mkdir` |
| Disks | `lsblk, blkid, fdisk, mkfs, mkfs.ext4, mkfs.fat, mkfs.vfat, mount, umount` |
| Entering the new system | `chroot` |
| Settings | `source, export, env-update, hwclock, hostname` |
| Boot loader | `grub-install, grub-mkconfig` |
| The medium's own | `help, clear, exit, reboot` |

Each system also has commands of its own, which the other refuses:

Table: Commands of one system

| System | Its own commands |
| --- | --- |
| Arch Linux | `pacstrap, genfstab, pacman, mkinitcpio, arch-chroot` |
| Gentoo | `wget, tar, emerge-webrsync, emerge, eselect, genkernel, make` |

Many of these print nothing when they work, as the real ones do: mount, umount, cd, mkdir, source, export and env-update among them. The prompt coming back with no message is their yes.

The prompt tells you where you are. Outside the new system it shows the medium's name, and inside the new system it changes as the table shows. The part before the # is the folder you are in. You start in ~, which is the root's own folder, /root, and you enter the new system at /, its top folder.

Table: The prompt

| System | Outside the new system | Inside the new system |
| --- | --- | --- |
| Arch Linux | `root@archiso ~ #` | `[root@archiso /]#` |
| Gentoo | `livecd ~ #` | `(chroot) livecd / #` |

ls lists a folder's names; ls -l gives each name a line of its own, with its size, and a total above them. du says how much a folder holds, a line for each folder inside it; du -s gives the total alone. Both take -h, which writes the sizes in K, M and G rather than in blocks, and the letters go together: ls -lh.

[[Tab]] finishes the word you are typing at this shell too ([](jsc:shell_prompt)): one of the medium's commands, a file or a folder of the session, a disk after fdisk and a partition after mkfs.ext4.

You can put several commands on one line, as the guides you find elsewhere often do. With && between two of them, the second runs only if the first worked; with a semicolon it runs either way. A long tool in the middle holds the line until it ends, and the line goes on from there even if the world is closed and loaded again. nano, and reboot after a tool that takes time, have to be typed on a line of their own.

The shell has no pipes. It does take > and >> after echo, lsblk, blkid and genfstab: > writes what the command says over a file, and >> adds it to the end.

## Entering and leaving the new system

You step into the new system with chroot on either system, or with arch-chroot on Arch Linux only. Once inside, the commands and the files you use are the new system's. Type exit to step back out, which leaves you in /root on the medium. Outside the new system, exit prints logout.

## Editing a file with nano

nano is the editor of the medium. Type nano, a space and the name of the file; a file that does not exist yet is made when you save it. You move with the arrow keys, and the two rows at the foot of the screen name its commands. There, ^ stands for [[Ctrl]] and M- for [[Alt]].

Table: The keys of nano you need

| Key | What it does |
| --- | --- |
| `Ctrl+O` | Saves: nano asks "File Name to Write:", and Enter keeps the name. |
| `Ctrl+X` | Leaves. If the file has changed, nano asks "Save modified buffer?": Y and then Enter save it, and N throws the change away. |
| `Ctrl+K` | Cuts the line you are on. |
| `Ctrl+U` | Pastes what you cut. |
| `Ctrl+W` | Searches for a text. |
| `Alt+U` | Undoes the last change. |

## The partition editor

fdisk opens a partition editor that takes over the terminal. Each command is a letter, with an optional value after it. You type it on its own line and press [[Enter]]. The chapter [The disks](jsc:preparing_disks) takes you through a whole session in this editor.

{{table}} shows the commands of the partition editor.

Table: Commands of the partition editor

| Command | What it does |
| --- | --- |
| `m` | Shows the editor's help, the same as typing help. |
| `g` | Makes a new, empty partition table (GUID Partition Table, GPT). |
| `p` | Prints the table as it is now. |
| `n` | Makes a new partition, and n 512M gives it 512 MB on the same line. |
| `t` | Sets the type of a partition: t 1 uefi marks partition 1 for UEFI. |
| `d` | Deletes a partition. |
| `w` | Writes the table to the disk, the only command that changes the disk. |
| `q` | Quits without writing, and throws away everything typed since the editor opened. |

## Ctrl+C

Press [[Ctrl]]+[[C]] to stop the tool that is running. The prompt comes back, and the part of the work the tool had not finished stays not done.

What you type while a tool runs is kept. Each line you end with [[Enter]] waits its turn and runs when the prompt comes back, in the order you typed them, up to 16 lines. [[Ctrl]]+[[C]] throws the waiting lines away along with the tool.

With no tool running, [[Ctrl]]+[[C]] does nothing. The tools that take time are pacstrap, pacman, mkinitcpio, emerge, emerge-webrsync, genkernel, make, wget, tar, grub-install, grub-mkconfig, fdisk and the mkfs tools. Their output appears as it runs.

> [!WARNING] In fdisk, [[Ctrl]]+[[C]] throws away everything typed since the editor opened, the same as q. Only w writes the disk.

## If something goes wrong

> [!PROBLEM] bash: pacstrap: command not found (Gentoo), or zsh: command not found: wget (Arch Linux).
> The word is not a command of your system. Check {{table:-4}}: pacstrap belongs to Arch Linux, and wget to Gentoo.

> [!PROBLEM] The live medium's shell has no pipes: type one command on a line.
> The line has a | in it. Type each command by itself, and read what it prints.

> [!PROBLEM] emerge: command not found, and the message says the package manager is the new system's.
> Step into the new system first, with chroot /mnt/gentoo /bin/bash, then type emerge there ([the chapter Gentoo](jsc:gentoo)).

> [!PROBLEM] mkinitcpio: command not found, and the message says it is the new system's.
> Step into the new system first, with arch-chroot /mnt, then type mkinitcpio ([the chapter Arch](jsc:arch)).

> [!PROBLEM] grub-install: command not found, and the message says it is the new system's.
> Step into the new system first, then type the command again.

> [!PROBLEM] chroot: cannot change root directory to '/mnt': No such file or directory
> The folder you named is not the one the new system is built in. Type chroot /mnt/gentoo /bin/bash on Gentoo, or arch-chroot /mnt on Arch Linux.

> [!PROBLEM] chroot: failed to run command '/bin/bash': No such file or directory
> The base system is not installed yet, or its disk is not mounted. Mount the root ([](jsc:mounting)), then install the base, with pacstrap on Arch Linux or by unpacking the stage 3 on Gentoo.

> [!PROBLEM] fdisk: cannot open /dev/sdc: No such file or directory
> There is no such disk. Type lsblk to list the disks the shell can see.

> [!PROBLEM] nano: /mnt/gentoo is a directory
> nano opens files, not folders. Name a file after nano.

> [!SEE] jsc:installing, jsc:firmware_for_install
