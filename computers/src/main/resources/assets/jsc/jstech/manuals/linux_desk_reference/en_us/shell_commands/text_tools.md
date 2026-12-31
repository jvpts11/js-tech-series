---
section: shell_commands
order: 252
---
# Reading and sorting text

Text tools read the lines of a file, or the lines that a pipe brings in ([](jsc:pipes_and_variables)). They pick some out, count them, put them in order, or show them one screen at a time. Use them when an answer is longer than your screen: a log, a listing of the network, a file of settings. Every Unix system has them, with nothing to install.

{{table}} shows which one to reach for.

Table: Which tool to use

| You want | Type |
| --- | --- |
| The lines of a file that say wood | `grep wood notes.txt` |
| How many files are in this folder | `ls -l \| wc -l` |
| The first 5 lines of a file, or the last 5 | `head -n 5 notes.txt`, `tail -n 5 notes.txt` |
| The lines in order, each one once | `sort -u notes.txt` |
| To read the whole file at your own pace | `less notes.txt` |
| Every oak of a file turned into spruce | `sed 's/oak/spruce/g' notes.txt` |
| The files of this folder that say wood | `grep -l wood *` |

A line is the text between two line breaks. head and tail take 10 lines when you do not say how many.

> [!DEFINE] Pager
> A program that shows one screen of text at a time, so you can read a long file.

```command
id: jsc:command/linux/grep
```

```command
id: jsc:command/linux/wc
```

```command
id: jsc:command/linux/head
```

```command
id: jsc:command/linux/tail
```

```command
id: jsc:command/linux/sort
```

## Looking for a pattern

What you give to grep is a pattern: most letters stand for themselves, and a few signs stand for something else. {{table}} shows them. Put a pattern with signs in quotes, so the shell leaves it alone.

Table: The signs of a pattern

| Sign | What it stands for |
| --- | --- |
| `.` | Any one character. |
| `*` | The thing before it, any number of times or none. |
| `^` and `$` | The start and the end of the line. |
| `[abc]` | One of the letters inside. [a-z] is any small letter, and [^a-z] any other character. |
| `\` | Takes the sense from the sign after it, so \. is a real dot. |

With -E there are more: + for one time or more, ? for one time or none, and a bar between two choices, as in grep -E "oak|birch" notes.txt. With -F every sign is a plain letter.

## Changing lines with sed

sed reads a text line by line, does what you tell it with each, and prints the result. The file stays as it was, unless you give -i, which writes it again.

{{table}} shows what you can tell it.

Table: What sed does with a line

| You type | What happens |
| --- | --- |
| `s/oak/spruce/` | Puts spruce in the place of the first oak of each line. With a g at the end, of every oak. |
| `3d` | Leaves out line 3. |
| `/oak/d` | Leaves out every line that says oak. |
| `2,4p` with -n | Prints lines 2 to 4 and nothing else. |
| `$a the end` | Adds a line after the last one. |

Put it in single quotes: sed -n '2,4p' notes.txt.

```command
id: jsc:command/linux/sed
```

## Keys in less

less shows a file one page at a time. It takes the whole terminal until you press q, and the row at the foot says which line you are on. {{table}} shows the keys that move you through the file.

Table: Keys in less

| Key | What it does |
| --- | --- |
| `Space, Page Down` | Shows the next page. |
| `b, Page Up` | Shows the page before. |
| `Arrow keys, j, k` | Move one line at a time. |
| `g, G` | Go to the start and to the end of the file. |
| `/` | Searches the text below for what you type next. Press Enter to start. |
| `n` | Goes to the next match of the search. |
| `q` | Leaves less and gives you back the prompt. |

```command
id: jsc:command/linux/less
```

## If something goes wrong

> [!PROBLEM] grep shows no lines at all.
> Check the spelling, and add -i to ignore upper and lower case. A dot, a star or a bracket in what you typed is a sign of the pattern: give -F to look for the very letters.

> [!PROBLEM] sed says it cannot read the script.
> An s needs its three slashes, as in s/oak/spruce/. When the words have a slash in them, use another sign for the three, as in s,home/a,home/b,.

> [!PROBLEM] grep finds nothing in the answer of another command, although you can see the word.
> A pipe carries what a command says in English, whatever language your game shows. Search for the English word.

> [!PROBLEM] less says there is no such file.
> Leave it with q, check the name with ls, and open it again.

> [!PROBLEM] less says it takes the whole terminal, so it cannot be piped or redirected.
> Give less a file and nothing else. To read only some lines, pick them with grep into a file, as in grep wood notes.txt > wood.txt, then read that file with less.

> [!PROBLEM] You pipe a command into less, and it prints everything at once.
> less pages through files only. Send the answer to a file with >, then open that file with less.

> [!SEE] jsc:file_commands, jsc:pipes_and_variables
