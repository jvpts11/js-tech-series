---
section: midsoft_installs
order: 202
icon: jsc:monitor
---
# Memory and the Frames editions

Memory, or RAM, is what a computer holds its system and its open programs in. When it runs out, Frames does not refuse the program that asked: it crashes. This page explains what takes the memory, the warning before the crash, and what to do about both.

Setup does not refuse a machine for having little memory. Its check page only shows how much there is. Such a machine runs tight and starts slowly, as the section on tight RAM explains below.

## What takes the memory

The system keeps its own RAM first: 32 MB for Frames 95, 128 MB for XP, 1 GB for 7, 3 GB for 10, 8 GB for 11 and 16 GB for Frames 12 ([](jsc:frames_which_machine)). Then each window you open takes what its program holds, and so does each service and each program started at the prompt.

A program holds more on a newer machine, because software grew with the machines it was written for. {{table}} gives it against a Legacy machine, where most of the programs that come with the system hold 16 MB each.

Table: How much a program holds in each era

| Era of the machine | Against a Legacy machine | A program of 16 MB there holds |
| --- | --- | --- |
| Vintage | a sixteenth | 1 MB |
| Legacy | the same | 16 MB |
| Transition | 2 times as much | 32 MB |
| Standard | 4 times as much | 64 MB |
| Advanced | 8 times as much | 128 MB |
| Exa | 16 times as much | 256 MB |

Frames does not live on the memory alone. It keeps a page file on its disk and lends it to the programs when the memory is full: one and a half times the memory on Frames 95 and XP, and as much as the memory from Frames 7 on. What is in the page file runs slower ([](jsc:swap)). So the limit is the memory and the page file together.

The Task Manager shows who holds what ([](jsc:task_manager)).

## The warning and the crash

When a program needs more than what is left of the two together, Frames crashes. This is true for a window, for a program started at the prompt and for a service. The newer editions warn first.

Table: What happens as the memory fills

| Edition | Kernel | What happens |
| --- | --- | --- |
| Frames 95 | Cooperative | The system crashes, with no warning. |
| Frames XP and newer | Preemptive | A balloon warns once, past nine tenths of the memory and the page file. Then the system crashes on the program that does not fit. |

The balloon says "Low on memory". It asks you to close some programs before you open more, and names the three that hold the most, with what each holds.

Each edition goes down on its own page. Frames 95 says that a fatal exception has occurred. XP and 7 show a stop error named MEMORY_MANAGEMENT. Frames 10, Frames 11 and Frames 12 show a sad face, a code you can scan and the stop code MEMORY_MANAGEMENT.

The page is on every monitor that shows the computer, and keys and clicks do nothing while it stands. It stays for 4.2 seconds on Frames 95, 6 seconds on XP, 8 seconds on 7 and 10 seconds on the later ones. Then the computer starts over from its self-test, with every program closed. What you had not saved is gone.

```drawing jsc:crash 97 Frames XP's stop error, MEMORY_MANAGEMENT.
{"system":"jsc:frames_xp","cause":"memory"}
```

## The red page

The same page in red means that the hardware failed, not the memory. {{table}} says what brings it up.

Table: What the red page means

| What happened | Then |
| --- | --- |
| You took a memory module, an expansion card or the system's disk out of the running computer. | It starts over if it still has what it needs. If not, the monitor goes dark. |
| The processor passed its safe temperature ([](jsc:cooling)). | The computer switches off. |
| The power supply failed ([](jsc:power_supplies)). | The computer switches off. |
| The energy reaching the computer fell and rose ([](jsc:upses)). | The computer switches off. |

Frames 10 and later name the part that failed. Taking out the processor, the motherboard or the power supply switches the computer off at once, with no page.

## Video memory

Graphics programs also need video memory, which is the graphics card's ([](jsc:graphics_cards)). When a window needs more than is free, it does not open, and nothing crashes: a balloon says "Not enough video memory" and asks you to turn off a monitor or close a graphics program.

## Tight RAM and the boot time

A machine is tight for a system when it holds less than twice the system's own RAM. A tight boot takes one and a half times as long. {{table}} shows the memory below which each edition is tight.

```table
{"caption": "Memory below which each edition is tight", "heads": ["Edition", "Tight below"], "rows": [[{"words": "Frames 95"}, {"amount": 64, "unit": "MB"}], [{"words": "Frames XP"}, {"amount": 256, "unit": "MB"}], [{"words": "Frames 7"}, {"amount": 2048, "unit": "MB"}], [{"words": "Frames 10"}, {"amount": 6144, "unit": "MB"}], [{"words": "Frames 11"}, {"amount": 16384, "unit": "MB"}], [{"words": "Frames 12"}, {"amount": 32768, "unit": "MB"}]]}
```

The rest of the wait depends on three things: how big the system is, how fast its disk is and how new the machine is. With enough RAM and a hard disk, Frames XP on a Legacy machine starts in about 6 seconds, Frames 12 on an Exa machine in about 14 seconds, and Frames 11 on an Advanced machine in about 17 seconds. Frames 7 on a Transition machine and Frames 10 on a Standard one take the most a boot ever takes, 20 seconds. A solid-state drive (SSD) reads four times as fast as a hard disk and an NVMe drive sixteen times, so moving the system to one shortens the wait the most ([](jsc:disks)).

> [!DEFINE] Kernel
> The part of the system that runs the programs and switches between them.

> [!DEFINE] Cooperative kernel
> A kernel in which each program must give the processor back by itself, because nothing forces it to.

> [!DEFINE] Preemptive kernel
> A kernel that switches programs by force, so that one program cannot hold the processor.

> [!DEFINE] Balloon
> The small notice that appears in the notification area of the desktop.

> [!DEFINE] Tight RAM
> The state of a machine that holds less than twice its system's own RAM.

## If something goes wrong

> [!PROBLEM] The computer reboots after a blue crash page.
> A program needed more memory than was left. Close a program before you open another one, or add RAM ([](jsc:memory)).

> [!PROBLEM] A balloon says "Low on memory".
> The memory is past nine tenths. Close a program, or add RAM to the computer ([](jsc:memory)).

> [!PROBLEM] The crash page is red.
> The hardware failed. If you took a part out, put it back; otherwise look at the cooling, the power supply and the energy ({{table:-2}}). Then switch the computer on again if its monitor went dark.

> [!PROBLEM] A balloon says "Not enough video memory".
> Turn off a monitor, or close a graphics program.

> [!PROBLEM] The computer takes a long time to start.
> Add RAM until it holds at least twice the system's own RAM, as {{table:-1}} gives it, or put the system on an SSD or an NVMe drive.

> [!SEE] jsc:memory, jsc:swap, jsc:task_manager, jsc:frames_which_machine
