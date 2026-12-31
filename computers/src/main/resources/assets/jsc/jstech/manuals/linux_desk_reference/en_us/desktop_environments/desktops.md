---
section: desktop_environments
order: 262
icon: jsc:monitor
---
# Desktops

A desktop is what a system shows when it starts with a graphical face: its windows, a panel or taskbar, and a menu that lists its programs. Without one, the system stops at its terminal, a prompt where you type commands. Each Frames edition brings its own desktop, and so do the Quince systems, Linux Mint and ChromoOS. Most Linux distributions and the BSDs do not, so you install one as a package. On UNIX System V, the one desktop is the Common Desktop Environment (CDE).

> [!DEFINE] Package
> A piece of software that the system's package manager installs, updates and removes, by its name.

> [!DEFINE] Desktop environment
> The graphical shell a system starts into: its windows, its panel and the menu that lists the programs it shows.

Four desktops can be added to a system. Each has its own look, and its own names for the programs. The eras each one needs are explained at [](jsc:eras).

{{table}} shows them.

```table
{"caption": "The desktops you can add", "heads": ["Desktop", "Runs on", "From the era", "Disk to install", "Memory on a Legacy computer"], "rows": [[{"words": "KDE Plasma"}, {"words": "Linux, the BSDs, Solarix, PK-UX"}, {"words": "Legacy"}, {"amount": 256, "unit": "MB"}, {"amount": 80, "unit": "MB"}], [{"words": "GNOME"}, {"words": "Linux, the BSDs, Solarix, PK-UX"}, {"words": "Legacy"}, {"amount": 192, "unit": "MB"}, {"amount": 72, "unit": "MB"}], [{"words": "Cinnamon"}, {"words": "Linux, the BSDs, Solarix, PK-UX"}, {"words": "Standard"}, {"amount": 160, "unit": "MB"}, {"words": "does not run; 224 MB on a Standard one"}], [{"words": "CDE"}, {"words": "UNIX System V, Linux, the BSDs, Solarix, PK-UX"}, {"words": "Legacy"}, {"amount": 32, "unit": "MB"}, {"amount": 8, "unit": "MB"}]]}
```

The figures are the mod's own estimates of what each desktop takes. On a newer computer a desktop holds more memory: twice as much on a Transition computer as on a Legacy one, 4 times on a Standard one, 8 times on an Advanced one and 16 times on an Exa one. That comes on top of what the system itself holds.

A few systems come with a desktop no other has: OpenWindows on Solarix 2 ([](jsc:solarix_editions)), CTWM on NetBSD ([](jsc:netbsd_system)) and the shelf of ChromoOS ([](jsc:chromo_os)).

Each desktop wears the look of its era. On Legacy hardware KDE shows KDE 2 and GNOME shows GNOME 1. On Transition they show KDE 4 and GNOME 2. From the Standard on, KDE Plasma and GNOME have their own look. Cinnamon and CDE have one look each, on every era they run on.

Each desktop brings its own programs. KDE Plasma, GNOME and Cinnamon bundle the same ones: Network, This PC, Settings, Files, the Editor, the Command Prompt, the System Monitor, the Calculator, Help, the Media Player, a disk tool, and Fireferret for the web. KDE Plasma adds KRDC and GNOME adds Connections, to see the screen of another computer. The Network Manager is there too, and shows only on a Mainframe ([](jsc:mainframes)). What you install yourself joins them in the menu.

CDE bundles its own set, with Netscope Navigator for the web. It has no This PC, so no CDE launcher shows it. Its answer to the question is Workstation Info ([](jsc:cde_workstation_info)).

A desktop you install starts at the next boot, not at the moment you install it. The computer checks what it has installed during its self-test, so restart it after an install ([](jsc:firmware)).

A computer can have more than one desktop. Then a greeter comes up at each start, before the desktop does: choose the session you want there, and sign in. It remembers the last one you used.

> [!DEFINE] Greeter
> The sign-in screen of a computer with more than one desktop. It asks which desktop to start.

## If something goes wrong

> [!PROBLEM] The system starts at a shell, with no desktop.
> No desktop package is installed. Install one, as [](jsc:install_a_desktop) shows.

> [!PROBLEM] You installed a desktop, and the screen still shows the shell.
> The desktop starts at the next boot. Type reboot.

> [!PROBLEM] The computer starts a desktop you did not want.
> It has more than one. Restart it, and choose the other one in the session menu of the greeter.

> [!PROBLEM] The computer is a Vintage one, and the screen shows only the terminal.
> Every desktop on this page needs Legacy hardware or later, and Cinnamon needs Standard. Use a newer computer.

> [!SEE] jsc:install_a_desktop, jsc:desktop_keys, jsc:desktop_program_names, jsc:the_systems, jsc:cde
