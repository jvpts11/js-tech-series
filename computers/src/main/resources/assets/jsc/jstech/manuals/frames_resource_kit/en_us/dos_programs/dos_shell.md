---
section: dos_programs
order: 206
---
# DOSSHELL and its keys

The MC-DOS Shell is a menu program for the files of the system. You see the folders and the files, copy, move or delete them, and start programs with the keys, without typing each command yourself. Every action of its File menu runs one of MC-DOS's own commands.

It comes with MC-DOS, so there is nothing to install: type dosshell at the prompt to open it. It runs on MC-DOS only, takes the whole screen and opens on the top folder of C:.

1. Type dosshell at the prompt and press [[Enter]].
2. Press [[Tab]] to move from one area to the next, and the arrow keys to move within one.
3. Press [[Enter]] on a program to start it as a task.
4. Hold [[Alt]] and press [[Tab]] to pick the next task, and let go of [[Alt]] to switch to it.
5. Press [[F3]] to leave the shell, once no task is listed.

{{table}} shows the areas of the screen:

Table: The areas of the screen

| Area | What it shows |
| --- | --- |
| Drives | The drives the machine has, along the top. Left and Right change drive. |
| Directory Tree | The folders of the drive you are on. |
| The files, under the folder's path | The files of the folder you picked, each with its size and its date. |
| Main | The programs you can start, in groups. |
| Active Task List | The tasks you started, shown while the Task Swapper is on. |

The shell can lay its screen out in these views:

Table: The views

| View | What it shows |
| --- | --- |
| Program/File Lists | The tree and the files, over the programs and the tasks, the way the shell opens. |
| Single File List | The tree and the list of files, down to the bottom of the screen. |
| Program List | The programs and the tasks only. |

Some items of the menus are grey, such as Dual File Lists, All Files, Colors... and Select Across Directories. The shell does not offer them, and with one picked the bottom line says "Not available on this machine."

The program list opens on a group called Main. It holds Command Prompt, which starts a command prompt as a task, and Sigma when Sigma is installed. It also holds the groups [Programs] and [Disk Utilities]. [Programs] lists the programs you installed, except the Command Prompt. [[Escape]] leaves a group.

A command prompt opened from the shell is a task too: type exit at it to end it. A program says "Press any key to return to MC-DOS Shell." when it is done.

{{table}} shows the keys in the shell:

Table: Keys in the shell

| Key | What it does |
| --- | --- |
| `Tab` | Moves to the next area, and Shift with Tab goes back. |
| `Arrows` | Move within an area. |
| `Page Up` | Moves a page up the list. |
| `Page Down` | Moves a page down the list. |
| `Home` | Goes to the first item. |
| `End` | Goes to the last item. |
| `A letter` | Goes to the next name that starts with it. |
| `Enter` | Opens the item picked, or starts a program as a task. |
| `F10` | Opens the File menu. |
| `Alt+F` | Opens the File menu. |
| `Alt+O` | Opens the Options menu. |
| `Alt+V` | Opens the View menu. |
| `Alt+T` | Opens the Tree menu. |
| `Alt+H` | Opens the Help menu. |
| `F3` | Leaves the shell, which is refused while a task is listed. |
| `Alt+F4` | Leaves the shell, as F3 does. |
| `F5` | Reads the disk again. |
| `Shift+F5` | Draws the screen again. |
| `F7` | Moves the selected file. |
| `F8` | Copies the selected file. |
| `F9` | Shows the contents of the selected file, which Escape closes. |
| `Shift+F9` | Opens a Command Prompt as a task. |
| `Del` | Deletes the selected file, or the selected empty folder in the tree. |
| `Alt+Tab` | Switches to the next task, and Shift+Alt+Tab goes back. |
| `Escape` | Leaves a group of the program list, or closes a menu. |
| `+` | In the tree: shows the folders in the selected folder. |
| `*` | In the tree: shows every folder under the selected folder. |
| `-` | In the tree: puts away the folders under the selected folder. |

The File menu works on the program or the file you picked:

Table: The File menu

| Item | Key | What it does |
| --- | --- | --- |
| Open | `Enter` | Starts a program, or opens the folder picked. |
| Run..., with a command line | none | Runs what you type as a task of its own. |
| Print | none | Sends the file to a printer, as PRINT does. |
| Search..., with a name | none | Finds files by name all over the disk. |
| View File Contents | `F9` | Shows the file, as the TYPE command does. |
| Move..., from and to names | `F7` | Moves a file, as MOVE does. |
| Copy..., from and to names | `F8` | Copies a file, as COPY does. |
| Delete..., with a question when Confirmation is on | `Del` | Deletes the file, as DEL does, or the folder, as RMDIR does. |
| Rename..., with a new name | none | Gives the file another name, as REN does. |
| Create Directory..., with the parent and a name | none | Makes a folder, as MKDIR does. |
| Exit | `Alt+F4` | Leaves the shell for the prompt. |

The Options menu holds Confirmation..., which says whether the shell asks before it deletes, and File Display Options..., which picks the files listed by a pattern and sorts them by name, extension, date or size. Show Information... shows the selected file, its folder and its disk. Enable Task Swapper keeps each program you start as a task, so that you can switch between them. It starts on, and you cannot turn it off while a task is listed.

Disk Utilities holds Format. Its dialog has a field that starts with the text "a:", the first floppy drive. Leave it for a floppy, or write another drive over it, and add /y, as in a: /y. Without /y, Format prints its warning and erases nothing.

> [!WARNING]
> With /y, Format erases everything on that drive at once, and nothing asks again ([](jsc:format_a_drive)).

Print is grey until you pick a file and a printer is linked to the computer ([](jsc:printers)).

The bottom line shows the keys: F10=Actions, Shift+F9=Command Prompt and, while the Task Swapper is on, Alt+Tab=Next Task.

> [!DEFINE] MC-DOS Shell
> The menu program of MC-DOS for its files and programs, opened with the command dosshell.

> [!DEFINE] task
> A program or a Command Prompt that runs from the shell and is kept in the Active Task List.

```command
id: jsc:command/mc_dos/dosshell
```

## If something goes wrong

> [!PROBLEM] Enter on a file does nothing.
> Only the files that end in .EXE, .COM and .BAT start from the shell. Press [[F9]] to read a text file.

> [!PROBLEM] You press Enter on an installed program's .EXE file, and the task says "command not found".
> The shell runs from the file list only batch files and the programs you built. Start an installed program from the group [Programs].

> [!PROBLEM] The screen says "You cannot quit MC-DOS Shell with programs in the Active Task List; quit those programs first."
> Switch to each task in the Active Task List and end it, a command prompt with exit. Then press [[F3]].

> [!PROBLEM] The screen says "No files match file specifier."
> The folder is empty, or the pattern in File Display Options... shows none of its files. Change the pattern to \*.\* to see every file.

> [!PROBLEM] The screen says "Drive not ready."
> The drive has no disk. Put a disk in it, or pick another drive.

> [!PROBLEM] A menu item is grey, and the bottom line says "Not available on this machine."
> The shell does not offer that item. Use the commands at the prompt for the same job.

> [!SEE] jsc:dos_msd, jsc:dos_help
