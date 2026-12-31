---
section: systems_and_eras
order: 11
icon: jsc:floppy_disk
---
# Operating systems

The operating system is what a computer starts into, and what every program runs on. A computer without one only shows its firmware. You choose a system when you install it ([](jsc:installing)), and you can change your mind later by installing another.

Each system needs hardware of its era or newer, takes room on the disk it is installed on, and takes memory while it runs. It also has its own programs: one made for Frames does not run on Linux, unless Framer runs it ([](jsc:framer)).

## Which one to choose

Table: A system for each need

| You want | Take |
| --- | --- |
| A first computer, in the Vintage era | MC-DOS, the lightest. For windows, UNIX System V, with CDE added from its own disc |
| A first Mainframe, or a server of the Vintage | MC-NET, which shows the network on the whole screen ([](jsc:mc_net)) |
| Windows, icons and the most programs | The Frames of your computer's era |
| A server that is only a server | Debian, FreeBSD or OpenBSD, which take little memory |
| A Linux with a desktop at once | Linux Mint or ChromoOS. Ubuntu, Debian and Fedora start at a prompt until a desktop is added ([](jsc:distributions)) |
| To learn how a system is put together | Arch Linux or Gentoo |
| A Quince | The Quince system of its era: no other goes on most of them ([](jsc:quince_systems)) |

The next table has every system, with the oldest hardware it runs on and the room it takes.

```table
{"caption": "The systems", "heads": ["System", "Earliest era", "Room on the disk", "Memory while it runs"], "rows": [[{"words": "MC-DOS"}, {"words": "Vintage"}, {"amount": 4, "unit": "MB"}, {"amount": 1, "unit": "MB"}], [{"words": "MC-NET"}, {"words": "Vintage"}, {"amount": 8, "unit": "MB"}, {"amount": 2, "unit": "MB"}], [{"words": "UNIX System V"}, {"words": "Vintage"}, {"amount": 10, "unit": "MB"}, {"amount": 2, "unit": "MB"}], [{"words": "Frames 95"}, {"words": "Legacy"}, {"amount": 48, "unit": "MB"}, {"amount": 32, "unit": "MB"}], [{"words": "Frames XP"}, {"words": "Legacy"}, {"amount": 1536, "unit": "MB"}, {"amount": 128, "unit": "MB"}], [{"words": "Frames 7"}, {"words": "Transition"}, {"amount": 16384, "unit": "MB"}, {"amount": 1024, "unit": "MB"}], [{"words": "Frames 10"}, {"words": "Standard"}, {"amount": 16384, "unit": "MB"}, {"amount": 3072, "unit": "MB"}], [{"words": "Frames 11"}, {"words": "Advanced"}, {"amount": 20480, "unit": "MB"}, {"amount": 8192, "unit": "MB"}], [{"words": "Ubuntu"}, {"words": "Legacy"}, {"amount": 8192, "unit": "MB"}, {"amount": 48, "unit": "MB"}], [{"words": "Debian"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 24, "unit": "MB"}], [{"words": "Fedora"}, {"words": "Legacy"}, {"amount": 8192, "unit": "MB"}, {"amount": 48, "unit": "MB"}], [{"words": "Arch Linux"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 12, "unit": "MB"}], [{"words": "Gentoo"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 12, "unit": "MB"}], [{"words": "FreeBSD"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 16, "unit": "MB"}], [{"words": "OpenBSD"}, {"words": "Legacy"}, {"amount": 1024, "unit": "MB"}, {"amount": 12, "unit": "MB"}], [{"words": "Linux Mint"}, {"words": "Standard"}, {"amount": 12288, "unit": "MB"}, {"amount": 64, "unit": "MB"}], [{"words": "NixOS"}, {"words": "Transition"}, {"amount": 6144, "unit": "MB"}, {"amount": 96, "unit": "MB"}], [{"words": "CachyOS"}, {"words": "Advanced"}, {"amount": 12288, "unit": "MB"}, {"amount": 96, "unit": "MB"}], [{"words": "NetBSD"}, {"words": "Legacy"}, {"amount": 1024, "unit": "MB"}, {"amount": 8, "unit": "MB"}], [{"words": "Solarix 2"}, {"words": "Vintage"}, {"amount": 150, "unit": "MB"}, {"amount": 16, "unit": "MB"}], [{"words": "Solarix 8"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 64, "unit": "MB"}], [{"words": "Solarix 9"}, {"words": "Legacy"}, {"amount": 3072, "unit": "MB"}, {"amount": 96, "unit": "MB"}], [{"words": "Solarix 10"}, {"words": "Transition"}, {"amount": 5120, "unit": "MB"}, {"amount": 384, "unit": "MB"}], [{"words": "Prophet Solarix 11"}, {"words": "Standard"}, {"amount": 8192, "unit": "MB"}, {"amount": 1024, "unit": "MB"}], [{"words": "Prophet Solarix 11.4"}, {"words": "Advanced"}, {"amount": 12288, "unit": "MB"}, {"amount": 2048, "unit": "MB"}], [{"words": "PK-UX 11i v1.5"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 256, "unit": "MB"}], [{"words": "PK-UX 11i v2"}, {"words": "Legacy"}, {"amount": 6144, "unit": "MB"}, {"amount": 384, "unit": "MB"}], [{"words": "PK-UX 11i v3"}, {"words": "Transition"}, {"amount": 10240, "unit": "MB"}, {"amount": 1024, "unit": "MB"}], [{"words": "NonStop OS J06.14"}, {"words": "Transition"}, {"amount": 8192, "unit": "MB"}, {"amount": 1024, "unit": "MB"}], [{"words": "Frames XP 64-Bit Edition"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 256, "unit": "MB"}], [{"words": "Frames Server 2003"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 256, "unit": "MB"}], [{"words": "Frames Server 2008"}, {"words": "Transition"}, {"amount": 16384, "unit": "MB"}, {"amount": 1024, "unit": "MB"}], [{"words": "Frames 12"}, {"words": "Exa"}, {"amount": 32768, "unit": "MB"}, {"amount": 16384, "unit": "MB"}], [{"words": "Droidix"}, {"words": "Exa"}, {"amount": 16384, "unit": "MB"}, {"amount": 4096, "unit": "MB"}], [{"words": "ChromoOS"}, {"words": "Standard"}, {"amount": 6144, "unit": "MB"}, {"amount": 768, "unit": "MB"}], [{"words": "Quince System"}, {"words": "Vintage"}, {"amount": 1, "unit": "MB"}, {"amount": 1, "unit": "MB"}], [{"words": "Quince OS 9"}, {"words": "Legacy"}, {"amount": 400, "unit": "MB"}, {"amount": 32, "unit": "MB"}], [{"words": "Quince OS X"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 128, "unit": "MB"}], [{"words": "Quince OS X Server"}, {"words": "Transition"}, {"amount": 4096, "unit": "MB"}, {"amount": 256, "unit": "MB"}], [{"words": "quinceOS"}, {"words": "Advanced"}, {"amount": 16384, "unit": "MB"}, {"amount": 4096, "unit": "MB"}], [{"words": "quinceOS 30"}, {"words": "Exa"}, {"amount": 24576, "unit": "MB"}, {"amount": 8192, "unit": "MB"}]]}
```

