---
section: system_v_tools
order: 354
---
# vi, lp and man on System V

vi writes text, lp prints it and man explains the commands. All three come with UNIX System V, so there is nothing to install. The UNIX systems share them, and other pages explain them in full; this one says how to start with each here, and what this system does in its own way.

## vi

vi is the editor, and the only one you have until you install another. Type vi and a file's name, such as vi notes.txt. Press [[i]] to write, [[Esc]] when you are done, and then :wq and [[Enter]] to save and leave.

It has the keys of [vim](jsc:vim), with the messages of System V. The screen has no colour, no ruler in the corner and no -- INSERT -- line, so when you are not sure where you are, press [[Esc]]. Its keys and colon commands are in [](jsc:vi).

Table: Messages when a file opens or is written

| Message | What it means |
| --- | --- |
| `"<name>" [New file]` | The file does not exist yet. Writing it makes the file. |
| `"<name>" <lines> lines, <characters> characters` | The file exists, or has just been written. The counts are its size. |

## lp

lp sends a file to a printer linked to the computer ([](jsc:peripheral_cables)), as in lp notes.txt. It answers with a line that starts "request id is", and lpstat shows what is still to print. Unless you name a printer with -d, lp uses the default one. Its options and messages are in [](jsc:printing).

## man

man shows the manual page of a command, as in man lp. On this system it also reads the manuals of the series: man graphics-cards opens the entry on graphics cards, as a page of section 7. The command is explained in [](jsc:man_pages), and whatis and apropos, which find a command you do not know the name of, are in [](jsc:whatis_and_apropos).

## If something goes wrong

> [!PROBLEM] vi says "E37: no write since last change (add ! to override)".
> Write the file with :w first, or leave with :q! to throw the changes away.

> [!PROBLEM] The letters you type in vi move the cursor, and are not written.
> You are in the mode for commands. Press [[i]], and then type.

> [!PROBLEM] lp says "lp: no default destination".
> Link a printer to the computer. The first printer linked becomes the default.

> [!PROBLEM] man says "No manual entry for intro".
> UNIX System V has no intro page. Type help for the list of commands, and man with the name of one.

> [!PROBLEM] man says "What manual page do you want?"
> Give the name of a command after man, for example man graphics-cards.

> [!SEE] jsc:vi, jsc:printing, jsc:man_pages
