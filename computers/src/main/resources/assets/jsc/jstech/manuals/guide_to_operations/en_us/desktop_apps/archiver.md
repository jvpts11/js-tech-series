---
section: desktop_apps
order: 83
icon: jsc:cd_rom
---
# 67ark

67ark packs many files into one archive that weighs less, and it takes them back out again. That is how a small disk is made to stretch: the archive takes less room than the files it holds. Text that repeats itself, such as a log, shrinks the most.

> [!DEFINE] Archive
> One file that holds other files, packed to weigh less. It ends in .ark.

> [!DEFINE] Pack
> To put files into an archive, which stores them in less room.

> [!DEFINE] Extract
> To copy files back out of an archive.

## Getting it

67ark is made by Vaultis, and no system comes with it. It needs 24 megabytes (MB) of disk space and a system with a desktop, whichever it is. Its CD is of the Legacy era: look in the chests of the abandoned buildings of that era ([](jsc:abandoned_buildings)), or buy it from a Programmer ([](jsc:computer_villagers)). A computer whose network has a Mirror that holds it installs it by name, and the name is `ark` ([](jsc:programs)).

## The window

The window does one of two jobs, and it says which one you are doing. Either an archive is open, and its contents are listed, or you are putting an archive together from files you chose on the disk.

Table: Columns of the archive list

| Column | What it shows |
| --- | --- |
| Name | The name of the file inside the archive. |
| Size | What the file weighs out of the archive, in bytes, kilobytes or megabytes. |
| Saved | How much packing saved of that file, in percent. The foot of the window gives the saving of the whole archive. |

To make an archive:

1. Press New.
2. Press Add and choose a file, once for each file you want to pack. Remove takes the selected one off the list.
3. Look at the last button of the bar. It reads Keep originals; press it to read Delete originals if the files should go once they are packed.
4. Press Pack, and give the archive a name and a folder.

It worked when the archive opens in the window, with the percentage it saved at the foot. To take files out:

1. Press Open and choose the archive.
2. Select a file and press Extract, or press Extract all.
3. Choose the folder they go to.

There is a shorter way once 67ark is installed. In Files, right-click a file or a whole folder and pick Compress to, or right-click an archive and pick Extract here ([](jsc:this_pc_and_desktop_tools)).

## At the prompt

67ark also works at the command prompt, with the letters of 7-Zip. A program can pack its own files this way.

{{table}} shows 67ark at the prompt.

Table: 67ark at the prompt

| Command | What it does |
| --- | --- |
| 67ark a logs.ark ops.txt | Packs ops.txt into logs.ark. If logs.ark is already there, the file is added to it, and takes the place of one of the same name. |
| 67ark x logs.ark | Takes every file out where the prompt stands. Give a folder after it to take them out there. A file that is already there is left as it is. |
| 67ark l logs.ark | Lists the files in the archive with their sizes. |

The archive packs its files together, so only the whole archive has a packed size. The list shows it beside the file when the archive holds one file, and on the total line otherwise.

```command
id: jsc:command/mc_net/67ark
```

## If something goes wrong

> [!PROBLEM] 67ark says that file is not an archive.
> Open only a file that ends in .ark.

> [!PROBLEM] 67ark says an archive holds at most 512 files.
> Pack the files into two archives.

> [!PROBLEM] 67ark says there is too much to pack into one archive.
> The files are too long to go in one archive. Pack them into two.

> [!PROBLEM] 67ark says another file of that name is already in the list.
> An archive keeps the names of its files without their folders, so two files of one name cannot share it. Rename one, or make a second archive.

> [!PROBLEM] The prompt does not know the command 67ark.
> 67ark is not installed on this computer. Install it first.

> [!SEE] jsc:programs, jsc:this_pc_and_desktop_tools
