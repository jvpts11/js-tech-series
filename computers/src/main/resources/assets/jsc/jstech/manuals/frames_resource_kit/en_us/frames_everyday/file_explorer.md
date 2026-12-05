---
section: frames_everyday
order: 220
---
# Files and the File Explorer

The Files window is where you look at the files on your disks, and open, copy, move, rename and delete them. On Frames 10 the same window is called File Explorer. On the other editions it is called Files.

The tree on the left groups the places: Quick access, Storage, Network and Shares. Quick access holds the shortcuts. Shares are the network folders you can reach from this window. The Recycle Bin is a place too: a file dropped on it is deleted.

## Each edition draws its own

Every edition draws its file window the way its system did. They all show the same disks, and the keys below work in all of them.

Table: The file window on each edition

| Edition | Its name | What it shows |
| --- | --- | --- |
| Frames 95 | Files | Its Computer place is My Computer: a window of big icons, one for each drive, with the free space and the capacity of the drive you pick written in the status bar. Its Control Panel icon opens the settings. |
| Frames XP | Files | A menu bar, a toolbar, and an address bar with a Go button. The blue task pane stands down the left. My Computer lists the drives, and the folders can be shown as Tiles. |
| Frames 7 | Files | Computer, with its drives grouped as hard disk drives and devices with removable storage, and a command bar over the list. The navigation pane holds Favorites, Libraries, Computer and Network, and a details pane lies along the foot of the window. |
| Frames 10 | File Explorer | Quick access as its home, a navigation tree, a ribbon of tabs, an address of clickable crumbs, back and forward buttons, a search box and a details pane. |
| Frames 11 | File Explorer | Home, with its Gallery, a command bar, and a This PC that lists the drives only. |

### Frames 10

File Explorer opens on Quick access: your pinned and frequent folders, over the files you opened last. The tree on the left lists Quick access, This PC and Network. This PC shows your folders, then the drives as tiles with a bar that says how full each one is, then the network locations. Pick a drive and the bar turns red once it is almost full.

The window is titled by the place you are in. The crumbs of the address show the way you came: click a crumb to go back to that folder, or click past the last crumb to type a path. The back and forward buttons go through the places you visited. The search box looks in the folder you are in.

The ribbon changes with the place:

Table: The ribbon of Frames 10

| Place | Tabs | What the tabs hold |
| --- | --- | --- |
| This PC | Computer, View | Computer has Open and Rename for the drive you picked, and Open Settings, Uninstall or change a program and System properties. |
| A folder | Home, Share, View | Home has Cut, Copy, Paste, Delete, Rename, New folder, Open (or Run) and Properties. Share gives the folder to the network to read, or to read and change. |
| Any place | View | The Layout group chooses between Large icons and Details. |

The File tab comes first when the machine has a terminal for it to open. Press [[Esc]] to close an open ribbon.

While a file or a folder is picked, the details pane beside the list shows its picture, its name, its type and its properties, if the window is wide enough.

### Frames 11

File Explorer on Frames 11 has a command bar in place of the ribbon. It has New, with a menu of what you can make; pictures for Cut, Copy, Paste, Rename, Share and Delete; then Sort, View and Filter, each with its own menu; and a button for more commands. A button at the right end of the bar shows or hides the details pane. The commands that cannot work now are faded.

Its home is called Home, with a Gallery and a list of Favorites. This PC shows the drives and the network locations, and no folders.

### Frames 7

Computer shows the drives in two groups, the hard disk drives and the devices with removable storage, then the network location. The command bar holds Organize first. On Computer it also has System properties, Uninstall or change a program and Map network drive. In a folder it has Open while something is picked, Share with where the folder can be shared, and New folder. Favorites is the home of this edition, and Libraries gathers your documents, music, pictures and videos. The details pane along the foot shows the picture and the facts of what you picked.

### Frames XP and Frames 95

Frames XP shows a menu bar (File, Edit, View, Favorites, Tools and Help), a toolbar with back, forward and up, then Search, Folders and Views, and an address bar with a Go button. The task pane down the left is a blue column of boxes: System Tasks on My Computer, or File and Folder Tasks in a folder, then Other Places, then Details of what you picked. System Tasks has View system information, which opens System Properties ([](jsc:system_properties)). Frames 95 draws a plainer window with the same menu bar, minus Favorites, and a toolbar with back, forward, up and Views.

## The bar above the list

Frames 7 shows a command bar above the list. Frames 10 shows a ribbon, and Frames 11 a command bar of its own. The Layout group of the ribbon chooses between Details and Large icons. Frames 95 and Frames XP show a menu bar and a toolbar instead. Press [[Esc]] to close an open ribbon.

## Keys

Table: Keys in the Files window

| Key | What it does |
| --- | --- |
| `Backspace` | Goes up one folder. |
| `Enter` | Opens the selected row. |
| `Up, Down` | Moves the selection. |
| `Delete` | Deletes the selected row, or every row you swept. |
| `F2` | Renames the selected row. |
| `Ctrl+C` | Copies the selected row. |
| `Ctrl+X` | Cuts the selected row, unless it is on a read-only medium. |
| `Ctrl+V` | Pastes what you copied or cut. |
| `Ctrl+A` | Selects every file and folder in the listing. |
| `Esc` | Closes the ribbon, if one is open. |

## Moving a file

1. Click the file to select it.
2. Press [[Ctrl]]+[[X]] to cut it, or [[Ctrl]]+[[C]] to copy it.
3. Open the folder you want, and press [[Ctrl]]+[[V]].

Right-click a row to see its menu: Open, Run, Open with, Choose another program, Cut, Copy, Paste, Rename, Delete, New, Eject, Refresh, Extract here and Compress to, with the name of the archive.

## Deleting and read-only places

On the system disk, Delete moves the file into the Recycle Bin. On a medium or a network share, Delete removes the file for good, once you say yes. A read-only medium refuses Cut and Delete, and the bar says "read-only medium".

A .dat file is different: it is a read-only list of the items stored on a disk. You can read it, but no one can change it by hand. The window says that to change those items you use the network interactor ([](jsc:interactor_screen)).

> [!DEFINE] Sweep
> Dragging a box over several rows to select all of them at once.

> [!DEFINE] .dat file
> A read-only file that lists the items stored on a disk. You can read it, but you cannot change it by hand.

## If something goes wrong

> [!PROBLEM] A file on a medium is gone, and there is no Recycle Bin to bring it back.
> Delete on a medium is permanent. Copy the file to the system disk first if you may need it.

> [!PROBLEM] The window says "This file is part of the installer and cannot be changed, copied or deleted."
> Run the setup program to install it, as the message says.

> [!PROBLEM] The window says "This file is impossible to modify, create, delete or change manually, use the network interactor for it."
> Read the file. To change its items, use the network interactor ([](jsc:interactor_screen)).

> [!PROBLEM] Cut and Delete are refused on a read-only medium.
> Copy the file with [[Ctrl]]+[[C]] and paste it onto a disk you can change.

> [!PROBLEM] A dialog titled "Could not do that" opens.
> Read the message in the dialog: it says what was refused.

> [!SEE] jsc:drives, jsc:interactor_screen
