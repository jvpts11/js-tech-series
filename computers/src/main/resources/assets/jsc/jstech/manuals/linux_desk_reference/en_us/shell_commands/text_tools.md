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
> grep matches the exact text you type, so check the spelling. Add -i to ignore upper and lower case.

> [!PROBLEM] grep finds nothing in the answer of another command, although you can see the word.
> A pipe carries what a command says in English, whatever language your game shows. Search for the English word.

> [!PROBLEM] less says there is no such file.
> Leave it with q, check the name with ls, and open it again.

> [!PROBLEM] less says it takes the whole terminal, so it cannot be piped or redirected.
> Give less a file and nothing else. To read only some lines, pick them with grep into a file, as in grep wood notes.txt > wood.txt, then read that file with less.

> [!PROBLEM] You pipe a command into less, and it prints everything at once.
> less pages through files only. Send the answer to a file with >, then open that file with less.

> [!SEE] jsc:file_commands, jsc:pipes_and_variables