MC-DOS is a command prompt. UNIX System V is a shell, with no desktop of its own.

Each Frames edition runs on its own era and every newer one. Frames 10 needs Standard hardware, Frames 11 needs Advanced, and Frames 12 needs Exa.

The programs you open take memory on top of the system's. What a program takes grows with the era of the computer: twice as much on a Transition computer as on a Legacy one, 4 times on a Standard one, 8 times on an Advanced one and 16 times on an Exa one ([](jsc:frames_memory)). So give a computer at least twice the memory its system takes, and more if you open many windows.

Arch Linux and Gentoo are installed by hand, step by step. The other systems have a guided installer ([](jsc:installing)).

## The other families

Solarix is Sun Mesosystems' Unix, and Prophet's from Solarix 11 on: Solarix 2 comes with OpenWindows, the later ones with CDE or GNOME. Solarix 10 and newer split a server into zones and keep their disks in ZFS ([](jsc:solarix_editions)). PK-UX is Pakard's Unix, and runs on an Itanic processor alone; its workstations start in CDE, in Pakard's colours ([](jsc:pk_ux_editions)). NonStop OS, Pakard's too, runs on one machine only, the Neverstop server ([](jsc:neverstop)).

NetBSD runs on every machine its ports reach: an x86, a 68k, a PowerPC, a SPARC or an ARM. Its X starts CTWM.

The Quince systems run on the processors Quince built them for, and on no other: the Quince System on a 68k, Quince OS 9 on a PowerPC, Quince OS X on a PowerPC or an x86-64, and quinceOS on Quince's own chips ([](jsc:quince_systems)).

NixOS builds the whole machine from one file, and every change it makes becomes a generation you can start again at boot. CachyOS installs packages built for its processor's level of the x86-64 line, the fastest that processor runs ([](jsc:nixos_and_cachyos)).

Frames 12 brings Autopilot, an assistant that runs on the processor's neural processor when it gives enough TOPS (trillions of operations a second) ([](jsc:frames_12)). Frames XP 64-Bit Edition and Frames Server 2003 and 2008 run on the Itanic alone. Droidix, Doodle's phone system, also runs on a computer, and works with the phone you carry ([](jsc:droidix_pc)).

ChromoOS is Doodle's system for small notebooks and, as ChromoOS Flex, for any computer of the Standard era or newer. It puts its own files right when some are gone ([](jsc:chromo_os)).

{{table}} shows the help book of each system.

Table: The help book of each system

| System | Help book |
| --- | --- |
| MC-DOS and the Frames editions | The Frames Resource Kit |
| Ubuntu, Debian, Fedora, Linux Mint, NixOS, CachyOS, ChromoOS and Droidix | The Linux Desk Reference |
| Arch Linux and Gentoo | Linux by Hand |
| FreeBSD, NetBSD, UNIX System V, Solarix, PK-UX and the Quince systems | The Daemon Handbook |
| OpenBSD | Secure by Default |
| MC-NET and NonStop OS | This Guide to Operations |

Each book is in the library ([](jsc:library)). Help on a computer opens on the book of its system first ([](jsc:help_on_a_computer)).

## If something goes wrong

> [!PROBLEM] The installer refuses the system.
> The hardware is older than the system's first era, or the disk is too small for it ([](jsc:installing)).

> [!PROBLEM] The installer says the system needs other hardware, on a computer of the right era.
> The system was built for another kind of processor, as PK-UX for the Itanic. See which instruction set yours has ([](jsc:processors)).

> [!PROBLEM] The system is installed, and there is only a prompt.
> That system has no desktop of its own. Add one, or take a system that brings its own.

> [!SEE] jsc:installing, jsc:eras
