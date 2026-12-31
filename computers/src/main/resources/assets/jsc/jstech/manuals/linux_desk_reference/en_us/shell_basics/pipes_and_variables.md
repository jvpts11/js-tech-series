---
section: shell_basics
order: 250
---
# Pipes, redirection, background jobs, variables, wildcards and Tab

A few small signs change what a command reads, where its answer goes and when it runs. With them you join small commands into one that does what no single command does: interac list | grep oak shows only the lines about oak. They work the same on every Unix system.

## Pipes and redirection

A pipe, written with a bar, takes what the command on its left prints and gives it to the command on its right. Two commands joined this way work as one, and you can join as many as you like. The bar needs no spaces around it.

An arrow sends the answer to a file instead of the screen, or reads a file as if you had typed it. ls -l > list.txt puts the listing in list.txt, and cat list.txt shows it.

{{table}} shows the operators.

Table: Operators

| Operator | What it does |
| --- | --- |
| `\|` | Sends the answer of the left command to the right one. |
| `>` | Writes the answer to a file, and replaces what the file held. |
| `>>` | Adds the answer to the end of a file. |
| `<` | Reads a file as the input of the command. |
| `&` | Runs the command before it in the background. |

There are signs that go between whole commands too, to run one after another, and an arrow for what a command complains of ([](jsc:command_lines)).

The file name may stick to the arrow, as in >notes.txt, or follow it as its own word, as in > notes.txt. In a line with pipes, only the first command can read from a file and only the last can write to one. An operator in quotes is plain text, so echo "a > b" prints it as it is.

A pipe carries at most 4,096 lines from one command to the next.

Some commands take the whole terminal, so they cannot be piped or redirected: the editors, less with a file, info, fetch, interac on its own, and man when it opens a manual entry. iql is a case of its own: it reads the rest of the line as its statement, so a > in it compares two values and writes no file.

> [!DEFINE] Pipe
> A connection that gives what one command prints to the next command as its input.

> [!DEFINE] Redirection
> Sending a command's answer to a file with the arrows > and >>, or reading its input from a file with <.

## Background jobs

Put an ampersand after a command, apart from the word before it, and the command runs in the background. The shell answers with the job's number, such as [1], and gives you the prompt back at once.

What a background job prints is not shown, so send it to a file when you want to read it: ls -l > list.txt &. A question it asks is answered with its default. Type jobs to see the lines still waiting for their turn ([](jsc:processes_and_jobs)).

> [!DEFINE] Job
> A command you started with the ampersand and left to run in the background. It has a number, which you use to list it or stop it.

Each job in the list takes 1 MB of the machine's memory. When no room is left, the shell refuses the new job.

## Variables

A variable is a name that stands for a text value, for when you would type the same thing again and again. You give it a value with NAME=value on a line of its own, and you use it with a dollar sign: $NAME, or ${NAME} when letters follow the name directly.

1. Type BASE=/home/player/work to give the name BASE a value.
2. Type echo $BASE to read it back.
3. Type cd $BASE to go there.

> [!DEFINE] Variable
> A name that stands for a text value, such as USER for the login name.

A name holds only letters, digits and underscores, and does not start with a digit; capitals and small letters are the same in it. A value with spaces goes in quotes, and holds at most 1,024 characters. The export command gives a value too, set on its own lists the names you gave, and unset forgets one.

{{table}} shows the names the machine answers to without your setting them.

Table: Names the machine answers

| Name | Value |
| --- | --- |
| `HOSTNAME` | The computer's hostname. |
| `USER` | The login name, which is always player. |
| `HOME` | Your home folder. A tilde at the start of a path stands for it too, as in cd ~/work. |
| `PWD` | The folder you are in. |
| `OS` | The system: Linux, FreeBSD, UNIX and so on. |
| `PATH` | The folders UNIX System V looks for a program in. On the others it is empty until you set it. |
| `?` | The number the last command ended with ([](jsc:command_lines)). |

A variable belongs to the computer, not to one window: it is there in every terminal of that computer, and after a restart.

## Wildcards

A star stands for any text in a file name, and a question mark for one character. The shell opens a word that holds one into the names of the matching files, before the command runs: cat *.txt prints every file that ends in .txt, one after the other, and echo *.txt prints only their names.

A word that matches nothing stays as you typed it. rm, cp and mv take as many files as you name, so a star works with them too: mv *.txt notes moves every text file into the folder notes. Before you give a star to rm, give it to echo, and see which files it would delete.

> [!DEFINE] Wildcard
> A symbol, such as the star, that stands for other text in names. The shell replaces it with the matching names.

Put the word in quotes, as in "notes\*", and the shell keeps the star as you wrote it. On MC-DOS and the Frames systems the command gets the star itself.

## Tab

[[Tab]] finishes the word you are typing, whether it is a command, a file, a folder or a device, and goes round the names when several fit. The page on the prompt says how ([](jsc:shell_prompt)).

## What is not here

Some shell features you may know from a real Unix are missing. The table says what each one does here.

Table: Missing here

| Feature | What happens |
| --- | --- |
| `$(command)` | A command cannot take the place of its own answer. |
| `alias` | There is no alias command, and no ! history form. The Up key brings your lines back. |
| `find` | Not on Unix, where find is a DOS command; grep searches the lines of a file instead. |
| `more` | Not on Unix, where the command for reading by the page is less. |

## If something goes wrong

> [!PROBLEM] The shell says "syntax error near unexpected token", followed by a sign or by newline.
> A pipe needs a command on each side, and an arrow needs a file name after it. Only the last command of the line can write to a file.

> [!PROBLEM] The shell says the command takes the whole terminal, so it cannot be piped or redirected.
> Run the command alone. To read a long answer, pipe the command that prints it into grep or head to keep the lines you need, or write the answer to a file and read it with less.

> [!PROBLEM] The shell says the machine has no memory left for another job.
> Stop a job you no longer need with kill %1, where 1 is its number in the list of jobs ([](jsc:processes_and_jobs)).

> [!PROBLEM] ls | wc -l prints 1.
> The ls command prints every name on one line unless you give -l. Use ls -l | wc -l, which counts one line for each name.

> [!PROBLEM] The shell says a name is letters, digits and underscores, and does not start with a digit.
> Choose a variable name with only those characters, such as BASE_2.

> [!SEE] jsc:command_lines, jsc:shell_prompt, jsc:processes_and_jobs
