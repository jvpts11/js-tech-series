---
section: help_at_the_prompt
order: 279
icon: jsc:guide_to_operations
---
# Where to look

Forgot the name of a command, or the option you need? You can ask the computer at the prompt, without leaving the terminal and without the book in your hands. Five tools answer the question what a command does, and one more lists every command the computer has. They come with the system.

Each tool works on some systems and not on others. {{table}} shows where:

Table: Where each tool works

| Tool | Where it works | What it gives you |
| --- | --- | --- |
| `help` | Every system but FreeBSD, OpenBSD and NetBSD | A command list, or one command's page; full screen on MC-DOS and MC-NET. |
| `man` | Every Unix system | A command's manual page, and more on some systems. |
| `whatis` | Every Unix system | One line that says what a command is for. |
| `apropos` | Every Unix system | The commands whose name or summary holds a word you give. |
| `info` | Linux | The manuals as linked screens, read with keys. |
| `listcmd` | Every system, when the server allows it | Every command and program this computer has. |

The Unix systems are Linux, FreeBSD, OpenBSD, NetBSD, UNIX System V, Solarix, PK-UX and Quince OS X and newer. An OpenBSD installed without its man set has no man, whatis or apropos.

When you do not know which tool to use, start from what you want:

Table: Which tool to start with

| You want | Start with |
| --- | --- |
| How a command is used, when you know its name | help <command>; man <command> where there is no help |
| What a command is for, in one line | `whatis <command>` |
| A command, found by what it does | `apropos <word>` |
| Every manual and command, read as linked screens | `info` |
| Every command and program this computer has | `listcmd` |

There is a shorter way too: almost any command followed by --help prints its own page, as in ls --help. On MC-DOS and Frames, /? does the same.

> [!DEFINE] command
> A word typed at the prompt that makes the system do one job, such as ls, help or man.

> [!DEFINE] manual page
> The short written page that explains one command: its name, its form, what it does and its options.

## When the shell does not know a word

{{table}} shows what each system says to a word it does not know.

Table: The answer to an unknown word

| System | What it says |
| --- | --- |
| Linux | `bash: lst: command not found`, and `type 'help' to list commands` |
| Quince's systems | `zsh: command not found: lst` |
| Solarix and PK-UX | `command not found: lst` |
| UNIX System V | `lst: not found` |
| FreeBSD | `lst: not found. Try: apropos <word>, or man intro` |
| OpenBSD | `ksh: lst: not found` |

## If something goes wrong

> [!PROBLEM] The shell does not find info.
> info is on Linux only. On the other Unix systems, use man <command>; on MC-DOS, MC-NET and Frames, use help <command>.

> [!PROBLEM] The shell does not find help.
> You are on FreeBSD, OpenBSD or NetBSD. Use apropos and a word to find a command, and man to read about it.

> [!PROBLEM] The shell does not find listcmd.
> The server has the switch off. Read the listcmd page ([](jsc:listcmd)) to see how it is turned on.

> [!SEE] jsc:help_on_a_computer, jsc:shell
