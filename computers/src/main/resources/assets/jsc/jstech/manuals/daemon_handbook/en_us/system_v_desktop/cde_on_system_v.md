---
section: system_v_desktop
order: 353
---
# CDE on System V

CDE, the Common Desktop Environment, is the only desktop UNIX System V has. It gives the system windows, icons and a panel in place of the bare prompt, and it needs a Legacy computer or a newer one. On a Vintage computer, System V stays at the prompt, where [PACE](jsc:pace) gives you menus.

CDE is a program, so you install it from its own medium, a CD, which you find or buy as you do the others ([](jsc:programs)). Once it is installed, the computer starts into it after a restart. This page is about putting it on System V. The rest of CDE, its panel, its menus and its tools, is explained in [](jsc:cde).

{{table}} shows CDE on System V at a glance.

```table
{"caption": "CDE on System V at a glance", "rows": [[{"words": "Hardware era needed"}, {"words": "Legacy or newer"}], [{"words": "Space on the disk"}, {"amount": 32, "unit": "MB"}], [{"words": "Memory while it runs, on a Legacy computer"}, {"amount": 8, "unit": "MB"}], [{"words": "Install medium"}, {"words": "CD, read by a CD Drive or a newer drive that reads CDs"}], [{"words": "Installed with"}, {"words": "installpkg cde"}], [{"words": "Systems that run it"}, {"words": "UNIX System V, Solarix, PK-UX, the BSDs and Linux"}]]}
```

1. Put the CDE CD in a drive linked to the computer.
2. Type installpkg cde and press [[Enter]].
3. Wait for the setup to finish. Its line names the program and the CD.
4. Restart the computer, with the command reboot. It starts into the desktop.

You know it worked when a raised panel, the Front Panel, stands at the bottom centre of the screen. In its middle are the buttons of four workspaces, named One, Two, Three and Four. CDE brings its own programs, among them File Manager, Text Editor, Terminal, Calculator, Performance Meter, Style Manager and Help Viewer. The prompt of System V is in Terminal, with every command it had before.

```drawing jsc:desktop 97 CDE on a Legacy machine running System V.
{"system":"jsc:unix","desktop":"jsc:cde","era":"legacy"}
```

## If something goes wrong

> [!PROBLEM] The installation says "CDE needs Legacy hardware or newer. This computer is Vintage."
> Use a Legacy computer or a newer one. A Vintage computer runs System V at a prompt only.

> [!PROBLEM] The installation says "CDE needs 32 MB free on the disk. There are <n> MB."
> Free up disk space, or install on a bigger disk.

> [!PROBLEM] The installpkg line says "no package medium in a drive".
> Put the CDE CD in a CD Drive linked to the computer, and try again. A Floppy Drive does not read it.

> [!PROBLEM] The computer is still at a prompt after CDE is installed.
> The desktop comes only with a restart. Type reboot.

> [!SEE] jsc:cde, jsc:desktops, jsc:installpkg
