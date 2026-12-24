---
section: netbsd_section
order: 390
---
# NetBSD's pkgsrc, swap and desktop

NetBSD is the BSD that runs on almost anything: an x86, a 68k, a PowerPC, a SPARC, an ARM or an Itanic. So it is the system for an odd machine nobody else writes for, and for an old one, because it asks for little: 1,024 MB of disk and 8 MB of memory, on Legacy hardware or newer. The Flagstaff Foundation makes it. One medium serves every machine: the installer finds out which one it is on.

You start at a text prompt, with sh for its shell. To install it you need its CD, which you get as any other system's ([](jsc:installing)).

1. Start the computer from the CD.
2. Choose "a: Install NetBSD to hard disk" with the arrows, and press [[Enter]].
3. Choose the disk, and "b: Yes" when it asks "Shall we continue?" It erases everything on that disk.
4. Type the machine's hostname, wait for the copy, take the CD out, and restart.

## Programs from pkgsrc

NetBSD builds its programs from source, from pkgsrc, the tree of their recipes under /usr/pkgsrc. The tree and the sources come from the network's Mirror, which has to hold NetBSD's packages ([](jsc:mirror)).

1. Type cvs checkout pkgsrc the first time. It lays the tree out in /usr/pkgsrc. Afterwards, cvs update brings it up to date.
2. Go into the program's folder, as in cd /usr/pkgsrc/editors/vim.
3. Type make install, and wait for the build. make here works as it does on FreeBSD ([](jsc:ports_build)).

> [!DEFINE] pkgsrc
> NetBSD's tree of recipes, one for each program, which builds the program on this machine.

```command
id: jsc:command/netbsd/cvs
```

## The desktop

NetBSD's own desktop is X with the window manager CTWM, and it is tiny: 4 MB of disk. Build it as any program, in /usr/pkgsrc/x11/ctwm, then type reboot. It has four workspaces, their boxes at the top left; a list of the open windows at the top right; and its menu, which a right click on the empty ground opens. KDE Plasma, GNOME, Cinnamon and CDE run on NetBSD too ([](jsc:desktops)).

> [!DEFINE] CTWM
> The window manager NetBSD's X starts: its workspaces, its icon manager, and X's own clients, xterm, xedit, xcalc and xman.

## Swap

swapctl -l lists each swap area the machine has, with how much of it is used, and swapctl -s gives you their total ([](jsc:swap)).

```command
id: jsc:command/netbsd/swapctl
```

## The firewall

NetBSD's firewall is IPFilter: ipf -f loads the rules of a file, as /etc/ipf.conf, and ipfstat -io shows the rules in force, what may come in and what may go out ([](jsc:firewalls)).

```command
id: jsc:command/netbsd/ipf
```

```command
id: jsc:command/netbsd/ipfstat
```

## If something goes wrong

> [!PROBLEM] cvs finds no Mirror.
> The computer is not on a network with a Mirror that is on. Connect it to one ([](jsc:mirror)).

> [!PROBLEM] make says there is no target to make.
> You are not in a program's folder. Go into it first, under /usr/pkgsrc.

> [!PROBLEM] You typed pkg or apt, and the command is not found.
> NetBSD has neither: it builds its programs from pkgsrc.

> [!SEE] jsc:ports_build, jsc:install_a_desktop, jsc:the_systems
