---
section: choosing_a_distribution
order: 287
---
# ChromoOS

ChromoOS is Doodle's system for small notebooks. As ChromoOS Flex it also goes on any computer of the Standard era or newer with an x86-64 or an ARM64 processor. It takes little room, it comes up at its own desktop, and its browser is Chromo.

{{table}} shows ChromoOS at a glance.

```table
{"caption": "ChromoOS at a glance", "rows": [[{"words": "Minimum hardware era"}, {"words": "Standard"}], [{"words": "Disk space of the installed system"}, {"amount": 6144, "unit": "MB"}], [{"words": "Memory while it runs"}, {"amount": 768, "unit": "MB"}], [{"words": "Kernel"}, {"words": "linux"}], [{"words": "Desktop"}, {"words": "ChromoOS"}], [{"words": "Package manager"}, {"words": "apt"}]]}
```

```drawing jsc:desktop 97 ChromoOS on a Standard computer.
{"system":"jsc:chromo_os"}
```

> [!DEFINE] Shelf
> The bar along the bottom of ChromoOS: the launcher at its left, the pinned apps and the open ones on it, and the status at its right.

You open the launcher with the button at the left of the shelf. Type to find an app, press Enter to open the first one found, and turn the pages with the wheel or the arrow keys.

> [!DEFINE] Quick settings
> The panel that rises from the status: the network, Do not disturb, the volume, the brightness of the screen, the memory in use and, on a notebook, its battery.

The look follows the era of the computer. The shelf is dark and clear on a Standard computer, pale with its apps in the middle on an Advanced one, and dark on an Exa one, with the hour large over the wallpaper.

Some programs have names of their own here: Notes is the Editor, Diagnostics the System Monitor, Gallery the Media Player and Explore the help.

## Its Linux development environment

The Terminal is a Debian's: apt installs the programs of the Mirror from it ([](jsc:apt)). ChromoOS always starts its own desktop, so apt offers no other.

## The installer

ChromoOS comes on a USB Flash Drive, which you get as any other system's medium ([](jsc:installing)). Start the computer from it. The medium opens one page, which asks everything at once: what to do, on which disk, and the name of the computer.

```drawing jsc:installer 97 ChromoOS Flex's one page.
{"system":"jsc:chromo_os","page":"settings"}
```

Table: What the first page offers

| Choice | What it does |
| --- | --- |
| Install ChromoOS Flex | Puts the system on the disk. A disk that holds something asks before it is erased. |
| Try it first | Runs the system from its medium, as Linux Mint's does ([](jsc:mint_install)). Nothing on the computer changes. |
| Recover ChromoOS | Shown when the disk already has ChromoOS: writes the system again and keeps the files. |

The page names the disk it will use. Press "Another disk" to change it. ChromoOS takes the whole disk, and goes beside no other system, so what the disk holds is erased.

The keyboard does it all too: [[Up]] and [[Down]] walk the choices, [[Page Up]] and [[Page Down]] go from disk to disk, and [[Enter]] takes the choice you are on.

It worked when the page says "ChromoOS Flex is installed". Take the stick out, and press Restart.

> [!DEFINE] Install ChromoOS Flex
> The program on the desktop of a ChromoOS being tried from its medium, which opens the installer over it.

## If something goes wrong

> [!PROBLEM] The page says "This PC has no disk to put it on."
> The computer has no disk with room for 6,144 MB. Put in a bigger one.

> [!PROBLEM] A program made for the Frames or for a phone does not install.
> ChromoOS runs what is made for Linux. See what its Mirror holds with apt search.

> [!SEE] jsc:chromo_os_care, jsc:distributions, jsc:installing
