---
section: frames_everyday
order: 221
---
# Notepad

Notepad writes and changes text files. It comes with every Frames, and a file that ends in .txt opens in it when you double-click it.

It is for text, not for programs: it has no colours for code and nothing to build it with. To write Sigma, use an editor made for that ([](jsc:sigma_editors)).

```drawing jsc:desktop 97 Notepad on Frames XP.
{"system":"jsc:frames_xp","windows":[{"program":"jsc:editor","x":6,"y":6,"w":300,"h":190,"example":"plan"}],"zoom":1.25}
```

## Notepad on your Frames

Notepad changed over the years, and each Frames has the one of its time. {{table}} tells them apart.

Table: Notepad by system

| System | What it has |
| --- | --- |
| Frames 95 | One page to a window. The menus are File, Edit, Search and Help. Word Wrap, in Edit, begins off. |
| Frames XP to 10 | One page to a window, with Format and View. The status bar says the line and the column. |
| Frames 11 and 12 | A tab for each file, up to 8. The gear at the right has the settings. |

Up to Frames 10, opening another file takes the place of the one in the window, and Notepad asks first when there are changes to save. To see two files at once, open Notepad twice.

## Writing and saving

1. Press [[Ctrl]]+[[S]] to save the file under its name.
2. If the file has no name yet, a file window opens: pick a folder, type a name, and save it there. Save As... opens the same window for a file that has one, to keep a copy under another name.

A star before the name, at the top, means there are changes you have not saved. If you leave Notepad open and get up, it is all there for whoever sits at the computer next.

Table: Keys in Notepad

| Key | What it does |
| --- | --- |
| `Ctrl+S, Ctrl+Shift+S` | Saves the file, or saves it under another name. |
| `Ctrl+O, Ctrl+N` | Opens a file, or begins a new one. |
| `Ctrl+P` | Prints the file on a printer linked to the computer. |
| `Ctrl+F, F3` | Looks for some words, and goes on to the next place that has them. |
| `Ctrl+H` | Changes some words for others. |
| `Ctrl+G` | Goes to a line. |
| `F5` | Writes the hour and the day of the world. |
| `Ctrl+Z, Ctrl+Y` | Take back the last edit, and put it back. |
| `Ctrl+X, Ctrl+C, Ctrl+V` | Cut, copy and paste. |
| `Ctrl+A` | Selects the whole text. |
| `Ctrl and the wheel` | Makes the letters bigger or smaller. |
| `Shift and the wheel` | Slides the text sideways, to read a line longer than the window. |
| `Ctrl+W, Ctrl+Tab` | Closes the tab, or goes to the next one, on Frames 11 and 12. |

## Pages with styles

Notepad writes plain letters: no bold, no colours and no sizes for a part of the text. A file that ends in .rtf has them, and it is written in SimpleText or TextPad, on a Quince ([](jsc:quince_desktop)). Notepad opens such a file and shows its words, and the styles are still there after you save it.

> [!DEFINE] Word Wrap
> Showing a line longer than the window on more than one row. The file does not change.

> [!DEFINE] Rich Text
> A text file that also keeps the look of its letters. Its name ends in .rtf.

## If something goes wrong

> [!PROBLEM] It says "Cannot save a .dat file".
> A .dat file is read-only: you can read it, but Notepad cannot save it ([](jsc:file_explorer)).

> [!PROBLEM] It says "Too long to save", with the length and the limit in characters.
> Shorten the text, or split it into two files. A file holds up to 1,048,576 characters.

> [!PROBLEM] It says "Path too long to save to", with the length and the limit in characters.
> Use a shorter name or fewer folders. A path holds up to 160 characters.

> [!PROBLEM] It says "Only 8 files at once".
> Close a tab with [[Ctrl]]+[[W]] first.

> [!PROBLEM] It says a file "is too large to open here".
> Notepad leaves the file as it is, so nothing is lost.

> [!SEE] jsc:file_explorer, jsc:printers, jsc:desktop_program_names
