---
section: system_v_start
order: 349
---
# What UNIX System V is

UNIX System V is the oldest of the UNIX systems, and the one that a computer of the first era can run. You work in it at a prompt: you type a command, the system answers, and your files sit in folders. Its release is 3.2.

The system was built for a small machine. It takes 10 megabytes (MB) of disk and holds 2 MB of memory while it runs, and yet it runs several programs at once. The price is that it takes its programs from media and from nowhere else: it has no package manager, so it cannot install from the Mirror ([](jsc:programs)).

```table
{"caption": "UNIX System V at a glance", "rows": [[{"words": "Release"}, {"words": "3.2"}], [{"words": "Hardware era"}, {"words": "Vintage, the first era, or newer"}], [{"words": "Space on the disk"}, {"amount": 10, "unit": "MB"}], [{"words": "Memory the system holds while it runs"}, {"amount": 2, "unit": "MB"}], [{"words": "Install medium"}, {"words": "Floppy disk, read by a Floppy Drive"}], [{"words": "Shell"}, {"words": "sh"}], [{"words": "Package manager"}, {"words": "None: programs come from media"}], [{"words": "Software house"}, {"words": "Bellwether Labs"}], [{"words": "Desktop"}, {"words": "CDE (Common Desktop Environment), installed as a program from the Legacy era on"}]]}
```

> [!DEFINE] Install medium
> An item that carries the files of a system or a program. It goes into a drive linked to the computer, and the system reads it from there.

To have it, you need its floppy, a Floppy Drive and a disk with room; the installer takes a few minutes ([](jsc:system_v_installer)). Then the computer starts it by itself.

## Starting it

Starting the system prints a few lines in order, and the last one says the system is ready.

```table
{"caption": "The lines at start", "heads": ["Line", "What it tells you"], "rows": [[{"literal": "UNIX System V Release 3.2"}, {"words": "The system's name and its release."}], [{"literal": "Copyright (c) 1984, 1986, 1987 Bellwether Labs"}, {"words": "The software house's notice."}], [{"literal": "All Rights Reserved"}, {"words": "The end of the notice."}], [{"literal": "Total real memory     = <n>"}, {"words": "The memory the computer has, in bytes."}], [{"literal": "Available memory      = <n>"}, {"words": "The memory left once the kernel has kept its share, in bytes."}], [{"literal": "The system is coming up.  Please wait."}, {"words": "The system is starting."}], [{"literal": "/dev/root: clean"}, {"words": "The disk the system starts from passed its check."}], [{"literal": "The system is ready."}, {"words": "The prompt is about to come."}]]}
```

After them the terminal greets you, with player signed in already, and the prompt waits for your first command. Type help to see what you can type.

When you shut the system down, it prints a warning first: "THE SYSTEM IS BEING SHUT DOWN NOW ! ! !", then "Log off now or risk your files being damaged."

The last line says "The system is down.", or "The system is being restarted." when the system comes straight back up.

## Folders

Your home folder is /usr/player, because on this system people live under /usr. Inside it are Desktop and Documents.

The programs you install go to /usr/bin, and the system's own files are in bin, boot, etc, lib and sbin, at the root. Leave those alone: without some of them, such as /sbin/init, the computer does not start. When a drive holds a medium, its files appear under /mnt with the letter of the drive, such as /mnt/d.

## Commands

Most commands of the UNIX shell work here, and [the shell](jsc:shell_prompt) explains them. Two commands exist only on this system: installpkg, which installs a program from a medium, and pace, the menu system. Both have their own entries ([](jsc:installpkg), [](jsc:pace)). Two games come with it too: [](jsc:snake) and [](jsc:kubiki).

[[Tab]] finishes the word you are typing, a command, a folder or a file, and goes round the names that fit when there are several, with the names under your line. After installpkg it offers the programs on the media in the drives.

> [!DEFINE] PACE
> The menu system of UNIX System V, with its menus in frames over one another.

Table: Commands that this system lacks

| Command | It belongs to | Use here |
| --- | --- | --- |
| `ee` | FreeBSD | `vi` |
| `info` | Linux | `man` |
| `lspci, lsusb` | Linux | `devices`, for what is linked to the computer |
| `pciconf, usbconfig` | FreeBSD | `devices`, for what is linked to the computer |

## If something goes wrong

> [!PROBLEM] The prompt says "command not found: NAME", or "NAME: not found".
> The first is for a command of another system, such as those in {{table:-1}}; the second for a word it does not know at all. Type help to see the commands this system has.

> [!PROBLEM] The system starts at a prompt, and you expected a desktop.
> A desktop is a program you install. On a Legacy computer or a newer one, install CDE ([](jsc:cde_on_system_v)), then restart the computer. At a prompt, pace gives you menus instead.

> [!PROBLEM] The computer starts another system that is on the same disk.
> The active partition decides. Choose System V in the firmware's Boot Menu, or make its partition the active one with fdisk ([](jsc:two_systems_on_a_disk)).

> [!SEE] jsc:installing, jsc:the_systems, jsc:shell_prompt
