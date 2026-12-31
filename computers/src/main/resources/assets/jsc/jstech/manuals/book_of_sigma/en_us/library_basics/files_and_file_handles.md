---
section: library_basics
order: 440
---
# Files: whole files and files you open

A file is a named piece of data on a disk. Its path is its full name: the drive letter that names the disk, then the folders, then the file's own name, as in C:/data/stock.txt. A program keeps in files what has to last after it ends, or what another program will read.

There are two ways to work on a file. File works on a whole file at once: it reads all of it, or writes all of it. File.Open gives you a FILE instead, which you read and write a piece at a time until you close it. In Sigma#, both are in System.IO.

```sgs Diary.sgs
using System.IO.*;
using System.Utils.*;

namespace Garage;

class Diary
{
    static void Main()
    {
        string path = "C:/diary.txt";
        if (!File.Append(path, "Day " + Time.Day + "\n"))
        {
            Console.PrintLine("The line was not written");
            return;
        }
        string all;
        if (File.TryRead(path, out all))
        {
            Console.Print(all);
        }
    }
}
```

This program adds a line to the file each time it runs, and then prints the whole file. The \\n ends the line in the file.

## Paths

Write a path with slashes, as C:/diary.txt, or with backslashes written twice, as C:\\\\diary.txt, since one backslash alone means something else between quotes. A program may use both on every system. On Linux and the other Unix systems, a path starts with a slash instead: /home/diary.txt.

A path that starts at neither is read from the folder the machine's own prompt is in, which is the top of C: on MC-DOS and Frames, and your home folder on a Unix system. That folder changes when somebody types cd there, so write the whole path in a program that has to find its files again.

A folder another computer shares is reached with its name in front: //lab/pub/note.txt is the file note.txt in the folder pub of the computer lab ([](jsc:shared_folders)).

## Whole files

Table: File members

| Member | What it does |
| --- | --- |
| `File.Exists(path)` | Yes when the file can be read. |
| `File.Read(path)` | The whole text of the file. Stops the program when the file is missing. |
| `File.TryRead(path, out text)` | True and the text when the file is read. False and empty text otherwise. Sigma# only. |
| `File.Write(path, text)` | Replaces the file with the text. False when the write did not happen. |
| `File.Append(path, text)` | Adds the text to the end of the file, and makes the file when there is none. False when the add did not happen. |
| `File.Delete(path)` | Removes the file. False when refused. |
| `File.MkDir(path)` | Makes a folder. False when refused. Sigma# only. |
| `File.List(path)` | The names in a folder, as a list. A folder's name ends in a slash. Sigma# only. |
| `File.Open(path, mode)` | Opens a file to work on it piece by piece: gives a FILE, or null. Version 2. |
| `File.Move(from, to)` | Renames the file, or moves it to another folder. False when refused. Version 2. |
| `File.Size, File.Changed, File.Watch` | A file's size, when it last changed, and being told when it changes: version 3 ([](jsc:folders_library)). Sigma# only. |

Exists, Read and TryRead only look at a file. Write, Append, Delete, MkDir and Move change the disk, and each of them answers true when the change happened. When one answers false, Program.LastError() says which file it was about, and the list of problems below says why it may be.

A read costs 50 instructions and a write costs 100 instructions, and each 4 KB adds a little more, so do not read a file on every tick. All prices are in [](jsc:call_costs).

## A missing file

File.Read stops the program when the file is missing or cannot be read. The console then shows the file's message, such as "stock.txt: file not found". Use File.TryRead when you want to ask first and carry on either way. In Sigma, which has no TryRead, ask with File.Exists, or open the file with fopen.

## Files you open: FILE

A FILE is a file the program has opened. It came in version 2, and all its members are version 2 too. The program works on its own copy of the text, and nothing reaches the disk until you call Close, or until the program ends with the file still open.

{{table}} shows the members of FILE. You write them after the name of your variable: file.ReadLine(out line).

Table: FILE members

