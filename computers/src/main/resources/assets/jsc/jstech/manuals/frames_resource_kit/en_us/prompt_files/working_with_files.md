---
section: prompt_files
order: 236
---
# Working with files and folders

Most of the prompt's work with files is this: you list them, move between folders, copy, rename and delete them. Each verb takes its words in the order the table shows, and each one has a page of its own below. How to name a file in another folder or on another drive is in [](jsc:paths_and_drives).

These verbs need a machine with a file system. They work on MC-DOS and on every Frames. MC-NET has no folders, and verbs of its own for its files.

> [!DEFINE] Extension
> The letters after the last dot in a file name. They tell the system what kind of file it is.

> [!DEFINE] Read-only
> A file that you can read, but cannot change or delete.

{{table}} shows the file verbs.

Table: The file verbs

| Verb | Words after it, and what it does |
| --- | --- |
| `dir` | Takes an optional folder. Lists the files and folders in it. |
| `cd (chdir)` | Takes an optional folder. Shows the folder you are in, or changes to the folder you name. |
| `type` | A file name. Prints the lines of the file. |
| `write (save)` | A file name, then the text. Creates the file, or overwrites it, with the text. |
| `del (erase)` | A file name. Deletes one file. |
| `copy` | A source, then a destination. Copies a file, or a folder tree within one drive. |
| `move` | A source, then a folder. Moves a file or a folder tree into that folder. |
| `ren (rename)` | A file name, then the new name. Renames the file in place; it does not move it. |
| `mkdir (md)` | A folder name. Creates the folder. |
| `rmdir (rd)` | A folder name. Removes the folder, if it is empty; with /s, with all that is in it. |
| `tree` | No words. Draws the folders inside the one you are in. |
| `run` | An .iql file name. Runs the file as IQL statements, the network's query language. |

A first turn with them, from the top of the disk:

1. Type mkdir WORK, then cd WORK. The prompt now reads C:\\WORK>.
2. Type write NOTES.TXT buy more disks. It answers "wrote NOTES.TXT".
3. Type dir, and the file is on the list. Type type NOTES.TXT to read it.
4. Type copy NOTES.TXT C:\\ to put a copy at the top of the disk.
5. Type del NOTES.TXT, then cd .. and rmdir WORK to clear up.

A name with a space in it goes in double quotes, in every one of them.

## Listing

dir lists the folder you name, or the folder you are in. Each row shows when the item was last written, its size and its name. A folder shows <DIR> in place of a size, and a read-only file has [RO] after its name. The last line counts the files and the folders and gives the total size in mB, a thousandth of the room one item takes. An empty folder says File Not Found. With a star, dir lists only what matches: dir \*.txt.

{{table}} shows the switches that change the list. They go before the folder or after it, and you can use several at once: dir /S /B \*.txt.

Table: The switches of dir

| Switch | What it does |
| --- | --- |
| `/S` | Lists the folders inside it too, one after the other. |
| `/B` | Prints the names and nothing else. |
| `/W` | Prints the names across the screen. |
| `/P` | Stops at each screen until you press a key. |
| `/A:D` | Lists folders only. /A:-D lists files only. |
| `/O:N` | Puts the list in order of name. S is for the size, D for the date, E for the extension and G for the folders first; a dash before the letter turns the order round. |

```command
id: jsc:command/mc_dos/dir
```

cd with no words prints the folder you are in. cd with a folder changes to it. A drive letter alone goes to the root of that drive ([](jsc:paths_and_drives)).

```command
id: jsc:command/mc_dos/cd
```

tree draws the folders inside the one you are in, one level down. With none, it says "No subfolders exist".

```command
id: jsc:command/mc_dos/tree
```

## Reading and writing

type prints each line of a file. An empty file prints the dim line "(empty file)". A .dat file is refused, because it is the view of a disk's items. For a long file, more stops at each screen ([](jsc:dos_text_tools)).

```command
id: jsc:command/mc_dos/type
```

write takes the file name, then everything after it as the text, on one line. The extension decides the kind of file, and one the system does not know is kept as text. The kinds that programs make themselves, such as log, craft and dat, cannot be written by hand. On success write prints "wrote" and the file name. For a longer text use an editor ([](jsc:prompt_editors_and_sigma)).

