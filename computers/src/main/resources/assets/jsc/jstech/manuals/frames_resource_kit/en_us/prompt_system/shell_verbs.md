---
section: prompt_system
order: 240
---
# The prompt's own commands

A few commands belong to the prompt itself. help lists the commands and explains each one, cls clears the window, echo prints the words you give it, and set gives a name a value. Most of them are on every system, and the table shows where each one runs.

Table: Where the prompt's own commands run

| Command | Systems |
| --- | --- |
| `help (?, commands)` | Every system but the BSDs. |
| `cls` | MC-DOS and the Frames editions. |
| `version (ver)` | MC-DOS and the Frames editions. |
| `echo` | Every system. |
| `whoami` | Every system. |
| `exit (logout)` | Every system. |
| `set` | Every system. |

## help

help with no words lists the commands this machine can run, one line each, with a summary of each. At the foot it says "'help <command>' for details". The list shows only the commands this machine has, not every command of its family ([](jsc:finding_a_command)).

help <command> shows the page of one command, such as help dir. On the Frames editions it prints it, and a last line gives the command's other names. On MC-DOS and MC-NET, help takes the whole screen, with the series' manuals beside the commands ([](jsc:dos_help)).

Table: Keys in the full-screen help

| Key | What it does |
| --- | --- |
| `Tab` | Picks a button or a link. |
| `Enter` | Follows the button or link that is picked. |
| `Alt+C` | Shows the contents. |
| `Alt+N` | Goes to the next topic. |
| `Alt+B` | Goes to the topic before. |
| `Alt+I` | Shows the index. |
| `Alt+S` | Finds a word. |
| `F3` | Finds the same word again. |
| `Esc` | Leaves the help. |

```command
id: jsc:command/mc_dos/help
```

## cls, version and echo

cls clears the window, and the scrollback goes with it.

```command
id: jsc:command/mc_dos/cls
```

version prints the line "J's Computers Shell v1.0" in the accent colour.

```command
id: jsc:command/mc_dos/version
```

echo prints the words that you give it, as you typed them. With an arrow it is a quick way to a file: echo buy more disks > NOTES.TXT ([](jsc:dos_text_tools)).

```command
id: jsc:command/mc_dos/echo
```

## whoami and exit

whoami prints this computer's name, its type and its node, one row each. A computer with no name shows (unnamed). At the end of a chain of remote sessions, it is how you know where you are.

```command
id: jsc:command/mc_dos/whoami
```

exit closes a remote session that you opened with ssh ([](jsc:network_verbs)), and a Megashell that you started in this window. With none of them left to close, it closes the prompt's own window. On MC-DOS, which has no windows, you leave the monitor with [[Esc]].

```command
id: jsc:command/mc_dos/exit
```

## title

On Frames, title gives the prompt's window another name, which is handy when you have several open: title Copying to the archive. With no words after it, the window has its own name again.

```command
id: jsc:command/frames/title
```

## set and variables

> [!DEFINE] Variable
> A name that the machine keeps with a value. You give it a value with set, and read it back between percent signs.

set with no words lists the names you have set on this machine. set NAME=value gives a name a value. set NAME= with nothing after the equals sign forgets the name. Names use letters, digits and underscores, and do not start with a digit.

It saves typing a long path again and again:

1. Type set BASE=C:\\WORK to give BASE a value.
2. Type set to list the names, and BASE is in the list.
3. Type dir %BASE%. The prompt puts the value in before dir runs, so it lists C:\\WORK.
4. Type set BASE= to forget the name again.

A value set here belongs to the machine. It stays set at the monitor, in a session opened from another machine, and after a restart. Some names have a value from the start, such as %COMPUTERNAME% ([](jsc:paths_and_drives)).

```command
id: jsc:command/mc_dos/set
```

## If something goes wrong

> [!PROBLEM] help does not take the whole screen.
> The full-screen help is on MC-DOS and MC-NET only. On the Frames editions, help prints the list ([](jsc:help_on_a_computer)).

> [!PROBLEM] help says "no such command: NAME".
> The command is not on this machine. Type help to see the list, or listcmd if the server allows it ([](jsc:finding_a_command)).

> [!PROBLEM] set says "a name is letters, digits and underscores, and does not start with a digit".
> Start the name with a letter, and use only letters, digits and underscores.

> [!PROBLEM] set says "usage: set NAME=value".
> Put an equals sign between the name and the value: set NAME=value.

> [!SEE] jsc:finding_a_command, jsc:help_on_a_computer, jsc:network_verbs
