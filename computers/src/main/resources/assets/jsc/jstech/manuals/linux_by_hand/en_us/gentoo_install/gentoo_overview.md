---
section: gentoo_install
order: 318
icon: jsc:usb_flash_drive
---
# How Gentoo is installed

Gentoo has no installer that does the work for you. Its installation medium gives you a shell and a walkthrough, and you type every step yourself. Each tool you run is the real one. The general steps for every system are in [Installing a system](jsc:installing).

The system you end up with is built on your machine from source code. A small base comes ready-made on the CD, to give you something to build with. The kernel, the boot loader and every program you add are compiled from their source, so the install takes a long time. You decide how many compiles run at once ([](jsc:make_conf)).

> [!DEFINE] compiling
> Turning source code, the text a programmer writes, into a program the computer can run.

> [!DEFINE] kernel
> The core program of the operating system. It drives the hardware and runs the other programs.

Gentoo is a Linux system of the Legacy era, and it takes 4,096 MB of disk once installed. Its package manager is Portage, which installs programs by compiling them.

> [!DEFINE] Portage
> Gentoo's package manager. It reads build recipes and compiles each program from its source.

The walkthrough is a file on the medium, /root/install.txt. Read it at any time: type less /root/install.txt and press [[Enter]]. The file is always in English. The table of the steps says which page of this book explains each one ([](jsc:the_walkthrough)).

Long steps keep the terminal busy until they finish. Press [[Ctrl]]+[[C]] to stop a step that runs too long ([](jsc:medium_shell)).

The walkthrough marks the steps a system cannot boot without with an asterisk. The setting install_by_hand.gentoo_every_step decides which steps you are asked, and it is off by default.

Table: Which steps you are asked

| Setting | What you are asked |
| --- | --- |
| `false` | Only the steps marked with an asterisk (the default). |
| `true` | The bind mounts, a profile, the @world update, the kernel link and a name for the machine as well. |

Everything the base system is made of is on the CD, so you can install Gentoo with no network at all, even on the first [Mainframe](jsc:mainframes) of a network. Desktops, other programs and newer versions come from a [Mirror](jsc:mirror), during the install or after it.

The new system is built in /mnt/gentoo. A file you write anywhere else, such as in /root, belongs to the medium: it helps you while you install, and it does not go to the new system.

## If something goes wrong

> [!PROBLEM] A file you wrote is not in the installed system.
> The installed system gets the settings the install asks you for, not every file you type ([](jsc:what_the_hand_files_do)). Write the file again once the system runs.

> [!PROBLEM] Every step is gone, and the medium starts from nothing.
> The CD left its drive, you chose it again in the firmware's list, or you left the world in the middle of a new computer's first install ([](jsc:installing_by_hand)). Each begins a new install. After switching the computer off, only switch it on again, and the install goes on.

> [!PROBLEM] The steps stop, and you cannot tell what to do next.
> Each refusal names the step it is missing. Do that step, then try again.

> [!SEE] jsc:installing, jsc:the_systems
