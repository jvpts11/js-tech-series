---
section: freebsd_tools
order: 341
---
# Finding your way without help

FreeBSD has no help command. Typing help gets a line that points to two other ways. You use those ways, and the Tab key, to find any command.

> [!DEFINE] Candidate
> A name that Tab could finish the word with.

At the prompt, type help and press [[Enter]]. FreeBSD answers with one line:

```session
{"lines": [{"text": "help: not found. Try: apropos <word>, or man intro"}], "look": "jsc:guide/terminal/sh", "title": "FreeBSD"}
```

## apropos, man and whatis

Table: The helpers of FreeBSD

| Command | What it does |
| --- | --- |
| `apropos <word>` | Searches the name and the summary of every command here, and every topic, for the word. |
| `man <command>` | Opens the manual page of a command. A manual entry such as graphics-cards opens the same way. |
| `man intro` | Opens the one topic FreeBSD has: the introduction to the commands. |
| `whatis <command>` | Shows the one line that a manual page opens with. |

1. Type apropos and a word for what you want to do, such as apropos network.
2. Read the lines it prints. Each line is a command name and its one line.
3. Type man and the command name to read its manual page.

The introduction is short, so read it first. It says that a command is a small program that does one thing, and that a shell runs the one you type at its prompt.

## Tab

Press [[Tab]] to finish the word you are typing: a command at the start of the line, a folder after cd, a file after cat, a package after pkg install, a service after service. When only one name fits, it is written whole. When several do, the first press writes the letters they share, and the next ones go round the candidates one at a time, with [[Shift]] to go back. [[Esc]] puts back what you had typed.

The candidates stand under the line in columns, the chosen one marked, in four rows at most; the last row says how many more there are. On an empty line they are all the commands of this computer, which is what the greeting means by Tab, twice. [The shell](jsc:shell_prompt) says the rest.

Table: Messages of the helpers

| Message | What it means |
| --- | --- |
| `help: not found. Try: apropos <word>, or man intro` | FreeBSD has no help command. Use one of the two ways it names. |
| `<text>: nothing appropriate.` | No command or topic matches the word you searched. |
| `No manual entry for <word>` | There is no manual page with that name. Check the spelling. |

## If something goes wrong

> [!PROBLEM] The computer says help: not found.
> Type apropos and a word for what you want to do, or type man intro.

> [!PROBLEM] apropos says nothing appropriate.
> Try a shorter word, or a different one.

> [!PROBLEM] man says No manual entry for graphics.
> Type the whole name, such as man graphics-cards.

> [!SEE] jsc:help_on_a_computer, jsc:finding_help_overview, jsc:man_pages, jsc:whatis_and_apropos, jsc:pipes_and_variables
