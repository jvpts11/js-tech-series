---
section: prompt_files
order: 239
---
# Text: find, sort, more and the pipe

The DOS family has three verbs for text, on MC-DOS and on every Frames. find prints the lines that hold some text, sort puts lines in order, and more shows a file one screen at a time. They come into their own behind another command: a long listing becomes the two lines you wanted.

find and sort take their text from a file that you name, or from a pipe.

> [!DEFINE] Pipe
> A line of two or more commands joined by a bar symbol, so that the output of the first command becomes the input of the next.

For example, tasklist | find /I "editor" prints only the tasks with editor in their row, and dir | sort lists the folder by its rows in order. Each bar needs a command on each side of it. A stage hands at most 4,096 lines to the next one.

> [!DEFINE] Redirection
> Sending the output of a command to a file, or reading its input from a file, with an arrow symbol.

Table: Symbols that join and redirect

| Symbol | What it does |
| --- | --- |
| `\|` | Sends the output of the left command to the right command. |
| `>` | Writes the output to a file, replacing what the file had. |
| `>>` | Adds the output to the end of a file. |
| `<` | Reads the input from a file. |

So dir > LIST.TXT keeps the listing in the file LIST.TXT, and nothing shows on the screen.

A command that takes the whole screen, such as an editor, cannot go in a pipe. The Unix systems have tools of the same kind, with their own names and rules ([](jsc:text_tools)).

## find

find prints the lines that hold the text in double quotes. It is case-sensitive unless you add /I, which ignores capital letters. /V prints the lines that do not hold the text.

```command
id: jsc:command/mc_dos/find
```

## sort

sort puts the lines in order, comparing them as text and taking capitals and small letters as the same. /R reverses the order. It reads a pipe or the file that you name.

```command
id: jsc:command/mc_dos/sort
```

## more

more shows a file one screen at a time. It is a pager: a viewer that waits for you between screens. Its keys are these.

> [!DEFINE] Pager
> A viewer that shows one screen of a file at a time and waits for you to go on.

Table: Keys in more

| Key | What it does |
| --- | --- |
| `Space` | Goes on to the next screen. |
| `Page Down` | Goes on to the next screen. |
| `b` | Goes back one screen. |
| `Page Up` | Goes back one screen. |
| Up and Down arrows | Move one line. |
| `/` | Looks for the text you type, once you press Enter. |
| `n` | Finds the next match of the search. |
| `q` | Gives the prompt back. |

more waits only over a file that you name. At the end of a pipe it prints everything at once, so to page a long listing, write it to a file first and open that file with more.

```command
id: jsc:command/mc_dos/more
```

## findstr, on Frames

findstr looks for several words at once, and in several files. findstr /I /N "iron gold" C:\\LOGS\\\*.txt prints every line that holds iron or gold, with the file it is in and its number there. /C: before the quotes looks for all of what they hold as one phrase, and /M prints only the names of the files.

```command
id: jsc:command/frames/findstr
```

## If something goes wrong

> [!PROBLEM] find prints nothing.
> No line holds that text. find is case-sensitive unless you add /I, so check the capital letters too, and keep the text in double quotes.

> [!PROBLEM] sort does not put the numbers in order as numbers.
> sort compares lines as text, so a line "10" comes before a line "9". The DOS sort has no numeric option.

> [!PROBLEM] The line says syntax error near unexpected token, and names a symbol or newline.
> A piece of the line is missing: a command on one side of the bar, or the file name after an arrow, such as > RESULT.TXT.

> [!PROBLEM] The line says that a command takes the whole terminal, so it cannot be piped or redirected.
> That command draws on the whole screen. Run it on a line of its own.

> [!SEE] jsc:working_with_files, jsc:pipes_and_variables, jsc:text_tools
