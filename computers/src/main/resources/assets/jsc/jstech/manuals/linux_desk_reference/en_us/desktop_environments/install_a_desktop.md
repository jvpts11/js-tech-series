---
section: desktop_environments
order: 263
icon: jsc:monitor
---
# Installing a desktop

A system that starts at a prompt becomes one with windows once you give it a desktop. On Linux and the BSDs you have two ways to get one: choose it while the system installs, or add it afterwards from the terminal. A Linux brings its desktops on its own disc, so the first way needs no network. Every other way reads the Mirror, the network's package shelf ([](jsc:mirror)).

A Mirror answers when your computer is on a network that has one, by a data cable or by Wi-Fi. A Mirror Server offers only the desktops it holds: the disc of a system brings all of that system's desktops to it ([](jsc:mirror_servers)). Which desktop to take, and what each one needs, is on its own page ([](jsc:desktops)).

## At install time

The installers of Ubuntu, Debian, Fedora, FreeBSD, NixOS and CachyOS have a page for the desktop. The Linuxes offer the desktops on their disc; FreeBSD offers those of the Mirror, and skips the page when none answers. Gentoo, Arch Linux and UNIX System V have no such page.

1. For FreeBSD, connect the computer to a network with a Mirror.
2. Start the installer of the system.
3. On the page for the desktop, pick one, or the terminal only.
4. Let the installer finish. A desktop you chose is installed as a step of its own.
5. Restart the computer, so the desktop starts.

## After the install

Once the system runs, you add a desktop from its terminal. Use the install form of the system's package manager, and give the desktop's name ([](jsc:software_commands)).

{{table}} shows the install forms.

Table: The install forms

| Package manager | Systems | Form |
| --- | --- | --- |
| apt | Debian, Ubuntu, Linux Mint | `apt install <name>` |
| dnf | Fedora | `dnf install <name>` |
| pacman | Arch Linux, CachyOS | `pacman -S <name>` |
| emerge | Gentoo | `emerge <name>` |
| nix-env | NixOS | `nix-env -iA nixos.<name>` |
| pkg | FreeBSD | `pkg install <name>` |
| pkg_add | OpenBSD | `pkg_add <name>` |

The name is the desktop's command name: kde-plasma, gnome, cinnamon or cde. The id works too, as kde_plasma. Capitals do not matter.

When it is installed, type reboot: the desktop starts with the computer. OpenBSD asks for one thing more before it does ([](jsc:openbsd_desktop)).

Gentoo builds a desktop from source in the terminal, and the terminal waits until the build is done.

Your computer's era decides which desktops you can take: KDE Plasma, GNOME and CDE from the Legacy on, and Cinnamon from the Standard on. A Vintage computer takes none of them.

UNIX System V installs its programs from media, and has no package manager. Its one desktop, CDE, comes on a disc of its own ([](jsc:cde_on_system_v)).

It worked when the computer comes up at windows and a panel, and no longer at a prompt. The prompt is still there, in the desktop's terminal.

## If something goes wrong

> [!PROBLEM] The installer offers no desktop.
> The installer came over the network, from a Mirror that holds none for this system, or this is a FreeBSD and no Mirror answers. Install a Linux from its disc, upload the system's disc to the Mirror, or add a desktop after the install.

> [!PROBLEM] could not resolve mirror:// - connect this computer to a network with a Mirror
> Connect the computer to a network with a Mirror, then try again.

> [!PROBLEM] The package manager says "unable to locate package" and the name.
> The name is wrong, or the Mirror does not hold that desktop yet. The names are kde-plasma, gnome, cinnamon and cde. Upload the disc of your system to the Mirror: its desktops come with it.

> [!PROBLEM] cinnamon needs Standard hardware or later
> The computer is older than the desktop. Use a computer of that era or a newer one.

> [!PROBLEM] unmet requirements (hardware or free disk space)
> The disk has less free room than the desktop takes, or the hardware is short. Free some disk space, then try again.

> [!PROBLEM] This computer cannot store installed programs.
> The computer has no disk to keep programs on. Give it one.

> [!PROBLEM] The message "This computer is still setting up" and a desktop's name.
> A previous install is still running. Wait until it finishes.

> [!PROBLEM] Setup cancelled. Nothing was installed.
> The setup stopped, so the desktop was not added. Install it again, as the steps above show.

> [!PROBLEM] The package manager says "<name> is already the newest version".
> The desktop is installed already. Restart the computer, because it starts at the next boot.

> [!SEE] jsc:desktops, jsc:the_systems, jsc:installing, jsc:mirror
