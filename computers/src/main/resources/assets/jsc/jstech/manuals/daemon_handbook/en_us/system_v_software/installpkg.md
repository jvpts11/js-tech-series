---
section: system_v_software
order: 351
---
# Installing a package from the medium

installpkg installs a program on UNIX System V from the medium it ships on: a floppy, a disc or a USB stick. This system has no package manager and cannot reach the Mirror, so every program you add to it comes this way.

You need the program's medium, and a drive that reads it, in the computer's case or linked to it ([](jsc:drives)). The media have no recipe: you find them in the abandoned buildings, or buy them from the Programmer ([](jsc:programs)). The tooltip of a medium lists the commands that install its program: if installpkg is one of them, the program runs on UNIX System V.

1. Put the program's medium in the drive.
2. Type installpkg and press [[Enter]]. With one medium in, that is all it needs: it installs what is on it.
3. If it lists several packages, more than one medium is in. Type installpkg and the name of the one you want, as in installpkg cde.
4. Wait while the program is set up. The line "Setting up" names the program and the medium.
5. Type the program's name to run it.

You know it worked when its file is in /usr/bin. The PACE menus list it too, under Programs ([](jsc:pace)). You may then take the medium out and use it on another computer.

While a medium is in a drive, its files appear under /mnt with the letter of the drive. You do not need them to install anything.

```command
id: jsc:command/unix/installpkg
```

## What it says

{{table}} explains the lines installpkg prints.

Table: What the screen says

| What you see | What it means |
| --- | --- |
| `Installing the <name> package.` | The install has started. |
| `Setting up <name> from the floppy ...` | The setup runs, from the medium it names. |
| `The following packages are on the media in the drives:` | More than one medium is in. Type installpkg and the name you want. |
| `This computer is still setting up <name>.` | An earlier setup is still running. Wait for it to finish. |
| `<name> is already installed.` | The program is on this computer already. |
| `<name> needs <era> hardware or newer. This computer is <era>.` | The computer is older than the program. Use a newer one. |
| `<name> runs on <list>, not on <system>.` | The program is written for other systems. |
| `<name> needs <n> MB free on the disk. There are <m> MB.` | Free some space, or use a bigger disk. |
| `<name> cannot install on this computer's system or hardware.` | The program does not fit this system or this hardware. |

## If something goes wrong

> [!PROBLEM] The screen says "installpkg: no package medium in a drive".
> Put the program's medium in a drive that reads it, linked to this computer, then try again. A system's medium does not count: installpkg installs programs only.

> [!PROBLEM] The screen says "installpkg: <name>: no such package on the media in the drives".
> Type installpkg alone to see what is on the media, then type the name as the list shows it.

> [!PROBLEM] The screen says "<name> needs <era> hardware or newer."
> Use a computer of that era or a newer one. The programs made in the Vintage era, on floppies, run on them all.

> [!SEE] jsc:programs, jsc:drives, jsc:installing
