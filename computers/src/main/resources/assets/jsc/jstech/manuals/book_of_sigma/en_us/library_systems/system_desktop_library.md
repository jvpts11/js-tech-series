---
section: library_systems
order: 478
---
# IDesktop and Desktop: a desktop of your own

A desktop of your own is a class that implements IDesktop, in the namespace System.OS. It declares its look, and brings its own programs in Sigma#. The mod moves its windows and keeps the focus, so it is as smooth as the mod's desktops. It runs on a system you wrote, and on the mod's systems that install desktop packages, Linux among them.

{{table}} shows what a desktop declares. Each is a text, written with => as a system's properties are ([](jsc:system_os_library)), and each has to be there.

Table: What a desktop declares

| Property | What it says |
| --- | --- |
| `Name, Version, Author` | The desktop's package name, its version and who wrote it. |
| `Menu, PanelAt` | The word on the panel that opens the menu, and where the panel runs: top or bottom. |
| `Frames` | The style of the window frames: flat, bevel, luna, aero, metro, kde2, gnome1, oxygen, clearlooks, motif or platinum. |
| `DesktopColour, PanelColour, TextColour, AccentColour, WindowColour, TitleColour` | Its colours, each written #RRGGBB. |
| `Icons, Wallpaper` | The folder of its programs' pictures, and the picture it hangs. On Linux, a BSD or Solarix it also comes up over that picture, with its menu's picture, its name, its version and you as its author. |
| `Programs` | Its programs, named in one text with commas, or an empty text for none. |

```sgs LanternDesktop.sgs
using System.OS.*;
namespace Lantern;

class LanternDesktop : IDesktop {
    public string Name => "lantern-desktop";
    public string Version => "1.2";
    public string Author => "Alex";
    public string Menu => "Lantern";
    public string PanelAt => "top";
    public string Frames => "flat";
    public string DesktopColour => "#241733";
    public string PanelColour => "#2E1F44";
    public string TextColour => "#F4E9D8";
    public string AccentColour => "#FFD27A";
    public string WindowColour => "#F6EEE3";
    public string TitleColour => "#FFD27A";
    public string Icons => "lantern";
    public string Wallpaper => "lantern/sky.pix";
    public string Programs => "notes";
}
```

## Building it

1. Put the desktop's source in a folder of its own, or in the system's folder beside the system.
2. Build each program the desktop names into that same folder: notes needs notes.asm there ([](jsc:sigma_compile)).
3. Draw the pictures as .pix files, which Paint saves: the wallpaper, one for each program with the program's name, such as notes.pix, and menu.pix for the menu. The wallpaper has to be there; a program with no picture shows a plain mark.
4. Go to the folder that holds the desktop's folder, and type sigma build --desktop with its name, such as sigma build --desktop lantern-desktop. Icons and Wallpaper are read from the folder you are in.

The build says how many programs went in, and keeps the desktop as a package. A system that starts it brings it along. To install it on the mod's systems, put it on the Mirror with sgpack --publish and the desktop's folder, then install it by its name with the system's package manager ([](jsc:mirror)).

## Starting it

A desktop is started, stopped and read through these members, which a system's own class calls:

Table: Desktop members

| Member | What it does |
| --- | --- |
| `Desktop.Start(package)` | Starts a desktop: one of the mod's, or one a player built. Called while the system comes up, it opens once the system says it is up. |
| `Desktop.Stop()` | Goes back to the system's text screen or prompt. |
| `Desktop.Current` | The package name of the desktop that is up, or empty text when there is none. |

## If something goes wrong

> [!PROBLEM] Desktop.Start stops the system and says there is no desktop of that name.
> Build the desktop with sigma build --desktop, and start it by its package name.

> [!PROBLEM] Desktop.Start says the system drives no graphics screen.
> Add graphics to the kernel's drivers.

> [!PROBLEM] The build says a program is not built, or that the wallpaper is not there.
> Compile the program into the desktop's folder first, and type the build from the folder that Wallpaper is written from.

> [!PROBLEM] The build says the name is of a desktop that systems already install, or of another player's desktop.
> Give yours another name in Name.

> [!SEE] jsc:system_os_library
