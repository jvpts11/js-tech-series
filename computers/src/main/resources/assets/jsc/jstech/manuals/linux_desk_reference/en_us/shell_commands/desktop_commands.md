---
section: shell_commands
order: 263
---
# The desktop from the prompt

A terminal in a window can open things on the desktop around it. Name a file, and it opens in the program that opens its kind, as a double click does; name a folder, and it opens in the file manager. These commands need a desktop, and work at a terminal of its windows.

## Opening a file or a folder

xdg-open opens what you name on the Linuxes, the BSDs and Solarix. open does the same on every Unix, and is the word of the Quinces. So xdg-open notes.txt opens your notes in the editor, and xdg-open . opens the folder you are in.

```command
id: jsc:command/linux/xdg-open
```

```command
id: jsc:command/linux/open
```

## The file manager by its name

Each desktop has a file manager, and its name is a command. Type it alone for a window at your home folder, or with a folder after it for a window there. {{table}} shows which one your desktop has.

Table: The file manager of each desktop

| Command | The desktop it comes with |
| --- | --- |
| `nautilus` | GNOME |
| `konqueror` | KDE 2 and KDE 3 |
| `dolphin` | KDE 4 and Plasma |
| `nemo` | Cinnamon |
| `dtfile` | CDE |
| `filemgr` | OpenWindows |

```command
id: jsc:command/linux/nautilus
```

```command
id: jsc:command/linux/konqueror
```

```command
id: jsc:command/linux/dolphin
```

```command
id: jsc:command/linux/nemo
```

```command
id: jsc:command/linux/dtfile
```

```command
id: jsc:command/linux/filemgr
```

## Starting the desktop

There is no command that starts a desktop: it comes up with the system. startx only says so, or tells you which desktops you can install when the computer has none ([](jsc:install_a_desktop)).

```command
id: jsc:command/linux/startx
```

## If something goes wrong

> [!PROBLEM] The shell does not find xdg-open, or nautilus.
> The computer has no desktop, or another one with another file manager. Type ls and cat to look at files from the prompt ([](jsc:file_commands)).

> [!PROBLEM] The answer says the file does not exist.
> Check the name with ls. A name with a space goes in quotes.

> [!SEE] jsc:file_commands, jsc:install_a_desktop