| Member | What it does |
| --- | --- |
| `FILE.Close()` | Writes the text to the disk, if it changed, and closes the file. |
| `FILE.ReadLine(out line)` | Gives the next line. False at the end, with an empty line. |
| `FILE.Read()` | The next character as a number, or -1 at the end. |
| `FILE.Scan(out value)` | Reads one value of the variable's type: 1 when there was one, 0 when not. |
| `FILE.Write(text)` | Writes the text into the file. |
| `FILE.Write(char)` | Writes one character. |
| `FILE.Seek(place)` | Moves to a place, counted in characters from the start and kept between 0 and the length of the file. |
| `FILE.Position` | The place now, in characters from the start. |
| `FILE.AtEnd` | Yes when the place is at the end of the file. |

Write puts the text where the place is, over what was there. In a file opened with a or a+, it always goes at the end.

Most programs work on a FILE with the old names, fopen, fgets, fprintf and fclose, and Sigma has no other way to read a line ([](jsc:standard_functions)).

```sgs Lines.sgs
using System.IO.*;

namespace Garage;

class Lines
{
    static void Main()
    {
        FILE file = File.Open("C:/diary.txt", "r");
        if (file == null)
        {
            Console.PrintLine("There is no diary yet");
            return;
        }
        int count = 0;
        string line;
        while (file.ReadLine(out line))
        {
            count++;
        }
        file.Close();
        Console.PrintLine(count + " lines");
    }
}
```

## Modes

The mode says how a file is opened. The letters b and t are ignored, so rb means r.

Table: Modes of File.Open

| Mode | What it does |
| --- | --- |
| `r` | Reads a file that exists. Gives null when it is missing. |
| `w` | Writes a file, and starts it empty. |
| `a` | Adds text at the end of the file. |
| `r+` | Reads and writes a file that exists. |
| `w+` | Writes a file that starts empty, and reads it too. |
| `a+` | Adds at the end, and reads too. |

> [!WARNING] Opening a file with w starts it empty, so the text it held is replaced by what the program writes.

> [!DEFINE] Mode
> The way a file is opened: reading, writing, adding at the end, or both with a plus sign.

## If something goes wrong

> [!PROBLEM] The program stops and says that the file was not found.
> Check the path, or use File.TryRead to ask first without stopping.

> [!PROBLEM] Write or Append gives false.
> The disk has no room left, the drive has no disk in it, or the name is one the drive does not accept. A shared folder may be open for reading only. And a file holds at most 1,048,576 characters: start a second one when the first is full.

> [!PROBLEM] Write gives false for a file ending in .dat, or for one of the system's own.
> A program writes its own .log, .ini and .sh files, but not those the system keeps, such as the ones in its own folders. Nor does it write a .dat file, a picture, music or a compiled program, which are not text. Choose another name, or another ending, such as .txt, .csv or .cfg.

> [!PROBLEM] Delete gives false for a .dat file.
> A .dat file stands for the items the disk holds. Take them out with the Network Interactor ([](jsc:network_interactor)).

> [!PROBLEM] Move gives false.
> A file of that name is already there, or the folder you named is not. Choose a new name, or delete the other file first. A file on another computer is never moved: read it with File.Read, write it with File.Write, then delete the original.

> [!PROBLEM] MkDir gives false.
> The folder is already there, the folder it should stand in is not, or the drive has no folders. Make the folder on a drive that supports folders.

> [!PROBLEM] Open gives null.
> Check that the mode is one {{table:-1}} lists, that the path is not blank, and that a file read in mode r exists. A program may also hold only so many files at once: 8 on a Vintage machine, 20 on a Legacy machine and 64 on every other era. Close a file you no longer need. Program.LastError() says which of these it was.

> [!PROBLEM] The program stops at Close, with a message about the file.
> The text could not be written, and the message says why: the disk is full, or the file is one of the system's.

> [!PROBLEM] The program stops and says that the file was opened with "r", which does not write.
> Open the file in a mode that writes, such as w, a or r+.

> [!PROBLEM] The program stops and says that the file was opened with "w", which does not read.
> Open the file in a mode that reads, such as r, r+ or a+.

> [!PROBLEM] The program stops and says that the file is closed.
> Open the file again with File.Open before you use it.

> [!SEE] jsc:folders_library, jsc:disks, jsc:drives
