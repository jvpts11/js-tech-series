---
section: frames_everyday
order: 221
---
# The Editor

The Editor writes and changes text files. It comes with every Frames, and a file that ends in .txt opens in it when you double-click it. Each file you open gets a tab of its own, and you can have up to 8 files open at once. It shows line numbers, so you can find your place, and the line and column of the cursor in the status bar.

It is for text, not for programs: it has no colours for code and nothing to build it with. To write Sigma, use an editor made for that ([](jsc:sigma_editors)).

Along the top are the buttons Open, Save, Save As, Print, Find and Go to. Each has a key too.

## Keys

Table: Keys in the Editor

| Key | What it does |
| --- | --- |
| `Ctrl+S` | Saves the file. A file with no name asks where to save it, and under what name. |
| `Ctrl+O` | Opens a file through the system's file window. |
| `Ctrl+P` | Prints the file on a printer linked to the computer. |
| `Ctrl+F` | Opens the find bar. |
| `Ctrl+G` | Opens the find bar in Go to line mode. |
| `Ctrl+N` | Opens a new tab with a new file. |
| `Ctrl+W` | Closes the current tab. |
| `Ctrl+Tab` | Switches to the next tab. |
| `Ctrl+Z, Ctrl+Y` | Take back the last edit, and put it back. |
| `Ctrl+X, Ctrl+C, Ctrl+V` | Cut, copy and paste. |
| `Ctrl+A` | Selects the whole text. |
| `Ctrl and the wheel` | Makes the letters bigger or smaller. |
| `Shift and the wheel` | Slides the text sideways, to read a line longer than the window. |
| `Enter` | While the find bar has focus, runs its action. |
| `Esc` | While the find bar is open, closes it and returns to the text. |

## The find bar

Press [[Ctrl]]+[[F]] to open the find bar, which offers Replace, Next and Replace all, and says how many times the text is in the file. Press [[Ctrl]]+[[G]] to use the same bar to go to a line: the bar then offers Go to and Go.

## Saving and closing

1. Press [[Ctrl]]+[[S]] to save the file under its name.
2. If the file has no name yet, a file window opens: pick a folder, type a name, and save it there. Save As opens the same window for a file that has one, to keep a copy under another name.
3. Look at the title of the window: a star before the name means there are changes you have not saved.
4. Press [[Ctrl]]+[[W]] to close the tab. With changes not saved, the status bar says so: press [[Ctrl]]+[[W]] again to throw them away.

> [!DEFINE] Tab
> One open file in the Editor. The Editor keeps up to 8 tabs at once.

> [!DEFINE] Find bar
> The strip where you type what to find. It also does the Go to line action.

## If something goes wrong

> [!PROBLEM] The Editor says "Cannot save a .dat file".
> A .dat file is read-only: you can read it, but the Editor cannot save it ([](jsc:file_explorer)).

> [!PROBLEM] The Editor says "Too long to save", with the length and the limit in characters.
> Shorten the text, or split it into two files. A file holds up to 32,767 characters.

> [!PROBLEM] The Editor says "Path too long to save to", with the length and the limit in characters.
> Use a shorter name or fewer folders. A path holds up to 160 characters.

> [!PROBLEM] The Editor says "Only 8 files at once".
> Close a tab with [[Ctrl]]+[[W]] first.

> [!PROBLEM] The Editor warns about unsaved changes when you close a tab, and asks you to close again to discard them.
> Save with [[Ctrl]]+[[S]], or close the tab again to discard the changes.

> [!PROBLEM] The Editor says a file "is too large to open here".
> The Editor leaves the file as it is, so nothing is lost.

> [!SEE] jsc:file_explorer, jsc:printers
