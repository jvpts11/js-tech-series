---
section: desktop_apps
order: 80
icon: jsc:monitor
---
# This PC, Files, the Editor and Settings

Some programs come with every desktop, under the names its system gives them. This page covers four of them: This PC, which shows the machine and its drives; Files, which holds your files; the Editor, which writes text; and Settings, which changes the way the desktop and the machine behave. The Network window has its own page ([](jsc:network_interactor)).

You do not install them. If you cannot find one, look for the name your desktop gives it:

Table: The four programs, by the name each desktop gives them

| Desktop | This PC | Files | Editor | Settings |
| --- | --- | --- | --- | --- |
| Frames 95 and XP | My Computer | Files | Editor | Settings |
| Frames 7 | Computer | Files | Editor | Control Panel |
| Frames 10 and newer | This PC | File Explorer | Editor | Settings |
| KDE Plasma | Info Center | Dolphin | Kate | System Settings |
| GNOME | About | Files | Text Editor | Settings |
| Cinnamon | System Info | Nemo | xed | System Settings |
| CDE | none | File Manager | Text Editor | Style Manager |
| Quince OS X and newer | About This Computer | Seeker | TextPad | System Preferences |

## This PC

On Frames, This PC is the file window open at the computer's drives ([](jsc:this_pc)). On the other desktops it is the page of the machine itself, under a name of its own. A card shows the computer's name, its kind, its era, its system and its network. Below it are the devices and drives: each disk with a bar that shows how full it is, and each linked drive with what is in it. For an installer in a linked drive, This PC names the program it would install, so this is where you install a program from its disc ([](jsc:programs)).

{{table}} shows the parts of This PC.

Table: Parts of This PC

| Part | What it does |
| --- | --- |
| Card | The computer's name, kind, era, system and network. |
| Devices and drives | Each disk, and each linked drive with its Install, Open and Eject buttons. |
| Hardware | The parts fitted to the computer. |
| Programs | The programs installed, as a grid. |

On KDE Plasma, GNOME and Cinnamon it is a plainer page, with only the system and the hardware; there you see the drives in Files. CDE has [Workstation Info](jsc:cde_workstation_info) in its place.

## Files

Files is the program for your files. Its toolbar has back, forward and up buttons. An address trail shows the folder you are in, and each part of it is clickable. A search box sits beside it.

The drive tree on the left holds the quick-access shortcuts and every volume, each with its letter. A removable disk has an eject control. The list in the middle shows the files of the folder, with an icon for each type, and you sort it by name, type or size.

{{table}} shows the parts of Files.

Table: Parts of Files

| Part | What it does |
| --- | --- |
| Toolbar | Back, forward and up. |
| Address trail | The folder you are in, each part clickable. |
| Drive tree | Shortcuts and every volume, with its letter. |
| List | The files of the folder, sortable by name, type or size. |
| Status bar | Along the foot of the window. |

Double-click a folder to open it. Double-click an installer to run its setup, or a text file to open it in the Editor. The right-click menu offers cut, copy, paste, rename, delete, new file, new folder and properties, and it greys out what the volume forbids. An archive opens with 67ark ([](jsc:archiver)).

## The Editor

The Editor edits plain text. It is not an integrated development environment (IDE). It has no syntax highlighting, no completion and no compiler, so it only edits the text. To write programs, take one of the editors made for them ([](jsc:sigma_editors)).

{{table}} shows the parts of the Editor.

Table: Parts of the Editor

| Part | What it does |
| --- | --- |
| Line numbers | Beside each line of the text. |
| Find and replace | Finds text, and changes it. |
| Go to line | Jumps to the line you name. |
| Bar at the foot | The line and the column you are on. |

You can have up to 8 files open at once. [[Ctrl]]+[[S]] saves the one in front. Open and Save As use the system's own file window. The Editor is the default for text files, so a .txt file opens there. A file holds at most 1,048,576 characters.

## Settings

Settings is the control panel. A list on the left holds its pages, and the page you pick fills the pane on the right. A change takes effect as soon as you make it.

Table: The pages of Settings

| Page | What you change or see there |
| --- | --- |
| Personalize | The wallpaper, the accent colour, the theme and the clock. |
| System | The computer's name, its hardware, and the button that restarts it into its firmware. |
| Network | The folders you share, and whether programs of other computers may run here. |
| Address | The computer's address on the network. Frames has no such page: `ipconfig` shows the address there. |
| Storage | The disks, and which one holds the system. |
| Display | The brightness, the scale and the linked monitor. |
| Programs | The programs installed: uninstall one, or update it. |
| Sound | The volume, the speakers and the system sounds. |
| Users | The accounts on this computer. There is nothing to set in it. |

The Programs page holds the line Uninstall a program. To try the others, open a text file:

1. Open Files from the desktop.
2. Double-click the folder that holds the text file.
3. Double-click the text file. It opens in the Editor.

## If something goes wrong

> [!PROBLEM] The Editor says a file is too large to open here.
> Split the text into smaller files, and open each one.

> [!PROBLEM] The Editor says it opens only 8 files at once.
> Close one of the files at the top of its window first.

> [!PROBLEM] An item in the right-click menu is greyed out.
> The volume does not allow that change. Choose another action, or another volume.

> [!PROBLEM] A disc is in the drive, and This PC does not show it.
> The drive is not linked to this computer, or its tray is open. Check its cable and close the tray ([](jsc:drives)).

> [!SEE] jsc:programs, jsc:archiver, jsc:help_on_a_computer