```command
id: jsc:command/mc_dos/write
```

## Deleting, copying and moving

del deletes one file and prints "deleted" and its name. There is no recycle bin at the prompt. A .dat file cannot be deleted. The system's own files can: C:\\Frames and C:\\DOS hold what the computer starts from, so leave them alone.

```command
id: jsc:command/mc_dos/del
```

copy copies one file, or a whole folder tree within one drive. When the destination is a folder, the copy goes into it and keeps its name. A star copies every file that matches: copy \*.txt C:\\NOTES. Between drives it copies files only, and on success it prints "1 file(s) copied." When a file of that name is there already, copy and move ask "Overwrite NAME? (Yes/No/All)" before they write over it, and /Y at the end of the line answers yes beforehand. A file another computer shares can be copied by its network name, but not moved ([](jsc:shared_folders)).

```command
id: jsc:command/mc_dos/copy
```

move takes the same words as copy. It moves a file or a folder tree into another folder, and between drives it moves files only. On success it prints "1 file(s) moved."

```command
id: jsc:command/mc_dos/move
```

ren changes a name in place, and says nothing when it worked. ren does not move the file, so use move for that.

```command
id: jsc:command/mc_dos/ren
```

## Folders

mkdir creates a folder, and says nothing when it worked. Some drives are flat and hold no folders at all, and mkdir refuses them.

```command
id: jsc:command/mc_dos/mkdir
```

rmdir removes a folder, but only an empty one. rmdir /s removes it with every file and folder in it, and asks nothing first, so look inside with dir before you type it.

```command
id: jsc:command/mc_dos/rmdir
```

## Running an IQL file

run runs an .iql file, as if you had typed its statements with iql ([](jsc:network_verbs)). Only .iql files run. A result prints in green on success and in red on failure. That is on MC-DOS: in the window of a Frames desktop, run opens programs instead ([](jsc:programs_by_name)), so open the file in the IQL Server Management Studio there ([](jsc:studio_overview)).

```command
id: jsc:command/mc_dos/run
```

## Archives and revisions

67ark packs files into one archive and takes them out again, with the letters of 7-Zip: 67ark a packs, 67ark x takes out and 67ark l lists ([](jsc:archiver)). Knot keeps the revisions of a file on a KnotHub: knot push sends a file with a message, knot pull writes it back and knot log lists its revisions ([](jsc:knot_and_knothub)). Each is a program you install first ([](jsc:software_verbs)).

```command
id: jsc:command/mc_dos/67ark
```

```command
id: jsc:command/mc_dos/knot
```

## Whole folders, on Frames

xcopy copies the files of a folder into another, and makes that other one when it is not there. With /S it takes the folders inside it too, from one drive to another, where copy would take files only. xcopy C:\\WORK D:\\WORK /S keeps a second copy of a whole project. For a file of the same name already there, it asks first; /Y answers yes to every one.

```command
id: jsc:command/frames/xcopy
```

robocopy does the same, from Frames 7 on, and replaces what is there without being told to.

```command
id: jsc:command/frames/robocopy
```

## If something goes wrong

> [!PROBLEM] NAME: .dat files are read-only (use the Network Interactor to access items)
> A .dat file is the view of the disk's items. To move items, use interac ([](jsc:network_verbs)).

> [!PROBLEM] NAME: .log files cannot be edited
> Programs write this kind of file, not you. For the network's log, see [](jsc:cancelling_and_the_log).

> [!PROBLEM] NAME: .craft files cannot be edited
> A pattern is written in the Pattern Studio, not by hand ([](jsc:pattern_studio)).

> [!PROBLEM] NAME: not enough free space on the disk
> Delete a file you no longer need, or use a larger disk.

> [!PROBLEM] The directory is not empty.
> Delete the files in the folder first, or type rmdir /s to remove it with all of them.

> [!PROBLEM] Directories are not supported on this drive.
> This drive is flat and holds no folders. Put the folder on another drive.

> [!PROBLEM] The file cannot be copied onto itself.
> The two names on the line are one and the same file. Give the copy another name or another folder.

> [!PROBLEM] NAME: the destination is read-only
> Copy or move the file into a folder that you can write to.

> [!SEE] jsc:paths_and_drives, jsc:dos_text_tools, jsc:storage
