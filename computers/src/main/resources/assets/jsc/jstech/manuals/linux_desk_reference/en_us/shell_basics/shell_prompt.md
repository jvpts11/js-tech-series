---
section: shell_basics
order: 248
---
# What a shell is, and its prompt

A shell is the program that reads the line you type, runs the command named in that line, and prints what the command answers. You type into the terminal, the text screen of a computer, at the prompt: the short line of text that waits for you. With it you can do anything the desktop does, and it is all there is on a computer with no desktop.

You need a computer with a Unix system on it and a monitor. Where no desktop is installed, the prompt fills the whole screen as soon as the system starts. On a desktop, open the terminal from the menu of programs; each desktop calls it by its own name ([](jsc:desktop_program_names)).

Linux, FreeBSD, OpenBSD, NetBSD, UNIX System V, Solarix, PK-UX and Quince's systems from Quince OS X on share one set of commands and one way of reading a line. A command that one of them lacks is not there at all: typed, it is a name the shell does not find.

Try it with two lines. Type pwd and press [[Enter]], and you see the folder you are in. Type ls, and you see what is in it.

## The prompt on each system

You are signed in as player, with nothing to type, and most prompts show that name first. After the at sign comes the computer's hostname, the name its network knows it by. A new computer has an automatic one, such as pc-3ee932; hostname and a new name changes it ([](jsc:system_commands)).

Table: Prompt by system

| System | Shell | Prompt |
| --- | --- | --- |
| Ubuntu, Debian, Fedora, Gentoo, Linux Mint and NixOS | bash | `player@<hostname>:<folder>$` |
| Arch Linux, and Quince OS X and newer | zsh | `player@<hostname> <folder> %` |
| CachyOS | fish | `player@<hostname> <folder>>` |
| FreeBSD, NetBSD, UNIX System V, PK-UX and Solarix 2 | sh | `player@<hostname>:<folder> $` |
| OpenBSD, and Solarix 8 and newer | ksh | `<hostname>$` |

The folder part shows where you are. The sign ~ stands for your home folder, the one your own files live in ([](jsc:file_tree)). The prompt of ksh shows no folder: type pwd to see it.

There is no su command, so you stay player. On Linux, sudo before a command runs it as the administrator ([](jsc:root_services_and_compressor)), and on OpenBSD doas does the same.

## Keys at the prompt

Table: Keys at the prompt

| Key | What it does |
| --- | --- |
| `Enter` | Runs the line. |
| `Up, Down` | Bring back the lines you typed before, one at a time. |
| `Tab` | Finishes the word you are typing. |
| `Ctrl+C` | Copies the text you picked out with the mouse. With nothing picked out, it stops the tool that is running. |
| `Ctrl+V` | Pastes text, up to 16 lines. Every line but the last runs as it arrives. |
| `Ctrl+L` | Clears the terminal, as clear does. What you were typing stays, and it works in a session to another computer too. |
| `Page Up, Page Down` | Go back through what was answered a page at a time, and on again. |
| Mouse wheel | Scrolls back through what was answered. |

## Finishing a word with Tab

Press [[Tab]] and the shell finishes the word you are typing. The first word, and the word after a pipe, is a command this computer has. After cd come the folders alone, and after cat the files too; a switch comes once you have typed its dash. Where a command wants a name, that is what you get: the packages of the Mirror after apt install, the other computers after ssh, the services after systemctl restart.

When several names fit, the first press writes the letters they share. The next ones go round the names one at a time, with [[Shift]] to go back, and the names stand under your line with the chosen one marked. Four rows show at most, and the last one says how many more there are. They go away as soon as you type or run the line. [[Esc]] puts back what you had typed.

Capitals count, except on Quince's systems, so cd doc does not find Documents. A name that begins with a dot is offered only once you type the dot, and a name with a space in it goes in quotes. In a session to another computer, the names are that computer's.

> [!DEFINE] Shell
> The program that reads the lines you type and runs the commands in them.

> [!DEFINE] Prompt
> The text before the cursor, which names who you are, on which computer and in which folder.

> [!DEFINE] Root
> The all-powerful account of a system. A prompt that names it ends in the sign # instead of $.

> [!DEFINE] Terminal
> The text screen of a computer, with a keyboard, where you type commands and read the answers.

> [!DEFINE] Command
> A program you call by its name, with the words after the name that say what it works on.

## If something goes wrong

> [!PROBLEM] I cannot find the command I need.
> Type help to list the commands this computer has. FreeBSD, OpenBSD and NetBSD have no help command: there, apropos and one word finds commands by what they do ([](jsc:whatis_and_apropos)).

> [!PROBLEM] The shell says "command not found", or "not found", and the name you typed.
> Check the spelling first. If it is right, the command belongs to another system, or to a program you have not installed yet ([](jsc:software_commands)).

> [!PROBLEM] ssh, ping, iql or interac are not found, and yesterday they were there.
> Those commands exist only while the computer is on a network. Check its cable or its Wi-Fi, then type net to see whether it is back ([](jsc:network_commands)).

> [!PROBLEM] A line of mine is cut off.
> A line holds at most 256 characters. Put the long text in a file, or split the line in two.

> [!SEE] jsc:file_tree, jsc:help_command
