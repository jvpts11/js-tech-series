---
section: credits_and_costs
order: 480
---
# How much a machine runs each tick

The central processing units (CPU) of a computer give its programs their work. Each tick, the computer turns its processors into credits: the number of instructions its programs may spend in that tick. More cores and a faster clock mean more credits, so the same program finishes sooner on a better computer.

The computer adds up, for every processor in its build, the number of cores times the clock speed in megahertz (MHz). Cores are the parts of a processor that work at the same time ([Processors](jsc:processors)). If your programs run slowly, check the processors first.

Then it divides that sum by eight, dropping any fraction. A computer with a processor always gets at least 32 credits. A computer with no processor in its build gets no credits, so its programs run nothing. There is no upper limit: a faster processor gets more credits.

Table: Credits for some processors

| Processor | Cores times MHz | Credits in one tick |
| --- | --- | --- |
| None in the build | 0 | 0 |
| Integra 486DX2 | 66 (1 core at 66 MHz) | 32, the least a computer gets |
| Integra Pentix III-S 1400 | 1,400 (1 core at 1,400 MHz) | 175 |
| Integra Centro c5 750 | 10,640 (4 cores at 2,660 MHz) | 1,330 |
| Integra Centro c5 4690K | 14,000 (4 cores at 3,500 MHz) | 1,750 |
| Velocion Awayken 9 5900X | 44,400 (12 cores at 3,700 MHz) | 5,550 |

There are 20 ticks in a second, so the last one runs 111,000 instructions a second. A program knows what it spends: Stopwatch.Credits counts the credits since you started it ([](jsc:calendar_library)).

A processor's tooltip also shows a capacity in items a tick (it/t). That number measures the network's work, not the speed of a program. A program's speed is the credits above.

Four things can make a program slower than its computer:

- Heat. A processor too hot for its cooler slows its clock, down to a quarter of it, and the credits fall with it ([](jsc:cooling)).
- Swap. A program whose memory went to the disk runs at a part of its speed ([](jsc:swap)).
- A translator. A program built for another line of processors runs slower through one ([](jsc:processors)).
- A guest. A virtual machine has only its share of the host's processors ([](jsc:virtual_machines)).

> [!DEFINE] Credit
> The number of instructions a computer's processors give its programs in one tick.

## Each tick

On every tick the computer checks whether it runs. A computer that is switched on, with a valid build, runs its programs. A computer that is switched off, or whose parts no longer make a valid build, stops all of them. Each one is given its goodbye, within a budget.

## Turns within a tick

The credits of a tick are shared among the programs in rounds. In each round, a program takes up to 64 credits, or an even share of what is left when that is less. A program that finishes or waits for something gives up its place for the rest of the tick, and the others take what it left. So one program in an endless loop never stops the others: it only takes its share.

Every program has a priority. A low program sits out every other round, and an idle one waits for every other program to have nothing to do. Give the priority as the third argument of Program.Start, after the file and the arguments.

Table: Priorities

| Priority | What it does |
| --- | --- |
| `low` | Sits out every other round of the tick. |
| `medium` | The default, which runs in every round. |
| `high` | Runs in every round, as medium does. In a system of your own, with a kernel of its own, it gets two turns a round. |
| `idle` | Runs only while every other program waits or has finished. |

## Work for other computers

A computer that does work for a [ComputerCraft](jsc:computercraft_side) computer, through a [Network Gateway](jsc:network_gateway), pays for that work out of its own credits. Its programs get fewer credits in the next ticks until the debt is paid.

A debt larger than one tick's credits carries over to the tick after. A computer with no programs still pays its debts, one tick at a time.

## The goodbye budget

A script you stop may still tidy up in its OnDestroy, and a program that uses exceptions runs the finally blocks it is in. This goodbye is paid from a budget of 4,096 instructions per tick, which all the programs stopped in that tick share. A program that has not finished when the budget is gone is stopped where it is, and one stopped after that gets no goodbye at all.

When a computer is switched off, or its build is no longer valid, the budget is split evenly among the programs that are stopped. A program ended with kill -9 gets no goodbye.

## If something goes wrong

> [!PROBLEM] The programs run nothing at all.
> The computer has no processor in its build, or its build is not valid. Put a processor in its build and make the build valid.

> [!PROBLEM] A program is slow on an old computer.
> Its processors have few cores or a slow clock, so it gets fewer credits. Install processors with more cores or a faster clock ([Processors](jsc:processors)), or make the program do less each tick ([](jsc:call_costs)).

> [!PROBLEM] A program became slow, on a computer where it used to run well.
> Look at the computer's temperature and its free memory. Too hot, it slows its clock; short of memory, it keeps programs on the disk.

> [!PROBLEM] Some programs stop without their goodbye.
> Many programs stopped in the same tick share the budget. Stop fewer programs at a time.

> [!SEE] jsc:call_costs, jsc:saved_with_world
