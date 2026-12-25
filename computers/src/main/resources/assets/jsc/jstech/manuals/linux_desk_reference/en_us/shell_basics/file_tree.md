---
section: shell_basics
order: 249
---
# The tree of folders and paths

Unix shows all of a computer's storage as one tree of folders. The tree starts at the top folder, written /, and every file sits somewhere inside it. There are no drive letters to choose between: the system disk is the tree, and a second disk, a CD or a USB stick appears as one more folder of it.

Your own files go in your home folder, which also holds Desktop, whose files the desktop shows as icons, and Documents. Where the home and the other drives are depends on the system.

{{table}} shows both.

Table: Where each system keeps things

| System | Your home folder | The other drives, one folder each |
| --- | --- | --- |
| Linux, FreeBSD, OpenBSD, NetBSD and PK-UX | `/home/player` | `/media` |
| UNIX System V | `/usr/player` | `/mnt` |
| Solarix | `/export/home/player` | `/mnt` |
| Quince OS X and newer | `/Users/player` | `/Volumes` |

Under the hood the storage keeps the drive letters of DOS (Disk Operating System), and the shell translates them. The system disk is drive C:, which is the top folder. The next drive is D:, and its folder is named d: /media/d on Linux. Type df to see every drive the computer has and the folder it is in ([](jsc:file_commands)).

The top folder also holds the system's own folders. The one you meet most is /etc, where programs keep their settings, such as /etc/wpa_supplicant.conf. The system's own files there say what the computer is, and cat shows them: /etc/hosts has its address and its name, /etc/fstab the disks it starts with, /etc/passwd its accounts. The logs, in /var/log, tell how it started.

## Paths

You name a folder or file with a path. The first character tells the shell where to start.

Table: How a path starts

| What you type | What it means |
| --- | --- |
| `/x/y` | An absolute path: it starts at the top folder and names the whole address. |
| `x/y` | A relative path: it starts at the folder you are in. |
| `~` | Your home folder. The form ~/x is a folder inside it. |
| `..` | The folder above the one you are in. |
| `/media/d/x` | The file x on drive D:, on Linux and the BSDs. |
| `/net/desk/pub/x` | The file x of pub, a folder the computer named desk shares with the network ([](jsc:shared_folders)). |

So cd ~/Documents takes you to your Documents from anywhere, and cd .. takes you up one folder.

Commands that name a disk use its device name instead of its folder. On Linux the system runs from a partition of sda, usually sda1; the disks after it are sdb and sdc, and a disc in an optical drive is sr0. df and lsblk show them ([](jsc:disk_commands)).

> [!DEFINE] Path
> The address of a file or folder: its folder names, with a slash between them.

## If something goes wrong

> [!PROBLEM] I cannot find my file.
> Run pwd to see the folder you are in. A path that starts with a slash begins at the top folder, not at your folder.

> [!PROBLEM] The answer ends in "No such file or directory".
> No folder of that name is there. Run ls to see the names, and type yours with the same capitals.

> [!PROBLEM] The df command shows a drive with "(no medium)" after it.
> The drive is empty. Put a disk or a disc in it, then run df again.

> [!SEE] jsc:shell_prompt, jsc:file_commands
