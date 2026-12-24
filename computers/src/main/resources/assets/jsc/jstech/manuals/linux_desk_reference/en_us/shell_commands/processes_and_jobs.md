---
section: shell_commands
order: 254
---
# Processes, jobs and scheduling

These commands show what a computer is doing, stop what you do not want, and leave it with work for when you are away: a line that runs behind the prompt, or one that runs every morning. Every Unix system has them, with nothing to install.

## What is running

A process is a program that is running now. Each process has a number, its process ID (PID), and the ps command lists them with it, their state and the memory each holds. It lists the system's own processes first. Number 1 is the first process, which starts every other one: systemd on most Linux distributions, and init on Gentoo, the BSDs and UNIX. Each service the system runs comes next, and the programs you start are numbered from 1000. The windows of a desktop are not in this list; htop shows them too ([](jsc:process_tools)).

> [!DEFINE] Process
> A program that is running. Every running program has a number, which ps lists as its PID.

The kill command stops a process by its number, as in "kill 1000". The process stops where it stands, and any work it had not finished stays not done. A signal can come before the number: with -9, or -KILL, the program ends at once and cannot even say goodbye. kill -l lists the signals. A service you stop stays stopped until the computer starts again. Stopping process 1 takes the whole system down: the kernel panics, prints why on the screen, and the computer starts over by itself.

```command
id: jsc:command/linux/ps
```

```command
id: jsc:command/linux/kill
```

## When the memory runs out

When the computer runs out of memory, the kernel, the core of the system, ends the process that holds the most, then the next, until everything left fits. On a desktop, a window the kernel ends closes with a balloon, "Out of memory", that names it. A program ended in front of the terminal leaves the word Killed. The dmesg command prints what the kernel has logged since the computer started: what it found as it came up, and a line for each process it ended.

Only when nothing is left to end does the kernel panic, and then the computer starts over by itself. A server in a rack does all of this as a computer does, each server on its own, and a service the kernel ends there, or that you stop, serves the network no more until that server starts again. If it happens often, add memory ([](jsc:memory)) or swap ([](jsc:swap)).

```command
id: jsc:command/linux/dmesg
```

## Jobs

A job is a background command you started with an ampersand ([](jsc:pipes_and_variables)). You list your jobs with jobs, and you take one off the list with kill %1, where 1 is its number there. The lines you schedule are in the list as well.

A job leaves the list when it starts, and most are over at once. A long one, such as an install, goes on by itself until it is done. The computer runs 8 long jobs at a time, and the ones after them wait in the list.

```command
id: jsc:command/linux/jobs
```

## A line at an hour

The crontab command sets a line that the machine runs by itself, at an hour you choose, every day or on named days. Such a line is a schedule. crontab 06:00 interac get 64 coal --to local, for example, brings 64 coal to this computer every morning.

> [!DEFINE] Schedule
> A line that the machine runs by itself, at a set hour, every day or on named days.

Table: Arguments of crontab

| Argument | What it does |
| --- | --- |
| `-l` | Lists the lines the machine runs, and when. |
| `-r <id>` | Removes the line with that number. |
| `06:00` | The hour the line runs, by the clock of the world. The form 6 also works. |
| `M, T, W, Th, F, Sa, Su` | The days, after the hour, with commas and no spaces between them: M,W,F. Leave them out to run every day. |

A day of the world lasts 20 minutes, so a daily line comes round that often. The computer has to be on at that hour, and a line runs once an hour at most. What it prints is not shown: write it to a file with > if you want to read it.

```command
id: jsc:command/linux/crontab
```

## Mining in the background

The Blockwright miner mines Teracoin at the prompt or behind it, once you install its package, miner ([](jsc:mining)). miner --address and your wallet's address tells it whom to pay; miner watches it mine until you press Q, miner start mines in the background whenever the machine is on, and miner stop ends that.

```command
id: jsc:command/linux/miner
```

Lightkeep, Ethera's validator client, is a package too and runs behind the prompt the same way ([](jsc:staking)): lightkeep validator start signs, whenever the machine is on, for every validator key file it holds, lightkeep validator status shows each validator, and lightkeep validator stop ends it.

```command
id: jsc:command/linux/lightkeep
```

## If something goes wrong

> [!PROBLEM] The kill command says kill: not a process id.
> Give the number of the process from the ps list, not its name. killall stops one by its name on Linux and the BSDs ([](jsc:process_tools)).

> [!PROBLEM] The kill command says there is no such job.
> The jobs command shows the current job numbers. Use one of them after the percent sign.

> [!PROBLEM] The crontab command says the word you gave is not an hour of the day.
> The hour comes first. Write it as "06:00" or as "6".

> [!PROBLEM] The crontab command says your days are not days of the week.
> Write them with the letters of the table, with commas and no spaces between them.

> [!PROBLEM] A scheduled line does not run.
> The computer was off at that hour, or its scheduler is off: type config cron on. Run the line yourself once, to see what it answers.

> [!SEE] jsc:pipes_and_variables, jsc:system_commands
