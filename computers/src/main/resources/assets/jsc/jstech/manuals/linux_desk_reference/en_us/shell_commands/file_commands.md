---
section: shell_commands
order: 251
---
# Working with files and folders

Most of your work on a Unix system is with files and folders: you list them, move between them, read them, copy, rename and delete them. Every Unix system has these commands with nothing to install, and they work on the system disk and on any disk in a drive ([](jsc:file_tree)).

Most of them say nothing when they succeed, and that is the good answer. When one lacks something, it says how it is typed. Here cat got no file name:

```session
{"lines": [{"prompt": "player@ubuntu:~$ ", "text": "cat", "typed": true}, {"text": "usage: cat <file>"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

To try them, make a small file of your own:

1. Type write notes.txt followed by the text you want in the file.
2. Type cat notes.txt to read the file back.
3. Type ls to see the file in the folder.

For a text of more than one line, use an editor ([](jsc:editors_overview)).

## The commands

Folder names end with a slash in the ls listing, so you can tell files and folders apart at a glance. ls -l gives each a line of its own, with its size.

```command
id: jsc:command/linux/ls
```

```command
id: jsc:command/linux/cd
```

```command
id: jsc:command/linux/pwd
```

```command
id: jsc:command/linux/cat
```

```command
id: jsc:command/linux/mkdir
```

```command
id: jsc:command/linux/touch
```

```command
id: jsc:command/linux/write
```

mkdir makes one folder, inside a folder that is there. With -p it makes every folder on the way too: mkdir -p notes/2026/june.

cp makes a copy of a file, and mv moves or renames one. If the last name is a folder, the file goes into it under the name it has, and then you can name several files at once: cp a.txt b.txt notes. A whole folder is copied with -r, which takes everything in it along: cp -r notes old_notes.

Both write over a file that is there already, without a word. Look with ls before you type a name twice, or give -n, which leaves a file that is there as it is.

```command
id: jsc:command/linux/cp
```

```command
id: jsc:command/linux/mv
```

rm deletes files for good: they do not pass through the trash of the desktop. With -i it asks about each one first. rmdir removes a folder once it is empty, and rm -r removes a folder with everything in it.

```command
id: jsc:command/linux/rm
```

```command
id: jsc:command/linux/rmdir
```

run carries out an .iql file, a list of statements for the network ([](jsc:iql)). du says how much room the files of this folder take, and df how full each drive is.

```command
id: jsc:command/linux/run
```

```command
id: jsc:command/linux/du
```

```command
id: jsc:command/linux/df
```

## Formatting a partition on Linux

The mkfs.ext4 command makes a new, empty file system on one partition, such as /dev/sdb1, the first of the second disk. Type lsblk first to see the partitions there are ([](jsc:disk_commands)).

```command
id: jsc:command/linux/mkfs.ext4
```

> [!WARNING] mkfs.ext4 erases the whole partition. Everything on it is lost, and the erase cannot be undone.

## Archives and revisions

67ark packs files into one archive and takes them out again, with the letters of 7-Zip: 67ark a packs, 67ark x takes out and 67ark l lists ([](jsc:archiver)). Knot keeps the revisions of a file on a KnotHub, as git does: knot push sends a file with a message, knot pull writes it back and knot log lists its revisions ([](jsc:knot_and_knothub)). Each is a program you install first, from its disc or by its name from the Mirror ([](jsc:programs)).

```command
id: jsc:command/linux/67ark
```

```command
id: jsc:command/linux/knot
```

## If something goes wrong

> [!PROBLEM] The command answers with a line that starts with usage.
> It lacks a name. The line shows what goes after it: usage: cat <file> asks for the name of a file.

> [!PROBLEM] The answer ends in "No such file or directory".
> Nothing of that name is in the folder you are in. Type ls to see the names, or pwd to see the folder. If you were making a file or a folder, the one it goes in is missing: make it first, with mkdir.

> [!PROBLEM] The answer ends in "No space left on device".
> The disk is full. Type df to see how full each one is, then delete files or move them to another drive.

> [!PROBLEM] cp says "-r not specified; omitting directory".
> You named a folder. Type cp -r to copy it with everything in it.

> [!PROBLEM] The answer ends in "Is a directory".
> rm deletes files only, unless you give it -r, and cat reads files only.

> [!PROBLEM] The answer of rmdir ends in "Directory not empty".
> Delete the files in it first, or move them out. rm -r deletes the folder and the files together.

> [!PROBLEM] The mkfs.ext4 command says the file you named does not exist.
> Name a partition and not a disk, such as /dev/sdb1. lsblk lists them.

> [!SEE] jsc:file_tree, jsc:text_tools
