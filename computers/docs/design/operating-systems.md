# Operating systems

The operating system is the layer under the programs. Programs are optional ([Programs](programs.md)); what a computer
needs is **some** system. Without one, a computer falls back to its firmware: it shows the hardware and the boot order,
and installs a system, and nothing more. The Mainframe only orchestrates the network with a system booted: without one,
it keeps the network and the topology but doesn't dispatch, and the Operations asked for stay PENDING until there is a
system, when the dispatch picks them up on its own.

## What the systems are meant to be

- **Not Lua.** Talking to the network is IQL (declarative, [Operations](operations.md)); programs are written in Σ#
  ([Σ and Σ#](sigma.md)). IQL is not the programs' language.
- **Nobody is locked out.** A system makes things possible; it never forces anyone to run Debian from the command line.
  Complexity is optional and rewards whoever wants it: there is always a guided way, and doing it by hand is a choice.
- **Real systems, not skins.** Every system is the parody of a real one, made by a software house of the mod's world
  ([Programs](programs.md)), and behaves like the one it stands for: its firmware, its boot, its installer, its shell,
  its commands, its desktop, its help.
- **As rich as the mod**, not the fantasy of a simple old computer.

## Three layers

- **Firmware:** the state with no system. It shows the hardware, sets the boot order, installs and formats. It doesn't
  run the network.
- **System:** the platform. It lives on the **disk** (not on the monitor) and takes room there.
- **Programs:** they run on the system.

## Firmware and booting

| Era | Firmware |
| --- | --- |
| Vintage | a text BIOS on the tube, after Award's: a menu of capitals in two columns, its keys along the foot |
| Legacy | a blue BIOS, after Phoenix-Award's: yellow on blue, a red bar, the item's help beside every page |
| Transition | a grey BIOS with tabs, after AMI's |
| Standard | the first graphic UEFI: an EZ Mode with the whole machine on one panel, and an Advanced Mode of tabs |
| Advanced | a gamers' UEFI, black and red: an EZ Mode of dials, and an OC Explorer |
| Exa | titanium and cyan: it asks what to start, and tunes the processor on its own curve of clock against voltage |

Every one of them does the same things: start a device, put a disk first in the order, install a system, format a disk,
set the storage controller's array and the processor's clock ([Temperature](temperature.md)), and read the machine's
parts and how warm it is. Starting, ordering, installing and formatting are done at once; the clock is kept only when the
setup is saved, which starts the machine over.

- A real **POST** when the computer is turned on and at every restart: counting the memory and finding the drives; DEL
  during the POST enters the setup.
- A saved boot order, with entries per disk and per medium; installing to a disk; **formatting** a disk (F, with a
  double confirmation: it erases the system, the files, the programs and the services).
- With two systems on different disks, the computer stops at a **boot manager** at every boot: the Midsoft Boot Manager,
  GRUB on Linux, FreeBSD's loader (the `show_boot_menu` setting lets it boot straight through).
- Every system's boot shows its own (System V's and FreeBSD's lines, Frames' screen).
- A computer that is off is a monitor with no signal; READY gives access to nothing. `reboot` runs the sequence again on
  the same monitor; `reboot --firmware` enters the setup.
- The Server Router and the switches are firmware appliances: they never install a system.

### The firmwares no PC ever had

A machine whose maker wrote its own firmware is set up there, and nothing of a PC's is on its glass. All that can be
changed in a PC's setup can be changed in each of these, in its own way: what the machine starts from first, whether it
starts by itself, starting something once, installing, erasing a disk and, on a server, its array. None of them tunes the
processor, which only the Personal Computers do.

| Machines | Firmware | How it is used |
| --- | --- | --- |
| Sun's, with a SPARC processor | **OpenBoot** | the `ok` prompt: `boot`, `probe-scsi`, `printenv`, `setenv`, `devalias`, `format`, `raid`, `reset-all`, `power-off` |
| Pakard's Hyperdomes | the **boot console** | a menu of commands of which only the capitals need typing: `BOot`, `PAth`, `SEArch`, and the Configuration, Information and Service menus |
| Pakard's other Itanics | the **EFI Boot Manager** | a list, with the machine read out beside it; B orders the disks, S sets a server's array |
| IMB's Mainframes up to the Transition | the **operator's console** | a panel filled in: the address to load from, how, and which system of the disk; the function keys do the rest |
| IMB's Mainframes from the Standard on | the **Hardware Management Console** | the partition, what can be done to it, its disks and what the hardware reports |
| Quince's | each generation's own ([Quince](quince.md)) | |

- **It stands there.** A machine at one of these has started nothing. It gets there because a key was pressed during its
  self-test, because it was asked for from its system, because it found nothing to start, or because it was told never
  to start by itself (`auto-boot? false`, `AUto OFF`, AUTOMATIC LOAD NO). It waits until it is told what to start, and
  goes on from there with no second self-test; it is still there when the world is opened again.
- One that stands there only because nothing could be started goes on by itself once there is something: a system on a
  disk, a medium in a drive. One that was told to stop does not.
- **Its self-test is that same screen coming up:** the banner with the memory being counted, the cells being tested, the
  panel with its storage being cleared, the partition being activated, the Boot Manager counting down to its first line.
  Any key stops the machine there.
- **Starting once** leaves the order alone. A server in a rack is the exception: it starts from no other disk than the
  first of its order, so starting it from another puts that one first.
- **The Hyperdome's two halves are its cells.** The first with a processor and memory is the machine; the second shows as
  empty until it has both, and then stands by to take the work over.
- **On the Hardware Management Console** a common Mainframe is one partition with all there is in it. *Activate* tests it
  all and loads what it loads by itself; *Load* starts from a device now, or through the self-test with the memory
  cleared first; *Stop* cuts the power; *Reset* only tests it again. It reports a load that failed, a supply that is
  worn, a trip for heat and the bays with no disk.
- A machine's serial number, host ID and network address are worked out from its name, so they are always the same ones.

## Kernels

A system sits on a **kernel**, which decides how time is shared, how files are kept and which family of shell it speaks.

| Kernel | Scheduler | Files | Shell | Systems |
| --- | --- | --- | --- | --- |
| `dos` | none | hierarchical | DOS | MC-DOS |
| `win9x` | cooperative | hierarchical | DOS | Frames 95 |
| `nt` | preemptive | hierarchical | DOS | Frames XP to 11 |
| `net_min` | none | flat | network | MC-NET |
| `linux` | preemptive | hierarchical | POSIX | the distributions |
| `freebsd` | preemptive | hierarchical | POSIX | FreeBSD |
| `unix` | preemptive | hierarchical | POSIX | UNIX System V |

MC-NET's kernel keeps files without folders: a network appliance has to keep the pattern that teaches the network a
recipe and the file that starts on its own, but it is not a personal computer with folders. FreeBSD's kernel reads the
same as Linux's at a prompt, and that is all they share: nothing made for one runs on the other.

## The systems

| System | First era | Kernel | Boots to | Disk | Memory | Install | Packages |
| --- | --- | --- | --- | ---: | ---: | --- | --- |
| MC-DOS | Vintage | `dos` | terminal | 4 | 1 | guided | media |
| MC-NET | Vintage | `net_min` | Interactor | 8 | 2 | guided | media |
| UNIX System V | Vintage | `unix` | terminal | 10 | 2 | guided | media |
| Frames 95 | Legacy | `win9x` | desktop | 48 | 32 | guided | `pckmgr` |
| Frames XP | Legacy | `nt` | desktop | 1,536 | 128 | guided | `pckmgr` |
| FreeBSD | Legacy | `freebsd` | terminal | 2,048 | 16 | guided | `pkg` |
| Debian | Legacy | `linux` | terminal | 4,096 | 24 | guided | `apt` |
| Ubuntu | Legacy | `linux` | terminal | 8,192 | 48 | guided | `apt` |
| Fedora | Legacy | `linux` | terminal | 8,192 | 48 | guided | `dnf` |
| Arch Linux | Legacy | `linux` | terminal | 2,048 | 12 | by hand | `pacman` |
| Gentoo | Legacy | `linux` | terminal | 4,096 | 12 | compiled | `emerge` |
| Frames 7 | Transition | `nt` | desktop | 16,384 | 1,024 | guided | `pckmgr` |
| Frames 10 | Standard | `nt` | desktop | 16,384 | 3,072 | guided | `pckmgr` |
| ChromoOS | Standard | `linux` | desktop | 6,144 | 768 | guided | `apt` |
| Frames 11 | Advanced | `nt` | desktop | 20,480 | 8,192 | guided | `pckmgr` |

Disk and memory are in MB, as the box would print them; they are estimates. What a system costs in items depends on the
disk it is on ([Storage devices](storage-devices.md)): MC-DOS fills a fifth of a 20 MB Vintage disk; Frames 11 takes 80
items of a 64-bit disk and doesn't fit on a Vintage one. The shells: `cmd` in the DOS family, `bash` on the
distributions, `zsh` on Arch, `sh` on FreeBSD and UNIX.

**The era is a minimum:** a system runs on hardware of its era or newer, never older; weak hardware is never left
without a system (there is always MC-DOS, MC-NET and UNIX). UNIX System V is the only system of the first era that runs
several programs at once, in 10 MB of disk and 2 of memory; the price is installing only from media.

**What a system can show:**

| Capability | What the system does |
| --- | --- |
| `TERMINAL_ONLY` | a full-screen prompt (MC-DOS; Linux, FreeBSD and UNIX until a desktop is installed) |
| `NETWORK_GUI` | a full-screen operating space (MC-NET, below) |
| `FULL_DESKTOP` | windows, a panel and a menu (Frames; Linux, FreeBSD and UNIX with a desktop) |

What can be installed and run on each machine (system, machine, Frames version, era, disk) is in
[Programs](programs.md).

## Installing

1. The system's medium in a drive linked to the computer ([Programs](programs.md)).
2. The monitor shows the firmware; choose the drive and boot from it.
3. The installer starts, in its system's style (every system has its own).
4. Follow it: most ask for the disk and a confirmation.

The installer puts the system on the first disk that has none, unless another is chosen. A second system on another disk
gives a dual boot (above).

There are three ways:

- **Guided:** the system's installer, with its pages.
- **By hand** (Arch Linux): the live system's root shell, where the player types the real steps of the guide
  (partitioning, `mkfs`, `mount`, `pacstrap`, `genfstab`, `chroot`, the boot loader).
- **Compiled** (Gentoo): the stage 3, `emerge-webrsync` and compiling the kernel, a job of many ticks scaled by the
  processor.

**The disc has the whole base system**, by hand as with an installer: a Mirror needs a machine with a system, so the
first machine of a network could never have had Arch or Gentoo if theirs came from one. Arch's disc carries the base,
the kernel and GRUB, as its own core images did; Gentoo's the stage 3 (in `/mnt/cdrom/stages`), a snapshot of the
package tree and the sources of the kernel and GRUB, as its universal discs did. What comes from a Mirror, during the
install or after it, is the rest: desktops, programs, and anything newer than the disc (`emerge --sync`, `@world`). The
machine just installed can become that Mirror, filled from the same disc ([Programs](programs.md)).

The disc's shell takes several commands on a line, joined with `&&` or a semicolon. An install left halfway comes back
with the world, on a disk with no system yet too, and goes on with the command it had reached (*changed 2026-12-24*).

By default, Arch and Gentoo only ask for the steps without which the system won't boot; the server's settings can make
them ask for every step of the guide.

## Files, shells and the terminal

- **Files:** the DOS family has drives and folders (`C:\`), and Frames the whole tree of a Windows; the POSIX systems
  have a single tree with a root (`/`); MC-NET, a flat store. What is written weighs on the disk by its era
  ([Storage devices](storage-devices.md)).
- **Network shares:** `config share C:\pub`; other computers reach it at `\\host\pub` (or `/net/host/pub` on Linux), in
  Files and in programs.
- The **shell** speaks its family's language: the DOS verbs or the POSIX commands, and every system has its own commands
  (the package managers, `uname`, `df`, `mkfs` or `format` with the system disk protected, `screenfetch`).
- A text file holds up to a megabyte, the most a client and the server hand each other for one; the phones' programs keep
  to 32,767 letters.
- **A line of the shell** is read as the real one reads it. The Unixes take several commands, with `;`, `&&` and `||`,
  `$?`, pipes, `>` and `2>`; what a command says is wrong goes to the screen and not to the pipe or the file. Commands
  and `>` never make a folder that is not there, and a folder is copied only with `-r`. On Frames, `dir` has its
  switches, `net view` lists the network's computers and what each shares, and `~` and the variables of the shell lead
  to the home folder. `ssh computer command` runs one command there and prints here what it said.
- **The journal:** each system keeps what happened to it, which a crash or a power cut does not erase: every start, why
  the computer went down, its services, its programs and who came in over the network. It is read as each house reads
  its own: `journalctl` and `last` on Linux, the logs under `/var` on the other Unixes, the **Event Viewer** on Frames
  and the **Console** on a Quince.
- The **terminal:** history kept **per computer**, line wrapping, the extended colour palette.
- **A program takes the glass**, all 80 by 25 of it, from the first key it reads by itself, the first place it puts the
  cursor or the first colour it chooses until it ends, over ssh as well, and gives it back as it was.
- **Tab** finishes the word the caret is in, at every prompt that takes a computer's command line: the full-screen
  consoles, a live medium's shell included, the terminal windows and panels of the desktops, a command prompt of the
  MC-DOS Shell. In an ssh session, a zone or a guest it is that system's names that are offered. A program that has the
  whole screen, or that asked for a line of its own, keeps its own Tab.
  - **What is offered** is what the computer has there and then: its commands for the first word and after a pipe, and
    what a command takes for the rest (folders alone after `cd`, files, switches, sub-commands, packages, services,
    hosts, disks, processes, items). Never something the command would refuse; where nobody can list what fits, nothing.
  - **One that fits** is written whole, a folder with its stroke and anything else with a space after it. **Several**
    share a beginning, which the first Tab writes; from there Tab goes round them and Shift+Tab goes back. Typing goes
    on from the one on the line, and Escape puts back what was typed. A name with spaces goes in quotes, and one that
    begins with a dot is offered once the dot is typed.
  - The Unix systems, Quince and MC-NET **show the names** under the line in columns while Tab goes round them, the
    chosen one marked, in four rows at most, and never in the scrollback. MC-DOS and Frames only go round them. Letters
    count as they are written on a Unix alone.
  - One press asks the machine once; going round asks it nothing.
- **Manual pages:** `help` on DOS, `man` on UNIX and FreeBSD, `info` on Linux (below).

## MC-NET and operating spaces

MC-NET has no desktop: it draws an **operating space**, a full-screen program in place of the prompt. What it brings is
the **Interactor** (Nouvell Networks), the Network Interactor full screen, with the machine's rail of headers
([Interface](interface.md)). The Interactor is a package like the others: taken out, the machine is a prompt and nothing
more; put back, it comes back. An add-on can register another operating space, a whole other way of working the network
([The API](api.md)). MC-NET doesn't open the Command Prompt in a window: the prompt is a header inside the space.

## Desktops

- Every Frames brings its desktop. On Linux, FreeBSD and UNIX, a desktop is a **package** ([Programs](programs.md)): KDE
  Plasma, GNOME and CDE from the Legacy, and Cinnamon from the Standard (CDE runs on UNIX, Solarix, PK-UX, the BSDs
  and Linux; the others on Linux and FreeBSD). Every desktop has its era's
  face: the Transition's KDE is the KDE of that time.
- They all have the same programs, with the names their system gives them: Files is Dolphin on KDE and the File Manager
  on CDE; Frames adds the Device Manager, and CDE the Workstation Info.
- **Open windows are the machine's state:** the list (program, position, size, order) lives on the server. Closing the
  monitor, changing monitor or leaving the game closes nothing; turning off, restarting or formatting clears it. Each
  program's inside asks the server for its state when it opens again.
- **The inventory band:** a program can ask for the player's real inventory under its window (the Network Interactor,
  the Pattern Studio); the slots work like a chest's.
- JEI sits beside the monitor on every monitor screen, and the frame is an exclusion area.
- Desktop effects drawn on the graphics card, and the Experience Index, are in [Hardware](hardware.md). The cursors are
  the system's, at the size of the real ones.
- **Closing nothing means losing nothing:** a window tells the machine what it holds as it changes (the pages of an
  editor, saved or not, a drawing, a letter, a request half written, a sum, a game half played, the page a browser is
  on, the code nobody saved), in at most 20,000 letters. Whoever sits down next finds it as it was left, and whoever
  looks at the monitor reads it there while it is written.
- **The Start menu** is each Frames' own. Frames 95: a short list whose folders open beside one another; Frames XP: the
  programs started the most over the blue column of places, and a window of large buttons to leave by; Frames 7: the
  same on glass, with a search at its foot; Frames 10: a list from A to Z beside tiles the player arranges, some of them
  live; Frames 11: a pane with the pinned programs, every program a press away and the files opened last; Frames 12: the
  same pane, asking Autopilot. Up to Frames 10 the programs stand in the folders their setup put them in, and one just
  installed is marked until somebody starts it.
- **The taskbar** keeps one button a program from Frames XP on. Pressed or rested on, that of a program with several
  windows shows them: by their titles up to XP, and by their pictures from Frames 7 on.
- **A file's menu** on Frames 11 has what is done most to it, cutting, copying, renaming, deleting, beside one another at
  its head.
- **GNOME, Plasma and Cinnamon** have, from the Standard on, the shells of their own years, each unlike the others:
  - GNOME: a bar along the top with the clock in its middle and the calendar and the notices under it, quick settings at
    its right, and **Activities**, which spreads the windows over the desks, with a search and every program behind its
    grid;
  - Plasma: a panel that floats from the Advanced on, **Kickoff** with its favourites, its places and its search, the
    windows' names on the panel and four desks beside them;
  - Cinnamon: the panel and the menu of Mint, with its categories, and a clock on the desk;
  - each distribution brings its own wallpaper and mark, and each desktop its own **themes**, light, dark and in other
    colours, picked in its own settings;
  - their file managers have a face each: GNOME's Files with its path in the bar and Starred, Dolphin with its places,
    its split and its information, Nemo with its tree and its status;
  - before the Standard the three have the looks of those years: GNOME 1 and 2 with two panels, KDE 1 to 3 with their
    big K, Cinnamon's not yet there.
- A double click on a window's title fills the desktop with it, and the right button there opens the window's menu.
- **Settings:** personalising (wallpaper, accent colour, light or dark theme, clock, taskbar), system, network (shares,
  remote programs, the address), disks, display, programs (uninstall), sound (volume and system sounds), updates and
  users. The same subjects everywhere, and no two systems find them the same way:
  - Frames 95: a **Control Panel** of icons, each opening a window of tabs of its own, whose changes wait for OK or
    Apply; Frames XP: the same by category, with its tasks beside; Frames 7: the glass Control Panel, viewed by category
    or by icons; Frames 10: Settings as tiles, then a page of two columns; Frames 11: a list beside cards; Frames 12: a
    home page that tells how the machine is, with Autopilot's switch, and icons of its own;
  - GNOME: a list beside one page; KDE: System Settings, a list of icons whose changes wait for Apply; Cinnamon: a
    window of small icons by section, and a **Themes** page; CDE: the Style Manager;
  - Quince OS 9: **Control Panels**, small windows whose changes are made at once; Quince OS X: System Preferences, rows
    of icons; quinceOS: System Settings, a list beside a page;
  - Droidix: tiles that light up; ChromoOS: one long page, with About and Powerwash;
  - a picture of the player's own, one drawn in Paint for example, hangs as the wallpaper from the page itself; Frames
    95 and Quince OS 9 also have small **patterns** that repeat;
  - **System Properties** (Frames) is a window of tabs in its system's own look, with remote access among them.
- **Notices** come as each system gave them. Frames 95, CDE, OpenWindows and the classic Quinces had nothing that went by
  itself: they say it in a window, and wait. Frames XP has its yellow balloon and Frames 7 a white one, over the status
  area; Frames 10 a dark toast with Open and Dismiss; Frames 11 a card; Frames 12 a pane; GNOME a slip under its clock;
  Plasma one over the end of its panel with the line of how long it stays; Cinnamon a dark one in the upper corner; Quince
  OS X a dark slip under its menu bar; Droidix a pane down from the hour.
- **The text editor** is each system's own, one program underneath, so a page written in one opens in any other:
  - **Notepad** on every Frames, as it was in its year: File, Edit, Search and Help and no line under the page on 95;
    Format and View, with the line and the column, from XP to 10; tabs in the title bar, a gear and a search that hangs
    over the page on 11 and 12. Up to 10 it has one page to a window, and asks before another takes its place;
  - GNOME's **Text Editor**, with no menus but the one under its three lines; **Kate**, with its tools down the side,
    marks beside the lines changed and those saved, and the whole text small at its right; **xed** and its painted bar;
    CDE's **Text Editor**, one page on cream paper, with Find/Change; the desks without one of theirs have a plain one;
  - **SimpleText** (the classic Quince systems) and **TextPad** (Quince OS X on) write letters of another face, size,
    colour or style and paragraphs to either side, their menus at the top of the screen. Such a page is saved as
    **.rtf**, Rich Text; a .txt keeps the letters alone. An editor of plain text opens a .rtf, shows its words and keeps
    its styles when it saves it. SimpleText's Sound menu reads the page aloud.
- **Device Manager** (Frames): the machine's hardware and each port it has, what is linked to each, what is free, and a
  device turned off or on again.
- Each desktop's **Task Manager**: [Interface](interface.md).

## Help

Every computer reads the series' manuals (the Technical Reference, the Guide to Operations and the Plant Drawings, the
same entries the books print, in the game's language, [Manuals](manuals.md)) beside the manual pages of its commands, in
its system's form:

| System | Help |
| --- | --- |
| Frames 95 | Help Topics: Contents, Index and Find |
| Frames XP | the Help and Support Center |
| Frames 7 | Help and Support, with Search Help and Browse Help |
| Frames 10 and 11 | Get Help: a search, the books and the page |
| KDE Plasma | the Help Center |
| GNOME, Cinnamon | Help, with no tree: each page lists what it has |
| CDE | the Help Viewer |
| MC-DOS, MC-NET | `help`, full screen in the sixteen colours |
| Linux (shell) | `info`, with nodes and menus |
| UNIX, FreeBSD | `man <topic>`, like a page of section 7 |

A topic is called by the last part of its id or by its title; the search finds the entries with all the words, and the
commands that have them in their name or summary.

## Memory and crashes

A program holds what it declares on a Legacy machine, a sixteenth of that on a Vintage one, twice on a Transition, 4
times on a Standard, 8 on an Advanced and 16 on an Exa, each era twice the last past that. The machines' memories grow
faster than that, so a later machine holds more programs at once than an earlier one. A program that declares nothing
holds 48 MB on a Legacy machine, a tool the system ships 16, a service 24, a desktop 64. The numbers are estimates, to
tune in play.

When a program needs more than is free, each system answers as its real one did:

- **Frames** goes down, whatever asked: a window, a program started at the prompt, a service. Frames 95, with no memory
  protection, at once; XP, 7, 10 and 11 first warn with a balloon (*Low on memory*) once what is promised (the memory
  and the page file) passes nine tenths,
  naming the three programs that hold the most, and go down on the program that doesn't fit. Each edition has its own
  page: the fatal exception of 95, the STOP screen of XP and 7, the sad face of 10 and 11 with a real scannable code and
  the stop code (`MEMORY_MANAGEMENT`).
- **Linux, FreeBSD and UNIX** let the program in and their kernel's out-of-memory killer ends what holds the most (a
  window, a program, a service; of equals, the latest), until everything fits, each logged in the kernel's own words
  (`Out of memory: Killed process 1234 (calc)` on Linux, `pid 1234 (calc), jid 0, uid 0, was killed: out of swap space`
  on FreeBSD, `NOTICE: out of memory: process 1234 (calc) killed` on UNIX), printed on the console and kept for `dmesg`.
  A desktop closes the window that went with a balloon (*Out of memory*); a program ended in front of a terminal leaves
  the shell's `Killed`; a service ended stays down until the machine starts over (a Mainframe's network engine,
  Automation Engine and Mirror included). Only when nothing is left to end does the kernel panic.
- **MC-DOS and MC-NET** refuse the program and say why.

A crash is the machine's, not the screen's: the page is on every monitor showing the machine, nothing typed or clicked
reaches anything, everything the machine ran dies, and once the page has stood its time the machine starts over from its
self-test into an empty session (FreeBSD's countdown stops on a key, and the next key reboots). A **red page** is a
fault of the hardware: a memory module, an expansion card or the system's disk taken out of a running machine (the
hot-swap bays excepted, they are made for it); Linux and FreeBSD panic on a machine check and UNIX on a memory parity
error. A machine left whole starts over; one left with no computer goes dark. The processor, the board or the power
supply taken out switch it off at once, with no page.

`ps` on a Unix lists the system's own processes before the programs: its first process at number 1 (systemd on the
distributions that start it, init on Gentoo, FreeBSD and UNIX) and each running service at a number it keeps; the
programs are numbered from 1000, on every system. `kill` takes a signal (`-9`, `-KILL`, `-s KILL`; TERM when none); a
signal to a service stops it until the machine starts over, and one to process 1 ends init: the kernel panics
(*Attempted to kill init!* on Linux, *Going nowhere without my init!* on FreeBSD, *init died* on UNIX). On a real Linux
the kernel ignores a kill of init from the system; here it is what it would do if it didn't, by choice.

## Special cases

- **The Mainframe needs a system** to orchestrate (above). The smallest systems (MC-DOS, MC-NET) are cheap and quick to
  install: a ritual, not a wall. The network engine is a program of that system ([Operations](operations.md)).
- **Rack servers** install a real system on the disk in their bay (MC-NET, any Linux, FreeBSD or a Frames), every bay
  with its own POST, boot manager and installer; they are reached through a monitor (with a KVM Switch on a rack with
  several machines) or through the Cluster Management Computer ([Servers and racks](servers-and-racks.md)). Each
  follows its system's rule when it runs short, as every computer does, on its own: the crash pages, the out-of-memory
  killer, `ps`, `kill` and `dmesg`; a service ended on a server stops serving the network until that server starts
  over. Its drive bays are hot-swap, so only a crash of its system brings a server down onto a page.
- **Appliances** (the Server Router, the switches) only have firmware.
- The registries of kernels, systems, desktops and operating spaces are open to add-ons ([The API](api.md)).

## The firmware, the systems that came with Carbon, and the red page

- **More triggers of the red page,** on every computer and rack server: a thermal trip, a failing power supply, unstable
  power ([Temperature](temperature.md), [Power](power.md)). On Frames each has its stop code: the heat
  `MACHINE_CHECK_EXCEPTION` on XP and `WHEA_UNCORRECTABLE_ERROR` from 7 on, a failing power supply and unstable power
  `INTERNAL_POWER_ERROR`; on 10 and 11 the page's *What failed* names the part or the cause.
- **The firmware lives on the motherboard.** A board made in survival comes out with no firmware, and a computer with a
  blank board powers its fans and nothing more, its monitor with no signal; the Preinstaller writes the firmware of the
  board's era onto it ([Survival](survival.md)).
- **Network boot from the Mirror.** From the Legacy, the firmware's setup can boot from the network (PXE); from the
  Standard, UEFI boots over HTTP. No Vintage board can but Sun's, whose firmware did from the first: it lists the
  network last in its boot sequence and goes straight to the JumpStart server that names the machine. On a network
  whose Mirror Server holds boot images, the firmware lists the systems it has, the players' own included, and boots
  the installer of the one chosen; the install then runs as from a medium. The BIOS's boot page gains a Network (PXE)
  entry, with the board's PXE agent and the Mirror's menu in the BIOS's blue; UEFI's Boot Manager an HTTP Boot
  entry that opens the Mirror's list on the firmware's page, with INSTALL. The list shows only what the machine runs
  (its era and its processor), each system with its house, the players' with their author and "community", and Boot
  from the local disk last. The entry is always there: with no Mirror on the network it says *No Mirror answered on
  the network* and goes back to the firmware ([Programs](programs.md)).
- **Systems and desktops written by players**, in Σ or Σ#, through the `System.OS` namespace
  ([Systems written by players](player-systems.md)).
- **OpenBSD:** the proactively secure Unix, by the Blowfish Project, at version 7.5 (fixed), from
  the Legacy, on a kernel of its own (`openbsd`), booting to the terminal, 1,024 MB of disk and 12 of memory,
  packages with `pkg_add` and the ports. Its mark is Puffy, which its `screenfetch` draws, and one sea wallpaper
  serves every desktop it takes.
  - Its installer is the real one, questions and answers at the terminal: *(I)nstall, (U)pgrade, (A)utoinstall or
    (S)hell?*, sshd, X, the disk (`wd0` on IDE disks, `sd0` on SATA) and the sets; the questions that change nothing in
    the game (the host name, the network, the password, the time zone, the user) come already answered, (`bsd`,
    `bsd.rd`, `base`, `comp`, `man`), from the medium or from the Mirror over the network. Leaving a set out only saves
    its room on the disk, but `man` and `comp` take their commands with them.
  - It boots through `boot>`, waiting five seconds with no count shown: any key stops the wait, and Enter or `boot`
    starts. It shows its own lines (*Automatic boot in progress: starting file system checks*, *starting network
    daemons*), greets with *Welcome to OpenBSD: The proactively secure Unix-like operating system* and runs `ksh`, its
    prompt the host name and `#`.
  - Secure by default: a service installed comes switched off and is switched on with `rcctl enable`, and with a
    desktop installed it still starts at the terminal until `rcctl enable xenodm`. `pf`, `pflogd` and `syslogd`
    belong to the base system: always on, they refuse `disable`; `cron` and `sshd` are the machine's own switches, and
    the Mainframe's services stay out of `rcctl`. It has `doas`, and `syspatch` is how the system shows the update
    badge for itself ([Programs](programs.md)). The login is `player` until accounts come ([Security](security.md)).
  - Its panic stops in the kernel debugger, at `ddb>`: the machine waits until the player types `boot reboot`, with
    `trace`, `ps` and `show panic` there too.
  - Its memory follows the Unix family's rule, with OpenBSD's own line; it takes the desktop packages FreeBSD takes.
  - With security, it is the system of the network's defence: `pf` is the network's firewall, OpenBSD machines are
    the hardest to attack, and `pledge` and `unveil` restrict what a program may do; designed with security.
- **Linux Mint:** from the Standard (the era of the mod's Cinnamon), on the `linux` kernel, the one
  distribution that boots to its desktop, Cinnamon; 12,288 MB of disk and 64 of memory. Its medium boots a live
  desktop, which writes nothing to the disk, with *Install Linux Mint* on it: the guided installer, in five screens
  (the installation type, the divider beside another system, who you are, the copy, the end), with no language,
  keyboard or time zone to ask. Mint goes on ext4 with a swap as big as the memory, beside another system by
  shrinking its partition with the divider, and its password waits for the accounts; the name shown is the player's,
  the user `player`. **Something else** is a table of the disks to make, change and delete partitions on, and to put
  the system and its folders on them ([Storage devices](storage-devices.md)). Packages through `apt`, the
  store, and two programs of its own, by Spearmint Linux: the **Software Manager**, Mint's store on the Mirror's
  catalogue, by Mint's categories with Network and Desktops, with no ratings, a featured row and the newest
  arrivals; and the **Update Manager**, which applies a program at once and the desktop the next time it starts, its
  shield on the panel only when there are updates ([Programs](programs.md)).
- **ChromoOS:** Doodle's, in the manner of Google's ChromeOS, from the Standard, on the `linux` kernel, on x86-64 and
  ARM64; 6,144 MB of disk and 768 of memory, the lightest system of its time with a desktop. It is what a Chromobook is
  made for ([New parts](new-parts.md)) and, as **ChromoOS Flex**, it goes on any PC that meets the era:
  - Its desktop is a **shelf** along the foot, with the launcher at its left, the pinned and the open apps on it and
    the status at its right. The **launcher** is a search over pages of apps; the **quick settings** rise from the
    status, with the network, Do not disturb, the volume, the brightness, the memory in use and a notebook's battery.
    Everything on them is the computer's own: what the mod has no data for is not shown.
  - It wears the face of the machine's era, as the real one changed: a dark, clear shelf with the apps beside the
    launcher on the Standard; a pale one with them in its middle on the Advanced; a dark one, dark windows and the hour
    large over the wallpaper on the Exa. Each has a wallpaper of its own. It comes up behind Doodle's round mark, then
    signs the player in over that wallpaper by itself, until the accounts come.
  - Its browser is Chromo, and its Terminal is a Debian's, with `bash` and `apt`: the **Linux development
    environment**. It starts its own desktop whatever else is installed, so `apt` offers no other.
  - **Flex's installer** asks everything on one page: whether to put it on this PC or **try it first**, which runs it
    from its medium as Linux Mint's live desktop does, on which disk, and the computer's name. A disk that holds
    something asks before it is erased. A disk that already has ChromoOS is offered to be **recovered** instead: the
    system is written again and its files stay.
  - **Verified Boot:** it looks at its own files as it starts and puts back the ones that are gone, saying "ChromoOS is
    repairing itself. Please wait." while it does. The player's files, and those of the programs installed, are never
    touched. It starts from its kernel, so with the kernel gone the machine stops at a page of the system's own,
    "ChromoOS is missing or damaged.", and is recovered from a medium. It brings no boot manager.
  - **Powerwash**, in the About page of its Settings, takes every file, program and setting off the disk it runs from and
    leaves the system as new, after asking once more. The items stored on the disk stay, since they are no file of
    anybody's. It is refused from a live session, during an install and on a disk another system shares.
- **The portable devices' mobile systems** ([Wireless](wireless.md)): real systems, from the factory, with no installer,
  parodies of the real ones, with their own catalogue's apps and the Mirror's store: Midsoft's **Frames Pocket** on the
  PDAs, **qOS** on Quince's phones and tablets, and **Droidix**, open and on the Linux kernel, on the other makers'.
  With them comes the **third family of systems and hardware**, next to Frames and Linux: **Quince**, in the manner of
  Apple, with its computers, servers and Mainframe, its phones and tablets, its systems (the Quince System, Quince OS 9,
  Quince OS X, Quince OS X Server, quinceOS and qOS) and the instruction sets they bring (68k, PowerPC, ARM64)
  ([Quince](quince.md)). The classic Quince systems have no prompt, as the real ones had none.

## The later systems and the missing pieces

- **The web of the world**: addresses, names, ports, HTTP, the browsers of every era, Midsoft Blazar and
  the sites, the firewall of every system and the network tools ([The Internet of the world](internet.md)). Services
  start at boot and restart when they fall (systemd, Services, rc.d).
- **The new systems**, each at its real date ([Eras](eras.md)):
  - **Frames 12** (Exa), the agentic Frames: its shell has **Autopilot**, Midsoft's assistant with a chat, the one
    exception to "no assistant in J's Computers", answering with Midsoft's own small model on the neural processor
    from what the game knows, acting inside the computer and asking before it changes files; with J's Agents installed
    it may hand a question to the player's own provider. Frames 12 asks for a neural processor: without a strong one,
    its shell runs its basic look. Its own icons, Start, File Explorer and Settings; it comes up behind its four panes,
    lit one after another with circles going out from them, and then signs in as Frames 10 does. Its **installer** is one
    card in four steps, each disk drawn as a bar cut where its partitions are, and says at once whether Autopilot will
    work; its **File Explorer** opens on icons, shows pictures by themselves and the way to the folder under its name,
    and has a pane in which Autopilot says what the chosen file is, from what it reads in it; **Start** takes a
    program's name or a question, suggests one thing to do now and keeps the last files; menus have small pictures; the
    copy, the volume and the notices are panes of the same kind, light or dark;
  - **Droidix for PCs** (Exa), Doodle's desktop system, the same apps as the Droidix phones and tablets, from the one
    Droidix Store, coming up as they do, the light running through its name, and asking who comes at every start. It
    is plain and flat: solid panes, one accent colour of the player's choosing, icons that are one white shape on a
    coloured round, a painted sunset behind; light as it comes, dark for whoever wants it. A thin line along the top has
    the hour and the machine's signs, and both open one pane with the quick settings, the volume, the brightness, what
    is playing and the notices. A bar at the foot has the button of the apps, a search, the apps kept there and the
    open ones, and the button that spreads every window under the desks. The desk has the hour written large and
    **widgets**, flat cards that tell the weather, how many machines of the network are up, how a craft goes and, for
    whoever wants it, which machine is the hottest, each moved about, taken off and put back; its files lie at the
    right and its apps in the **drawer**, whose search covers apps, Settings, files, the Store and the web at once and
    whose foot locks, restarts or turns off. A window's icon opens its menu (halves, full screen, over the others,
    another of it). A message is answered from its notice. It has no prompt. **Your phone** puts the Droidix phone the player carries on the screen, live
    and worked with the mouse and the keys, wherever in the inventory it is; beside it are the player's messages, the
    phone's pictures (kept on the computer with a click), its files and its apps, and a file let go over the window
    goes to the phone: a song to its music, a picture to its gallery, a package to its files, a text to its notes. A
    locked phone gives and takes nothing until it is unlocked there. What needs a phone (camera, maps, clock, alerts,
    prospecting) is opened on the phone's own screen. Its installer asks the computer's name and the disk, on a pane
    over its own desk, says what goes before it erases a disk that holds something, keeps the system that is there when
    there is room beside it, and starts by itself when its ring is full;
  - **quinceOS 30**, the Quince's Exa system ([Quince](quince.md));
  - **NixOS** (Transition, its real first releases of 2006): immutable and declarative, the whole machine in one file,
    its generations listed at boot to roll back to ([NixOS](nixos.md));
  - **CachyOS** (Advanced): Arch-based, KDE by default; its packages, built for the newer x86-64 levels (v3 and v4),
    run faster on processors that have them and refuse an older one;
  - **Solarix**, Sun Mesosystems' (Solaris), one version an era: Solarix 2 (Vintage, OpenWindows with its banner, then
    CDE), 8 and 9 (Legacy, CDE), 10 (Transition: ZFS, DTrace, Zones, the GNOME 2 desktop), 11 and 11.4 (Standard and
    Advanced, the last, still supported), **Prophet Solarix** from 11 on, after Prophet bought Sun in 2010; it runs on
    SPARC and on x86, as Solaris x86 did, and `uname` answers SolOS;
  - **NetBSD** (Legacy), a terminal system as the other BSDs, its real mark **"Of course it runs NetBSD"**: it runs on
    every instruction set of the mod (x86, x86-64, the old Quince's PowerPC and 68k, Sun's SPARC, 32 and 64-bit ARM,
    the Exa's), the one system that brings any old or odd machine to life; one install medium carries a port for every
    instruction set, and the installer finds the machine's. Its pkgsrc builds from source on any of them, slower than
    a ready package; `startx` opens CTWM, its window manager, as a package, which has no loading screen: after the
    system's lines comes X's woven root with its pointer, then CTWM's own two panels. Its house is the Flagstaff
    Foundation;
  - **PK-UX**, Pakard's UNIX, one version an era (11i v1.5 and v2 in the Legacy, v3 from the Transition), with CDE in
    Pakard's palette; an Itanic also runs Frames' Itanium editions (XP 64-bit, Server 2003 and 2008) and the Linux
    distributions that had an IA-64 build (Debian Circle's and Red Cap's). The two servers share the programs of XP and
    of Frames 7 and wear a dress of their own, grey and dark, with the system's name in the corner. Server 2003 opens on
    **Manage Your Server**, the roles the machine has (from the engines, services, shared folders and programs put in as
    services on it, never switched on by hand), each with a way to what looks after it; Server 2008 on **Initial
    Configuration Tasks**, what a new server needs and how each thing is set now. Server 2003's setup goes from XP's blue
    pages to graphical ones of its own;
  - **NonStop OS** is put on from its console, System Generation: the volume that becomes `$SYSTEM`, the node's name, and
    each step told for both processors while the two halves of the mirrored volume fill.
- **Frames' two shells**: the Frames with Megashell (7 and 10 as well as 11) also have the Command Prompt beside it,
  with their two kinds of script (batch files and Megashell's own) and the compatibility between them (Megashell runs a
  batch file through the Command Prompt); `diskmgmt.msc`, `taskmgr` and the like open their program from the prompt.
- **Frames' missing pieces**: the Win+X menu on Start's right click (10 and 11); a Format dialog in This PC's drive
  menu, which works with every file system; Frames 95's "Shut Down Windows" dialog (shut down, restart, restart in
  MS-DOS mode, log on as another user), its Printers folder and its "Please insert a disk".
- **Linux's missing pieces**: Mint's installer with its "Something else" partitioner; pulling the stick out of a live
  session takes the live system's root away, as on a real one (I/O errors, then the panic page asking for a restart;
  an install under way leaves a disk that does not boot); the distribution's greeter when more
  than one desktop is installed (LightDM on Mint, GDM on Ubuntu, Fedora and Debian, SDDM on KDE), with its session menu
  and the choice remembered; GNOME Files' Starred; Nemo's compact view.
- **Each system's background crowd of processes** and the task managers that show it ([Interface](interface.md)).
- **Frames' translator for x86 programs on ARM**, Refract ([Hardware](hardware.md)).

## To build

- **Accounts and passwords:** every system has real user accounts and its `passwd`; with a directory on the network, the
  login is the network's ([Security](security.md)).
