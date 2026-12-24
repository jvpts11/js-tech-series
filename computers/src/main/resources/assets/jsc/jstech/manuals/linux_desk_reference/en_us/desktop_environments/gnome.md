---
section: desktop_environments
order: 265
icon: jsc:monitor
---
# GNOME

GNOME is a desktop with a bar along the top and no start menu: its programs are in a full-screen view you open from the bar. It runs on Linux and the BSDs, from Legacy hardware on, and comes with NixOS and with Solarix 10 and newer. Its package is named gnome. The GNOME Trust makes it.

GNOME changes its face with the era too. On Legacy hardware you see GNOME 1: a thick frame in relief, a centred title in muted purple, warm greys and chunky bevelled studs. On Transition you see GNOME 2. From the Standard on you see GNOME itself.

> [!DEFINE] Activities overview
> GNOME's full-screen view of the desktop, with a search field, the workspaces and a grid of every program.

To open a program, click Activities at the left of the bar. The overview covers the desktop with a search field, the workspace strip and a grid of every program. Type a name or click a program; a click on the empty ground closes the overview.

On Transition, GNOME 2 has its own menu, with sections named Places, System, Preferences, Accessories, Games, Internet and System Tools.

GNOME gives its programs its own names, as the table shows. This PC is called About.

```drawing jsc:desktop 97 GNOME on Fedora.
{"system":"jsc:fedora","desktop":"jsc:gnome"}
```

{{table}} shows GNOME's own names.

Table: GNOME's own names

| Program | Name on GNOME |
| --- | --- |
| Files | Files |
| Editor | Text Editor |
| Command Prompt | Terminal |
| Calculator | Calculator |
| System Monitor | System Monitor |
| Settings | Settings |
| This PC | About |
| Help | Help |
| Media Player | Videos |
| Disks | Disks |

GNOME also brings Connections, on Standard hardware or later, which shows the screen of another computer ([](jsc:remote_desktop)).

To install it, use the form for your system in [](jsc:install_a_desktop). On Fedora, that is dnf install gnome. The boot lines show it as "Starting gnome Display Manager...".

## Files, its file manager

The path of the folder you are in is a row of buttons: click one to go back to that folder. The sidebar lists Recent, your home folder and its folders, and the Trash; then every drive, each removable one with an eject button; then Other Locations. What you have picked is told in a floating status in the corner of the view, in place of a status bar.

Other Locations lists On This Computer, with how much of each drive is available, and Networks. At its foot, Connect to Server takes a server address, and the Connect button opens it.


## If something goes wrong

> [!PROBLEM] The package manager says "gnome needs Legacy hardware or later".
> The computer is a Vintage one. Use a Legacy computer or a newer one.

> [!PROBLEM] The package manager says "gnome is already the newest version".
> It is installed already. A desktop that is installed starts at the next boot, so restart the computer.

> [!SEE] jsc:install_a_desktop, jsc:desktop_program_names, jsc:eras
