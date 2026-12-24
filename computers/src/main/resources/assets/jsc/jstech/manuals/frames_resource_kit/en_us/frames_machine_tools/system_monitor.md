---
section: frames_machine_tools
order: 224
---
# The System Monitor

The System Monitor shows this machine at a glance: its processor, its memory, its graphics, its disks, its power and its temperature. It only reads the machine, so you cannot change anything in it. To end a program, use the Task Manager ([](jsc:task_manager)).

Open it before you start a big program, to see whether the machine has memory to spare. The memory part shows the random-access memory (RAM) that programs hold, and how much is free. It comes with every edition, in the Start menu.

## What you read

Table: The parts of the System Monitor

| Part | What it shows |
| --- | --- |
| Processor | Its name, its instruction set and its clock. |
| Memory | The memory held, out of the total in MB, and the free memory below it. Under that, what each program holds, and the swap: the part of a disk that stands in for memory when it runs short ([](jsc:swap)). |
| Graphics | The video memory held, out of the total, and the load of the card in percent. It shows "no GPU" when the machine has no graphics card and no graphics on its processor. |
| Storage | A bar for each disk, with the system disk marked (system), and the number of programs installed. |
| Power | What the parts draw against the power supply's rating, and what the line gives in FE a tick, over a small graph. |
| Temperature | The processor's heat against the 90 degrees Celsius where it starts to slow, over a small graph. |

You pick the graphs' period in the menu beside Power: the last hour, the last day or the last 7 days of the game.

A bar close to full tells you what to do next. Close programs, or add memory modules, when the memory is short ([](jsc:frames_memory)); put in a bigger disk when the storage is ([](jsc:disks)).

> [!DEFINE] Load
> How busy a part of the machine is, in percent.

> [!DEFINE] Held
> Memory that programs have taken for themselves. Free memory is what is left.

## If something goes wrong

> [!PROBLEM] A bar shows a figure a moment late.
> The window reads the machine again about every 40 frames of the screen. Wait a moment, then look again.

> [!PROBLEM] The temperature is close to 90 degrees, and the machine is slow.
> The processor is too hot, and slows itself down. Give the machine a better cooler ([](jsc:cooling)).

> [!SEE] jsc:task_manager, jsc:this_pc
