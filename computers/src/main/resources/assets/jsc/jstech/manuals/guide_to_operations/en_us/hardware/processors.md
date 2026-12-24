---
section: hardware
order: 19
icon: jsc:cpu_integra_centro_c5_4690k
covers_family: jsc:processors
---
# Processors

The processor, or CPU, does the actual computing. Every program you run is the processor following its instructions, one after the other, very fast. A computer does not start without one, and on a Mainframe the processors set how fast the whole network works.

Two numbers say how much a processor can do: its cores, and its clock speed in GHz. Your processor's cores are the units of work that run at the same time.

> [!DEFINE] Core
> One unit of work a processor does at the same time as its other cores.

> [!DEFINE] Clock speed
> How fast each core runs, in GHz (gigahertz): billions of beats of the clock a second.

Hover a processor and its tooltip shows its cores and clock, its capacity in items a tick (it/t), its power in watts, its socket and its instruction set. On a Mainframe, the capacity of its processors adds up to how many items a tick the whole network handles ([Mainframes](jsc:mainframes)).

## Choosing one and putting it in

A processor has to fit the board. Its socket must be the board's socket, and its era must be the board's era; hover the board to read both ([](jsc:motherboards)). You make a processor at the Electronics Workbench of its era ([](jsc:electronics_workbench)), or find one in an abandoned building ([](jsc:abandoned_buildings)).

1. Put the motherboard in the computer first. Its sockets open with it.
2. Put the processor in a socket. A board with two sockets or more runs with one filled.
3. Open COOLING and put a cooler over the processor. Without one it overheats as soon as it works, and the computer shuts down ([](jsc:cooling)).

A processor sold at one clock often holds a faster one: the firmware of a computer you built lets you try ([](jsc:overclocking)).

## Instruction sets

Every processor belongs to an instruction set. A program built for one set runs on it and on every newer set of its line, never on an older one and never on another line. Processors of two sets never share a computer, and a system built for one set is not installed on a processor of another.

{{table}} shows the instruction sets.

Table: The instruction sets

| Instruction set | Word size | Runs programs built for |
| --- | --- | --- |
| IA-16 | 16 bits | IA-16 |
| x86 | 32 bits | x86 and IA-16 |
| x86-64 | 64 bits | x86-64, x86 and IA-16 |
| x86-64 APX | 64 bits | x86-64 APX, x86-64, x86 and IA-16 |
| 68k | 32 bits | 68k |
| PowerPC | 32 bits | PowerPC |
| ARM32 | 32 bits | ARM32 |
| ARM64 | 64 bits | ARM64 |
| ARMv9 | 64 bits | ARMv9 and ARM64 |
| SPARC V7 | 32 bits | SPARC V7 |
| SPARC V8 | 32 bits | SPARC V8 and SPARC V7 |
| SPARC V9 | 64 bits | SPARC V9, SPARC V8 and SPARC V7 |
| IA-64 | 64 bits | IA-64 |

The processors of Integra and Velocion follow the eras: IA-16 in the Vintage, x86 in the Legacy, x86-64 from the Transition on and x86-64 APX in the Exa. 68k, PowerPC and ARM64 are Quince's. The Motoroller 68000, the PowerQ G3 and G4 and the Quince Q1 to Q3 go only on Quince's logic boards. The Q chips carry their memory in the package, shared with their graphics, so a machine runs on one with no memory module. SPARC is Sun's and Prophet's, IA-64 the Itanic's: they go only on their houses' own boards.

A program crosses from one line to another when it is built for both: sigma build --isa powerpc,x86-64 makes a universal build, which runs on each ([](jsc:sigma_compile)). A system can also carry a translator, which runs it more slowly: Champollion runs PowerPC programs on x86-64 processors at half their speed, Champollion 2 runs x86-64 programs on Quince's own chips at four fifths of it, and Refract runs them on the other ARM chips at three quarters. The Itanic runs x86 programs itself: the Merced and the McKinley in hardware, at 15% of their speed, and from the Madison on through a layer of software, at half.

The word size of a processor depends on its era, and so does the size of one item. You will see the same sizes on the disks ([Units and ticks](jsc:units_and_ticks)).

{{table}} shows the word size and the item size of each era.

Table: Word size and item size by era

| Era | Word size | Size of one item |
| --- | --- | --- |
| Vintage | 16 bits | 1 MB |
| Legacy | 32 bits | 16 MB |
| Transition | 64 bits | 256 MB |
| Standard | 64 bits | 256 MB |
| Advanced | 64 bits | 256 MB |
| Exa | 64 bits | 256 MB |
| Singularity | 64 bits | 256 MB |

## The processors there are

There are 295 processors in the mod, from the Integra and Velocion makers, from Quince, from Sun and Prophet and from Integra's Itanic line. A processor with graphics built in says so on its tooltip, and it lights a monitor without a graphics card.

Integra's **Celers** are the cheapest processor of each of its sockets, from the 300A of the Vintage to the G6900 of the Advanced, the last to carry the name; the Processor 300 has taken their place. A Celer has one or two cores and little capacity, but it is made of a chip or two under a plain aluminium lid, so it suits a first computer, a miner or any machine that only has to be on.

The Exa's processors are chiplets: several dies in one package, with efficiency cores beside the performance ones, which are the ones the tooltip counts. Each has a neural processor too, for AI work: once it is in a computer, the Neural Manager shows how many trillions of operations a second it does ([](jsc:neural_manager)).

Sun's SPARC processors from the SuperSPARK to the UltraSPARK III are modules, a little board with the processor and its cache, standing in their board's MBus, UPA or Fireplane connector; the T and M lines and the Itanic go in sockets. Their boards are Sun's, Prophet's and Pakard's own.

IMB's quantum processor modules, the Kookaburra to the Albatross, are not processors a computer takes. Their tooltip shows their logical qubits, the gates a problem may run on them, and what they draw, mostly to keep cold. They hang in a quantum computer's chandelier ([](jsc:quantum_computer)).

## If something goes wrong

> [!PROBLEM] It will not go in.
> There is no motherboard in the computer yet, or its socket or its era is not the board's. Use a processor with the board's socket and era.

> [!PROBLEM] The computer heats up and shuts down soon after it starts.
> There is no cooler over the processor, or it is too small. Put one on, on the COOLING side of the assembly screen ([](jsc:cooling)).

> [!PROBLEM] The build says the CPU instruction set does not match.
> Use processors of one instruction set.

> [!PROBLEM] A system will not install, or the firmware finds nothing to start on a disk.
> The system is built for another processor. Use a system built for this machine's.

> [!PROBLEM] The build says there are too many CPUs.
> Take processors out, or use a board with more CPU slots.

> [!SEE] jsc:motherboards, jsc:cooling, jsc:mainframes, jsc:eras
