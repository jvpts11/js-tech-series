---
section: running
order: 479
---
# Programs and processes

A program is a file that the computer runs for you. You write it in Sigma or Sigma#, and the compiler turns it into a listing (a file that ends in .asm) that the computer runs. A listing too long for one file is kept packed, which you cannot read but the computer runs as any other. See [Compiling with sgsc and scc](jsc:sigma_compile).

While it runs, the program is a process: one entry in the computer's list of running programs, with its own number, its own name and the memory it was given. The list lives on the computer, not on its disks. A program you have installed sits on a disk and does nothing until it starts. Start the same file twice, and you have two processes, each with memory of its own.

A process leaves the list when it ends. Switching the computer off stops all of them. What happens to them after a save is in [Programs and the world's save](jsc:saved_with_world).

## The number and the name

Each process has a number, its id, and it is what you name a process by when you stop it or send it a message. Your programs are numbered from number 1000 up, because the numbers below it belong to the system's own processes and services. The computer keeps counting up, and skips every number that a running process still holds.

A process has a name too. A program gives itself one with Program.SetName. A program that never does goes by its file's name when it was built into an .exe. Otherwise sigma ps shows its file, such as Scores.asm, and the system's own lists show sigma, the runtime's name. So give your programs a name: a Task Manager with five entries called sigma says little.

## Starting a program at the prompt

Once the runtime is installed ([Installing the compilers and the runtime](jsc:sigma_installing)), the prompt knows the sigma command. Its commands are these:

Table: Commands at the prompt

| Command | What it does |
| --- | --- |
| `sigma run <file>` | Starts the program from its file, and passes the words after the file's name to it as arguments. |
| `sigma run <file> --heap 16M` | Sets the memory the program is given, in megabytes: write 16M or 16. |
| `sigma ps` | Lists the running programs, the same as sigma list or a bare sigma. |
| `sigma log <id>` | Shows the last lines that program printed, up to 200, also the ones it printed while nobody was at the monitor. |
| `sigma stop <id>` | Stops the program with that number, the same as sigma kill. |

1. Type sigma run, the file's name and any arguments, then press [[Enter]].
2. Type sigma ps to see the program's number and what it is doing.

A computer with no runtime, as every Vintage one is, runs a program by its name instead: hello on MC-DOS, ./hello on a Unix system ([](jsc:sigma_run)).

A program that stays up in the background is a service. The prompt does not wait for it, and says which number it started as, as in "Monitor.asm started as 1000". What it prints still comes out at the terminal you started it from. Any other program keeps the prompt until it returns, and whatever you type goes to that program. [[Ctrl]]+[[C]] stops it.

The list has one row per process. With nothing running, the prompt says that no programs are running.

{{table}} shows the columns of sigma ps:

Table: The columns of sigma ps

| Column | What it shows |
| --- | --- |
| id | The program's number, which sigma stop takes. |
| name | The program's name, cut to 20 characters, with a tilde (~) at the end when it is cut. |
| state | What the process is doing, as the table below explains. |
| memory | The memory it holds, out of the memory it was given: bytes below one kilobyte (KB), kilobytes above. |

The state of each process is one of these words:

Table: The states of a process

| State | What it means |
| --- | --- |
| `input` | It stopped on a read and waits for a line you type. |
| `running` | It has instructions left to run. |
| `parked` | It waits for something outside itself, and uses no turns until that is done. A script between two ticks is parked too. |
| `finished` | It ran to the end. |
| `halted` | It stopped because of a mistake, and its message is written to its console. |

A halt is a stop caused by a mistake in the program's own steps. The reasons for each one are in [The stops while a program runs](jsc:sigma_runtime_stops).

The system's own tools see the same processes: the Task Manager on Frames, and ps, top and kill on a Unix system.

## Ending a program

A program ends in one of three ways: it returns from the method where it starts, it calls Program.Exit with a number, or you stop it. The number it ends with is its exit code, which tells whoever started it how it went: 0 for well, and any other for something gone wrong. A program that returns on its own ends with exit code 0, unless its Main gives back another code or it set one. A halted program reports exit code 1.

When you stop a program, it gets a goodbye: it may run its own closing steps before it is removed. The program that started it, if one did, is told that it ended. The goodbye has a budget, described in [How much a machine runs each tick](jsc:credits_per_tick).

A finished process leaves the list once nothing waits for it. A process that another program started keeps its output and its exit code until that parent is gone. And a script that halted stays in the list as halted, so you can see it fell, until you stop it.

## Console and script

A program has one of two shapes, console or script. A console program starts at its entry method, keeps the prompt while it runs, writes to the terminal that started it, and is gone when it returns.

A script stays up. It is set up once, is called again on every tick while the computer is on, and is told when it is stopped. A script whose last tick has not finished yet misses the next one: ticks never pile up. Which shape a program has follows from how you write it ([](jsc:sigma_entry_points)).

## Threads

A process starts with one thread, the main thread, which always has the number 1. A program makes more threads with Thread.Start, and each new thread gets the next number: thread 2, then thread 3, and so on, up to 64 threads at once. The threads of a process share its memory, but each one keeps its own place in the calls it is making. When Main returns, a console program takes its other threads with it.

The computer gives the process its turns, and the process shares them among its threads that are ready to run. Each turn is a slice of at most 64 instructions. A thread that waits for something gets no turn until it can go on.

Starting a thread costs 49 instructions on top of the call, because each thread keeps a stack of calls of its own.

Table: Thread calls

| Call | What it does |
| --- | --- |
| `Thread.Start(action)` | Starts another thread, which runs the action you give it. |
| `Thread.Sleep(ticks)` | Waits that many ticks, then goes on. |
| `Thread.Yield()` | Gives up the rest of its turn. |
| `Thread.Join()` | Waits until that thread ends. |
| `Thread.Join(ticks)` | Waits up to that many ticks, and gives false if the thread has not ended by then. |
| `Thread.Stop()` | Ends that thread. |
| `Thread.Id` | The thread's number, which is 1 for the main thread. |

Each object can have a lock. Releasing a lock that you do not hold halts the program. [Threads and locks](jsc:threads_and_locks) explains how to take and release one.

> [!DEFINE] Process
> A program that is running on a computer, with its own number, name and memory.

> [!DEFINE] Tick
> One beat of the game's clock. Twenty ticks make a second.

> [!DEFINE] Instruction
> One simple step of a program's work. Each step a program takes costs one instruction.

## If something goes wrong

> [!PROBLEM] The prompt does not know the sigma command.
> The runtime is not installed on this computer, or it is a Vintage one, which cannot hold it. Install the runtime ([](jsc:sigma_installing)), or run the program by its name.

> [!PROBLEM] The prompt answers sigma run with an error line that has a code, such as S2001.
> You ran a source file, and it does not compile. The prompt shows the first error only, so compile the file with sgsc or scc to see them all. [Reading an error line](jsc:sigma_reading_an_error) shows how to read them.

> [!PROBLEM] The prompt says "hello.txt is not a Σ# program".
> sigma run starts only files that end in .asm, .sgs or .sg. Start one of those instead. A program that sigma build made, such as hello.exe, runs by its own name.

> [!PROBLEM] The prompt answers "sigma: nothing is running as 1004".
> The number is wrong, or that program has already ended. Type sigma ps to see the numbers that are running.

> [!PROBLEM] A script no longer does its work, and sigma ps says it is halted.
> It stopped on a mistake, and the message is in what it printed: read it with sigma log and its number. Stop it with sigma stop, fix the source, compile it and start it again.

> [!SEE] jsc:sigma_run, jsc:sigma_entry_points
