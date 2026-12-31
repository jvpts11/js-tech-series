# Programs

Programs, the houses that make them, how they are installed, package managers and the Mirror, and backups. The languages
programs are written in are in [Σ and Σ#](sigma.md); the systems they run on in
[Operating systems](operating-systems.md).

## What a program is

Programs are **optional**. Nothing is needed to run a network: they are there for convenience, to see and handle the
network, and for extra features. They are real software, installed on disk and run by the operating system.

A program takes **no** orchestration capacity from Operations. What it spends:

- **Disk:** its size, on the disk it was installed on.
- **Memory:** the memory it holds while it runs, in the same memory ledger that weighs the system, the services, the
  open windows and the Σ# processes ([Hardware](hardware.md)).
- **Video memory:** graphical windows and programs that draw (Paint).
- **Instructions:** a Σ# program spends the machine's instruction credits ([Σ and Σ#](sigma.md)).

What a program holds grows with the era of the machine it runs on, and a computer that hasn't the memory for it answers
as its system does: Frames goes down, Linux, FreeBSD and UNIX end what holds the most, MC-DOS and MC-NET refuse it
([Operating systems](operating-systems.md)).

What decides whether a program installs on a machine:

- the **system** (the platform: MC-DOS, MC-NET, Frames, Linux, FreeBSD, UNIX);
- the **machine** (the host scope: any, Mainframe, rack server, Crafting Computer, Cluster Management Computer, Personal
  Computer);
- the version of Frames, when the program asks for one (Frames XP or newer, for example); the other systems have no such
  ladder;
- the minimum hardware **era**, when the program declares one;
- the room on the disk;
- what it needs from the network: the network engines' studios only open with their engine running on the Mainframe, at
  a minimum version ([Operations](operations.md)).

## Media and installing

Every program has the **era** it was written in. The era decides the installer's medium and the year on its banner,
never where it installs ([Eras](eras.md)): Vintage on floppy disk, Legacy on CD, Transition on DVD, Standard on DVD (and
services on a USB stick), Advanced on Blu-ray (and services on a USB stick). Media and drives are in
[Storage devices](storage-devices.md) and [Peripherals](peripherals.md).

The installer is a medium that **projects** the package's files: it opens like an ordinary disk, lists its files, and is
locked (nothing is written to it or deleted from it). Its tooltip gives the package, the house and the requirements.
Installing runs the program's setup from Files, in the system's style. The installation media are in each era's creative
tab, next to the programs.

There are always **two** ways to install:

- from the **medium**, in a drive linked to the computer;
- from the network's **Mirror** (below), with the system's package manager, without a medium.

MC-DOS, MC-NET and UNIX System V only install from media. The physical medium stays the way in at the start of the game,
before the network has a Mirror.

## The catalogue

**One registry.** Every program is an entry of the program registry: its id, command, name and description in English
(translatable), whether it comes with the system, its platforms, its minimum processor, video memory and disk, its kind,
its minimum Frames version, its host scope, its icon, its minimum era, the era it was written in, its house, the memory
it holds and what it needs (a network engine at a version). Everything comes from the registry: the translation key, the
installation medium in the creative tab, the Mirror's package, the desktop launcher, the program's page and the locks by
system, machine, version and hardware. An add-on registers its programs in the same registry ([The API](api.md)).

**Kinds:** a **program** (opens windows), a **service** (no window, in the background), a **hybrid** (a service with a
panel where there is a desktop), a **desktop** (a graphical environment that turns a terminal Linux or FreeBSD into a
desktop), an **operating space** (what a network system draws on the screen instead of a prompt; MC-NET brings the
Interactor) and a **network engine** (the software that plans the network's work, [Operations](operations.md)).

### What comes with the system

These aren't installed. "Desktops" are Frames and the Linux, FreeBSD and UNIX systems with a graphical environment, and
each environment gives them its own names.

| Program | Command | Systems | Machine |
| --- | --- | --- | --- |
| Network | `network` | desktops | any |
| This PC | `thispc` | Frames, Linux, FreeBSD | any |
| Disks | `disks` | Linux | any |
| Workstation Info | `dtwsinfo` | UNIX, FreeBSD, Linux | any |
| Help | `helpview` | desktops | any |
| Settings | `settings` | desktops | any |
| Files | `files` | desktops | any |
| Editor | `editor` | desktops | any |
| Command Prompt | `cmd` | all but MC-NET | any |
| System Monitor | `sysmon` | desktops | any |
| Calculator | `calc` | desktops | any |
| Network Manager | `netmgr` | desktops | Mainframe |
| Task Manager | `taskmgr` | desktops | any |
| Device Manager | `devmgmt` | Frames | any |
| vi | `vi` | FreeBSD, UNIX | any |
| ee | `ee` | FreeBSD | any |

The Task Manager is not on the desktop or in the menu: it opens from the panel, as it always has
([Interface](interface.md)). Help reads the series' manuals and the machine's manual pages
([Operating systems](operating-systems.md)).

### What can be installed

The era is the one the program was written in, with the minimum hardware era in brackets when the program declares one;
without it, the system's lock applies. Memory and disk figures are estimates.

| Program | House | Kind | Era (from) | Memory MB | Disk MB | Systems | Machine |
| --- | --- | --- | --- | ---: | ---: | --- | --- |
| IQL Server Management Studio | Midsoft | program | Standard (Legacy) | 128 | 128 | desktops; Frames XP+ | any |
| Midsoft IQL Server | Midsoft | engine | Legacy | 24 | 32 | all | Mainframe |
| NextgreIQL | Nextgre | engine | Legacy | 48 | 32 | all | Mainframe |
| Prophet YourIQL | Prophet | engine | Legacy | 32 | 32 | all | Mainframe |
| Prophet Reactive Console | Prophet | program | Standard (Legacy) | 64 | 96 | desktops; Frames XP+ | any |
| Nextgre Planner Studio | Nextgre | program | Standard (Legacy) | 96 | 96 | desktops; Frames XP+ | any |
| YourIQL Workbench | Prophet | program | Standard (Transition) | 112 | 128 | desktops; Frames XP+ | any |
| Crafting Manager | Autodeck | program | Legacy | 32 | 128 | desktops; Frames XP+ | Crafting Computer |
| Pattern Studio | Autodeck | program | Legacy | 24 | 96 | desktops; Frames XP+ | any |
| Workshop | Autodeck | program | Legacy | 16 | 64 | desktops; Frames XP+ | Personal Computer |
| Cluster Manager | JSC Technologies | program | Standard | 96 | 96 | desktops; Frames XP+ | Cluster Management Computer |
| Gateway Manager | JSC Technologies | program | Legacy | 32 | 96 | desktops; Frames XP+ | any |
| Minesweeper | Midsoft | program | Vintage | 1 | 16 | desktops | any |
| Solitaire | Midsoft | program | Vintage | 1 | 16 | desktops | any |
| Snake | Midsoft | program | Vintage | 1 | 8 | desktops | any |
| 67ark | Vaultis | program | Legacy | 16 | 24 | desktops | any |
| Paint | Bellwether Labs | program | Legacy | 32 | 48 | desktops | any |
| Visual Paradox | JSC Technologies | program | Standard (Legacy) | 96 | 96 | desktops; Frames XP+ | any |
| Soundfoundry | Voidsoft | program | Legacy | 16 | 4 | desktops but CDE | any |
| Exceed | Midsoft | program | Standard | 64 | 64 | desktops; Frames XP+ | any |
| Messenger Service | Midsoft | service | Standard | 8 | 48 | all; Frames XP+ | server |
| Midsoft Messenger | Midsoft | program | Standard | 32 | 48 | desktops | any |
| KnotHub | Daylight Foundation | service | Standard | 16 | 64 | all; Frames XP+ | server |
| Knot | Daylight Foundation | program | Standard | 32 | 48 | desktops; Frames XP+ | any |
| Soundfoundry Server | Voidsoft | service | Standard | 16 | 32 | all | server |
| Storage Insights | Vaultis | program | Standard | 64 | 64 | desktops; Frames XP+ | any |
| Craft Planner | Autodeck | program | Standard | 64 | 64 | desktops; Frames XP+ | any |
| Automation Engine | Red Cap | service | Legacy | 64 | 32 | all; Frames XP+ | Mainframe |
| Automation Manager | Red Cap | program | Legacy | 96 | 64 | desktops but CDE; Frames XP+ | any |
| Predictive Cache | Vaultis | service | Standard | 128 | 32 | all | server |
| Load Balancer | JSC Technologies | service | Legacy | 16 | 32 | all | server |
| Integrity Monitor | Vaultis | service | Standard | 32 | 32 | all | server |
| Remote Control | Midsoft | program | Standard | 48 | 48 | desktops; Frames XP+ | any |
| Mirror Server | JSC Technologies | program and service | Legacy | 64 | 128 | Linux, Frames, the BSDs, Solarix | any |
| screenfetch | Arch Collective | program | Legacy | 1 | 4 | Frames, Linux, FreeBSD | any |
| Σ# Compiler | Sigma Foundation | program | Legacy | 16 | 8 | all; Frames XP+ | any |
| Σ Compiler | Sigma Foundation | program | Vintage | 2 | 4 | all | any |
| Sigma Runtime | Sigma Foundation | service | Legacy | 24 | 12 | all; Frames XP+ | any |
| Virtual Studio | Midsoft | program | Standard (Legacy) | 256 | 512 | Frames XP+ | any |
| Virtual Studio Code | Midsoft | program | Standard (Legacy) | 48 | 128 | desktops but CDE; Frames XP+ | any |
| Exposure | Daylight Foundation | program | Legacy | 64 | 192 | desktops but CDE; Frames XP+ | any |
| Vim | (the system's) | program | Vintage | 4 | 8 | all | any |
| Emacs | (the system's) | program | Vintage | 12 | 24 | all | any |
| KDE Plasma | KDE Guild | desktop | Legacy | 224 | 256 | Linux, FreeBSD | any |
| GNOME | GNOME Trust | desktop | Legacy | 256 | 192 | Linux, FreeBSD | any |
| Cinnamon | Spearmint Linux | desktop | Standard | 160 | 160 | Linux, FreeBSD | any |
| CDE | Open Desk Consortium | desktop | Vintage | 16 | 32 | UNIX, FreeBSD, Linux | any |
| Interactor | Nouvell Networks | operating space | Vintage | 1 | 2 | MC-NET | any |

What each one does is in its description in the registry and on the page of its subject: the engines and their studios
in [Operations](operations.md); the Crafting Manager, the Pattern Studio, the Craft Planner and the Workshop in
[Autocrafting](autocrafting.md) and [Peripherals](peripherals.md); the Cluster Manager in
[Servers and racks](servers-and-racks.md); the Gateway Manager in [Peripherals](peripherals.md); the Network Manager and
the Storage Insights in [Interface](interface.md); Soundfoundry in [Sound](sound.md); the server services in
[Servers and racks](servers-and-racks.md) and [Storage](storage.md); the editors and the Σ# toolchain in
[Σ and Σ#](sigma.md). The rest:

- **Automation Engine** and **Automation Manager** (Red Cap): the Mainframe's service that keeps the network's jobs and
  fires them on time, and the window that writes and watches them.
- **Midsoft Messenger** and **Messenger Service:** accounts, friends and conversations on the network, two people at a
  time or in rooms. The service lives on a server; it grows on disk with what it keeps and in memory with whoever has the
  messenger open (below).
- **Knot** and **KnotHub** (Daylight Foundation): version control as Git's, with the history in the folder itself
  (`.knot`), so it works with no network. Commits, branches, merges with their conflicts settled place by place,
  remotes, tags, fetch, push and pull, at the prompt (`knot`) and in Knot's window, which draws the branches. KnotHub
  is a service on a server whose site is opened in a browser: repositories, public or private, with who may write in
  each, their files and commits, issues, merges asked for, releases (one with a `package.cpk` can go to the network's
  Mirror) and a profile a player. What a repository's people are is their game names. A KnotHub on a network federated
  with this one is reached as its items are: reading it needs its port to grant seeing, and pushing to it, sending.
- **YourIQL Workbench** (Prophet): YourIQL's own studio, from the Transition on. Queries with their rows in a grid whose
  cells are edited in place when they are rows of one table with its key, users and status, export and import as
  scripts, and models: a database's tables drawn with what each references, kept in a `.mwb` file. A model sent to the
  server adds what is missing there and never changes or drops what there is.
- **Contraption Manager** (JSC): what moves and is within the network's reach: Create's contraptions and trains, the
  ships of Create Aeronautics and the Core's moving structures. It draws one from its blocks, lists what is aboard
  (computers, Redstone and Rotational Interfaces, what its hold keeps), lays them on a panel of switches, sliders and
  dials, and keeps rules (when a height, a speed, a load or another thing reaches a value, set another), which the
  Mainframe minds once a second while the thing is in reach. It never steers.
- **Nerdbench**, **3DMarc** and **Morton SysInfo** measure a machine ([Temperature](temperature.md)).
- **Exceed** (Midsoft): a spreadsheet whose cells ask the network what it stores.
- **Paint** (Bellwether Labs): an image in an indexed palette, which can also become the desktop's wallpaper. Print
  Screen copies the desktop, with Alt the front window alone, and Paint takes the copy with Control and V.
- **67ark** (Vaultis): packs files into one that weighs less, to stretch a small disk. At the prompt, as 7-Zip's
  command line: `67ark a <archive.ark> <files>` packs, adding to an archive that is there, `67ark x <archive.ark>
  [folder]` takes the files out (one already there is left as it is), and `67ark l <archive.ark>` lists them.
- **screenfetch:** the system's identity with the distribution's logo; until it is installed, the prompt answers
  "command not found", and that is how the package manager is learnt.
- **fetch** (after the terminal fetch tools of the 2020s that spin their logo): comes with every system of the
  Transition era and after, at any of its prompts. It takes the terminal and turns the system's logo in three
  dimensions, a relief of its characters with faces lit and sides darker, shaded with a ramp of characters, beside
  who is signed in and a readout (system and architecture, the machine by its board, kernel, uptime, packages, shell,
  desktop, terminal, the processors and graphics cards by name, memory and disk in use), until any key gives the
  terminal back. Running it on all of them earns The Gigalarper ([Advancements](advancements.md)).
- Games: Minesweeper, Solitaire and Snake.

## Software houses

Every piece of software has a **house**, a parody maker, shown in the installer's tooltip, on the banner and on the
program's page. A program that comes **with** the system takes the system's house (Files is Midsoft's on Frames and the
KDE Guild's on Plasma), except the network tools, which are JSC Technologies' wherever they run.

| House | What it makes |
| --- | --- |
| Midsoft | Frames, MC-DOS, MC-NET, the IQL Server, Virtual Studio |
| Nouvell Networks | the Interactor |
| JSC Technologies | the firmware, the network tools, the Mirror, the Cluster Manager |
| Autodeck | the crafting family |
| Vaultis | storage: the Storage Insights, the cache, 67ark |
| Red Cap | Fedora, automation |
| Axiomatic Ltd. | Ubuntu |
| Debian Circle | Debian |
| Arch Collective | Arch Linux, screenfetch |
| Gentoo Foundry | Gentoo |
| Daemon Foundation | FreeBSD, ee |
| Blowfish Project | OpenBSD |
| Bellwether Labs | UNIX System V, Paint |
| Open Desk Consortium | CDE |
| KDE Guild | KDE Plasma |
| GNOME Trust | GNOME |
| Spearmint Linux | Cinnamon |
| Sigma Foundation | Σ and Σ# (the compilers and the runtime) |
| Daylight Foundation | Exposure, Knot, KnotHub |
| Voidsoft | Soundfoundry |
| Nextgre | NextgreIQL and its studio |
| Prophet | Prophet YourIQL and its Workbench, the Prophet Database, its studio and its console |
| Gibbon Labs | Nerdbench |
| Futuremarc | 3DMarc |
| Pete Morton Computing | Morton SysInfo |
| Sun Mesosystems | nothing yet: a house waiting for its first software and hardware |

Hardware makers are in [Eras](eras.md).

## Remote Control

Remote Control (Midsoft, Standard, Frames XP or newer and the Linux desktops) lists the network's computers (name,
chassis, system, state) and opens the chosen one's **remote control**: the window shows that machine's screen, its
firmware, its prompt or its whole desktop if it has one, with full interaction. It is the easy way into rack servers
with no monitor ([Servers and racks](servers-and-racks.md)), with the same power as `ssh` and no command line needed.
Being on the same network is access; a computer refuses with `config remote off`. It is one switch for every way in
over the network: `ssh` is refused, Courier calls the computer unreachable, Remote Control doesn't list it, no remote
desktop opens on it, and no program of another computer runs on it. TeamPeeker is apart, as whoever has the code its
window shows gets in.

## Package managers and the Mirror

The **Mirror** of a network is its **Mirror Servers**: a program (Legacy, on Linux, Frames, the BSDs and Solarix) that
any of its computers runs, the Mainframe too, and that serves only what was brought to it. Whatever asks for a Mirror
asks them: the package managers, the ports, a system being installed by hand, the desktops a guided installer offers,
the firmware's boot over the network (the boot images they hold) and the packages and systems players publish
([Σ and Σ#](sigma.md)), into a players' repository that admits them. With none in reach, each says so. A machine asks
the Mirror Servers of its own network, and any other its sources list names by address, of a federated network too:
apt's `sources.list`, pacman's `mirrorlist`, `GENTOO_MIRRORS` in Portage's `make.conf`, pkg's repositories, `pckmgr
source` on Frames.

There is no Mirror that has everything from the start, as the Mainframe's service was: the network's software is what
its players found. So nothing a repository may hold is out of reach: every program comes on a disc of its own, and the
desktops, which come on none, are on the disc of every system of the repository, beside a share of its programs as big
as the disc.

A mirror is filled in its window or, on a server with no desktop, with `mirror` at its prompt: `status`, `upload
[repository [computer]]`, `sync [address]`, `restore` (from a complete mirror's tape), `missing <repository>` and `new
<name>`, which makes a players' repository. A lone Mainframe with Arch thus takes the Mirror Server off its disc, fills
it from the disc Arch came on, and installs a desktop from itself.

| Manager | System | Verbs |
| --- | --- | --- |
| `pckmgr` | Frames (all) | `install`, `remove`, `search`, `list [--available]`, `update` |
| `apt` | Debian, Ubuntu | `install`, `remove`, `search`, `list`, `update`, `upgrade` |
| `dnf` | Fedora | `install`, `remove`, `search`, `list`, `update`, `upgrade` |
| `pacman` | Arch Linux | `-S`, `-R`, `-Ss`, `-Q`, `-Syu` |
| `emerge` | Gentoo | `--ask`, `--unmerge`, `--search`, `--sync`, `--update @world` |
| `pkg` | FreeBSD | `install`, `delete`, `search`, `info`, `update`, `upgrade` |

Each system only has its own (there is no `apt` on Arch and no `pacman` on Ubuntu). `list --available` shows what isn't
installed and the Mirror offers. On a desktop, the result shows at once on the launchers.

**Versions.** Every program has its version, as a package manager or an About box would give it (screenfetch 3.9.1,
Exceed 12.0), written by hand; a program that gives none is 1.0. Every computer keeps the installed version of each
package, and each manager's update verb brings the out-of-date ones to the registry's version. A compiler's major
version is the version of the language it knows (sgsc 2.0 is Σ# 2). Out-of-date programs keep running; they never break
on their own.

## The programs that came with Carbon

- **Programs in survival.** Installation media are never crafted: they are found in abandoned buildings and sold by the
  Programmer, a villager whose level is the era of what it sells ([Survival](survival.md)). Media copy them and the
  Mirror serves them.
- **Systems and desktops written by players** are packages too: published to the Mirror and installed from it, or
  copied on media ([Systems written by players](player-systems.md)).
- **The "update available" badge.** Settings > Programs marks, on every desktop and in its skin, every program whose
  version on the Mirror is different from the installed one, not only newer, with *update available: 1.4 (installed
  1.3)* under its name and an Update button that installs the new version as the manager's upgrade does; the page counts
  the updates at the top. Each package manager marks them in its own list, with its real command: `apt list
  --upgradable`, `dnf check-update`, `pacman -Qu`, `emerge -pvuD @world`, `pkg version -vRL=`, `pkg_add -un`, and `keg
  outdated` on Quince's systems; on OpenBSD, `syspatch` is the badge for the system itself. Settings > Programs also
  lists the players' packages, each with Uninstall, and shows 0 or a dash for a version it doesn't know. Frames and UNIX
  System V, with no manager, have Settings alone, and Linux Mint's Update Manager follows the same rule, with its shield
  on the panel.
- **The Backup Service:** a service on a rack server (there is no backup chassis) that backs up files, settings,
  `.craft` patterns, IQL and Σ# scripts, Teracoin wallets ([Teracoin](teracoin.md)), system images and the
  network's items.
  - **Items without duplication:** a backup of items keeps what the network held. The network keeps a **ledger of
    losses** (a failure, a Defrag that gave up, a dead disk, a RAID 0 that lost a drive, a virus, a DROP), and restoring
    gives back, item by item, the lesser of what the backup holds and what the ledger lost since it, each loss once.
    What left the network, was exported or was crafted never comes back; a backup undoes a DROP.
  - It keeps backups on another server's disk, as a `.bak` in its Backups folder, or in the **Tape Library**, a 2U rack
    unit per era with ten tape slots and its card, which takes only the tapes of its era and serves the network of the
    servers in its rack ([Servers and racks](servers-and-racks.md)): cold storage, huge and slow. The tapes are items of
    their era, with their real native capacity, and on a tape an item weighs what it weighs on a disk of the tape's era:
    the reel holds 150 items, the DLT 2,560, the LTO-3 1,600, the LTO-6 10,240 and the LTO-9 73,728. A tape winds before
    it reads or writes.
  - **How many it keeps:** a backup the network can see, on a tape in a library or as a file on a drive, always stays.
    One out of sight may be on a tape in a chest or on a stick put away, so the newest of each job stay too: 30 for a
    job that writes to a drive, 256 for one that writes to tapes (four tapes of 64). Past those the oldest goes for good
    when the job runs again, or when one of its tapes is erased, and a tape or a file that names it restores nothing. No
    job deletes its files from a drive: the player does.
  - Backups run by hand or as an Automation Engine job, with the BACKUP verb (every night, for example, with the
    `clock` and `weekday` fields of WHEN). The ledger of losses counts the servers in racks.
  - **Restoring** puts files back: a system image fixes a corrupted system ([Storage](storage.md)); a restored wallet
    gives back access to its coins; items come back as above.
  - The **Backup Console** (Vaultis, Legacy, any desktop machine) is its window, in four tabs (Jobs, Back up, Restore
    and Tapes), the same pattern as the Messenger and the Messenger Service: the service lives on the rack, and the
    console sets the backups and restores them.
- **The Messenger** never reaches the game's chat: conversations stay on the network.
  - **Accounts:** an address (`kai`, seen as `kai@mesa-works.com`), a name that can change, a picture (the skin, an item or
    any picture of the computer), a password or none, and how one is: Available, Busy, Away or Not here, with a few
    words. An account with no password opens only for the player who made it. A computer remembers an account, and signs
    in by itself, for the player who asked it to and nobody else. The same account works on every computer of the
    network and on the portables.
  - **Friends** are asked for by name or address, with a few words; the one asked accepts, waits or blocks, and
    blocking is never told. Anybody of a network may write to anybody of it; between two federated networks only
    friends do, each side keeping the conversation on its own service.
  - **Rooms** are private, open to the network or open to the federated ones too. Whoever makes one owns it, lets the
    others invite or only talk, and can remove people and delete it; it passes to whoever has been there longest when
    the owner leaves. A new service starts with one open room, Everybody.
  - **Files and pictures** go to the server's disk at the network's speed and wait there until they are taken into the
    Downloads of the other computer, or turned down. Pictures show in the conversation. The service keeps the last 300
    lines of each conversation.
  - **Its looks:** each system's own day: a window for each conversation on Frames 95, XP and 7 and on Quince's, tabs
    on the Unix desktops, the list beside the conversation from Frames 10 on.
  - **At its server**, the service's window has the accounts (a new password, sending somebody out, deleting), the
    rooms, what it keeps, by its size and never by its words, and two rules: whether it asks for an account, and
    whether people of other networks may be friends. `msgsvc` does the same at the prompt (`accounts`, `rooms`,
    `passwd`, `list`, `delete N`, `delete --all`, `status`); a deleted conversation leaves every Messenger without
    notice.
  - A service from before the accounts keeps every conversation: each player finds an account of their own name, with no
    password, and those who had talked alone are friends.
- **More programs:**
  - **The Media Player** comes with every desktop system (it isn't installed), under each environment's real name:
    Media Player on Frames 95, Frames Media Player from Frames XP on, Dragon Player on KDE Plasma, Videos on
    GNOME, Celluloid on Cinnamon, Audio on CDE and the QuinceTime Player on Quince's systems ([Quince](quince.md)). It
    plays the machine's songs (Ogg Vorbis and Wave, Soundfoundry's files, only the local ones: the library and streaming
    stay Soundfoundry's) and **image sequences**, a folder of pictures from Paint or the camera played in the
    order of their names, 12 a second at first and from 1 to 20 in its options, the mod's video (CDE's Audio shows
    the picture in its wave's place). It opens from Files, whose folder menu has Play and Add to list, and follows the
    sound hardware's rules
    ([Sound](sound.md)): with no sound card it plays no recordings. Command `media`, 8 MB of memory.
  - **The Data Compressor:** a storage service on a server (Vaultis, Standard). More items per disk (+20%, an estimate)
    at the cost of a longer wait on every read (+2 ticks): good on a hard disk, debatable on an SSD, bad on NVMe, where
    it triples the wait. A trade-off for the player to decide. A compressed disk taken out of its bay can show more
    than full.
  - **Teracoin's software** ([Teracoin](teracoin.md)), by a new house, **Blockwright**: the Crypto Wallet, the Mining
    Panel, the `miner` at the prompt and the Mining Pool service; for Ethera, the Staking Pool service and the Staking
    Panel, and **Lightkeep**, Ethera's validator client at the prompt, of no house.
  - **The Defrag**, which every computer comes with ([Storage](storage.md)).
  - **The disk tools**, which every system ships: **FDISK** at the prompt on MC-DOS and Frames 95; **Disk Management**
    (and `diskpart`) on Frames XP to 11; `fdisk` on every Linux, with the **KDE Partition Manager** on KDE Plasma and
    **GNOME Disks** on GNOME and Cinnamon; `gpart` on FreeBSD, `fdisk` and `disklabel` on OpenBSD, `fdisk` on UNIX;
    **Disk Utility** on Quince OS X and quinceOS, **Drive Setup** on Quince OS 9.
    They partition, format and resize by the rules of [Storage devices](storage-devices.md), and refuse to touch the
    partition the system runs from. The table Arch's `fdisk` writes during the install is the disk's real table from
    then on.

  Their figures (estimates), as in the table above:

  | Program | House | Kind | Era (from) | Memory MB | Disk MB | Systems | Machine |
  | --- | --- | --- | --- | ---: | ---: | --- | --- |
  | Crypto Wallet | Blockwright | program | Transition | 32 | 64 | desktops | any |
  | Mining Panel | Blockwright | program | Transition | 48 | 48 | desktops | any |
  | miner | Blockwright | program | Transition | 16 | 8 | all | any |
  | Mining Pool | Blockwright | service | Transition | 32 | 32 | all | server |
  | Staking Pool | Blockwright | service | Transition | 32 | 32 | all | server |
  | Staking Panel | Blockwright | program | Transition | 48 | 48 | desktops | any |
  | Lightkeep | none | program | Transition | 16 | 24 | all | any |
  | Backup Service | Vaultis | service | Legacy | 32 | 48 | all | server |
  | Backup Console | Vaultis | program | Legacy | 32 | 48 | desktops | any |
  | Data Compressor | Vaultis | service | Standard | 64 | 32 | all | server |

  Linux Mint's Software Manager (64 MB) and Update Manager (32 MB) come with it, by Spearmint Linux
  ([Operating systems](operating-systems.md)).

## How new programs look

Every new program wears the skin of the desktop it runs on, as the others do (only Soundfoundry
has a skin of its own), and each has an approved mock before any code of its window.

## AutodeckCAD

AutodeckCAD, Autodeck's drafting program, is a professional one: its workload asks for two processors, so it installs on
a Workstation Computer of its era. It draws a structure block by block in a 3D view (J's Core's viewport), with the
blocks of the player's inventory to draw with (a click draws a copy, none spent): Block, Fill (full or hollow), Wall,
and on the picked blocks Move, Copy, Mirror, Rotate and Erase; layers with Hide above and Ghost below; Undo by action.
Every command can be typed at its command line, its points as `x,y,z` or `x,z` on the layer worked on, and a command
typed without its points asks for them, a click answering. Its bill of materials stands against the network's stock,
and Request what is short sends a CRAFT Operation for each block short. Send to projector sends the drawing to a
Structure Projector on the peripheral cable ([Peripherals](peripherals.md)). It saves `.adk` files (text, each row of
blocks as runs, the view kept), and with Create installed it exports a Create Schematic, printed by the network's
printer on an Empty Schematic from its tray (the file kept as the player's upload, as Create's Schematic Table does) or
saved to the player's own schematics folder.

It wears its era's face: on MC-DOS the whole screen in green phosphor, the drawing in wireframe with its hidden lines
removed, the screen menu down the right and the command line along the foot (`adk`); AutodeckCAD 2002 on Frames XP
(menus, toolbars, a black drawing area flat-shaded, the tool palette and the bill on the right); AutodeckCAD 2010's
light ribbon on Frames 7; the dark ribbon on Frames 10; Frames 11's flat face with its command line floating over the
drawing; and the Exa's on Frames 12, a rail of tools round a glass volume, the bill as a strip, and Assist, which reads a
sentence by rules (as Autopilot does, on the same neural processor) and drafts three variants in the stones the stock
holds most of, each priced against the stock. Simulation Studio waits for the cosmological simulator's design.

## Visual Paradox

The program of diagrams (*added 2026-12-30*). Each drawing is on a canvas in a tab of its own, with a panel beside it
about what is picked, or about the whole. It is kept as a `.vpx` file of plain text, a line for each shape and for each
thing the shape says, and handed on as a code (`VPX1-` and the same text packed), a PNG in the player's screenshots
folder, or a list on paper. What is drawn is always compared with what there is, and what is drawn and not there is
green.

- **Production.** Steps, stores and goals; the program draws the stores a plan needs and takes them off again. How many
  runs a minute each step does is worked out so that every goal is met and nothing drawn is wanting; a byproduct is used
  before more of it is made, and a loop that loses something each time round is told as never settling. A step goes by
  its recipe's time, by the mean of the last 40 runs on the network's machines, or by the player's own. A recipe of
  another mod that tells no time counts 10 seconds, and a bench half a second a run, one bench shared by all its steps.
  A free step is for what no recipe tells, and a plan may be a step of another. A goal may read its number from a table.
- **Ways** compares up to three: all of it built, what holds the plan back taken from a federated network or made by
  another recipe, and only what there is.
- **Sending** a plan puts each recipe in the Crafting Interfaces of the machines that run it, never taking one out, and
  makes a job for each goal. The network keeps the plan and looks every five seconds: a machine that joins gets its
  recipe, and jobs told to wait are made once every machine is in. Its recipes may be written as `.craft` files instead.
  **Build** tells the blocks of the machines short, down to raw materials, and has them crafted and brought.
- **Live** compares the plan with what came back from the machines in the last ten minutes and names what holds it back.
- **Automation.** When, If, Do and Tell, joined by arrows; each path to a Do or a Tell is a job
  ([Operations](operations.md)). Trying it lights the paths whose conditions hold now.
- **Network.** The machines and the runs of cable as they stand, one box a rack. What if cuts a run, at first the one
  that leaves the most machines off, and tells who falls, what stops and the shortest new run that would keep them on.
- **The server room.** Each rack from its front, its heat against what it takes away by the same arithmetic as the
  cabinet's own ([Temperature](temperature.md)), and racks only drawn, with the cooling they lack counted in.
- **Databases** are compared with the server's: what is new and what lacks a column is sent, nothing is dropped or
  changed, and a copy may be made first.
- **Classes** of a Sigma# project are read from its sources and written back member by member, what is between a method's
  braces left as it was written.

## The houses, the workloads and the Mirror

- **The AI framework** of each era, the **inference service** and the **AI management program**
  ([Artificial intelligence](ai.md)).
- **New houses**:

  | House | What it makes |
  | --- | --- |
  | Sun Mesosystems | Solarix, and the SPARC machines until Prophet buys it in 2010 ([Hardware](hardware.md)) |
  | Prophet | also the Prophet Database, Prophet IQL Developer, and Sun's SPARC machines and Solarix after 2010 |
  | Pakard | PK-UX, its UNIX; its Itanic machines and notebooks |
  | Doodle | Droidix (for phones and, in the Exa, for PCs), ChromoOS (Standard on), the Chromo browser, TensorStream and TensorServe |
  | Metta | PyLantern |
  | Stuttgard Lab | NeuroSim, Lantern, Theia and Espresso, the AI frameworks of the Vintage to the Standard |
  | Chronos Group | OpenCompute, the compute toolkit for every maker's cards |
  | Flagstaff Foundation | NetBSD |
  | Autodeck | also AutodeckCAD |

  The hardware makers new with them are in [Eras](eras.md).
- **The professional programs need a Workstation Computer**, by what they ask and never by a lock: their memory, video
  memory and cores (a new requirement counting the cores of every processor, which a second socket doubles) are only
  met by a Workstation Computer of their era, so a later era's PC catches up with an old professional program, as in
  reality ([Computers](computers.md)). Midsoft Lithography (mask design ran on workstations; the Lithography Stations
  ask for a Workstation Computer) and Nextgre Planner Studio move up to them; the IQL Server Management Studio, Pattern
  Studio and Virtual Studio stay on the PC. Their numbers come with the balance.
- **Every program has its workload**, as data: what it costs when idle and per activity, in processor time, memory,
  video memory, graphics compute, disk reads and writes and network, scaled by what it does; the limits bite (a full
  processor slows it in proportion, full memory swaps or refuses, full video memory drops its frame rate or refuses,
  a disk queues). Worked out when something changes, never per tick. Shown in the task managers
  ([Interface](interface.md)). The Crafting Computer's and the sites' loads are among them
  ([Autocrafting](autocrafting.md), [The Internet of the world](internet.md)).
- **The remote control reworked**, as in real life:
  - each system its own tool, by date: **PC Elsewhere** (the pcAnywhere parody, over the network or the telephone
    line, 16 colours) before Frames XP; Frames' **Remote Desktop Connection** from XP on; a VNC viewer and the desktop's
    own tool on Linux and the BSDs (KRDC, GNOME Connections); **Screen Sharing** on quinceOS; and **TeamPeeker** (the
    TeamViewer parody) everywhere, later;
  - the remote desktop in a real window, or full screen under the connection bar, as RDP's, never taking over the
    whole monitor; connecting by the given name, hostname, full name or address, with the picker; federated networks
    reached through their ports (3389 for RDP, 5900 for VNC) with the firewall and port forwarding
    ([The Internet of the world](internet.md));
  - "Allow remote connections" on the system properties' Remote tab (who may connect, VNC screen sharing), on by
    itself on servers, so today's flow does not break, off on desktops and notebooks;
  - a server's out-of-band console, as iLO, iDRAC or IPMI, through its management port at `<server>-mgmt`, in the
    browser: health, power, power on, off and reset, and its virtual console with the POST, even with the system off;
  - the other side: with Remote Desktop the remote machine's own monitor shows "This computer is in use remotely" (who,
    from where, since when; signing in there ends the session); with VNC both screens show the same thing;
  - the picture's quality follows the cable (fibre or high bandwidth 60 frames a second, Ethernet 30, a federated WAN
    15 with fewer colours, the telephone line 2 in grey) and costs the host about 4% of a core; a shared clipboard
    and drives between the two machines; recent connections.
- **TeamPeeker's licence**: its free licence ends a session after some minutes with "Commercial use suspected!"; the
  commercial licence is a `.lic` file found in the world, on a Vaultis Pocket USB stick in abandoned datacenters and
  offices ([Survival](survival.md)): copied to a computer and loaded in TeamPeeker, it reads "Licensed to" the company
  in the file, works on any number of computers and the program never complains again.
- **The Mirror reworked**: no more the Mainframe's service, a server program that hosts repositories, and different
  mirrors hold different things: a system's packages (Debian, Arch, FreeBSD, NixOS and the rest), Midsoft's updates and
  programs, the stores (the Quince Store, the Droidix Store), network boot images, the AI's model hub. Mirrors sync from
  one another over the network or the federation, as rsync; players make repositories of their own Σ# programs that
  others add as a source; every system's package manager keeps a list of sources by address or name
  (`mirror.mesa-works.com/debian`; `pckmgr source` on Frames). A mirror fills as the player uploads what they install
  from media they found (a Debian CD becomes a mirror, fed with every package they get until it is complete: a hunt
  for the programs), and a lucky player finds a complete mirror's installation media in the world, a backup tape
  ([Survival](survival.md)).
- **New programs**: the web browsers of every era and Postie, the API explorer ([The Internet of the world](internet.md));
  **Prophet IQL Developer**, Prophet's studio (its connections, the Multitenant page, a worksheet whose Explain Plan says
  where each step ran, Data Guard's primary and standby) ([Databases](databases.md)); **Shop Manager** for the Crypto
  Shop Terminals ([Teracoin](teracoin.md)).

## To build

- **The IDS and the antivirus**, with security's second phase ([Security](security.md)).
