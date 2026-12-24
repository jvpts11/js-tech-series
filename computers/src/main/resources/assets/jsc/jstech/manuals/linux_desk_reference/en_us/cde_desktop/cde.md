---
section: cde_desktop
order: 268
icon: jsc:monitor
---
# CDE

CDE, the Common Desktop Environment, is the desktop of the Unix workstations, and the only desktop UNIX System V has. Solarix 8 and 9 and PK-UX come with it, and you can add it to Linux and the BSDs ([](jsc:install_a_desktop)). It is the lightest of the desktops: it needs Legacy hardware or later, 32 MB of disk, and 8 MB of memory on a Legacy computer.

CDE has no logout, and with no other desktop on the computer you never see a login. It starts straight away, with "Starting the desktop..." on its splash screen.

Where the other desktops have a start menu, a taskbar and an Action Center, CDE has one strip: the Front Panel, along the bottom centre of the screen. It has no start menu, no taskbar and no Action Center. It lists no open windows, because CDE never did: a window you put away becomes an icon on its workspace.

> [!DEFINE] Front Panel
> CDE's strip of controls at the bottom of the screen, with the workspace switch in its middle.

The Front Panel holds its controls from left to right: Clock, Calendar, File Manager, Text Editor, Style Manager, Applications, Trash Can and Help Viewer. Most of them open something, as [](jsc:cde_front_panel) lists.

A control with a small arrow at its head raises a subpanel: a tray that slides up out of the Front Panel. A subpanel stays up until you press its arrow again, and only one is up at a time.

> [!DEFINE] Subpanel
> A tray that slides up out of a Front Panel control, and stays up until its arrow is pressed again.

```drawing jsc:desktop 97 CDE on a Legacy machine running Debian.
{"system":"jsc:debian","desktop":"jsc:cde","era":"legacy"}
```

## Workspaces

CDE has four workspaces, named One, Two, Three and Four. Each is a separate screen of the same desktop, and each can wear its own backdrop ([](jsc:cde_style_manager)).

> [!DEFINE] Workspace
> One of four separate screens of the same desktop. A window lives on one, or on all of them.

## Windows

Each window has a title bar in the Motif style. The button at its left opens the window menu: Restore, Minimize, Maximize, Lower, Occupy Workspace..., Occupy All Workspaces and Close. A double click on that button closes the window with no menu.

> [!DEFINE] Motif
> The window style of CDE: a title bar, with a menu button at its left.

To install CDE, use the form for your system in [](jsc:install_a_desktop). On Debian and Ubuntu, that is apt install cde. On UNIX System V it comes from its own disc ([](jsc:cde_on_system_v)).

## The File Manager

CDE's File Manager has a menu bar, with File, Selected, View and Help, and no toolbar of buttons. In place of the toolbar, an iconic path shows the folders from the root to the one you are in, each as a small folder icon you can click. Under it, Current Folder: shows the path as a field you can type over. File makes a New Folder or a New File, goes Home, Up or To a path, opens a Terminal, and has Open Floppy and Open CD-ROM, which are greyed when the computer has no such drive. Selected opens, renames, copies, cuts and pastes what you picked, and Put in Trash removes it. View can Show Hidden Objects, the files that start with a dot.

The File Manager starts in icons. The message line says how many items the folder has and how many are hidden, and it says how much of the disk is available. At the root, each disk appears as a folder named after the disk, such as cdrom or floppy, which is how CDE mounts them under the root.


## If something goes wrong

> [!PROBLEM] You look for a Start menu, and there is none.
> CDE has no Start menu. Open Applications on the Front Panel to find your programs ([](jsc:cde_application_manager)).

> [!PROBLEM] You minimised a window, and it is not in any bar.
> CDE has no taskbar. The window is an icon on its workspace: double-click it. If you do not see it, look on the other three workspaces.

> [!PROBLEM] The package manager says "cde needs Legacy hardware or later".
> The computer is a Vintage one. Use a Legacy computer or a newer one.

> [!SEE] jsc:cde_front_panel, jsc:cde_style_manager, jsc:cde_application_manager, jsc:cde_workstation_info, jsc:cde_trash_can, jsc:install_a_desktop
