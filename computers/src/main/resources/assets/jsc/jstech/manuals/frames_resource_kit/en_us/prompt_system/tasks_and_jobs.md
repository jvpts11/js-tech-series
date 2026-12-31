---
section: prompt_system
order: 242
---
# Tasks, starts in the background and the schedule

A task is a program that the computer is running right now. A job is a line the computer keeps to run later, or at an hour of every day. With these verbs you see what runs and stop it, start a command without waiting for it, and leave the computer work to do while you are away.

> [!DEFINE] Task
> A program that the computer is running right now.

> [!DEFINE] PID
> The process identifier: the number that names one task.

> [!DEFINE] Job
> A line the computer keeps to run later or at an hour. It holds memory while it waits.

> [!DEFINE] Schedule
> The list of jobs, each with its hour and its days.

## tasklist and taskkill

tasklist lists the tasks the computer is running, those of the system itself among them. Its columns are PID, NAME, FILE, STATE and MEM. MEM shows the memory that each task holds of the memory promised to it. When nothing runs, it says "No tasks are running."

```command
id: jsc:command/frames/tasklist
```

taskkill stops a task. Give it the number with /PID, as in taskkill /PID 12, or its name with /IM. The number and the name are the ones that tasklist shows.

> [!CAUTION] taskkill asks nothing, and what the task had not saved is lost. Leave the task called System, number 4, alone: it is Frames itself, and stopping it brings the computer down on its blue page.

Both work on MC-DOS and from Frames XP on. Frames 95 does not have them: its Close Program box does the job ([](jsc:task_manager)).

```command
id: jsc:command/frames/taskkill
```

## where and start

where looks up a command by its name and says where the machine has it. If it finds nothing, it says INFO: Could not find "NAME". It works on MC-DOS and from Frames XP on.

```command
id: jsc:command/frames/where
```

start runs a command and gives you the prompt back at once, while the command goes on. It is for work that takes a while, such as start interac craft 64 chest. The machine takes the started commands in turn, and each holds 1 MB of memory while it runs.

```command
id: jsc:command/mc_dos/start
```

On Frames it does more. start with a program opens it in its window, with a file it opens the file in the program for its kind, and with a folder it opens the folder ([](jsc:programs_by_name)). Any other line runs by itself, as on MC-DOS, and start with nothing after it opens a second Command Prompt.

```command
id: jsc:command/frames/start
```

## at and the schedule

at runs a command at an hour of the world's day, every day or only on the days that you name. The computer has to be on at that hour, but nobody has to be there.

{{table}} shows the forms of at.

Table: Forms of at

| Form | What it does |
| --- | --- |
| `at` | Lists the jobs, with their hours and days. |
| `at 06:00 COMMAND` | Runs the command every day at that hour. |
| `at 06:00 /EVERY:M,W,F COMMAND` | Runs the command only on the days named: M, T, W, Th, F, Sa and Su. |
| `at 2 /DELETE` | Takes job 2 off the list. |

For example, AT 06:00 INTERAC GET 64 COAL /LOCAL brings 64 coal into this computer every morning at six. Only the hour counts: the minutes after the colon are not kept, so write 06:00. An hour of the world lasts a little under a minute of yours.

When at adds a job, it prints "Added a new job with ID = " and the number. Deleting a job prints "Deleted job" and its number. With no jobs, at says "There are no entries in the list."

```command
id: jsc:command/mc_dos/at
```

For work that depends on what the network holds, such as crafting when something runs low, the network has jobs of its own, which do not need this computer ([](jsc:automation_jobs)).

## Mining in the background

The Blockwright miner mines Teracoin at the prompt or behind it, once you install it ([](jsc:mining)). MINER --ADDRESS and your wallet's address tells it whom to pay; MINER watches it mine until you press Q, MINER START mines in the background whenever the computer is on, and MINER STOP ends that.

```command
id: jsc:command/mc_dos/miner
```

Lightkeep, Ethera's validator client, also runs behind the prompt ([](jsc:staking)): LIGHTKEEP VALIDATOR START signs, whenever the computer is on, for every validator key file it holds, LIGHTKEEP VALIDATOR STATUS shows each validator, and LIGHTKEEP VALIDATOR STOP ends it.

```command
id: jsc:command/mc_dos/lightkeep
```

## If something goes wrong

> [!PROBLEM] taskkill says "/PID takes the number of a task".
> Write /PID, then the number that tasklist shows for the task.

> [!PROBLEM] taskkill says: ERROR: The process "NAME" not found.
> No task has that name. Type tasklist, and copy the name from the list.

> [!PROBLEM] start says "Not enough memory to start another task."
> Stop a task with taskkill, or add memory ([](jsc:memory)).

> [!PROBLEM] at says "The time is not in the right format."
> Write the hour as 06:00 or 6. Write the days as M, T, W, Th, F, Sa or Su, separated by commas.

> [!PROBLEM] at says "The job ID does not exist."
> Type at alone to see the jobs and their numbers.

> [!PROBLEM] A job did not run.
> The computer was off at that hour, the hour has not come yet, or the schedule is switched off: date tells you the world's hour, and config cron on switches the schedule on ([](jsc:machine_verbs)). Type the command itself at the prompt, to see whether it works.

> [!SEE] jsc:task_manager, jsc:machine_verbs, jsc:automation_jobs
