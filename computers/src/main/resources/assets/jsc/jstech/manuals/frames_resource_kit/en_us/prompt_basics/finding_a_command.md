---
section: prompt_basics
order: 235
---
# Finding a command

You need not remember the commands: the prompt lists them, and each has a page that says how to type it. Type help and you see every command this machine has. Type help and a name, such as help dir, and you read that command's page. When you know only how a name begins, type its first letters and press [[Tab]] to finish it.

Table: Ways to see the commands

| Way | What it shows |
| --- | --- |
| `help` | The commands this machine has, one line each, with what each is for. Frames prints them; MC-DOS and MC-NET open their help on the whole screen. |
| `help NAME` | The page of one command. |
| `NAME /?` | The same page, printed at the prompt. |
| `programs` | The programs installed on this machine ([](jsc:software_verbs)). |
| `listcmd` | Every command and every program on this machine, in one list. |

On MC-DOS, help is a program of its own, with a contents, an index and a search ([](jsc:dos_help)). [[Esc]] leaves it.

## Why a command is missing

Not every machine has every command. Each one has a scope: the systems it works on, and the parts the machine must have, such as a disk for the file commands or a network for iql. Others arrive with a program, and exist only once that program is installed. When something is missing, the command is not in help, and typing it is answered as any unknown word.

> [!DEFINE] Scope
> The systems and the parts of a machine that a command needs before the machine offers it.

What an unknown word is answered with depends on the system:

Table: What the prompt says to a word it does not know

| System | What it says |
| --- | --- |
| MC-DOS | "command not found: NAME", then "type 'help' to list commands" |
| Frames 95 | "Bad command or file name" |
| Frames XP and later | "'NAME' is not recognized as an internal or external command, operable program or batch file." |

## listcmd

listcmd lists everything this machine can run. Its list has a COMMANDS heading with one line per command, then a PROGRAMS heading with each program's name and id. It is off unless the server turns it on, with the setting prompt.list_commands in the file jscomputers-server.toml.

```command
id: jsc:command/mc_dos/listcmd
```

On Linux and the other Unix systems, man opens the page of a Unix command. Those commands are explained in the Unix books, in [finding help](jsc:man_pages).

## If something goes wrong

> [!PROBLEM] The prompt does not know the word you typed.
> The word is not a command on this machine, and no program of that name is installed. Check the spelling, or type help to list the commands.

> [!PROBLEM] The prompt does not know listcmd.
> The server has listcmd off. Type help instead to list the commands.

> [!PROBLEM] A command is missing from help.
> This machine lacks something the command needs, such as a disk, a network or a port for peripherals. Or the command belongs to a program you have not installed yet, or to a newer edition of Frames.

> [!PROBLEM] The page in this book says that the command comes once a program is installed.
> Install that program first ([](jsc:software_verbs)). Then the command is on the machine.

> [!SEE] jsc:prompt_window, jsc:help_on_a_computer, jsc:the_systems
