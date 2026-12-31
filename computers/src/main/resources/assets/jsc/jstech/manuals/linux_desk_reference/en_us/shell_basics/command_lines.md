---
section: shell_basics
order: 251
---
# Several commands on one line

You can type several commands on one line and say when each of them runs: one after the other, only if the one before it worked, or only if it did not. That way you type a whole piece of work once and leave the machine to do it.

Every command ends with a small number that says how it went. It is 0 when the command worked, and 1 or more when something went wrong. You never see it unless you ask, but it is what the signs in {{table}} look at.

Table: Signs between commands

| Sign | The command after it runs |
| --- | --- |
| `;` | Always, when the one before it is done. |
| `&&` | Only if the one before it worked. |
| `\|\|` | Only if the one before it went wrong. |
| `&` | At once, while the one before it goes on in the background ([](jsc:pipes_and_variables)). |

Here the folder is made and, since that worked, the terminal goes into it. The second line reads a file that is not there, so the words after the two bars are printed:

```session
{"lines": [{"prompt": "player@ubuntu:~$ ", "text": "mkdir box && cd box", "typed": true}, {"prompt": "player@ubuntu:~/box$ ", "text": "cat list.txt || echo no list yet", "typed": true}, {"text": "cat: list.txt: No such file or directory"}, {"text": "no list yet"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

A sign in quotes is plain text, so echo "salt; pepper" prints one line. Quote a word that holds a semicolon, or the shell ends the command there.

> [!DEFINE] Exit status
> The number a command ends with: 0 when it worked, 1 or more when it did not. You read the last one with echo $?.

## Asking a question

test answers a question with its exit status and prints nothing. You use it before && or ||. The short form is a square bracket, with a space after it and another before the closing one: [ -f list.txt ] && cat list.txt.

{{table}} shows the questions it answers.

Table: What test can ask

| You type | It is true when |
| --- | --- |
| `test -e box` | There is a file or a folder of that name. |
| `test -f list.txt` | It is a file. |
| `test -d box` | It is a folder. |
| `test -s list.txt` | It is a file with something in it. |
| `test -n "$BASE"` | The text is not empty. With -z, when it is. |
| `test "$USER" = player` | The two texts are the same. With !=, when they are not. |
| `test $COUNT -gt 10` | The first number is greater. |

The other ways to compare two numbers are -lt for less than, -eq for equal, -ne for not equal, -le for at most and -ge for at least. A ! before any of the questions turns the answer round.

```command
id: jsc:command/linux/test
```

```command
id: jsc:command/linux/[
```

true always works and false never does. They are handy to try a line out before you put the real command in it.

```command
id: jsc:command/linux/true
```

```command
id: jsc:command/linux/false
```

## What a command complains of

What goes wrong is written to the screen on its own, apart from the answer, so an arrow or a pipe does not catch it. Put a 2 against the arrow to catch it: cat a.txt b.txt 2> wrong.txt prints the files it could read and keeps the complaints in wrong.txt.

{{table}} shows the three ways.

Table: Where complaints go

| You type | What happens |
| --- | --- |
| `2> wrong.txt` | The complaints go to that file, in place of what it held. |
| `2>> wrong.txt` | They are added to its end. |
| `2>&1` | They go wherever the answer goes, into the same file or the same pipe. |

## If something goes wrong

> [!PROBLEM] The shell says "syntax error near unexpected token".
> A sign stands with no command on one of its sides, as in && ls. The word at the end of the message is the sign it stopped at.

> [!PROBLEM] The line stops at the first command.
> It did not work, and && only goes on after one that did. Type echo $? to see its number, or use a semicolon to go on in any case.

> [!PROBLEM] The answer of [ is "command not found".
> The bracket needs spaces around what is in it: [ -f list.txt ], and not [-f list.txt].

> [!SEE] jsc:pipes_and_variables, jsc:shell_prompt, jsc:text_tools
