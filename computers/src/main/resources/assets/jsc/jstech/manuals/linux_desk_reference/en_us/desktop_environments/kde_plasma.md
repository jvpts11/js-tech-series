---
section: desktop_environments
order: 264
icon: jsc:monitor
---
# KDE Plasma

KDE Plasma is a desktop with a panel along the bottom and a start menu at its left, so you find your way in it easily if you know the Frames. It runs on Linux and the BSDs, on Legacy hardware or later, and its package is named kde-plasma. The KDE Guild makes it.

KDE changes its face with the era. On Legacy hardware you see KDE 2. On Transition you see KDE 4, with its Kickoff 4 menu. From the Standard on you see KDE Plasma.

> [!DEFINE] Kickoff
> KDE's start menu: a launcher you open from the panel, with a list of programs beside its places.

On KDE Plasma, Kickoff is a two-pane launcher: a column of places beside the list of programs. Type in it, and the search looks through every program. "Shut Down", at its foot, turns the computer off or restarts it. KDE 4 shows the tabs Favorites, Applications, Computer, Recently Used and Leave.

KDE gives some programs names of their own, as the table shows. The rest keep the names they have on every desktop ([](jsc:desktop_program_names)).

```drawing jsc:desktop 97 KDE Plasma on Ubuntu.
{"system":"jsc:ubuntu","desktop":"jsc:kde_plasma"}
```

Table: KDE's own names

| Program | Name on KDE Plasma |
| --- | --- |
| Files | Dolphin |
| Editor | Kate |
| Command Prompt | Konsole |
| Calculator | KCalc |
| This PC | Info Center |
| Settings | System Settings |
| Help | Help Center |
| Media Player | Dragon Player |
| Disks | KDE Partition Manager |

KDE also brings KRDC, which shows the screen of another computer ([](jsc:remote_desktop)).

To install it, use the form for your system in [](jsc:install_a_desktop). On Debian and Ubuntu, that is apt install kde-plasma. The boot lines call it kde plasma, as in "Starting kde plasma Display Manager...".

> [!DEFINE] Display manager
> The boot step that starts a graphical desktop. The boot lines name the desktop it starts.

## Dolphin, its file manager

Dolphin is titled by the folder you are in, then its own name. Its sidebar is the Places panel, in four groups: Places, with your home folder, its folders and the Trash; Remote, with the Network and Storage; Recent, with the recent files; and Devices, with every drive. Under each drive's name a thin bar shows how full it is, and the status bar ends in a free-space bar for the device the folder is on.

The toolbar has back and forward, the view modes, the trail of folders, and Split, which opens a second view beside the first. While you pick a file or a folder, an Information panel beside the list shows its facts, if the window is wide enough.


## If something goes wrong

> [!PROBLEM] The package manager says "kde-plasma needs Legacy hardware or later".
> The computer is a Vintage one. Use a Legacy computer or a newer one.

> [!PROBLEM] The package manager says "unmet requirements (hardware or free disk space)".
> Plasma takes 256 MB of disk. Free some disk space, then try again.

> [!SEE] jsc:install_a_desktop, jsc:desktop_program_names, jsc:eras
