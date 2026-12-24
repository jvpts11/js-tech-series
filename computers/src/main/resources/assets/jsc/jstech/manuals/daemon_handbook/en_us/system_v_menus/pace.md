---
section: system_v_menus
order: 352
---
# PACE, the menus in frames

PACE is the menu system of UNIX System V, and only that system has it. With it you open your files, start your programs and look at the machine by picking from menus, without knowing the commands. It opens a frame of menus over the screen, and each choice you make opens a frame of its own over the last one. The name stands for the Panelled Access Command Environment.

> [!DEFINE] Frame
> One window of menus in PACE. A new frame opens over the last one, and the keys move between them.

It comes with the system, so there is nothing to install. Type pace to start it. It takes the whole terminal, and its first frame is the main one, titled PACE. Choose Exit PACE, or press [[F5]] on the last frame, and the terminal comes back.

{{table}} shows the main frame.

Table: The main frame

| Choice | What it opens |
| --- | --- |
| Office of player | The Office: the Filecabinet, the Wastebasket, Other Users and Preferences. |
| Programs | The programs that are installed. ENTER runs one. |
| System Administration | Machine Information, File Systems and Software Installation. |
| UNIX System | A shell of its own. Type exit at it to come back to PACE. |
| Exit PACE | Leaves PACE and gives the terminal back. |

{{table}} shows the keys. The labels on the bottom line of the screen name the function keys.

Table: The keys in PACE

| Key | What it does |
| --- | --- |
| Up, Down, Home, End, Page Up, Page Down | Move in the frame. |
| Enter or F2 | ENTER: opens the item. |
| F1 | HELP: opens a help frame. |
| F3 | PREV-FRM: goes to the frame before this one. |
| F4 | NEXT-FRM: goes to the frame after this one. |
| F5 or Esc | CANCEL: closes the frame on top. On the last frame it leaves PACE. |
| F6 | CMD-MENU: opens the command menu. |
| A letter | Moves to the next item that starts with that letter. |

A mouse click brings a frame to the front and picks its item. A second click on the same item opens it.

## Opening a file from PACE

1. Type pace and press [[Enter]].
2. Choose Office of player and press [[Enter]].
3. Choose Filecabinet and press [[Enter]]. It opens your home folder, /usr/player.
4. Move to a file with the arrow keys, and press [[Enter]]. The file opens in vi ([](jsc:vi)).
5. Leave vi with :wq to keep the changes, or with :q! to drop them. When PACE says "Press ENTER to return to PACE.", press [[Enter]].

## The Office

The Filecabinet is your home folder. The Wastebasket is the folder WASTEBASKET inside it, and it shows "(empty)" until you put something there: rm deletes a file for good, and does not move it to the Wastebasket. Other Users lists the folders under /usr, except bin, lib and player, and says "(no other users)" when there are none. Preferences is dimmed, because there is nothing to set.

## Reading a folder

A folder frame is titled with its name and its path, and it lists what is in the folder, with the kind of each thing beside it. A Sigma listing is a program in the Sigma language, explained in [](jsc:sigma_two_languages).

{{table}} shows what ENTER does on each kind.

Table: What ENTER does on each kind of entry

| Kind | What ENTER does |
| --- | --- |
| Directory | Opens the folder. |
| Sigma listing, a file ending in .sg | Opens the file in vi. |
| Sigma# listing, a file ending in .sgs | Opens the file in vi. |
| Executable, a file in /usr/bin or /bin | Runs it, when it is a program you built yourself. Start an installed one from Programs. |
| Standard file | Opens the file in vi. |

[[F6]] opens the command menu, except on a Sigma listing, where it hands the file to the sigma command. The menu's items are cancel, exit, help, next-frm, prev-frm, refresh, run and unix-system. The item refresh reads the folder again, which you need after a file has changed under it.

The item run opens a command line. Type a UNIX command, press [[Enter]], and read its output; [[Esc]] or [[F5]] cancels the line. When the command ends, PACE says "Press ENTER to return to PACE."

## System Administration

Its three items run commands you could type at the prompt, and show what they print.

Table: What the items run

| Item | Command it runs |
| --- | --- |
| Machine Information | `uname -a` |
| File Systems | `df` |
| Software Installation | `installpkg` |

Software Installation installs the program on the medium in the drive ([](jsc:installpkg)). A program installed while PACE is open shows in Programs the next time you start PACE.

```command
id: jsc:command/unix/pace
```

## If something goes wrong

> [!PROBLEM] Preferences is dimmed.
> It is always so: the line under the frames says "Nothing to set on this machine."

> [!PROBLEM] The Other Users frame says "(no other users)".
> Nobody else has a folder under /usr on this computer. Your own is in the Filecabinet.

> [!PROBLEM] ENTER on a program in /usr/bin says that it was not found.
> Start it from the Programs frame, or type its name in the UNIX System shell.

> [!PROBLEM] You want to run a Sigma listing, and ENTER opens it in vi.
> A listing is compiled before it runs. Choose UNIX System, and compile it there with scc ([](jsc:sigma_c_programs)).

> [!SEE] jsc:installpkg, jsc:vi, jsc:cde_on_system_v
