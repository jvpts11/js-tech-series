---
section: dos_basics
order: 205
---
# The system's own files

When MC-DOS is installed, the system disk, C:, shows you some files you never put there. They are the system itself, and the folder of each program you installed. MC-DOS builds them from what is installed each time the disk is read, and they sit at the top of C: and in its DOS folder. Their room is part of the 4 MB the system takes and of what each program takes.

{{table}} shows the files of the system disk.

Table: The files of the system disk

| File or folder | What it is |
| --- | --- |
| `DOS\` | The folder of the system's own files. |
| `TEMP\` | A folder for things you keep for a while. It starts empty. |
| `AUTOEXEC.BAT` | The startup file, with the PATH line. |
| `CONFIG.SYS` | The configuration file, whose lines have no effect on this system. |
| `COMMAND.COM` | The command interpreter: the program that reads what you type and runs it. |
| `MCDOS.SYS` | The system itself. |
| `DOS\HIMEM.SYS` | The memory driver of the system. |
| `DOS\README.TXT` | The notes of the system, which tell you to type HELP for the commands. |
| `DOS\*.COM, DOS\*.EXE` | The system's tools, such as EDIT.COM, FORMAT.COM and FDISK.EXE. |
| `PROGRAM\` | The folder of an installed program, named with up to eight capital letters. |
| `PROGRAM\PROGRAM.EXE` | The program itself. |
| `PROGRAM\README.TXT` | The notes of that program. |

You can read the text ones with type, for example type C:\\AUTOEXEC.BAT.

AUTOEXEC.BAT holds three lines: @ECHO OFF, PROMPT $P$G and a PATH line. The PATH line lists the DOS folder first, then the folder of each installed program in the order they were installed. When you type only the name of a program you built, MC-DOS searches the folder you are in and then the folders on that line. If AUTOEXEC.BAT or its PATH line is missing, it searches the DOS folder only.

The PROMPT line does not set your prompt. The prompt always shows the folder you are in and a greater-than sign ([](jsc:dos_prompt)).

CONFIG.SYS holds the lines DEVICE=C:\\DOS\\HIMEM.SYS, DOS=HIGH, FILES=30 and BUFFERS=20. The file is there for you to read, but its lines have no effect on this system.

## Deleting them

Nothing protects these files: del takes any of them away, and it stays gone until you install the system or the program again. A running computer does not mind, because the system is already in its memory. The next start is where you feel it, as {{table}} shows.

Table: What a deleted file costs

| File deleted | What happens |
| --- | --- |
| `MCDOS.SYS or COMMAND.COM` | The computer does not start. |
| `DOS\HIMEM.SYS` | MC-DOS reaches only 1 MB of memory, which it needs whole for itself, so no program opens. |
| The files of a program | They come back when you install that program again. |

> [!WARNING]
> Do not delete MCDOS.SYS or COMMAND.COM: without them the computer does not start again until you repair it.

## If something goes wrong

> [!PROBLEM] The computer stops with "Non-System disk or disk error. Replace and press any key when ready".
> MCDOS.SYS or COMMAND.COM is gone from the system disk. Start the computer from the MC-DOS floppy and install over the system: your own files stay ([](jsc:dos_install)).

> [!PROBLEM] You type the path of an installed program, such as C:\\LITHO\\LITHO.EXE, and the prompt says "command not found".
> An installed program starts by its command, from any folder. Type the command alone, such as litho.

> [!PROBLEM] You expect the PROMPT line to change the prompt, and it does not.
> The prompt always shows the folder and a greater-than sign. No line of AUTOEXEC.BAT changes it ([](jsc:dos_prompt)).

> [!SEE] jsc:dos_prompt, jsc:dos_shell
