---
section: dos_basics
order: 203
---
# The prompt, the drives and the paths

MC-DOS waits for you at the prompt, the line where you type a command and press [[Enter]]. There are no windows and no icons: every job is a word you type. The prompt shows where you are: the folder you are in, then a greater-than sign. At the top of the system disk it reads C:\\>, and in a folder called SYSTEM it reads C:\\SYSTEM>. A command works on the folder the prompt shows, unless you name another place.

Two words are enough to begin. Type dir to see what is in the folder, and help to read about every command.

Every disk and drive has a drive letter: a letter and a colon, such as C:. Type the letter and the colon to change drive, for example D:. You then stand at the top folder of that drive. MC-DOS keeps no current folder for each drive, so a drive does not remember where you were.

{{table}} shows the drive letters.

Table: The drive letters

| Letter | Which drive it is |
| --- | --- |
| `C:` | The disk, or the partition of a disk, that MC-DOS started from. |
| `A: and B:` | The first two floppy drives. A third one takes a letter from D: up. |
| D: and up | The other disks in the disk slots and their partitions, then the other drives: the readers, the Dock Station bays and the ones in the case's front. |

Each drive takes the lowest letter free for its kind when it first joins the computer, and keeps it. A floppy drive that had another letter in an older world keeps that one.

Removable drives are the ones you join to the computer ([](jsc:drives)). Data disks are the disks in its slots ([](jsc:disks)). A partition in a file system MC-DOS cannot read, such as one Linux made, gets no letter.

{{table}} shows what you type at the prompt.

Table: Typed at the prompt

| Typed | What it means |
| --- | --- |
| `D:` | Changes to drive D: and its top folder. |
| `D:DIR` | The folder DIR at the top of drive D:. |
| `\` | The top folder of the current drive. |
| `\DIR` | The folder DIR at the top of the current drive. |
| `..` | The folder above; at the top folder it stays put, with no error. |

A path is the full address of a file or a folder: its drive, its folders and its name. A path can join the folders with a backslash or a slash, so C:\\DOS\\README.TXT and C:/DOS/README.TXT name the same file.

When you type only a word, MC-DOS takes it for a command first, its own or one an installed program brought. After that it looks for a batch file of that name in the folder you are in, a file that ends in .BAT and holds commands, one a line. Last, it looks for a program you built, in the folder you are in and then in the folders of the search path, the list kept in the PATH setting.

To run a program that is in another folder, type its full path, such as C:\\TOOLS\\HELLO.

The commands for folders are dir, cd, mkdir and rmdir. dir lists a folder, cd shows the current folder or changes it, mkdir makes a folder and rmdir removes an empty one. [Working with files and folders](jsc:working_with_files) explains them all.

Press [[Tab]] and the prompt finishes the word you are typing: a command at the start of the line, a folder after cd, a file or a folder after type. When several names fit, each press shows the next one and [[Shift]]+[[Tab]] the one before. The prompt shows one name at a time and never a list of them. [[Esc]] puts back what you had typed.

Type a command's name, a space and /? to read its page at the prompt. Typing help dir opens the page of dir in the full-screen help ([](jsc:dos_help)).

```drawing jsc:console 97 The prompt shows the folder you are in.
{"system":"jsc:mc_dos","lines":["C:\\>CD DOS",""],"prompt":"C:\\DOS>","zoom":2}
```

> [!DEFINE] Prompt
> The line where MC-DOS waits for a command. It shows the current folder and a greater-than sign.

> [!DEFINE] Drive letter
> The name a disk or a drive has on MC-DOS: a letter and a colon, such as C:.

> [!DEFINE] Path
> The full address of a file or a folder: its drive, its folders and its name.

> [!DEFINE] Search path
> The list of folders MC-DOS searches for a program when you type only the program's name.

## If something goes wrong

> [!PROBLEM] The prompt says "Bad command or file name".
> No command or program of that name is in the folder you are in or on the search path. Check the spelling, or type the full path, such as C:\\TOOLS\\HELLO. [Finding a command](jsc:finding_a_command) explains the rest.

> [!PROBLEM] The prompt says "E:\\ The system cannot find the drive specified."
> The machine has no drive with that letter. Type one of the letters in {{table:-2}}.

> [!PROBLEM] The prompt says "D:\\ The device is not ready."
> The drive has no disk in it. Put a disk or a medium in the drive ([](jsc:drives)).

> [!PROBLEM] The prompt says "no system disk or OS installed".
> The computer has no system disk any more: it was taken out. Put it back in its slot, or install MC-DOS on another disk ([](jsc:dos_install)).

> [!PROBLEM] The prompt says "The system cannot find the path specified."
> The folder does not exist. List the folder with dir, then type the name again.

> [!PROBLEM] The prompt says "The directory is not empty."
> Delete the files in the folder first, then remove the folder with rmdir.

> [!SEE] jsc:working_with_files, jsc:paths_and_drives
