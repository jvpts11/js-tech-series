---
section: sigma_debugging_section
order: 485
---
# Debugging a program

Your program compiles, runs, and gives the wrong answer. A debugger helps you find out where. It runs your program and stops it where you ask: at a breakpoint, which is a line of your source, or a line at a time. While it is stopped you see where it is, the calls it is in, and what its variables hold. You can debug in Virtual Studio, in Virtual Studio Code and at the terminal with sgdb.

The debugger reads lines that only a build for it carries. Build with sgsc --debug at the prompt, or scc --debug for Sigma, with the Debug configuration in Virtual Studio, or with Start Debugging in Virtual Studio Code. Such a build also defines DEBUG, so code inside #if DEBUG is compiled in ([](jsc:sigma_directives)).

## In the studios

1. Open your program, and put the caret on the line where you want to stop.
2. Press [[F9]]. A mark in the margin shows the breakpoint.
3. Press [[F5]]. The program is built, starts, and stops when it reaches that line, before it runs it.
4. Look at the variables, then press [[F10]] to go on a line at a time, or [[F5]] to go on to the next breakpoint.

{{table}} shows how you debug in each studio.

Table: Debugging in the studios

| Key | What it does |
| --- | --- |
| `F9` | Sets or takes away a breakpoint on the caret's line. A click in the margin does the same. |
| `F5` | Builds for the debugger and starts debugging, or goes on to the next breakpoint. |
| `Ctrl+F5` | Runs the program without the debugger. |
| `F10` | Step Over: goes to the next line, running a call on it all the way through. |
| `F11` | Step Into: goes to the next line, into a call. |
| `Shift+F11` | Step Out: goes on until the call it is in returns. |
| `Shift+F5` | Stop Debugging: ends the program at once. |
| `Ctrl+Shift+F5` | Restart: ends the program and starts debugging it again. |

Virtual Studio shows the variables in Locals and Watch, the calls in Call Stack, and what the program printed in Output. Its Diagnostic Tools show the credits the program has spent, split between the calls it made and the steps themselves. Virtual Studio Code shows the same in its Run and Debug view and its Debug Console. The status bar turns orange while you debug. When the program waits for a line, type it in the box under what it printed. You debug one program at a time.

## At the terminal, with sgdb

sgdb comes with the Σ# Compiler, sgsc, and debugs programs of both languages. Build the program with --debug first, then type sgdb and the listing.

1. Type sgsc --debug hello.sgs and press [[Enter]].
2. Type sgdb hello.asm and press [[Enter]].
3. Type break and the number of a line, such as "break 11".
4. Type run. The program stops at that line.
5. Type print and the name of a variable to see what it holds, or next to go on a line.

{{table}} shows the commands of sgdb, each with its short form.

Table: The commands of sgdb

| Command | Short | What it does |
| --- | --- | --- |
| `break 11` | `b 11` | Stops the program at line 11 of the file it starts in; a file named before the line, with a colon between, stops it in that file. |
| `run` | `r` | Starts the program, or starts it again. |
| `continue` | `c` | Goes on to the next breakpoint. |
| `step` | `s` | Goes to the next line, into a call. |
| `next` | `n` | Goes to the next line, over a call. |
| `finish` | `fin` | Goes on until the call returns. |
| `print logs` | `p logs` | Shows what the variable logs holds, and its type. |
| `info locals` | `i locals` | Shows the variables of the call it stopped in. |
| `info args` | `i args` | Shows what that call was handed. |
| `backtrace` | `bt` | Shows the calls the program is in. |
| `info credits` | `i credits` | Shows the credits the program has spent. |
| `info breakpoints` | `i b` | Lists the breakpoints, each with its number. |
| `delete 1` | `d 1` | Takes breakpoint 1 away; with no number, all of them. |
| `kill` | `k` | Ends the program, and stays in sgdb. |
| `quit` | `q` | Ends the program and leaves sgdb. |
| `help` | `h` | Lists the commands. |

Press [[Ctrl]]+[[C]] while the program runs to stop it where it is. A breakpoint on a line with no code stops at the next line that has some.

Each step spends what running spends: the debugger adds no cost, and a stopped program spends nothing. A program started by a debugger belongs to it, so it ends when you stop debugging or quit sgdb, and it is not saved with the world.

> [!DEFINE] Breakpoint
> A line of the source where the debugger stops the program before it runs it.

> [!DEFINE] Call stack
> The calls a program is in, the one it is running first.

## If something goes wrong

> [!PROBLEM] The program runs past a breakpoint.
> Build it for the debugger, with sgsc --debug or the Debug configuration: a build without the debugger's lines has nowhere to stop.

> [!PROBLEM] "hello.asm has no lines for the debugger: build it with sgsc --debug" appears.
> The listing was built without --debug. Build it again with it, with scc for a Sigma program.

> [!PROBLEM] sgdb says the program is not being run.
> Type run to start it first.

> [!PROBLEM] sgdb says there is no such line in the file.
> No line of code stands there or after it. Look at the number in your source, and name the file when the program has several.

> [!SEE] jsc:sigma_compile, jsc:call_costs, jsc:sigma_directives
